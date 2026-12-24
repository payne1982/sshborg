package com.sshborg.terminal

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * The alternate screen gives the screen back exactly as it was.
 *
 * Written after a report that quitting htop left the old screen coloured and the prompt halfway
 * down it, following the work that made erasing honour the background colour. The question this
 * answers is narrow and worth being sure of: does `?1049l` still put back what `?1049h` took away,
 * cell for cell and style for style, now that a blank cell can carry a colour?
 */
class AlternateScreenRestoreTest {

    private fun cells(em: TerminalEmulator): List<Triple<Int, Int, TextStyle>> =
        (0 until em.buffer.rows).flatMap { r ->
            (0 until em.buffer.columns).map { c ->
                val cell = em.buffer.getCell(r, c)
                Triple(cell.code, r * 100 + c, cell.style)
            }
        }

    @Test fun `what was on the screen comes back, cell for cell`() {
        val em = TerminalEmulator(20, 6)
        em.process("plain line\r\n")
        em.process("\u001b[31mred line\u001b[0m\r\n")
        em.process("\u001b[42msomething on green\u001b[0m\r\n")
        em.process("prompt $ ")
        val before = cells(em)
        val cursorRow = em.buffer.cursorRow
        val cursorCol = em.buffer.cursorCol

        // A full-screen program's whole life: in, paint the lot blue, out.
        em.process("\u001b[?1049h")
        em.process("\u001b[44m\u001b[2J\u001b[Hheader\r\nrows and rows\r\n")
        em.process("\u001b[?1049l")

        assertEquals("the screen did not come back as it was", before, cells(em))
        assertEquals("the cursor came back on the wrong row", cursorRow, em.buffer.cursorRow)
        assertEquals("the cursor came back in the wrong column", cursorCol, em.buffer.cursorCol)
    }

    @Test fun `and nothing the program left selected leaks into it`() {
        // The one the background-colour erase could plausibly have broken: a program that exits
        // without resetting its colour. What it chose must not reach the screen underneath.
        val em = TerminalEmulator(20, 6)
        em.process("before")
        val before = cells(em)

        em.process("\u001b[?1049h\u001b[41m\u001b[2J")
        em.process("\u001b[?1049l")   // still red, deliberately not reset

        assertEquals(before, cells(em))
    }

    @Test fun `the screen underneath is not scrolled by the program either`() {
        val em = TerminalEmulator(20, 4)
        em.process("one\r\ntwo\r\nthree\r\nfour")
        val before = cells(em)
        val scrollbackBefore = em.buffer.scrollbackSize

        em.process("\u001b[?1049h")
        em.process("\u001b[43m")
        repeat(20) { em.process("filling the alt screen\r\n") }
        em.process("\u001b[?1049l")

        assertEquals(before, cells(em))
        assertEquals(
            "the alternate screen pushed lines into the history",
            scrollbackBefore,
            em.buffer.scrollbackSize,
        )
    }

    @Test fun `a resize while the program is up does not lose the screen underneath`() {
        // The one the screenshots caught. On a phone the terminal changes height while a program
        // is running — the title bar retracts, the keyboard comes or goes — and the screen saved
        // on the way in no longer has the shape of the screen it has to be put back onto.
        val em = TerminalEmulator(40, 10)
        em.process("line one\r\nline two\r\npayne@fatberry:~ $ htop\r\n")

        em.process("\u001b[?1049h")
        em.process("\u001b[44m\u001b[2J\u001b[Hfull screen program")
        em.resize(40, 12)                 // two rows more: the title bar retracted
        em.process("\u001b[?1049l")

        val rows = (0 until em.buffer.rows).map { em.buffer.getRowText(it) }
        assertEquals("the screen underneath did not come back", "line one", rows[0])
        assertEquals("", rows.firstOrNull { it.contains("full screen program") } ?: "")
    }

    @Test fun `a colour chosen with OSC survives the trip, because it is not the screen's`() {
        // OSC 10 and 11 are the terminal's own colours, not a cell's: a full-screen program coming
        // and going must not disturb them, and must not be able to undo them either.
        val em = TerminalEmulator(20, 4)
        em.useThemeColours(IntArray(256), 0xFFCCCCCC.toInt(), 0xFF000000.toInt())
        em.process("\u001b]11;#123456\u0007")
        val chosen = em.chosenBackground

        em.process("\u001b[?1049h\u001b[2J\u001b[?1049l")

        assertEquals(chosen, em.chosenBackground)
    }
}
