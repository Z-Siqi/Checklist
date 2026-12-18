package com.sqz.checklist.ui.main.settings

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.sqz.checklist.R
import com.sqz.checklist.presentation.settings.manage.SettingsManageLayout
import com.sqz.checklist.ui.common.TextTooltipBox
import com.sqz.checklist.ui.nav.RootNavRoute

fun NavGraphBuilder.settingsScreen(
    rootNavController: NavHostController,
    modifier: Modifier = Modifier,
) {
    composable(route = RootNavRoute.Settings::class) {
        var searchEnabled by rememberSaveable { mutableStateOf(false) }
        var fabHeightPx by remember { mutableIntStateOf(0) }
        val density = LocalDensity.current
        val layoutDirection = LocalLayoutDirection.current

        Scaffold(
            modifier = modifier,
            topBar = {
                SettingsTopBar(
                    onBack = {
                        searchEnabled = false
                        rootNavController.popBackStack()
                    },
                )
            },
            floatingActionButton = {
                val buttonText = stringResource(
                    if (searchEnabled) R.string.cancel else R.string.search
                )
                TextTooltipBox(
                    text = buttonText,
                    modifier = Modifier.onSizeChanged { fabHeightPx = it.height },
                ) {
                    FloatingActionButton(onClick = { searchEnabled = !searchEnabled }) {
                        Icon(
                            imageVector = if (searchEnabled) Icons.Filled.Close else Icons.Filled.Search,
                            contentDescription = buttonText,
                        )
                    }
                }
            },
            contentWindowInsets = WindowInsets.navigationBars,
        ) { scaffoldPadding ->
            val fabClearance = if (fabHeightPx > 0) {
                with(density) { fabHeightPx.toDp() } + 28.dp
            } else {
                0.dp
            }
            val listContentPadding = PaddingValues(
                start = scaffoldPadding.calculateStartPadding(layoutDirection),
                top = scaffoldPadding.calculateTopPadding(),
                end = scaffoldPadding.calculateEndPadding(layoutDirection),
                bottom = scaffoldPadding.calculateBottomPadding() + fabClearance,
            )
            SettingsManageLayout(
                searchEnabled = searchEnabled,
                onSearchCancelled = { searchEnabled = false },
                contentPadding = listContentPadding,
                modifier = Modifier,
            )
        }
    }
}
