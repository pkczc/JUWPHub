package edu.jxslu.schedule.ui.style

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.progressSemantics
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshState
import androidx.compose.material3.pulltorefresh.pullToRefreshIndicator
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import edu.jxslu.schedule.domain.UiStyle
import edu.jxslu.schedule.ui.theme.LocalUiStyle
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator as MiuixCircularProgressIndicator
import top.yukonga.miuix.kmp.theme.MiuixTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun StylePullToRefreshBox(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val state = rememberPullToRefreshState()
    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier,
        state = state,
        indicator = {
            StylePullToRefreshIndicator(state, isRefreshing, Modifier.align(Alignment.TopCenter))
        },
        content = content,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun StylePullToRefreshIndicator(
    state: PullToRefreshState,
    isRefreshing: Boolean,
    modifier: Modifier = Modifier,
    threshold: Dp = PullToRefreshDefaults.PositionalThreshold,
) {
    if (LocalUiStyle.current != UiStyle.Miuix) {
        PullToRefreshDefaults.Indicator(
            state = state,
            isRefreshing = isRefreshing,
            modifier = modifier,
            threshold = threshold,
        )
        return
    }

    // Only the indicator changes. Nested scroll, thresholds and RefreshHold stay with the caller.
    Box(
        modifier = modifier.pullToRefreshIndicator(
            state = state,
            isRefreshing = isRefreshing,
            threshold = threshold,
            containerColor = MiuixTheme.colorScheme.surfaceContainer,
            elevation = 0.dp,
        ),
        contentAlignment = Alignment.Center,
    ) {
        Crossfade(targetState = isRefreshing, label = "refreshIndicator") { refreshing ->
            val progress = if (refreshing) null else state.distanceFraction.coerceIn(0f, 1f)
            MiuixCircularProgressIndicator(
                progress = progress,
                modifier = if (progress == null) Modifier.progressSemantics() else Modifier.progressSemantics(progress),
                strokeWidth = 2.dp,
                size = 20.dp,
            )
        }
    }
}
