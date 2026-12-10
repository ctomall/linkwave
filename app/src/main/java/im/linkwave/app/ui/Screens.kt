package im.linkwave.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Computer
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import im.linkwave.app.BuildConfig
import im.linkwave.app.data.Mock

/* ---------------- 通用外壳 ---------------- */

@Composable
fun ScreenScaffold(
    title: String,
    big: Boolean = true,
    onBack: (() -> Unit)? = null,
    tabIndex: Int? = null,
    onTab: (Int) -> Unit = {},
    trailing: @Composable () -> Unit = {},
    content: @Composable () -> Unit,
) {
    Box(Modifier.fillMaxSize().background(Lw.BgBrush).statusBarsPadding()) {
        // 背景采样层：内容被录成一份 display list，玻璃块按坐标重放并模糊
        val backdropLayer = androidx.compose.ui.graphics.rememberGraphicsLayer()
        val backdrop = androidx.compose.runtime.remember(backdropLayer) { LwBackdrop(backdropLayer) }

        androidx.compose.runtime.CompositionLocalProvider(LocalLwBackdrop provides backdrop) {
            Box(
                Modifier.fillMaxSize().lwBackdropSource(backdrop),
            ) {
                Column(Modifier.fillMaxSize()) {
                    if (big) {
                        Row(
                            Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                title,
                                style = MaterialTheme.typography.displayLarge,
                                color = Lw.Label,
                                modifier = Modifier.weight(1f),
                            )
                            trailing()
                        }
                    } else {
                        Spacer(Modifier.height(58.dp))   // 给悬浮导航胶囊让位，内容从它下面穿过
                    }
                    Box(Modifier.weight(1f)) { content() }
                }
            }
            if (!big) {
                GlassNavBar(title = title, onBack = onBack, modifier = Modifier.align(Alignment.TopCenter)) {
                    trailing()
                }
            }
            if (tabIndex != null) {
                GlassTabBar(selected = tabIndex, onSelect = onTab, modifier = Modifier.align(Alignment.BottomCenter))
            }
        }
    }
}

/* ---------------- 1 欢迎 ---------------- */

@Composable
fun WelcomeScreen(onScan: () -> Unit, onCode: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(Lw.BgBrush).padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(72.dp))
        GlassSurface(modifier = Modifier.size(84.dp), radiusDp = 24) {
            Text("~", color = Lw.Blue, style = MaterialTheme.typography.displayLarge)
        }
        Spacer(Modifier.height(24.dp))
        Text("Linkwave", style = MaterialTheme.typography.displayLarge, color = Lw.Label)
        Text(
            "扫码即连，纯粹私密的即时通讯",
            style = MaterialTheme.typography.bodyMedium,
            color = Lw.Secondary,
            modifier = Modifier.padding(top = 6.dp, bottom = 28.dp),
        )
        FeatureCard("秒级扫码配对", "无需手机号或繁琐注册，扫电脑上的二维码即可建立加密通道。", Icons.Outlined.QrCodeScanner)
        Spacer(Modifier.height(12.dp))
        FeatureCard("端到端本地密钥", "会话密钥仅保存在已授权设备，云端零留存聊天明文。", Icons.Outlined.Lock)
        Spacer(Modifier.height(12.dp))
        FeatureCard("轻量 AI 协作", "未读速览、智能改写、双语翻译与语音转写，随叫随到。", Icons.Outlined.AutoAwesome)
        Spacer(Modifier.weight(1f))
        PrimaryPill("开始扫码配对", onScan, Modifier.fillMaxWidth())
        Spacer(Modifier.height(10.dp))
        GlassPill("输入 6 位配对码", onCode, Modifier.fillMaxWidth())
        Text(
            "版本 ${BuildConfig.VERSION_NAME}",
            style = MaterialTheme.typography.bodySmall,
            color = Lw.Secondary,
            modifier = Modifier.padding(vertical = 18.dp),
        )
    }
}

@Composable
private fun FeatureCard(title: String, body: String, icon: ImageVector) {
    ContentCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                Modifier.size(40.dp).clip(CircleShape).background(Color(0xFFEDEFF5)),
                contentAlignment = Alignment.Center,
            ) { Icon(icon, null, tint = Lw.IconTint, modifier = Modifier.size(20.dp)) }
            Spacer(Modifier.width(14.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium, color = Lw.Label)
                Spacer(Modifier.height(4.dp))
                Text(body, style = MaterialTheme.typography.bodySmall, color = Lw.Secondary)
            }
        }
    }
}

