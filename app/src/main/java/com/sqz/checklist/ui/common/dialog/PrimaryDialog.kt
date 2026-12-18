package com.sqz.checklist.ui.common.dialog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.sqz.checklist.ui.common.unit.isSmallScreenSizeForDialog
import com.sqz.checklist.ui.common.unit.isUltraCompactWidth
import com.sqz.checklist.ui.common.unit.isUltraShortWindow
import com.sqz.checklist.ui.common.verticalColumnScrollbar

/**
 * A primary dialog composable that adapts its layout based on the available space and font scale.
 *
 * On standard and large screens, it displays a width-bounded [AlertDialog].
 * On compact windows or large accessibility font scales, it switches to a full-screen
 * [BasicAlertDialog] to reclaim dialog margin chrome and maximize usable area.
 *
 * @see AlertDialog
 */
@Composable
fun PrimaryDialog(
    onDismissRequest: () -> Unit,
    actionButton: @Composable RowScope.() -> Unit,
    modifier: Modifier = Modifier,
    dismissButton: @Composable (() -> Unit)? = null,
    icon: @Composable (() -> Unit)? = null,
    title: @Composable (() -> Unit)? = null,
    content: @Composable (() -> Unit)? = null,
    shape: Shape = AlertDialogDefaults.shape,
    containerColor: Color = AlertDialogDefaults.containerColor,
    iconContentColor: Color = AlertDialogDefaults.iconContentColor,
    titleContentColor: Color = AlertDialogDefaults.titleContentColor,
    textContentColor: Color = AlertDialogDefaults.textContentColor,
    tonalElevation: Dp = AlertDialogDefaults.TonalElevation,
    contentScrollModifier: Modifier = Modifier.let {
        val scrollState = rememberScrollState()
        it.verticalColumnScrollbar(
            scrollState = scrollState, endPadding = 0f, scrollBarCornerRadius = 12f,
            scrollBarTrackColor = MaterialTheme.colorScheme.outlineVariant,
            scrollBarColor = MaterialTheme.colorScheme.outline,
            showScrollBar = scrollState.canScrollBackward || scrollState.canScrollForward
        ) then it.verticalScroll(scrollState)
    },
    properties: DialogProperties = DialogProperties(),
) {
    val isSmallScreenSize: Boolean = isSmallScreenSizeForDialog()
    val isUltraCompact: Boolean = isUltraCompactWidth() || isUltraShortWindow()
    if (isSmallScreenSize) {
        BasicAlertDialog(
            onDismissRequest = onDismissRequest,
            modifier = Modifier
                .fillMaxSize()
                .background(color = containerColor, shape = RectangleShape),
            properties = DialogProperties(
                dismissOnBackPress = properties.dismissOnBackPress,
                dismissOnClickOutside = properties.dismissOnClickOutside,
                usePlatformDefaultWidth = false,
            ),
            content = {
                Column(
                    modifier = modifier
                        .fillMaxSize()
                        .safeDrawingPadding()
                        .padding(
                            horizontal = if (isUltraCompact) 10.dp else 16.dp,
                            vertical = if (isUltraCompact) 8.dp else 16.dp,
                        ),
                    verticalArrangement = Arrangement.Bottom,
                    horizontalAlignment = Alignment.Start
                ) {
                    if (icon != null || title != null) Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = if (isUltraCompact) 6.dp else 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (icon != null) icon()
                        if (title != null) Box(modifier = Modifier.weight(1f)) { title() }
                    }
                    if (content != null) Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f) then contentScrollModifier
                    ) { content() }
                    if (dismissButton != null) {
                        FlowRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = if (isUltraCompact) 6.dp else 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            itemVerticalAlignment = Alignment.CenterVertically,
                        ) {
                            dismissButton()
                            Row(
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically,
                                content = actionButton,
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = if (isUltraCompact) 6.dp else 12.dp),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically,
                            content = actionButton,
                        )
                    }
                }
            }
        )
    } else {
        val floatingModifier = if (!properties.usePlatformDefaultWidth) {
            Modifier.widthIn(max = 560.dp) then modifier
        } else {
            modifier
        }
        AlertDialog(
            onDismissRequest = onDismissRequest,
            confirmButton = {
                Row(horizontalArrangement = Arrangement.End, content = actionButton)
            },
            modifier = floatingModifier,
            dismissButton = dismissButton,
            icon = icon,
            title = title,
            text = if (content != null) {
                {
                    Column(
                        modifier = contentScrollModifier.heightIn(min = 48.dp)
                    ) {
                        content()
                    }
                }
            } else null,
            shape = shape,
            containerColor = containerColor,
            iconContentColor = iconContentColor,
            titleContentColor = titleContentColor,
            textContentColor = textContentColor,
            tonalElevation = tonalElevation,
            properties = properties
        )
    }
}
