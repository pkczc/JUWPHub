package edu.jxslu.schedule.ui.style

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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import edu.jxslu.schedule.ui.theme.LocalUiStyle
import edu.jxslu.schedule.domain.UiStyle
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.CardDefaults as MiuixCardDefaults
import top.yukonga.miuix.kmp.basic.DividerDefaults as MiuixDividerDefaults
import top.yukonga.miuix.kmp.basic.HorizontalDivider as MiuixHorizontalDivider
import top.yukonga.miuix.kmp.basic.Surface as MiuixSurface
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.SmoothRoundedCornerShape

@Composable
internal fun Card(
    modifier: Modifier = Modifier,
    shape: Shape? = null,
    colors: CardColors? = null,
    elevation: CardElevation = CardDefaults.cardElevation(),
    content: @Composable ColumnScope.() -> Unit,
) {
    if (LocalUiStyle.current == UiStyle.Miuix) {
        val background = colors?.containerColor ?: MiuixCardDefaults.DefaultColor()
        val foreground = colors?.contentColor ?: MiuixTheme.colorScheme.onSurface
        CompositionLocalProvider(LocalContentColor provides foreground) {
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
        containerColor = palette.surface,
        contentColor = palette.onSurface,
        tonalElevation = 0.dp,
        scrimColor = palette.windowDimming,
        dragHandle = { BottomSheetDefaults.DragHandle(color = palette.onSurfaceSecondary) },
        content = content,
    )
}
