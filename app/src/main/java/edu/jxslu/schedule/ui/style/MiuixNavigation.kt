package edu.jxslu.schedule.ui.style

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import top.yukonga.miuix.kmp.basic.FloatingToolbar
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.NavigationItem
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
internal fun MiuixNavigation(
    items: List<NavigationItem>,
    selectedIndex: Int,
    height: Dp,
    floating: Boolean,
    onSelect: (Int) -> Unit,
) {
    val colors = MiuixTheme.colorScheme
    // Miuix 0.4.5's NavigationBar handles touch directly. Keep selectable tab semantics for TalkBack.
    val tabRow: @Composable () -> Unit = {
        Row(Modifier.fillMaxWidth().selectableGroup()) {
            items.forEachIndexed { index, item ->
                val selected = index == selectedIndex
                val tint = if (selected) colors.primary else colors.onSurfaceContainerVariant
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = height)
                        .selectable(selected = selected, role = Role.Tab, onClick = { onSelect(index) })
                        .padding(horizontal = 2.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(item.icon, contentDescription = null, modifier = Modifier.size(24.dp), tint = tint)
                    Text(
                        text = item.label,
                        color = tint,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
    if (floating) {
        FloatingToolbar(
            color = colors.surfaceContainer.copy(alpha = 0.82f),
            outSidePadding = PaddingValues(0.dp),
            defaultWindowInsetsPadding = false,
            content = tabRow,
        )
    } else {
        Surface(color = colors.surfaceContainer) {
            Column(Modifier.fillMaxWidth().navigationBarsPadding()) {
                HorizontalDivider()
                tabRow()
            }
        }
    }
}
