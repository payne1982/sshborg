package com.sshborg.terminal

import com.sshborg.terminal.TerminalEmulator.Pointer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * What a mouse button looks like on the wire, and when it is allowed to be sent at all.
 *
 * Issue #23: scrolling worked and clicking did nothing, because the wheel was the only report the
 * terminal could produce. These cover the other ones, both encodings, and the gate in front of
 * them — the mode the application asked for decides what counts, and a terminal nobody has asked
 * must stay silent, since every one of these bytes arrives at a shell as if it had been typed.
 *
 * Only a real mouse reaches any of this. A finger still asks for the keyboard, which is the
 * decision not taken yet.
 */
class MouseReportTest {

    private fun emulator(mode: String = "", sgr: Boolean = true): TerminalEmulator {
        val em = TerminalEmulator(80, 24)
        if (mode.isNotEmpty()) em.process("\u001b[?${mode}h")
        if (sgr) em.process("\u001b[?1006h")
        return em
    }

    private fun text(bytes: ByteArray?) = bytes?.let { String(it, Charsets.ISO_8859_1) }

    // --- The modern encoding ---

    @Test fun `a left click goes down and comes up again`() {
        val em = emulator("1000")
        assertEquals("\u001b[<0;11;6M", text(em.mousePointerReport(Pointer.Press, 0, 10, 5)))
        assertEquals("\u001b[<0;11;6m", text(em.mousePointerReport(Pointer.Release, 0, 10, 5)))
    }

    @Test fun `the coordinates are one-based on the wire`() {
        val em = emulator("1000")
        assertEquals("\u001b[<0;1;1M", text(em.mousePointerReport(Pointer.Press, 0, 0, 0)))
    }

    @Test fun `middle and right have their own numbers`() {
        val em = emulator("1000")
        assertEquals("\u001b[<1;1;1M", text(em.mousePointerReport(Pointer.Press, 1, 0, 0)))
        assertEquals("\u001b[<2;1;1M", text(em.mousePointerReport(Pointer.Press, 2, 0, 0)))
    }

    @Test fun `modifiers are added to the button`() {
        val em = emulator("1000")
        // shift 4, alt 8, ctrl 16, summed onto the button — a right click with ctrl is 2 + 16.
        assertEquals("\u001b[<18;1;1M", text(em.mousePointerReport(Pointer.Press, 2, 0, 0, 16)))
        assertEquals("\u001b[<12;1;1M", text(em.mousePointerReport(Pointer.Press, 0, 0, 0, 4 + 8)))
    }

    @Test fun `a drag carries the button it is dragging with`() {
        val em = emulator("1002")
        assertEquals("\u001b[<32;3;3M", text(em.mousePointerReport(Pointer.Drag, 0, 2, 2)))
        assertEquals("\u001b[<34;3;3M", text(em.mousePointerReport(Pointer.Drag, 2, 2, 2)))
    }

    @Test fun `a hover carries no button at all`() {
        val em = emulator("1003")
        assertEquals("\u001b[<35;3;3M", text(em.mousePointerReport(Pointer.Hover, -1, 2, 2)))
    }

    // --- The gate ---

    @Test fun `a terminal nobody asked says nothing`() {
        val em = emulator()
        for (what in Pointer.entries) assertNull(em.mousePointerReport(what, 0, 1, 1))
    }

    @Test fun `1000 wants buttons and not movement`() {
        val em = emulator("1000")
        assertEquals("\u001b[<0;1;1M", text(em.mousePointerReport(Pointer.Press, 0, 0, 0)))
        assertNull("a drag is not part of ?1000", em.mousePointerReport(Pointer.Drag, 0, 0, 0))
        assertNull("nor is a hover", em.mousePointerReport(Pointer.Hover, -1, 0, 0))
    }

    @Test fun `1002 adds the drag but still not the hover`() {
        val em = emulator("1002")
        assertEquals("\u001b[<32;1;1M", text(em.mousePointerReport(Pointer.Drag, 0, 0, 0)))
        assertNull(em.mousePointerReport(Pointer.Hover, -1, 0, 0))
    }

    @Test fun `1003 wants everything, hovering included`() {
        val em = emulator("1003")
        assertEquals("\u001b[<35;1;1M", text(em.mousePointerReport(Pointer.Hover, -1, 0, 0)))
        assertEquals("\u001b[<32;1;1M", text(em.mousePointerReport(Pointer.Drag, 0, 0, 0)))
        assertEquals("\u001b[<0;1;1M", text(em.mousePointerReport(Pointer.Press, 0, 0, 0)))
    }

    @Test fun `a button that is not a button is refused`() {
        val em = emulator("1000")
        assertNull(em.mousePointerReport(Pointer.Press, -1, 0, 0))
        assertNull(em.mousePointerReport(Pointer.Press, 3, 0, 0))
    }

    // --- The old encoding, for whatever does not ask for ?1006 ---

    @Test fun `without 1006 the report is three offset bytes`() {
        val em = emulator("1000", sgr = false)
        assertEquals(
            listOf(0x1B, '['.code, 'M'.code, 32 + 0, 32 + 11, 32 + 6),
            em.mousePointerReport(Pointer.Press, 0, 10, 5)!!.map { it.toInt() and 0xFF },
        )
    }

    @Test fun `and a release there cannot name its button, so it says three`() {
        val em = emulator("1000", sgr = false)
        val report = em.mousePointerReport(Pointer.Release, 2, 0, 0)!!.map { it.toInt() and 0xFF }
        assertEquals(32 + 3, report[3])
    }

    @Test fun `past column 223 the old encoding gives up rather than lie`() {
        // One byte a field, offset by 32: there is no way to say 224. A wrong cell is worse than
        // none, so nothing is sent — and anything modern asks for ?1006, where this cannot arise.
        val em = emulator("1000", sgr = false)
        assertNull(em.mousePointerReport(Pointer.Press, 0, 223, 0))
        assertNull(em.mousePointerReport(Pointer.Press, 0, 0, 223))
        val wide = emulator("1000")
        assertEquals("\u001b[<0;300;1M", text(wide.mousePointerReport(Pointer.Press, 0, 299, 0)))
    }

    // --- What htop does on the way out ---

    @Test fun `turning two modes off in one sequence turns both off`() {
        // The real sequence, from a captured htop exit: stop the SGR encoding *and* stop
        // reporting. Reading only the first parameter left the terminal convinced a program still
        // wanted the mouse, and every click afterwards would have gone to the shell as rubbish.
        val em = emulator("1000")
        em.process("\u001b[?1006;1000l")
        assertNull(em.mousePointerReport(Pointer.Press, 0, 0, 0))
    }

    @Test fun `and a blanket reset cannot cancel a mode the program still wants`() {
        // ?1002 is in force; an application clearing all three must not leave it half off.
        val em = emulator("1002")
        em.process("\u001b[?1000l")
        assertEquals("\u001b[<32;1;1M", text(em.mousePointerReport(Pointer.Drag, 0, 0, 0)))
        em.process("\u001b[?1002l")
        assertNull(em.mousePointerReport(Pointer.Drag, 0, 0, 0))
    }

    @Test fun `the wheel still reports what it always did`() {
        val em = emulator("1000")
        assertEquals("\u001b[<64;4;3M", text(em.mouseWheelReport(up = true, col = 3, row = 2)))
        assertEquals("\u001b[<65;4;3M", text(em.mouseWheelReport(up = false, col = 3, row = 2)))
    }
}