/* ---------------- 2 扫码 ---------------- */

@Composable
fun ScanScreen(onBack: () -> Unit, onCode: () -> Unit) {
    // 深色页面：状态栏图标临时切浅色，退出时还原
    val view = androidx.compose.ui.platform.LocalView.current
    androidx.compose.runtime.DisposableEffect(Unit) {
        val activity = view.context as? android.app.Activity
        val controller = activity?.let { androidx.core.view.WindowCompat.getInsetsController(it.window, view) }
        val previous = controller?.isAppearanceLightStatusBars
        controller?.isAppearanceLightStatusBars = false
        onDispose { if (previous != null) controller?.isAppearanceLightStatusBars = previous }
    }

    val qrState by im.linkwave.app.bridge.WaSession.qr.collectAsState()
    val statusState by im.linkwave.app.bridge.WaSession.state.collectAsState()
    val payload = qrState
    val status = if (payload != null) "用手机 WhatsApp「关联设备」扫描此二维码" else statusState

    Column(Modifier.fillMaxSize().background(Color(0xFF0A0A0C))) {
        Spacer(Modifier.height(36.dp))
        GlassNavBar(title = "扫码配对", big = false, dark = true, onBack = onBack) {
            Icon(Icons.Outlined.QrCodeScanner, "手电筒", tint = Color.White, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.weight(1f))
        ScanFrame(Modifier.align(Alignment.CenterHorizontally)) {
            val qr = payload
            if (qr != null) {
                val bmpState = remember(qr) { androidx.compose.runtime.mutableStateOf<androidx.compose.ui.graphics.ImageBitmap?>(null) }
                androidx.compose.runtime.LaunchedEffect(qr) {
                    bmpState.value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                        im.linkwave.app.ui.qrBitmap(qr, 200)
                    }
                }
                val bmp = bmpState.value
                if (bmp != null) {
                    androidx.compose.foundation.Image(
                        bitmap = bmp,
                        contentDescription = "配对二维码",
                        modifier = Modifier.size(200.dp).background(Color.White).padding(8.dp),
                    )
                }
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Outlined.QrCodeScanner, null, tint = Color.White.copy(0.55f), modifier = Modifier.size(72.dp))
                    Spacer(Modifier.height(10.dp))
                    androidx.compose.material3.CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = Color.White,
                        strokeWidth = 2.dp,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "正在向电脑端申请二维码…",
                        color = Color.White.copy(0.7f),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        if (payload != null) {
            Text(
                status,
                color = Color.White.copy(0.9f),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
            )
        }
        Spacer(Modifier.weight(1f))
        Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            GlassPill("我的二维码", {}, Modifier.weight(1f))
            PrimaryPill("输入配对码", onCode, Modifier.weight(1f))
        }
        Spacer(Modifier.height(16.dp))
    }
}

/** 把二维码 payload 渲染成位图（ZXing） */
fun qrBitmap(payload: String, size: Int): androidx.compose.ui.graphics.ImageBitmap? = try {
    val hints = mapOf(
        com.google.zxing.EncodeHintType.MARGIN to 1,
        com.google.zxing.EncodeHintType.CHARACTER_SET to "UTF-8",
    )
    val matrix = com.google.zxing.qrcode.QRCodeWriter()
        .encode(payload, com.google.zxing.BarcodeFormat.QR_CODE, size, size, hints)
    val bmp = android.graphics.Bitmap.createBitmap(size, size, android.graphics.Bitmap.Config.ARGB_8888)
    for (x in 0 until size) {
        for (y in 0 until size) {
            bmp.setPixel(x, y, if (matrix[x, y]) android.graphics.Color.BLACK else android.graphics.Color.WHITE)
        }
    }
    bmp.asImageBitmap()
} catch (t: Throwable) {
    null
}

/* ---------------- 3 配对码 ---------------- */

