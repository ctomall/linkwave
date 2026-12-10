package im.linkwave.app.ui

import android.os.Build
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.IntSize

/**
 * 玻璃能力分级。
 *
 * Android 没有 backdrop-filter，但 Compose 1.7 起可以用「同一份 display list 画两遍」
 * 拿到背后内容：内容容器把自己录进 [GraphicsLayer]，玻璃块把这份 layer 平移到自己位置再模糊。
 * 同帧、零读回、零延迟。
 */
object LwGlassCaps {
    /** RenderEffect / BlurEffect 需要 API 31（Android 12） */
    val blurSupported: Boolean get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    /** AGSL RuntimeShader 边缘折射需要 API 33（Android 13） */
    val shaderSupported: Boolean get() = Build.VERSION.SDK_INT >= 33
}

/** 一份可被玻璃块复用的背景快照。由内容容器录制，玻璃块按坐标偏移取用。 */
class LwBackdrop(val layer: GraphicsLayer) {
    var origin: Offset by mutableStateOf(Offset.Zero)
    var size: IntSize by mutableStateOf(IntSize.Zero)
}

val LocalLwBackdrop = compositionLocalOf<LwBackdrop?> { null }

/**
 * 挂在内容容器上：把内容录进 backdrop layer，同时正常绘制到屏幕。
 *
 * 必须用 `DrawScope.record { drawContent() }` 这个形态——它会临时把画布切到 layer 上，
 * 使 `drawContent()` 画进 layer 而不是外层画布（早先用 4 参数重载会导致 layer 为空）。
 */
fun Modifier.lwBackdropSource(backdrop: LwBackdrop): Modifier =
    this
        .onGloballyPositioned {
            backdrop.origin = it.positionInRoot()
            backdrop.size = it.size
        }
        .drawWithContent {
            backdrop.layer.record {
                this@drawWithContent.drawContent()
            }
            drawLayer(backdrop.layer)
        }
