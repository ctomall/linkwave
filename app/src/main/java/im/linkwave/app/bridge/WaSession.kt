package im.linkwave.app.bridge

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import com.wa.bridge.whatsbridge.NativeBridgeCallback
import com.wa.bridge.whatsbridge.Whatsbridge

/**
 * 把 wupp-replica 的 Rust 协议桥（whatsbridge_rs）接进 Linkwave。
 *
 * - Rust 侧：libwhatsbridge_rs.so（whatsapp-rust 引擎 + JNI 导出）
 * - 事件：原生日志泵线程回调 [NativeBridgeCallback]，这里转成 StateFlow 供 Compose 订阅
 * - 二维码：事件类型 "QR"，payload {"code": "<qr payload>"}
 *
 * ⚠️ 非官方客户端，账号有封禁风险；仅用于自有测试账号。
 */
object WaSession {

    private var started = false

    private val _qr = MutableStateFlow<String?>(null)
    val qr: StateFlow<String?> = _qr

    private val _state = MutableStateFlow("未连接")
    val state: StateFlow<String> = _state

    private val _loggedIn = MutableStateFlow(false)
    val loggedIn: StateFlow<Boolean> = _loggedIn

    fun start(context: Context) {
        if (started) return
        started = true
        try {
            Whatsbridge.initClient(context.filesDir.absolutePath) { type, payload ->
                when (type) {
                    "QR" -> _qr.value = Regex("\"code\"\\s*:\\s*\"([^\"]+)\"").find(payload)?.groupValues?.get(1)
                    "CONNECTION_STATE" -> {
                        _state.value = Regex("\"state\"\\s*:\\s*\"([^\"]+)\"").find(payload)?.groupValues?.get(1) ?: type
                        if (_state.value.contains("CONNECTED")) {
                            _qr.value = null
                            _loggedIn.value = runCatching { Whatsbridge.isLoggedIn() }.getOrDefault(false)
                        }
                    }
                    "PAIR_SUCCESS", "LOGIN_SUCCESS" -> {
                        _qr.value = null
                        _loggedIn.value = true
                        _state.value = "已配对"
                    }
                    "PAIR_ERROR" -> _state.value = "配对失败"
                }
            }
            Whatsbridge.connectClient()
            _state.value = "正在连接…"
        } catch (t: Throwable) {
            _state.value = "协议桥启动失败：${t.message?.take(60)}"
        }
    }

    fun refreshLogin() {
        _loggedIn.value = runCatching { Whatsbridge.isLoggedIn() }.getOrDefault(false)
    }

    fun disconnect() = runCatching { Whatsbridge.disconnectClient() }.let { }
}
