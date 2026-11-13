package com.sqz.checklist.ui.main.history.task

import android.os.Build
import android.view.View
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailDefaults
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import com.sqz.checklist.R

@Composable
fun NavigationSelector( //TODO: Refactor this
    isLandscape: Boolean,
    selected: Boolean, deleteClick: () -> Unit, redoClick: () -> Unit,
    view: View, modifier: Modifier = Modifier,
) {
    if (isLandscape) {
        NavRailBar(selected, deleteClick, redoClick, view, modifier)
    } else {
        NavBar(selected, deleteClick, redoClick, view, modifier)
    }
}

@Composable
private fun NavBar(
    selected: Boolean,
    deleteClick: () -> Unit,
    redoClick: () -> Unit,
    view: View,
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
    view: View,
    modifier: Modifier = Modifier,
) {
    val right = WindowInsets.displayCutout.asPaddingValues()
        .calculateRightPadding(LocalLayoutDirection.current)
    val safeWidthForFullscreen =
        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.UPSIDE_DOWN_CAKE) modifier.width(right) else modifier
    val bgColor = NavigationRailDefaults.ContainerColor
    Row {
        NavigationRail(
            modifier = modifier,
            windowInsets = WindowInsets()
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
        Spacer(modifier = safeWidthForFullscreen.fillMaxHeight() then modifier.background(bgColor))
    }
}
