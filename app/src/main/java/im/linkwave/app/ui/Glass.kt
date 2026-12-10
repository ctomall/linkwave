package im.linkwave.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.DonutLarge
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 * Liquid Glass 面板（macOS 27 取向）。
 *
 * 两条渲染路径：
 * - **Real**（API 31+）：从 LocalLwBackdrop 取背后内容 → 平移绘制 → BlurEffect 模糊 → 叠色调 → 锐边。
 *   这是真模糊，背后有什么就糊什么。
 * - **Approx**（API 26–30 / 无 backdrop）：半透明渐变 + 渐变描边，与旧版像素一致。
 */
@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    radiusDp: Int = Lw.RadiusNav,
    content: @Composable () -> Unit,
) {
    val backdrop = LocalLwBackdrop.current
    val real = LwGlassCaps.blurSupported && backdrop != null && backdrop.size.width > 0
    if (real) {
        GlassSurfaceReal(modifier, radiusDp, content)
    } else {
        GlassSurfaceApprox(modifier, radiusDp, content)
    }
}

/** 真模糊路径：背景重放 + 模糊 + 色调，锐利描边单独画在模糊层之上 */
@Composable
private fun GlassSurfaceReal(
    modifier: Modifier,
    radiusDp: Int,
    content: @Composable () -> Unit,
) {
    val backdrop = LocalLwBackdrop.current!!
    val shape = RoundedCornerShape(radiusDp.dp)
    val highlight = Lw.ScrimTop

    var origin by remember { mutableStateOf(Offset.Zero) }
    val blurPx = with(LocalDensity.current) { Lw.GlassBlurDp.dp.toPx() }

    Box(
        modifier = modifier
            .onGloballyPositioned { origin = it.positionInRoot() }
            .shadow(10.dp, shape, clip = false, ambientColor = Lw.GlassShadow, spotColor = Lw.GlassShadow)
            .clip(shape),
    ) {
        // 背景副本：直接对它施加 blur（比父层 renderEffect 更可靠）
        Spacer(
            Modifier
                .matchParentSize()
                .blur(Lw.GlassBlurDp.dp, edgeTreatment = BlurredEdgeTreatment.Unbounded)
                .drawBehind {
                    translate(-(origin.x - backdrop.origin.x), -(origin.y - backdrop.origin.y)) {
                        drawLayer(backdrop.layer)
                    }
                },
        )
        // 色调层：不模糊，保证通透感与文字对比
        Spacer(
            Modifier.matchParentSize()
                .background(Brush.verticalGradient(listOf(Lw.GlassTop, Lw.GlassBottom))),
        )
        // 锐边：1dp 外沿（暗）+ 内亮边 + 顶部 1px 高光，都在模糊层之外
        Box(
            Modifier.matchParentSize().border(
                BorderStroke(
                    1.dp,
                    Brush.verticalGradient(listOf(Lw.GlassStrokeTop, Lw.GlassStrokeBottom)),
                ),
                shape,
            ),
        )
        Box(
            Modifier.matchParentSize().drawWithContent {
                drawContent()
                drawLine(highlight, Offset(0f, 0.5f), Offset(size.width, 0.5f), 1f)
            },
        )
        content()
    }
}

/** 降级路径：半透明渐变 + 描边，与旧版本逐像素一致 */
@Composable
private fun GlassSurfaceApprox(
    modifier: Modifier,
    radiusDp: Int,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(radiusDp.dp)
    val scrimColor = Lw.ScrimTop
    val shadowColor = Lw.GlassShadow
    Box(
        modifier = modifier
            .shadow(10.dp, shape, clip = false, ambientColor = shadowColor, spotColor = shadowColor)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(Lw.GlassTop, Lw.GlassBottom)))
            .border(
                BorderStroke(1.dp, Brush.verticalGradient(listOf(Lw.GlassStrokeTop, Lw.GlassStrokeBottom))),
                shape,
            )
            .drawWithContent {
                drawContent()
                drawLine(scrimColor, Offset(0f, 0.5f), Offset(size.width, 0.5f), 1f)
            },
        contentAlignment = Alignment.Center,
    ) { content() }
}

@Composable
fun GlassIconButton(icon: ImageVector, label: String? = null, onClick: () -> Unit = {}) {
    Box(
        modifier = Modifier
            .size(LwSize.touch.dp)
            .clip(CircleShape)
            .background(Lw.Surface2)
            .clickable { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = Lw.Label,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
fun GlassPill(text: String, onClick: () -> Unit = {}, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(Lw.RadiusPill.dp))
            .background(Lw.Surface2)
            .clickable { onClick() }
            .padding(horizontal = 18.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = Lw.Label,
            modifier = Modifier,
        )
    }
}

@Composable
fun PrimaryPill(
    text: String,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    Box(
        modifier = modifier
            .shadow(if (compact) 0.dp else 10.dp, RoundedCornerShape(Lw.RadiusPill.dp))
            .clip(RoundedCornerShape(Lw.RadiusPill.dp))
            .background(Lw.Blue)
            .clickable { onClick() }
            .padding(horizontal = if (compact) 10.dp else 20.dp, vertical = if (compact) 10.dp else 13.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            style = if (compact) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.titleMedium,
            color = Color.White,
            maxLines = 1,
            textAlign = TextAlign.Center,
        )
    }
}

/** 卡片内部的次级按钮：浅灰实底（玻璃放在白卡上会看不见，这是 HIG 说的"玻璃只给浮动层"） */
@Composable
fun SecondaryPill(
    text: String,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(Lw.RadiusPill.dp))
            .background(Lw.Surface2)
            .clickable { onClick() }
            .padding(horizontal = if (compact) 10.dp else 16.dp, vertical = if (compact) 10.dp else 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            style = if (compact) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.titleMedium,
            color = Lw.Label,
            maxLines = 1,
            textAlign = TextAlign.Center,
        )
    }
}

