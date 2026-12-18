package com.sqz.checklist.ui.common.dialog

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class TimeInputMathTest {

    @Test
    fun to12HourDisplayMapsMidnightAndNoonToTwelve() {
        assertEquals(12, to12HourDisplay(0))
        assertEquals(1, to12HourDisplay(1))
        assertEquals(11, to12HourDisplay(11))
        assertEquals(12, to12HourDisplay(12))
        assertEquals(1, to12HourDisplay(13))
        assertEquals(11, to12HourDisplay(23))
    }

    @Test
    fun displayHourTo24Respects24HourModeAndClamps() {
        assertEquals(0, displayHourTo24(0, is24Hour = true, currentHour24 = 15))
        assertEquals(23, displayHourTo24(23, is24Hour = true, currentHour24 = 8))
        assertEquals(0, displayHourTo24(-5, is24Hour = true, currentHour24 = 8))
        assertEquals(23, displayHourTo24(40, is24Hour = true, currentHour24 = 8))
    }

    @Test
    fun displayHourTo24PreservesAmPmIn12HourMode() {
        // AM (currentHour24 < 12)
        assertEquals(0, displayHourTo24(12, is24Hour = false, currentHour24 = 9))
        assertEquals(1, displayHourTo24(1, is24Hour = false, currentHour24 = 0))
        assertEquals(11, displayHourTo24(11, is24Hour = false, currentHour24 = 5))
        assertEquals(1, displayHourTo24(0, is24Hour = false, currentHour24 = 5))

        // PM (currentHour24 >= 12)
        assertEquals(12, displayHourTo24(12, is24Hour = false, currentHour24 = 15))
        assertEquals(13, displayHourTo24(1, is24Hour = false, currentHour24 = 12))
        assertEquals(23, displayHourTo24(11, is24Hour = false, currentHour24 = 20))
        assertEquals(12, displayHourTo24(99, is24Hour = false, currentHour24 = 18))
    }

    @Test
    fun stepWrappedHandlesPositiveAndNegativeWrapAround() {
        assertEquals(0, stepWrapped(23, delta = 1, modulo = 24))
        assertEquals(23, stepWrapped(0, delta = -1, modulo = 24))
        assertEquals(11, stepWrapped(10, delta = 1, modulo = 24))
        assertEquals(9, stepWrapped(10, delta = -1, modulo = 24))

        assertEquals(0, stepWrapped(59, delta = 1, modulo = 60))
        assertEquals(59, stepWrapped(0, delta = -1, modulo = 60))
        assertEquals(55, stepWrapped(0, delta = -65, modulo = 60))
    }

    @Test
    fun stepWrappedRejectsNonPositiveModulo() {
        assertThrows(IllegalArgumentException::class.java) {
            stepWrapped(0, delta = 1, modulo = 0)
        }
    }

    @Test
    fun withPeriodSwitchesAmPmAndIsIdempotent() {
        assertEquals(12, withPeriod(0, afternoon = true))
        assertEquals(21, withPeriod(9, afternoon = true))
        assertEquals(23, withPeriod(11, afternoon = true))

        assertEquals(0, withPeriod(12, afternoon = false))
        assertEquals(9, withPeriod(21, afternoon = false))
        assertEquals(11, withPeriod(23, afternoon = false))

        assertEquals(0, withPeriod(0, afternoon = false))
        assertEquals(15, withPeriod(15, afternoon = true))
    }
}
