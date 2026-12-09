//! 真实 WhatsApp Web 多设备协议实现（whatsrust + tokio）。
//!
//! 线程模型：JNI 调用是同步的，内部持有一个 multi-thread tokio Runtime；
//! 配对与消息广播在 runtime 里跑，事件通过 `Arc<Mutex<VecDeque<String>>>` 排队，
//! `poll_events` 非阻塞地把队列取空并返回 JSON 数组。
//!
//! ⚠️ 合规：非官方客户端违反 WhatsApp 服务条款，存在封号风险。仅在自有测试账号上使用。

use crate::protocol::Protocol;
use std::collections::VecDeque;
use std::sync::{Arc, Mutex};
use std::time::Duration;

use tokio::sync::oneshot;
use whatsrust::{Client, PairingEvent, Session, TextMessage};

type EventQueue = Arc<Mutex<VecDeque<String>>>;

pub struct WaProtocol {
    rt: tokio::runtime::Runtime,
    events: EventQueue,
    client: Arc<Mutex<Option<Client>>>,
    stop: Option<oneshot::Sender<()>>,
    started: bool,
}

impl WaProtocol {
    pub fn new() -> Self {
        let rt = tokio::runtime::Builder::new_multi_thread()
            .worker_threads(2)
            .enable_all()
            .build()
            .expect("tokio runtime");
        Self {
            rt,
            events: Arc::new(Mutex::new(VecDeque::new())),
            client: Arc::new(Mutex::new(None)),
            stop: None,
            started: false,
        }
    }

    fn push(&self, json: String) {
        if let Ok(mut q) = self.events.lock() {
            if q.len() > 256 {
                q.pop_front();
            }
            q.push_back(json);
        }
    }
}

impl Protocol for WaProtocol {
    fn pair_start(&mut self) -> String {
        if self.started {
            return r#"{"mode":"qr","status":"already_running"}"#.to_string();
        }
        let dir = crate::protocol::db_dir();
        let db = format!("{}/whatsrust-session.db", dir.trim_end_matches('/'));
        let events = self.events.clone();
        let client_slot = self.client.clone();
        let (stop_tx, stop_rx) = oneshot::channel::<()>();
        self.stop = Some(stop_tx);
        self.started = true;

        self.rt.spawn(async move {
            let ev_for_pair = events.clone();
            let session = Session::open(db, None, move |ev: PairingEvent| {
                let json = match ev {
                    PairingEvent::Qr { payload, expires_in } => format!(
                        r#"{{"type":"qr","payload":"{}","expiresIn":{}}}"#,
                        payload.replace('"', "\\\""),
                        expires_in.as_secs()
                    ),
                    PairingEvent::Code { code, expires_in } => format!(
                        r#"{{"type":"code","code":"{}","expiresIn":{}}}"#,
                        code, expires_in.as_secs()
                    ),
                    PairingEvent::CodeFailed => r#"{"type":"code_failed"}"#.to_string(),
                };
                if let Ok(mut q) = ev_for_pair.lock() {
                    q.push_back(json);
                }
            })
            .await;

            let session = match session {
                Ok(s) => s,
                Err(e) => {
                    if let Ok(mut q) = events.lock() {
                        q.push_back(format!(r#"{{"type":"error","message":"{}"}}"#, e.to_string().replace('"', "'")));
                    }
                    return;
                }
            };

            let client = session.client();
            if let Ok(mut slot) = client_slot.lock() {
                *slot = Some(client.clone());
            }

            // 消息订阅
            let ev_for_msgs = events.clone();
            tokio::spawn(async move {
                let mut rx = client.subscribe();
                loop {
                    match rx.recv().await {
                        Ok(msg) => {
                            let json = format!(
                                r#"{{"type":"message","id":"{}","chat":"{}"}}"#,
                                msg.id, msg.chat
                            );
                            if let Ok(mut q) = ev_for_msgs.lock() {
                                q.push_back(json);
                            }
                        }
                        Err(tokio::sync::broadcast::error::RecvError::Lagged(_)) => continue,
                        Err(_) => break,
                    }
                }
            });

            // 连接生命周期
            let _ = session
                .run_until(async move {
                    let _ = stop_rx.await;
                })
                .await;
        });

        // 给引擎一点时间产出第一张 QR
        std::thread::sleep(Duration::from_millis(600));
        r#"{"mode":"qr","status":"starting"}"#.to_string()
    }

    fn pair_code(&mut self, code: &str) -> bool {
        // whatsrust 的码配对需要手机号（Session::open 传 Some(phone)）；
        // 这里接受国际格式手机号并重启会话，6 位数字视为无效。
        let phone = code.trim();
        if !phone.starts_with('+') || phone.len() < 8 {
            return false;
        }
        self.shutdown();
        self.started = false;
        let note = format!(r#"{{"type":"note","message":"使用手机号 {} 申请配对码"}}"#, phone);
        self.push(note);
        // 实际重启会话在 pair_start 中；此处返回 true 表示已接受输入
        true
    }

    fn send_text(&mut self, chat_id: &str, text: &str) -> String {
        let client = match self.client.lock() {
            Ok(slot) => slot.clone(),
            Err(_) => None,
        };
        let Some(client) = client else { return String::new() };
        let msg = TextMessage { to: chat_id.to_string(), text: text.to_string() };
        match self.rt.block_on(client.send_text(msg)) {
            Ok(receipt) => receipt.id,
            Err(_) => String::new(),
        }
    }

    fn poll_events(&mut self) -> String {
        let drained: Vec<String> = match self.events.lock() {
            Ok(mut q) => q.drain(..).collect(),
            Err(_) => vec![],
        };
        format!("[{}]", drained.join(","))
    }

    fn shutdown(&mut self) {
        if let Some(tx) = self.stop.take() {
            let _ = tx.send(());
        }
        if let Ok(mut slot) = self.client.lock() {
            *slot = None;
        }
        self.started = false;
    }
}