/** 取景框：四角括号 + 内容（替代单薄的白边框） */
@Composable
fun ScanFrame(
    modifier: Modifier = Modifier,
    frameSize: androidx.compose.ui.unit.Dp = 240.dp,
    content: @Composable androidx.compose.foundation.layout.BoxScope.() -> Unit,
) {
    androidx.compose.foundation.layout.Box(modifier.size(frameSize), contentAlignment = Alignment.Center) {
        androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
            val stroke = 4.dp.toPx()
            val arm = 36.dp.toPx()
            val w = size.width
            val h = size.height
            val c = Color.White
            fun seg(x1: Float, y1: Float, x2: Float, y2: Float) = drawLine(
                color = c,
                start = Offset(x1, y1),
                end = Offset(x2, y2),
                strokeWidth = stroke,
                cap = androidx.compose.ui.graphics.StrokeCap.Round,
            )
            // 左上
            seg(0f, arm, 0f, 0f); seg(0f, 0f, arm, 0f)
            // 右上
            seg(w - arm, 0f, w, 0f); seg(w, 0f, w, arm)
            // 左下
            seg(0f, h - arm, 0f, h); seg(0f, h, arm, h)
            // 右下
            seg(w - arm, h, w, h); seg(w, h, w, h - arm)
        }
        content()
    }
}
/** 真实波形（替代 "~~~~" / "▁▃▅▇" 这类字符占位） */
@Composable
fun Waveform(
    modifier: Modifier = Modifier,
    bars: Int = 18,
    color: Color,
    playedFraction: Float = 0.45f,
) {
    androidx.compose.foundation.Canvas(modifier) {
        val barW = size.width / (bars * 1.6f)
        val gap = barW * 0.6f
        for (i in 0 until bars) {
            val seed = ((i * 37) % 11) / 11f
            val h = size.height * (0.25f + seed * 0.75f)
            drawRoundRect(
                color = if (i < bars * playedFraction) color else color.copy(alpha = 0.35f),
                topLeft = Offset(i * (barW + gap), (size.height - h) / 2f),
                size = androidx.compose.ui.geometry.Size(barW, h),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(barW / 2f),
            )
        }
    }
}
@Composable
fun Avatar(name: String, size: Int = 44) {
    // 按名字哈希取柔和色相：玻璃掠过时才有颜色可糊，灰头像在玻璃下等于没有
    val hue = (((name.hashCode() % 360) + 360) % 360).toFloat()
    val top = Color.hsv(hue, 0.20f, 0.99f)
    val bottom = Color.hsv(((hue + 26f) % 360f), 0.30f, 0.90f)
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(top, bottom))),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = name.take(1),
            color = Color(0xFF2B2B31),
            fontWeight = FontWeight.SemiBold,
            style = MaterialTheme.typography.titleMedium,
        )
    }
}

/** 悬浮导航胶囊（紧凑 17pt，大标题由页面自己在外面渲染，符合 iOS 26 层级） */
@Composable
fun GlassNavBar(
    title: String,
    big: Boolean = true,
    dark: Boolean = false,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    val titleColor = if (dark) Color.White else Lw.Label
    GlassSurface(modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp).padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onBack != null) {
                Box(
                    modifier = Modifier.size(44.dp).clickable { onBack() },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ChevronLeft,
                        contentDescription = "返回",
                        tint = if (dark) Color.White else Lw.Blue,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Spacer(Modifier.width(2.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = titleColor,
                modifier = Modifier.weight(1f),
            )
            trailing()
        }
    }
}

/** 悬浮 Tab Bar（叠在内容上，列表行从它底下透出） */
@Composable
fun GlassTabBar(selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val items = listOf(
        Triple("聊天", Icons.Outlined.ChatBubbleOutline, 0),
        Triple("状态", Icons.Outlined.DonutLarge, 1),
        Triple("通话", Icons.Outlined.Call, 2),
        Triple("设置", Icons.Outlined.Settings, 3),
    )
    GlassSurface(
        modifier = modifier
            .navigationBarsPadding()
            .fillMaxWidth()
            .padding(start = 21.dp, end = 21.dp, top = 8.dp, bottom = 21.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEach { (label, icon, index) ->
                val active = index == selected
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onSelect(index) }
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = if (active) Lw.Blue else Lw.Secondary,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (active) Lw.Blue else Lw.Secondary,
                    )
                }
            }
        }
    }
}

/** 不透明白卡（内容层） */
@Composable
fun ContentCard(
    modifier: Modifier = Modifier,
    radiusDp: Int = Lw.RadiusCard,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(radiusDp.dp))
            .background(Lw.Card)
            .padding(16.dp),
    ) { content() }
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        style = MaterialTheme.typography.bodySmall,
        color = Lw.Secondary,
        modifier = modifier.padding(start = 16.dp, top = 18.dp, bottom = 8.dp),
    )
}

/** 分隔线：左缘对齐文字、右留边，遵循"末行不画"的调用约定 */
@Composable
fun Hairline(startInset: Int = 0, endInset: Int = 0) {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(start = startInset.dp, end = endInset.dp)
            .height(0.5.dp)
            .background(Lw.Divider),
    )
}
