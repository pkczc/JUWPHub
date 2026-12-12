package edu.jxslu.schedule.ui.style

import android.annotation.SuppressLint
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material3.Checkbox as MaterialCheckbox
import androidx.compose.material3.CheckboxColors
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField as MaterialOutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton as MaterialRadioButton
import androidx.compose.material3.RadioButtonColors
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Slider as MaterialSlider
import androidx.compose.material3.SliderColors
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch as MaterialSwitch
import androidx.compose.material3.SwitchColors
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.R as ComposeUiR
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import edu.jxslu.schedule.ui.theme.LocalUiStyle
import edu.jxslu.schedule.ui.theme.Motion
import edu.jxslu.schedule.domain.UiStyle
import top.yukonga.miuix.kmp.basic.Checkbox as MiuixCheckbox
import top.yukonga.miuix.kmp.basic.CheckboxDefaults as MiuixCheckboxDefaults
import top.yukonga.miuix.kmp.basic.Slider as MiuixSlider
import top.yukonga.miuix.kmp.basic.SliderDefaults as MiuixSliderDefaults
import top.yukonga.miuix.kmp.basic.TextField as MiuixTextField
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.SmoothRoundedCornerShape

private val miuixTextFieldShape = SmoothRoundedCornerShape(16.dp)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    textStyle: TextStyle = if (LocalUiStyle.current == UiStyle.Miuix) {
        MiuixTheme.textStyles.main.copy(color = Color.Unspecified)
    } else {
        LocalTextStyle.current
    },
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    prefix: @Composable (() -> Unit)? = null,
    suffix: @Composable (() -> Unit)? = null,
    supportingText: @Composable (() -> Unit)? = null,
    isError: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    interactionSource: MutableInteractionSource? = null,
    shape: Shape? = null,
    colors: TextFieldColors? = null,
    labelText: String? = null,
    placeholderText: String? = null,
) {
    val labelContent = label ?: labelText?.let { text -> @Composable { Text(text) } }
    val placeholderContent = placeholder ?: placeholderText?.let { text -> @Composable { Text(text) } }
    if (LocalUiStyle.current != UiStyle.Miuix) {
        MaterialOutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier,
            enabled = enabled,
            readOnly = readOnly,
            textStyle = textStyle,
            label = labelContent,
            placeholder = placeholderContent,
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            prefix = prefix,
            suffix = suffix,
            supportingText = supportingText,
            isError = isError,
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            singleLine = singleLine,
            maxLines = maxLines,
            minLines = minLines,
            interactionSource = interactionSource,
            shape = shape ?: OutlinedTextFieldDefaults.shape,
            colors = colors ?: OutlinedTextFieldDefaults.colors(),
        )
        return
    }

    if (label == null && placeholder == null && (labelText == null || placeholderText == null) &&
        prefix == null && suffix == null && supportingText == null && shape == null && colors == null && !isError
    ) {
        val palette = MiuixTheme.colorScheme
        val inputColor = textStyle.color.takeOrElse {
            if (enabled) palette.onSurface else palette.disabledOnSurface
        }
        val labelColor = if (enabled) palette.onSurfaceVariantSummary else palette.disabledOnSurface
        CompositionLocalProvider(LocalContentColor provides labelColor) {
            MiuixTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = modifier
                    .semantics(mergeDescendants = labelText != null) {}
                    .defaultMinSize(OutlinedTextFieldDefaults.MinWidth, OutlinedTextFieldDefaults.MinHeight),
                label = labelText ?: placeholderText.orEmpty(),
                labelColor = labelColor,
                useLabelAsPlaceholder = labelText == null,
                enabled = enabled,
                readOnly = readOnly,
                textStyle = textStyle.copy(color = inputColor),
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions,
                // 0.4.5 有前置图标时会取消起始内边距，给搜索图标留出与尾部按钮相同的宽度。
                leadingIcon = leadingIcon?.let { icon ->
                    @Composable {
                        Box(Modifier.defaultMinSize(minWidth = 48.dp), contentAlignment = Alignment.Center) {
                            icon()
                        }
                    }
                },
                trailingIcon = trailingIcon,
                singleLine = singleLine,
                maxLines = maxLines,
                minLines = minLines,
                visualTransformation = visualTransformation,
                interactionSource = interactionSource,
            )
        }
        return
    }

    // Miuix 0.4.5 only accepts a String label and has no supporting-text slot.
    val fieldShape = shape ?: miuixTextFieldShape
    val fieldColors = colors ?: miuixTextFieldColors()
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val textColor = textStyle.color.takeOrElse {
        when {
            !enabled -> fieldColors.disabledTextColor
            isError -> fieldColors.errorTextColor
            focused -> fieldColors.focusedTextColor
            else -> fieldColors.unfocusedTextColor
        }
    }
    // Use the same localized error announcement as Material3 1.3.0.
    @SuppressLint("PrivateResource")
    val errorMessage = if (isError) stringResource(ComposeUiR.string.default_error_message) else null

    CompositionLocalProvider(LocalTextSelectionColors provides fieldColors.textSelectionColors) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier
                .semantics(mergeDescendants = labelContent != null) {
                    if (errorMessage != null) error(errorMessage)
                }
                .defaultMinSize(
                    minWidth = OutlinedTextFieldDefaults.MinWidth,
                    minHeight = OutlinedTextFieldDefaults.MinHeight,
                ),
            enabled = enabled,
            readOnly = readOnly,
            textStyle = textStyle.merge(TextStyle(color = textColor)),
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            singleLine = singleLine,
            maxLines = maxLines,
            minLines = minLines,
            interactionSource = source,
            cursorBrush = SolidColor(if (isError) fieldColors.errorCursorColor else fieldColors.cursorColor),
            decorationBox = { innerTextField ->
                TextFieldDefaults.DecorationBox(
                    value = value,
                    innerTextField = innerTextField,
                    enabled = enabled,
                    singleLine = singleLine,
                    visualTransformation = visualTransformation,
                    interactionSource = source,
                    isError = isError,
                    label = labelContent,
                    placeholder = placeholderContent,
                    leadingIcon = leadingIcon,
                    trailingIcon = trailingIcon,
                    prefix = prefix,
                    suffix = suffix,
                    supportingText = supportingText,
                    shape = fieldShape,
                    colors = fieldColors,
                    container = {
                        OutlinedTextFieldDefaults.Container(
                            enabled = enabled,
                            isError = isError,
                            interactionSource = source,
                            shape = fieldShape,
                            colors = fieldColors,
                        )
                    },
                )
            },
        )
    }
}

