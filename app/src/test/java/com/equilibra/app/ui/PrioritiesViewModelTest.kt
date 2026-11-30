package com.equilibra.app.ui

import com.equilibra.app.data.local.entity.TaskEntity
import com.equilibra.app.data.repository.TaskRepository
import com.equilibra.app.fakes.FakeTaskDao
import com.equilibra.app.fakes.MainDispatcherRule
import com.equilibra.app.ui.priorities.PrioritiesViewModel
import com.equilibra.app.ui.priorities.PriorityForm
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

class PrioritiesViewModelTest {
    @get:Rule
    val mainRule = MainDispatcherRule()

    private val dao =
        FakeTaskDao(
            TaskEntity(id = 1, title = "Plan A", position = 0, isImportant = true),
            TaskEntity(id = 2, title = "Do now", position = 1, isImportant = true, isUrgent = true),
            TaskEntity(id = 3, title = "Plan B", position = 2, isImportant = true),
            TaskEntity(id = 4, title = "Later", position = 3, isNotStarted = true),
        )

    // Created on first use, after MainDispatcherRule has set the test Main dispatcher.
    private val viewModel by lazy { PrioritiesViewModel(TaskRepository(dao)) }

    private fun form(
        title: String,
        important: Boolean = false,
        postponed: Boolean = false,
    ) = PriorityForm(title, isImportant = important, isUrgent = false, isNotStarted = postponed, date = null)

    @Test
    fun `shows priorities by group and the postponed ones apart`() =
        runTest {
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

            val state = viewModel.uiState.value
            assertEquals(listOf("Do now", "Plan A", "Plan B"), state.tasks.map { it.title })
            assertEquals(listOf("Later"), state.notStarted.map { it.title })
        }

    @Test
    fun `a new priority goes to the end of my order, with a trimmed title and its date`() =
        runTest {
            val date = LocalDate.of(2026, 12, 9)
            viewModel.save(null, form("  Exam  ").copy(date = date))

            val added = dao.rows.value.last()
            assertEquals("Exam", added.title)
            assertEquals(4, added.position)
            assertEquals(date, added.date)
        }

    @Test
    fun `editing keeps the priority and changes its fields`() =
        runTest {
            val later = dao.rows.value.first { it.id == 4L }
            viewModel.save(later, form("Later", important = true, postponed = false))

            val edited = dao.rows.value.first { it.id == 4L }
            assertEquals(true, edited.isImportant)
            assertEquals(false, edited.isNotStarted)
            assertEquals(4, dao.rows.value.size)
        }

    @Test
    fun `delete removes the priority`() =
        runTest {
            viewModel.delete(dao.rows.value.first { it.id == 1L })

            assertEquals(listOf(2L, 3L, 4L), dao.rows.value.map { it.id })
        }

    @Test
    fun `moving down works only inside the group`() =
        runTest {
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

            viewModel.move(dao.rows.value.first { it.id == 1L }, up = false)

            // Plan A and Plan B swapped; Do now (another group) didn't move.
            assertEquals(
                listOf("Do now", "Plan B", "Plan A"),
                viewModel.uiState.value.tasks
                    .map { it.title },
            )
        }

    @Test
    fun `saving the order after a drag numbers the group again`() =
        runTest {
            val planB = dao.rows.value.first { it.id == 3L }
            val planA = dao.rows.value.first { it.id == 1L }
            viewModel.saveOrder(listOf(planB, planA))

            assertEquals(
                0,
                dao.rows.value
                    .first { it.id == 3L }
                    .position,
            )
            assertEquals(
                1,
                dao.rows.value
                    .first { it.id == 1L }
                    .position,
            )
        }
}
