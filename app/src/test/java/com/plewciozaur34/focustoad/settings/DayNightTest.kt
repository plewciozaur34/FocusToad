package com.plewciozaur34.focustoad.settings

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

private fun at(hour: Int, minute: Int = 0) = hour * 60 + minute

class DayNightTest {
    private fun overnight(now: Int) = isNight(now, nightStart = at(21), nightEnd = at(7))

    @Test
    fun nightOverMidnight() {
        assertTrue(overnight(at(23)))
        assertTrue(overnight(at(0)))
        assertTrue(overnight(at(3)))
        assertFalse(overnight(at(12)))
    }

    @Test
    fun startsOnTheStartMinute() {
        assertFalse(overnight(at(20, 59)))
        assertTrue(overnight(at(21)))
    }

    @Test
    fun endsOnTheEndMinute() {
        assertTrue(overnight(at(6, 59)))
        assertFalse(overnight(at(7)))
    }

    @Test
    fun nightWithinOneDay() {
        fun within(now: Int) = isNight(now, nightStart = at(1), nightEnd = at(5))
        assertFalse(within(at(0, 59)))
        assertTrue(within(at(1)))
        assertTrue(within(at(4, 59)))
        assertFalse(within(at(5)))
        assertFalse(within(at(23)))
    }

    @Test
    fun sameStartAndEndIsAlwaysDay() {
        for (now in 0 until at(24)) {
            assertFalse(isNight(now, nightStart = at(21), nightEnd = at(21)))
        }
    }
}
