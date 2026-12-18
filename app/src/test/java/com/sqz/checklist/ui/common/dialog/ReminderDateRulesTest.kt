package com.sqz.checklist.ui.common.dialog

import org.junit.Assert.assertEquals
import org.junit.Test

class ReminderDateRulesTest {

    @Test
    fun pastDaysAreMarkedPast() {
        assertEquals(ReminderDateValidity.Past, validateReminderDays(-1))
        assertEquals(ReminderDateValidity.Past, validateReminderDays(-365))
    }

    @Test
    fun boundaryAndInRangeDaysAreValid() {
        assertEquals(ReminderDateValidity.Valid, validateReminderDays(0))
        assertEquals(ReminderDateValidity.Valid, validateReminderDays(1))
        assertEquals(ReminderDateValidity.Valid, validateReminderDays(90))
        assertEquals(ReminderDateValidity.Valid, validateReminderDays(MAX_REMINDER_DAYS))
    }

    @Test
    fun daysBeyondMaxAreMarkedTooFar() {
        assertEquals(ReminderDateValidity.TooFar, validateReminderDays(MAX_REMINDER_DAYS + 1))
        assertEquals(ReminderDateValidity.TooFar, validateReminderDays(365))
    }
}
