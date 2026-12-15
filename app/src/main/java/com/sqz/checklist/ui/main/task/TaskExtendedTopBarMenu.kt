package com.sqz.checklist.ui.main.task
import android.view.View
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.sqz.checklist.R
import com.sqz.checklist.ui.MainLayoutNav
import com.sqz.checklist.assembly.settings.SettingsAssembly
import com.sqz.checklist.ui.nav.RootNavRoute
import com.sqz.checklist.ui.theme.UISizeLimit
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember

enum class TopBarMenuClickType { History, Search, BackupRestore, Settings }

/**
 * Top bar menu content.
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
    val menuList = listOf(
        MenuItem(stringResource(R.string.task_history)) { taskHistoryClick() },
        MenuItem(stringResource(R.string.search)) { searchClick() },
        MenuItem(stringResource(R.string.backup_restore)) { backupRestoreClick() },
        MenuItem(stringResource(R.string.settings)) { settingsClick() },
    )
    val dropList = if (settings.history.allowedNumberOfHistory != 0) menuList else {
        menuList.drop(1)
    }
    MenuLayout(
        expanded = state.value,
        onDismissRequest = { state.value = false },
        menuItem = dropList,
        modifier = modifier
    )
}

@Composable
private fun MenuLayout(
    expanded: Boolean, onDismissRequest: () -> Unit, menuItem: List<MenuItem>,
    modifier: Modifier = Modifier,
) = Row(
    modifier = modifier
        .fillMaxWidth()
        .padding(top = 15.dp, end = 8.dp),
    horizontalArrangement = Arrangement.End
) {
    Column(verticalArrangement = Arrangement.Top) {
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = onDismissRequest,
            modifier = modifier
        ) {
            UISizeLimit {
                menuItem.forEach {
                    DropdownMenuItem(
                        onClick = {
                            it.onClick()
                            onDismissRequest()
                        },
                        text = {
                            Text(
                                text = it.name,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    )
                }
            }
        }
    }
}

data class MenuItem(val name: String, val onClick: () -> Unit)
