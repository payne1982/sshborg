package com.sshborg.terminal

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor

/**
 * The one property the painting depends on: **the rows tile**.
 *
 * A seam between two of them is not a cosmetic matter of one pixel being the wrong colour — it is
 * the terminal's own background showing through a surface the far end asked to be solid, which is
 * what issue #24 was. So what is asserted here is the join, by walking the pixels the drawing code
 * would fill and counting how many times each is covered. Once is right. Zero is a seam, twice is
 * a double-painted line under the semi-transparent selection overlay.
 *
 * The awkward cell sizes are the point. The device in #24 measured about 27.06, and a font or a
 * text size nobody has tried yet will report something else again; nothing here may depend on the
 * fraction being small, or on there being one at all.
 */
class CellGridTest {

    private val sizes = listOf(
        27.0625f,  // the one measured in #24: one row in sixteen comes out a pixel taller
        27.3f, 26.84f, 31.5f, 19.07f, 48.999f, 12.5f,
        27f,       // an integer cell, which must stay perfectly uniform
        1f,
    )

    /** How many times each pixel would be painted, filling [count] cells the way [TerminalView] does. */
    private fun coverage(count: Int, cell: Float): IntArray {
        val painted = IntArray(CellGrid.edge(count, cell).toInt())
        for (i in 0 until count) {
            val from = CellGrid.edge(i, cell).toInt()
            val to = CellGrid.edge(i + 1, cell).toInt()
            for (p in from until to) painted[p]++
        }
        return painted
    }

    @Test fun `every pixel of the grid is painted exactly once`() {
        for (cell in sizes) {
            val painted = coverage(count = 60, cell = cell)
            for (p in painted.indices) {
                assertEquals("cell=$cell pixel=$p was painted ${painted[p]} times", 1, painted[p])
            }
        }
    }

    @Test fun `a wide cell covers the two it spans and no more`() {
        // A CJK character or an emoji is filled as one rectangle two columns across. It has to
        // reach exactly as far as the pair would: a pixel short is a seam mid-glyph, a pixel over
        // is a line painted twice.
        for (cell in sizes) {
            val count = 60
            val wideAt = 20
            val painted = IntArray(CellGrid.edge(count, cell).toInt())
            var i = 0
            while (i < count) {
                val span = if (i == wideAt) 2 else 1
                val from = CellGrid.edge(i, cell).toInt()
                val to = CellGrid.edge(i + span, cell).toInt()
                for (p in from until to) painted[p]++
                i += span
            }
            for (p in painted.indices) {
                assertEquals("cell=$cell pixel=$p was painted ${painted[p]} times", 1, painted[p])
            }
        }
    }

    @Test fun `every edge is a whole pixel`() {
        for (cell in sizes) {
            for (r in 0 until 400) {
                val e = CellGrid.edge(r, cell)
                assertEquals("cell=$cell row=$r", e, floor(e), 0f)
            }
        }
    }

    @Test fun `a row is never more than a pixel off its true height`() {
        // The worry this answers: that snapping makes rows two pixels taller or shorter than they
        // should be, and that the error grows down the screen. It cannot — every edge is anchored
        // to its own index rather than accumulated from the one above it.
        for (cell in sizes) {
            val low = floor(cell).toInt()
            val high = ceil(cell).toInt()
            for (r in 0 until 400) {
                val h = (CellGrid.edge(r + 1, cell) - CellGrid.edge(r, cell)).toInt()
                assertTrue("cell=$cell row=$r height=$h", h == low || h == high)
            }
        }
    }

    @Test fun `an edge never drifts more than half a pixel from the exact position`() {
        for (cell in sizes) {
            for (r in 0 until 4000) {
                val drift = abs(CellGrid.edge(r, cell) - r * cell)
                assertTrue("cell=$cell row=$r drift=$drift", drift <= 0.5f + 1e-3f)
            }
        }
    }

    @Test fun `the grid starts at zero`() {
        for (cell in sizes) assertEquals(0f, CellGrid.edge(0, cell), 0f)
    }

    @Test fun `an integer cell size leaves every row identical`() {
        for (r in 0 until 400) {
            assertEquals(27f, CellGrid.edge(r + 1, 27f) - CellGrid.edge(r, 27f), 0f)
        }
    }

    @Test fun `the naive way of doing it is the one that leaves seams`() {
        // Not a test of production code: a guard on the reasoning, so that anyone tempted to go
        // back to "top of this row plus a height" can see from here what it costs. At 27.0625 the
        // rounded height is 27 every time, and by row sixteen the rows are a whole pixel above
        // where they belong — which is the drift [edge] exists to refuse.
        val cell = 27.0625f
        var accumulated = 0f
        var worst = 0f
        for (r in 0 until 400) {
            worst = maxOf(worst, abs(accumulated - r * cell))
            accumulated += cell.toInt().toFloat()
        }
        assertTrue("the naive drift should be large, was $worst", worst > 20f)
    }
}