@Composable
fun PairCodeScreen(onBack: () -> Unit, onLinked: () -> Unit) {
    var code by remember { mutableStateOf("4829") }
    Column(Modifier.fillMaxSize().background(Lw.BgBrush)) {
        Spacer(Modifier.height(36.dp))
        GlassNavBar(title = "输入配对码", big = false, onBack = onBack)
        Spacer(Modifier.height(8.dp))
        ContentCard(Modifier.padding(horizontal = 16.dp).fillMaxWidth()) {
            Column {
                Text("手机号码", style = MaterialTheme.typography.bodySmall, color = Lw.Secondary)
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("+86", style = MaterialTheme.typography.titleMedium, color = Lw.Label)
                    Spacer(Modifier.width(10.dp))
                    Text("138 0013 4200", style = MaterialTheme.typography.titleMedium, color = Lw.Label)
                }
                Spacer(Modifier.height(18.dp))
                Text("输入电脑端显示的 6 位配对码", style = MaterialTheme.typography.bodySmall, color = Lw.Secondary)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(6) { i ->
                        val ch = code.getOrNull(i)?.toString() ?: ""
                        Box(
                            Modifier.weight(1f).height(52.dp).clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFF3F4F8))
                                .border(1.dp, if (ch.isEmpty() && i == code.length) Lw.Blue else Color(0x1A000000), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center,
                        ) { Text(ch, style = MaterialTheme.typography.titleLarge, color = Lw.Label) }
                    }
                }
                Text("当前配对码 04:38 后失效", style = MaterialTheme.typography.bodySmall, color = Lw.Secondary, modifier = Modifier.padding(top = 10.dp))
                Spacer(Modifier.height(18.dp))
                PrimaryPill("链接设备并同步", onLinked, Modifier.fillMaxWidth())
            }
        }
        Spacer(Modifier.weight(1f))
        Keypad(onDigit = { if (code.length < 6) code += it }, onClear = { if (code.isNotEmpty()) code = code.dropLast(1) })
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun Keypad(onDigit: (Char) -> Unit, onClear: () -> Unit) {
    val rows = listOf("123", "456", "789", "0")
    Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { d ->
                    Box(
                        Modifier.weight(1f).height(56.dp).clip(RoundedCornerShape(16.dp))
                            .background(Color.White).clickable { onDigit(d) },
                        contentAlignment = Alignment.Center,
                    ) { Text(d.toString(), style = MaterialTheme.typography.titleLarge, color = Lw.Label) }
                }
                if (row.length == 1) {
                    Box(
                        Modifier.weight(1f).height(56.dp).clip(RoundedCornerShape(16.dp))
                            .background(Color.White).clickable { onClear() },
                        contentAlignment = Alignment.Center,
                    ) { Text("DEL", style = MaterialTheme.typography.bodyMedium, color = Lw.Secondary) }
                }
            }
        }
    }
}

/* ---------------- 4/5 配对中 / 成功 ---------------- */

@Composable
fun PairingScreen(onBack: () -> Unit, onDone: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Lw.BgBrush)) {
        Spacer(Modifier.height(36.dp))
        GlassNavBar(title = "建立安全通道", big = false, onBack = onBack)
        Spacer(Modifier.height(10.dp))
        ContentCard(Modifier.padding(horizontal = 16.dp).fillMaxWidth()) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Smartphone, null, tint = Lw.Blue, modifier = Modifier.size(40.dp))
                    Spacer(Modifier.width(40.dp))
                    Icon(Icons.Outlined.Computer, null, tint = Lw.Blue, modifier = Modifier.size(40.dp))
                }
                Spacer(Modifier.height(16.dp))
                StepRow("1 验证设备身份", "已完成", true)
                StepRow("2 交换临时配对密钥", "进行中", false)
                StepRow("3 同步最近 30 天会话记录", "等待中", false)
                Spacer(Modifier.height(16.dp))
                PrimaryPill("继续", onDone, Modifier.fillMaxWidth())
            }
        }
        Spacer(Modifier.weight(1f))
        Text(
            "请保持两端设备联网，Linkwave 会在后台完成同步",
            style = MaterialTheme.typography.bodySmall,
            color = Lw.Secondary,
            modifier = Modifier.padding(horizontal = 24.dp),
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun StepRow(title: String, state: String, done: Boolean) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(18.dp).clip(CircleShape).background(if (done) Lw.Blue else Color(0xFFE7E8EE)),
            contentAlignment = Alignment.Center,
        ) { if (done) Icon(Icons.Outlined.Check, null, tint = Color.White, modifier = Modifier.size(12.dp)) }
        Spacer(Modifier.width(10.dp))
        Text(title, style = MaterialTheme.typography.bodyLarge, color = Lw.Label, modifier = Modifier.weight(1f))
        Text(state, style = MaterialTheme.typography.bodySmall, color = if (done) Lw.Blue else Lw.Secondary)
    }
}

