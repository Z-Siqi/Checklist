package com.sqz.checklist.ui.common.dialog

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun DialogTextButton(
    @StringRes textId: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    colors: ButtonColors = ButtonDefaults.textButtonColors(),
    compact: Boolean = false,
) {
    TextButton(
        onClick = onClick,
        colors = colors,
        contentPadding = if (compact) {
            PaddingValues(horizontal = 8.dp, vertical = 4.dp)
        } else {
            ButtonDefaults.TextButtonContentPadding
        },
    ) {
        Text(
            text = stringResource(textId),
            modifier = modifier,
            maxLines = 1,
            autoSize = if (compact) {
                TextAutoSize.StepBased(minFontSize = 11.sp, maxFontSize = 14.sp)
            } else {
                null
            },
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
internal fun StepperIconButton(
    symbol: String,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FilledTonalIconButton(
        onClick = onClick,
        modifier = modifier.semantics {
            this.contentDescription = contentDescription
        },
    ) {
        Text(
            text = symbol,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.clearAndSetSemantics {},
        )
    }
}
