package edu.jxslu.schedule.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.contentColorFor
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import edu.jxslu.schedule.domain.UiStyle
import edu.jxslu.schedule.ui.theme.LocalUiStyle
import edu.jxslu.schedule.ui.theme.Motion
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator as MiuixCircularProgressIndicator
import top.yukonga.miuix.kmp.basic.LinearProgressIndicator as MiuixLinearProgressIndicator
import top.yukonga.miuix.kmp.basic.ProgressIndicatorDefaults as MiuixProgressDefaults
import top.yukonga.miuix.kmp.basic.Scaffold as MiuixScaffold
import top.yukonga.miuix.kmp.basic.Surface as MiuixSurface
import top.yukonga.miuix.kmp.basic.TabRowDefaults
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.MiuixIndication
import top.yukonga.miuix.kmp.utils.SmoothRoundedCornerShape

internal val usesMiuix: Boolean
    @Composable get() = LocalUiStyle.current == UiStyle.Miuix

@Composable
internal fun nativeCorner(materialShape: Shape, radius: Dp): Shape =
    if (usesMiuix) remember(radius) { SmoothRoundedCornerShape(radius) } else materialShape

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun NativePageScaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    snackbarHost: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    containerColor: Color = MaterialTheme.colorScheme.background,
    contentWindowInsets: WindowInsets = ScaffoldDefaults.contentWindowInsets,
    content: @Composable (PaddingValues) -> Unit,
) {
    if (usesMiuix) {
        CompositionLocalProvider(LocalContentColor provides contentColorFor(containerColor)) {
            MiuixScaffold(
                modifier = modifier,
                topBar = topBar,
                bottomBar = bottomBar,
                snackbarHost = snackbarHost,
                floatingActionButton = floatingActionButton,
                // Menus and dialogs use the anchored Android window.
                popupHost = {},
                containerColor = containerColor,
                contentWindowInsets = contentWindowInsets,
                content = content,
            )
        }
    } else {
        Scaffold(
            modifier = modifier,
            topBar = topBar,
            bottomBar = bottomBar,
            snackbarHost = snackbarHost,
            floatingActionButton = floatingActionButton,
            containerColor = containerColor,
            contentWindowInsets = contentWindowInsets,
            content = content,
        )
    }
}

@Composable
internal fun NativeSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RectangleShape,
    color: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = contentColorFor(color),
    tonalElevation: Dp = 0.dp,
    shadowElevation: Dp = 0.dp,
    content: @Composable () -> Unit,
) {
    if (usesMiuix) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            MiuixSurface(
                modifier = modifier,
                shape = shape,
                color = color,
                shadowElevation = shadowElevation,
                content = content,
            )
        }
    } else {
        Surface(
            modifier = modifier,
            shape = shape,
            color = color,
            contentColor = contentColor,
            tonalElevation = tonalElevation,
            shadowElevation = shadowElevation,
            content = content,
        )
    }
}

@Composable
internal fun NativeFilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    if (usesMiuix) {
        MiuixChoice(
            selected = selected,
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            leadingIcon = leadingIcon,
            label = label,
        )
    } else {
        FilterChip(
            selected = selected,
            onClick = onClick,
            label = label,
            modifier = modifier,
            enabled = enabled,
            leadingIcon = leadingIcon,
        )
    }
}

