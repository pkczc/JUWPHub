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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalView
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
internal fun rememberMiuixBackdrop(): MiuixBackdrop? {
    if (LocalUiStyle.current != UiStyle.Miuix || !LocalMiuixAppearance.current.blur || !supportsMiuixBlur) return null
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

    val coordinates = remember { mutableStateOf<LayoutCoordinates?>(null, neverEqualPolicy()) }
    val blurLayer = if (backdrop != null) rememberGraphicsLayer() else null
    val highlight = remember {
        Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.24f), Color.Transparent))
    }
    return this
        .clip(shape)
        .then(if (glass) Modifier.border(1.dp, highlight, shape) else Modifier)
        .onGloballyPositioned { coordinates.value = it }
        .drawWithCache {
            val radius = 20.dp.toPx()
            val margin = (radius * 2).roundToInt()
            val blurSize = IntSize(size.width.roundToInt() + 2 * margin, size.height.roundToInt() + 2 * margin)
            blurLayer?.renderEffect = BlurEffect(radius, radius, TileMode.Clamp)
            val overlay = tint.copy(alpha = if (glass) 0.72f else 0.88f)
            onDrawBehind {
                val target = coordinates.value
                val source = backdrop?.coordinates
                if (backdrop != null && blurLayer != null && target?.isAttached == true && source?.isAttached == true) {
                    val offset = source.localPositionOf(target, Offset.Zero)
                    // Include pixels around the bar so its edges also sample the page.
                    blurLayer.record(size = blurSize) {
                        translate(margin - offset.x, margin - offset.y) { drawLayer(backdrop.content) }
                    }
                    translate(-margin.toFloat(), -margin.toFloat()) { drawLayer(blurLayer) }
                }
                drawRect(overlay)
                if (glass) drawRect(brush = highlight, alpha = 0.30f)
            }
        }
}
