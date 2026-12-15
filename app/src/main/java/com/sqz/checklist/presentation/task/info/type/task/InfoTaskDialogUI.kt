package com.sqz.checklist.presentation.task.info.type.task

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sqz.checklist.R
import com.sqz.checklist.presentation.task.info.type.InfoDialogScaffold
import com.sqz.checklist.ui.common.AdaptiveTieredFlowLayout
import com.sqz.checklist.ui.common.TextTooltipBox
import com.sqz.checklist.ui.common.TieredFlowAlignment
import com.sqz.checklist.ui.common.unit.isSmallScreenSizeForDialog
import com.sqz.checklist.ui.common.unit.isUltraCompactWidth
import com.sqz.checklist.ui.common.unit.isUltraShortWindow
import com.sqz.checklist.ui.common.unit.pxToDp
import com.sqz.checklist.ui.common.unit.pxToDpInt
import com.sqz.checklist.ui.common.verticalColumnScrollbar

/** Read-Only Info Task Dialog **/
@Composable
fun InfoTaskDialogUI(
    description: String,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isSmallScreenSize = isSmallScreenSizeForDialog()
    InfoTaskDialog(
        description = description,
        onDismissRequest = onDismissRequest,
        isSmallScreenSize = isSmallScreenSize,
        modifier = modifier
    )
}

/** Info Task Dialog With Detail Button **/
@Composable
fun InfoTaskDialogUI(
    enableDetailButton: Boolean,
    onDetailClick: () -> Unit,
    description: String,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isSmallScreenSize = isSmallScreenSizeForDialog()
    val contentButton: @Composable (() -> Unit) = {
        DetailButton(isSmallScreenSize, onDetailClick)
    }
    InfoTaskDialog(
        description = description,
        onDismissRequest = onDismissRequest,
        isSmallScreenSize = isSmallScreenSize,
        modifier = modifier,
        contentButton = if (enableDetailButton) contentButton else null
    )
}

/** Info Task Dialog With Pin Changeable **/
@Composable
fun InfoTaskDialogUI(
    pinned: Boolean,
    onPinChange: (Boolean) -> Unit,
    description: String,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isSmallScreenSize = isSmallScreenSizeForDialog()
    InfoTaskDialogWithPin(
        pinned = pinned,
        onPinChange = onPinChange,
        description = description,
        onDismissRequest = onDismissRequest,
        isSmallScreenSize = isSmallScreenSize,
        modifier = modifier,
    )
}

/** Info Task Dialog With Pin Changeable and Detail Button **/
@Composable
fun InfoTaskDialogUI(
    enableDetailButton: Boolean,
    onDetailClick: () -> Unit,
    pinned: Boolean,
    onPinChange: (Boolean) -> Unit,
    description: String,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isSmallScreenSize = isSmallScreenSizeForDialog()
    val contentButton: @Composable (() -> Unit) = {
        DetailButton(isSmallScreenSize, onDetailClick)
    }
    InfoTaskDialogWithPin(
        pinned = pinned,
        onPinChange = onPinChange,
        description = description,
        onDismissRequest = onDismissRequest,
        isSmallScreenSize = isSmallScreenSize,
        modifier = modifier,
        contentButton = if (enableDetailButton) contentButton else null
    )
}

