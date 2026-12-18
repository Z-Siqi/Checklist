package com.sqz.checklist.ui.common.dialog

import android.view.View
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DisplayMode
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat.getString
import com.sqz.checklist.R
import com.sqz.checklist.ui.common.unit.isSmallScreenSizeForDialog
import com.sqz.checklist.ui.common.unit.isUltraCompactWidth
import com.sqz.checklist.ui.common.unit.isUltraShortWindow
import com.sqz.checklist.ui.common.unit.timeDisplay
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

internal const val MAX_REMINDER_DAYS = 180

internal enum class ReminderDateValidity {
    Valid,
    Past,
    TooFar,
}

internal fun validateReminderDays(days: Int): ReminderDateValidity = when {
    days < 0 -> ReminderDateValidity.Past
    days > MAX_REMINDER_DAYS -> ReminderDateValidity.TooFar
    else -> ReminderDateValidity.Valid
}

@Composable
internal fun DatePickDialog(
    onDismissRequest: () -> Unit,
    onConfirm: () -> Unit,
    selectedDate: (day: Int) -> Unit,
    view: View,
    modifier: Modifier = Modifier,
) {
    val containerSize = LocalWindowInfo.current.containerDpSize
    val density = LocalDensity.current
    val m3CalendarTextDp = with(density) { 14.sp.toDp() }
    val useFullScreenDialog = isSmallScreenSizeForDialog()
    val useM3DatePicker = !useFullScreenDialog &&
        containerSize.width >= 340.dp &&
        containerSize.height >= 565.dp &&
        m3CalendarTextDp <= 19.dp

    if (useM3DatePicker) {
        StandardM3DatePickDialog(
            onDismissRequest = onDismissRequest,
            onConfirm = onConfirm,
            selectedDate = selectedDate,
            view = view,
            modifier = modifier,
        )
    } else {
        CompactDatePickDialog(
            onDismissRequest = onDismissRequest,
            onConfirm = onConfirm,
            selectedDate = selectedDate,
            view = view,
            modifier = modifier,
        )
    }
}

