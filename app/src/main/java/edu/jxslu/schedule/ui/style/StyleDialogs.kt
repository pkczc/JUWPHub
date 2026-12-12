package edu.jxslu.schedule.ui.style

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalAbsoluteTonalElevation
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.LocalTonalElevationEnabled
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.MenuItemColors
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import edu.jxslu.schedule.ui.theme.LocalUiStyle
import edu.jxslu.schedule.ui.theme.Motion
import edu.jxslu.schedule.domain.UiStyle
import top.yukonga.miuix.kmp.basic.ListPopupDefaults
import top.yukonga.miuix.kmp.basic.PopupPositionProvider as MiuixPopupPositionProvider
import top.yukonga.miuix.kmp.extra.SuperDialogDefaults
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.MiuixIndication
import top.yukonga.miuix.kmp.utils.SmoothRoundedCornerShape
import androidx.compose.material3.AlertDialog as MaterialAlertDialog
import androidx.compose.material3.DropdownMenu as MaterialDropdownMenu
import androidx.compose.material3.DropdownMenuItem as MaterialDropdownMenuItem
import top.yukonga.miuix.kmp.basic.Surface as MiuixSurface

private val useMiuix: Boolean
    @Composable get() = LocalUiStyle.current == UiStyle.Miuix

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    dismissButton: (@Composable () -> Unit)? = null,
    icon: (@Composable () -> Unit)? = null,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
    shape: Shape = if (useMiuix) SmoothRoundedCornerShape(32.dp) else AlertDialogDefaults.shape,
    containerColor: Color = if (useMiuix) SuperDialogDefaults.backgroundColor() else AlertDialogDefaults.containerColor,
    iconContentColor: Color = if (useMiuix) MiuixTheme.colorScheme.onSurface else AlertDialogDefaults.iconContentColor,
    titleContentColor: Color = if (useMiuix) SuperDialogDefaults.titleColor() else AlertDialogDefaults.titleContentColor,
    textContentColor: Color = if (useMiuix) SuperDialogDefaults.summaryColor() else AlertDialogDefaults.textContentColor,
    tonalElevation: Dp = AlertDialogDefaults.TonalElevation,
    properties: DialogProperties = DialogProperties(),
) {
    if (!useMiuix) {
        MaterialAlertDialog(
            onDismissRequest = onDismissRequest,
            confirmButton = confirmButton,
            modifier = modifier,
            dismissButton = dismissButton,
            icon = icon,
            title = title,
            text = text,
            shape = shape,
            containerColor = containerColor,
            iconContentColor = iconContentColor,
            titleContentColor = titleContentColor,
            textContentColor = textContentColor,
            tonalElevation = tonalElevation,
            properties = properties,
        )
        return
    }

    // BasicAlertDialog keeps the Android window, including DialogWindowProvider for the caller's fade effect.
    BasicAlertDialog(
        onDismissRequest = onDismissRequest,
        modifier = modifier.widthIn(max = 420.dp),
        properties = properties,
    ) {
        val styles = MiuixTheme.textStyles
        val absoluteElevation = LocalAbsoluteTonalElevation.current + tonalElevation
        val materialColors = MaterialTheme.colorScheme
        val surfaceColor = if (containerColor == materialColors.surface && LocalTonalElevationEnabled.current) {
            materialColors.surfaceColorAtElevation(absoluteElevation)
        } else {
            containerColor
        }
        CompositionLocalProvider(LocalAbsoluteTonalElevation provides absoluteElevation) {
            MiuixSurface(shape = shape, color = surfaceColor, border = miuixGlassBorder()) {
                val insideMargin = SuperDialogDefaults.insideMargin
                Column(Modifier.padding(horizontal = insideMargin.width, vertical = insideMargin.height)) {
                    if (icon != null) {
                        Box(Modifier.align(Alignment.CenterHorizontally).padding(bottom = 12.dp)) {
                            CompositionLocalProvider(LocalContentColor provides iconContentColor, content = icon)
                        }
                    }
                    if (title != null) {
                        Box(Modifier.align(Alignment.CenterHorizontally).padding(bottom = 12.dp)) {
                            CompositionLocalProvider(
                                LocalContentColor provides titleContentColor,
                                LocalTextStyle provides styles.title4.copy(
                                    color = Color.Unspecified,
                                    fontWeight = FontWeight.Medium,
                                    textAlign = TextAlign.Center,
                                ),
                                content = title,
                            )
                        }
                    }
                    if (text != null) {
                        Box(Modifier.weight(1f, fill = false).padding(bottom = 16.dp)) {
                            CompositionLocalProvider(
                                LocalContentColor provides textContentColor,
                                LocalTextStyle provides styles.body1.copy(color = Color.Unspecified),
                                content = text,
                            )
                        }
                    }
                    val buttonStyle = styles.button.copy(color = Color.Unspecified)
                    MaterialTheme(typography = MaterialTheme.typography.copy(labelLarge = buttonStyle)) {
                        CompositionLocalProvider(
                            LocalContentColor provides MiuixTheme.colorScheme.primary,
                            LocalTextStyle provides buttonStyle,
                        ) {
                            BoxWithConstraints(Modifier.fillMaxWidth()) {
                                val gap = 20.dp
                                // 只约束槽位，避免权重传进更新、问渠弹窗的多按钮 Row。
                                // 按像素向下取整，奇数宽度也能并排放下两个短按钮。
                                val slot = if (dismissButton == null) Modifier.fillMaxWidth() else {
                                    val half = with(LocalDensity.current) {
                                        ((constraints.maxWidth - gap.roundToPx()).coerceAtLeast(0) / 2).toDp()
                                    }
                                    Modifier.widthIn(min = half)
                                }
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(gap, Alignment.End),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    if (dismissButton != null) {
                                        Box(slot, propagateMinConstraints = true) {
                                            CompositionLocalProvider(LocalMiuixDialogConfirmButton provides false, content = dismissButton)
                                        }
                                    }
                                    Box(slot, propagateMinConstraints = true) {
                                        CompositionLocalProvider(LocalMiuixDialogConfirmButton provides true, content = confirmButton)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    offset: DpOffset = DpOffset.Zero,
    scrollState: ScrollState = rememberScrollState(),
    properties: PopupProperties = PopupProperties(focusable = true),
    shape: Shape = if (useMiuix) SmoothRoundedCornerShape(16.dp) else MenuDefaults.shape,
    containerColor: Color = if (useMiuix) miuixPanelColor else MenuDefaults.containerColor,
    tonalElevation: Dp = MenuDefaults.TonalElevation,
    shadowElevation: Dp = if (useMiuix) 11.dp else MenuDefaults.ShadowElevation,
    border: BorderStroke? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (!useMiuix) {
        MaterialDropdownMenu(
            expanded = expanded,
            onDismissRequest = onDismissRequest,
            modifier = modifier,
            offset = offset,
            scrollState = scrollState,
            properties = properties,
            shape = shape,
            containerColor = containerColor,
            tonalElevation = tonalElevation,
            shadowElevation = shadowElevation,
            border = border,
            content = content,
        )
        return
    }

    val visibility = remember { MutableTransitionState(false) }
    visibility.targetState = expanded
    if (visibility.currentState || visibility.targetState) {
        // The Miuix overlay host lives outside the Android dialog that can own this menu's anchor.
        val density = LocalDensity.current
        val positionProvider = remember(density, offset) {
            val offsetPx = with(density) { IntOffset(offset.x.roundToPx(), offset.y.roundToPx()) }
            val position = ListPopupDefaults.DropdownPositionProvider
            val margin = with(density) { position.getMargins().calculateTopPadding().roundToPx() }
            object : PopupPositionProvider {
                override fun calculatePosition(
                    anchorBounds: IntRect,
                    windowSize: IntSize,
                    layoutDirection: LayoutDirection,
                    popupContentSize: IntSize,
                ): IntOffset {
                    val ltr = layoutDirection == LayoutDirection.Ltr
                    val x = if (ltr) offsetPx.x else -offsetPx.x
                    val verticalMargin = margin.coerceAtMost(
                        (windowSize.height - popupContentSize.height).coerceAtLeast(0) / 2,
                    )
                    val popupPosition = position.calculatePosition(
                        anchorBounds = IntRect(
                            anchorBounds.left + x, anchorBounds.top + offsetPx.y,
                            anchorBounds.right + x, anchorBounds.bottom + offsetPx.y,
                        ),
                        windowBounds = IntRect(0, 0, windowSize.width, windowSize.height),
                        layoutDirection = layoutDirection,
                        popupContentSize = popupContentSize,
                        popupMargin = IntRect(0, verticalMargin, 0, verticalMargin),
                        alignment = if (ltr) MiuixPopupPositionProvider.Align.Left else MiuixPopupPositionProvider.Align.Right,
                    )
                    return IntOffset(popupPosition.x, popupPosition.y.coerceAtLeast(0))
                }
            }
        }
        Popup(
            popupPositionProvider = positionProvider,
            onDismissRequest = onDismissRequest,
            properties = properties,
        ) {
            AnimatedVisibility(
                visibleState = visibility,
                enter = fadeIn(Motion.state()) + scaleIn(Motion.state(), initialScale = 0.8f),
                exit = fadeOut(Motion.exit()) + scaleOut(Motion.exit(), targetScale = 0.8f),
            ) {
                val elevation = LocalAbsoluteTonalElevation.current + tonalElevation
                val colors = MaterialTheme.colorScheme
                val surfaceColor = if (containerColor == colors.surface && LocalTonalElevationEnabled.current) {
                    colors.surfaceColorAtElevation(elevation)
                } else {
                    containerColor
                }
                CompositionLocalProvider(LocalAbsoluteTonalElevation provides elevation) {
                    MiuixSurface(
                        shape = shape,
                        color = surfaceColor,
                        border = border ?: miuixGlassBorder(),
                        shadowElevation = shadowElevation,
                    ) {
                        Column(
                            modifier = modifier.width(IntrinsicSize.Max).verticalScroll(scrollState)
                                .padding(vertical = 6.dp),
                            content = content,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DropdownMenuItem(
    text: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
    colors: MenuItemColors = if (useMiuix) miuixMenuItemColors() else MenuDefaults.itemColors(),
    contentPadding: PaddingValues = if (useMiuix) PaddingValues(horizontal = 20.dp) else MenuDefaults.DropdownMenuItemContentPadding,
    interactionSource: MutableInteractionSource? = null,
) {
    if (!useMiuix) {
        MaterialDropdownMenuItem(
            text = text,
            onClick = onClick,
            modifier = modifier,
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            enabled = enabled,
            colors = colors,
            contentPadding = contentPadding,
            interactionSource = interactionSource,
        )
        return
    }

    Row(
        modifier = modifier
            .clickable(
                enabled = enabled,
                onClick = onClick,
                interactionSource = interactionSource,
                indication = MiuixIndication(MiuixTheme.colorScheme.onSurface),
            )
            .fillMaxWidth()
            .sizeIn(minWidth = 200.dp, maxWidth = 288.dp, minHeight = 50.dp)
            .padding(contentPadding),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leadingIcon != null) {
            Box(Modifier.defaultMinSize(minWidth = 24.dp), contentAlignment = Alignment.Center) {
                val color = if (enabled) colors.leadingIconColor else colors.disabledLeadingIconColor
                CompositionLocalProvider(LocalContentColor provides color, content = leadingIcon)
            }
        }
        Box(Modifier.weight(1f)) {
            val color = if (enabled) colors.textColor else colors.disabledTextColor
            CompositionLocalProvider(
                LocalContentColor provides color,
                LocalTextStyle provides MiuixTheme.textStyles.body1.copy(color = Color.Unspecified),
                content = text,
            )
        }
        if (trailingIcon != null) {
            Box(Modifier.defaultMinSize(minWidth = 24.dp), contentAlignment = Alignment.Center) {
                val color = if (enabled) colors.trailingIconColor else colors.disabledTrailingIconColor
                CompositionLocalProvider(LocalContentColor provides color, content = trailingIcon)
            }
        }
    }
}

@Composable
private fun miuixMenuItemColors(): MenuItemColors {
    val colors = MiuixTheme.colorScheme
    return MenuItemColors(
        textColor = colors.onSurface,
        leadingIconColor = colors.onSurfaceSecondary,
        trailingIconColor = colors.onSurfaceSecondary,
        disabledTextColor = colors.disabledOnSurface,
        disabledLeadingIconColor = colors.disabledOnSurface,
        disabledTrailingIconColor = colors.disabledOnSurface,
    )
}
