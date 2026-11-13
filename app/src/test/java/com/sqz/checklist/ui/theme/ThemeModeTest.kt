package com.sqz.checklist.ui.theme

import org.junit.Assert.assertEquals
import org.junit.Test
import sqz.checklist.model.settings.AppTheme

class ThemeModeTest {
    @Test
    fun fixedModesIgnoreSystemAndAdaptiveModesTrackIt() {
        for (systemDark in listOf(false, true)) {
            assertEquals(false, AppTheme.Light.usesDarkColors(systemDark))
            assertEquals(true, AppTheme.Dark.usesDarkColors(systemDark))
            assertEquals(systemDark, AppTheme.FollowSystem.usesDarkColors(systemDark))
            assertEquals(!systemDark, AppTheme.Reverse.usesDarkColors(systemDark))
        }
    }

    @Test
    fun buttonIndicesStayStable() {
        assertEquals(listOf(AppTheme.Light, AppTheme.Dark, AppTheme.FollowSystem, AppTheme.Reverse), AppTheme.entries)
    }
}
