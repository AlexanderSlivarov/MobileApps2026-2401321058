package com.equilibra.app.domain

import com.equilibra.app.data.local.entity.DecisionEntity
import com.equilibra.app.data.local.entity.FindingEntity
import com.equilibra.app.data.local.entity.FindingType
import com.equilibra.app.data.local.entity.HabitPlan
import com.equilibra.app.data.local.entity.NeedArea
import com.equilibra.app.data.local.entity.TaskEntity
import com.equilibra.app.data.local.entity.WheelSector
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class StatisticsTest {
    private val monday = LocalDate.of(2026, 11, 2)

    @Test
    fun `no data, no statistics`() {
        assertNull(Statistics.tracedProblems(emptyList()))
        assertNull(Statistics.habitsToChange(emptyList()))
        assertNull(Statistics.mostCommonNeedArea(emptyList()))
        assertNull(Statistics.doNow(emptyList()))
        assertNull(Statistics.bestKeptDecision(emptyList()))
        assertNull(Statistics.bestKeptWeekday(emptyList()))
    }

    @Test
    fun `traced problems out of all problems`() {
        val findings =
            listOf(
                FindingEntity(text = "a", type = FindingType.PROBLEM, why1 = "x"),
                FindingEntity(text = "b", type = FindingType.PROBLEM),
            )

        assertEquals(1 to 2, Statistics.tracedProblems(findings))
    }

    @Test
    fun `habits to change or stop out of the habits with a plan`() {
        val findings =
            listOf(
                FindingEntity(text = "a", type = FindingType.HABIT, habitPlan = HabitPlan.KEEP),
                FindingEntity(text = "b", type = FindingType.HABIT, habitPlan = HabitPlan.CHANGE),
                FindingEntity(text = "c", type = FindingType.HABIT, habitPlan = HabitPlan.STOP),
                FindingEntity(text = "d", type = FindingType.HABIT),
            )

        assertEquals(2 to 3, Statistics.habitsToChange(findings))
    }

    @Test
    fun `the most common area of my needs`() {
        val findings =
            listOf(
                FindingEntity(text = "sleep", type = FindingType.NEED, needArea = NeedArea.HEALTH),
                FindingEntity(text = "gym", type = FindingType.NEED, needArea = NeedArea.HEALTH),
                FindingEntity(text = "friends", type = FindingType.NEED, needArea = NeedArea.PEOPLE),
            )

        assertEquals(NeedArea.HEALTH to 2, Statistics.mostCommonNeedArea(findings))
    }

    @Test
    fun `priorities to do now out of all`() {
        val tasks =
            listOf(
                TaskEntity(id = 1, title = "now", position = 0, isImportant = true, isUrgent = true),
                TaskEntity(id = 2, title = "plan", position = 1, isImportant = true),
            )

        assertEquals(1 to 2, Statistics.doNow(tasks))
    }

    @Test
    fun `best kept decision and the weekday I keep decisions most on`() {
        val book = DecisionEntity(text = "book", startDate = monday, daysDone = "1111111")
        val bed = DecisionEntity(text = "bed", startDate = monday, daysDone = "1000000")

        assertEquals(book, Statistics.bestKeptDecision(listOf(bed, book)))
        // Monday is kept by both decisions, every other day only by one.
        assertEquals(0, Statistics.bestKeptWeekday(listOf(bed, book)))
    }

    @Test
    fun `best and weakest indicator, with stress and workload turned around`() {
        val scores =
            WheelSector.entries.associateWith { 3 } +
                mapOf(WheelSector.STRESS to 1, WheelSector.REST_QUALITY to 1)

        // Low stress is good (best); low quality of rest is bad (weakest).
        assertEquals(WheelSector.STRESS to WheelSector.REST_QUALITY, Statistics.bestAndWeakest(scores))
    }
}
