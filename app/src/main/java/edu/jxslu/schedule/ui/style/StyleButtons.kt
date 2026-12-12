package edu.jxslu.schedule.ui.style

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button as MaterialButton
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonElevation
import androidx.compose.material3.FilledTonalButton as MaterialFilledTonalButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.FloatingActionButtonElevation
import androidx.compose.material3.IconButton as MaterialIconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton as MaterialOutlinedButton
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.SmallFloatingActionButton as MaterialSmallFloatingActionButton
import androidx.compose.material3.TextButton as MaterialTextButton
import androidx.compose.material3.contentColorFor
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import edu.jxslu.schedule.ui.theme.LocalUiStyle
import edu.jxslu.schedule.domain.UiStyle
import top.yukonga.miuix.kmp.basic.Button as MiuixButton
import top.yukonga.miuix.kmp.basic.ButtonColors as MiuixButtonColors
import top.yukonga.miuix.kmp.basic.ButtonDefaults as MiuixButtonDefaults
import top.yukonga.miuix.kmp.basic.FloatingActionButton as MiuixFloatingActionButton
import top.yukonga.miuix.kmp.basic.IconButton as MiuixIconButton
import top.yukonga.miuix.kmp.basic.Surface as MiuixSurface
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.MiuixIndication
import top.yukonga.miuix.kmp.utils.SmoothRoundedCornerShape

internal val LocalMiuixDialogConfirmButton = staticCompositionLocalOf<Boolean?> { null }

@Composable
private fun primaryButtonColors(): ButtonColors {
    val scheme = MiuixTheme.colorScheme
    return ButtonColors(
        scheme.primary, scheme.onPrimary, scheme.disabledPrimaryButton, scheme.disabledOnPrimaryButton,
    )
}

@Composable
fun Button(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape? = null,
    colors: ButtonColors? = null,
    elevation: ButtonElevation? = ButtonDefaults.buttonElevation(),
    border: BorderStroke? = null,
    contentPadding: PaddingValues = if (LocalUiStyle.current == UiStyle.Miuix) {
        MiuixButtonDefaults.InsideMargin
    } else {
        ButtonDefaults.ContentPadding
    },
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) {
    if (LocalUiStyle.current == UiStyle.Miuix && interactionSource == null &&
        (elevation == null || elevation == ButtonDefaults.buttonElevation())
    ) {
        val resolvedColors = colors ?: primaryButtonColors()
        MiuixButtonContent(onClick, modifier, enabled, shape, resolvedColors, border, contentPadding, content)
    } else {
        MaterialButton(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            shape = shape ?: ButtonDefaults.shape,
            colors = colors ?: ButtonDefaults.buttonColors(),
            elevation = elevation,
            border = border,
            contentPadding = contentPadding,
            interactionSource = interactionSource,
            content = content,
        )
    }
}

@Composable
fun OutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape? = null,
    colors: ButtonColors? = null,
    elevation: ButtonElevation? = null,
    border: BorderStroke? = if (LocalUiStyle.current == UiStyle.Miuix) {
        BorderStroke(1.dp, MiuixTheme.colorScheme.dividerLine)
    } else {
        ButtonDefaults.outlinedButtonBorder(enabled)
    },
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) {
    if (LocalUiStyle.current == UiStyle.Miuix && interactionSource == null && elevation == null) {
        val scheme = MiuixTheme.colorScheme
        val resolvedColors = colors ?: ButtonColors(
            Color.Transparent, scheme.primary, Color.Transparent, scheme.disabledOnSurface,
        )
        MiuixButtonContent(onClick, modifier, enabled, shape, resolvedColors, border, contentPadding, content)
    } else {
        MaterialOutlinedButton(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            shape = shape ?: ButtonDefaults.outlinedShape,
            colors = colors ?: ButtonDefaults.outlinedButtonColors(),
            elevation = elevation,
            border = border,
            contentPadding = contentPadding,
            interactionSource = interactionSource,
            content = content,
        )
    }
}

