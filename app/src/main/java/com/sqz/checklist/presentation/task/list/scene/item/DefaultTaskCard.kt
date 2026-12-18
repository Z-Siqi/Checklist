package com.sqz.checklist.presentation.task.list.scene.item

import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import com.sqz.checklist.R
import com.sqz.checklist.presentation.task.list.TaskListScope
import com.sqz.checklist.presentation.task.list.scene.TaskCardScaffold
import com.sqz.checklist.ui.common.TextTooltipBox
import sqz.checklist.common.EffectFeedback
import sqz.checklist.task.api.list.TaskList
import sqz.checklist.task.api.list.model.TaskItemModel

/** This method expected to be called only within this package and its sub-packages. **/
@Composable
internal fun TaskListScope.DefaultTaskCard(
    task: TaskItemModel,
    taskCardDefaultState: TaskCardDefaultState,
    feedback: EffectFeedback,
    modifier: Modifier,
) {
    val taskViewData = task.taskViewData
    val titleState = TaskCardScaffold.TitleState(
        text = taskViewData.task.description,
        onOverflowedClick = {
            task.onInfoRequest(TaskList.ListType.Primary)
        },
        onLongClick = {
            task.onInfoRequest(TaskList.ListType.Primary)
            feedback.onTapEffect()
        },
    ) {
        PinButton(
            onClick = task::onPinRequest,
            isPinned = task.taskViewData.task.isPin,
        )
    }
    val subTitleState = TaskCardScaffold.SubTitleState(
        text = taskCardDefaultState.createDateText,
        kind = TaskCardScaffold.SubTitleKind.CreateDate,
        subTitleEndRowButtons = taskCardDefaultState.subTitleEndRowButtons
    )
    TaskCardScaffold(
        titleState = titleState,
        subTitleState = subTitleState,
        backgroundColor = MaterialTheme.colorScheme.surfaceContainer,
        backgroundBorder = CardDefaults.outlinedCardBorder(),
        backgroundShape = TaskCardScaffold.BgShape.Whole,
        modifier = modifier,
    )
}

@Composable
private fun PinButton(
    onClick: () -> Unit,
    isPinned: Boolean,
    modifier: Modifier = Modifier,
) = TextTooltipBox(R.string.pin, modifier = modifier) {
    IconButton(
        modifier = Modifier
            .rotate(40f)
            .semantics {
                toggleableState = if (isPinned) ToggleableState.On else ToggleableState.Off
            },
        onClick = {
            onClick()
        }
    ) {
        val iconId = if (isPinned) R.drawable.pinned else R.drawable.pin
        Icon(
            painter = painterResource(iconId),
            contentDescription = stringResource(R.string.pin)
        )
    }
}
