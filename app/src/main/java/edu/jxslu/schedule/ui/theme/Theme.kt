package edu.jxslu.schedule.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import edu.jxslu.schedule.domain.ThemePalette
import edu.jxslu.schedule.domain.UiStyle
import top.yukonga.miuix.kmp.theme.Colors
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.TextStyles
import top.yukonga.miuix.kmp.theme.darkColorScheme as miuixDarkColorScheme
import top.yukonga.miuix.kmp.theme.lightColorScheme as miuixLightColorScheme

@Composable
fun JuwTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    palette: ThemePalette = ThemePalette.SkyBlue,
    content: @Composable () -> Unit,
) {
    // 优先级：动态取色（Material You，Android 12+，默认关）> 内置配色 > 晴空蓝兜底
    val appColors = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        else -> paletteScheme(palette, darkTheme)
    }
    val miuixColors = remember(appColors, darkTheme) {
        miuixColorsWithAppAccent(appColors, darkTheme)
    }
    val uiStyle = LocalUiStyle.current
    // 两层始终在同一组合位置，切换风格时导航与页面的 remember 状态仍有效。
    // MaterialTheme 在内层，保留 Material 组件和既有点击区的 ripple。
    MiuixTheme(colors = miuixColors) {
        val tokens = when (uiStyle) {
            UiStyle.Material3 -> MaterialTokens(appColors, JuwTypography)
            UiStyle.Miuix -> {
                val colors = MiuixTheme.colorScheme
                val textStyles = MiuixTheme.textStyles
                remember(appColors, colors, textStyles) {
                    MaterialTokens(appColors.withMiuixSurfaces(colors), materialTypography(textStyles))
                }
            }
        }
        MaterialTheme(colorScheme = tokens.colors, typography = tokens.typography) {
            // 只画 background 的页面也需要正确的默认文字色，Surface 等组件仍可覆盖。
            CompositionLocalProvider(LocalContentColor provides tokens.colors.onBackground) {
                ProvideSemanticColors(darkTheme, content)
            }
        }
    }
}

private data class MaterialTokens(val colors: ColorScheme, val typography: Typography)

private fun miuixColorsWithAppAccent(app: ColorScheme, dark: Boolean): Colors {
    val native = if (dark) miuixDarkColorScheme() else miuixLightColorScheme()
    val disabledAccent = lerp(native.surface, app.primary, 0.32f)
    val disabledAccentContent = lerp(disabledAccent, native.onSurface, 0.38f)
    return native.copy(
        primary = app.primary,
        onPrimary = app.onPrimary,
        primaryVariant = app.primary,
        onPrimaryVariant = app.onPrimary,
        disabledPrimary = disabledAccent,
        disabledPrimaryButton = disabledAccent,
        disabledPrimarySlider = disabledAccent,
        disabledOnPrimary = disabledAccentContent,
        disabledOnPrimaryButton = disabledAccentContent,
        primaryContainer = app.primaryContainer,
        onPrimaryContainer = app.onPrimaryContainer,
        tertiaryContainer = app.primaryContainer,
        onTertiaryContainer = app.onPrimaryContainer,
        tertiaryContainerVariant = app.primaryContainer,
    )
}

private fun ColorScheme.withMiuixSurfaces(miuix: Colors): ColorScheme = copy(
    background = miuix.background,
    onBackground = miuix.onBackground,
    surface = miuix.surface,
    onSurface = miuix.onSurface,
    surfaceVariant = miuix.secondaryVariant,
    onSurfaceVariant = miuix.onSurfaceSecondary,
    surfaceDim = miuix.background,
    surfaceBright = miuix.surface,
    surfaceContainerLowest = miuix.background,
    surfaceContainerLow = miuix.surfaceContainer,
    surfaceContainer = miuix.surface,
    surfaceContainerHigh = miuix.surfaceContainerHigh,
    surfaceContainerHighest = miuix.surfaceContainerHighest,
    outlineVariant = miuix.dividerLine,
)

private fun materialTypography(miuix: TextStyles): Typography = JuwTypography.copy(
    headlineLarge = JuwTypography.headlineLarge.withMiuixText(miuix.title1),
    headlineMedium = JuwTypography.headlineMedium.withMiuixText(miuix.title2),
    headlineSmall = JuwTypography.headlineSmall.withMiuixText(miuix.title3),
    titleLarge = JuwTypography.titleLarge.withMiuixText(miuix.title4),
    titleMedium = JuwTypography.titleMedium.withMiuixText(miuix.headline1),
    titleSmall = JuwTypography.titleSmall.withMiuixText(miuix.headline2),
    bodyLarge = JuwTypography.bodyLarge.withMiuixText(miuix.main),
    bodyMedium = JuwTypography.bodyMedium.withMiuixText(miuix.body2),
    bodySmall = JuwTypography.bodySmall.withMiuixText(miuix.footnote1),
    labelLarge = JuwTypography.labelLarge.withMiuixText(miuix.body2),
    labelMedium = JuwTypography.labelMedium.withMiuixText(miuix.footnote1),
    labelSmall = JuwTypography.labelSmall.withMiuixText(miuix.footnote2),
)

// Material 的文字颜色应由各自的容器提供，例如主色按钮上的 onPrimary。
private fun TextStyle.withMiuixText(style: TextStyle): TextStyle =
    merge(style.copy(color = Color.Unspecified))
