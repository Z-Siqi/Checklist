package com.sqz.checklist.presentation.task.modify.dialog.task

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import com.sqz.checklist.notification.NotifyManager
import com.sqz.checklist.presentation.task.modify.TaskModifyScope
import com.sqz.checklist.presentation.task.modify.TaskModifyViewModel
import sqz.checklist.task.api.modify.TaskModify

/** This method expected to be called only within this package and its sub-packages. **/
@Composable
internal fun TaskModifyScope.TaskModifyForTaskUI(
    onConfirm: () -> Unit,
    viewModel: TaskModifyViewModel,
    modifier: Modifier = Modifier,
) {
    val task = viewModel.taskDialogHandler() ?: return
    val taskModify by viewModel.taskModify.collectAsState()
    val isModified by viewModel.isModified.collectAsState()
    val hasPermission = LocalInspectionMode.current ||
        NotifyManager().hasNotificationPermission(LocalContext.current)
    TaskModifyDialogForTask(
        taskUIState = taskModify.taskState!!,
        onDetailRequest = viewModel::switchDialog,
        onTextChange = task::updateDescription,
        onTypeChange = { change ->
            if (change is TaskModify.Task.ModifyType.NewTask) {
                task.onTypeValueChange { change }
            }
        },
        onDismissRequest = viewModel::onDismissRequest,
        onCancel = viewModel::cancelModify,
        onConfirm = onConfirm,
        isDetailSet = !taskModify.detailState.isNullOrEmpty(),
        isModified = isModified,
        reminderButtonEnabled = hasPermission,
        modifier = modifier
    )
}
