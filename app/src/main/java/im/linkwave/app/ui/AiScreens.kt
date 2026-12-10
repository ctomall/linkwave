package im.linkwave.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/** 13 AI 助手（全屏浮层形态） */
@Composable
fun AiAssistantScreen(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Lw.Bg)) {
        Spacer(Modifier.height(36.dp))
        GlassNavBar(title = "Linkwave AI 助手", big = false, onBack = onBack)
        LazyColumn(Modifier.weight(1f).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Box(
                        Modifier.clip(RoundedCornerShape(18.dp)).background(Lw.Blue)
                            .padding(horizontal = 14.dp, vertical = 10.dp).fillMaxWidth(0.82f),
                    ) {
                        Text("本周五 2.6 版本发布前，团队还有哪些未确认的阻塞项？", color = Color.White, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
            item {
                ContentCard(Modifier.fillMaxWidth()) {
                    Column {
                        Row {
                            Text("综合结论", style = MaterialTheme.typography.titleMedium, color = Lw.Label, modifier = Modifier.weight(1f))
                            Text("基于本地 3 处会话", style = MaterialTheme.typography.bodySmall, color = Lw.Secondary)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "目前共有 2 项待确认事项：一是扫码配对超时提示需压缩至 15 秒内；二是密钥轮换说明需在今天 15:00 前同步给测试组。灰度安装包本身已通过校验。",
                            style = MaterialTheme.typography.bodyLarge, color = Lw.Label,
                        )
                        Spacer(Modifier.height(12.dp))
                        Text("引用来源（3）", style = MaterialTheme.typography.bodySmall, color = Lw.Secondary, modifier = Modifier.padding(top = 2.dp))
                        Spacer(Modifier.height(6.dp))
                        Citation("1. 陈默 · 研发直连", "今天 09:18", "「周五发布前先把扫码配对的超时提示压到 15 秒内，避免弱网下用户重复点击。」")
                        Citation("2. 林知夏 · 语音转写", "今天 09:35", "「我已经把接口文档和密钥轮换说明发到群里了，下午两点评审会直接过。」")
                        Citation("3. 沈听白 · 灰度发布群", "周一 18:10", "「新版本安装包校验通过，签名指纹一致，可以准备周五灰度发布。」")
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("总结对话", "起草回复", "搜索记录").forEach { SecondaryPill(it, {}, Modifier.weight(1f)) }
                }
            }
            item { Spacer(Modifier.height(8.dp)) }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            GlassSurface(Modifier.weight(1f)) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp)) {
                    Text("向 Linkwave AI 提问…", style = MaterialTheme.typography.bodyLarge, color = Lw.Secondary)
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
private fun Citation(title: String, time: String, quote: String) {
    Column(
        Modifier.fillMaxWidth().padding(top = 6.dp).clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFF5F6FA)).padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Row {
            Text(title, style = MaterialTheme.typography.bodyMedium, color = Lw.Label, modifier = Modifier.weight(1f))
            Text(time, style = MaterialTheme.typography.bodySmall, color = Lw.Secondary)
        }
        Spacer(Modifier.height(4.dp))
        Text(
                quote, style = MaterialTheme.typography.bodySmall, color = Lw.Secondary,
                maxLines = 2, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            )
    }
}

/** 14 智能回复 */
@Composable
fun AiReplyScreen(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Lw.Bg)) {
        Spacer(Modifier.height(36.dp))
        GlassNavBar(title = "林知夏", big = false, onBack = onBack)
        LazyColumn(Modifier.weight(1f).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                Text("14:18", style = MaterialTheme.typography.bodySmall, color = Lw.Secondary,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), textAlign = TextAlign.Center)
            }
            items(listOf(
                "把最新的 V3 报价单发你邮箱了，你看下条款和交付周期有没有问题？" to false,
                "好的，我刚打开正在核对。" to true,
                "另外有个点想确认：如果密钥轮换失败，桌面端会自动回滚还是直接断开连接？" to false,
            )) { (text, mine) ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start) {
                    Box(
                        Modifier.clip(RoundedCornerShape(18.dp))
                            .background(if (mine) Lw.Blue else Lw.Card)
                            .padding(horizontal = 14.dp, vertical = 10.dp).fillMaxWidth(0.8f),
                    ) { Text(text, color = if (mine) Color.White else Lw.Label, style = MaterialTheme.typography.bodyLarge) }
                }
            }
        }
        Column(Modifier.padding(horizontal = 16.dp)) {
            listOf("收到，我十分钟后回复你", "把报价单发我看看", "下午三点能开会吗").forEach { s ->
                GlassSurface(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(s, style = MaterialTheme.typography.bodyLarge, color = Lw.Label, modifier = Modifier.weight(1f))
                        Text("AI 建议", style = MaterialTheme.typography.bodySmall, color = Lw.Blue)
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            GlassSurface(Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("＋", color = Lw.Secondary, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.width(10.dp))
                    Text("输入消息或点选上方 AI 建议…", style = MaterialTheme.typography.bodyLarge, color = Lw.Secondary, modifier = Modifier.weight(1f))
                    Icon(Icons.Outlined.Mic, null, tint = Lw.Secondary, modifier = Modifier.size(20.dp))
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

/** 15 AI 速览 */
@Composable
fun AiDigestScreen(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Lw.Bg)) {
        Spacer(Modifier.height(36.dp))
        GlassNavBar(title = "AI 速览", big = false, onBack = onBack) {
            Text("全部标记已读", style = MaterialTheme.typography.bodySmall, color = Lw.Blue)
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp)) {
            Text("已为您提炼 4 个未读会话的核心结论", style = MaterialTheme.typography.bodySmall, color = Lw.Secondary, modifier = Modifier.weight(1f))
            Text("共 3 条未读", style = MaterialTheme.typography.bodySmall, color = Lw.Blue)
        }
        LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(listOf(
                Triple("林知夏", "明早设计走查改至 10:00 三号会议室，需要你提前同步最新原型链接。", "09:15 to 2"),
                Triple("陈思远", "已上传 Q4 加密协议 v2.4 终版，请你重点核对第三页的密钥轮换条款。", "09:42 to 4"),
                Triple("产品设计核心组", "群内已确认 iOS 26 玻璃胶囊边距统一为 16pt，所有图标保持 1.7px 细线。", "昨天 to 11"),
                Triple("周予安", "Mac 客户端扫码配对耗时已优化至 0.6 秒，本周五随 2.4 内测包发布。", "昨天 to 2"),
            )) { (name, summary, meta) ->
                ContentCard(Modifier.fillMaxWidth()) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Avatar(name, 32)
                            Spacer(Modifier.width(8.dp))
                            Text(name, style = MaterialTheme.typography.titleMedium, color = Lw.Label, modifier = Modifier.weight(1f))
                            Text(meta.substringBefore(" to "), style = MaterialTheme.typography.bodySmall, color = Lw.Secondary)
                            Spacer(Modifier.width(8.dp))
                            Box(Modifier.size(20.dp).clip(CircleShape).background(Lw.Blue), contentAlignment = Alignment.Center) {
                                Text(meta.substringAfter(" to "), color = Color.White, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(summary, style = MaterialTheme.typography.bodyLarge, color = Lw.Label)
                    }
                }
            }
        }
    }
}

