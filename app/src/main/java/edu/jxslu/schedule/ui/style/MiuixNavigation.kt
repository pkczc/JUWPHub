package edu.jxslu.schedule.ui.style

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import edu.jxslu.schedule.ui.theme.LocalMiuixAppearance
import edu.jxslu.schedule.ui.theme.MiuixBackdrop
import edu.jxslu.schedule.ui.theme.miuixBarSurface
import top.yukonga.miuix.kmp.basic.FloatingToolbar
import top.yukonga.miuix.kmp.basic.FloatingToolbarDefaults
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.NavigationItem
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.SmoothRoundedCornerShape

@Composable
internal fun MiuixNavigation(
    items: List<NavigationItem>,
    selectedIndex: Int,
    height: Dp,
    floating: Boolean,
    backdrop: MiuixBackdrop?,
    onSelect: (Int) -> Unit,
) {
    val glass = LocalMiuixAppearance.current.glass
    if (floating && glass) {
        LiquidFloatingTabs(items, selectedIndex, height, backdrop, onSelect)
        return
    }
    val translucent = backdrop != null || glass
    val tint = MiuixTheme.colorScheme.surfaceContainer
    if (floating) {
        val shape = SmoothRoundedCornerShape(FloatingToolbarDefaults.CornerRadius)
        FloatingToolbar(
            modifier = Modifier.miuixBarSurface(backdrop, tint, shape),
            color = if (translucent) Color.Transparent else tint.copy(alpha = 0.82f),
            outSidePadding = PaddingValues(0.dp),
            defaultWindowInsetsPadding = false,
        ) {
            MiuixNavigationTabs(items, selectedIndex, height, onSelect)
        }
    } else {
        Surface(
            modifier = Modifier.miuixBarSurface(backdrop, tint),
            color = if (translucent) Color.Transparent else tint,
        ) {
            Column(Modifier.fillMaxWidth().navigationBarsPadding()) {
                HorizontalDivider()
                MiuixNavigationTabs(items, selectedIndex, height, onSelect)
            }
        }
    }
}

@Composable
internal fun MiuixNavigationTabs(
    items: List<NavigationItem>,
    selectedIndex: Int,
    height: Dp,
    onSelect: ((Int) -> Unit)?,
    glassTint: Color? = null,
    scale: () -> Float = { 1f },
) {
    val colors = MiuixTheme.colorScheme
    val group = if (onSelect == null) Modifier.clearAndSetSemantics {} else Modifier.selectableGroup()
    Row(Modifier.fillMaxWidth().then(group)) {
        items.forEachIndexed { index, item ->
            val selected = index == selectedIndex
            val tint = glassTint ?: if (selected) colors.primary else colors.onSurfaceContainerVariant
            val tab = when {
                onSelect == null -> Modifier.graphicsLayer {
                    scaleX = scale().coerceIn(1f, 1.2f)
                    scaleY = scaleX
                }
                glassTint != null -> Modifier.selectable(
                    selected = selected,
                    role = Role.Tab,
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() },
                    onClick = { onSelect(index) },
                )
                else -> Modifier.selectable(selected = selected, role = Role.Tab, onClick = { onSelect(index) })
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = height)
                    .then(tab)
                    .padding(horizontal = 2.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(item.icon, contentDescription = null, modifier = Modifier.size(24.dp), tint = tint)
                Text(
                    text = item.label,
                    color = tint,
                    fontWeight = if (glassTint == null && selected) FontWeight.Bold else FontWeight.Normal,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
