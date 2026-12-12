package edu.jxslu.schedule.ui.style

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Card as MaterialCard
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardElevation
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider as MaterialHorizontalDivider
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.ModalBottomSheet as MaterialModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import edu.jxslu.schedule.domain.UiStyle
import edu.jxslu.schedule.ui.theme.LocalMiuixAppearance
import edu.jxslu.schedule.ui.theme.LocalUiStyle
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.DividerDefaults as MiuixDividerDefaults
import top.yukonga.miuix.kmp.basic.HorizontalDivider as MiuixHorizontalDivider
import top.yukonga.miuix.kmp.basic.Surface as MiuixSurface
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.SmoothRoundedCornerShape

// 纯黑模式下页面和卡片同色，改用主题里高一层的容器色。
internal val miuixPanelColor: Color
    @Composable get() {
        val scheme = MiuixTheme.colorScheme
        return if (scheme.surface == scheme.background) scheme.surfaceContainer else scheme.surface
    }

@Composable
internal fun miuixGlassBorder(): BorderStroke? {
    if (!LocalMiuixAppearance.current.glass) return null
    return remember {
        BorderStroke(
            1.dp,
            Brush.linearGradient(
                listOf(Color.White.copy(alpha = 0.42f), Color.Transparent, Color.White.copy(alpha = 0.12f)),
            ),
        )
    }
}

@Composable
internal fun Card(
    modifier: Modifier = Modifier,
    shape: Shape? = null,
    colors: CardColors? = null,
    elevation: CardElevation = CardDefaults.cardElevation(),
    content: @Composable ColumnScope.() -> Unit,
) {
    if (LocalUiStyle.current == UiStyle.Miuix) {
        val scheme = MiuixTheme.colorScheme
        val background = colors?.containerColor?.takeUnless { it == scheme.surface } ?: miuixPanelColor
        CompositionLocalProvider(
            LocalContentColor provides (colors?.contentColor ?: scheme.onSurface),
            LocalIndication provides miuixIndication(),
        ) {
            if (shape == null) {
                MiuixCard(modifier, background, content = content)
            } else {
                MiuixSurface(modifier = modifier, shape = shape, color = background) {
                    Column(content = content)
                }
            }
        }
    } else {
        MaterialCard(
            modifier = modifier,
            shape = shape ?: CardDefaults.shape,
            colors = colors ?: CardDefaults.cardColors(),
            elevation = elevation,
            content = content,
        )
    }
}

@Composable
internal fun HorizontalDivider(
    modifier: Modifier = Modifier,
    thickness: Dp = Dp.Unspecified,
    color: Color = Color.Unspecified,
) {
    if (LocalUiStyle.current == UiStyle.Miuix) {
        MiuixHorizontalDivider(
            modifier,
            if (thickness == Dp.Unspecified) MiuixDividerDefaults.Thickness else thickness,
            if (color == Color.Unspecified) MiuixDividerDefaults.DividerColor else color,
        )
    } else {
        MaterialHorizontalDivider(
            modifier,
            if (thickness == Dp.Unspecified) DividerDefaults.Thickness else thickness,
            if (color == Color.Unspecified) DividerDefaults.color else color,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ModalBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberModalBottomSheetState(),
    content: @Composable ColumnScope.() -> Unit,
) {
    if (LocalUiStyle.current != UiStyle.Miuix) {
        MaterialModalBottomSheet(
            onDismissRequest = onDismissRequest,
            modifier = modifier,
            sheetState = sheetState,
            content = content,
        )
        return
    }

    val palette = MiuixTheme.colorScheme
    // SheetState owns the gesture anchors and the IME-aware dismiss sequence.
    MaterialModalBottomSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        sheetState = sheetState,
        shape = SmoothRoundedCornerShape(topStart = 32.dp, topEnd = 32.dp, bottomEnd = 0.dp, bottomStart = 0.dp),
        containerColor = miuixPanelColor,
        contentColor = palette.onSurface,
        tonalElevation = 0.dp,
        scrimColor = palette.windowDimming,
        dragHandle = { BottomSheetDefaults.DragHandle(color = palette.onSurfaceSecondary) },
        content = content,
    )
}
