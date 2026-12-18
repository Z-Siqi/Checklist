package com.sqz.checklist.presentation.task.modify.dialog.task

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.sqz.checklist.presentation.task.modify.TaskModifyScope
import com.sqz.checklist.ui.common.dialog.AdaptiveDialogSurface
import com.sqz.checklist.ui.common.unit.isSmallScreenSizeForDialog
import com.sqz.checklist.ui.common.unit.isUltraCompactWidth
import com.sqz.checklist.ui.common.unit.isUltraShortWindow
import sqz.checklist.task.api.modify.TaskModify

/** This method expected to be called only within this package and its sub-packages. **/
@Composable
internal fun TaskModifyScope.TaskModifyDialogForTask(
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
private fun TaskModifyScope.TaskModifyDialogForTaskContent(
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
    val focus = remember { TaskModifyFocusManager() }
    val isUltraCompact = isUltraCompactWidth() || isUltraShortWindow()
    AdaptiveDialogSurface(
        isFullScreen = isSmallScreenSize,
        modifier = modifier,
        onBackgroundTap = focus::clearFocus,
    ) {
        TaskModifyDialogTitle(
            taskModifyType = taskUIState.type,
            onTypeChange = { onTypeChange(it) },
            isSmallScreenSize = isSmallScreenSize,
            isUltraCompact = isUltraCompact,
        )
        Spacer(modifier = Modifier.height(if (isUltraCompact) 4.dp else if (isSmallScreenSize) 8.dp else 20.dp))
        TaskDescriptionField(
            focusManager = focus,
            isUltraShort = isUltraShortWindow(),
            setText = taskUIState.description,
            onValueChange = onTextChange,
        )
        Spacer(modifier = Modifier.height(if (isUltraCompact) 6.dp else if (isSmallScreenSize) 10.dp else 24.dp))
        TaskModifyDialogButtons(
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

@Preview
@Composable
private fun Preview() = with(object : TaskModifyScope {}) {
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
