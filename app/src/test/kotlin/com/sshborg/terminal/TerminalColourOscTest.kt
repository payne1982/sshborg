package com.sshborg.terminal

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * `OSC 4`, `OSC 10` and `OSC 11` — the palette and the two default colours — with `104`, `110`
 * and `111`, which take them back again.
 *
 * What makes this worth having at all is that a host can ask, not only tell: an editor sends
 * `OSC 11 ; ?` to find out whether it is on a light terminal or a dark one, and one that gets no
 * answer guesses. The answer is typed into the session, which is the same machinery that
 * `OSC 52`'s read form was refused for — so the line these tests also hold is that **colours are
 * all that is ever answered**.
 *
 * Only on SSH, as it turns out: measured against a live server, mosh swallows all three, having
 * no palette and no default colours in the screen it sends. See `MoshOscPassthroughLabTest`.
 */
class TerminalColourOscTest {

    private fun emulator(): Pair<TerminalEmulator, MutableList<String>> {
        val em = TerminalEmulator(20, 5)
        val replies = mutableListOf<String>()
        em.onSendResponse = { replies.add(String(it, Charsets.US_ASCII)) }
        em.useThemeColours(IntArray(256) { 0xFF000000.toInt() }, 0xFFCCCCCC.toInt(), 0xFF000000.toInt())
        return em to replies
    }

    private fun argb(r: Int, g: Int, b: Int) = (0xFF shl 24) or (r shl 16) or (g shl 8) or b

    // --- Setting ---

    @Test fun `a palette entry is set with a hash colour`() {
        val (em, _) = emulator()
        em.process("\u001b]4;1;#ff0000\u0007")
        assertEquals(argb(255, 0, 0), em.chosenPaletteColour(1))
    }

    @Test fun `and with the rgb form the colour scheme scripts use`() {
        val (em, _) = emulator()
        em.process("\u001b]4;2;rgb:00/80/ff\u0007")
        assertEquals(argb(0, 128, 255), em.chosenPaletteColour(2))
    }

    @Test fun `several entries in one sequence, which is how a scheme arrives`() {
        val (em, _) = emulator()
        em.process("\u001b]4;1;#ff0000;2;#00ff00;3;#0000ff\u0007")
        assertEquals(argb(255, 0, 0), em.chosenPaletteColour(1))
        assertEquals(argb(0, 255, 0), em.chosenPaletteColour(2))
        assertEquals(argb(0, 0, 255), em.chosenPaletteColour(3))
    }

    @Test fun `the two default colours`() {
        val (em, _) = emulator()
        em.process("\u001b]10;#102030\u0007\u001b]11;#405060\u0007")
        assertEquals(argb(0x10, 0x20, 0x30), em.chosenForeground)
        assertEquals(argb(0x40, 0x50, 0x60), em.chosenBackground)
    }

    @Test fun `a chain sets them both, each argument belonging to the next command`() {
        val (em, _) = emulator()
        em.process("\u001b]10;#111111;#222222\u0007")
        assertEquals(argb(0x11, 0x11, 0x11), em.chosenForeground)
        assertEquals(argb(0x22, 0x22, 0x22), em.chosenBackground)
    }

    @Test fun `one hex digit a channel is the top of the range, not the bottom`() {
        // X11 reads #f as full intensity, not as 15/255. Getting this wrong makes every colour
        // from a short spec nearly black, which looks like the terminal ignoring the scheme.
        val (em, _) = emulator()
        em.process("\u001b]11;#f00\u0007")
        assertEquals(argb(255, 0, 0), em.chosenBackground)
    }

    @Test fun `four hex digits a channel, which is what a query answers with`() {
        val (em, _) = emulator()
        em.process("\u001b]11;rgb:ffff/8080/0000\u0007")
        assertEquals(argb(255, 128, 0), em.chosenBackground)
    }

    @Test fun `a spec that cannot be read changes nothing`() {
        // A colour nobody can read is worse than the one already there, so a name out of the X11
        // table, or nonsense, leaves the screen alone instead of guessing at it.
        val (em, _) = emulator()
        em.process("\u001b]11;#00ff00\u0007")
        for (bad in listOf("papayawhip", "#xyz", "#12345", "rgb:1/2", "rgb:zz/00/00", "", "#")) {
            em.process("\u001b]11;$bad\u0007")
            assertEquals("<$bad> was accepted", argb(0, 255, 0), em.chosenBackground)
        }
    }

    // --- Asking ---

