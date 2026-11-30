package com.equilibra.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class DecisionDaysTest {
    private val monday = LocalDate.of(2026, 11, 2)

    @Test
    fun `toggle marks a day as kept and back`() {
        val once = DecisionDays.toggle("", 2)
        assertEquals("0010000", once)
        assertEquals("0000000", DecisionDays.toggle(once, 2))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `there is no eighth day`() {
        DecisionDays.toggle("", 7)
    }

    @Test
    fun `isDone reads one day`() {
        assertTrue(DecisionDays.isDone("1000001", 0))
        assertFalse(DecisionDays.isDone("1000001", 1))
        assertFalse(DecisionDays.isDone("", 3))
    }

    @Test
    fun `doneCount counts the kept days`() {
        assertEquals(0, DecisionDays.doneCount(""))
        assertEquals(1, DecisionDays.doneCount("1000000"))
        assertEquals(7, DecisionDays.doneCount("1111111"))
    }

    @Test
    fun `day number starts at 1 on the start day`() {
        assertEquals(1, DecisionDays.dayNumber(monday, monday))
        assertEquals(7, DecisionDays.dayNumber(monday, monday.plusDays(6)))
        assertEquals(0, DecisionDays.dayNumber(monday, monday.minusDays(1)))
    }

    @Test
    fun `only days that have come can be marked`() {
        val wednesday = monday.plusDays(2)
        assertTrue(DecisionDays.canMark(0, monday, wednesday))
        assertTrue(DecisionDays.canMark(2, monday, wednesday))
        assertFalse(DecisionDays.canMark(3, monday, wednesday))
    }
}
