package im.linkwave.app.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** 一套调色板。浅色/深色各一份，运行时通过 LocalLwPalette 注入。 */
data class LwPalette(
    val isDark: Boolean,
    val bg: Color,
    val card: Color,
    val surface2: Color,
    val label: Color,
    val secondary: Color,
    val tertiary: Color,
    val blue: Color,
    val red: Color,
    val blueBubble: Color,
    val iconTint: Color,
    val divider: Color,
    val glassTop: Color,
    val glassBottom: Color,
    val glassStrokeTop: Color,
    val glassStrokeBottom: Color,
    val scrimTop: Color,
    val glassShadow: Color,
)

val LightLwPalette = LwPalette(
    isDark = false,
    bg = Color(0xFFF2F2F7),
    card = Color(0xFFFFFFFF),
    surface2 = Color(0xFFE9E9EE),
    label = Color(0xFF0B0B0F),
    secondary = Color(0xFF6A6E76),
    tertiary = Color(0xFF8A8F98),
    blue = Color(0xFF007AFF),
    red = Color(0xFFC9342D),
    blueBubble = Color(0xFF0071E3),
    iconTint = Color(0xFF6A6E76),
    divider = Color(0x14000000),
    glassTop = Color(0xA6F8F8FB),
    glassBottom = Color(0x80F3F3F8),
    glassStrokeTop = Color(0xCCFFFFFF),
    glassStrokeBottom = Color(0x2B000000),
    scrimTop = Color(0xCCFFFFFF),
    glassShadow = Color(0x140B1225),
)

val DarkLwPalette = LwPalette(
    isDark = true,
    bg = Color(0xFF0B0B0F),
    card = Color(0xFF1C1C1E),
    surface2 = Color(0xFF2C2C2E),
    label = Color(0xFFECEDEE),
    secondary = Color(0xFF9A9DA3),
    tertiary = Color(0xFF787C82),
    blue = Color(0xFF0A84FF),
    red = Color(0xFFFF453A),
    blueBubble = Color(0xFF0B84E8),
    iconTint = Color(0xFF9A9DA3),
    divider = Color(0x33FFFFFF),
    glassTop = Color(0x1FFFFFFF),
    glassBottom = Color(0x0AFFFFFF),
    glassStrokeTop = Color(0x59FFFFFF),
    glassStrokeBottom = Color(0x14FFFFFF),
    scrimTop = Color(0x66FFFFFF),
    glassShadow = Color(0x59000000),
)

val LocalLwPalette = staticCompositionLocalOf { LightLwPalette }

/**
 * 设计 token 访问入口。
 * 颜色走 CompositionLocal（随主题切换），半径/尺寸仍是常量。
 * 与 docs/linkwave-spec.md 对齐。
 */
object Lw {
    val Bg: Color @Composable @ReadOnlyComposable get() = LocalLwPalette.current.bg
    val Card: Color @Composable @ReadOnlyComposable get() = LocalLwPalette.current.card
    val Surface2: Color @Composable @ReadOnlyComposable get() = LocalLwPalette.current.surface2
    val Label: Color @Composable @ReadOnlyComposable get() = LocalLwPalette.current.label
    val Secondary: Color @Composable @ReadOnlyComposable get() = LocalLwPalette.current.secondary
    val Tertiary: Color @Composable @ReadOnlyComposable get() = LocalLwPalette.current.tertiary
    val Blue: Color @Composable @ReadOnlyComposable get() = LocalLwPalette.current.blue
    val Red: Color @Composable @ReadOnlyComposable get() = LocalLwPalette.current.red
    val BlueBubble: Color @Composable @ReadOnlyComposable get() = LocalLwPalette.current.blueBubble
    val IconTint: Color @Composable @ReadOnlyComposable get() = LocalLwPalette.current.iconTint
    val Divider: Color @Composable @ReadOnlyComposable get() = LocalLwPalette.current.divider
    val GlassTop: Color @Composable @ReadOnlyComposable get() = LocalLwPalette.current.glassTop
    val GlassBottom: Color @Composable @ReadOnlyComposable get() = LocalLwPalette.current.glassBottom
    val GlassStrokeTop: Color @Composable @ReadOnlyComposable get() = LocalLwPalette.current.glassStrokeTop
    val GlassStrokeBottom: Color @Composable @ReadOnlyComposable get() = LocalLwPalette.current.glassStrokeBottom
    val ScrimTop: Color @Composable @ReadOnlyComposable get() = LocalLwPalette.current.scrimTop
    val GlassShadow: Color @Composable @ReadOnlyComposable get() = LocalLwPalette.current.glassShadow
    val IsDark: Boolean @Composable @ReadOnlyComposable get() = LocalLwPalette.current.isDark

    val RadiusPill = 26
    val RadiusCard = 20
    val RadiusControl = 12
}

/** 间距 / 尺寸 token（8pt 栅格） */
object LwSpace {
    const val xxs = 4
    const val xs = 8
    const val sm = 12
    const val md = 16
    const val lg = 20
    const val xl = 24
    const val xxl = 32
}

object LwSize {
    const val rowSingle = 56
    const val rowDouble = 64
    const val touch = 44
    const val avatar = 44
    const val avatarSmall = 40
    const val iconAction = 25
}

private val LightScheme = lightColorScheme(
    primary = LightLwPalette.blue,
    onPrimary = Color.White,
    background = LightLwPalette.bg,
    onBackground = LightLwPalette.label,
    surface = LightLwPalette.card,
    onSurface = LightLwPalette.label,
    error = LightLwPalette.red,
)

private val DarkScheme = darkColorScheme(
    primary = DarkLwPalette.blue,
    onPrimary = Color.White,
    background = DarkLwPalette.bg,
    onBackground = DarkLwPalette.label,
    surface = DarkLwPalette.card,
    onSurface = DarkLwPalette.label,
    error = DarkLwPalette.red,
)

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
fun LinkwaveTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val palette = if (darkTheme) DarkLwPalette else LightLwPalette
    androidx.compose.runtime.CompositionLocalProvider(LocalLwPalette provides palette) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkScheme else LightScheme,
            typography = LwTypography,
            content = content,
        )
    }
}
