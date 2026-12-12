package edu.jxslu.schedule.ui.theme

import android.graphics.RenderEffect as AndroidRenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.neverEqualPolicy
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private const val QuarterTurn = (PI / 2).toFloat()
private const val LightStep = (PI / 60).toFloat()

// 底板与滑块共用一个监听器。平放时使用顶光，倾斜后按 3° 分档，避免细小抖动触发重绘。
@Composable
internal fun rememberGlassLightAngle(): State<Float> {
    val angle = remember { mutableFloatStateOf(-QuarterTurn) }
    if (!rememberAnimationsEnabled()) return angle
    val view = LocalView.current
    val manager = remember(view) { view.context.getSystemService(SensorManager::class.java) } ?: return angle
    val gravity = remember(manager) { manager.getDefaultSensor(Sensor.TYPE_GRAVITY) } ?: return angle
    LifecycleResumeEffect(view) {
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val x = event.values[0]
                val y = event.values[1]
                val rotation = view.display?.rotation ?: 0
                angle.floatValue = if (!x.isFinite() || !y.isFinite() || x * x + y * y < 1f) {
                    -QuarterTurn
                } else {
                    val direction = atan2(-y, x) - rotation * QuarterTurn
                    (direction / LightStep).roundToInt() * LightStep
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        manager.registerListener(listener, gravity, SensorManager.SENSOR_DELAY_UI)
        onPauseOrDispose { manager.unregisterListener(listener) }
    }
    return angle
}

private fun edgeLight(size: Size, angle: Float): Brush {
    val center = Offset(size.width / 2f, size.height / 2f)
    val light = Offset(center.x * cos(angle), center.y * sin(angle))
    return Brush.linearGradient(
        listOf(Color.White, Color.Transparent, Color.White.copy(alpha = 0.55f)),
        start = center + light,
        end = center - light,
    )
}

@Composable
internal fun Modifier.liquidGlassPanel(
    backdrop: MiuixBackdrop?,
    tint: Color,
    lightAngle: State<Float>,
): Modifier {
    val lens = if (backdrop != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        remember { GlassLens(indicator = false) }
    } else null
    return clip(CircleShape)
        .miuixBackdropLayer(backdrop, 40.dp) { margin ->
            val effect = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                lens?.effect(size, margin, density, 1f)
            } else null
            effect ?: BlurEffect(4.dp.toPx(), 4.dp.toPx(), TileMode.Clamp)
        }
        .drawWithCache {
            val radius = CornerRadius(size.minDimension / 2f)
            val stroke = Stroke(2.dp.toPx())
            val surface = tint.copy(alpha = if (backdrop == null) 0.82f else 0.40f)
            val glint = edgeLight(size, lightAngle.value - QuarterTurn / 2)
            onDrawBehind {
                drawRect(surface)
                drawRoundRect(glint, cornerRadius = radius, alpha = 0.75f, style = stroke)
            }
        }
}

