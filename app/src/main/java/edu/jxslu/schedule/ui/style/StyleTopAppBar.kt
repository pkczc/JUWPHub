package edu.jxslu.schedule.ui.style

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar as MaterialTopAppBar
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import edu.jxslu.schedule.ui.theme.LocalUiStyle
import edu.jxslu.schedule.domain.UiStyle
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Surface as MiuixSurface
import top.yukonga.miuix.kmp.theme.MiuixTheme

internal val LocalMiuixBarIconBorder = compositionLocalOf<BorderStroke?> { null }

@ExperimentalMaterial3Api
@Composable
fun TopAppBar(
    title: String,
    modifier: Modifier = Modifier,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    expandedHeight: Dp = Dp.Unspecified,
    windowInsets: WindowInsets = TopAppBarDefaults.windowInsets,
    colors: TopAppBarColors? = null,
    scrollBehavior: TopAppBarScrollBehavior? = null,
) {
    TopAppBar(
        title = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        modifier = modifier,
        navigationIcon = navigationIcon,
        actions = actions,
        expandedHeight = expandedHeight,
        windowInsets = windowInsets,
        colors = colors,
        scrollBehavior = scrollBehavior,
        miuixTitle = title,
    )
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier, color: Color = Color.Unspecified) {
    if (LocalUiStyle.current == UiStyle.Miuix) {
        SmallTitle(
            text = text,
            modifier = modifier,
            textColor = if (color == Color.Unspecified) MiuixTheme.colorScheme.onBackgroundVariant else color,
            insideMargin = PaddingValues(0.dp),
        )
    } else {
        Text(
            text = text,
            modifier = modifier,
            color = if (color == Color.Unspecified) MaterialTheme.colorScheme.onSurfaceVariant else color,
            style = MaterialTheme.typography.titleSmall,
        )
    }
}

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
    val iconBorder = miuixGlassBorder()
    val titleColor = colors?.titleContentColor ?: scheme.onBackground
    val height = if (expandedHeight == Dp.Unspecified || expandedHeight == Dp.Infinity) 56.dp else expandedHeight

    val plainTitle = miuixTitle?.takeIf { colors == null && expandedHeight == Dp.Unspecified }

    // Miuix 0.4.5 measures both side slots against the full width, which can leave a negative title width.
    MiuixSurface(modifier = modifier.fillMaxWidth(), color = colors?.containerColor ?: scheme.background) {
        Layout(
            modifier = Modifier
                .windowInsetsPadding(windowInsets)
                .heightIn(min = height)
                .padding(horizontal = 4.dp),
            content = {
                Box {
                    CompositionLocalProvider(
                        LocalMiuixBarIconBorder provides iconBorder,
                        LocalContentColor provides (colors?.navigationIconContentColor ?: scheme.onBackground),
                        content = navigationIcon,
                    )
                }
                Box(Modifier.padding(horizontal = 4.dp)) {
                    CompositionLocalProvider(LocalContentColor provides titleColor) {
                        ProvideTextStyle(
                            MiuixTheme.textStyles.title3.copy(color = titleColor, fontWeight = FontWeight.Medium),
                        ) {
                            if (plainTitle == null) {
                                title()
                            } else {
                                Text(plainTitle, maxLines = 1, overflow = TextOverflow.Ellipsis, softWrap = false)
                            }
                        }
                    }
                }
                CompositionLocalProvider(
                    LocalMiuixBarIconBorder provides iconBorder,
                    LocalContentColor provides (colors?.actionIconContentColor ?: scheme.onBackground),
                ) {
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
            val remaining = loose.offset(horizontal = -navigation.width)
            val trailing = measurables[2].measure(remaining)
            val heading = measurables[1].measure(remaining.offset(horizontal = -trailing.width))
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