@Composable
private fun DetailButton(isSmallScreenSize: Boolean, onClick: () -> Unit) {
    val detailText = stringResource(R.string.detail)
    TextTooltipBox(text = detailText) {
        OutlinedButton(
            onClick = onClick,
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.outlinedButtonColors()
        ) {
            Icon(
                painter = painterResource(R.drawable.attach),
                contentDescription = if (isSmallScreenSize) detailText else null,
                modifier = Modifier.size(20.dp)
            )
            if (!isSmallScreenSize) {
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = detailText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun InfoTaskDialogWithPin(
    pinned: Boolean,
    onPinChange: (Boolean) -> Unit,
    description: String,
    onDismissRequest: () -> Unit,
    isSmallScreenSize: Boolean,
    modifier: Modifier = Modifier,
    contentButton: @Composable (() -> Unit)? = null,
) = InfoTaskDialog(
    description = description,
    onDismissRequest = onDismissRequest,
    isSmallScreenSize = isSmallScreenSize,
    modifier = modifier,
    titleButton = {
        val windowWidthDp = LocalWindowInfo.current.containerSize.width.pxToDpInt()
        val fontScale = LocalDensity.current.fontScale
        val compactPinButton = isSmallScreenSize || windowWidthDp < 360 || fontScale >= 1.4f
        TextTooltipBox(textRid = R.string.create_as_pin) {
            ToggleButton(
                checked = pinned,
                onCheckedChange = { onPinChange(!pinned) },
                enabled = true,
            ) {
                val iconInt = pinned.let {
                    if (it) R.drawable.pinned else R.drawable.pin
                }
                val rotateModifier = Modifier.let {
                    if (pinned) it else it.rotate(40f)
                }
                Icon(
                    painter = painterResource(iconInt),
                    contentDescription = if (compactPinButton) {
                        stringResource(R.string.create_as_pin)
                    } else null,
                    modifier = rotateModifier
                )
                if (!compactPinButton) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.pin_task),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    },
    contentButton = contentButton,
)

@Composable
private fun InfoTaskDialog(
    description: String,
    onDismissRequest: () -> Unit,
    isSmallScreenSize: Boolean,
    modifier: Modifier,
    titleButton: @Composable (() -> Unit) = {},
    contentButton: @Composable (() -> Unit)? = null,
) {
    val requestClearFocus = remember { mutableStateOf(false) }
    val windowSize = LocalWindowInfo.current.containerSize
    InfoDialogScaffold(
        onDismissRequest = onDismissRequest,
        onDialogBackgroundClick = { requestClearFocus.value = true },
        isSmallScreenSize = isSmallScreenSize,
        modifier = modifier
    ) {
        AdaptiveTieredFlowLayout(
            mergeWhenPossible = true,
            sectionGap = 3.dp,
            topContent = {
                ThisDialogTitle(
                    title = stringResource(R.string.task_info),
                )
            },
            bottomContent = titleButton,
        )
        Spacer(modifier = Modifier.height(if (isSmallScreenSize) 8.dp else 20.dp))
        SelectionContainer {
            val focus = LocalFocusManager.current
            if (requestClearFocus.value) {
                focus.clearFocus()
                requestClearFocus.value = false
            }
            TaskTextCard(
                text = description,
                windowSize = windowSize,
            )
        }
        Spacer(modifier = Modifier.height(if (isSmallScreenSize) 10.dp else 24.dp))
        AdaptiveTieredFlowLayout(
            mergeWhenPossible = true,
            topAlignment = TieredFlowAlignment.Start,
            bottomAlignment = TieredFlowAlignment.End,
            sectionGap = 3.dp,
            topContent = { contentButton?.invoke() ?: Spacer(modifier = Modifier.size(1.dp)) },
            bottomContent = {
                TextButton(
                    onClick = { onDismissRequest() }
                ) {
                    Text(
                        text = stringResource(R.string.cancel),
                        maxLines = 1,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun ThisDialogTitle(title: String) {
    val baseStyle = if (isUltraCompactWidth() || isUltraShortWindow()) {
        MaterialTheme.typography.titleMedium
    } else {
        MaterialTheme.typography.headlineSmall
    }
    val titleStyle = baseStyle.copy(fontWeight = FontWeight.Bold)
    Text(
        text = title,
        style = titleStyle,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun TaskTextCard(text: String, windowSize: IntSize) {
    val textStyle = MaterialTheme.typography.bodyLarge.copy(
        fontSize = 19.sp
    )
    val fontSizeDp = with(LocalDensity.current) {
        ((textStyle.fontSize).toPx() * 1.5f).toDp()
    }
    val screenHeightDp = windowSize.height.pxToDp()
    val rawMaxHeight: Dp = when {
        screenHeightDp >= 700.dp -> (screenHeightDp / 3.2f)
        screenHeightDp < (windowSize.width.pxToDp() / 1.2f) -> (screenHeightDp / 2.6f)
        else -> (screenHeightDp / 3.0f)
    }
    val maxHeight = if (screenHeightDp < 300.dp) {
        maxOf(rawMaxHeight, 64.dp)
    } else {
        maxOf(rawMaxHeight, 140.dp)
    }
    val minHeight = minOf(fontSizeDp * 2.2f, maxHeight)
    val scrollState = rememberScrollState()
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = minHeight, max = maxHeight)
            .verticalColumnScrollbar(
                scrollState = scrollState, endPadding = 0f, scrollBarCornerRadius = 12f,
                scrollBarTrackColor = MaterialTheme.colorScheme.outlineVariant,
                scrollBarColor = MaterialTheme.colorScheme.outline,
                showScrollBar = scrollState.canScrollBackward || scrollState.canScrollForward
            )
            .verticalScroll(scrollState),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
        )
    ) {
        Text(
            text = text,
            style = textStyle,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(10.dp),
        )
    }
}
