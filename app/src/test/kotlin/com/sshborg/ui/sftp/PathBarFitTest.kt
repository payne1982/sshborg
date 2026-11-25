package com.sshborg.ui.sftp

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * The rule the path bar cuts by: the end of the path survives, the front is what goes.
 */
class PathBarFitTest {

    @Test
    fun `a path that fits drops nothing`() {
        assertEquals(0, crumbsToDrop(listOf(20, 40, 40), ellipsisWidth = 30, maxWidth = 200, maxLines = 2))
    }

    @Test
    fun `two lines are used before anything is dropped`() {
        // 300 of crumbs, 200 to a line: two lines hold it, so nothing is cut.
        assertEquals(0, crumbsToDrop(listOf(100, 100, 100), ellipsisWidth = 30, maxWidth = 200, maxLines = 2))
    }

    @Test
    fun `the crumbs that go are the leading ones`() {
        // Five crumbs of 100 in two lines of 200 is 100 too many; dropping the first two and
        // paying 30 for the ellipsis brings it back inside.
        assertEquals(2, crumbsToDrop(listOf(100, 100, 100, 100, 100), ellipsisWidth = 30, maxWidth = 200, maxLines = 2))
    }

    @Test
    fun `the ellipsis is paid for out of the room it makes`() {
        // One line of 200. Two crumbs of 100 fit exactly; add a third and the ellipsis (30) plus
        // one crumb (100) is all that is left room for.
        assertEquals(2, crumbsToDrop(listOf(100, 100, 100), ellipsisWidth = 30, maxWidth = 200, maxLines = 1))
    }

    @Test
    fun `the last crumb is kept even when it does not fit`() {
        assertEquals(2, crumbsToDrop(listOf(100, 100, 500), ellipsisWidth = 30, maxWidth = 200, maxLines = 1))
    }

    @Test
    fun `a single crumb is never dropped`() {
        assertEquals(0, crumbsToDrop(listOf(900), ellipsisWidth = 30, maxWidth = 200, maxLines = 2))
        assertEquals(0, crumbsToDrop(emptyList(), ellipsisWidth = 30, maxWidth = 200, maxLines = 2))
    }

    @Test
    fun `an unmeasured bar drops nothing`() {
        // First composition, before the bar knows how wide it is: show everything rather than
        // decide on a width of zero.
        assertEquals(0, crumbsToDrop(listOf(100, 100, 100), ellipsisWidth = 30, maxWidth = 0, maxLines = 2))
    }

    @Test
    fun `wrapping counts the lines a greedy layout would use`() {
        assertEquals(1, linesNeeded(listOf(50, 50, 100), maxWidth = 200))
        assertEquals(2, linesNeeded(listOf(50, 50, 101), maxWidth = 200))
        // A crumb wider than the line gets a line of its own and does not take the next one down.
        assertEquals(2, linesNeeded(listOf(300, 50), maxWidth = 200))
        assertEquals(0, linesNeeded(emptyList(), maxWidth = 200))
    }
}
