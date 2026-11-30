package com.equilibra.app.ui

import com.equilibra.app.data.local.entity.DayItemEntity
import com.equilibra.app.data.local.entity.DecisionEntity
import com.equilibra.app.data.local.entity.DecisionResult
import com.equilibra.app.data.local.entity.FindingEntity
import com.equilibra.app.data.local.entity.FindingType
import com.equilibra.app.data.local.entity.ProfileEntity
import com.equilibra.app.data.local.entity.TaskEntity
import com.equilibra.app.data.local.entity.WheelScoreEntity
import com.equilibra.app.data.local.entity.WheelSector
import com.equilibra.app.data.repository.BalanceWheelRepository
import com.equilibra.app.data.repository.DayItemRepository
import com.equilibra.app.data.repository.DecisionRepository
import com.equilibra.app.data.repository.HabitsRepository
import com.equilibra.app.data.repository.ProfileRepository
import com.equilibra.app.data.repository.TaskRepository
import com.equilibra.app.fakes.FakeDayItemDao
import com.equilibra.app.fakes.FakeDecisionDao
import com.equilibra.app.fakes.FakeFindingDao
import com.equilibra.app.fakes.FakeProfileDao
import com.equilibra.app.fakes.FakeTaskDao
import com.equilibra.app.fakes.FakeWheelDao
import com.equilibra.app.fakes.MainDispatcherRule
import com.equilibra.app.ui.mysystem.MySystemViewModel
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

class MySystemViewModelTest {
    @get:Rule
    val mainRule = MainDispatcherRule()

    private val monday = LocalDate.of(2026, 11, 2)
    private val dayItemDao = FakeDayItemDao(DayItemEntity(id = 1, date = monday, time = "18:30", text = "Gym", everyWeek = true))

    // Created on first use, after MainDispatcherRule has set the test Main dispatcher.
    private val viewModel by lazy {
        MySystemViewModel(
            BalanceWheelRepository(FakeWheelDao(WheelScoreEntity(WheelSector.STRESS, 2))),
            HabitsRepository(
                FakeFindingDao(
                    FindingEntity(id = 1, text = "p", type = FindingType.PROBLEM, why1 = "why"),
                    FindingEntity(id = 2, text = "h", type = FindingType.HABIT),
                ),
            ),
            TaskRepository(
                FakeTaskDao(
                    TaskEntity(id = 1, title = "Plan", position = 0, isImportant = true),
                    TaskEntity(id = 2, title = "Now", position = 1, isImportant = true, isUrgent = true),
                    TaskEntity(id = 3, title = "Later", position = 2, isNotStarted = true),
                ),
            ),
            DecisionRepository(
                FakeDecisionDao(DecisionEntity(id = 1, text = "Book", startDate = monday, result = DecisionResult.WORKED)),
            ),
            ProfileRepository(FakeProfileDao(ProfileEntity(selfAnswers = "01", whoAmINote = "Me"))),
            DayItemRepository(dayItemDao),
        )
    }

    @Test
    fun `Balance puts one part of every section together`() =
        runTest {
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
            val state = viewModel.uiState.value

            assertEquals(2, state.wheel?.get(WheelSector.STRESS))
            assertEquals(1, state.findingCounts[FindingType.PROBLEM])
            assertEquals(1, state.analyzedProblems)
            assertEquals(listOf("Now", "Plan"), state.priorities.map { it.title })
            assertEquals(listOf("Later"), state.postponed.map { it.title })
            assertEquals(1, state.decisionCounts[DecisionResult.WORKED])
            assertEquals("Me", state.whoAmINote)
            assertEquals(listOf("Gym"), state.dayItems.map { it.text })
        }

    @Test
    fun `a new line of My week is added for the chosen day`() =
        runTest {
            viewModel.chosenDate = monday.plusDays(2)
            viewModel.saveLine(null, " 10:00 ", " Exam ", everyWeek = false)

            val added = dayItemDao.rows.value.last()
            assertEquals(monday.plusDays(2), added.date)
            assertEquals("10:00", added.time)
            assertEquals("Exam", added.text)
        }

    @Test
    fun `a line is edited and deleted`() =
        runTest {
            val gym = dayItemDao.rows.value.first()
            viewModel.saveLine(gym, "19:00", "Gym", everyWeek = true)
            assertEquals(
                "19:00",
                dayItemDao.rows.value
                    .first()
                    .time,
            )

            viewModel.deleteLine(dayItemDao.rows.value.first())
            assertTrue(dayItemDao.rows.value.isEmpty())
        }

    @Test
    fun `the report reads everything once`() =
        runTest {
            val data = viewModel.loadReportData()

            assertEquals(3, data.tasks.size)
            assertEquals(2, data.findings.size)
            assertEquals(1, data.decisions.size)
            assertEquals(1, data.dayItems.size)
            assertEquals("01", data.profile.selfAnswers)
        }
}
