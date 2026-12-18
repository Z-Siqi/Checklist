package com.sqz.checklist.presentation.history.task.dialog

import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.sqz.checklist.R
import com.sqz.checklist.presentation.history.task.TaskHistoryScope
import com.sqz.checklist.ui.common.dialog.PrimaryDialog

/** This method expected to be called only within this package and its sub-packages. **/
internal enum class WarnType {
    DeleteAll, RedoAll
}

/** This method expected to be called only within this package and its sub-packages. **/
@Suppress("UnusedReceiverParameter")
@Composable
internal fun TaskHistoryScope.DoAllWarnDialogUI(
    warnType: WarnType,
    onDismissRequest: () -> Unit,
    onConfirmRequest: () -> Unit,
) {
    val description = when (warnType) {
        WarnType.DeleteAll -> stringResource(R.string.delete_all_history)
        WarnType.RedoAll -> stringResource(R.string.redo_all_history)
    }
    DoAllWarnDialogScaffold(
        description = description,
        onDismissRequest = { onDismissRequest() },
        onConfirmRequest = { onConfirmRequest() },
    )
}

@Composable
private fun DoAllWarnDialogScaffold(
    description: String,
    onDismissRequest: () -> Unit,
    onConfirmRequest: () -> Unit,
) {
    PrimaryDialog(
        onDismissRequest = onDismissRequest,
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text(
                    text = stringResource(R.string.cancel),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        },
        actionButton = {
            TextButton(onClick = onConfirmRequest) {
                Text(
                    text = stringResource(R.string.confirm),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        },
        icon = {
            Icon(
                painter = painterResource(R.drawable.warning),
                contentDescription = stringResource(R.string.warning)
            )
        },
        title = {
            Text(
                text = stringResource(R.string.warning),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        },
        content = { Text(text = description) },
    )
}
