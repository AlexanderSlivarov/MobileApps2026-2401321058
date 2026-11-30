package com.equilibra.app.ui

import androidx.lifecycle.SavedStateHandle
import com.equilibra.app.data.local.entity.ProfileEntity
import com.equilibra.app.data.local.entity.WheelScoreEntity
import com.equilibra.app.data.local.entity.WheelSector
import com.equilibra.app.data.repository.BalanceWheelRepository
import com.equilibra.app.data.repository.ProfileRepository
import com.equilibra.app.domain.BalanceWheel
import com.equilibra.app.fakes.FakeProfileDao
import com.equilibra.app.fakes.FakeWheelDao
import com.equilibra.app.fakes.MainDispatcherRule
import com.equilibra.app.ui.selfassessment.SelfAssessmentViewModel
import com.equilibra.app.ui.selfassessment.SelfEditViewModel
import com.equilibra.app.ui.selfassessment.WheelEditViewModel
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class SelfAssessmentViewModelsTest {
    @get:Rule
    val mainRule = MainDispatcherRule()

    private val profileDao = FakeProfileDao(ProfileEntity(selfAnswers = "0", manageTimeNote = "Plan at night"))
    private val wheelDao = FakeWheelDao()

    @Test
    fun `Me shows the profile and no wheel before the first rating`() =
        runTest {
            val viewModel = SelfAssessmentViewModel(ProfileRepository(profileDao), BalanceWheelRepository(wheelDao))
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.profile.collect {} }
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.wheel.collect {} }

            assertEquals("Plan at night", viewModel.profile.value.manageTimeNote)
            assertNull(viewModel.wheel.value)
        }

    @Test
    fun `an empty profile is shown before anything is saved`() =
        runTest {
            val viewModel = SelfAssessmentViewModel(ProfileRepository(FakeProfileDao()), BalanceWheelRepository(wheelDao))
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.profile.collect {} }

            assertEquals("", viewModel.profile.value.selfAnswers)
        }

    @Test
    fun `rating my state starts in the middle and saves every indicator`() =
        runTest {
            val viewModel = WheelEditViewModel(BalanceWheelRepository(wheelDao))
            viewModel.load()
            assertEquals(BalanceWheel.DEFAULT_SCORE, viewModel.scores[WheelSector.STRESS])

            viewModel.scores[WheelSector.STRESS] = 2
            viewModel.save()

            assertEquals(WheelSector.entries.size, wheelDao.rows.value.size)
            assertEquals(
                2,
                wheelDao.rows.value
                    .first { it.sector == WheelSector.STRESS }
                    .score,
            )
        }

    @Test
    fun `rating again starts from my saved scores`() =
        runTest {
            wheelDao.rows.value = listOf(WheelScoreEntity(WheelSector.WORKLOAD, 4))
            val viewModel = WheelEditViewModel(BalanceWheelRepository(wheelDao))
            viewModel.load()

            assertEquals(4, viewModel.scores[WheelSector.WORKLOAD])
        }

    @Test
    fun `editing one half keeps the other half's words`() =
        runTest {
            val viewModel =
                SelfEditViewModel(
                    SavedStateHandle(mapOf(SelfEditViewModel.ARG_PART to SelfEditViewModel.PART_WHO_AM_I)),
                    ProfileRepository(profileDao),
                )
            assertEquals(0..5, viewModel.questions)
            viewModel.loadProfile()

            viewModel.choose(questionIndex = 1, option = 2)
            viewModel.save("  I work and study ")

            val saved = profileDao.row.value!!
            assertEquals("02----------", saved.selfAnswers)
            assertEquals("I work and study", saved.whoAmINote)
            assertEquals("Plan at night", saved.manageTimeNote)
        }

    @Test
    fun `the second half has its own questions and words`() =
        runTest {
            val viewModel =
                SelfEditViewModel(
                    SavedStateHandle(mapOf(SelfEditViewModel.ARG_PART to SelfEditViewModel.PART_MANAGE_TIME)),
                    ProfileRepository(profileDao),
                )
            assertEquals(6..11, viewModel.questions)
            viewModel.loadProfile()

            viewModel.save("Plan in the morning")

            assertEquals("Plan in the morning", profileDao.row.value!!.manageTimeNote)
        }
}
