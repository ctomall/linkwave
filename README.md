# Linkwave · Android

扫码配对即时通讯 App 的原生 Android 实现（Kotlin + Jetpack Compose），设计语言按 Apple HIG 的
Liquid Glass 分层规则落地：**内容层不透明白卡，玻璃只出现在导航 / Tab Bar / 按钮 / 浮层**，
列表内容从悬浮 Tab Bar 下方穿过。

内置 **GitHub Releases OTA**：启动时与「设置 → 检查更新」都会请求
`/repos/{owner}/{repo}/releases/latest`，比较语义化版本，下载 APK 后拉起系统安装器。

## 结构

```
app/                        Android 应用（Compose）
  src/main/java/im/linkwave/app/
    MainActivity.kt         导航 + 更新弹窗
    ui/                     设计系统（Theme/Glass）与 18 个页面
    ota/Updater.kt          GitHub OTA（检查 / 下载 / 安装）
    bridge/WaBridge.kt      Rust 协议桥的 JNI 门面（.so 缺失时自动降级模拟）
bridge/                     Rust crate → liblinkwave_bridge.so
  src/lib.rs                JNI 导出（5 个方法）
  src/protocol.rs           Protocol trait
  src/protocol_sim.rs       本地状态机（默认）
  src/protocol_wa.rs        真实 WhatsApp 协议骨架（feature = "wa"）
.github/workflows/release.yml  打 tag 自动出包并挂到 Release
```

## 本地构建

```powershell
# 1) Rust 桥（NDK 交叉编译）
cd bridge
cargo ndk -t arm64-v8a -t x86_64 -o ../app/src/main/jniLibs build --release

# 2) APK
./gradlew :app:assembleRelease
# 产物：app/build/outputs/apk/release/app-release.apk
```

`local.properties` 里配置 SDK 路径与签名：

```properties
sdk.dir=E:\\dev\\android-sdk
OTA_OWNER=你的GitHub用户名
OTA_REPO=仓库名
```

签名也可用环境变量注入（CI 用这种方式）：
`LINKWAVE_KEYSTORE` / `LINKWAVE_STORE_PASSWORD` / `LINKWAVE_KEY_ALIAS` / `LINKWAVE_KEY_PASSWORD`。

## OTA 怎么跑通

1. 建仓库并推代码，配置 Secrets：`KEYSTORE_BASE64`、`KEYSTORE_PASSWORD`、`KEY_ALIAS`、`KEY_PASSWORD`。
2. 打 tag 触发流水线：`git tag v1.0.1 && git push origin v1.0.1`。
3. 流水线产出 `linkwave-1.0.1.apk` 并挂到该 tag 的 Release。
4. 已装旧版本的设备启动后会提示更新；点「立即更新」→ 下载 → 系统安装器（首次需授权「安装未知应用」）。

> Release 必须是**公开仓库**才能免 token 拉取；私有仓库需要在 App 内配置 PAT，不建议。

## 协议桥现状（重要）

`bridge` 目前实现的是**模拟协议**：配对、发消息、事件轮询都是本地状态机，用于 UI 走查与 CI。
接入真实 WhatsApp 多设备协议需要：

1. 在 `bridge/Cargo.toml` 增加协议库的 git 依赖并打开 `wa` feature；
2. 实现 `protocol_wa.rs` 里的 `pair_start / pair_code / send_text / poll_events`；
3. 在 Android 侧把 `WaBridge` 的调用接到配对页与会话页（当前 UI 走的是 mock 数据）。

⚠️ 合规提醒：使用非官方客户端连接 WhatsApp 违反其服务条款，可能导致账号封禁。
商用请走 WhatsApp Business Platform（Cloud API）官方通道。

## 已验证

- `:app:assembleDebug` / `:app:assembleRelease` 均通过
- `cargo ndk` 产出 `arm64-v8a` 与 `x86_64` 两个 `.so`，已打进 APK（`lib/*/liblinkwave_bridge.so`）
- `apksigner verify` 通过，证书 `CN=Linkwave`