@Composable
private fun StandardM3DatePickDialog(
    onDismissRequest: () -> Unit,
    onConfirm: () -> Unit,
    selectedDate: (day: Int) -> Unit,
    view: View,
    modifier: Modifier = Modifier,
) {
    var showWarningDialog by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(initialDisplayMode = DisplayMode.Picker)
    val currentSelectedDate by rememberUpdatedState(selectedDate)

    val daysDiff by remember {
        derivedStateOf {
            val selectedMillis = datePickerState.selectedDateMillis ?: return@derivedStateOf null
            val zone = ZoneId.systemDefault()
            val today: LocalDate = LocalDate.now(zone)
            val picked: LocalDate =
                Instant.ofEpochMilli(selectedMillis).atZone(zone).toLocalDate()
            ChronoUnit.DAYS.between(today, picked).toInt()
        }
    }
    val validity = daysDiff?.let(::validateReminderDays) ?: ReminderDateValidity.Valid

    LaunchedEffect(daysDiff) {
        val days = daysDiff
        if (days != null && days >= 0) {
            currentSelectedDate(days)
        }
    }

    if (showWarningDialog) {
        WarningAlertDialog(
            onDismissRequest = { showWarningDialog = false },
            onConfirmButtonClick = {
                showWarningDialog = false
                onConfirm()
            },
            textString = stringResource(R.string.setting_remind_warning),
        )
    }

    val confirmClick = {
        handleDateConfirm(
            validity = validity,
            view = view,
            onShowWarning = { showWarningDialog = true },
            onConfirm = onConfirm,
        )
    }
    val confirmColors = dateConfirmColors(validity)

    DatePickerDialog(
        modifier = modifier
            .safeDrawingPadding()
            .widthIn(max = 560.dp),
        onDismissRequest = onDismissRequest,
        confirmButton = {
            DialogTextButton(
                textId = R.string.confirm,
                colors = confirmColors,
                onClick = confirmClick,
            )
        },
        dismissButton = {
            DialogTextButton(textId = R.string.dismiss, onClick = onDismissRequest)
        },
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun CompactDatePickDialog(
    onDismissRequest: () -> Unit,
    onConfirm: () -> Unit,
    selectedDate: (day: Int) -> Unit,
    view: View,
    modifier: Modifier = Modifier,
) {
    val today = remember { LocalDate.now() }
    var year by rememberSaveable { mutableIntStateOf(today.year) }
    var month by rememberSaveable { mutableIntStateOf(today.monthValue) }
    var day by rememberSaveable { mutableIntStateOf(today.dayOfMonth) }
    var showWarningDialog by remember { mutableStateOf(false) }
    val currentSelectedDate by rememberUpdatedState(selectedDate)

    val maxDayInMonth = remember(year, month) {
        LocalDate.of(year, month, 1).lengthOfMonth()
    }
    val clampedDay = day.coerceIn(1, maxDayInMonth)
    LaunchedEffect(clampedDay) {
        if (day != clampedDay) {
            day = clampedDay
        }
    }
    val pickedDate = remember(year, month, clampedDay) {
        LocalDate.of(year, month, clampedDay)
    }
    val daysDiff = remember(today, pickedDate) {
        ChronoUnit.DAYS.between(today, pickedDate).toInt()
    }
    val validity = validateReminderDays(daysDiff)
    val isInvalid = validity != ReminderDateValidity.Valid

    LaunchedEffect(daysDiff) {
        if (daysDiff >= 0) {
            currentSelectedDate(daysDiff)
        }
    }

    if (showWarningDialog) {
        WarningAlertDialog(
            onDismissRequest = { showWarningDialog = false },
            onConfirmButtonClick = {
                showWarningDialog = false
                onConfirm()
            },
            textString = stringResource(R.string.setting_remind_warning),
        )
    }

    val locale = LocalLocale.current.platformLocale
    val pattern = stringResource(R.string.task_date_format)
    val formattedDate = remember(pickedDate, pattern, locale) {
        pickedDate.format(DateTimeFormatter.ofPattern(pattern, locale))
    }

    fun applyLocalDate(target: LocalDate) {
        year = target.year.coerceIn(today.year - 1, today.year + 10)
        month = target.monthValue
        day = target.dayOfMonth
    }

    val isUltraCompact = isUltraCompactWidth() || isUltraShortWindow()

    PrimaryDialog(
        modifier = modifier,
        onDismissRequest = onDismissRequest,
        title = {
            Text(
                text = stringResource(R.string.select_date),
                style = if (isUltraCompact) {
                    MaterialTheme.typography.titleMedium
                } else {
                    MaterialTheme.typography.titleLarge
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        actionButton = {
            DialogTextButton(
                textId = R.string.dismiss,
                compact = isUltraCompact,
                onClick = onDismissRequest,
            )
            DialogTextButton(
                textId = R.string.confirm,
                colors = dateConfirmColors(validity),
                compact = isUltraCompact,
                onClick = {
                    handleDateConfirm(
                        validity = validity,
                        view = view,
                        onShowWarning = { showWarningDialog = true },
                        onConfirm = onConfirm,
                    )
                },
            )
        },
        content = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(if (isUltraCompact) 6.dp else 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isInvalid) {
                        MaterialTheme.colorScheme.errorContainer
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    },
                    contentColor = if (isInvalid) {
                        MaterialTheme.colorScheme.onErrorContainer
                    } else {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = formattedDate,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        autoSize = TextAutoSize.StepBased(minFontSize = 12.sp, maxFontSize = 18.sp),
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = 10.dp,
                                vertical = if (isUltraCompact) 6.dp else 10.dp,
                            ),
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    listOf(1, 3, 7).forEach { offsetDays ->
                        val chipLabel = remember(offsetDays) {
                            "+" + timeDisplay(offsetDays * 86_400L, shortLevel = 2)
                        }
                        FilterChip(
                            selected = daysDiff == offsetDays,
                            onClick = { applyLocalDate(today.plusDays(offsetDays.toLong())) },
                            label = {
                                Text(
                                    text = chipLabel,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                        )
                    }
                }

                DateUnitStepperRow(
                    label = stringResource(R.string.year_label),
                    valueText = year.toString(),
                    onDecrement = { applyLocalDate(pickedDate.minusYears(1)) },
                    onIncrement = { applyLocalDate(pickedDate.plusYears(1)) },
                )
                DateUnitStepperRow(
                    label = stringResource(R.string.month_label),
                    valueText = month.toString().padStart(2, '0'),
                    onDecrement = { applyLocalDate(pickedDate.minusMonths(1)) },
                    onIncrement = { applyLocalDate(pickedDate.plusMonths(1)) },
                )
                DateUnitStepperRow(
                    label = stringResource(R.string.day_label),
                    valueText = clampedDay.toString().padStart(2, '0'),
                    onDecrement = { applyLocalDate(pickedDate.minusDays(1)) },
                    onIncrement = { applyLocalDate(pickedDate.plusDays(1)) },
                )
            }
        },
    )
}

@Composable
private fun DateUnitStepperRow(
    label: String,
    valueText: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(4.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                StepperIconButton(
                    symbol = "−",
                    contentDescription = stringResource(R.string.decrease_value, label),
                    onClick = onDecrement,
                )
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
                StepperIconButton(
                    symbol = "+",
                    contentDescription = stringResource(R.string.increase_value, label),
                    onClick = onIncrement,
                )
            }
        }
    }
}

private fun handleDateConfirm(
    validity: ReminderDateValidity,
    view: View,
    onShowWarning: () -> Unit,
    onConfirm: () -> Unit,
) {
    when (validity) {
        ReminderDateValidity.Valid -> onConfirm()
        ReminderDateValidity.TooFar -> onShowWarning()
        ReminderDateValidity.Past -> Toast.makeText(
            view.context,
            getString(view.context, R.string.cannot_set_past),
            Toast.LENGTH_SHORT,
        ).show()
    }
}

@Composable
private fun dateConfirmColors(validity: ReminderDateValidity): ButtonColors =
    if (validity != ReminderDateValidity.Valid) {
        ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurfaceVariant)
    } else {
        ButtonDefaults.textButtonColors()
    }
