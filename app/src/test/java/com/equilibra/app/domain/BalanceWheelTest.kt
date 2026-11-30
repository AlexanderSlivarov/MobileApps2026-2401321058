package com.equilibra.app.domain

import com.equilibra.app.data.local.entity.WheelScoreEntity
import com.equilibra.app.data.local.entity.WheelSector
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BalanceWheelTest {
    @Test
    fun `no stored scores means no rating yet`() {
        assertNull(BalanceWheel.scoresOf(emptyList()))
    }

    @Test
    fun `every indicator gets a score, missing ones get the middle of the scale`() {
        val scores = BalanceWheel.scoresOf(listOf(WheelScoreEntity(WheelSector.STRESS, 2)))!!

        assertEquals(WheelSector.entries.size, scores.size)
        assertEquals(2, scores[WheelSector.STRESS])
        assertEquals(BalanceWheel.DEFAULT_SCORE, scores[WheelSector.MOTIVATION])
    }

    @Test
    fun `for stress and workload a high score is not good`() {
        assertFalse(BalanceWheel.isHighGood(WheelSector.STRESS))
        assertFalse(BalanceWheel.isHighGood(WheelSector.WORKLOAD))
        assertTrue(BalanceWheel.isHighGood(WheelSector.MOTIVATION))
        assertTrue(BalanceWheel.isHighGood(WheelSector.REST_QUALITY))
    }
}
