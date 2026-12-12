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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalView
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

@Composable
internal fun Modifier.liquidGlass(
    backdrop: MiuixBackdrop?,
    tint: Color,
    shape: Shape,
    indicator: Boolean,
    pressure: Float,
    lightAngle: State<Float>,
): Modifier {
    val lens = if (backdrop != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        remember(indicator) { GlassLens(indicator) }
    } else null
    // 滑块静止时透出底板，按下才叠加独立透镜。旧系统沿用底板的模糊。
    val source = if (indicator && lens == null) null else backdrop
    return clip(shape)
        .miuixBackdropLayer(
            backdrop = source,
            padding = if (indicator) 24.dp else 40.dp,
            alpha = { if (indicator) pressure else 1f },
        ) { margin ->
            val effect = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                lens?.effect(size, margin, density, if (indicator) pressure else 1f)
            } else null
            effect ?: BlurEffect(4.dp.toPx(), 4.dp.toPx(), TileMode.Clamp)
        }
        .drawWithCache {
            val outline = shape.createOutline(size, layoutDirection, this)
            val stroke = Stroke(2.dp.toPx()) // 外半边已被胶囊裁掉。
            val shade = if (tint.luminance() > 0.5f) Color.Black else Color.White
            val surface = tint.copy(alpha = if (backdrop == null) 0.82f else 0.40f)
            val angle = lightAngle.value + if (indicator) QuarterTurn else -QuarterTurn / 2f
            val center = Offset(size.width / 2f, size.height / 2f)
            val light = Offset(size.width * cos(angle), size.height * sin(angle)) * 0.5f
            val glint = Brush.linearGradient(
                listOf(Color.White, Color.Transparent, Color.White.copy(alpha = 0.55f)),
                start = center + light,
                end = center - light,
            )
            onDrawBehind {
                if (indicator) {
                    if (source != null) drawRect(surface, alpha = pressure)
                    drawRect(shade, alpha = 0.10f - 0.07f * pressure)
                } else {
                    drawRect(surface)
                }
                drawRect(glint, alpha = 0.05f + 0.12f * pressure)
                drawOutline(outline, glint, alpha = 0.26f + 0.42f * pressure, style = stroke)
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
            shader.setFloatUniform("dispersion", if (indicator) 0.5f * density * pressure else 0f)
            val lens = AndroidRenderEffect.createRuntimeShaderEffect(shader, "page")
            val blur = AndroidRenderEffect.createBlurEffect(4f * density, 4f * density, Shader.TileMode.CLAMP)
            cachedEffect = AndroidRenderEffect.createChainEffect(lens, blur).asComposeRenderEffect()
            lastSize = size
            lastDensity = density
            lastPressure = pressure
            cachedEffect
        } catch (e: RuntimeException) {
            failed = true
            Log.w("LiquidGlass", "Lens unavailable, using blur", e)
            null
        }
    }
}

// 用到胶囊中轴线段的距离求法线。仅在边缘带内偏移采样，中心保持原位。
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
    float2 uv = p - normal * (min(depth, radius) * bend);
    half4 c = page.eval(uv);
    if (dispersion > 0.0 && edge > 0.0) {
        float2 shift = normal * (dispersion * edge);
        c.r = page.eval(uv + shift).r;
        c.b = page.eval(uv - shift).b;
    }
    half grey = dot(c.rgb, half3(0.213, 0.715, 0.072));
    c.rgb = clamp(mix(half3(grey), c.rgb, 1.5), half3(0.0), half3(c.a));
    return c;
}
"""
