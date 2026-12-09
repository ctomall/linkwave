//! 协议引擎的稳定接口。真实实现与模拟实现都实现这个 trait。

pub trait Protocol: Send {
    /// 开始配对，返回 JSON：{"qr":"...","mode":"..."} 或 {"pairingCode":"..."}
    fn pair_start(&mut self) -> String;
    /// 提交 6 位配对码 / 确认扫码
    fn pair_code(&mut self, code: &str) -> bool;
    /// 发送文本，返回消息 id（失败返回空串）
    fn send_text(&mut self, chat_id: &str, text: &str) -> String;
    /// 拉取事件，返回 JSON 数组字符串
    fn poll_events(&mut self) -> String;
    /// 释放连接
    fn shutdown(&mut self);
}

#[cfg(not(feature = "wa"))]
pub fn default_protocol() -> Box<dyn Protocol> {
    Box::new(crate::protocol_sim::SimProtocol::new())
}

#[cfg(feature = "wa")]
pub fn default_protocol() -> Box<dyn Protocol> {
    Box::new(crate::protocol_wa::WaProtocol::new())
}
