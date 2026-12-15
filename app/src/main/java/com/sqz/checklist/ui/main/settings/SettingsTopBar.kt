package com.sqz.checklist.ui.main.settings

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.lerp
import com.sqz.checklist.R
import com.sqz.checklist.ui.common.TextTooltipBox
import com.sqz.checklist.ui.common.unit.isLandscape
import com.sqz.checklist.ui.common.unit.isUltraShortWindow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SettingsTopBar(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val topBarContainerColor = isLandscape().let {
        if (it) return@let lerp(
            start = MaterialTheme.colorScheme.secondaryContainer,
            stop = MaterialTheme.colorScheme.surfaceContainerHigh,
            fraction = 0.5f
        )
        return@let MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val topBarColors = TopAppBarDefaults.topAppBarColors(
        containerColor = topBarContainerColor,
        titleContentColor = MaterialTheme.colorScheme.secondary,
        scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
    )
    TopAppBar(
        title = {
            Text(
                text = stringResource(R.string.settings),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        expandedHeight = if (isUltraShortWindow()) 48.dp else TopAppBarDefaults.TopAppBarExpandedHeight,
        modifier = modifier.shadow(
            elevation = 1.dp,
            ambientColor = MaterialTheme.colorScheme.primaryContainer
        ),
        colors = topBarColors,
        navigationIcon = {
            TextTooltipBox(
                text = stringResource(R.string.back),
                extraPadding = PaddingValues(top = 16.dp),
                positioning = TooltipAnchorPosition.Below
            ) {
                IconButton(onClick = {
                    onBack()
                }) {
                    Icon(
                        painter = painterResource(R.drawable.back),
                        contentDescription = stringResource(R.string.back)
                    )
                }
            }
        }
    )
}
