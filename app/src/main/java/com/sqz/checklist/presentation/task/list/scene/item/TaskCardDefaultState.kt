package com.sqz.checklist.presentation.task.list.scene.item

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sqz.checklist.R
import com.sqz.checklist.presentation.task.list.TaskListScope
import com.sqz.checklist.ui.common.TextTooltipBox
import com.sqz.checklist.ui.common.unit.formatTaskCreateDateText
import com.sqz.checklist.ui.common.unit.formatTaskReminderTimeText
import com.sqz.checklist.ui.common.unit.isUltraCompactWidth
import sqz.checklist.task.api.list.model.TaskItemModel

/** This method expected to be called only within this package and its sub-packages. **/
@Suppress("UnusedReceiverParameter")
@SuppressLint("ComposableNaming")
@Composable
internal fun TaskListScope.TaskCardDefaultState(task: TaskItemModel): TaskCardDefaultState {
    val taskViewData = task.taskViewData
    val reminderTimeText = formatTaskReminderTimeText(taskViewData.reminderTime)
    val reminderTimeDescription = reminderTimeText?.let {
        stringResource(
            R.string.task_reminded_time, reminderTimeText
        )
    }
    return TaskCardDefaultState(
        createDateText = formatTaskCreateDateText(task.taskViewData.task.createDate),
        reminderTimeText = reminderTimeDescription ?: "N/A"
    ) {
        val isUltraCompact = isUltraCompactWidth()
        DefaultButtonsRow(
            isDetailExist = taskViewData.isDetailExist,
            reminderTooltip = reminderTimeText,
            isReminderSet = !taskViewData.isReminded && taskViewData.reminderTime != null,
            onDetailClick = task::onDetailRequest,
            onReminderClick = task::onReminderRequest,
            onEditClick = task::onEditRequest,
            isUltraCompact = isUltraCompact,
        )
        if (!isUltraCompact) {
            Spacer(modifier = Modifier.padding(end = 15.dp))
        }
    }
}

@Composable
private fun DefaultButtonsRow(
    isDetailExist: Boolean,
    reminderTooltip: String?,
    isReminderSet: Boolean,
    onDetailClick: () -> Unit,
    onReminderClick: () -> Unit,
    onEditClick: () -> Unit,
    isUltraCompact: Boolean,
    modifier: Modifier = Modifier,
) = BoxWithConstraints(modifier = modifier, contentAlignment = Alignment.BottomStart) {
    val buttonSize = if (isUltraCompact) 26.dp else 32.dp
    val iconModifier = if (isUltraCompact) Modifier.size(18.dp) else Modifier
    val minRowWidth = if (isUltraCompact) 86.dp else 96.dp
    val buttonsArea = androidx.compose.ui.unit.min(maxWidth * 0.38f, 200.dp)
    Row(
        modifier = Modifier
            .widthIn(min = minRowWidth)
            .width(buttonsArea),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isDetailExist) TextTooltipBox(textRid = R.string.detail) {
            IconButton(modifier = Modifier.requiredSize(buttonSize), onClick = {
                onDetailClick()
            }) {
                Icon(
                    modifier = iconModifier.rotate(-5f),
                    painter = painterResource(id = R.drawable.attach),
                    contentDescription = stringResource(R.string.detail)
                )
            }
        } else Spacer(
            modifier = Modifier.requiredSize(buttonSize)
        )
        Spacer(modifier = Modifier.weight(1f))
        val timerText = reminderTooltip ?: stringResource(R.string.reminder)
        TextTooltipBox(text = timerText) {
            IconButton(modifier = Modifier.requiredSize(buttonSize), onClick = {
                onReminderClick()
            }) {
                val timerIcon =
                    if (isReminderSet) R.drawable.timer_on else R.drawable.timer
                Icon(
                    modifier = iconModifier,
                    painter = painterResource(id = timerIcon),
                    contentDescription = timerText
                )
            }
        }
        Spacer(modifier = Modifier.weight(1f))
        TextTooltipBox(textRid = R.string.edit) {
            IconButton(modifier = Modifier.requiredSize(buttonSize), onClick = {
                onEditClick()
            }) {
                Icon(
                    modifier = iconModifier,
                    painter = painterResource(id = R.drawable.edit),
                    contentDescription = stringResource(R.string.edit)
                )
            }
        }
    }
}
