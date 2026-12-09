package im.linkwave.app.bridge

import android.content.Context

/**
 * WhatsApp 协议桥（Rust + JNI）的 Kotlin 侧门面。
 *
 * Rust 侧实现在 ../../../../../bridge（cargo crate，默认启用 `wa` feature），
 * 通过 cargo-ndk 交叉编译成 liblinkwave_bridge.so，打进 jniLibs。
 * 未打包 .so 时自动降级为模拟实现，UI 仍可完整走通。
 */
object WaBridge {

    private var loaded = false
    private var nativeFailure: String? = null
    private var initialised = false

    val isNative: Boolean get() = loaded

    fun statusLine(): String = when {
        loaded -> "Rust 协议桥已加载（whatsrust）"
        nativeFailure != null -> "Rust 协议桥未加载：$nativeFailure"
        else -> "Rust 协议桥未加载：使用模拟实现"
    }

    init {
        loaded = try {
            System.loadLibrary("linkwave_bridge")
            true
        } catch (t: Throwable) {
            nativeFailure = t.message?.take(80)
            false
        }
    }

    /** 注入可写目录（filesDir），Rust 侧用它存放 WhatsApp 会话库 */
    fun init(context: Context) {
        if (!loaded || initialised) return
        initialised = try {
            nativeInit(context.filesDir.absolutePath) != 0.toByte()
        } catch (t: Throwable) {
            nativeFailure = t.message?.take(80)
            false
        }
    }

    /** 生成配对二维码；返回 JSON 字符串 */
    fun startPairing(): String =
        if (loaded) nativeStartPairing() else """{"mode":"simulated"}"""

    /** 提交配对码 / 手机号 */
    fun submitPairingCode(code: String): Boolean =
        if (loaded) nativeSubmitPairingCode(code) else code.length == 6

    fun sendText(chatId: String, text: String): String =
        if (loaded) nativeSendText(chatId, text) else "sim-${System.currentTimeMillis()}"

    fun pollEvents(): String = if (loaded) nativePollEvents() else "[]"

    /** 从事件流里取最新的二维码 payload（无则返回 null） */
    fun pollQrPayload(): String? {
        val json = pollEvents()
        val m = Regex("\"type\":\"qr\",\"payload\":\"([^\"]+)\"").find(json) ?: return null
        return m.groupValues[1]
    }

    fun shutdown() {
        if (loaded) nativeShutdown()
    }

    private external fun nativeInit(dir: String): Byte
    private external fun nativeStartPairing(): String
    private external fun nativeSubmitPairingCode(code: String): Boolean
    private external fun nativeSendText(chatId: String, text: String): String
    private external fun nativePollEvents(): String
    private external fun nativeShutdown()
}
