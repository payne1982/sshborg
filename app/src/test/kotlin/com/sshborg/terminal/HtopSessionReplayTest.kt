package com.sshborg.terminal

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * A real htop session, captured byte for byte from a pty, replayed into the emulator.
 *
 * Imitations had already said the alternate screen was fine. The screenshots said otherwise, so
 * this is the actual stream: `script -q -c 'htop -d 100'`, with the shell's own noise trimmed off
 * either end, from the very machine the report came from.
 */
class HtopSessionReplayTest {

    private fun stream(): ByteArray =
        javaClass.classLoader!!.getResourceAsStream("htop-session.raw")!!.readBytes()

    @Test fun `the screen underneath comes back when htop exits`() {
        val em = TerminalEmulator(80, 24)
        em.process("first line\r\nsecond line\r\npayne@fatberry:~ $ htop\r\n")
        val before = (0 until 24).map { em.buffer.getRowText(it) }

        val bytes = stream()
        em.process(bytes, 0, bytes.size)

        val after = (0 until 24).map { em.buffer.getRowText(it) }
        println("=== rows after htop exited ===")
        after.forEachIndexed { i, t -> println("  %2d  %s".format(i, t.take(60))) }
        assertTrue(
            "htop's screen is still there:\n" + after.joinToString("\n"),
            after.none { it.contains("Tasks:") || it.contains("PID") },
        )
        assertEquals("the screen underneath did not come back", before, after)
    }
}
