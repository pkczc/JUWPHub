package edu.jxslu.schedule.ui.style

import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DatePickerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import edu.jxslu.schedule.domain.UiStyle
import edu.jxslu.schedule.ui.theme.LocalUiStyle
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.SmoothRoundedCornerShape

/** The caller's state owns UTC day boundaries, the year range and selectable dates. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun StyleDatePickerDialog(
    state: DatePickerState,
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    dismissButton: @Composable () -> Unit,
) {
    val miuix = LocalUiStyle.current == UiStyle.Miuix
    val colors = if (miuix) {
        val palette = MiuixTheme.colorScheme
        DatePickerDefaults.colors(
            containerColor = palette.surface,
            titleContentColor = palette.onSurfaceSecondary,
            headlineContentColor = palette.onSurface,
            weekdayContentColor = palette.onSurfaceSecondary,
            navigationContentColor = palette.onSurface,
            yearContentColor = palette.onSurface,
            disabledYearContentColor = palette.disabledOnSurface,
            currentYearContentColor = palette.primary,
            selectedYearContentColor = palette.onPrimary,
            selectedYearContainerColor = palette.primary,
            dayContentColor = palette.onSurface,
            disabledDayContentColor = palette.disabledOnSurface,
            selectedDayContentColor = palette.onPrimary,
            selectedDayContainerColor = palette.primary,
            todayContentColor = palette.primary,
            todayDateBorderColor = palette.primary,
            dividerColor = palette.dividerLine,
        )
    } else {
        DatePickerDefaults.colors()
    }

    // The stock calendar keeps keyboard entry, localized formatting and date accessibility.
    DatePickerDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = confirmButton,
        dismissButton = dismissButton,
        shape = if (miuix) remember { SmoothRoundedCornerShape(32.dp) } else DatePickerDefaults.shape,
        colors = colors,
    ) {
        DatePicker(state = state, colors = colors)
    }
}
