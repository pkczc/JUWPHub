package edu.jxslu.schedule.ui.me.hub

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import edu.jxslu.schedule.R
import edu.jxslu.schedule.data.prefs.DisplayPrefs
import edu.jxslu.schedule.domain.MiuixAppearance
import edu.jxslu.schedule.domain.MiuixColorStyle
import edu.jxslu.schedule.domain.MiuixKeyColor
import edu.jxslu.schedule.domain.ThemeMode
import edu.jxslu.schedule.ui.common.ImeAwareModalBottomSheet
import edu.jxslu.schedule.ui.common.SettingItem
import edu.jxslu.schedule.ui.common.SettingSwitchRow
import edu.jxslu.schedule.ui.common.SettingsSection
import edu.jxslu.schedule.ui.common.rememberAppHaptics
import edu.jxslu.schedule.ui.me.MeViewModel
import edu.jxslu.schedule.ui.style.Slider
import edu.jxslu.schedule.ui.theme.miuixPreviewColors
import edu.jxslu.schedule.ui.theme.supportsMiuixBlur
import edu.jxslu.schedule.ui.theme.supportsMonet
import kotlin.math.roundToInt
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.Colors
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.SmoothRoundedCornerShape

@Composable
internal fun MiuixThemeSettings(
    prefs: DisplayPrefs,
    viewModel: MeViewModel,
    onShowPalette: () -> Unit,
) {
    val appearance = prefs.miuixAppearance
    val dark = prefs.themeMode.isDark(isSystemInDarkTheme())
    val haptics = rememberAppHaptics()
    Row(
        modifier = Modifier.fillMaxWidth().selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        ThemePreview(
            title = stringResource(R.string.appearance_preview_light),
            colors = miuixPreviewColors(false, prefs.themePalette, appearance),
            selected = !dark,
            modifier = Modifier.weight(1f),
            onClick = {
                haptics.toggle()
                viewModel.setThemeMode(ThemeMode.Light)
            },
        )
        ThemePreview(
            title = stringResource(R.string.appearance_preview_dark),
            colors = miuixPreviewColors(true, prefs.themePalette, appearance),
            selected = dark,
            modifier = Modifier.weight(1f),
            onClick = {
                haptics.toggle()
                viewModel.setThemeMode(ThemeMode.Dark)
            },
        )
    }
    SettingSwitchRow(
        title = stringResource(R.string.appearance_follow_system),
        checked = prefs.themeMode == ThemeMode.System,
        onCheckedChange = { followSystem ->
            viewModel.setThemeMode(if (followSystem) ThemeMode.System else if (dark) ThemeMode.Dark else ThemeMode.Light)
        },
    )
    if (supportsMonet) {
        SettingSwitchRow(
            title = stringResource(R.string.appearance_miuix_monet),
            subtitle = stringResource(R.string.appearance_miuix_monet_summary),
            checked = appearance.monet,
            onCheckedChange = viewModel::setMiuixMonet,
        )
    }
    if (supportsMonet && appearance.monet) {
        MiuixColorChoice(
            title = stringResource(R.string.appearance_miuix_key_color),
            labels = MiuixKeyColor.entries.map { it.label },
            selectedIndex = appearance.keyColor.ordinal,
            swatches = MiuixKeyColor.entries.map { it.argb?.let { argb -> Color(argb) } },
            onSelect = { viewModel.setMiuixKeyColor(MiuixKeyColor.entries[it]) },
        )
        MiuixColorChoice(
            title = stringResource(R.string.appearance_miuix_color_style),
            labels = MiuixColorStyle.entries.map { it.name },
            selectedIndex = appearance.colorStyle.ordinal,
            onSelect = { viewModel.setMiuixColorStyle(MiuixColorStyle.entries[it]) },
        )
        SettingSwitchRow(
            title = stringResource(R.string.appearance_miuix_pure_black),
            subtitle = stringResource(R.string.appearance_miuix_pure_black_summary),
            checked = appearance.pureBlack,
            onCheckedChange = viewModel::setMiuixPureBlack,
        )
    } else {
        SettingItem(
            title = stringResource(R.string.appearance_builtin_palette),
            subtitle = "",
            value = prefs.themePalette.label,
            onClick = onShowPalette,
        )
    }
}

