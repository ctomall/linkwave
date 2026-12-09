//! 模拟协议实现：本地状态机，供 UI 走查、CI 与无协议库环境使用。

use crate::protocol::Protocol;
use std::collections::VecDeque;

pub struct SimProtocol {
    paired: bool,
    seq: u64,
    events: VecDeque<String>,
}

impl SimProtocol {
    pub fn new() -> Self {
        Self { paired: false, seq: 0, events: VecDeque::new() }
    }
}

impl Protocol for SimProtocol {
    fn pair_start(&mut self) -> String {
        self.events.push_back(r#"{"type":"pairing","stage":"awaiting_scan"}"#.to_string());
        r#"{"qr":"LINKWAVE-SIM-4829-1300","mode":"simulated","ttlSeconds":278}"#.to_string()
    }

    fn pair_code(&mut self, code: &str) -> bool {
        let ok = code.len() == 6 && code.chars().all(|c| c.is_ascii_digit());
        if ok {
            self.paired = true;
            self.events.push_back(r#"{"type":"paired","device":"MacBook Pro · 办公室"}"#.to_string());
        }
        ok
    }

    fn send_text(&mut self, chat_id: &str, text: &str) -> String {
        if !self.paired {
            return String::new();
        }
        self.seq += 1;
        let id = format!("sim-{}-{}", self.seq, text.len());
        self.events.push_back(format!(
            r#"{{"type":"sent","id":"{}","chat":"{}"}}"#,
            id, chat_id
        ));
        id
    }

    fn poll_events(&mut self) -> String {
        let drained: Vec<String> = self.events.drain(..).collect();
        format!("[{}]", drained.join(","))
    }

    fn shutdown(&mut self) {
        self.paired = false;
        self.events.clear();
    }
}
