package edu.jxslu.schedule.ui.style

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import edu.jxslu.schedule.ui.theme.MiuixBackdrop
import edu.jxslu.schedule.ui.theme.Motion
import edu.jxslu.schedule.ui.theme.liquidGlass
import edu.jxslu.schedule.ui.theme.rememberGlassLightAngle
import top.yukonga.miuix.kmp.basic.NavigationItem
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
internal fun LiquidFloatingTabs(
    items: List<NavigationItem>,
    selectedIndex: Int,
    height: Dp,
    backdrop: MiuixBackdrop?,
    shape: Shape,
    onSelect: (Int) -> Unit,
) {
    val count = items.size
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val select by rememberUpdatedState(onSelect)
    // 路由尚未就绪时只保留上次的视觉位置，不用它代替真实路由发起导航。
    var lastIndex by remember(count) { mutableIntStateOf(-1) }
    val active = selectedIndex.takeIf { it in items.indices }
    if (active != null) SideEffect { lastIndex = active }
    val displayed = active ?: lastIndex
    var preview by remember(count, rtl, selectedIndex) { mutableStateOf<Float?>(null) }
    var highlight by remember { mutableStateOf(Offset.Zero) }
    val pressed = preview != null
    val target = preview ?: displayed.toFloat()
    val pressure by animateFloatAsState(if (pressed) 1f else 0f, Motion.tap(), label = "tabPress")
    val lightAngle = rememberGlassLightAngle()
    val colors = MiuixTheme.colorScheme

    Box(
        Modifier
            .liquidGlass(
                backdrop, colors.surfaceContainer, shape,
                indicator = false, pressure = pressure, lightAngle = lightAngle,
            )
            .pointerInput(count, rtl, selectedIndex) {
                awaitEachGesture {
                    // 在子项 selectable 和外层抽屉处理移动前判向。轻点仍完全交给 selectable。
                    val down = awaitFirstDown(pass = PointerEventPass.Initial)
                    val start = floatingTabPosition(down.position.x, size.width, count, rtl)
                        ?: return@awaitEachGesture
                    highlight = down.position
                    preview = start.roundToInt().toFloat()
                    var dragging = false
                    try {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            val change = event.changes.singleOrNull()
                            if (change == null || change.id != down.id || change.isConsumed) {
                                event.changes.forEach { it.consume() }
                                break
                            }
                            val delta = change.position - down.position
                            if (!dragging && delta.getDistance() <= viewConfiguration.touchSlop) {
                                if (!change.pressed) break
                                // 外层抽屉可能在 Main 阶段接管这次移动，后续不再抢回手势。
                                if (awaitPointerEvent(PointerEventPass.Final).changes.any { it.isConsumed }) break
                                continue
                            }
                            change.consume()
                            if (!dragging && abs(delta.y) >= abs(delta.x)) break
                            if (change.position.y !in 0f..size.height.toFloat()) break
                            dragging = true
                            val position = floatingTabPosition(change.position.x, size.width, count, rtl)
                                ?: break
                            if (!change.pressed) {
                                floatingTabTarget(position.roundToInt(), selectedIndex, count, dragged = true)
                                    ?.let(select)
                                break
                            }
                            highlight = change.position
                            preview = position
                        }
                    } finally {
                        preview = null
                    }
                }
            }
            .drawWithCache {
                val glow = Brush.radialGradient(
                    listOf(Color.White.copy(alpha = 0.32f), Color.Transparent),
                    center = highlight,
                    radius = size.height.coerceAtLeast(1f),
                )
                onDrawBehind { if (pressure > 0f) drawRect(glow, alpha = pressure) }
            },
    ) {
        // 例外：拖动中目标逐帧改变，弹簧可延续上一次位移的速度。
        val position = if (displayed >= 0) {
            animateFloatAsState(
                targetValue = target,
                animationSpec = spring(dampingRatio = 0.76f, stiffness = if (pressed) 1500f else 650f),
                visibilityThreshold = 0.001f,
                label = "floatingTab",
            ).value
        } else null
        if (position != null) {
            Box(
                Modifier
                    .matchParentSize()
                    .layout { measurable, constraints ->
                        val width = constraints.maxWidth
                        val heightPx = constraints.maxHeight
                        val step = width.toFloat() / count
                        val pill = measurable.measure(Constraints.fixed(step.roundToInt(), heightPx))
                        // 实际移动采样层，让玻璃取到当前位置下方的页面。
                        layout(width, heightPx) { pill.placeRelative((step * position).roundToInt(), 0) }
                    }
                    .padding(4.dp)
                    .graphicsLayer {
                        val stretch = abs(target - position).coerceAtMost(1f)
                        scaleX = 1f + 0.05f * pressure + 0.12f * stretch
                        scaleY = 1f + 0.08f * pressure - 0.06f * stretch
                    }
                    .liquidGlass(
                        backdrop, colors.surfaceContainer, CircleShape,
                        indicator = true, pressure = pressure, lightAngle = lightAngle,
                    ),
            )
        }
        MiuixNavigationTabs(
            items, displayed, height,
            onSelect = { index -> floatingTabTarget(index, selectedIndex, count, dragged = false)?.let(select) },
            position = position,
            pressure = pressure,
        )
    }
}