@Composable
fun PairSuccessScreen(onStart: () -> Unit, onDevices: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Lw.BgBrush)) {
        Spacer(Modifier.height(36.dp))
        GlassNavBar(title = "配对完成", big = false)
        Spacer(Modifier.height(10.dp))
        ContentCard(Modifier.padding(horizontal = 16.dp).fillMaxWidth()) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(64.dp).clip(CircleShape).background(Lw.Blue), contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.Check, null, tint = Color.White, modifier = Modifier.size(34.dp))
                }
                Spacer(Modifier.height(14.dp))
                Text("设备已安全连接", style = MaterialTheme.typography.titleLarge, color = Lw.Label)
                Text(
                    "已同步 12 个会话与 48 条联系人，所有消息仍只保存在你的设备上",
                    style = MaterialTheme.typography.bodySmall, color = Lw.Secondary, textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(16.dp))
                InfoRow("已配对设备", "MacBook Pro · 办公室")
                InfoRow("链接方式", "端到端加密")
                InfoRow("同步范围", "最近 30 天会话")
                InfoRow("安全码", "LW-8842-91QIA-3F7C")
            }
        }
        Spacer(Modifier.weight(1f))
        PrimaryPill("进入聊天列表", onStart, Modifier.padding(horizontal = 16.dp).fillMaxWidth())
        Spacer(Modifier.height(10.dp))
        GlassPill("管理已连接的设备", onDevices, Modifier.padding(horizontal = 16.dp).fillMaxWidth())
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun InfoRow(k: String, v: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text(k, style = MaterialTheme.typography.bodyMedium, color = Lw.Secondary, modifier = Modifier.weight(1f))
        Text(v, style = MaterialTheme.typography.bodyMedium, color = Lw.Label)
    }
}

/* ---------------- 6 聊天列表 ---------------- */

@Composable
fun ChatListScreen(tab: Int, onTab: (Int) -> Unit, onOpenChat: () -> Unit, onAi: () -> Unit, onSettings: () -> Unit) {
    ScreenScaffold(
        title = "聊天", tabIndex = tab, onTab = onTab,
        trailing = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassIconButton(Icons.Outlined.AutoAwesome, "AI", onAi)
                GlassIconButton(Icons.Outlined.Add, "新建", onSettings)
            }
        },
    ) {
        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            Spacer(Modifier.height(8.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Lw.Surface2),
            ) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Search, null, tint = Lw.Secondary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("搜索对话、联系人或关键字", style = MaterialTheme.typography.bodyLarge, color = Lw.Secondary)
                }
            }
            Spacer(Modifier.height(10.dp))
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Lw.Card),
            ) {
                LazyColumn(contentPadding = PaddingValues(bottom = 8.dp)) {
                    items(Mock.chats) { row ->
                        Row(
                            Modifier.fillMaxWidth().clickable { onOpenChat() }
                                .padding(horizontal = 14.dp, vertical = LwSpace.xs.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Avatar(row.name, 40)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(row.name, style = MaterialTheme.typography.titleMedium, color = Lw.Label, modifier = Modifier.weight(1f))
                                    Text(row.time, style = MaterialTheme.typography.bodySmall, color = Lw.Secondary)
                                }
                                Spacer(Modifier.height(3.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(row.preview, style = MaterialTheme.typography.bodySmall, color = Lw.Secondary, modifier = Modifier.weight(1f))
                                    if (row.unread > 0) {
                                        Box(
                                            Modifier.padding(start = 8.dp).size(18.dp).clip(CircleShape).background(Lw.Blue),
                                            contentAlignment = Alignment.Center,
                                        ) { Text(row.unread.toString(), color = Color.White, style = MaterialTheme.typography.labelSmall) }
                                    }
                                }
                            }
                        }
                        Hairline(startInset = 66, endInset = 16)
                    }
                }
            }
        }
    }
}

/* ---------------- 7 会话详情 ---------------- */

