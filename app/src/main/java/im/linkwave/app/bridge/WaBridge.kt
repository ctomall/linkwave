package im.linkwave.app.bridge

/**
 * WhatsApp 协议桥（Rust + JNI）的 Kotlin 侧门面。
 *
 * Rust 侧实现在 ../../../../../bridge（cargo crate），通过 cargo-ndk 交叉编译成
 * liblinkwave_bridge.so，打进 app/src/main/jniLibs/<abi>/。
 * 未打包 .so 时（例如本地未装 Rust 工具链）自动降级为模拟实现，UI 仍可完整走通。
 */
object WaBridge {

    private var loaded = false
    private var nativeFailure: String? = null

    val isNative: Boolean get() = loaded

    fun statusLine(): String = when {
        loaded -> "Rust 协议桥已加载"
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

    /** 生成配对二维码内容；返回 JSON 字符串 */
    fun startPairing(): String =
        if (loaded) nativeStartPairing() else """{"qr":"LINKWAVE-SIM-4829-1300","mode":"simulated"}"""

    /** 提交 6 位配对码 */
    fun submitPairingCode(code: String): Boolean =
        if (loaded) nativeSubmitPairingCode(code) else code.length == 6

    /** 发送文本；返回消息 id */
    fun sendText(chatId: String, text: String): String =
        if (loaded) nativeSendText(chatId, text) else "sim-${System.currentTimeMillis()}"

    /** 拉取事件（长轮询），返回 JSON 数组 */
    fun pollEvents(): String =
        if (loaded) nativePollEvents() else "[]"

    fun shutdown() {
        if (loaded) nativeShutdown()
    }

    private external fun nativeStartPairing(): String
    private external fun nativeSubmitPairingCode(code: String): Boolean
    private external fun nativeSendText(chatId: String, text: String): String
    private external fun nativePollEvents(): String
    private external fun nativeShutdown()
}
