package manage

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import sqz.checklist.model.settings.AppTheme
import sqz.checklist.settings.api.settingsProvider

class SettingsTest {
    @Test
    fun selectingTheCurrentDefaultStillRecordsUserIntent() = runTest {
        val settings = settingsProvider(FakeSettingsRepository()).settings
        settings.setTheme(AppTheme.FollowSystem)
        assertEquals(true, settings.state.value.appearance.themeExplicitlySet)
        settings.setTheme(AppTheme.Light)
        assertEquals(true, settings.state.value.appearance.themeExplicitlySet)
        assertEquals(AppTheme.Light, settings.state.value.appearance.theme)
    }

    @Test
    fun updatesArePublishedThroughStateFlow() = runTest {
        val settings = settingsProvider(FakeSettingsRepository()).settings

        settings.setTheme(AppTheme.Dark)
        settings.setAllowedNumberOfHistory(12)
        settings.setUndoEnabled(false)

        assertEquals(AppTheme.Dark, settings.state.value.appearance.theme)
        assertEquals(12, settings.state.value.history.allowedNumberOfHistory)
        assertEquals(false, settings.state.value.history.undoEnabled)
    }

    @Test
    fun invalidCompressionIsRejected() = runTest {
        val settings = settingsProvider(FakeSettingsRepository()).settings

        assertFailsWith<IllegalArgumentException> {
            settings.setPictureCompressionPercent(101)
        }
    }
}
