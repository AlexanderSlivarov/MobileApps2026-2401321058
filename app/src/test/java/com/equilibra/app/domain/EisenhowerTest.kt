package com.equilibra.app.domain

import com.equilibra.app.data.local.entity.TaskEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class EisenhowerTest {
    @Test
    fun `important and urgent give the four groups`() {
        assertEquals(EisenhowerGroup.I, Eisenhower.groupOf(isImportant = true, isUrgent = true))
        assertEquals(EisenhowerGroup.II, Eisenhower.groupOf(isImportant = true, isUrgent = false))
        assertEquals(EisenhowerGroup.III, Eisenhower.groupOf(isImportant = false, isUrgent = true))
        assertEquals(EisenhowerGroup.IV, Eisenhower.groupOf(isImportant = false, isUrgent = false))
    }

    @Test
    fun `groups come in the order I to IV and my order stays inside a group`() {
        val later = TaskEntity(id = 1, title = "later", position = 0)
        val planA = TaskEntity(id = 2, title = "plan A", position = 1, isImportant = true)
        val now = TaskEntity(id = 3, title = "now", position = 2, isImportant = true, isUrgent = true)
        val planB = TaskEntity(id = 4, title = "plan B", position = 3, isImportant = true)

        val ordered = Eisenhower.inGroupOrder(listOf(later, planA, now, planB))

        assertEquals(listOf("now", "plan A", "plan B", "later"), ordered.map { it.title })
    }
}
