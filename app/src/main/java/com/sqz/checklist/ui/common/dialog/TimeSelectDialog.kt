package com.sqz.checklist.ui.common.dialog

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ShapeDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerLayoutType
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.sqz.checklist.R
import com.sqz.checklist.ui.common.AdaptiveTieredFlowLayout
import com.sqz.checklist.ui.common.MergedTieredArrangement
import com.sqz.checklist.ui.common.TieredFlowAlignment
import com.sqz.checklist.ui.common.unit.isLandscape
import com.sqz.checklist.ui.common.unit.isSmallScreenSizeForDialog
import com.sqz.checklist.ui.common.unit.isUltraCompactWidth
import com.sqz.checklist.ui.common.unit.isUltraShortWindow
import com.sqz.checklist.ui.common.verticalColumnScrollbar
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun TimeSelectDialog(
    onDismissRequest: () -> Unit,
    onConfirmClick: (cal: Long) -> Unit,
    onFailed: () -> Unit,
    view: View,
    modifier: Modifier = Modifier,
    allowDismissRequest: Boolean = true,
) {
    val context = view.context
    var isTimeInput by rememberSaveable { mutableStateOf(false) }
    var datePickDialog by rememberSaveable { mutableStateOf(false) }
    var isDatePick by rememberSaveable { mutableStateOf(false) }
    var rememberDays by rememberSaveable { mutableIntStateOf(0) }

    val containerSize = LocalWindowInfo.current.containerDpSize
    val density = LocalDensity.current
    val landscape = isLandscape()
    val isSmallDialog = isSmallScreenSizeForDialog()
    val isUltraCompact = isUltraCompactWidth() || isUltraShortWindow()
    val m3ClockTextHeightDp = with(density) { 16.sp.toDp() }
    val timePickLimit: Boolean =
        m3ClockTextHeightDp > 22.dp ||
            (!landscape && (containerSize.height < 580.dp || containerSize.width < 360.dp)) ||
            (landscape && (containerSize.width < 595.dp || containerSize.height < 360.dp))

    val timePickerState = rememberTimePickerState()
    if (isDatePick && rememberDays <= 0) isDatePick = false
    val now = Calendar.getInstance()
    val cal = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, timePickerState.hour)
        set(Calendar.MINUTE, timePickerState.minute)
        if (isDatePick) {
            add(Calendar.DATE, rememberDays)
        } else if (before(now)) {
            add(Calendar.DATE, 1)
        }
    }

    CheckPermission(context = context, onFailed = onFailed)
    PrimaryDialog(
        modifier = modifier
            .widthIn(max = 560.dp)
            .windowInsetsPadding(WindowInsets.navigationBars),
        onDismissRequest = { if (allowDismissRequest) onDismissRequest() },
        actionButton = {
            AdaptiveTieredFlowLayout(
                modifier = Modifier.fillMaxWidth(),
                mergeWhenPossible = true,
                topAlignment = TieredFlowAlignment.Start,
                bottomAlignment = TieredFlowAlignment.End,
                mergedArrangement = if (timePickLimit) {
                    MergedTieredArrangement.End
                } else {
                    MergedTieredArrangement.SpaceBetween
                },
                topContent = {
                    if (!timePickLimit) {
                        IconButton(onClick = { isTimeInput = !isTimeInput }) {
                            val (icon, type) = if (isTimeInput) {
                                R.drawable.schedule to context.getString(R.string.pick)
                            } else {
                                R.drawable.keyboard to context.getString(R.string.input)
                            }
                            Icon(
                                painter = painterResource(id = icon),
                                contentDescription = type,
                                tint = MaterialTheme.colorScheme.secondary,
                            )
                        }
                    }
                },
                bottomContent = {
                    DialogTextButton(
                        textId = R.string.dismiss,
                        compact = isUltraCompact,
                        onClick = onDismissRequest,
                    )
                    DialogTextButton(
                        textId = R.string.confirm,
                        compact = isUltraCompact,
                        onClick = { onConfirmClick(cal.timeInMillis - now.timeInMillis) },
                    )
                },
            )
        },
        content = {
            val scrollState = rememberScrollState()
            Column(
                modifier = modifier
                    .fillMaxWidth()
                    .verticalColumnScrollbar(
                        scrollState = scrollState, endPadding = 0f, scrollBarCornerRadius = 12f,
                        scrollBarTrackColor = MaterialTheme.colorScheme.secondaryContainer.copy(0.8f),
                        scrollBarColor = MaterialTheme.colorScheme.secondary.copy(0.7f),
                        showScrollBar = scrollState.canScrollBackward || scrollState.canScrollForward
                    )
                    .verticalScroll(scrollState) then Modifier.let {
                    if (landscape && !isSmallDialog) it.border(
                        2.dp, MaterialTheme.colorScheme.outlineVariant, ShapeDefaults.Medium
                    ) else it
                },
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = if (landscape && !isSmallDialog) modifier.padding(
                        start = 16.dp, end = 16.dp, top = 8.dp
                    ) else modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                    propagateMinConstraints = false
                ) {
                    if (timePickLimit || isTimeInput) {
                        AdaptiveTimeInput(state = timePickerState)
                    } else {
                        TimePicker(
                            state = timePickerState,
                            layoutType = if (landscape) {
                                TimePickerLayoutType.Horizontal
                            } else {
                                TimePickerLayoutType.Vertical
                            }
                        )
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            var enable by remember { mutableStateOf(false) }
                            LaunchedEffect(timePickerState.hour, timePickerState.minute) {
                                if (!enable) enable = true else ContextCompat.getSystemService(
                                    context, Vibrator::class.java
                                )?.vibrate(
                                    VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK)
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(if (timePickLimit || isTimeInput) 12.dp else 0.dp))
                OutlinedButton(
                    onClick = {
                        if (!isDatePick) {
                            datePickDialog = true
                        } else {
                            rememberDays = 0
                            isDatePick = false
                            ContextCompat.getSystemService(context, Vibrator::class.java)?.vibrate(
                                VibrationEffect.createOneShot(8L, 70)
                            )
                        }
                    },
                    colors = if (isDatePick) ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.primary
                    ) else ButtonDefaults.outlinedButtonColors(),
                    shape = ShapeDefaults.Medium,
                    contentPadding = if (isUltraCompact) {
                        PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    } else ButtonDefaults.ContentPadding,
                    modifier = modifier.fillMaxWidth(if (isUltraCompact || isSmallDialog) 0.96f else 0.7f)
                ) {
                    Text(
                        text = stringResource(R.string.select_date),
                        maxLines = 2,
                        textAlign = TextAlign.Center,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = modifier.height(if (isUltraCompact) 3.dp else 5.dp))

                val previewStyle = if (isUltraCompact) {
                    MaterialTheme.typography.bodySmall
                } else MaterialTheme.typography.bodyMedium
                val time = (cal.timeInMillis - now.timeInMillis).coerceAtLeast(0L)
                val (hour, minutes) = convertTime(time)
                Text(
                    text = stringResource(R.string.remind_at_preview, hour, minutes),
                    style = previewStyle,
                    textAlign = TextAlign.Center,
                )

                val remindTime = now.timeInMillis + time
                val fullDateShort = stringResource(R.string.full_date_short)
                val formatter = remember(fullDateShort) {
                    SimpleDateFormat(fullDateShort, Locale.getDefault())
                }
                Text(
                    text = stringResource(
                        R.string.remind_at, formatter.format(remindTime)
                    ),
                    style = previewStyle,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = if (landscape) modifier.height(8.dp) else modifier)
            }
        },
        contentScrollModifier = Modifier,
        properties = DialogProperties(usePlatformDefaultWidth = !landscape)
    )
    if (datePickDialog) {
        DatePickDialog(
            onDismissRequest = {
                datePickDialog = false
            },
            onConfirm = {
                isDatePick = true
                datePickDialog = false
            },
            selectedDate = { rememberDays = it },
            view = view
        )
    }
}

private fun convertTime(milliseconds: Long): Pair<Int, Int> {
    val seconds = milliseconds / 1000L
    val minutes = seconds / 60L
    val hours = (minutes / 60L).toInt()
    val remainingMinutes = (minutes % 60L).toInt()
    return Pair(hours, remainingMinutes)
}

@Composable
private fun CheckPermission(
    context: Context,
    onFailed: () -> Unit,
) {
    val requestPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (!isGranted) {
            onFailed()
            Toast.makeText(
                context, context.getString(R.string.no_set_reminder_permission),
                Toast.LENGTH_SHORT
            ).show()
        }
    }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        LaunchedEffect(true) {
            when (ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            )) {
                PackageManager.PERMISSION_GRANTED -> {
                    Log.d("Permission invoked", "POST_NOTIFICATIONS")
                }

                else -> requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}

@Preview
@Composable
private fun TimePreview() {
    TimeSelectDialog(
        onDismissRequest = {}, onConfirmClick = {}, onFailed = {},
        view = LocalView.current
    )
}

@Preview
@Composable
private fun DatePreview() {
    DatePickDialog({}, {}, {}, LocalView.current)
}
