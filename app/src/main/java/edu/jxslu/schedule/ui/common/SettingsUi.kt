package edu.jxslu.schedule.ui.common

import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import edu.jxslu.schedule.ui.style.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import edu.jxslu.schedule.ui.style.Switch
import androidx.compose.material3.Text
import edu.jxslu.schedule.ui.style.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import edu.jxslu.schedule.ui.NativeSegments
import edu.jxslu.schedule.ui.style.Card
import edu.jxslu.schedule.ui.theme.LocalUiStyle
import edu.jxslu.schedule.domain.UiStyle
import me.rerere.hugeicons.HugeIcons
import me.rerere.hugeicons.stroke.ArrowRight01
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.extra.SuperArrow
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 设置行统一网格：开关行 / 跳转行 / 纯展示行**等高**（DESIGN §3.3）。
 *
 * 根因：M3 的 Switch 自带 48dp 最小交互区（minimumInteractiveComponentSize），
 * 开关行的高度 = max(48dp, 文字块) + 上下留白；而跳转 / 展示行的高度只由
 * 「标题 + 说明 + 留白」决定（约 34dp + 留白）。同卡内混排时开关行明显高一截
 * （真机实测：开关行 ≈ 60dp、跳转行 ≈ 54dp），四行就参差成四档。
 * 原先只有 `heightIn(min = 44/52dp)`——**下限低于内容高度等于没写**，压不平两者。
 *
 * 统一口径：所有简单行的内容区下限 = 开关交互区 48dp，行内留白同一份，
 * 于是两者恒等于 max(48dp, 文字块) + 2×4dp，任何字体缩放档位下都相等。
 */
private val SettingsRowContentMinHeight = 48.dp

/** 行内上下留白（上下各一份）；内容在行内垂直居中。 */
private val SettingsRowVerticalPadding = 4.dp

/** 简单行（开关 / 跳转 / 纯展示）的统一高度：48 + 2×4 = 56dp。 */
private val SettingsRowMinHeight = SettingsRowContentMinHeight + SettingsRowVerticalPadding * 2

/**
 * 设置分区卡：标题 + 副标题 + 若干行。
 *
 * 视觉规则（重构后的统一语言）：
 * - 圆角 14dp、无阴影、surfaceVariant 低透明度填充——克制，不做「贴纸感」；
 * - 行首图标统一 34dp 圆角底座，视觉重心一致；
 * - 行与行之间不画分割线，靠 12dp 垂直留白分组（分割线只出现在分区之间）；
 * - 卡内简单行统一 [SettingsRowMinHeight]（见上：开关的 48dp 交互区不再把行撑高）；
 *   带分段控件的 [SettingChoiceRow] 标题块同高、控件条另起一块（三选一塞不进标题行尾部）。
 */
@Composable
fun SettingsSection(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    /** 标题右侧的作用域标签（如「当前课表」），与行标题的 [SettingsTag] 同一件。 */
    titleTag: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (LocalUiStyle.current == UiStyle.Miuix) {
        Column(modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SmallTitle(title, insideMargin = PaddingValues(0.dp))
                if (titleTag != null) {
                    SettingsTag(titleTag, Modifier.weight(1f, fill = false).padding(start = 6.dp))
                }
            }
            if (subtitle != null) {
                MiuixText(
                    text = subtitle,
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onBackgroundVariant,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
                )
            }
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = SettingsRowVerticalPadding),
                    content = content,
                )
            }
        }
        return
    }
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            TaggedTitle(title = title, tag = titleTag)
            if (subtitle != null) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
            Column(Modifier.padding(top = 4.dp), content = content)
        }
    }
}

/**
 * 分区注记：分区末尾的一行补充说明（前提 / 边界），每区最多一条。
 *
 * 与行副标题同一视觉语言（0.55 透明度），只在这里定义——页面别再手写 `Text(...)`
 * 自己调透明度（旧代码里有 0.5f / onSurfaceVariant 两套）。层级口径见
 * `.agents/rules/ui-common.md`。
 */
@Composable
fun SettingsNote(text: String, modifier: Modifier = Modifier) {
    if (LocalUiStyle.current == UiStyle.Miuix) {
        MiuixText(
            text = text,
            style = MiuixTheme.textStyles.body2,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            modifier = modifier.padding(top = 2.dp, bottom = SettingsRowVerticalPadding),
        )
        return
    }
    Text(
        text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
        modifier = modifier.padding(top = 2.dp, bottom = SettingsRowVerticalPadding),
    )
}

/**
 * 设置行标题 + 可选标签的统一排布（2026-09-28 我的改版）：
 * 标签用 [SettingsTag]，与标题同行、基线对齐、可换行兜底（长标题 + 标签在
 * 小屏不会溢出，标签整体折到下一行）。
 */