@Composable
internal fun MiuixInterfaceSettings(appearance: MiuixAppearance, viewModel: MeViewModel) {
    val range = MiuixAppearance.PageScaleRange
    var scale by remember(appearance.pageScalePercent) { mutableFloatStateOf(appearance.pageScalePercent.toFloat()) }
    SettingsSection(title = stringResource(R.string.appearance_miuix_interface)) {
        BasicComponent(
            title = stringResource(R.string.appearance_miuix_page_scale),
            rightActions = {
                Text(
                    text = stringResource(R.string.appearance_miuix_scale_percent, scale.roundToInt()),
                    color = MiuixTheme.colorScheme.onSurfaceVariantActions,
                )
            },
        )
        Slider(
            value = scale,
            onValueChange = { scale = it },
            onValueChangeFinished = { viewModel.setMiuixPageScale(scale.roundToInt()) },
            valueRange = range.first.toFloat()..range.last.toFloat(),
            steps = range.last - range.first - 1,
            modifier = Modifier.fillMaxWidth(),
        )
        if (supportsMiuixBlur) {
            SettingSwitchRow(
                title = stringResource(R.string.appearance_miuix_blur),
                subtitle = stringResource(R.string.appearance_miuix_blur_summary),
                checked = appearance.blur,
                onCheckedChange = viewModel::setMiuixBlur,
            )
        }
        SettingSwitchRow(
            title = stringResource(R.string.appearance_miuix_glass),
            subtitle = stringResource(R.string.appearance_miuix_glass_summary),
            checked = appearance.glass,
            onCheckedChange = viewModel::setMiuixGlass,
        )
    }
}

@Composable
private fun ThemePreview(
    title: String,
    colors: Colors,
    selected: Boolean,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val theme = MiuixTheme.colorScheme
    val frame = SmoothRoundedCornerShape(22.dp)
    Column(
        modifier = modifier
            .clip(frame)
            .selectable(selected, role = Role.RadioButton, onClick = onClick)
            .padding(4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Canvas(
            Modifier.fillMaxWidth()
                .aspectRatio(1.18f)
                .border(2.dp, if (selected) theme.primary else theme.dividerLine, frame)
                .padding(5.dp)
                .clip(SmoothRoundedCornerShape(17.dp)),
        ) {
            drawRect(colors.background)
            val corner = CornerRadius(size.height * 0.065f)
            repeat(2) { index ->
                val y = size.height * (0.20f + index * 0.34f)
                drawRoundRect(
                    color = if (index == 0) colors.primaryContainer else colors.surfaceContainer,
                    topLeft = Offset(size.width * 0.10f, y),
                    size = Size(size.width * 0.80f, size.height * 0.27f),
                    cornerRadius = corner,
                )
                repeat(2) { line ->
                    drawRoundRect(
                        color = if (index == 0) colors.onPrimaryContainer else colors.onSurfaceContainer,
                        topLeft = Offset(size.width * 0.20f, y + size.height * (0.08f + 0.075f * line)),
                        size = Size(size.width * if (line == 0) 0.57f else 0.38f, size.height * 0.035f),
                        cornerRadius = corner,
                        alpha = if (line == 0) 0.76f else 0.42f,
                    )
                }
            }
        }
        Text(title, color = if (selected) theme.primary else theme.onSurfaceSecondary, style = MiuixTheme.textStyles.body2)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MiuixColorChoice(
    title: String,
    labels: List<String>,
    selectedIndex: Int,
    swatches: List<Color?> = emptyList(),
    onSelect: (Int) -> Unit,
) {
    var showPicker by rememberSaveable { mutableStateOf(false) }
    val colors = MiuixTheme.colorScheme
    val haptics = rememberAppHaptics()
    SettingItem(title = title, subtitle = "", value = labels[selectedIndex], onClick = { showPicker = true })
    if (showPicker) {
        ImeAwareModalBottomSheet(onDismiss = { showPicker = false }) {
            Text(title, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp), style = MiuixTheme.textStyles.title4)
            LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(max = 400.dp).selectableGroup(),
            ) {
                itemsIndexed(labels) { index, label ->
                    Row(
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).selectable(
                            selected = index == selectedIndex,
                            role = Role.RadioButton,
                            onClick = {
                                haptics.toggle()
                                onSelect(index)
                                showPicker = false
                            },
                        ).padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (swatches.isNotEmpty()) {
                            Box(Modifier.size(18.dp).background(swatches[index] ?: colors.primary, CircleShape))
                        }
                        Text(label, modifier = Modifier.weight(1f))
                        if (index == selectedIndex) {
                            Icon(Icons.Filled.Check, contentDescription = null, tint = colors.primary)
                        }
                    }
                }
            }
        }
    }
}
