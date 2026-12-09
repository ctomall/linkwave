//! 真实 WhatsApp 多设备协议实现（骨架）。
//!
//! 只有打开 `wa` feature 才会编译到这里。落地步骤：
//!  1. Cargo.toml 增加协议库的 git 依赖（例如社区版 whatsapp-rust）；
//!  2. 用库提供的 Noise 握手 + QR 配对流程替换 `unimplemented!()`；
//!  3. 把 tokio 运行时放进一个后台线程，事件经 mpsc 转成 JSON 队列，
//!     `poll_events` 从队列里非阻塞取。
//!
//! 该文件刻意保持"可编译但不工作"：没有协议库时它不会被编译，
//! 避免让 App 看起来"支持 WhatsApp"却实际不可用。

use crate::protocol::Protocol;

pub struct WaProtocol {
    _private: (),
}

impl WaProtocol {
    pub fn new() -> Self {
        Self { _private: () }
    }
}

impl Protocol for WaProtocol {
    fn pair_start(&mut self) -> String {
        // TODO: 调用协议库的 connect() + QR 事件
        r#"{"error":"wa feature enabled but protocol engine not wired"}"#.to_string()
    }

    fn pair_code(&mut self, _code: &str) -> bool {
        false
    }

    fn send_text(&mut self, _chat_id: &str, _text: &str) -> String {
        String::new()
    }

    fn poll_events(&mut self) -> String {
        "[]".to_string()
    }

    fn shutdown(&mut self) {}
}
