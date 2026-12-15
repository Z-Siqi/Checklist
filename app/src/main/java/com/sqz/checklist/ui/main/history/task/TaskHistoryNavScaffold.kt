package com.sqz.checklist.ui.main.history.task

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sqz.checklist.R
import com.sqz.checklist.ui.common.ContentScaffold
import com.sqz.checklist.ui.common.unit.isCompactNavigationRail
import com.sqz.checklist.ui.common.unit.isUltraShortWindow
import com.sqz.checklist.ui.common.unit.rightSideWindowInsets
import com.sqz.checklist.ui.common.unit.useNavigationRail

@Composable
fun TaskHistoryNavScaffold(
    topBar: @Composable (() -> Unit),
    selected: Boolean,
    deleteClick: () -> Unit,
    redoClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ((paddingValues: PaddingValues) -> Unit)
) {
    val showNavigationRail = useNavigationRail()
    ContentScaffold(
        modifier = modifier,
        topBar = topBar,
        bottomBar = {
            if (!showNavigationRail) NavBar(
                selected = selected,
                deleteClick = deleteClick,
                redoClick = redoClick,
            )
        },
        navigationRail = {
            if (showNavigationRail) NavRailBar(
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
            modifier = Modifier.clearAndSetSemantics {
                role = Role.Button
                contentDescription = deleteText
            },
            icon = { Icon(imageVector = Icons.Filled.Delete, contentDescription = null) },
            label = { Text(text = deleteText, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            selected = selected,
            onClick = {
                deleteClick()
            }
        )
        val redoText = stringResource(R.string.redo)
        NavigationBarItem(
            modifier = Modifier.clearAndSetSemantics {
                role = Role.Button
                contentDescription = redoText
            },
            icon = { Icon(imageVector = Icons.Filled.Refresh, contentDescription = null) },
            label = { Text(text = redoText, maxLines = 1, overflow = TextOverflow.Ellipsis) },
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
    val isCompactRail = isCompactNavigationRail()
    val showLabels = !isUltraShortWindow()
    val deleteText = stringResource(R.string.delete)
    val redoText = stringResource(R.string.redo)

    if (isCompactRail) {
        Surface(
            modifier = modifier.fillMaxHeight(),
            color = MaterialTheme.colorScheme.surfaceContainer,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .windowInsetsPadding(NavigationRailDefaults.rightSideWindowInsets())
                    .width(56.dp)
                    .padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
            ) {
                NavigationRailItem(
                    modifier = Modifier.clearAndSetSemantics {
                        role = Role.Button
                        contentDescription = deleteText
                    },
                    icon = { Icon(imageVector = Icons.Filled.Delete, contentDescription = null) },
                    label = if (showLabels) {
                        { Text(text = deleteText, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                    } else null,
                    selected = selected,
                    onClick = { deleteClick() }
                )
                NavigationRailItem(
                    modifier = Modifier.clearAndSetSemantics {
                        role = Role.Button
                        contentDescription = redoText
                    },
                    icon = { Icon(imageVector = Icons.Filled.Refresh, contentDescription = null) },
                    label = if (showLabels) {
                        { Text(text = redoText, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                    } else null,
                    selected = selected,
                    onClick = { redoClick() }
                )
            }
        }
        return
    }

    val bgColor = MaterialTheme.colorScheme.surfaceContainer
    Row {
        NavigationRail(
            modifier = modifier,
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            contentColor = MaterialTheme.colorScheme.onSurface,
            windowInsets = NavigationRailDefaults.rightSideWindowInsets()
        ) {
            Spacer(modifier = modifier.weight(0.58f))
            NavigationRailItem(
                modifier = Modifier.clearAndSetSemantics {
                    role = Role.Button
                    contentDescription = deleteText
                },
                icon = { Icon(imageVector = Icons.Filled.Delete, contentDescription = null) },
                label = { Text(text = deleteText, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                selected = selected,
                onClick = {
                    deleteClick()
                }
            )
            Spacer(modifier = modifier.weight(0.5f))
            NavigationRailItem(
                modifier = Modifier.clearAndSetSemantics {
                    role = Role.Button
                    contentDescription = redoText
                },
                icon = { Icon(imageVector = Icons.Filled.Refresh, contentDescription = null) },
                label = { Text(text = redoText, maxLines = 1, overflow = TextOverflow.Ellipsis) },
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
