package com.equilibra.app.ui

import androidx.lifecycle.SavedStateHandle
import com.equilibra.app.data.local.entity.DecisionEntity
import com.equilibra.app.data.local.entity.DecisionResult
import com.equilibra.app.data.repository.DecisionRepository
import com.equilibra.app.fakes.FakeDecisionDao
import com.equilibra.app.fakes.MainDispatcherRule
import com.equilibra.app.ui.decisions.DecisionEditViewModel
import com.equilibra.app.ui.decisions.DecisionForm
import com.equilibra.app.ui.decisions.DecisionsViewModel
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

class DecisionsViewModelsTest {
    @get:Rule
    val mainRule = MainDispatcherRule()

    private val monday = LocalDate.of(2026, 11, 2)
    private val dao = FakeDecisionDao(DecisionEntity(id = 1, text = "Read a book", startDate = monday, daysDone = "1100000"))
    private val repository = DecisionRepository(dao)

    private fun editor(id: Long) = DecisionEditViewModel(SavedStateHandle(mapOf(DecisionEditViewModel.ARG_DECISION_ID to id)), repository)

    @Test
    fun `the list shows the decisions and a tap marks a day`() =
        runTest {
            val viewModel = DecisionsViewModel(repository)
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.decisions.collect {} }
            assertEquals(1, viewModel.decisions.value.size)

            viewModel.toggleDay(viewModel.decisions.value.first(), 2)

            assertEquals(
                "1110000",
                dao.rows.value
                    .first()
                    .daysDone,
            )
        }

    @Test
    fun `a new decision starts with no days marked`() =
        runTest {
            val viewModel = editor(DecisionEditViewModel.NEW_DECISION_ID)
            assertTrue(viewModel.isNewDecision)
            assertNull(viewModel.loadDecision())
            viewModel.date = monday.plusDays(7)

            viewModel.save(DecisionForm("  Bed by 23:30 ", DecisionResult.PENDING, ""))

            val added = dao.rows.value.last()
            assertEquals("Bed by 23:30", added.text)
            assertEquals(monday.plusDays(7), added.startDate)
            assertEquals("", added.daysDone)
        }

    @Test
    fun `editing loads the date and keeps the marked days`() =
        runTest {
            val viewModel = editor(1)
            viewModel.loadDecision()
            assertEquals(monday, viewModel.date)

            viewModel.save(DecisionForm("Read a book", DecisionResult.WORKED, " Better sleep "))

            val saved = dao.rows.value.first()
            assertEquals(DecisionResult.WORKED, saved.result)
            assertEquals("Better sleep", saved.note)
            assertEquals("1100000", saved.daysDone)
        }

    @Test
    fun `delete removes the decision`() =
        runTest {
            editor(1).delete()

            assertTrue(dao.rows.value.isEmpty())
        }
}
