package com.sshborg.data.ssh

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * The host's forwarding field. It is free text, so this is where a typo is turned into nothing
 * rather than into a rule that forwards somewhere unintended.
 */
class PortForwardingParseTest {

    @Test
    fun `three parts is a local rule on loopback`() {
        assertEquals(
            listOf(PortForwarding(null, 8080, "localhost", 80, ForwardDirection.LOCAL)),
            parsePortForwardings("8080:localhost:80"),
        )
    }

    @Test
    fun `the rules written before -R existed still mean what they did`() {
        val before = """
            8080:localhost:8080
            -L 0.0.0.0:8443:server:443
        """.trimIndent()
        assertEquals(
            listOf(
                PortForwarding(null, 8080, "localhost", 8080, ForwardDirection.LOCAL),
                PortForwarding("0.0.0.0", 8443, "server", 443, ForwardDirection.LOCAL),
            ),
            parsePortForwardings(before),
        )
    }

    @Test
    fun `-R turns the rule round`() {
        assertEquals(
            listOf(PortForwarding(null, 9000, "localhost", 8080, ForwardDirection.REMOTE)),
            parsePortForwardings("-R 9000:localhost:8080"),
        )
        // The star is how the server is asked to listen on more than loopback; it is passed on
        // as written, because what comes of it is sshd's decision (GatewayPorts), not ours.
        assertEquals(
            listOf(PortForwarding("*", 9000, "localhost", 8080, ForwardDirection.REMOTE)),
            parsePortForwardings("-R *:9000:localhost:8080"),
        )
    }

    @Test
    fun `the prefix may be written either way and need not be spaced`() {
        assertEquals(
            listOf(
                PortForwarding(null, 1, "h", 2, ForwardDirection.REMOTE),
                PortForwarding(null, 3, "h", 4, ForwardDirection.REMOTE),
                PortForwarding(null, 5, "h", 6, ForwardDirection.LOCAL),
            ),
            parsePortForwardings("-R1:h:2\n-r 3:h:4\n-l 5:h:6"),
        )
    }

    @Test
    fun `a line that cannot be read is left out, and the others still stand`() {
        val mixed = """
            8080:localhost:80

            not a rule
            80:host
            1:2:3:4:5
            x:localhost:80
            8080:localhost:ninety
            -R 9000:localhost:8080
        """.trimIndent()
        assertEquals(
            listOf(
                PortForwarding(null, 8080, "localhost", 80, ForwardDirection.LOCAL),
                PortForwarding(null, 9000, "localhost", 8080, ForwardDirection.REMOTE),
            ),
            parsePortForwardings(mixed),
        )
    }

    @Test
    fun `a rule with no target host is not a rule`() {
        assertEquals(emptyList<PortForwarding>(), parsePortForwardings("8080::80"))
        assertEquals(emptyList<PortForwarding>(), parsePortForwardings("addr:8080::80"))
    }

    @Test
    fun `a prefix on its own forwards nothing`() {
        assertEquals(emptyList<PortForwarding>(), parsePortForwardings("-R"))
        assertEquals(emptyList<PortForwarding>(), parsePortForwardings("-L  "))
    }

    @Test
    fun `nothing in the field is no rules`() {
        assertEquals(emptyList<PortForwarding>(), parsePortForwardings(null))
        assertEquals(emptyList<PortForwarding>(), parsePortForwardings("   \n  \n"))
    }
}
