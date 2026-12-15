package com.sqz.checklist.presentation.task.modify.dialog.task

import android.widget.Toast
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.forEachChange
import androidx.compose.foundation.text.input.insert
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.ToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.substring
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.sqz.checklist.R
import com.sqz.checklist.ui.common.AdaptiveTieredFlowLayout
import com.sqz.checklist.ui.common.TextTooltipBox
import com.sqz.checklist.ui.common.TieredFlowAlignment
import com.sqz.checklist.ui.common.unit.isSmallScreenSizeForDialog
import com.sqz.checklist.ui.common.unit.isUltraCompactWidth
import com.sqz.checklist.ui.common.unit.isUltraShortWindow
import com.sqz.checklist.ui.common.unit.pxToDpInt
import com.sqz.checklist.ui.common.verticalColumnScrollbar
import com.sqz.checklist.ui.theme.UISizeLimit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import sqz.checklist.task.api.modify.TaskModify

/** This method expected to be called only within this package and its sub-packages. **/
@Composable
internal fun TaskModifyDialogForTask(
    onDetailRequest: () -> Unit,
    onTextChange: (String) -> Unit,
    onTypeChange: (TaskModify.Task.ModifyType) -> Unit,
    onDismissRequest: () -> Unit,
    onCancel: () -> Unit,
    onConfirm: () -> Unit,
    taskUIState: TaskModify.Task.UIState,
    reminderButtonEnabled: Boolean,
    isDetailSet: Boolean,
    isModified: Boolean,
    modifier: Modifier = Modifier,
) {
    val isSmallScreenSize = isSmallScreenSizeForDialog()
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnClickOutside = !isModified
        ),
    ) {
        TaskModifyDialogForTaskContent(
            onDetailRequest = onDetailRequest,
            onTextChange = onTextChange,
            onTypeChange = onTypeChange,
            onCancel = onCancel,
            onConfirm = onConfirm,
            taskUIState = taskUIState,
            reminderButtonEnabled = reminderButtonEnabled,
            isDetailSet = isDetailSet,
            isSmallScreenSize = isSmallScreenSize,
            modifier = modifier,
        )
    }
}

@Composable
private fun TaskModifyDialogForTaskContent(
    onDetailRequest: () -> Unit,
    onTextChange: (String) -> Unit,
    onTypeChange: (TaskModify.Task.ModifyType) -> Unit,
    onCancel: () -> Unit,
    onConfirm: () -> Unit,
    taskUIState: TaskModify.Task.UIState,
    reminderButtonEnabled: Boolean,
    isDetailSet: Boolean,
    isSmallScreenSize: Boolean,
    modifier: Modifier = Modifier,
) {
    val focus = remember { FocusManager() }
    val isUltraCompact = isUltraCompactWidth() || isUltraShortWindow()
    ThisDialogSurface(isSmallScreenSize, isUltraCompact, focus, modifier) {
        ThisDialogTitle(
            taskModifyType = taskUIState.type,
            onTypeChange = { onTypeChange(it) },
            isSmallScreenSize = isSmallScreenSize,
            isUltraCompact = isUltraCompact,
        )
        Spacer(modifier = Modifier.height(if (isUltraCompact) 4.dp else if (isSmallScreenSize) 8.dp else 20.dp))
        TaskDescriptionField(
            focusManager = focus,
            isSmallScreenSize = isSmallScreenSize,
            isUltraShort = isUltraShortWindow(),
            setText = taskUIState.description,
            onValueChange = onTextChange,
        )
        Spacer(modifier = Modifier.height(if (isUltraCompact) 6.dp else if (isSmallScreenSize) 10.dp else 24.dp))
        ThisDialogButtons(
            taskModifyType = taskUIState.type,
            onTypeChange = { onTypeChange(it) },
            onCancel = { onCancel() },
            onConfirm = { onConfirm() },
            onDetailRequest = { onDetailRequest() },
            taskDescription = taskUIState.description,
            isSmallScreenSize = isSmallScreenSize,
            isDetailSet = isDetailSet,
            reminderButtonEnabled = reminderButtonEnabled,
        )
    }
}

private class FocusManager {
    private val _isClear = MutableStateFlow(false)

    val onClear = _isClear.asStateFlow()

    fun clearFocus() = _isClear.update { true }

