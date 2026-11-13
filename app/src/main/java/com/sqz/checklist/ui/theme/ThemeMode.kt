package com.sqz.checklist.ui.theme

import sqz.checklist.model.settings.AppTheme

internal fun AppTheme.usesDarkColors(systemDarkTheme: Boolean): Boolean = when (this) {
    AppTheme.Light -> false
    AppTheme.Dark -> true
    AppTheme.FollowSystem -> systemDarkTheme
    AppTheme.Reverse -> !systemDarkTheme
}
