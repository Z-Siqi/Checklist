package sqz.checklist.data.settings.datastore

import sqz.checklist.model.settings.AppSettings
import sqz.checklist.model.settings.AppTheme

/** Applies platform capabilities on startup, writes and backup restoration. */
internal fun AppSettings.withSupportedTheme(supportsSystemTheme: Boolean): AppSettings {
    val theme = when {
        !appearance.themeExplicitlySet -> if (supportsSystemTheme) AppTheme.FollowSystem else AppTheme.Light
        !supportsSystemTheme && appearance.theme in setOf(AppTheme.FollowSystem, AppTheme.Reverse) -> AppTheme.Light
        else -> appearance.theme
    }
    return copy(appearance = appearance.copy(theme = theme))
}
