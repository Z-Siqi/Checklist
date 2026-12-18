package com.sqz.checklist.presentation.task.modify

import android.view.View
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sqz.checklist.MainActivity
import com.sqz.checklist.assembly.settings.SettingsAssembly
import com.sqz.checklist.common.AndroidEffectFeedback
import com.sqz.checklist.presentation.task.modify.dialog.detail.TaskModifyForDetailUI
import com.sqz.checklist.presentation.task.modify.dialog.task.TaskModifyForTaskUI
import com.sqz.checklist.ui.common.dialog.ProcessingDialog
import kotlinx.coroutines.delay
import sqz.checklist.common.EffectFeedback
import sqz.checklist.data.database.repository.task.TaskRepository
import sqz.checklist.data.database.repository.task.TaskRepositoryFake
import sqz.checklist.data.storage.manager.StorageManager
import sqz.checklist.data.storage.manager.StorageManagerFake
import sqz.checklist.model.settings.MediaSettings
import sqz.checklist.task.api.modify.TaskModify
import kotlin.time.Duration.Companion.milliseconds

/** Marker receiver that keeps task-modify-only composables out of unrelated code completion. */
internal interface TaskModifyScope

private object TaskModifyScopeInstance : TaskModifyScope

/**
 * Composable function for a dialog to add or edit a task.
 *
 * This function expected to use it in an if statement, and close this via [onFinished] callback.
 * But the suggest way is to use a nullable [TaskModifyState] instead in top viewModel, then
 * by `?.let {}` method to call this function.
 *
 * Example:
 * ```
 * val mainViewModel = viewModel<MainViewModel>()
 * mainViewModel.addTask()
 * mainViewModel.modifyState?.let {
 *   TaskModifyLayout(
 *     modifyState = it, // mainViewModel.modifyState not null and provide an action
 *     onFinished = { mainViewModel.taskModifyFinished() } // set mainViewModel.modifyState to null
 *   )
 * }
 * ```
 *
 * **Critical Warning:** If [TaskModifyLayout] not in a default false method can brake `Preview`
 * method, unless define viewModel at the function which called this method.
 *
 * @param modifyState The state of the task modify, which can be [TaskModifyState.AddTask]
 *   or [TaskModifyState.EditTask] to control execute add or edit action.
 * @param onFinished A callback function to be invoked when the task modify is finished, but will
 *   not provide canceled or confirmed info.
 * @param modifier The modifier to be applied to the layout.
 * @param viewModel The [TaskModifyViewModel] instance
 */
@Composable
fun TaskModifyLayout(
    view: View,
    modifyState: TaskModifyState,
    onFinished: (taskId: Long?) -> Unit,
    requestReminder: (taskId: Long) -> Unit,
    feedback: EffectFeedback,
    modifier: Modifier = Modifier,
    viewModel: TaskModifyViewModel = viewModelFactory()
) {
    val mediaSettings = if (LocalInspectionMode.current) {
        MediaSettings()
    } else {
        SettingsAssembly.get(view.context).settings.state.collectAsState().value.media
    }
    val taskModify by viewModel.taskModify.collectAsState()
    val isProcessing = rememberSaveable { mutableStateOf(false) }
    val isConfirm = rememberSaveable { mutableStateOf(false) }

    // The listener is to process task modify start and finished actions
    LaunchedEffect(taskModify.state, modifyState) {
        if (taskModify.state == TaskModify.State.None) {
            if (isProcessing.value && !isConfirm.value) {
                onFinished(null)
                isProcessing.value = false
            } else {
                when (modifyState) {
                    is TaskModifyState.AddTask -> viewModel.newTask(view)
                    is TaskModifyState.EditTask -> viewModel.editTask(modifyState.taskId, view)
                }
                isProcessing.value = true
            }
        }
    }

    // Loading dialog
    if (taskModify.state == TaskModify.State.Loading) {
        val loadingPercentage by viewModel.loadingPercentage.collectAsState()
        val delayed = rememberSaveable { mutableStateOf(false) }
        LaunchedEffect(delayed) {
            delay(100.milliseconds) // only show dialog if process need to take long time
            delayed.value = true
        }
        if (delayed.value) ProcessingDialog(loadingPercentage = loadingPercentage)
    }

    // Modify Dialog
    if (taskModify.state == TaskModify.State.Modify) {
        with(TaskModifyScopeInstance) {
            if (viewModel.showTaskDialog.collectAsState().value) {
                TaskModifyForTaskUI(
                    onConfirm = {
                        isConfirm.value = true
                        viewModel.confirmModify(requestReminder) { onFinished(it) }
                    },
                    viewModel = viewModel,
                    modifier = modifier,
                )
            } else {
                TaskModifyForDetailUI(
                    mediaSettings = mediaSettings,
                    viewModel = viewModel,
                    feedback = feedback,
                    modifier = modifier,
                )
            }
        }
    }
}

@Composable
private fun viewModelFactory(): TaskModifyViewModel {
    val taskRepository = TaskRepository.provider(MainActivity.taskDatabase)
    val storageManager = StorageManager.provider()
    return viewModel { TaskModifyViewModel(taskRepository, storageManager) }
}

@Preview
@Composable
private fun Preview() {
    val view = LocalView.current
    val vmFake = viewModel {
        TaskModifyViewModel(TaskRepositoryFake(), StorageManagerFake()).apply {
            newTask(view)
        }
    }
    Box(modifier = Modifier.fillMaxSize()) {
        TaskModifyLayout(
            view = view,
            modifyState = TaskModifyState.AddTask,
            onFinished = {},
            requestReminder = {},
            feedback = AndroidEffectFeedback(view),
            viewModel = vmFake
        )
    }
}