@Composable
private fun miuixTextFieldColors(): TextFieldColors {
    val palette = MiuixTheme.colorScheme
    val hint = palette.onSurfaceVariantSummary
    return OutlinedTextFieldDefaults.colors(
        focusedTextColor = palette.onSurface,
        unfocusedTextColor = palette.onSurface,
        disabledTextColor = palette.disabledOnSurface,
        errorTextColor = palette.onSurface,
        focusedContainerColor = palette.secondaryContainer,
        unfocusedContainerColor = palette.secondaryContainer,
        disabledContainerColor = palette.secondaryContainer,
        errorContainerColor = palette.secondaryContainer,
        cursorColor = palette.primary,
        selectionColors = TextSelectionColors(palette.primary, palette.primary.copy(alpha = 0.4f)),
        focusedBorderColor = palette.primary,
        unfocusedBorderColor = Color.Transparent,
        disabledBorderColor = Color.Transparent,
        focusedLabelColor = palette.primary,
        unfocusedLabelColor = hint,
        disabledLabelColor = palette.disabledOnSurface,
        focusedPlaceholderColor = hint,
        unfocusedPlaceholderColor = hint,
        disabledPlaceholderColor = palette.disabledOnSurface,
        focusedLeadingIconColor = hint,
        unfocusedLeadingIconColor = hint,
        focusedTrailingIconColor = hint,
        unfocusedTrailingIconColor = hint,
        focusedSupportingTextColor = hint,
        unfocusedSupportingTextColor = hint,
    )
}