@Composable
internal fun NativeAssistChip(onClick: () -> Unit, label: @Composable () -> Unit) {
    if (usesMiuix) {
        MiuixChoice(null, onClick, label = label)
    } else {
        AssistChip(onClick = onClick, label = label)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun NativeSegments(
    labels: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    miuixEqualWidth: Boolean = true,
    miuixMinHeight: Dp = 32.dp,
) {
    if (usesMiuix) {
        // TabRowWithContour 按屏幕宽度分配标签。沿用父布局的宽度，兼容卡片和紧凑工具栏。
        val shape = remember { SmoothRoundedCornerShape(TabRowDefaults.TabRowWithContourCornerRadius + 3.dp) }
        Row(
            modifier = modifier
                .clip(shape)
                .background(MiuixTheme.colorScheme.surfaceContainer)
                .padding(3.dp)
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            labels.forEachIndexed { index, label ->
                MiuixChoice(
                    selected = selectedIndex == index,
                    onClick = { onSelect(index) },
                    modifier = if (miuixEqualWidth) Modifier.weight(1f) else Modifier,
                    grouped = true,
                    minHeight = miuixMinHeight,
                ) {
                    Text(label, fontWeight = if (selectedIndex == index) FontWeight.Bold else FontWeight.Normal)
                }
            }
        }
    } else {
        SingleChoiceSegmentedButtonRow(modifier) {
            labels.forEachIndexed { index, label ->
                val shape = SegmentedButtonDefaults.itemShape(index = index, count = labels.size)
                val onClick = { onSelect(index) }
                if (compact) {
                    SegmentedButton(
                        selected = selectedIndex == index,
                        onClick = onClick,
                        icon = {},
                        shape = shape,
                        modifier = Modifier.height(36.dp),
                    ) { Text(label, style = MaterialTheme.typography.labelMedium) }
                } else {
                    SegmentedButton(selected = selectedIndex == index, onClick = onClick, shape = shape) {
                        Text(label)
                    }
                }
            }
        }
    }
}

@Composable
private fun MiuixChoice(
    selected: Boolean?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    grouped: Boolean = false,
    enabled: Boolean = true,
    minHeight: Dp = 32.dp,
    leadingIcon: (@Composable () -> Unit)? = null,
    label: @Composable () -> Unit,
) {
    val colors = MiuixTheme.colorScheme
    val shape = remember(grouped) {
        val radius = if (grouped) TabRowDefaults.TabRowWithContourCornerRadius else TabRowDefaults.TabRowCornerRadius
        SmoothRoundedCornerShape(radius)
    }
    val interaction = remember { MutableInteractionSource() }
    val indication = remember(colors.onSurface) { MiuixIndication(colors.onSurface) }
    val click = if (selected == null) {
        Modifier.clickable(
            interactionSource = interaction,
            indication = indication,
            enabled = enabled,
            role = Role.Button,
            onClick = onClick,
        )
    } else {
        Modifier.selectable(
            selected = selected,
            enabled = enabled,
            interactionSource = interaction,
            indication = indication,
            role = if (grouped) Role.RadioButton else Role.Checkbox,
            onClick = onClick,
        )
    }
    val fill by animateColorAsState(
        targetValue = when {
            grouped && selected == true -> colors.surface
            selected == true -> colors.primaryContainer
            else -> colors.surfaceContainer
        },
        animationSpec = Motion.state(),
        label = "MiuixChoice",
    )
    val foreground = when {
        !enabled -> colors.disabledOnSurface
        grouped -> if (selected == true) colors.onSurface else colors.onSurfaceVariantSummary
        selected == true -> colors.onPrimaryContainer
        else -> colors.onSurface
    }
    Row(
        modifier = modifier
            .then(if (grouped) Modifier else Modifier.minimumInteractiveComponentSize())
            .padding(vertical = if (grouped) 0.dp else 4.dp)
            .clip(shape)
            .background(fill)
            .then(click)
            .heightIn(min = minHeight)
            .padding(horizontal = 12.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(LocalContentColor provides foreground) {
            leadingIcon?.invoke()
            ProvideTextStyle(MaterialTheme.typography.labelLarge, label)
        }
    }
}

@Composable
internal fun NativeCircularProgress(
    modifier: Modifier = Modifier,
    strokeWidth: Dp = ProgressIndicatorDefaults.CircularStrokeWidth,
    color: Color = ProgressIndicatorDefaults.circularColor,
) {
    if (usesMiuix) {
        MiuixCircularProgressIndicator(
            modifier = modifier.progressSemantics(),
            strokeWidth = strokeWidth,
            colors = MiuixProgressDefaults.progressIndicatorColors(foregroundColor = color),
        )
    } else {
        CircularProgressIndicator(modifier = modifier, strokeWidth = strokeWidth, color = color)
    }
}

@Composable
internal fun NativeLinearProgress(modifier: Modifier = Modifier) {
    if (usesMiuix) {
        MiuixLinearProgressIndicator(modifier = modifier.progressSemantics(), height = 4.dp)
    } else {
        LinearProgressIndicator(modifier = modifier)
    }
}

@Composable
internal fun NativeLinearProgress(
    progress: () -> Float,
    modifier: Modifier,
    color: Color,
    trackColor: Color,
) {
    if (usesMiuix) {
        val value = progress().coerceIn(0f, 1f)
        MiuixLinearProgressIndicator(
            progress = value,
            modifier = modifier.progressSemantics(value),
            height = 4.dp,
            colors = MiuixProgressDefaults.progressIndicatorColors(
                foregroundColor = color,
                backgroundColor = trackColor,
            ),
        )
    } else {
        LinearProgressIndicator(progress = progress, modifier = modifier, color = color, trackColor = trackColor)
    }
}
