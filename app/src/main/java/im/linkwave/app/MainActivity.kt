package im.linkwave.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import im.linkwave.app.ota.ReleaseInfo
import im.linkwave.app.ota.Updater
import im.linkwave.app.ui.AiAssistantScreen
import im.linkwave.app.ui.AiDigestScreen
import im.linkwave.app.ui.AiReplyScreen
import im.linkwave.app.ui.AiRewriteScreen
import im.linkwave.app.ui.AiTranscriptScreen
import im.linkwave.app.ui.AiTranslateScreen
import im.linkwave.app.ui.CallsScreen
import im.linkwave.app.ui.ChatDetailScreen
import im.linkwave.app.ui.ChatListScreen
import im.linkwave.app.ui.ContactScreen
import im.linkwave.app.ui.DevicesScreen
import im.linkwave.app.ui.LinkwaveTheme
import im.linkwave.app.ui.Lw
import im.linkwave.app.ui.PairCodeScreen
import im.linkwave.app.ui.PairSuccessScreen
import im.linkwave.app.ui.PairingScreen
import im.linkwave.app.ui.ScanScreen
import im.linkwave.app.ui.SettingsScreen
import im.linkwave.app.ui.StatusScreen
import im.linkwave.app.ui.WelcomeScreen
import kotlinx.coroutines.launch

enum class Route { Welcome, Scan, PairCode, Pairing, PairSuccess, Chats, ChatDetail, Calls, Status, Settings, Devices, Contact, AiAssistant, AiReply, AiDigest, AiRewrite, AiTranslate, AiTranscript }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        im.linkwave.app.bridge.WaBridge.init(applicationContext)
        im.linkwave.app.bridge.WaSession.start(applicationContext)
        enableEdgeToEdge()
        setContent {
            // 调试入口：adb shell am start -n im.linkwave.app/.MainActivity --es route chats --ei tab 1
            val routeArg = intent?.getStringExtra("route")
            val tabArg = intent?.getIntExtra("tab", 0) ?: 0
            val start = runCatching { Route.valueOf(routeArg ?: "Welcome") }.getOrDefault(Route.Welcome)
            LinkwaveTheme { LinkwaveApp(start, tabArg) }
        }
    }
}

private data class UpdateUi(
    val info: ReleaseInfo? = null,
    val progress: Int = -1,
    val error: String? = null,
)

