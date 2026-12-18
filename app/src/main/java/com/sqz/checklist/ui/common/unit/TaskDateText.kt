package com.sqz.checklist.ui.common.unit

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import com.sqz.checklist.R
import kotlinx.datetime.LocalDate
import sqz.checklist.common.KmpLocalDatePatternFormatter
import java.text.SimpleDateFormat

@Composable
@ReadOnlyComposable
internal fun formatTaskCreateDateText(createDate: LocalDate): String {
    val dateFormat = KmpLocalDatePatternFormatter.format(
        createDate,
        stringResource(R.string.task_date_format),
    )
    return stringResource(R.string.task_creation_time, dateFormat)
}

@Composable
@ReadOnlyComposable
internal fun formatTaskReminderTimeText(reminderTimeMillis: Long?): String? {
    val millis = reminderTimeMillis ?: return null
    if (millis <= 1000L) return null
    val fullDateShort = stringResource(R.string.full_date_short)
    val formatter = SimpleDateFormat(fullDateShort, LocalLocale.current.platformLocale)
    return formatter.format(millis)
}

@Composable
@ReadOnlyComposable
internal fun formatTaskRemindedDescription(reminderTimeMillis: Long?): String? {
    val formatted = formatTaskReminderTimeText(reminderTimeMillis) ?: return null
    return stringResource(R.string.task_reminded_time, formatted)
}
