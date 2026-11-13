package sqz.checklist.data.settings.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.mutablePreferencesOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import sqz.checklist.model.settings.AppSettings
import sqz.checklist.model.settings.AppTheme
import sqz.checklist.model.settings.AppearanceSettings
import kotlin.test.Test
import kotlin.test.assertEquals

class ThemeCompatibilityTest {
    @Test
    fun defaultsFollowPlatformAcrossUpgradeAndDowngrade() {
        val original = AppSettings()
        val older = original.withSupportedTheme(false)
        assertEquals(AppearanceSettings(AppTheme.Light, false), older.appearance)
        assertEquals(original, older.withSupportedTheme(true))
        assertEquals(older, older.withSupportedTheme(false))
    }

    @Test
    fun explicitSelectionsSurviveExceptUnsupportedSystemModes() {
        AppTheme.entries.forEach { mode ->
            val original = AppSettings(appearance = AppearanceSettings(mode, true))
            assertEquals(original, original.withSupportedTheme(true))
            val expected = if (mode == AppTheme.Dark) AppTheme.Dark else AppTheme.Light
            val older = original.withSupportedTheme(false)
            assertEquals(AppearanceSettings(expected, true), older.appearance)
            // A downgraded explicit selection stays selected when upgrading again.
            assertEquals(older, older.withSupportedTheme(true))
        }
    }

    @Test
    fun oldPaletteNamesMigrateToUnselectedDefault() {
        listOf("Pastel", "Colorful").forEach { name ->
            val preferences = mutablePreferencesOf(SettingsKeys.appTheme to name)
            assertEquals(AppSettings(), preferences.toAppSettings())
            assertEquals(AppTheme.Light, preferences.toAppSettings().withSupportedTheme(false).appearance.theme)
        }
    }

    @Test
    fun repositoryNormalizesRestoresAndPersistsTheSelectionMarker() = runTest {
        for (supported in listOf(false, true)) {
            val store = MemoryPreferencesStore()
            val repository = DataStoreSettingsRepository(store, backgroundScope, AppSettings()) {
                it.withSupportedTheme(supported)
            }
            for (mode in AppTheme.entries) {
                for (explicit in listOf(false, true)) {
                    val restored = AppSettings(appearance = AppearanceSettings(mode, explicit))
                    repository.replace(restored)
                    val expected = restored.withSupportedTheme(supported)
                    assertEquals(expected, repository.settings.value)
                    assertEquals(expected, store.data.value.toAppSettings())
                    repository.update { it.copy(history = it.history.copy(undoEnabled = false)) }
                    assertEquals(expected.appearance, store.data.value.toAppSettings().appearance)
                }
            }
        }
    }
}

private class MemoryPreferencesStore : DataStore<Preferences> {
    override val data = MutableStateFlow<Preferences>(mutablePreferencesOf())
    override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences =
        transform(data.value).also { data.value = it }
}
