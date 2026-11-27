package com.sshborg.data.ssh

import org.junit.Assert.assertEquals
import org.junit.Test

/** A rule is shown back the way it was written: it is what the user has to go and correct. */
class ForwardSpecTest {

    @Test
    fun `a rule reads as the line that made it`() {
        assertEquals("-L 8080:localhost:80", PortForwarding(null, 8080, "localhost", 80).spec())
        assertEquals(
            "-L 0.0.0.0:8080:localhost:80",
            PortForwarding("0.0.0.0", 8080, "localhost", 80).spec(),
        )
        assertEquals(
            "-R 9000:localhost:3000",
            PortForwarding(null, 9000, "localhost", 3000, ForwardDirection.REMOTE).spec(),
        )
        assertEquals(
            "-R *:9000:localhost:3000",
            PortForwarding("*", 9000, "localhost", 3000, ForwardDirection.REMOTE).spec(),
        )
    }

    @Test
    fun `what it writes is what the parser reads`() {
        val rules = listOf(
            PortForwarding(null, 8080, "localhost", 80),
            PortForwarding("0.0.0.0", 1, "h", 2),
            PortForwarding(null, 9000, "localhost", 3000, ForwardDirection.REMOTE),
            PortForwarding("*", 9000, "h", 3000, ForwardDirection.REMOTE),
        )
        assertEquals(rules, parsePortForwardings(rules.joinToString("\n") { it.spec() }))
    }
}