    fun reset() = _isClear.update { false }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TaskDescriptionField(
    focusManager: FocusManager,
    isSmallScreenSize: Boolean,
    isUltraShort: Boolean,
    setText: String,
    onValueChange: (String) -> Unit,
) {
    val state = rememberTextFieldState(initialText = setText)
    LaunchedEffect(Unit) { // Update change (when recomposed)
        if (state.text.toString() != setText) {
            state.clearText()
            state.edit { insert(0, setText) }
        }
    }
    LaunchedEffect(state.text, setText) { // Callback change
        onValueChange(state.text.toString())
    }
    val fieldScrollState = rememberScrollState()
    val focus = LocalFocusManager.current
    focusManager.onClear.collectAsState().value.let {
        if (it) {
            focus.clearFocus()
            focusManager.reset()
        }
    }
    TextField(
        state = state,
        placeholder = { if (!isSmallScreenSize) Text(stringResource(R.string.plan_something)) },
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Sentences,
            imeAction = ImeAction.Done,
        ),
        onKeyboardAction = { focus.clearFocus() },
        modifier = Modifier
            .widthIn(max = 480.dp)
            .fillMaxWidth()
            .verticalColumnScrollbar(
                scrollState = fieldScrollState, scrollBarCornerRadius = 12f,
                endPadding = -8f, topBottomPadding = 6f,
                scrollBarTrackColor = MaterialTheme.colorScheme.outlineVariant,
                scrollBarColor = MaterialTheme.colorScheme.outline,
                showScrollBar = fieldScrollState.let { it.canScrollBackward || it.canScrollForward },
            )
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            ),
        inputTransformation = {
            changes.forEachChange { range, _ -> // prevent next line from keyboard input
                if (!range.collapsed && asCharSequence().substring(range).lastOrNull() == '\n') {
                    replace(range.end - 1, range.end, "")
                }
            }
        },
        shape = MaterialTheme.shapes.large,
        colors = TextFieldDefaults.colors(
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest
        ),
        lineLimits = TextFieldLineLimits.MultiLine(
            minHeightInLines = 1,
            maxHeightInLines = if (isUltraShort) 2 else 4,
        ),
        scrollState = fieldScrollState
    )
}

