//! Linkwave 协议桥（Rust → JNI）。
//!
//! 职责：把「配对 / 发送 / 事件」收敛成一个稳定 ABI，Android 侧只看到
//! `WaBridge.kt` 里的 native 方法。
//!
//! 默认走 `feature = "wa"`（whatsrust 真实协议）；关掉该 feature 则退回
//! `protocol_sim`（本地状态机），便于无网络/无协议库环境构建。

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

static ENGINE: Lazy<Mutex<Option<Box<dyn Protocol>>>> = Lazy::new(|| Mutex::new(None));

fn with_engine<T>(fallback: T, f: impl FnOnce(&mut dyn Protocol) -> T) -> T {
    let mut guard = match ENGINE.lock() {
        Ok(g) => g,
        Err(_) => return fallback,
    };
    if guard.is_none() {
        *guard = Some(protocol::default_protocol());
    }
    match guard.as_mut() {
        Some(engine) => f(engine.as_mut()),
        None => fallback,
    }
}

fn to_jstring(env: &mut JNIEnv, s: String) -> jstring {
    env.new_string(s)
        .map(|j| j.into_raw())
        .unwrap_or(std::ptr::null_mut())
}

/// 注入可写目录（Android filesDir），并重置引擎以便用新路径打开会话库。
#[no_mangle]
pub extern "system" fn Java_im_linkwave_app_bridge_WaBridge_nativeInit(
    mut env: JNIEnv,
    _class: JClass,
    dir: JString,
) -> jni::sys::jboolean {
    let dir: String = match env.get_string(&dir) {
        Ok(s) => s.into(),
        Err(_) => return 0,
    };
    protocol::set_db_dir(dir);
    if let Ok(mut guard) = ENGINE.lock() {
        if let Some(mut old) = guard.take() {
            old.shutdown();
        }
    }
    1
}

#[no_mangle]
pub extern "system" fn Java_im_linkwave_app_bridge_WaBridge_nativeStartPairing(
    mut env: JNIEnv,
    _class: JClass,
) -> jstring {
    let out = with_engine("{}".to_string(), |e| e.pair_start());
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
    let ok = with_engine(false, |e| e.pair_code(&code));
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
    let out = with_engine(String::new(), |e| e.send_text(&chat, &body));
    to_jstring(&mut env, out)
}

#[no_mangle]
pub extern "system" fn Java_im_linkwave_app_bridge_WaBridge_nativePollEvents(
    mut env: JNIEnv,
    _class: JClass,
) -> jstring {
    let out = with_engine("[]".to_string(), |e| e.poll_events());
    to_jstring(&mut env, out)
}

#[no_mangle]
pub extern "system" fn Java_im_linkwave_app_bridge_WaBridge_nativeShutdown(
    _env: JNIEnv,
    _class: JClass,
) {
    if let Ok(mut guard) = ENGINE.lock() {
        if let Some(mut e) = guard.take() {
            e.shutdown();
        }
    }
}
