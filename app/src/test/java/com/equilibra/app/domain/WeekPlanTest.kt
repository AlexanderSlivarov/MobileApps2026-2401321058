package com.equilibra.app.domain

import com.equilibra.app.data.local.entity.DayItemEntity
import com.equilibra.app.data.local.entity.TaskEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class WeekPlanTest {
    private val monday = LocalDate.of(2026, 11, 2)
    private val wednesday = monday.plusDays(2)

    @Test
    fun `the week starts on Monday and has 7 days`() {
        val dates = WeekPlan.datesOfWeek(wednesday)

        assertEquals(7, dates.size)
        assertEquals(monday, dates.first())
        assertEquals(LocalDate.of(2026, 11, 8), dates.last())
        assertEquals(monday, WeekPlan.mondayOf(LocalDate.of(2026, 11, 8)))
    }

    @Test
    fun `priorities show only on their date`() {
        val onWednesday = TaskEntity(id = 1, title = "exam", position = 0, date = wednesday)
        val noDate = TaskEntity(id = 2, title = "someday", position = 1)

        assertEquals(listOf(onWednesday), WeekPlan.tasksFor(listOf(onWednesday, noDate), wednesday))
        assertTrue(WeekPlan.tasksFor(listOf(onWednesday, noDate), monday).isEmpty())
    }

    @Test
    fun `every-week lines show on the same weekday of any week, sorted by time`() {
        val gym = DayItemEntity(id = 1, date = monday, time = "18:30", text = "Gym", everyWeek = true)
        val wake = DayItemEntity(id = 2, date = monday, time = "08:00", text = "Wake up", everyWeek = true)
        val nextMonday = monday.plusWeeks(1)

        assertEquals(listOf("Wake up", "Gym"), WeekPlan.linesFor(listOf(gym, wake), nextMonday).map { it.text })
        assertTrue(WeekPlan.linesFor(listOf(gym, wake), wednesday).isEmpty())
    }

    @Test
    fun `a one-time line shows only on its date and gives the day a dot`() {
        val event = DayItemEntity(id = 1, date = wednesday, time = "10:00", text = "Exam", everyWeek = false)

        assertEquals(listOf(event), WeekPlan.linesFor(listOf(event), wednesday))
        assertTrue(WeekPlan.linesFor(listOf(event), wednesday.plusWeeks(1)).isEmpty())
        assertTrue(WeekPlan.hasOneTime(listOf(event), wednesday))
        assertFalse(WeekPlan.hasOneTime(listOf(event), monday))
    }
}