@Composable
private fun ThisDialogTitle(
    taskModifyType: TaskModify.Task.ModifyType,
    onTypeChange: (TaskModify.Task.ModifyType) -> Unit,
    isSmallScreenSize: Boolean,
    isUltraCompact: Boolean,
) = Row(
    verticalAlignment = Alignment.CenterVertically,
    modifier = Modifier.fillMaxWidth()
) {
    val windowWidthDp = LocalWindowInfo.current.containerSize.width.pxToDpInt()
    val fontScale = LocalDensity.current.fontScale
    val compactPinButton = isSmallScreenSize || windowWidthDp < 360 || fontScale >= 1.4f
    val title = when (taskModifyType) {
        is TaskModify.Task.ModifyType.NewTask -> stringResource(R.string.create_task)
        is TaskModify.Task.ModifyType.EditTask -> stringResource(R.string.edit_task)
        else -> "?"
    }
    Text(
        text = title,
        style = (if (isUltraCompact) {
            MaterialTheme.typography.titleMedium
        } else {
            MaterialTheme.typography.headlineSmall
        }).copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.weight(1f),
        maxLines = if (isUltraCompact) 1 else 2,
        overflow = TextOverflow.Ellipsis,
    )
    if (taskModifyType is TaskModify.Task.ModifyType.NewTask) {
        Spacer(modifier = Modifier.width(8.dp))
        TextTooltipBox(textRid = R.string.create_as_pin) {
            ToggleButton(
                checked = taskModifyType.isPin,
                onCheckedChange = { onTypeChange(taskModifyType.onPinClick()) },
            ) {
                val iconInt = taskModifyType.isPin.let {
                    if (it) R.drawable.pinned else R.drawable.pin
                }
                val rotateModifier = Modifier.let {
                    if (taskModifyType.isPin) it else it.rotate(40f)
                }
                Icon(
                    painter = painterResource(iconInt),
                    contentDescription = if (compactPinButton) {
                        stringResource(R.string.create_as_pin)
                    } else null,
                    modifier = rotateModifier
                )
                if (!compactPinButton) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.pin_task),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun ThisDialogButtons(
    taskModifyType: TaskModify.Task.ModifyType,
    onTypeChange: (TaskModify.Task.ModifyType) -> Unit,
    onCancel: () -> Unit,
    onConfirm: () -> Unit,
    onDetailRequest: () -> Unit,
    reminderButtonEnabled: Boolean,
    taskDescription: String,
    isSmallScreenSize: Boolean,
    isDetailSet: Boolean,
) = AdaptiveTieredFlowLayout(
    modifier = Modifier.fillMaxWidth(),
    topAlignment = TieredFlowAlignment.Start,
    bottomAlignment = TieredFlowAlignment.End,
    insertBottomBeforeTopWrap = true,
    topContent = {
        val detailText = when (taskModifyType) {
            is TaskModify.Task.ModifyType.NewTask -> stringResource(R.string.create_task_detail)
            is TaskModify.Task.ModifyType.EditTask -> stringResource(R.string.edit_task_detail)
            else -> "?"
        }
        TextTooltipBox(text = detailText) {
            OutlinedButton(
                onClick = onDetailRequest,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.outlinedButtonColors().let {
                    if (!isDetailSet) it else it.copy(
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                }
            ) {
                Icon(
                    painter = painterResource(R.drawable.attach),
                    contentDescription = if (isSmallScreenSize) detailText else null,
                    modifier = Modifier.size(20.dp)
                )
                if (!isSmallScreenSize) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.detail),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        val reminderTooltipRid = R.string.create_with_reminder
        val reminderLabel = stringResource(reminderTooltipRid)
        if (taskModifyType is TaskModify.Task.ModifyType.NewTask) TextTooltipBox(reminderTooltipRid) {
            val reminderIconId = taskModifyType.withReminder.let {
                if (it) R.drawable.timer_on else R.drawable.timer
            }
            if (isSmallScreenSize) {
                FilledIconToggleButton(
                    checked = taskModifyType.withReminder,
                    onCheckedChange = { onTypeChange(taskModifyType.onReminderClick()) },
                    enabled = reminderButtonEnabled,
                ) {
                    Icon(
                        painter = painterResource(reminderIconId),
                        contentDescription = reminderLabel
                    )
                }
            } else Row(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        color = MaterialTheme.colorScheme.surfaceContainerHighest,
                        shape = RoundedCornerShape(50)
                    )
                    .toggleable(
                        value = taskModifyType.withReminder,
                        enabled = reminderButtonEnabled,
                        role = Role.Switch,
                        onValueChange = { onTypeChange(taskModifyType.onReminderClick()) },
                    )
                    .semantics { contentDescription = reminderLabel }
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(reminderIconId),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Switch(
                    checked = taskModifyType.withReminder,
                    onCheckedChange = null,
                    modifier = Modifier.padding(start = 4.dp),
                    enabled = reminderButtonEnabled,
                )
            }
        }
    },
    bottomContent = {
        TextButton(onClick = onCancel) {
            Text(
                text = stringResource(R.string.cancel),
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        val confirmText = when (taskModifyType) {
            is TaskModify.Task.ModifyType.NewTask -> stringResource(R.string.add)
            is TaskModify.Task.ModifyType.EditTask -> stringResource(R.string.edit)
            else -> "?"
        }
        val confirmEnabled = taskDescription.isNotBlank()
        val view = LocalView.current
        TextButton(
            onClick = {
                if (confirmEnabled) {
                    onConfirm()
                } else {
                    Toast.makeText(view.context, R.string.no_do_nothing, Toast.LENGTH_SHORT).show()
                }
            },
            colors = if (confirmEnabled) {
                ButtonDefaults.textButtonColors()
            } else {
                ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        ) {
            Text(
                text = confirmText,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
)

@Composable
private fun ThisDialogSurface(
    isSmallScreenSize: Boolean,
    isUltraCompact: Boolean,
    focus: FocusManager,
    modifier: Modifier = Modifier,
    content: @Composable (ColumnScope.() -> Unit),
) {
    val surfaceModifier = Modifier.let { base ->
        if (!isSmallScreenSize) {
            base
                .widthIn(max = 520.dp)
                .fillMaxWidth(0.92f)
                .wrapContentHeight()
        } else {
            base.fillMaxSize()
        }
    }
    val surfaceShape = MaterialTheme.shapes.let {
        if (isSmallScreenSize) it.extraSmall else it.extraLarge
    }
    UISizeLimit {
        val scrollState = rememberScrollState()
        val contentModifier = Modifier
            .let { if (isSmallScreenSize) it.safeDrawingPadding() else it }
            .verticalColumnScrollbar(
                scrollState = scrollState, scrollBarCornerRadius = 12f,
                scrollBarTrackColor = MaterialTheme.colorScheme.outlineVariant,
                scrollBarColor = MaterialTheme.colorScheme.outline,
                showScrollBar = scrollState.canScrollBackward || scrollState.canScrollForward
            )
            .verticalScroll(scrollState)
            .let {
                when {
                    isUltraCompact -> it.padding(horizontal = 12.dp, vertical = 8.dp)
                    isSmallScreenSize -> it.padding(horizontal = 16.dp, vertical = 12.dp)
                    else -> it.padding(24.dp)
                }
            }
        Surface(
            modifier = surfaceModifier then modifier,
            shape = surfaceShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            Column(modifier = contentModifier.pointerInput(Unit) {
                detectTapGestures { focus.clearFocus() }
            }, content = content)
        }
    }
}

@Preview
@Composable
private fun Preview() {
    TaskModifyDialogForTaskContent(
        taskUIState = TaskModify.Task.UIState(
            description = "",
            type = TaskModify.Task.ModifyType.NewTask(),
        ),
        onDetailRequest = {}, onTextChange = {}, onTypeChange = {},
        onCancel = {}, onConfirm = {}, isDetailSet = false,
        reminderButtonEnabled = true,
        isSmallScreenSize = isSmallScreenSizeForDialog(),
    )
}
