package com.sqz.checklist.presentation.task.modify.dialog.detail

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.sqz.checklist.presentation.task.modify.TaskModifyScope
import com.sqz.checklist.ui.common.dialog.AdaptiveDialogSurface

/** This method expected to be called only within this package and its sub-packages. **/
@Suppress("UnusedReceiverParameter")
@Composable
internal fun TaskModifyScope.DetailModifyDialogScaffold(
    onDismissRequest: () -> Unit,
    onDialogBackgroundClick: () -> Unit,
    isSmallScreenSize: Boolean,
    isModified: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable (ColumnScope.() -> Unit),
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnClickOutside = !isModified,
        ),
    ) {
        AdaptiveDialogSurface(
            isFullScreen = isSmallScreenSize,
            modifier = modifier,
            onBackgroundTap = onDialogBackgroundClick,
            content = content,
        )
    }
}
