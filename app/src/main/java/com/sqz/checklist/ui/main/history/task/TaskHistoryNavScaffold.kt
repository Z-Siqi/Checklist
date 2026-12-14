package com.sqz.checklist.ui.main.history.task

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailDefaults
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.sqz.checklist.R
import com.sqz.checklist.ui.common.ContentScaffold
import com.sqz.checklist.ui.common.unit.isLandscape
import com.sqz.checklist.ui.common.unit.rightSideWindowInsets

@Composable
fun TaskHistoryNavScaffold(
    topBar: @Composable (() -> Unit),
    selected: Boolean,
    deleteClick: () -> Unit,
    redoClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ((paddingValues: PaddingValues) -> Unit)
) {
    val isLandscape = isLandscape()
    ContentScaffold(
        modifier = modifier,
        topBar = topBar,
        bottomBar = {
            if (!isLandscape) NavBar(
                selected = selected,
                deleteClick = deleteClick,
                redoClick = redoClick,
            )
        },
        navigationRail = {
            if (isLandscape) NavRailBar(
                selected = selected,
                deleteClick = deleteClick,
                redoClick = redoClick,
            )
        },
        contentWindowInsets = ScaffoldDefaults.contentWindowInsets.only(
            WindowInsetsSides.Vertical + WindowInsetsSides.Start
        ).exclude(WindowInsets.navigationBars),
        content = content
    )
}

@Composable
private fun NavBar(
    selected: Boolean,
    deleteClick: () -> Unit,
    redoClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    NavigationBar(
        modifier = modifier,
    ) {
        Spacer(modifier = modifier.weight(0.5f))
        val deleteText = stringResource(R.string.delete)
        NavigationBarItem(
            icon = { Icon(imageVector = Icons.Filled.Delete, contentDescription = deleteText) },
            label = { Text(text = deleteText) },
            selected = selected,
            onClick = {
                deleteClick()
            }
        )
        val redoText = stringResource(R.string.redo)
        NavigationBarItem(
            icon = { Icon(imageVector = Icons.Filled.Refresh, contentDescription = redoText) },
            label = { Text(text = redoText) },
            selected = selected,
            onClick = {
                redoClick()
            }
        )
        Spacer(modifier = modifier.weight(0.5f))
    }
}

@Composable
private fun NavRailBar(
    selected: Boolean,
    deleteClick: () -> Unit,
    redoClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgColor = MaterialTheme.colorScheme.surfaceContainer
    Row {
        NavigationRail(
            modifier = modifier,
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            contentColor = MaterialTheme.colorScheme.onSurface,
            windowInsets = NavigationRailDefaults.rightSideWindowInsets()
        ) {
            Spacer(modifier = modifier.weight(0.58f))
            val deleteText = stringResource(R.string.delete)
            NavigationRailItem(
                icon = { Icon(imageVector = Icons.Filled.Delete, contentDescription = deleteText) },
                label = { Text(text = deleteText) },
                selected = selected,
                onClick = {
                    deleteClick()
                }
            )
            Spacer(modifier = modifier.weight(0.5f))
            val redoText = stringResource(R.string.redo)
            NavigationRailItem(
                icon = { Icon(imageVector = Icons.Filled.Refresh, contentDescription = redoText) },
                label = { Text(text = redoText) },
                selected = selected,
                onClick = {
                    redoClick()
                }
            )
            Spacer(modifier = modifier.weight(0.5f))
        }
        Spacer(modifier = Modifier.fillMaxHeight() then modifier.background(bgColor))
    }
}
