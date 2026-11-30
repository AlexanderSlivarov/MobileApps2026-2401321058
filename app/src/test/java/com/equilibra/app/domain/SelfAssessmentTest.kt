package com.equilibra.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SelfAssessmentTest {
    @Test
    fun `nothing answered at first`() {
        assertNull(SelfAssessment.answerAt("", 0))
        assertEquals(0, SelfAssessment.answeredCount(""))
    }

    @Test
    fun `an answer is saved in its own place`() {
        val answers = SelfAssessment.withAnswer("", index = 3, option = 2)

        assertEquals("---2--------", answers)
        assertEquals(2, SelfAssessment.answerAt(answers, 3))
        assertEquals(1, SelfAssessment.answeredCount(answers))
    }

    @Test
    fun `choosing again replaces the old answer`() {
        val answers = SelfAssessment.withAnswer("0", index = 0, option = 1)

        assertEquals(1, SelfAssessment.answerAt(answers, 0))
    }

    @Test
    fun `a broken character counts as not answered`() {
        assertNull(SelfAssessment.answerAt("9", 0))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `there is no fourth option`() {
        SelfAssessment.withAnswer("", index = 0, option = 3)
    }

    @Test
    fun `the two halves have 6 questions each`() {
        assertEquals(6, SelfAssessment.WHO_AM_I.count())
        assertEquals(6, SelfAssessment.HOW_I_MANAGE_TIME.count())
    }
}