@Composable
private fun TaggedTitle(title: String, tag: String?) {
    if (LocalUiStyle.current == UiStyle.Miuix) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            MiuixText(
                text = title,
                style = MiuixTheme.textStyles.headline1,
                color = MiuixTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f, fill = false),
            )
            if (tag != null) SettingsTag(tag, Modifier.padding(start = 6.dp))
        }
        return
    }
    if (tag == null) {
        Text(title, style = MaterialTheme.typography.bodyLarge)
    } else {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.width(6.dp))
            SettingsTag(tag)
        }
    }
}

@Composable
private fun SettingRowSubtitle(text: String) {
    if (LocalUiStyle.current == UiStyle.Miuix) {
        MiuixText(
            text,
            style = MiuixTheme.textStyles.body2,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
        )
    } else {
        Text(
            text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
            modifier = Modifier.padding(top = 2.dp),
        )
    }
}

/**
 * 单条设置行：标题 + 说明 + 尾部（值文本 / 箭头 / 自定义槽位）。
 * 可点时整行响应并附带触感反馈；不可点（纯展示）时忽略点击。
 */
@Composable
fun SettingItem(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    showArrow: Boolean = onClick != null,
    icon: ImageVector? = null,
    /** 右侧值文本（当前选中值 / 跳转前状态），显示在箭头之前。 */
    value: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    /** false 时整行置灰且不响应点击（如前置条件未满足 / 动作进行中）。 */
    enabled: Boolean = true,
    /** 标题右侧的作用域 / 生效时机标签（如「当前课表」），见 [SettingsTag]。 */
    titleTag: String? = null,
) {
    val haptics = rememberAppHaptics()
    if (LocalUiStyle.current == UiStyle.Miuix && titleTag == null) {
        val action = onClick?.let { click ->
            {
                haptics.tap()
                click()
            }
        }
        val leftAction = settingsLeadingIcon(icon, enabled)
        val padding = PaddingValues(vertical = SettingsRowVerticalPadding)
        if (showArrow && trailing == null && action != null) {
            SuperArrow(
                title = title,
                summary = subtitle.ifBlank { null },
                leftAction = leftAction,
                rightText = value,
                modifier = modifier,
                insideMargin = padding,
                onClick = action,
                enabled = enabled,
            )
        } else {
            BasicComponent(
                title = title,
                summary = subtitle.ifBlank { null },
                leftAction = leftAction,
                rightActions = {
                    val colors = MiuixTheme.colorScheme
                    val color = if (enabled) colors.onSurfaceVariantActions else colors.disabledOnSecondaryVariant
                    if (value != null) {
                        MiuixText(
                            text = value,
                            modifier = Modifier.widthIn(max = 130.dp),
                            style = MiuixTheme.textStyles.body2,
                            color = color,
                            textAlign = TextAlign.End,
                            overflow = TextOverflow.Ellipsis,
                            maxLines = 2,
                        )
                    }
                    if (trailing != null) {
                        Box(Modifier.alpha(if (enabled) 1f else 0.45f)) { trailing() }
                    } else if (showArrow) {
                        Icon(HugeIcons.ArrowRight01, null, Modifier.size(18.dp), tint = color)
                    }
                },
                modifier = modifier,
                insideMargin = padding,
                onClick = action,
                enabled = enabled,
            )
        }
        return
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = SettingsRowMinHeight)
            .then(
                if (onClick != null && enabled) {
                    Modifier.clickable {
                        haptics.tap()
                        onClick()
                    }
                } else {
                    Modifier
                }
            )
            .padding(vertical = SettingsRowVerticalPadding)
            .then(if (enabled) Modifier else Modifier.alpha(0.45f)),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (icon != null) {
            SettingsIconBadge(icon)
        }
        Column(Modifier.weight(1f)) {
            TaggedTitle(title = title, tag = titleTag)
            SettingRowSubtitle(subtitle)
        }
        if (value != null) {
            Text(
                value,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
            )
        }
        when {
            trailing != null -> trailing()
            showArrow -> Icon(
                HugeIcons.ArrowRight01,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f),
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

private fun settingsLeadingIcon(icon: ImageVector?, enabled: Boolean = true): (@Composable () -> Unit)? {
    if (icon == null) return null
    return {
        Box(Modifier.padding(end = 12.dp).alpha(if (enabled) 1f else 0.45f)) {
            SettingsIconBadge(icon)
        }
    }
}

/**
 * 行首图标底座：34dp 圆角块，统一所有设置行的视觉起点。
 * 不做彩色 tint 背景（贴纸感），只用主色描一个轮廓图标。
 */
@Composable
fun SettingsIconBadge(icon: ImageVector) {
    if (LocalUiStyle.current == UiStyle.Miuix) {
        Icon(icon, contentDescription = null, tint = MiuixTheme.colorScheme.onSurface, modifier = Modifier.size(24.dp))
        return
    }
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(
                MaterialTheme.colorScheme.primary.copy(alpha = 0.10f),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
        )
    }
}

/**
 * 开关行：标题 + Switch（说明文字可选，显示设置等紧凑面板传 null 收成单行）。
 * 切换时附带触感（toggle 语义）。
 * 行高与 [SettingItem] 同口径（[SettingsRowMinHeight]）：M3 开关自带 48dp 交互区，
 * 这里把它算作「内容下限」而不是额外增量，开关行才不会比跳转行高一截。
 * 供「我的 → 通用」与显示设置共用，保证开关行的交互一致。
 */
@Composable
fun SettingSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    subtitle: String? = null,
    /** 标题右侧的作用域 / 生效时机标签（如「重启生效」），见 [SettingsTag]。 */
    titleTag: String? = null,
) {
    val haptics = rememberAppHaptics()
    val toggle: (Boolean) -> Unit = {
        haptics.toggle()
        onCheckedChange(it)
    }
    if (LocalUiStyle.current == UiStyle.Miuix && titleTag == null) {
        BasicComponent(
            title = title,
            summary = subtitle,
            leftAction = settingsLeadingIcon(icon),
            modifier = modifier,
            insideMargin = PaddingValues(vertical = SettingsRowVerticalPadding),
            // SuperSwitch toggles from the whole row. Keep the switch as the only action.
            rightActions = {
                Switch(checked = checked, onCheckedChange = toggle)
            },
        )
        return
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = SettingsRowMinHeight)
            .padding(vertical = SettingsRowVerticalPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (icon != null) {
            SettingsIconBadge(icon)
        }
        Column(Modifier.weight(1f)) {
            TaggedTitle(title = title, tag = titleTag)
            if (subtitle != null) {
                SettingRowSubtitle(subtitle)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = toggle,
        )
    }
}

/**
 * 选择行：标题（+可选说明）在上，分段按钮整行在下。
 * 分段按钮不塞进标题行尾部——三段选项（如「跟随系统」）在窄屏必然溢出，
 * 整行呈现也统一了「外观主题」「开水点击方式」两处选择交互。
 */
@Composable
fun SettingChoiceRow(
    title: String,
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    subtitle: String? = null,
    /** 标题右侧的作用域 / 生效时机标签（如「重启生效」），见 [SettingsTag]。 */
    titleTag: String? = null,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        // 标题块与 [SettingSwitchRow] / [SettingItem] 同行高：图标底座与标题的落点
        // 与卡内其余行一致，不会因为下面多一条分段控件而整体上浮
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = SettingsRowMinHeight)
                .padding(vertical = SettingsRowVerticalPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (icon != null) {
                SettingsIconBadge(icon)
            }
            Column(Modifier.weight(1f)) {
                TaggedTitle(title = title, tag = titleTag)
                if (subtitle != null) {
                    SettingRowSubtitle(subtitle)
                }
            }
        }
        val controlsModifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = SettingsRowVerticalPadding)
        NativeSegments(
            labels = options,
            selectedIndex = selectedIndex,
            onSelect = onSelect,
            modifier = controlsModifier,
            compact = true,
            miuixMinHeight = SettingsRowContentMinHeight,
        )
    }
}

