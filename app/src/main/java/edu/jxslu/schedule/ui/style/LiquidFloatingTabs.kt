// 交互与分层参考 tiann/KernelSU 419f6772 FloatingBottomBar（源自 compose-miuix-ui 示例，Apache 2.0）。
package edu.jxslu.schedule.ui.style

import androidx.compose.animation.core.EaseOut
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import edu.jxslu.schedule.ui.theme.MiuixBackdrop
import edu.jxslu.schedule.ui.theme.liquidGlassIndicator
import edu.jxslu.schedule.ui.theme.liquidGlassPanel
import edu.jxslu.schedule.ui.theme.rememberGlassLightAngle
import edu.jxslu.schedule.ui.theme.rememberLiquidTabMotion
import top.yukonga.miuix.kmp.basic.NavigationItem
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sign

private val TabInset = 4.dp

@Composable
internal fun LiquidFloatingTabs(
    items: List<NavigationItem>,
    selectedIndex: Int,
    height: Dp,
    backdrop: MiuixBackdrop?,
    onSelect: (Int) -> Unit,
) {
    val count = items.size
    if (count == 0) return
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val select by rememberUpdatedState(onSelect)
    // 路由尚未就绪时只保留上次的视觉位置，不用它代替真实路由发起导航。
    var lastIndex by remember(count) { mutableIntStateOf(-1) }
    val active = selectedIndex.takeIf { it in items.indices }
    if (active != null) SideEffect { lastIndex = active }
    val displayed = active ?: lastIndex
    var preview by remember(count, rtl, selectedIndex) { mutableStateOf<Float?>(null) }
    var dragFraction by remember(count, rtl, selectedIndex) { mutableFloatStateOf(0f) }
    val motion = rememberLiquidTabMotion(
        target = preview ?: displayed.coerceAtLeast(0).toFloat(),
        pressed = preview != null,
        count = count,
    )
    // 例外：整块底板只响应拖动的偏移，回弹与滑块的位置弹簧独立。
    val pull by animateFloatAsState(dragFraction, spring(1f, 300f), label = "panelOffset")
    val lightAngle = rememberGlassLightAngle()
    val colors = MiuixTheme.colorScheme
    val panel = rememberGraphicsLayer()
    val accent = rememberGraphicsLayer()

    Box(
        Modifier
            .pointerInput(count, rtl, selectedIndex) {
                if (active == null) return@pointerInput
                awaitEachGesture {
                    // 子项处理轻点与无障碍操作，拖动在抽屉和子项之前判向并接管。
                    val down = awaitFirstDown(pass = PointerEventPass.Initial)
                    val inset = TabInset.roundToPx()
                    val width = size.width - 2 * inset
                    val index = floatingTabIndex(down.position.x - inset, width, count, rtl)
                        ?: return@awaitEachGesture
                    var position = index.toFloat()
                    preview = position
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
                                if (!change.pressed) {
                                    // 外沿 4dp 之外的其余轻点由 selectable 处理。
                                    if (down.position.x < inset || down.position.x >= size.width - inset) {
                                        change.consume()
                                        select(index)
                                    }
                                    break
                                }
                                if (awaitPointerEvent(PointerEventPass.Final).changes.any { it.isConsumed }) break
                                continue
                            }
                            change.consume()
                            if (!dragging && abs(delta.y) >= abs(delta.x)) break
                            if (change.position.y !in 0f..size.height.toFloat()) break
                            val dx = if (dragging) change.position.x - change.previousPosition.x else delta.x
                            dragging = true
                            position = dragFloatingTab(position, dx, width, count, rtl) ?: break
                            if (!change.pressed) {
                                floatingTabTarget(position.roundToInt(), selectedIndex, count, dragged = true)
                                    ?.let(select)
                                break
                            }
                            dragFraction = (delta.x / size.width).coerceIn(-1f, 1f)
                            preview = position
                        }
                    } finally {
                        preview = null
                        dragFraction = 0f
                    }
                }
            }
            .graphicsLayer { translationX = 4.dp.toPx() * pull.sign * EaseOut.transform(abs(pull)) },
    ) {
        // 底板和中性色标签共用缩放；滑块在外面单独伸展，不受底板圆角裁剪。
        Box(
            Modifier.graphicsLayer {
                scaleX = 1f + 16.dp.toPx() / size.width.coerceAtLeast(1f) * motion.pressure
                scaleY = scaleX
            }.shadow(10.dp, CircleShape, clip = false),
        ) {
            Box(
                Modifier.matchParentSize()
                    .drawWithContent {
                        panel.record { this@drawWithContent.drawContent() }
                        drawLayer(panel)
                    }
                    .liquidGlassPanel(backdrop, colors.surfaceContainer, lightAngle),
            )
            Box(Modifier.padding(horizontal = TabInset)) {
                MiuixNavigationTabs(
                    items, displayed, height,
                    onSelect = { index -> floatingTabTarget(index, selectedIndex, count, dragged = false)?.let(select) },
                    glassTint = colors.onSurface,
                )
            }
        }
        if (displayed < 0) return@Box

        // 只录制强调色图文，滑块取样时再合到底板上。副本没有点击事件，也不参与读屏。
        Box(
            Modifier.matchParentSize()
                .drawWithContent { accent.record { this@drawWithContent.drawContent() } }
                .padding(horizontal = TabInset),
        ) {
            MiuixNavigationTabs(
                items, displayed, height, onSelect = null, glassTint = colors.primary,
                scale = { 1f + motion.pressure * 0.2f },
            )
        }
        Box(
            Modifier.matchParentSize().liquidGlassIndicator(
                backdrop, panel, accent, colors.surfaceContainer, lightAngle,
                count = count, inset = TabInset, motion = motion,
            ),
        )
    }
}
