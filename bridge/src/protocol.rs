//! 协议引擎的稳定接口。真实实现与模拟实现都实现这个 trait。

pub trait Protocol: Send {
    /// 开始配对，返回 JSON：{"qr":"...","mode":"..."} 或 {"pairingCode":"..."}
    fn pair_start(&mut self) -> String;
    /// 提交配对码 / 手机号确认
    fn pair_code(&mut self, code: &str) -> bool;
    /// 发送文本，返回消息 id（失败返回空串）
    fn send_text(&mut self, chat_id: &str, text: &str) -> String;
    /// 拉取事件，返回 JSON 数组字符串
    fn poll_events(&mut self) -> String;
    /// 释放连接
    fn shutdown(&mut self);
}

static DB_DIR: once_cell::sync::OnceCell<String> = once_cell::sync::OnceCell::new();

/// Android 侧在启动时注入可写目录（通常是 filesDir），用于存放 SQLite 会话库。
pub fn set_db_dir(dir: String) {
    let _ = DB_DIR.set(dir);
}

pub fn db_dir() -> String {
    DB_DIR.get().cloned().unwrap_or_else(|| ".".to_string())
}

#[cfg(not(feature = "wa"))]
pub fn default_protocol() -> Box<dyn Protocol> {
    Box::new(crate::protocol_sim::SimProtocol::new())
}

#[cfg(feature = "wa")]
pub fn default_protocol() -> Box<dyn Protocol> {
    Box::new(crate::protocol_wa::WaProtocol::new())
}
