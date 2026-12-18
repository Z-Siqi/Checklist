package com.sqz.checklist.presentation.task.list.scene

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.byValue
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.insert
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.ShapeDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sqz.checklist.R
import com.sqz.checklist.presentation.task.list.TaskListScope
import com.sqz.checklist.ui.common.unit.isUltraCompactWidth
import com.sqz.checklist.ui.common.unit.isUltraShortWindow

/** This method expected to be called only within this package and its sub-packages. **/
@Suppress("UnusedReceiverParameter")
@Composable
internal fun TaskListScope.TaskSearchBar(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val textFieldState = rememberTextFieldState(initialText = searchQuery)
    val searchLabel = stringResource(id = R.string.search)
    val isUltraCompact = isUltraCompactWidth() || isUltraShortWindow()
    val minHeight = if (isUltraCompact) 40.dp else 50.dp
    val searchFontSize = if (isUltraCompact) 18.sp else 24.sp
    OutlinedCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = if (isUltraCompact) 8.dp else 18.dp,
                end = if (isUltraCompact) 8.dp else 18.dp,
                top = if (isUltraCompact) 6.dp else 12.dp,
            )
            .heightIn(min = minHeight),
        shape = ShapeDefaults.ExtraLarge
    ) {
        Row(Modifier.heightIn(min = minHeight), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                modifier = Modifier.padding(start = 10.dp),
                imageVector = Icons.Filled.Search,
                contentDescription = null,
                tint = if (textFieldState.text.isEmpty()) {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
            BasicTextField(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = 9.dp,
                        end = 9.dp,
                        top = if (isUltraCompact) 6.dp else 10.dp,
                        bottom = if (isUltraCompact) 6.dp else 8.dp,
                    )
                    .horizontalScroll(rememberScrollState())
                    .semantics { contentDescription = searchLabel },
                state = textFieldState,
                inputTransformation = InputTransformation.byValue { _, new ->
                    onSearchQueryChange(new.toString())
                    new
                },
                lineLimits = TextFieldLineLimits.SingleLine,
                textStyle = TextStyle(
                    fontSize = searchFontSize,
                    textAlign = TextAlign.Start,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                decorator = { innerTextField ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (textFieldState.text.isEmpty()) {
                            Text(
                                text = searchLabel,
                                fontSize = searchFontSize,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.52f),
                            )
                        }
                        innerTextField()
                    }
                }
            )
        }
    }
    LaunchedEffect(Unit) {
        if (searchQuery != textFieldState.text) {
            textFieldState.clearText()
            textFieldState.edit { insert(0, searchQuery) }
        }
    }
}