@Composable
fun ChatDetailScreen(onBack: () -> Unit, onAiTranslate: () -> Unit, onAiRewrite: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Lw.BgBrush)) {
        Spacer(Modifier.height(36.dp))
        GlassNavBar(title = "林知夏", big = false, onBack = onBack) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                GlassIconButton(Icons.Outlined.Language, "翻译", onAiTranslate)
                GlassIconButton(Icons.Outlined.AutoAwesome, "改写", onAiRewrite)
            }
        }
        LazyColumn(contentPadding = PaddingValues(bottom = 96.dp), modifier = Modifier.weight(1f).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                Text(
                    "今天 09:16", style = MaterialTheme.typography.bodySmall, color = Lw.Secondary,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), textAlign = TextAlign.Center,
                )
            }
            itemsIndexed(Mock.messages) { i, m ->
                val prevSame = i > 0 && Mock.messages[i - 1].mine == m.mine
                BubbleRow(m = m, topGap = if (prevSame) 3 else 16, groupedTop = prevSame)
            }
        }
        Row(
            Modifier.fillMaxWidth().imePadding().padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GlassSurface(Modifier.weight(1f)) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Add, null, tint = Lw.Secondary, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Text("发送加密消息…", style = MaterialTheme.typography.bodyLarge, color = Lw.Secondary, modifier = Modifier.weight(1f))
                    Icon(Icons.Outlined.Mic, null, tint = Lw.Secondary, modifier = Modifier.size(20.dp))
                }
            }
            Spacer(Modifier.width(8.dp))
            Box(Modifier.size(44.dp).clip(CircleShape).background(Lw.Blue), contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.ArrowUpward, null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun BubbleRow(m: im.linkwave.app.data.Message, topGap: Int = 16, groupedTop: Boolean = false) {
    val shape = if (groupedTop) {
        RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 18.dp, bottomEnd = 18.dp)
    } else {
        RoundedCornerShape(18.dp)
    }
    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = if (m.mine) Alignment.End else Alignment.Start,
    ) {
        Box(
            Modifier
                .padding(top = topGap.dp)
                .widthIn(max = 310.dp)
                .clip(shape)
                .background(if (m.mine) Lw.BlueBubble else Lw.Card)
                .padding(horizontal = 14.dp, vertical = 10.dp),
        ) {
            when {
                m.voice != null -> Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.PlayArrow, null, tint = if (m.mine) Color.White else Lw.Blue, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Waveform(Modifier.weight(1f).height(20.dp), color = if (m.mine) Color.White else Lw.Secondary)
                    Spacer(Modifier.width(8.dp))
                    Text(m.voice, style = MaterialTheme.typography.bodySmall, color = if (m.mine) Color.White.copy(0.85f) else Lw.Secondary)
                }
                m.file != null -> Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Description, null, tint = if (m.mine) Color.White else Lw.Blue, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(m.text, style = MaterialTheme.typography.titleMedium, color = if (m.mine) Color.White else Lw.Label)
                        Text(m.file, style = MaterialTheme.typography.bodySmall, color = if (m.mine) Color.White.copy(0.85f) else Lw.Secondary)
                    }
                }
                else -> Text(m.text, style = MaterialTheme.typography.bodyLarge, color = if (m.mine) Color.White else Lw.Label)
            }
        }
        // 时间戳移出气泡，13sp 次级灰，不再吃掉气泡高度
        Text(
            m.time + if (m.mine) " · 已读" else "",
            style = MaterialTheme.typography.bodySmall,
            color = Lw.Secondary,
            modifier = Modifier.padding(top = 3.dp, start = 4.dp, end = 4.dp, bottom = 2.dp),
        )
    }
}

/* ---------------- 8 通话 ---------------- */

@Composable
fun CallsScreen(tab: Int, onTab: (Int) -> Unit) {
    ScreenScaffold(title = "通话", tabIndex = tab, onTab = onTab) {
        LazyColumn(contentPadding = PaddingValues(bottom = 96.dp), modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            item {
                Spacer(Modifier.height(8.dp))
                ContentCard(Modifier.fillMaxWidth()) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Avatar("林知夏", 48)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text("林知夏 · 通话中", style = MaterialTheme.typography.titleMedium, color = Lw.Label)
                                Text("端到端加密 · 04:12", style = MaterialTheme.typography.bodySmall, color = Lw.Secondary)
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("静音", "免提", "视频").forEach { SecondaryPill(it, {}, Modifier.weight(1f), compact = true) }
                            Box(
                                Modifier.weight(1f).heightIn(min = 40.dp).clip(RoundedCornerShape(Lw.RadiusPill.dp)).background(Lw.Red).clickable { }.padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center,
                            ) { Text("挂断", color = Color.White, style = MaterialTheme.typography.titleMedium) }
                        }
                    }
                }
                SectionLabel("今天")
            }
            item {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Lw.Card),
                ) {
                    Mock.calls.forEach { c ->
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = LwSpace.xs.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Avatar(c.name, 40)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(c.name, style = MaterialTheme.typography.titleMedium, color = Lw.Label)
                                Text(c.kind, style = MaterialTheme.typography.bodySmall, color = if (c.missed) Lw.Red else Lw.Secondary)
                            }
                            Text(c.time, style = MaterialTheme.typography.bodySmall, color = Lw.Secondary)
                        }
                        Hairline(startInset = 66, endInset = 16)
                    }
                }
            }
        }
    }
}