@Composable
private fun LinkwaveApp(startRoute: Route = Route.Welcome, startTab: Int = 0) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // 调试路由 Calls/Status/Settings 归一到「聊天骨架 + 对应 Tab」，
    // 保证 Tab 高亮跟随页面（之前这两个分支各画一份、tab 恒为 0）
    val startTabFromRoute = when (startRoute) {
        Route.Calls -> 2
        Route.Status -> 1
        Route.Settings -> 3
        else -> startTab
    }
    var route by remember {
        mutableStateOf(
            when (startRoute) {
                Route.Calls, Route.Status, Route.Settings -> Route.Chats
                else -> startRoute
            },
        )
    }
    var tab by remember { mutableStateOf(startTabFromRoute) }
    var update by remember { mutableStateOf(UpdateUi()) }
    var autoChecked by remember { mutableStateOf(false) }

    fun checkUpdate(manual: Boolean) {
        scope.launch {
            val latest = Updater.checkLatest()
            if (latest != null && Updater.isNewer(latest.version)) {
                update = UpdateUi(info = latest)
            } else if (manual) {
                update = UpdateUi(error = "已是最新版本 v${BuildConfig.VERSION_NAME}")
            }
        }
    }

    LaunchedEffect(Unit) {
        if (!autoChecked) {
            autoChecked = true
            checkUpdate(manual = false)
        }
    }

    BackHandler(enabled = route != Route.Welcome) {
        route = when (route) {
            Route.ChatDetail -> Route.Chats
            Route.AiAssistant, Route.AiReply, Route.AiDigest, Route.AiRewrite, Route.AiTranslate, Route.AiTranscript -> Route.Chats
            Route.Devices -> Route.Settings
            Route.Scan, Route.PairCode, Route.Pairing, Route.PairSuccess -> Route.Welcome
            else -> Route.Chats
        }
    }

    Box(Modifier.fillMaxSize().background(Lw.Bg)) {
        when (route) {
            Route.Welcome -> WelcomeScreen(
                onScan = { route = Route.Scan },
                onCode = { route = Route.PairCode },
            )
            Route.Scan -> ScanScreen(onBack = { route = Route.Welcome }, onCode = { route = Route.PairCode })
            Route.PairCode -> PairCodeScreen(onBack = { route = Route.Welcome }, onLinked = { route = Route.Pairing })
            Route.Pairing -> PairingScreen(onBack = { route = Route.PairCode }, onDone = { route = Route.PairSuccess })
            Route.PairSuccess -> PairSuccessScreen(
                onStart = { tab = 0; route = Route.Chats },
                onDevices = { route = Route.Devices },
            )
            Route.Chats -> if (tab == 0) ChatListScreen(tab, { tab = it; route = Route.Chats }, { route = Route.ChatDetail }, { route = Route.AiAssistant }, { route = Route.Settings })
                else if (tab == 1) StatusScreen(tab, { tab = it; route = Route.Chats })
                else if (tab == 2) CallsScreen(tab, { tab = it; route = Route.Chats })
                else SettingsScreen(tab, { tab = it; route = Route.Chats }, { route = Route.Devices }, { checkUpdate(true) }, BuildConfig.VERSION_NAME)
            Route.ChatDetail -> ChatDetailScreen(
                onBack = { route = Route.Chats },
                onAiTranslate = { route = Route.AiTranslate },
                onAiRewrite = { route = Route.AiRewrite },
            )
            Route.Devices -> DevicesScreen(onBack = { route = Route.Settings })
            Route.Contact -> ContactScreen(onBack = { route = Route.Chats })
            Route.AiAssistant -> AiAssistantScreen(onBack = { route = Route.Chats })
            Route.AiReply -> AiReplyScreen(onBack = { route = Route.Chats })
            Route.AiDigest -> AiDigestScreen(onBack = { route = Route.Chats })
            Route.AiRewrite -> AiRewriteScreen(onBack = { route = Route.Chats })
            Route.AiTranslate -> AiTranslateScreen(onBack = { route = Route.Chats })
            Route.AiTranscript -> AiTranscriptScreen(onBack = { route = Route.Chats })
            // 这三条已归一为「聊天骨架 + Tab」，仅保留分支以保持 when 穷尽
            Route.Calls -> CallsScreen(tab = 2, onTab = { })
            Route.Status -> StatusScreen(tab = 1, onTab = { })
            Route.Settings -> SettingsScreen(tab = 3, onTab = { }, onDevices = { route = Route.Devices }, onCheckUpdate = { checkUpdate(true) }, version = BuildConfig.VERSION_NAME)
        }

        // 更新弹窗
        update.info?.let { info ->
            AlertDialog(
                onDismissRequest = { update = UpdateUi() },
                title = { Text("发现新版本 v${info.version}") },
                text = {
                    Column {
                        Text("当前版本 v${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.bodySmall, color = Lw.Secondary)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            info.notes.ifBlank { "包含稳定性改进与 Liquid Glass 细节优化。" }.take(220),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        if (update.progress >= 0) {
                            Spacer(Modifier.height(12.dp))
                            LinearProgressIndicator(progress = { update.progress / 100f }, modifier = Modifier.fillMaxWidth())
                            Text("下载中 ${update.progress}%", style = MaterialTheme.typography.bodySmall, color = Lw.Secondary)
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        scope.launch {
                            try {
                                update = update.copy(progress = 0)
                                val apk = Updater.download(context, info) { p -> update = update.copy(progress = p) }
                                Updater.install(context, apk)
                            } catch (t: Throwable) {
                                update = update.copy(error = t.message)
                            }
                        }
                    }) { Text("立即更新") }
                },
                dismissButton = { TextButton(onClick = { update = UpdateUi() }) { Text("稍后") } },
            )
        }

        update.error?.let { msg ->
            AlertDialog(
                onDismissRequest = { update = UpdateUi() },
                title = { Text("检查更新") },
                text = { Text(msg) },
                confirmButton = { TextButton(onClick = { update = UpdateUi() }) { Text("好") } },
            )
        }
    }
}
