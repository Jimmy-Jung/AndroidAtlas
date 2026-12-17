// JunyoungJung · 2026-12-17
package org.androidatlas.tasks

import org.junit.Assert.*
import org.junit.Test

class BoardTest {
    private val first = Task(1, "물 주기", done = true)
    private val second = Task(2, "물 주기")

    @Test fun twoIds() {
        assertNotEquals(first.id, second.id)
        assertEquals(first.title, second.title)
        val board = Board(listOf(first, second), Panel())
        assertEquals(1, board.left)
        assertEquals(listOf(first, second), board.visible)
    }

    @Test fun filterOnlyChangesVisibleRows() {
        val board = Board(listOf(first, second), Panel(pending = true))
        assertEquals(listOf(second), board.visible)
        assertEquals(1, board.left)
        assertEquals(2, board.rows.size)
    }

    @Test fun selectionFollowsId() {
        val board = Board(listOf(second, first), Panel(selected = 2L))
        assertEquals(second, board.detail)
        assertNull(board.copy(rows = listOf(first)).detail)
    }

    @Test fun noPendingRows() {
        val board = Board(listOf(first), Panel(pending = true))
        assertEquals(0, board.left)
        assertTrue(board.visible.isEmpty())
    }
}
