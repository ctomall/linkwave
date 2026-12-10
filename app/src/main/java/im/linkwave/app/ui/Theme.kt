package im.linkwave.app.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** Liquid Glass 设计 token —— 与 docs/linkwave-spec.md v1.1 对齐 */
object Lw {
    val Bg = Color(0xFFF2F2F7)
    val Card = Color(0xFFFFFFFF)
    val Surface2 = Color(0xFFE9E9EE)
    val Label = Color(0xFF0B0B0F)
    val Secondary = Color(0xFF6A6E76)
    val Tertiary = Color(0xFF8A8F98)
    val Blue = Color(0xFF007AFF)
    val Red = Color(0xFFC9342D)
    val BlueBubble = Color(0xFF0071E3)
    val IconTint = Color(0xFF6A6E76)

    val GlassFill = Color(0x3DFFFFFF)      // ~24% 白：真正的通透，背后内容可透出
    val GlassBorder = Color(0x66FFFFFF)    // 40% 白描边
    val GlassHighlight = Color(0x66FFFFFF) // 顶部内高光

    val RadiusPill = 26
    val RadiusCard = 20
    val RadiusControl = 12
}

private val lightScheme = lightColorScheme(
    primary = Lw.Blue,
    onPrimary = Color.White,
    background = Lw.Bg,
    onBackground = Lw.Label,
    surface = Lw.Card,
    onSurface = Lw.Label,
    error = Lw.Red,
)

private val baseline = Typography()
private val LwTypography = Typography(
    displayLarge = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Bold, fontSize = 34.sp, letterSpacing = (-0.6).sp, lineHeight = 41.sp),
    titleLarge = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, letterSpacing = (-0.2).sp, lineHeight = 28.sp),
    titleMedium = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, lineHeight = 22.sp),
    bodyLarge = TextStyle(fontFamily = FontFamily.Default, fontSize = 17.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontFamily = FontFamily.Default, fontSize = 15.sp, lineHeight = 21.sp),
    bodySmall = TextStyle(fontFamily = FontFamily.Default, fontSize = 13.sp, lineHeight = 18.sp),
    labelSmall = TextStyle(fontFamily = FontFamily.Default, fontSize = 10.sp, lineHeight = 12.sp),
)

@Composable
fun LinkwaveTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightScheme,
        typography = LwTypography,
        content = content,
    )
}
