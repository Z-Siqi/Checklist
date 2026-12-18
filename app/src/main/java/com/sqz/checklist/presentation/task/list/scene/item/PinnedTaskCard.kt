package com.sqz.checklist.presentation.task.list.scene.item

import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.dp
import com.sqz.checklist.R
import com.sqz.checklist.presentation.task.list.TaskListScope
import com.sqz.checklist.presentation.task.list.scene.TaskCardScaffold
import com.sqz.checklist.ui.common.TextTooltipBox
import sqz.checklist.common.EffectFeedback
import sqz.checklist.task.api.list.TaskList
import sqz.checklist.task.api.list.model.TaskItemModel

/** This method expected to be called only within this package and its sub-packages. **/
@Composable
internal fun TaskListScope.PinnedTaskCard(
    task: TaskItemModel,
    taskCardDefaultState: TaskCardDefaultState,
    backgroundShape: TaskCardScaffold.BgShape,
    feedback: EffectFeedback,
    modifier: Modifier,
) {
    val taskViewData = task.taskViewData
    val borderColor = lerp(
        start = MaterialTheme.colorScheme.primaryFixedDim,
        stop = MaterialTheme.colorScheme.outline,
        fraction = 0.5f
    )
    val backgroundColor = lerp(
        start = MaterialTheme.colorScheme.inversePrimary,
        stop = MaterialTheme.colorScheme.surfaceContainerLow,
        fraction = 0.95f
    )
    val titleState = TaskCardScaffold.TitleState(
        text = taskViewData.task.description,
        onOverflowedClick = {
            task.onInfoRequest(TaskList.ListType.Pinned)
        },
        onLongClick = {
            task.onInfoRequest(TaskList.ListType.Pinned)
            feedback.onTapEffect()
        },
    ) {
        PinButton(
            onClick = task::onPinRequest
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
        backgroundColor = backgroundColor,
        backgroundBorder = BorderStroke((1.168).dp, borderColor),
        backgroundShape = backgroundShape,
        modifier = modifier,
    )
}

@Composable
private fun PinButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) = TextTooltipBox(R.string.pin, modifier = modifier) {
    IconButton(
        modifier = Modifier
            .rotate(40f)
            .semantics {
                toggleableState = ToggleableState.On
            },
        onClick = {
            onClick()
        }
    ) {
        Icon(
            painter = painterResource(R.drawable.pinned),
            contentDescription = stringResource(R.string.pin)
        )
    }
}