@Composable
fun TextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape? = null,
    colors: ButtonColors? = null,
    elevation: ButtonElevation? = null,
    border: BorderStroke? = null,
    contentPadding: PaddingValues = if (LocalMiuixDialogConfirmButton.current != null) {
        MiuixButtonDefaults.InsideMargin
    } else {
        ButtonDefaults.TextButtonContentPadding
    },
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) {
    if (LocalUiStyle.current == UiStyle.Miuix && interactionSource == null && elevation == null) {
        val scheme = MiuixTheme.colorScheme
        val confirm = LocalMiuixDialogConfirmButton.current
        val material = MaterialTheme.colorScheme
        // AppConfirmDialog 通过透明文字按钮传递普通 / 危险操作的语义色。
        val resolvedColors = when {
            confirm == true && colors?.containerColor == Color.Transparent && colors.contentColor == material.error ->
                ButtonColors(material.error, material.onError, scheme.disabledSecondaryVariant, colors.disabledContentColor)
            confirm == true && (colors == null || colors == ButtonDefaults.textButtonColors()) -> primaryButtonColors()
            colors != null -> colors
            confirm == false -> ButtonColors(
                scheme.secondaryVariant, scheme.onSecondaryVariant,
                scheme.disabledSecondaryVariant, scheme.disabledOnSecondaryVariant,
            )
            else -> ButtonColors(
                Color.Transparent, scheme.primary, Color.Transparent, scheme.disabledOnSurface,
            )
        }
        MiuixButtonContent(onClick, modifier, enabled, shape, resolvedColors, border, contentPadding, content)
    } else {
        MaterialTextButton(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            shape = shape ?: ButtonDefaults.textShape,
            colors = colors ?: ButtonDefaults.textButtonColors(),
            elevation = elevation,
            border = border,
            contentPadding = contentPadding,
            interactionSource = interactionSource,
            content = content,
        )
    }
}

@Composable
fun FilledTonalButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape? = null,
    colors: ButtonColors? = null,
    elevation: ButtonElevation? = ButtonDefaults.filledTonalButtonElevation(),
    border: BorderStroke? = null,
    contentPadding: PaddingValues = if (LocalUiStyle.current == UiStyle.Miuix) {
        MiuixButtonDefaults.InsideMargin
    } else {
        ButtonDefaults.ContentPadding
    },
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) {
    if (LocalUiStyle.current == UiStyle.Miuix && interactionSource == null &&
        (elevation == null || elevation == ButtonDefaults.filledTonalButtonElevation())
    ) {
        val scheme = MiuixTheme.colorScheme
        val resolvedColors = colors ?: ButtonColors(
            scheme.secondaryVariant, scheme.onSecondaryVariant,
            scheme.disabledSecondaryVariant, scheme.disabledOnSecondaryVariant,
        )
        MiuixButtonContent(onClick, modifier, enabled, shape, resolvedColors, border, contentPadding, content)
    } else {
        MaterialFilledTonalButton(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            shape = shape ?: ButtonDefaults.filledTonalShape,
            colors = colors ?: ButtonDefaults.filledTonalButtonColors(),
            elevation = elevation,
            border = border,
            contentPadding = contentPadding,
            interactionSource = interactionSource,
            content = content,
        )
    }
}

