package edu.jxslu.schedule.ui.theme

import android.app.Activity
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Density
import androidx.core.view.WindowCompat
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamicColorScheme
import edu.jxslu.schedule.domain.FontScalePolicy
import edu.jxslu.schedule.domain.MiuixAppearance
import edu.jxslu.schedule.domain.MiuixColorStyle
import edu.jxslu.schedule.domain.ThemePalette
import edu.jxslu.schedule.domain.UiStyle
import top.yukonga.miuix.kmp.theme.Colors
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.TextStyles
import top.yukonga.miuix.kmp.theme.darkColorScheme as miuixDarkColorScheme
import top.yukonga.miuix.kmp.theme.lightColorScheme as miuixLightColorScheme

internal val LocalMiuixAppearance = compositionLocalOf { MiuixAppearance() }

internal val supportsMonet: Boolean get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

@Composable
fun JuwTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    palette: ThemePalette = ThemePalette.SkyBlue,
    content: @Composable () -> Unit,
) {
    val uiStyle = LocalUiStyle.current
    val appearance = LocalMiuixAppearance.current.takeIf { uiStyle == UiStyle.Miuix }
    if (appearance != null) {
        MiuixSystemBarIcons(darkTheme)
    }
    val appColors = appearanceColorScheme(darkTheme, appearance?.monet ?: dynamicColor, palette, appearance)
    val miuixColors = rememberMiuixColors(appColors, darkTheme, appearance)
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

/** 页面缩放调整 dp 密度，固定字体大小调整 sp 的倍率。弹层继承同一份密度。 */
@Composable
internal fun ProvideAppDensity(fontScaleLocked: Boolean, pageScale: Float, content: @Composable () -> Unit) {
    val density = LocalDensity.current
    val fontScale = FontScalePolicy.effectiveFontScale(fontScaleLocked, density.fontScale)
    val effectiveDensity = remember(density, pageScale, fontScale) {
        if (pageScale == 1f && fontScale == density.fontScale) density
        else Density(density.density * pageScale, fontScale)
    }
    CompositionLocalProvider(LocalDensity provides effectiveDensity, content = content)
}

@Composable
private fun MiuixSystemBarIcons(darkTheme: Boolean) {
    val window = (LocalContext.current as? Activity)?.window ?: return
    DisposableEffect(window, darkTheme) {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        val previousStatus = controller.isAppearanceLightStatusBars
        val previousNavigation = controller.isAppearanceLightNavigationBars
        controller.isAppearanceLightStatusBars = !darkTheme
        controller.isAppearanceLightNavigationBars = !darkTheme
        onDispose {
            controller.isAppearanceLightStatusBars = previousStatus
            controller.isAppearanceLightNavigationBars = previousNavigation
        }
    }
}

@Composable
internal fun miuixPreviewColors(
    dark: Boolean,
    palette: ThemePalette,
    appearance: MiuixAppearance,
): Colors {
    val scheme = appearanceColorScheme(dark, appearance.monet, palette, appearance)
    return rememberMiuixColors(scheme, dark, appearance)
}

@Composable
private fun rememberMiuixColors(app: ColorScheme, dark: Boolean, appearance: MiuixAppearance?): Colors {
    val monet = appearance?.monet == true && supportsMonet
    val pureBlack = monet && dark && appearance?.pureBlack == true
    return remember(app, dark, monet, pureBlack) {
        miuixColorsWithAppAccent(app, dark, monet, pureBlack)
    }
}

@Composable
private fun appearanceColorScheme(
    dark: Boolean,
    dynamicColor: Boolean,
    palette: ThemePalette,
    miuix: MiuixAppearance?,
): ColorScheme {
    if (!dynamicColor || !supportsMonet) return paletteScheme(palette, dark)
    val context = LocalContext.current
    if (miuix == null || (miuix.keyColor.argb == null && miuix.colorStyle == MiuixColorStyle.TonalSpot)) {
        return if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    }
    val seed = miuix.keyColor.argb?.let { Color(it) } ?: dynamicLightColorScheme(context).primary
    return remember(seed, dark, miuix.colorStyle) {
        dynamicColorScheme(
            seedColor = seed,
            isDark = dark,
            isAmoled = false,
            style = PaletteStyle.valueOf(miuix.colorStyle.name),
        )
    }
}

private data class MaterialTokens(val colors: ColorScheme, val typography: Typography)

private fun miuixColorsWithAppAccent(app: ColorScheme, dark: Boolean, monet: Boolean, pureBlack: Boolean): Colors {
    val native = if (dark) miuixDarkColorScheme() else miuixLightColorScheme()
    val base = if (monet) {
        native.copy(
            background = if (pureBlack) Color.Black else app.background,
            onBackground = app.onBackground,
            onBackgroundVariant = app.onSurfaceVariant,
            surface = if (pureBlack) Color.Black else app.surfaceContainerLow,
            onSurface = app.onSurface,
            onSurfaceSecondary = app.onSurfaceVariant,
            onSurfaceVariantSummary = app.onSurfaceVariant,
            onSurfaceVariantActions = app.onSurfaceVariant,
            secondaryVariant = app.surfaceVariant,
            onSecondaryVariant = app.onSurfaceVariant,
            secondaryContainerVariant = app.secondaryContainer,
            onSecondaryContainerVariant = app.onSecondaryContainer,
            surfaceContainer = app.surfaceContainer,
            onSurfaceContainer = app.onSurface,
            onSurfaceContainerVariant = app.onSurfaceVariant,
            surfaceContainerHigh = app.surfaceContainerHigh,
            onSurfaceContainerHigh = app.onSurface,
            surfaceContainerHighest = app.surfaceContainerHighest,
            onSurfaceContainerHighest = app.onSurface,
            outline = app.outline,
            dividerLine = app.outlineVariant,
        )
    } else {
        native
    }
    val disabledAccent = lerp(base.surface, app.primary, 0.32f)
    val disabledAccentContent = lerp(disabledAccent, base.onSurface, 0.38f)
    return base.copy(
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