@Composable
fun Switch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    thumbContent: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
    colors: SwitchColors? = null,
    interactionSource: MutableInteractionSource? = null,
) {
    // shortcut: 0.4.5 has no thumb slot, keep Material3 here until Miuix exposes one.
    if (LocalUiStyle.current != UiStyle.Miuix || thumbContent != null) {
        MaterialSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = modifier,
            thumbContent = thumbContent,
            enabled = enabled,
            colors = colors ?: SwitchDefaults.colors(),
            interactionSource = interactionSource,
        )
        return
    }

    val palette = MiuixTheme.colorScheme
    val thumbColor by animateColorAsState(
        targetValue = when {
            enabled && checked -> colors?.checkedThumbColor ?: palette.onPrimary
            enabled -> colors?.uncheckedThumbColor ?: palette.onSecondary
            checked -> colors?.disabledCheckedThumbColor ?: palette.disabledOnPrimary
            else -> colors?.disabledUncheckedThumbColor ?: palette.disabledOnSecondary
        },
    )
    val trackColor by animateColorAsState(
        targetValue = when {
            enabled && checked -> colors?.checkedTrackColor ?: palette.primary
            enabled -> colors?.uncheckedTrackColor ?: palette.secondary
            checked -> colors?.disabledCheckedTrackColor ?: palette.disabledPrimary
            else -> colors?.disabledUncheckedTrackColor ?: palette.disabledSecondary
        },
        animationSpec = Motion.state(),
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 26.dp else 4.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
    )
    val trackShape = remember { SmoothRoundedCornerShape(50.dp) }

    // Miuix 0.4.5 installs its own toggle handler even for a display-only switch.
    Box(
        modifier = modifier.inputToggleable(checked, enabled, Role.Switch, interactionSource, onCheckedChange),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(width = 50.dp, height = 28.5.dp)
                .background(trackColor, trackShape),
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(
                modifier = Modifier
                    .padding(start = thumbOffset)
                    .size(20.dp)
                    .background(thumbColor, CircleShape),
            )
        }
    }
}

@Composable
fun Checkbox(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: CheckboxColors? = null,
    interactionSource: MutableInteractionSource? = null,
) {
    if (LocalUiStyle.current != UiStyle.Miuix) {
        MaterialCheckbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = modifier,
            enabled = enabled,
            colors = colors ?: CheckboxDefaults.colors(),
            interactionSource = interactionSource,
        )
        return
    }

    val palette = MiuixTheme.colorScheme
    val defaults = CheckboxDefaults.colors()
    Box(
        modifier = modifier.inputToggleable(checked, enabled, Role.Checkbox, interactionSource, onCheckedChange),
        contentAlignment = Alignment.Center,
    ) {
        MiuixCheckbox(
            checked = checked,
            onCheckedChange = null,
            enabled = enabled,
            colors = MiuixCheckboxDefaults.checkboxColors(
                checkedForegroundColor = colors?.checkedCheckmarkColor
                    ?.takeUnless { it == defaults.checkedCheckmarkColor } ?: palette.onPrimary,
                checkedBackgroundColor = colors?.checkedBoxColor
                    ?.takeUnless { it == defaults.checkedBoxColor } ?: palette.primary,
                uncheckedBackgroundColor = colors?.uncheckedBoxColor
                    ?.takeUnless { it == defaults.uncheckedBoxColor } ?: palette.secondary,
                disabledCheckedBackgroundColor = colors?.disabledCheckedBoxColor
                    ?.takeUnless { it == defaults.disabledCheckedBoxColor } ?: palette.disabledPrimary,
                disabledUncheckedBackgroundColor = colors?.disabledUncheckedBoxColor
                    ?.takeUnless { it == defaults.disabledUncheckedBoxColor } ?: palette.disabledSecondary,
            ),
        )
    }
}