/* ---------------- 9 状态 ---------------- */

@Composable
fun StatusScreen(tab: Int, onTab: (Int) -> Unit) {
    ScreenScaffold(title = "状态", tabIndex = tab, onTab = onTab) {
        LazyColumn(contentPadding = PaddingValues(bottom = 96.dp), modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            item {
                Spacer(Modifier.height(8.dp))
                ContentCard(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Avatar("张知夏", 48)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("我的状态", style = MaterialTheme.typography.titleMedium, color = Lw.Label)
                            Text("点击发布文字或今日动态（24 小时后自动隐藏）", style = MaterialTheme.typography.bodySmall, color = Lw.Secondary)
                        }
                    }
                }
                SectionLabel("最近更新")
            }
            item {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Lw.Card),
                ) {
                    Mock.statuses.forEach { s ->
                        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp)) {
                            Box(Modifier.size(44.dp).clip(CircleShape).border(2.dp, Lw.Blue, CircleShape), contentAlignment = Alignment.Center) {
                                Avatar(s.name, 36)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Row {
                                    Text(s.name, style = MaterialTheme.typography.titleMedium, color = Lw.Label, modifier = Modifier.weight(1f))
                                    Text(s.ago, style = MaterialTheme.typography.bodySmall, color = Lw.Secondary)
                                }
                                Text(s.text, style = MaterialTheme.typography.bodySmall, color = Lw.Secondary)
                            }
                        }
                        Hairline(startInset = 66, endInset = 16)
                    }
                }
            }
        }
    }
}

/* ---------------- 10 设置 ---------------- */