@Composable
internal fun Modifier.liquidGlassIndicator(
    backdrop: MiuixBackdrop?,
    panel: GraphicsLayer,
    accent: GraphicsLayer,
    tint: Color,
    lightAngle: State<Float>,
    count: Int,
    inset: Dp,
    motion: LiquidTabMotion,
): Modifier {
    val lens = if (backdrop != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        remember { GlassLens(indicator = true) }
    } else null
    val refracted = rememberGraphicsLayer()
    val coordinates = remember { mutableStateOf<LayoutCoordinates?>(null, neverEqualPolicy()) }
    return onGloballyPositioned { coordinates.value = it }.drawWithCache {
        val pad = inset.roundToPx().toFloat()
        val barSize = size
        val step = (size.width - 2f * pad) / count
        val pill = Size(step, size.height - 2f * pad)
        if (pill.isEmpty()) return@drawWithCache onDrawBehind {}
        val pivot = Offset(pill.width / 2f, pill.height / 2f)
        val radius = CornerRadius(pill.minDimension / 2f)
        val mask = Path().apply { addRoundRect(RoundRect(Rect(Offset.Zero, pill), radius)) }
        val margin = 24.dp.roundToPx()
        val sampleSize = IntSize(pill.width.roundToInt() + 2 * margin, pill.height.roundToInt() + 2 * margin)
        val glint = edgeLight(pill, lightAngle.value + QuarterTurn)
        val shade = if (tint.luminance() > 0.5f) Color.Black else Color.White
        val stroke = Stroke(2.dp.toPx())
        val rtl = layoutDirection == LayoutDirection.Rtl
        val glow = Brush.radialGradient(
            listOf(Color.White.copy(alpha = 0.12f), Color.Transparent),
            center = pivot,
            radius = pill.minDimension * 1.2f,
        )

        onDrawBehind {
            val progress = motion.pressure
            val index = motion.position
            val x = pad + step * (if (rtl) count - 1f - index else index)
            val sx = motion.scaleX
            val sy = motion.scaleY
            val effect = if (progress > 0f && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                lens?.effect(pill, margin.toFloat(), density, progress)
            } else null

            // 玻璃可独立拉伸，取样时逆变换，图文仍对齐各自的标签中心。只折射一次，避免文字被模糊。
            fun DrawScope.drawTabs() {
                scale(1f / sx, 1f / sy, pivot) {
                    translate(-x, -pad) {
                        // 滑块抬起后会超出底板，边缘此时还需要采样下面的页面。
                        if (backdrop == null) {
                            drawRect(tint, size = barSize)
                        } else if (sx > 1f || sy > 1f) {
                            drawMiuixBackdrop(backdrop, coordinates.value)
                        }
                        drawLayer(panel)
                        drawLayer(accent)
                    }
                }
            }

            if (effect != null) {
                refracted.renderEffect = effect
                refracted.record(size = sampleSize) {
                    translate(margin.toFloat(), margin.toFloat()) { drawTabs() }
                }
            }
            translate(x, pad) {
                scale(sx, sy, pivot) {
                    clipPath(mask) {
                        if (effect != null) {
                            translate(-margin.toFloat(), -margin.toFloat()) { drawLayer(refracted) }
                        } else {
                            drawTabs()
                        }
                        drawRect(shade, alpha = 0.1f * (1f - progress), size = pill)
                        if (progress > 0f) {
                            drawRect(Color.Black, alpha = 0.03f * progress, size = pill)
                            drawRect(glow, alpha = progress, size = pill)
                            // 描边的外半边由胶囊裁剪，向内逐层加深接触阴影。
                            for (i in 1..4) {
                                drawRoundRect(
                                    Color.Black, size = pill, cornerRadius = radius,
                                    alpha = 0.04f * progress, style = Stroke(i * 4.dp.toPx() * progress),
                                )
                            }
                            drawRoundRect(glint, size = pill, cornerRadius = radius, alpha = progress, style = stroke)
                        }
                    }
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private class GlassLens(private val indicator: Boolean) {
    private var program: RuntimeShader? = null
    private var failed = false
    private var lastSize = Size.Zero
    private var lastDensity = 0f
    private var lastPressure = 0f
    private var cachedEffect: RenderEffect? = null

    fun effect(size: Size, margin: Float, density: Float, pressure: Float): RenderEffect? {
        if (failed || size.isEmpty()) return null
        // 移动只改变采样坐标。按压强度或尺寸变化时才重新绑定着色器参数。
        if (size == lastSize && density == lastDensity && pressure == lastPressure) return cachedEffect
        return try {
            val shader = program ?: RuntimeShader(LensShader).also { program = it }
            shader.setFloatUniform("extent", size.width / 2f, size.height / 2f)
            shader.setFloatUniform("margin", margin)
            shader.setFloatUniform("band", ((if (indicator) 10f else 24f) * density * pressure).coerceAtLeast(1f))
            shader.setFloatUniform("depth", (if (indicator) 14f else 24f) * density * pressure)
            shader.setFloatUniform("dispersion", if (indicator) 0.5f else 0f)
            val lens = AndroidRenderEffect.createRuntimeShaderEffect(shader, "page")
            cachedEffect = if (indicator) {
                lens.asComposeRenderEffect()
            } else {
                val blur = AndroidRenderEffect.createBlurEffect(4f * density, 4f * density, Shader.TileMode.CLAMP)
                AndroidRenderEffect.createChainEffect(lens, blur).asComposeRenderEffect()
            }
            lastSize = size
            lastDensity = density
            lastPressure = pressure
            cachedEffect
        } catch (e: RuntimeException) {
            failed = true
            Log.w("LiquidGlass", "Lens unavailable, skipping refraction", e)
            null
        }
    }
}

// 胶囊边缘使用圆弧折射。深度与色散参考 Kyant0/AndroidLiquidGlass (Apache 2.0)
// 和 tiann/KernelSU 419f6772 的 Lens.kt，按胶囊形状简化法线计算。
private const val LensShader = """
uniform shader page;
uniform float2 extent;
uniform float margin;
uniform float band;
uniform float depth;
uniform float dispersion;

half4 main(float2 p) {
    float radius = min(extent.x, extent.y);
    float2 axis = extent - float2(radius);
    float2 q = p - float2(margin) - extent;
    float2 radial = q - clamp(q, -axis, axis);
    float dist = length(radial);
    float2 normal = radial / max(dist, 0.001);
    float edge = clamp(1.0 - (radius - dist) / min(band, radius), 0.0, 1.0);
    float bend = 1.0 - sqrt(max(0.0, 1.0 - edge * edge));
    if (dispersion > 0.0) {
        if (edge <= 0.0) return page.eval(p);
        float2 dir = normal + q / max(length(q), 0.001);
        float2 shift = -dir / max(length(dir), 0.001) * (depth * bend);
        float2 center = p + shift;
        float2 delta = shift * (dispersion * q.x * q.y / (extent.x * extent.y) / 3.0);
        half4 r = page.eval(center + delta * 3.0);
        half4 o = page.eval(center + delta * 2.0);
        half4 y = page.eval(center + delta);
        half4 g = page.eval(center);
        half4 c = page.eval(center - delta);
        half4 b = page.eval(center - delta * 2.0);
        half4 v = page.eval(center - delta * 3.0);
        return half4(
            (r.r + o.r + y.r + 0.5 * v.r) / 3.5,
            (0.5 * o.g + y.g + g.g + c.g) / 3.5,
            (c.b + b.b + v.b) / 3.0,
            (r.a + o.a + y.a + g.a + c.a + b.a + v.a) / 7.0
        );
    }
    half4 c = page.eval(p - normal * (min(depth, radius) * bend));
    half grey = dot(c.rgb, half3(0.213, 0.715, 0.072));
    c.rgb = clamp(mix(half3(grey), c.rgb, 1.5), half3(0.0), half3(c.a));
    return c;
}
"""
