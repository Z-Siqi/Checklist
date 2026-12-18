package com.sqz.checklist.presentation.task.info.type

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.sqz.checklist.presentation.task.info.TaskInfoScope
import com.sqz.checklist.ui.common.dialog.AdaptiveDialogSurface

/** This method expected to be called only within this package and its sub-packages. **/
@Suppress("UnusedReceiverParameter")
@Composable
internal fun TaskInfoScope.InfoDialogScaffold(
    onDismissRequest: () -> Unit,
    isSmallScreenSize: Boolean,
    modifier: Modifier = Modifier,
    onDialogBackgroundClick: () -> Unit = {},
    content: @Composable (ColumnScope.() -> Unit),
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        AdaptiveDialogSurface(
            isFullScreen = isSmallScreenSize,
            modifier = modifier,
            onBackgroundTap = onDialogBackgroundClick,
            content = content,
        )
    }
}