@Composable
fun SettingsScreen(
    tab: Int,
    onTab: (Int) -> Unit,
    onDevices: () -> Unit,
    onCheckUpdate: () -> Unit,
    version: String,
) {
    ScreenScaffold(title = "设置", tabIndex = tab, onTab = onTab) {
        LazyColumn(contentPadding = PaddingValues(bottom = 96.dp), modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            item {
                Spacer(Modifier.height(8.dp))
                ContentCard(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Avatar("张知夏", 52)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("张知夏", style = MaterialTheme.typography.titleLarge, color = Lw.Label)
                            Text("+86 138 0013 4200", style = MaterialTheme.typography.bodySmall, color = Lw.Secondary)
                            Text("保持热爱，随时连线", style = MaterialTheme.typography.bodySmall, color = Lw.IconTint)
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                ContentCard(Modifier.fillMaxWidth()) {
                    Column {
                        SettingRow("已连接的设备", "2 台", Icons.Outlined.Computer, onDevices)
                        Hairline(startInset = 66, endInset = 16)
                        SettingRow("扫码配对与授权", null, Icons.Outlined.QrCodeScanner) {}
                        Hairline(startInset = 66, endInset = 16)
                        SettingRow("隐私与端到端加密", null, Icons.Outlined.Shield) {}
                        Hairline(startInset = 66, endInset = 16)
                        SettingRow("通知与声音", null, Icons.Outlined.Notifications) {}
                        Hairline(startInset = 66, endInset = 16)
                        SettingRow("外观与显示", null, Icons.Outlined.Palette) {}
                        Hairline(startInset = 66, endInset = 16)
                        SettingRow("检查更新", "v$version", Icons.Outlined.Settings, onCheckUpdate)
                    }
                }
                Spacer(Modifier.height(14.dp))
                ContentCard(Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth().heightIn(min = 44.dp).clickable { }, horizontalArrangement = Arrangement.Center) {
                        Icon(Icons.Outlined.Delete, null, tint = Lw.Red, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("清除本地聊天记录", color = Lw.Red, style = MaterialTheme.typography.titleMedium)
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun SettingRow(title: String, value: String?, icon: ImageVector, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = LwSize.rowSingle.dp).clickable { onClick() }.padding(vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = Lw.IconTint, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(title, style = MaterialTheme.typography.bodyLarge, color = Lw.Label, modifier = Modifier.weight(1f))
        if (value != null) Text(value, style = MaterialTheme.typography.bodySmall, color = Lw.Secondary)
        Icon(Icons.Outlined.ChevronRight, null, tint = Lw.Tertiary, modifier = Modifier.size(20.dp))
    }
}

/* ---------------- 11/12 设备与联系人 ---------------- */

@Composable
fun DevicesScreen(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Lw.BgBrush).statusBarsPadding().navigationBarsPadding()) {
        GlassNavBar(title = "已连接的设备", big = false, onBack = onBack)
        LazyColumn(contentPadding = PaddingValues(bottom = 96.dp), modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            item {
                Spacer(Modifier.height(8.dp))
                ContentCard(Modifier.fillMaxWidth()) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Outlined.Computer, null, tint = Lw.Blue, modifier = Modifier.size(34.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("多端加密同步", style = MaterialTheme.typography.titleLarge, color = Lw.Label)
                        Text(
                            "最多可在 4 台设备上同时使用，所有会话保持端到端加密",
                            style = MaterialTheme.typography.bodySmall, color = Lw.Secondary, textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(12.dp))
                        PrimaryPill("扫码连接新设备", {}, Modifier.fillMaxWidth())
                    }
                }
                SectionLabel("设备状态（${Mock.devices.size}/4）")
            }
            item {
                Column(
                    Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(Lw.RadiusCard.dp))
                        .background(Lw.Card),
                ) {
                    Mock.devices.forEachIndexed { index, d ->
                        Row(
                            Modifier.fillMaxWidth().heightIn(min = LwSize.rowSingle.dp)
                                .padding(horizontal = 14.dp, vertical = LwSpace.xs.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                if (d.current) Icons.Outlined.Smartphone else Icons.Outlined.Computer,
                                null, tint = Lw.IconTint, modifier = Modifier.size(22.dp),
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(d.name, style = MaterialTheme.typography.titleMedium, color = Lw.Label)
                                Text(d.place, style = MaterialTheme.typography.bodySmall, color = Lw.Secondary)
                            }
                            Text("断开连接", style = MaterialTheme.typography.bodySmall, color = Lw.Red)
                        }
                        if (index != Mock.devices.lastIndex) Hairline(startInset = 66, endInset = 16)
                    }
                }
            }
            item {
                Text(
                    "这 2 台设备都可以读取你的会话。可以随时断开任意一台。",
                    style = MaterialTheme.typography.bodySmall, color = Lw.Secondary,
                    modifier = Modifier.padding(16.dp),
                )
            }
        }
    }
}

@Composable
fun ContactScreen(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Lw.BgBrush).statusBarsPadding().navigationBarsPadding()) {
        GlassNavBar(title = "联系人资料", big = false, onBack = onBack)
        LazyColumn(contentPadding = PaddingValues(bottom = 96.dp), modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            item {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(Modifier.height(18.dp))
                    Avatar("林知夏", 88)
                    Spacer(Modifier.height(10.dp))
                    Text("林知夏", style = MaterialTheme.typography.titleLarge, color = Lw.Label)
                    Text("产品设计师 · 上海", style = MaterialTheme.typography.bodySmall, color = Lw.Secondary)
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf("消息", "通话", "视频", "静音").forEach { SecondaryPill(it, {}, Modifier.weight(1f), compact = true) }
                    }
                }
                Spacer(Modifier.height(18.dp))
                ContentCard(Modifier.fillMaxWidth()) {
                    Column {
                        InfoRow("手机号", "+86 138 1234 5678")
                        Hairline(startInset = 16, endInset = 16)
                        InfoRow("Linkwave ID", "linzhixia")
                        Hairline(startInset = 66, endInset = 16)
                        InfoRow("共同群组", "3 个")
                        Hairline(startInset = 66, endInset = 16)
                        InfoRow("置顶聊天", "开")
                        Hairline(startInset = 66, endInset = 16)
                        InfoRow("消息免打扰", "关")
                    }
                }
                Spacer(Modifier.height(14.dp))
                ContentCard(Modifier.fillMaxWidth()) {
                    Column {
                        Text("清除聊天记录", color = Lw.Red, style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(10.dp))
                        Text("屏蔽此联系人", color = Lw.Red, style = MaterialTheme.typography.titleMedium)
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
