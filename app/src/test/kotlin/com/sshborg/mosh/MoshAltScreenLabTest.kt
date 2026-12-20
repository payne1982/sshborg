package com.sshborg.mosh

import com.sshborg.TestConfig
import com.sshborg.terminal.TerminalEmulator
import com.sshborg.terminal.TextStyle
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test

/**
 * What a real `mosh-server` asks for when a full-screen program with a coloured background exits
 * — and it is not what anybody expects, which is why this is written down against a live server
 * instead of argued about.
 *
 * It answers a question that came back as a bug report: after erasing began to honour the
 * background colour, quitting a coloured `htop` over mosh left the screen blue, while the same
 * thing over SSH came back clean. Two separate facts turned out to be behind it, and both are
 * mosh's rather than ours.
 *
 * **Mosh does not give the alternate screen back.** Over SSH, `?1049l` restores the screen saved
 * when the program started, so a full-screen program vanishes completely. Over mosh the far end
 * keeps the terminal and never forwards `?1049` at all, and its own screen is not restored either:
 * what the program painted is simply still there afterwards. Nothing on this side can mend that.
 *
 * **And the colour is asked for, explicitly.** The server sets a blue rendition and then sends
 * `ESC[K` for every row without resetting it, because `Terminal::Complete` builds its display with
 * `Display( false )`, which leaves `has_bce` **true**: the server assumes, always and without
 * asking, that the client fills an erase with the current background. A client that does not is
 * diverging from the server's own model of the screen, and the server never repaints a cell it
 * believes is already right — so the divergence would last until something else changed those
 * cells.
 *
 * So the blue is faithful. Run by hand, like the rest of the lab:
 * `MOSH_LAB_CLASS=com.sshborg.mosh.MoshAltScreenLabTest scripts/mosh-lab.sh`
 */
class MoshAltScreenLabTest {

    private val configured = TestConfig.moshServer()

    @Test fun `a coloured full-screen program leaves its colour behind, because mosh asks it to`() {
        assumeTrue(TestConfig.NO_MOSH_SERVER, configured != null)
        val session = MoshLabSession(configured!!)
        try {
            session.resize(80, 24)
            // A marker on the screen *before* the program runs: over SSH it would still be there
            // afterwards, restored with the rest of the screen.
            session.type("printf 'BEFORE-%s\\n' theprogram\r")
            assertTrue("the shell never answered", session.awaitOutput("BEFORE-theprogram", 15_000))
            session.awaitQuiet(quietMs = 800, timeoutMs = 20_000)
            val mark = session.recorded.size()

            // The whole life of an htop in one line: alternate screen, blue, paint, leave again.
            session.type("printf '\\033[?1049h\\033[44m\\033[2J\\033[HTOPTOPTOP\\033[?1049l'\r")
            session.awaitQuiet(quietMs = 1500, timeoutMs = 25_000)

            val all = session.recorded.toByteArray()
            val episode = String(all, mark, all.size - mark, Charsets.ISO_8859_1)

            // What the server asked for: a blue rendition, and then erases with it left standing.
            assertTrue(
                "the server never selected the program's background colour; it sent:\n" +
                    episode.replace("\u001b", "<ESC>"),
                episode.contains("\u001b[0;44m"),
            )
            assertTrue(
                "the server did not erase while that colour was selected; it sent:\n" +
                    episode.replace("\u001b", "<ESC>"),
                episode.contains("\u001b[0;44m\u001b[K"),
            )

            val em = TerminalEmulator(80, 24)
            em.process(all, 0, all.size)

            val coloured = (0 until 24).sumOf { r ->
                (0 until 80).count { em.buffer.getCell(r, it).style.bg != TextStyle.COLOR_DEFAULT }
            }
            assertTrue(
                "the colour the server asked for did not reach the screen ($coloured cells)",
                coloured > 24 * 80 / 2,
            )

            // And the screen from before the program is gone: mosh restores nothing.
            val screen = (0 until 24).joinToString("\n") { em.buffer.getRowText(it) }
            assertFalse(
                "mosh gave the old screen back after all, which would change what this test means",
                screen.contains("BEFORE-theprogram"),
            )

            // The cure, measured rather than assumed, because it is what anybody will be told to
            // do: `clear` runs with the shell's own default rendition, so the far end's screen
            // goes blank for real and the next frame carries that all the way here.
            session.type("clear\r")
            session.awaitQuiet(quietMs = 1500, timeoutMs = 25_000)
            val after = session.recorded.toByteArray()
            val cleared = TerminalEmulator(80, 24)
            cleared.process(after, 0, after.size)
            val stillColoured = (0 until 24).sumOf { r ->
                (0 until 80).count { cleared.buffer.getCell(r, it).style.bg != TextStyle.COLOR_DEFAULT }
            }
            assertTrue(
                "clear left $stillColoured cells still carrying a background colour",
                stillColoured == 0,
            )
        } finally {
            session.close()
        }
    }
}
