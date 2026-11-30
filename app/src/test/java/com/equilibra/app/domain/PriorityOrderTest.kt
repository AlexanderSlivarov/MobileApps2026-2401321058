package com.equilibra.app.domain

import com.equilibra.app.data.local.entity.TaskEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PriorityOrderTest {
    private val a = TaskEntity(id = 1, title = "A", position = 0)
    private val b = TaskEntity(id = 2, title = "B", position = 1)
    private val c = TaskEntity(id = 3, title = "C", position = 2)

    @Test
    fun `moving up swaps with the one above and returns only those two`() {
        val changed = PriorityOrder.move(listOf(a, b, c), taskId = 2, up = true)

        assertEquals(mapOf(2L to 0, 1L to 1), changed.associate { it.id to it.position })
    }

    @Test
    fun `moving down swaps with the one below`() {
        val changed = PriorityOrder.move(listOf(a, b, c), taskId = 2, up = false)

        assertEquals(mapOf(3L to 1, 2L to 2), changed.associate { it.id to it.position })
    }

    @Test
    fun `the first can't go up and the last can't go down`() {
        assertTrue(PriorityOrder.move(listOf(a, b, c), taskId = 1, up = true).isEmpty())
        assertTrue(PriorityOrder.move(listOf(a, b, c), taskId = 3, up = false).isEmpty())
    }

    @Test
    fun `an unknown priority does nothing`() {
        assertTrue(PriorityOrder.move(listOf(a, b, c), taskId = 99, up = true).isEmpty())
    }

    @Test
    fun `renumber after a drag saves only the moved ones`() {
        val changed = PriorityOrder.renumber(listOf(c, a, b))

        assertEquals(mapOf(3L to 0, 1L to 1, 2L to 2), changed.associate { it.id to it.position })
    }

    @Test
    fun `renumber with the same order changes nothing`() {
        assertTrue(PriorityOrder.renumber(listOf(a, b, c)).isEmpty())
    }
}