/** 16 智能写作 */
@Composable
fun AiRewriteScreen(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Lw.Bg)) {
        Spacer(Modifier.height(36.dp))
        GlassNavBar(title = "林知夏", big = false, onBack = onBack)
        Column(Modifier.padding(horizontal = 16.dp)) {
            ContentCard(Modifier.fillMaxWidth()) {
                Text("周四的联调评审会能放到下午三点吗？我这边的时区还有一小时没对齐。", style = MaterialTheme.typography.bodyLarge, color = Lw.Label)
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("润色" to true, "更正式" to false, "更简短" to false, "译成英文" to false).forEach { (label, active) ->
                    if (active) PrimaryPill(label, {}, Modifier.weight(1f), compact = true)
                    else SecondaryPill(label, {}, Modifier.weight(1f), compact = true)
                }
            }
            Spacer(Modifier.height(12.dp))
            ContentCard(Modifier.fillMaxWidth()) {
                Column {
                    Row {
                        Text("AI 改写 · 润色", style = MaterialTheme.typography.bodySmall, color = Lw.Blue, modifier = Modifier.weight(1f))
                        Text("删除线为原文 · 蓝色为改写", style = MaterialTheme.typography.bodySmall, color = Lw.Secondary)
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("周四的联调评审会能放到下午三点吗？", style = MaterialTheme.typography.bodyLarge, color = Lw.Tertiary)
                    Text("周四的联调评审会是否可以调整到下午三点？", style = MaterialTheme.typography.bodyLarge, color = Lw.Blue)
                    Text("我这边时区还差一小时未对齐，调整后可以保证全员到齐。", style = MaterialTheme.typography.bodyLarge, color = Lw.Blue)
                }
            }
        }
        Spacer(Modifier.weight(1f))
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GlassPill("放弃改写", {}, Modifier.weight(1f))
            PrimaryPill("替换并发送", {}, Modifier.weight(1f))
        }
        Spacer(Modifier.height(20.dp))
    }
}

