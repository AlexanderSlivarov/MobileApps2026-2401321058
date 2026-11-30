package com.equilibra.app.ui

import androidx.lifecycle.SavedStateHandle
import com.equilibra.app.data.local.entity.FindingEntity
import com.equilibra.app.data.local.entity.FindingType
import com.equilibra.app.data.local.entity.HabitPlan
import com.equilibra.app.data.local.entity.NeedArea
import com.equilibra.app.data.repository.HabitsRepository
import com.equilibra.app.fakes.FakeFindingDao
import com.equilibra.app.fakes.MainDispatcherRule
import com.equilibra.app.ui.habits.FindingEditViewModel
import com.equilibra.app.ui.habits.HabitsViewModel
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class HabitsViewModelsTest {
    @get:Rule
    val mainRule = MainDispatcherRule()

    private val dao =
        FakeFindingDao(
            FindingEntity(id = 1, text = "I put things off", type = FindingType.PROBLEM, why1 = "too big"),
            FindingEntity(id = 2, text = "Phone in bed", type = FindingType.HABIT, habitPlan = HabitPlan.STOP),
            FindingEntity(id = 3, text = "More sleep", type = FindingType.NEED, needArea = NeedArea.HEALTH),
        )
    private val repository = HabitsRepository(dao)

    private fun editor(id: Long) = FindingEditViewModel(SavedStateHandle(mapOf(FindingEditViewModel.ARG_FINDING_ID to id)), repository)

    @Test
    fun `the list shows all findings, newest first, and the filter keeps one type`() =
        runTest {
            val viewModel = HabitsViewModel(repository)
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

            assertEquals(
                listOf(3L, 2L, 1L),
                viewModel.uiState.value.findings
                    .map { it.id },
            )

            viewModel.filter.value = FindingType.HABIT
            assertEquals(
                listOf("Phone in bed"),
                viewModel.uiState.value.findings
                    .map { it.text },
            )
            assertTrue(viewModel.uiState.value.hasAny)
        }

    @Test
    fun `an empty filter result still knows there are findings`() =
        runTest {
            dao.rows.value = dao.rows.value.filter { it.type != FindingType.NEED }
            val viewModel = HabitsViewModel(repository)
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

            viewModel.filter.value = FindingType.NEED
            assertTrue(
                viewModel.uiState.value.findings
                    .isEmpty(),
            )
            assertTrue(viewModel.uiState.value.hasAny)
        }

    @Test
    fun `a new finding is added with trimmed text`() =
        runTest {
            val viewModel = editor(FindingEditViewModel.NEW_FINDING_ID)
            assertTrue(viewModel.isNewFinding)
            assertNull(viewModel.loadFinding())

            viewModel.save("  Time with friends ", FindingType.NEED, List(5) { "" }, plan = null, area = NeedArea.PEOPLE)

            val added = dao.rows.value.last()
            assertEquals("Time with friends", added.text)
            assertEquals(NeedArea.PEOPLE, added.needArea)
        }

    @Test
    fun `only a problem keeps its why answers, only a habit its plan`() =
        runTest {
            val viewModel = editor(1)
            assertFalse(viewModel.isNewFinding)
            assertEquals("I put things off", viewModel.loadFinding()?.text)

            // The same finding turned into a habit: the old answers are not kept.
            viewModel.save("I put things off", FindingType.HABIT, listOf("a", "b", "", "", ""), HabitPlan.CHANGE, NeedArea.REST)

            val saved = dao.rows.value.first { it.id == 1L }
            assertEquals(List(5) { "" }, saved.whys)
            assertEquals(HabitPlan.CHANGE, saved.habitPlan)
            assertNull(saved.needArea)
        }

    @Test
    fun `delete removes the finding`() =
        runTest {
            editor(2).delete()

            assertEquals(listOf(1L, 3L), dao.rows.value.map { it.id })
        }
}
