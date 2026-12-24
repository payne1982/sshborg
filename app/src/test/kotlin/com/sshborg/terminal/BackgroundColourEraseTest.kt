package com.sshborg.terminal

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * `bce` — background colour erase — which the app promises and now keeps.
 *
 * A session is opened with `TERM=xterm-256color`, and that terminfo entry carries `bce`. It is
 * read: ncurses sees the capability and stops writing out coloured spaces, setting the colour once
 * and asking for an erase instead. Erasing to a default cell then threw the colour away, and a
 * program that painted a background came out in stripes — the colour wherever it had written
 * characters, the app's own background wherever it had only cleared. That is what a coloured
 * `htop` looked like, and it is the thing these tests stop coming back.
 *
 * Every erasing operation is covered, because ncurses chooses between them on its own and a cure
 * for `ED` alone would have left the same stripes somewhere else.
 */
class BackgroundColourEraseTest {

    private val blue = 4

    private fun emulator(cols: Int = 20, rows: Int = 6) = TerminalEmulator(cols, rows)

    /** The background of the cell at [row], [col] as the screen holds it. */
    private fun bgAt(e: TerminalEmulator, row: Int, col: Int): Int = e.buffer.getCell(row, col).style.bg

    private fun wholeRowIsBlue(e: TerminalEmulator, row: Int) {
        for (c in 0 until e.buffer.columns) {
            assertEquals("row $row col $c", blue, bgAt(e, row, c))
        }
    }

    @Test fun `clearing the screen keeps the colour that was selected`() {
        val e = emulator()
        e.process("\u001b[44m\u001b[2J")
        for (r in 0 until e.buffer.rows) wholeRowIsBlue(e, r)
    }

    @Test fun `clearing to the end of the line keeps it`() {
        val e = emulator()
        e.process("\u001b[44mabc\u001b[K")
        // The text is there and coloured, and so is everything after it.
        assertEquals(blue, bgAt(e, 0, 0))
        for (c in 3 until e.buffer.columns) assertEquals("col $c", blue, bgAt(e, 0, c))
    }

    @Test fun `clearing from the start of the line keeps it`() {
        val e = emulator()
        e.process("\u001b[44mabcdef\u001b[1K")
        for (c in 0..5) assertEquals("col $c", blue, bgAt(e, 0, c))
    }

    @Test fun `erasing n characters keeps it`() {
        val e = emulator()
        e.process("\u001b[44m\u001b[5X")
        for (c in 0 until 5) assertEquals("col $c", blue, bgAt(e, 0, c))
    }

    @Test fun `the line that scrolls in at the bottom is painted too`() {
        // The one that matters for anything that tails a log: every new line at the foot of the
        // screen would otherwise arrive in the theme's colour and stripe the output as it moved.
        val e = emulator(rows = 4)
        e.process("\u001b[44m")
        e.process("one\r\ntwo\r\nthree\r\nfour\r\nfive\r\n")
        wholeRowIsBlue(e, e.buffer.rows - 1)
    }

    @Test fun `inserted and deleted lines are painted too`() {
        val e = emulator(rows = 6)
        e.process("\u001b[44m\u001b[2;1H\u001b[2L")   // two blank lines inserted at row 2
        wholeRowIsBlue(e, 1)
        wholeRowIsBlue(e, 2)

        val d = emulator(rows = 6)
        d.process("\u001b[44m\u001b[1;1H\u001b[2M")   // two lines deleted, two arrive at the foot
        wholeRowIsBlue(d, d.buffer.rows - 1)
    }

    @Test fun `inserting and deleting characters paints the gap`() {
        val e = emulator()
        e.process("\u001b[44mabcdef\u001b[1;1H\u001b[3@")  // three blanks pushed in at the left
        for (c in 0 until 3) assertEquals("col $c", blue, bgAt(e, 0, c))

        val d = emulator()
        d.process("\u001b[44mabcdef\u001b[1;1H\u001b[3P")  // three deleted, three blanks at the right
        for (c in d.buffer.columns - 3 until d.buffer.columns) {
            assertEquals("col $c", blue, bgAt(d, 0, c))
        }
    }

    @Test fun `with no colour selected nothing changes`() {
        // The commonest case by far, and the one that must stay exactly as it was: a plain erase
        // leaves plain cells, carrying no style of their own.
        val e = emulator()
        e.process("hello\u001b[2J")
        for (r in 0 until e.buffer.rows) {
            for (c in 0 until e.buffer.columns) {
                assertEquals("row $r col $c", TextStyle.DEFAULT, e.buffer.getCell(r, c).style)
            }
        }
    }

    @Test fun `resetting the colour before erasing erases plainly`() {
        // How a well-behaved program leaves the screen, and how mosh repaints after a resize:
        // `ESC[0m` and then the clear. Nothing of the old colour may survive that.
        val e = emulator()
        e.process("\u001b[44m\u001b[2J\u001b[0m\u001b[2J")
        for (r in 0 until e.buffer.rows) {
            for (c in 0 until e.buffer.columns) {
                assertEquals("row $r col $c", TextStyle.DEFAULT, e.buffer.getCell(r, c).style)
            }
        }
    }

    @Test fun `under inverse video the erase carries the swap, not a guess at the colour`() {
        // With `ESC[7m` the colour the screen shows as its background is the foreground one. The
        // swap belongs where the colours are resolved, so what has to survive here is the flag.
        val e = emulator()
        e.process("\u001b[7m\u001b[2J")
        val style = e.buffer.getCell(0, 0).style
        assertTrue("inverse should have been kept", style.inverse)
    }

    @Test fun `only the background travels, not the rest of the pen`() {
        // Bold and underline belong to the text being erased, not to the space left behind. An
        // underline surviving an erase would draw a line across an empty screen.
        val e = emulator()
        e.process("\u001b[1;4;31;44m\u001b[2J")
        val style = e.buffer.getCell(0, 0).style
        assertEquals(blue, style.bg)
        assertFalse("bold should not survive an erase", style.bold)
        assertFalse("underline should not survive an erase", style.underline)
    }
}
