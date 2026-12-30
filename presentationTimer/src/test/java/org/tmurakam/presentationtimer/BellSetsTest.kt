package org.tmurakam.presentationtimer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BellSetsTest {
    private val three = BellSets(listOf(BellSet("a"), BellSet("b"), BellSet("c")), currentIndex = 1)

    @Test
    fun addUsesUnusedNameAndKeepsCurrent() {
        val added = BellSets(listOf(BellSet("Set 2"))).add { "Set $it" }
        assertEquals(listOf("Set 2", "Set 3"), added.sets.map { it.name })
        assertEquals(0, added.currentIndex)
    }

    @Test
    fun removingCurrentSelectsPrevious() {
        assertEquals("a", three.remove(1).current.name)
    }

    @Test
    fun removingBeforeCurrentKeepsSameSet() {
        assertEquals("b", three.remove(0).current.name)
    }

    @Test
    fun removingAfterCurrentKeepsSameSet() {
        assertEquals("b", three.remove(2).current.name)
    }

    @Test
    fun removingFirstCurrentSelectsNext() {
        assertEquals("b", three.select(0).remove(0).current.name)
    }

    @Test
    fun cannotRemoveLastSetOrRunningSet() {
        assertFalse(BellSets(listOf(BellSet("a"))).canRemove(0, false))
        assertFalse(three.canRemove(1, true))
        assertTrue(three.canRemove(0, true))
    }

    @Test
    fun updateChangesOnlyThatSet() {
        val updated = three.update(2) { it.copy(target = 3) }
        assertEquals(listOf(2, 2, 3), updated.sets.map { it.target })
    }
}
