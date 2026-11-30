package com.equilibra.app.domain

import com.equilibra.app.data.local.entity.FindingEntity
import com.equilibra.app.data.local.entity.FindingType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FiveWhysTest {
    @Test
    fun `the deepest cause is the last answer that was filled in`() {
        assertEquals("tired", FiveWhys.rootCause(listOf("big task", " tired ", "", "", "")))
    }

    @Test
    fun `no answers means no cause yet`() {
        assertNull(FiveWhys.rootCause(listOf("", " ", "", "", "")))
    }

    @Test
    fun `only problems with at least one answer count as traced`() {
        val findings =
            listOf(
                FindingEntity(text = "traced", type = FindingType.PROBLEM, why1 = "because"),
                FindingEntity(text = "not traced", type = FindingType.PROBLEM),
                FindingEntity(text = "a habit", type = FindingType.HABIT, why1 = "ignored"),
            )

        assertEquals(1, FiveWhys.countAnalyzed(findings))
    }
}