    @Test fun `asking for the background is answered in the shape xterm uses`() {
        val (em, replies) = emulator()
        em.process("\u001b]11;#ff8000\u0007")
        em.process("\u001b]11;?\u0007")
        assertEquals(listOf("\u001b]11;rgb:ffff/8080/0000\u0007"), replies)
    }

    @Test fun `asking before anything was set answers with the theme's own colour`() {
        val (em, replies) = emulator()
        em.process("\u001b]11;?\u0007")
        assertEquals(listOf("\u001b]11;rgb:0000/0000/0000\u0007"), replies)
    }

    @Test fun `a palette entry can be asked about too, and the answer carries its number`() {
        val (em, replies) = emulator()
        em.process("\u001b]4;5;#010203\u0007")
        em.process("\u001b]4;5;?\u0007")
        assertEquals(listOf("\u001b]4;5;rgb:0101/0202/0303\u0007"), replies)
    }

    @Test fun `the answer ends the way the question did`() {
        // Asked with ST, answered with ST. A reply terminated the other way is read as text by
        // whatever asked, and lands on the command line.
        val (em, replies) = emulator()
        em.process("\u001b]11;#000000\u001b\\")
        em.process("\u001b]11;?\u001b\\")
        assertEquals(listOf("\u001b]11;rgb:0000/0000/0000\u001b\\"), replies)
    }

    @Test fun `nothing but a colour is ever answered`() {
        // The line this feature must not cross. OSC 52's read form asks the terminal to type the
        // clipboard into the session, and it is refused; adding colour answers must not have
        // opened that door by the side.
        val (em, replies) = emulator()
        em.process("\u001b]52;c;?\u0007")
        assertEquals(emptyList<String>(), replies)
    }

    @Test fun `the cursor has a colour of its own`() {
        val (em, _) = emulator()
        em.process("\u001b]12;#ff00ff\u0007")
        assertEquals(argb(255, 0, 255), em.chosenCursor)
    }

    @Test fun `and a chain reaches it, third after the two defaults`() {
        val (em, _) = emulator()
        em.process("\u001b]10;#111111;#222222;#333333\u0007")
        assertEquals(argb(0x11, 0x11, 0x11), em.chosenForeground)
        assertEquals(argb(0x22, 0x22, 0x22), em.chosenBackground)
        assertEquals(argb(0x33, 0x33, 0x33), em.chosenCursor)
    }

    @Test fun `asked about before anything was set, it answers with the text colour`() {
        // Which is what it has always borrowed, and what a scheme that said nothing about the
        // cursor meant it to be.
        val (em, replies) = emulator()
        em.process("\u001b]10;#abcdef\u0007")
        em.process("\u001b]12;?\u0007")
        assertEquals(listOf("\u001b]12;rgb:abab/cdcd/efef\u0007"), replies)
    }

    @Test fun `112 puts the cursor back`() {
        val (em, _) = emulator()
        em.process("\u001b]12;#ff00ff\u0007")
        em.process("\u001b]112\u0007")
        assertNull(em.chosenCursor)
    }

    // --- Taking it back ---

    @Test fun `110 and 111 put the default colours back`() {
        val (em, _) = emulator()
        em.process("\u001b]10;#111111\u0007\u001b]11;#222222\u0007")
        em.process("\u001b]110\u0007")
        assertNull(em.chosenForeground)
        assertEquals(argb(0x22, 0x22, 0x22), em.chosenBackground)
        em.process("\u001b]111\u0007")
        assertNull(em.chosenBackground)
    }

    @Test fun `104 puts one entry back, or the whole palette`() {
        val (em, _) = emulator()
        em.process("\u001b]4;1;#ff0000;2;#00ff00\u0007")
        em.process("\u001b]104;1\u0007")
        assertNull(em.chosenPaletteColour(1))
        assertEquals(argb(0, 255, 0), em.chosenPaletteColour(2))
        em.process("\u001b]104\u0007")
        assertNull(em.chosenPaletteColour(2))
    }

    @Test fun `an index outside the palette is ignored`() {
        val (em, _) = emulator()
        em.process("\u001b]4;256;#ff0000\u0007\u001b]4;-1;#ff0000\u0007")
        assertNull(em.chosenPaletteColour(256))
        assertNull(em.chosenPaletteColour(-1))
    }

    @Test fun `a title is still a title`() {
        // The dispatcher grew three branches and a no-argument path; what was already there has
        // to come out the other side unchanged.
        val (em, _) = emulator()
        var title: String? = null
        em.onTitleChanged = { title = it }
        em.process("\u001b]2;a name\u0007")
        assertEquals("a name", title)
    }
}