/** 17 实时翻译 */
@Composable
fun AiTranslateScreen(onBack: () -> Unit) {
    var on by remember { mutableStateOf(true) }
    Column(Modifier.fillMaxSize().background(Lw.Bg)) {
        Spacer(Modifier.height(36.dp))
        GlassNavBar(title = "Alex Mercer", big = false, onBack = onBack) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("实时翻译", style = MaterialTheme.typography.bodySmall, color = Lw.Secondary)
                Switch(checked = on, onCheckedChange = { on = it })
            }
        }
        LazyColumn(Modifier.weight(1f).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(listOf(
                Triple("We've finished the Q4 load testing on macOS, latency is under 80 ms.", "我们已完成 macOS 端的 Q4 压测，延迟低于 80 毫秒。", false),
                Triple("可以，我们这边周四下午三点方便。", "Sure — Thursday 3pm works on our side.", true),
                Triple("Can you share the key rotation schedule before the review?", "评审前能把密钥轮换计划发一下吗？", false),
            )) { (original, translated, mine) ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start) {
                    Column(
                        Modifier.clip(RoundedCornerShape(18.dp))
                            .background(if (mine) Lw.Blue else Lw.Card)
                            .padding(horizontal = 14.dp, vertical = 10.dp).fillMaxWidth(0.82f),
                    ) {
                        Text(translated, style = MaterialTheme.typography.bodyLarge, color = if (mine) Color.White else Lw.Label)
                        if (on) {
                            Spacer(Modifier.height(4.dp))
                            Text(original, style = MaterialTheme.typography.bodySmall, color = if (mine) Color.White.copy(0.75f) else Lw.Secondary)
                        }
                    }
                }
            }
        }
        GlassSurface(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("输入中文，将自动译为英文发送…", style = MaterialTheme.typography.bodyLarge, color = Lw.Secondary, modifier = Modifier.weight(1f))
                Icon(Icons.Outlined.Mic, null, tint = Lw.Secondary, modifier = Modifier.size(20.dp))
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

/** 18 语音转写 */
@Composable
fun AiTranscriptScreen(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Lw.Bg)) {
        Spacer(Modifier.height(36.dp))
        GlassNavBar(title = "林知夏", big = false, onBack = onBack)
        LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                ContentCard(Modifier.fillMaxWidth()) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(36.dp).clip(CircleShape).background(Lw.Blue), contentAlignment = Alignment.Center) {
                                Icon(Icons.Outlined.PlayArrow, null, tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                            Spacer(Modifier.width(10.dp))
                            Waveform(Modifier.weight(1f).height(18.dp), color = Lw.Label, bars = 24)
                            Text("0:41", style = MaterialTheme.typography.bodySmall, color = Lw.Secondary)
                        }
                        Spacer(Modifier.height(10.dp))
                        Hairline()
                        Spacer(Modifier.height(10.dp))
                        Text("转写", style = MaterialTheme.typography.bodySmall, color = Lw.Secondary)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "我刚把 2.6 版本的灰度清单整理完了，一共 12 个回归点，其中 3 个和扫码配对有关。等会儿评审会我会逐条过一遍。",
                            style = MaterialTheme.typography.bodyLarge, color = Lw.Label,
                        )
                    }
                }
            }
            item {
                ContentCard(Modifier.fillMaxWidth()) {
                    Column {
                        Text("核心要点", style = MaterialTheme.typography.titleMedium, color = Lw.Label)
                        listOf("灰度清单共 12 个回归点", "其中 3 个与扫码配对相关", "评审会逐条过一遍").forEachIndexed { i, t ->
                            Text("${i + 1}. $t", style = MaterialTheme.typography.bodyLarge, color = Lw.Label, modifier = Modifier.padding(top = 6.dp))
                        }
                    }
                }
            }
            item {
                ContentCard(Modifier.fillMaxWidth()) {
                    Column {
                        Text("待办事项", style = MaterialTheme.typography.titleMedium, color = Lw.Label)
                        TodoRow("确认扫码配对超时提示改到 15 秒")
                        TodoRow("今天 15:00 前把密钥轮换说明同步给测试组")
                    }
                }
            }
            item {
                PrimaryPill("把要点转为待办提醒", {}, Modifier.fillMaxWidth())
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun TodoRow(text: String) {
    var checked by remember { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = checked, onCheckedChange = { checked = it })
        Text(text, style = MaterialTheme.typography.bodyLarge, color = Lw.Label)
    }
}
