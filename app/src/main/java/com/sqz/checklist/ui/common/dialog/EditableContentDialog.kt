package com.sqz.checklist.ui.common.dialog
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.ShapeDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.sqz.checklist.R
import com.sqz.checklist.ui.common.AdaptiveTieredFlowLayout
import com.sqz.checklist.ui.common.TieredFlowAlignment
import com.sqz.checklist.ui.common.unit.isSmallScreenSizeForDialog
import com.sqz.checklist.ui.common.unit.isUltraCompactWidth
import com.sqz.checklist.ui.common.unit.isUltraShortWindow
import com.sqz.checklist.ui.common.unit.pxToDpInt
import com.sqz.checklist.ui.common.verticalColumnScrollbar
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun EditableContentDialog(
    onDismissRequest: () -> Unit,
    confirm: () -> Unit,
    title: String,
    confirmText: String,
    state: TextFieldState,
    modifier: Modifier = Modifier,
    contentProperties: EditableContentDialog = EditableContentDialog(),
    singleLine: Boolean = false,
    lineLimits: TextFieldLineLimits = if (singleLine) TextFieldLineLimits.SingleLine else TextFieldLineLimits.MultiLine(),
    doneImeAction: Boolean = singleLine,
    numberOnly: Boolean = false,
    disableConform: Boolean = false,
    onDisableConformClick: () -> Unit = {},
    onDismissClick: () -> Unit = onDismissRequest,
) {
    var defData: String? by rememberSaveable { mutableStateOf(null) }
    if (defData == null) LaunchedEffect(Unit) {
        delay(200.milliseconds)
        defData = state.text.toString()
    }
    var clearFocus by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    fun releaseFocusAndDismiss(isClick: Boolean = false) = coroutineScope.launch {
        clearFocus = true
        delay(80.milliseconds)
        if (isClick) onDismissClick() else onDismissRequest()
    }

    val scrollState = rememberScrollState()
    val containerSize = LocalWindowInfo.current.containerSize
    val screenWidthDp = containerSize.width.pxToDpInt()
    val screenHeightDp = containerSize.height.pxToDpInt()
    val isSmallScreenSize = isSmallScreenSizeForDialog()
    val isUltraCompact = isUltraCompactWidth() || isUltraShortWindow()
    PrimaryDialog(
        modifier = if (isSmallScreenSize) {
            modifier
        } else {
            modifier
                .sizeIn(maxWidth = 520.dp)
                .width((screenWidthDp / 1.1).dp)
        },
        onDismissRequest = { releaseFocusAndDismiss() },
        actionButton = {
            AdaptiveTieredFlowLayout(
                modifier = Modifier.fillMaxWidth(),
                mergeWhenPossible = true,
                topAlignment = TieredFlowAlignment.Start,
                bottomAlignment = TieredFlowAlignment.End,
                topContent = { contentProperties.extraButtonBottom() },
                bottomContent = {
                    TextActionButton(stringResource(R.string.cancel)) {
                        releaseFocusAndDismiss(true)
                    }
                    val colors = ButtonDefaults.textButtonColors().let {
                        if (!disableConform) it else {
                            it.copy(contentColor = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    TextActionButton(confirmText, colors = colors) {
                        if (!disableConform) coroutineScope.launch {
                            clearFocus = true
                            delay(80.milliseconds)
                            confirm()
                        } else onDisableConformClick()
                    }
                },
            )
        },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    fontSize = if (isUltraCompact) 16.sp else 22.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                contentProperties.extraButtonTop()
            }
        },
        content = {
            Column {
                contentProperties.extraContentTop()
                val multiLineHeight = when {
                    screenHeightDp >= 700 -> (screenHeightDp / 5.8).toInt()
                    screenHeightDp < (screenWidthDp / 1.1) -> (screenHeightDp / 3.2).toInt()
                    else -> (screenHeightDp / 5.1).toInt()
                }.coerceAtLeast(if (screenHeightDp < 300) 64 else 100)
                val cardModifier = if (singleLine) {
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = if (isUltraCompact) 6.dp else 12.dp)
                        .heightIn(min = if (isUltraCompact) 48.dp else 64.dp)
                } else {
                    Modifier
                        .fillMaxWidth()
                        .height(multiLineHeight.dp)
                }
                OutlinedCard(
                    modifier = cardModifier,
                    colors = CardDefaults.cardColors(MaterialTheme.colorScheme.surfaceContainer),
                    shape = if (singleLine) ShapeDefaults.Small else CardDefaults.outlinedShape
                ) {
                    val focus = LocalFocusManager.current
                    if (clearFocus) LaunchedEffect(true) {
                        focus.clearFocus()
                        clearFocus = false
                    }
                    val fontSize = if (!singleLine) 19.sp else 23.sp
                    val focusRequester = remember { FocusRequester() }
                    val showScrollBar =
                        scrollState.canScrollBackward || scrollState.canScrollForward
                    val textFieldModifier = if (singleLine) {
                        Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester)
                            .padding(horizontal = 12.dp, vertical = 14.dp)
                            .semantics { contentDescription = title }
                    } else {
                        Modifier
                            .weight(1f)
                            .focusRequester(focusRequester)
                            .fillMaxSize()
                            .padding(8.dp)
                            .verticalColumnScrollbar(
                                scrollState = scrollState, endPadding = 0f,
                                scrollBarCornerRadius = 12f,
                                scrollBarTrackColor = MaterialTheme.colorScheme.outlineVariant,
                                scrollBarColor = MaterialTheme.colorScheme.outline,
                                showScrollBar = showScrollBar
                            )
                            .semantics { contentDescription = title }
                    }
                    BasicTextField(
                        modifier = textFieldModifier,
                        state = state,
                        textStyle = TextStyle(
                            fontSize = fontSize, color = MaterialTheme.colorScheme.onSurface
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            imeAction = if (doneImeAction) {
                                ImeAction.Done
                            } else ImeAction.Default,
                            keyboardType = if (numberOnly) KeyboardType.Number else KeyboardType.Unspecified
                        ),
                        onKeyboardAction = { if (doneImeAction) clearFocus = true },
                        lineLimits = lineLimits,
                        scrollState = scrollState,
                        decorator = { innerTextField ->
                            Box(
                                contentAlignment = if (singleLine) Alignment.CenterStart else Alignment.TopStart
                            ) {
                                innerTextField()
                            }
                        }
                    )
                }
                contentProperties.extraContentBottom()
            }
        },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnClickOutside = state.text.isEmpty() || state.text.toString() == defData
        )
    )
}

@Composable
private fun TextActionButton(
    text: String,
    modifier: Modifier = Modifier,
    colors: ButtonColors = ButtonDefaults.textButtonColors(),
    onClick: () -> Unit
) = TextButton(
    modifier = modifier,
    onClick = {
        onClick()
    },
    colors = colors
) {
    Text(
        text = text,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

data class EditableContentDialog(
    val extraButtonTop: @Composable () -> Unit = {},
    val extraButtonBottom: @Composable () -> Unit = {},
    val extraContentTop: @Composable () -> Unit = {},
    val extraContentBottom: @Composable () -> Unit = {},
)

@Preview
@Composable
private fun EditableContentDialogPreview() {
    val state = rememberTextFieldState()
    EditableContentDialog(
        {}, {}, "TEST", "TEST", state, Modifier, EditableContentDialog(),
        singleLine = false
    )
}
