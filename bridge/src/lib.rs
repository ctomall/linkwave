//! Linkwave 协议桥（Rust → JNI）。
//!
//! 职责：把「配对 / 发送 / 事件」三件事收敛成一个稳定 ABI，Android 侧只看到
//! `WaBridge.kt` 里的 5 个 native 方法。
//!
//! 当前默认实现是 [`protocol_sim`]（本地状态机，用于 UI 走查与联调）。
//! 接真实 WhatsApp 多设备协议时：
//!   1. 在 Cargo.toml 打开 `wa` feature 并引入协议库（git 依赖）；
//!   2. 实现 `protocol::Protocol` 的 `pair_start / pair_code / send_text / poll_events`；
//!   3. 用 `cfg(feature = "wa")` 把 `Engine::new()` 切到真实实现。
//!
//! ⚠️ 合规提醒：非官方客户端违反 WhatsApp 服务条款，可能导致账号封禁。启用前请自行评估。

mod protocol;
#[cfg(not(feature = "wa"))]
mod protocol_sim;
#[cfg(feature = "wa")]
mod protocol_wa;

use jni::objects::{JClass, JString};
use jni::sys::jstring;
use jni::JNIEnv;
use once_cell::sync::Lazy;
use std::sync::Mutex;

use protocol::Protocol;

static ENGINE: Lazy<Mutex<Box<dyn Protocol>>> = Lazy::new(|| Mutex::new(protocol::default_protocol()));

fn to_jstring(env: &mut JNIEnv, s: String) -> jstring {
    env.new_string(s)
        .map(|j| j.into_raw())
        .unwrap_or(std::ptr::null_mut())
}

#[no_mangle]
pub extern "system" fn Java_im_linkwave_app_bridge_WaBridge_nativeStartPairing(
    mut env: JNIEnv,
    _class: JClass,
) -> jstring {
    let out = ENGINE
        .lock()
        .map(|mut e| e.pair_start())
        .unwrap_or_else(|_| "{\"error\":\"bridge poisoned\"}".to_string());
    to_jstring(&mut env, out)
}

#[no_mangle]
pub extern "system" fn Java_im_linkwave_app_bridge_WaBridge_nativeSubmitPairingCode(
    mut env: JNIEnv,
    _class: JClass,
    code: JString,
) -> jni::sys::jboolean {
    let code: String = match env.get_string(&code) {
        Ok(s) => s.into(),
        Err(_) => return 0,
    };
    let ok = ENGINE.lock().map(|mut e| e.pair_code(&code)).unwrap_or(false);
    if ok { 1 } else { 0 }
}

#[no_mangle]
pub extern "system" fn Java_im_linkwave_app_bridge_WaBridge_nativeSendText(
    mut env: JNIEnv,
    _class: JClass,
    chat_id: JString,
    text: JString,
) -> jstring {
    let chat: String = env.get_string(&chat_id).map(|s| s.into()).unwrap_or_default();
    let body: String = env.get_string(&text).map(|s| s.into()).unwrap_or_default();
    let out = ENGINE
        .lock()
        .map(|mut e| e.send_text(&chat, &body))
        .unwrap_or_else(|_| "".to_string());
    to_jstring(&mut env, out)
}

#[no_mangle]
pub extern "system" fn Java_im_linkwave_app_bridge_WaBridge_nativePollEvents(
    mut env: JNIEnv,
    _class: JClass,
) -> jstring {
    let out = ENGINE
        .lock()
        .map(|mut e| e.poll_events())
        .unwrap_or_else(|_| "[]".to_string());
    to_jstring(&mut env, out)
}

#[no_mangle]
pub extern "system" fn Java_im_linkwave_app_bridge_WaBridge_nativeShutdown(
    _env: JNIEnv,
    _class: JClass,
) {
    if let Ok(mut e) = ENGINE.lock() {
        e.shutdown();
    }
}