@Composable
private fun Modifier.inputToggleable(
    checked: Boolean,
    enabled: Boolean,
    role: Role,
    interactionSource: MutableInteractionSource?,
    onCheckedChange: ((Boolean) -> Unit)?,
): Modifier {
    if (onCheckedChange == null) return this
    return minimumInteractiveComponentSize().toggleable(
        value = checked,
        enabled = enabled,
        role = role,
        interactionSource = interactionSource,
        indication = miuixIndication(),
        onValueChange = onCheckedChange,
    )
}

@Composable
fun RadioButton(
    selected: Boolean,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: RadioButtonColors? = null,
    interactionSource: MutableInteractionSource? = null,
) {
    if (LocalUiStyle.current != UiStyle.Miuix) {
        MaterialRadioButton(
            selected = selected,
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            colors = colors ?: RadioButtonDefaults.colors(),
            interactionSource = interactionSource,
        )
        return
    }

    val selectableModifier = if (onClick == null) modifier else {
        modifier.minimumInteractiveComponentSize().selectable(
            selected = selected,
            enabled = enabled,
            role = Role.RadioButton,
            interactionSource = interactionSource,
            indication = miuixIndication(),
            onClick = onClick,
        )
    }
    val palette = MiuixTheme.colorScheme
    // 0.4.5 has a circular checkmark but no standalone radio control.
    Box(modifier = selectableModifier, contentAlignment = Alignment.Center) {
        MiuixCheckbox(
            checked = selected,
            onCheckedChange = null,
            enabled = enabled,
            colors = MiuixCheckboxDefaults.checkboxColors(
                checkedBackgroundColor = colors?.selectedColor ?: palette.primary,
                uncheckedBackgroundColor = colors?.unselectedColor ?: palette.secondary,
                disabledCheckedBackgroundColor = colors?.disabledSelectedColor ?: palette.disabledPrimary,
                disabledUncheckedBackgroundColor = colors?.disabledUnselectedColor ?: palette.disabledSecondary,
            ),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Slider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    onValueChangeFinished: (() -> Unit)? = null,
    colors: SliderColors? = null,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    if (LocalUiStyle.current != UiStyle.Miuix) {
        MaterialSlider(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier,
            enabled = enabled,
            valueRange = valueRange,
            steps = steps,
            onValueChangeFinished = onValueChangeFinished,
            colors = colors ?: SliderDefaults.colors(),
            interactionSource = interactionSource,
        )
        return
    }

    val palette = MiuixTheme.colorScheme
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val trackColors = MiuixSliderDefaults.sliderColors(
        disabledForegroundColor = if (enabled) {
            colors?.activeTrackColor ?: palette.primary
        } else {
            colors?.disabledActiveTrackColor ?: palette.disabledPrimarySlider
        },
        backgroundColor = if (enabled) {
            colors?.inactiveTrackColor ?: palette.tertiaryContainerVariant
        } else {
            colors?.disabledInactiveTrackColor ?: palette.tertiaryContainerVariant
        },
    )
    // The Miuix track is visual only. Material Slider owns taps, drags, steps and progress semantics.
    MaterialSlider(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        enabled = enabled,
        valueRange = valueRange,
        steps = steps,
        onValueChangeFinished = onValueChangeFinished,
        interactionSource = interactionSource,
        thumb = {},
        track = { state ->
            val start = valueRange.start
            val end = valueRange.endInclusive
            val progress = if (start == end) 0f else {
                (state.value.coerceIn(valueRange) - start) / (end - start)
            }
            MiuixSlider(
                progress = progress,
                onProgressChange = {},
                modifier = Modifier.graphicsLayer { scaleX = if (rtl) -1f else 1f },
                enabled = false,
                colors = trackColors,
            )
        },
    )
}
