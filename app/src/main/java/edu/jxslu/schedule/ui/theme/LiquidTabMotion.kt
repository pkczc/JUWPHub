package edu.jxslu.schedule.ui.theme

import androidx.compose.animation.core.AnimationState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateTo
import androidx.compose.animation.core.isFinished
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.MotionDurationScale
import kotlinx.coroutines.flow.first
import kotlin.math.abs
import kotlin.math.sqrt

// 例外：跟手时目标逐帧变化，需保留弹簧速度。动画参数参考 tiann/KernelSU 419f6772。
private const val Threshold = 0.001f
private val TravelSpring = spring(1f, 1000f, Threshold)
private val ScaleXSpring = spring(0.6f, 250f, Threshold)
private val ScaleYSpring = spring(0.7f, 250f, Threshold)
private const val PressedScale = 78f / 56f
private const val ReleaseFraction = 0.025f
private val ReleaseSpeed = ReleaseFraction * sqrt(TravelSpring.stiffness)

@Stable
internal class LiquidTabMotion(
    position: State<Float>,
    pressure: State<Float>,
    private val width: State<Float>,
    private val height: State<Float>,
) {
    val position: Float by position
    val pressure: Float by pressure
    internal var velocity by mutableFloatStateOf(0f)
    val scaleX: Float get() = width.value / (1f - (velocity * 0.075f).coerceIn(-0.2f, 0.2f))
    val scaleY: Float get() = height.value * (1f - (velocity * 0.025f).coerceIn(-0.2f, 0.2f))
}

@Composable
internal fun rememberLiquidTabMotion(
    target: Float,
    pressed: Boolean,
    count: Int,
): LiquidTabMotion {
    val durationScale = rememberCoroutineScope().coroutineContext[MotionDurationScale]
    val enabled = durationScale?.let { it.scaleFactor > 0f } ?: rememberAnimationsEnabled()
    if (!enabled) {
        val position = rememberUpdatedState(target)
        return remember {
            val scale = mutableFloatStateOf(1f)
            LiquidTabMotion(position, mutableFloatStateOf(0f), scale, scale)
        }
    }

    val span = (count - 1).coerceAtLeast(1).toFloat()
    val slide = remember(count) { AnimationState(target) }
    var lifted by remember(count) { mutableStateOf(false) }
    val scale = if (lifted) PressedScale else 1f
    val pressure = animateFloatAsState(if (lifted) 1f else 0f, TravelSpring, Threshold, "tabPressure")
    val width = animateFloatAsState(scale, ScaleXSpring, Threshold, "tabScaleX")
    val height = animateFloatAsState(scale, ScaleYSpring, Threshold, "tabScaleY")
    val motion = remember(slide) { LiquidTabMotion(slide, pressure, width, height) }

    LaunchedEffect(slide, target) {
        slide.animateTo(target, TravelSpring, sequentialAnimation = !slide.isFinished) {
            motion.velocity = velocity / span
        }
    }
    LaunchedEffect(motion, target, pressed) {
        // 轻点的按下和松开可能合并到同一帧，此时仅凭目标变化也要抬起。
        if (pressed || motion.position != target) lifted = true
        if (!pressed && lifted) {
            // 连点反向时可能高速穿过目标，速度也要降至临界阻尼的 ω × 容差以内。
            snapshotFlow {
                motion.pressure >= 0.9f &&
                    abs(motion.position - target) < ReleaseFraction * span &&
                    abs(motion.velocity) < ReleaseSpeed
            }.first { it }
            lifted = false
        }
    }
    return motion
}
