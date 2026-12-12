package edu.jxslu.schedule.ui.theme

import android.os.Build
import androidx.compose.foundation.border
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.neverEqualPolicy
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.CacheDrawScope
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import edu.jxslu.schedule.domain.UiStyle
import kotlin.math.roundToInt

internal class MiuixBackdrop(val content: GraphicsLayer) {
    var coordinates by mutableStateOf<LayoutCoordinates?>(null, neverEqualPolicy())
}

internal val supportsMiuixBlur: Boolean
    @Composable get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && LocalView.current.isHardwareAccelerated

@Composable
internal fun rememberMiuixBackdrop(floating: Boolean = false): MiuixBackdrop? {
    if (LocalUiStyle.current != UiStyle.Miuix || !supportsMiuixBlur) return null
    val appearance = LocalMiuixAppearance.current
    if (!appearance.blur && !(floating && appearance.glass)) return null
    val layer = rememberGraphicsLayer()
    return remember(layer) { MiuixBackdrop(layer) }
}

internal fun Modifier.captureMiuixBackdrop(backdrop: MiuixBackdrop?): Modifier {
    if (backdrop == null) return this
    return onGloballyPositioned { backdrop.coordinates = it }.drawWithContent {
        backdrop.content.record { this@drawWithContent.drawContent() }
        drawLayer(backdrop.content)
    }
}

@Composable
internal fun Modifier.miuixBarSurface(
    backdrop: MiuixBackdrop?,
    tint: Color,
    shape: Shape = RectangleShape,
): Modifier {
    val glass = LocalMiuixAppearance.current.glass
    if (backdrop == null && !glass) return this

    val highlight = remember {
        Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.24f), Color.Transparent))
    }
    return this
        .clip(shape)
        .then(if (glass) Modifier.border(1.dp, highlight, shape) else Modifier)
        .miuixBackdropLayer(backdrop, 40.dp) {
            val radius = 20.dp.toPx()
            BlurEffect(radius, radius, TileMode.Clamp)
        }
        .drawWithCache {
            val overlay = tint.copy(alpha = if (glass) 0.72f else 0.88f)
            onDrawBehind {
                drawRect(overlay)
                if (glass) drawRect(brush = highlight, alpha = 0.30f)
            }
        }
}

internal fun DrawScope.drawMiuixBackdrop(backdrop: MiuixBackdrop, target: LayoutCoordinates?) {
    val source = backdrop.coordinates
    if (target?.isAttached != true || source?.isAttached != true) return
    val offset = source.localPositionOf(target, Offset.Zero)
    translate(-offset.x, -offset.y) { drawLayer(backdrop.content) }
}

// 底板只采样页面层，滑块另行复用底板和标签，不能把导航栏自身录回背景。
@Composable
internal fun Modifier.miuixBackdropLayer(
    backdrop: MiuixBackdrop?,
    padding: Dp,
    effect: CacheDrawScope.(margin: Float) -> RenderEffect,
): Modifier {
    if (backdrop == null) return this
    val coordinates = remember { mutableStateOf<LayoutCoordinates?>(null, neverEqualPolicy()) }
    val layer = rememberGraphicsLayer()
    return onGloballyPositioned { coordinates.value = it }
        .drawWithCache {
            val margin = padding.roundToPx()
            val layerSize = IntSize(size.width.roundToInt() + 2 * margin, size.height.roundToInt() + 2 * margin)
            layer.renderEffect = effect(margin.toFloat())
            onDrawBehind {
                if (size.isEmpty()) return@onDrawBehind
                layer.record(size = layerSize) {
                    translate(margin.toFloat(), margin.toFloat()) { drawMiuixBackdrop(backdrop, coordinates.value) }
                }
                translate(-margin.toFloat(), -margin.toFloat()) { drawLayer(layer) }
            }
        }
}