@Composable
private fun MiuixButtonContent(
    onClick: () -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    shape: Shape?,
    colors: ButtonColors,
    border: BorderStroke?,
    contentPadding: PaddingValues,
    content: @Composable RowScope.() -> Unit,
) {
    val foreground = if (enabled) colors.contentColor else colors.disabledContentColor
    val touchTarget = modifier.minimumInteractiveComponentSize()
    CompositionLocalProvider(
        LocalContentColor provides foreground,
        LocalIndication provides miuixIndication(),
    ) {
        ProvideTextStyle(MiuixTheme.textStyles.button.copy(color = foreground)) {
            if (shape == null && border == null) {
                MiuixButton(
                    onClick = onClick,
                    modifier = touchTarget,
                    enabled = enabled,
                    colors = MiuixButtonColors(
                        color = colors.containerColor,
                        disabledColor = colors.disabledContainerColor,
                    ),
                    insideMargin = contentPadding,
                    content = content,
                )
            } else {
                // Miuix Button only accepts a corner radius and has no border parameter.
                MiuixSurface(
                    onClick = onClick,
                    modifier = touchTarget.semantics { role = Role.Button },
                    enabled = enabled,
                    shape = shape ?: SmoothRoundedCornerShape(MiuixButtonDefaults.CornerRadius),
                    color = if (enabled) colors.containerColor else colors.disabledContainerColor,
                    border = border,
                ) {
                    Row(
                        modifier = Modifier
                            .defaultMinSize(MiuixButtonDefaults.MinWidth, MiuixButtonDefaults.MinHeight)
                            .padding(contentPadding),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        content = content,
                    )
                }
            }
        }
    }
}

@Composable
fun IconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: IconButtonColors = IconButtonDefaults.iconButtonColors(),
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit,
) {
    if (LocalUiStyle.current == UiStyle.Miuix && interactionSource == null) {
        val foreground = if (enabled) colors.contentColor else colors.disabledContentColor
        val background = if (enabled) colors.containerColor else colors.disabledContainerColor
        val edge = LocalMiuixBarIconBorder.current?.takeIf { background == Color.Transparent }
        val target = modifier.minimumInteractiveComponentSize()
        CompositionLocalProvider(
            LocalContentColor provides foreground,
            LocalIndication provides miuixIndication(),
        ) {
            MiuixIconButton(
                onClick = onClick,
                modifier = if (edge == null) target else target
                    .shadow(2.dp, CircleShape, clip = false)
                    .border(edge, CircleShape),
                enabled = enabled,
                backgroundColor = if (edge == null) background else miuixPanelColor.copy(alpha = 0.82f),
                content = content,
            )
        }
    } else {
        MaterialIconButton(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            colors = colors,
            interactionSource = interactionSource,
            content = content,
        )
    }
}

@Composable
fun SmallFloatingActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape? = null,
    containerColor: Color? = null,
    contentColor: Color? = null,
    elevation: FloatingActionButtonElevation? = null,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit,
) {
    if (LocalUiStyle.current == UiStyle.Miuix && interactionSource == null && elevation == null) {
        val scheme = MiuixTheme.colorScheme
        val foreground = contentColor ?: if (containerColor == null) {
            scheme.onPrimary
        } else {
            contentColorFor(containerColor)
        }
        CompositionLocalProvider(
            LocalContentColor provides foreground,
            LocalIndication provides miuixIndication(),
        ) {
            MiuixFloatingActionButton(
                onClick = onClick,
                modifier = modifier.minimumInteractiveComponentSize().semantics { role = Role.Button },
                shape = shape ?: SmoothRoundedCornerShape(MiuixButtonDefaults.CornerRadius),
                containerColor = containerColor ?: scheme.primary,
                minWidth = 40.dp,
                minHeight = 40.dp,
                defaultWindowInsetsPadding = false,
                content = content,
            )
        }
    } else {
        val background = containerColor ?: FloatingActionButtonDefaults.containerColor
        MaterialSmallFloatingActionButton(
            onClick = onClick,
            modifier = modifier,
            shape = shape ?: FloatingActionButtonDefaults.smallShape,
            containerColor = background,
            contentColor = contentColor ?: contentColorFor(background),
            elevation = elevation ?: FloatingActionButtonDefaults.elevation(),
            interactionSource = interactionSource,
            content = content,
        )
    }
}

@Composable
internal fun miuixIndication(): MiuixIndication {
    // The inner MaterialTheme supplies ripple to the rest of the app.
    val color = MiuixTheme.colorScheme.onBackground
    return remember(color) { MiuixIndication(color) }
}
