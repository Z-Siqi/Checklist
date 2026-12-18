package com.sqz.checklist.ui.main.task

import android.view.View
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.sqz.checklist.R
import com.sqz.checklist.assembly.settings.SettingsAssembly
import com.sqz.checklist.ui.MainLayoutNav
import com.sqz.checklist.ui.nav.RootNavRoute

enum class TopBarMenuClickType { History, Search, BackupRestore, Settings }

/**
 * Top bar menu content using Material 3 Expressive grouped menus.
 */
@Composable
fun TopBarExtendedMenu(
    state: MutableState<Boolean>,
    navController: NavHostController,
    onClickType: (type: TopBarMenuClickType) -> Unit,
    view: View,
    modifier: Modifier = Modifier,
) {
    val settings by remember(view.context) {
        SettingsAssembly.get(view.context).settings.state
    }.collectAsState()
    val taskHistoryClick = {
        onClickType(TopBarMenuClickType.History)
        navController.navigate(RootNavRoute.TaskHistory)
    }
    val searchClick = { onClickType(TopBarMenuClickType.Search) }
    val backupRestoreClick = {
        onClickType(TopBarMenuClickType.BackupRestore)
        navController.navigate(MainLayoutNav.BackupRestore.name)
    }
    val settingsClick = {
        onClickType(TopBarMenuClickType.Settings)
        navController.navigate(RootNavRoute.Settings)
    }
    val taskActionsGroup = buildList {
        if (settings.history.allowedNumberOfHistory != 0) {
            add(MenuItem(stringResource(R.string.task_history)) { taskHistoryClick() })
        }
        add(MenuItem(stringResource(R.string.search)) { searchClick() })
    }
    val appToolsGroup = listOf(
        MenuItem(stringResource(R.string.backup_restore)) { backupRestoreClick() },
        MenuItem(stringResource(R.string.settings)) { settingsClick() },
    )
    MenuLayout(
        expanded = state.value,
        onDismissRequest = { state.value = false },
        menuGroups = listOf(taskActionsGroup, appToolsGroup),
        modifier = modifier,
    )
}

@Composable
private fun MenuLayout(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    menuGroups: List<List<MenuItem>>,
    modifier: Modifier = Modifier,
) {
    DropdownMenuPopup(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .verticalScroll(rememberScrollState())
                .padding(4.dp),
        ) {
            menuGroups.forEachIndexed { groupIndex, groupItems ->
                DropdownMenuGroup(
                    shapes = MenuDefaults.groupShape(
                        index = groupIndex,
                        count = menuGroups.size,
                    ),
                ) {
                    groupItems.forEachIndexed { itemIndex, item ->
                        DropdownMenuItem(
                            onClick = {
                                item.onClick()
                                onDismissRequest()
                            },
                            text = {
                                Text(
                                    text = item.name,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            shape = MenuDefaults.itemShape(
                                index = itemIndex,
                                count = groupItems.size,
                            ).shape,
                        )
                    }
                }
                if (groupIndex != menuGroups.lastIndex) {
                    Spacer(modifier = Modifier.height(MenuDefaults.GroupSpacing))
                }
            }
        }
    }
}

data class MenuItem(val name: String, val onClick: () -> Unit)
