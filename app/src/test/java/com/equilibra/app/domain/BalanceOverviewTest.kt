package com.equilibra.app.domain

import com.equilibra.app.data.local.entity.DecisionEntity
import com.equilibra.app.data.local.entity.DecisionResult
import com.equilibra.app.data.local.entity.FindingEntity
import com.equilibra.app.data.local.entity.FindingType
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class BalanceOverviewTest {
    @Test
    fun `findings are counted per type, every type is present`() {
        val counts =
            BalanceOverview.countFindings(
                listOf(
                    FindingEntity(text = "p1", type = FindingType.PROBLEM),
                    FindingEntity(text = "p2", type = FindingType.PROBLEM),
                    FindingEntity(text = "h", type = FindingType.HABIT),
                ),
            )

        assertEquals(mapOf(FindingType.PROBLEM to 2, FindingType.HABIT to 1, FindingType.NEED to 0), counts)
    }

    @Test
    fun `decisions are counted per result, every result is present`() {
        val day = LocalDate.of(2026, 11, 2)
        val counts =
            BalanceOverview.countDecisions(
                listOf(
                    DecisionEntity(text = "a", startDate = day, result = DecisionResult.WORKED),
                    DecisionEntity(text = "b", startDate = day),
                ),
            )

        assertEquals(mapOf(DecisionResult.PENDING to 1, DecisionResult.WORKED to 1, DecisionResult.DID_NOT_WORK to 0), counts)
    }
}
