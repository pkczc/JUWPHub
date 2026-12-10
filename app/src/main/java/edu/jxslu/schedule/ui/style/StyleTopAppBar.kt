package edu.jxslu.schedule.ui.style

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.TopAppBar as MaterialTopAppBar
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp
import edu.jxslu.schedule.ui.theme.LocalUiStyle
import edu.jxslu.schedule.domain.UiStyle
import top.yukonga.miuix.kmp.basic.SmallTopAppBar
import top.yukonga.miuix.kmp.basic.Surface as MiuixSurface
import top.yukonga.miuix.kmp.theme.MiuixTheme

@ExperimentalMaterial3Api
@Composable
fun TopAppBar(
    title: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    expandedHeight: Dp = Dp.Unspecified,
    windowInsets: WindowInsets = TopAppBarDefaults.windowInsets,
    colors: TopAppBarColors? = null,
    scrollBehavior: TopAppBarScrollBehavior? = null,
    miuixTitle: String? = null,
) {
    if (LocalUiStyle.current != UiStyle.Miuix || scrollBehavior != null) {
        MaterialTopAppBar(
            title = title,
            modifier = modifier,
            navigationIcon = navigationIcon,
            actions = actions,
            expandedHeight = expandedHeight,
            windowInsets = windowInsets,
            colors = colors ?: TopAppBarDefaults.topAppBarColors(),
            scrollBehavior = scrollBehavior,
        )
        return
    }

    val scheme = MiuixTheme.colorScheme
    val titleColor = colors?.titleContentColor ?: scheme.onBackground
    val height = if (expandedHeight == Dp.Unspecified || expandedHeight == Dp.Infinity) 56.dp else expandedHeight

    // SmallTopAppBar in v0.4.5 takes a String. Keep the caller's interactive and multi-line titles.
    MiuixSurface(modifier = modifier.fillMaxWidth(), color = colors?.containerColor ?: scheme.background) {
        if (miuixTitle != null && colors == null && expandedHeight == Dp.Unspecified) {
            SmallTopAppBar(
                title = miuixTitle,
                modifier = Modifier.windowInsetsPadding(windowInsets),
                color = Color.Transparent,
                navigationIcon = navigationIcon,
                actions = actions,
                defaultWindowInsetsPadding = false,
                horizontalPadding = 8.dp,
            )
            return@MiuixSurface
        }
        Layout(
            modifier = Modifier
                .windowInsetsPadding(windowInsets)
                .heightIn(min = height)
                .padding(horizontal = 4.dp),
            content = {
                Box {
                    CompositionLocalProvider(
                        LocalContentColor provides (colors?.navigationIconContentColor ?: scheme.onBackground),
                        content = navigationIcon,
                    )
                }
                Box(Modifier.padding(horizontal = 4.dp)) {
                    CompositionLocalProvider(LocalContentColor provides titleColor) {
                        ProvideTextStyle(
                            MiuixTheme.textStyles.title3.copy(color = titleColor, fontWeight = FontWeight.Medium),
                            content = title,
                        )
                    }
                }
                CompositionLocalProvider(LocalContentColor provides (colors?.actionIconContentColor ?: scheme.onBackground)) {
                    Row(
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically,
                        content = actions,
                    )
                }
            },
        ) { measurables, constraints ->
            val loose = constraints.copy(minWidth = 0, minHeight = 0)
            val navigation = measurables[0].measure(loose)
            val trailing = measurables[2].measure(loose.copy(maxWidth = loose.maxWidth - navigation.width))
            val heading = measurables[1].measure(loose.copy(maxWidth = loose.maxWidth - navigation.width - trailing.width))
            val width = constraints.constrainWidth(navigation.width + heading.width + trailing.width)
            val layoutHeight = constraints.constrainHeight(maxOf(navigation.height, heading.height, trailing.height))
            val titleStart = ((width - heading.width) / 2)
                .coerceIn(navigation.width, width - trailing.width - heading.width)
            layout(width, layoutHeight) {
                navigation.placeRelative(0, (layoutHeight - navigation.height) / 2)
                heading.placeRelative(titleStart, (layoutHeight - heading.height) / 2)
                trailing.placeRelative(width - trailing.width, (layoutHeight - trailing.height) / 2)
            }
        }
    }
}
