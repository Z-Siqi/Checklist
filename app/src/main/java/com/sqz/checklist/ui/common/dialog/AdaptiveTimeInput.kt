package com.sqz.checklist.ui.common.dialog

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sqz.checklist.R
import java.text.DateFormatSymbols

internal fun to12HourDisplay(hour24: Int): Int {
    val normalized = ((hour24 % 12) + 12) % 12
    return if (normalized == 0) 12 else normalized
}

internal fun displayHourTo24(
    displayHour: Int,
    is24Hour: Boolean,
    currentHour24: Int,
): Int = if (is24Hour) {
    displayHour.coerceIn(0, 23)
} else {
    val h12 = displayHour.coerceIn(1, 12) % 12
    if (currentHour24 >= 12) h12 + 12 else h12
}

internal fun stepWrapped(value: Int, delta: Int, modulo: Int): Int {
    require(modulo > 0) { "modulo must be positive, was $modulo" }
    return (((value + delta) % modulo) + modulo) % modulo
}

internal fun withPeriod(hour24: Int, afternoon: Boolean): Int {
    val base = hour24.coerceIn(0, 23) % 12
    return if (afternoon) base + 12 else base
}

@Composable
internal fun AdaptiveTimeInput(
    state: TimePickerState,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    // Measure small label/AM-PM text (15sp) rather than display digits (45sp), because Android 14+
    // non-linear font scaling scales small text strongly while capping display sizes.
    val m3PeriodTextHeightDp = with(density) { 15.sp.toDp() }
    BoxWithConstraints(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        // Material 3 TimeInput uses fixed 96x72dp fields (~288dp total width) and 36dp AM/PM pills.
        val canUseM3TimeInput = maxWidth >= 288.dp && m3PeriodTextHeightDp <= 20.dp
        if (canUseM3TimeInput) {
            TimeInput(state = state)
        } else {
            CompactTimeInput(state = state)
        }
    }
}

@Composable
private fun CompactTimeInput(
    state: TimePickerState,
    modifier: Modifier = Modifier,
) {
    val is24Hour = state.is24hour
    val displayHour = if (is24Hour) state.hour else to12HourDisplay(state.hour)
    val isAfternoon = state.hour >= 12

    val valueStyle = MaterialTheme.typography.titleLarge.copy(
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        color = MaterialTheme.colorScheme.onSurface,
    )
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current

    val hourCard: @Composable (Modifier) -> Unit = { cardModifier ->
        NumericTimeUnitCard(
            label = stringResource(R.string.hour_label),
            value = displayHour,
            minValue = if (is24Hour) 0 else 1,
            maxValue = if (is24Hour) 23 else 12,
            onValueCommit = { state.hour = displayHourTo24(it, is24Hour, state.hour) },
            onDecrement = { state.hour = stepWrapped(state.hour, -1, 24) },
            onIncrement = { state.hour = stepWrapped(state.hour, 1, 24) },
            modifier = cardModifier,
        )
    }
    val minuteCard: @Composable (Modifier) -> Unit = { cardModifier ->
        NumericTimeUnitCard(
            label = stringResource(R.string.minute_label),
            value = state.minute,
            minValue = 0,
            maxValue = 59,
            onValueCommit = { state.minute = it.coerceIn(0, 59) },
            onDecrement = { state.minute = stepWrapped(state.minute, -1, 60) },
            onIncrement = { state.minute = stepWrapped(state.minute, 1, 60) },
            modifier = cardModifier,
        )
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val twoDigitWidthPx = measurer.measure("00", style = valueStyle, maxLines = 1).size.width
            val minUnitWidthPx = twoDigitWidthPx + with(density) { 48.dp.roundToPx() }
            val sideBySide = minUnitWidthPx * 2 + with(density) { 16.dp.roundToPx() } <= constraints.maxWidth
            if (sideBySide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    hourCard(Modifier.weight(1f))
                    minuteCard(Modifier.weight(1f))
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    hourCard(Modifier.fillMaxWidth())
                    minuteCard(Modifier.fillMaxWidth())
                }
            }
        }

        if (!is24Hour) {
            val locale = LocalLocale.current.platformLocale
            val amPmStrings = remember(locale) {
                DateFormatSymbols.getInstance(locale).amPmStrings
            }
            val amLabel = amPmStrings.getOrElse(0) { "AM" }
            val pmLabel = amPmStrings.getOrElse(1) { "PM" }
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                PeriodToggleChip(
                    label = amLabel,
                    selected = !isAfternoon,
                    onClick = { state.hour = withPeriod(state.hour, afternoon = false) },
                )
                PeriodToggleChip(
                    label = pmLabel,
                    selected = isAfternoon,
                    onClick = { state.hour = withPeriod(state.hour, afternoon = true) },
                )
            }
        }
    }
}

@Composable
private fun NumericTimeUnitCard(
    label: String,
    value: Int,
    minValue: Int,
    maxValue: Int,
    onValueCommit: (Int) -> Unit,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var textValue by remember { mutableStateOf(value.toString().padStart(2, '0')) }
    LaunchedEffect(value) {
        val formatted = value.toString().padStart(2, '0')
        if (textValue.toIntOrNull() != value) {
            textValue = formatted
        }
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 36.dp),
                contentAlignment = Alignment.Center,
            ) {
                BasicTextField(
                    value = textValue,
                    onValueChange = { raw ->
                        val digits = raw.filter { it.isDigit() }.take(2)
                        textValue = digits
                        val parsed = digits.toIntOrNull()
                        if (parsed != null && parsed in minValue..maxValue) {
                            onValueCommit(parsed)
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    textStyle = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface,
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StepperIconButton(
                    symbol = "−",
                    contentDescription = stringResource(R.string.decrease_value, label),
                    onClick = onDecrement,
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

@Composable
private fun PeriodToggleChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.tertiaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHighest
        },
        contentColor = if (selected) {
            MaterialTheme.colorScheme.onTertiaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) {
                MaterialTheme.colorScheme.tertiary
            } else {
                MaterialTheme.colorScheme.outlineVariant
            },
        ),
        modifier = Modifier
            .widthIn(min = 64.dp)
            .heightIn(min = 40.dp)
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                onClick = onClick,
            ),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
