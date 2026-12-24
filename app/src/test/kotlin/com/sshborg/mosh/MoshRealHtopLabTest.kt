package com.sshborg.mosh

import com.sshborg.TestConfig
import com.sshborg.terminal.TerminalEmulator
import com.sshborg.terminal.TextStyle
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test

/**
 * The same question as [MoshAltScreenLabTest] asked of the real program instead of a `printf` that
 * imitates one: start **htop** over a live `mosh-server`, quit it, and look at what is left.
 *
 * It exists because imitating a program is not the same as running one, and the answer was worth
 * being sure of. The far end here reports `TERM=xterm-256color`, and that terminfo does carry
 * `smcup` and `rmcup` — both checked from inside the session — so ncurses asks for the alternate
 * screen on the way in and asks for it back on the way out. Mosh ignores both. All it sends when
 * htop quits is this:
 *
 * ```
 * \r ESC[0;1;32m payne@host ESC[0m : ESC[0;1;34m ~ $ ESC[0m  ESC[0;44m ESC[K  ESC[?25h ESC[0m
 * ESC[?2004h ESC[?1003l ESC[?1002l ESC[?1001l ESC[?1000l ESC[?1015l ESC[?1006l ESC[?1005l
 * ```
 *
 * A prompt on the bottom row, the rest of that row cleared *to htop's blue*, and the mouse modes
 * turned off again — which incidentally shows that mouse modes **are** forwarded while `?1049` is
 * not. Every other row is left exactly as htop painted it, because the far end's own screen still
 * holds it. Over SSH, `?1049l` would have put the shell's screen back in one stroke.
 *
 * So the leftover screen is not something this app does, and it is not new either: before erasing
 * honoured the background colour the text stayed just the same, only without the blue, which made
 * it easy to miss. The cure is `clear`, measured in [MoshAltScreenLabTest].
 *
 * Needs htop on the machine running `mosh-server`, and skips itself when there is none.
 * `MOSH_LAB_CLASS=com.sshborg.mosh.MoshRealHtopLabTest scripts/mosh-lab.sh --rerun-tasks`
 */
class MoshRealHtopLabTest {

    private val configured = TestConfig.moshServer()

    @Test fun `quitting htop leaves its screen behind, alternate screen or not`() {
        assumeTrue(TestConfig.NO_MOSH_SERVER, configured != null)
        val session = MoshLabSession(configured!!)
        try {
            session.resize(80, 24)

            session.type("command -v htop >/dev/null && printf 'HAS-%s\\n' htop || printf 'NO-%s\\n' htop\r")
            check(session.awaitOutput("-htop", 20_000)) {
                "the shell never answered; tail=<" + session.outputTail(200) + ">"
            }
            assumeTrue(
                "htop is not installed on the mosh-server's machine",
                !session.outputTail(400).contains("NO-htop"),
            )
            session.awaitQuiet(quietMs = 800, timeoutMs = 20_000)

            // -d 100 is ten seconds between refreshes, so there is a long quiet window to find.
            session.type("htop -d 100\r")
            session.awaitQuiet(quietMs = 1500, timeoutMs = 30_000)
            val whileUp = session.recorded.toByteArray()
            val painted = TerminalEmulator(80, 24).also { it.process(whileUp, 0, whileUp.size) }
            val header = (0 until 24).joinToString("\n") { painted.buffer.getRowText(it) }
            assertTrue("htop never painted; the screen was:\n$header", header.contains("Tasks:"))

            val mark = session.recorded.size()
            session.send(byteArrayOf('q'.code.toByte()))
            session.awaitQuiet(quietMs = 2000, timeoutMs = 30_000)

            val all = session.recorded.toByteArray()
            val episode = String(all, mark, all.size - mark, Charsets.ISO_8859_1)
            println("===== what the server sent when htop quit =====")
            println(episode.replace("\u001b", "<ESC>").replace("\r", "<CR>").replace("\n", "<LF>"))

            val em = TerminalEmulator(80, 24)
            em.process(all, 0, all.size)
            val after = (0 until 24).joinToString("\n") { em.buffer.getRowText(it) }

            // The whole point: htop's screen is still there, and the far end is what says so.
            assertTrue(
                "htop's screen was cleared after all, which changes what this documents:\n$after",
                after.contains("Tasks:") || after.contains("PID"),
            )
            val coloured = (0 until 24).sumOf { r ->
                (0 until 80).count { em.buffer.getCell(r, it).style.bg != TextStyle.COLOR_DEFAULT }
            }
            assertTrue("htop's background did not survive either ($coloured cells)", coloured > 24 * 80 / 2)

            // And ncurses did make a normal exit, which is what makes the leftovers mosh's answer
            // rather than htop having simply crashed out without restoring anything.
            assertTrue(
                "htop never turned the mouse modes off, so this was not an ordinary ncurses exit",
                episode.contains("\u001b[?1000l"),
            )
        } finally {
            session.close()
        }
    }
}