/** 分区之间的细分割线（入口列表里的视觉换气）。 */
@Composable
fun SettingsDivider(modifier: Modifier = Modifier) {
    val inset = modifier.padding(horizontal = 8.dp, vertical = 4.dp)
    if (LocalUiStyle.current == UiStyle.Miuix) {
        HorizontalDivider(modifier = inset)
    } else {
        HorizontalDivider(modifier = inset, color = MaterialTheme.colorScheme.outlineVariant)
    }
}

/**
 * 权限引导行（DESIGN §3.12）：图标 + 标题/说明 + 可选状态徽标 + 动作按钮。
 *
 * 目前两个使用方：桌面小组件设置页（§3.6 的「后台及时性」两行）与
 * 权限设置页（§3.12）。同一条规格只留一处定义，别再复制。
 * `granted = null` 表示无系统 API 可查（如厂商自启动），不显示徽标。
 */
@Composable
internal fun PermissionRow(
    title: String,
    detail: String,
    granted: Boolean?,
    icon: ImageVector,
    actionText: String,
    onClick: () -> Unit,
) {
    val haptics = rememberAppHaptics()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SettingsIconBadge(icon)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, style = MaterialTheme.typography.bodyLarge)
                if (granted != null) {
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (granted) "已开启" else "未开启",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (granted) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)
                        },
                        modifier = Modifier
                            .background(
                                color = if (granted) {
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                                } else {
                                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)
                                },
                                shape = MaterialTheme.shapes.small,
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }
            Text(
                detail,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
            )
        }
        Spacer(Modifier.width(8.dp))
        TextButton(
            onClick = {
                haptics.tap()
                onClick()
            },
        ) { Text(actionText) }
    }
}
