package com.sshborg.data.ssh

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Which rule is "already open" and which is a clash. The difference decides whether a second
 * session of a host comes up quietly or has to explain itself, and getting it wrong in the
 * generous direction would report a tunnel as working while it pointed at another machine.
 */
class ForwardRegistryTest {

    private val alive = { true }
    private val dead = { false }

    private fun local(port: Int, host: String = "localhost", target: Int = 80, bind: String? = null) =
        PortForwarding(bind, port, host, target, ForwardDirection.LOCAL)

    private fun remote(port: Int, host: String = "localhost", target: Int = 80, bind: String? = null) =
        PortForwarding(bind, port, host, target, ForwardDirection.REMOTE)

    @Test
    fun `a rule nobody holds is not open`() {
        assertFalse(ForwardRegistry().alreadyOpen("me@a:22", local(8080)))
    }

    @Test
    fun `the same rule from the same host is the tunnel that is already there`() {
        val r = ForwardRegistry()
        r.hold("me@a:22", local(8080), alive)
        assertTrue(r.alreadyOpen("me@a:22", local(8080)))
    }

    @Test
    fun `the same local port to a different host is a clash, not a tunnel`() {
        // The port is taken, but what is on the other end of it is somebody else's machine.
        // Saying "already open" here would be telling the user a tunnel exists that does not.
        val r = ForwardRegistry()
        r.hold("me@a:22", local(8080), alive)
        assertFalse(r.alreadyOpen("me@b:22", local(8080)))
    }

    @Test
    fun `the same port on the same host but to another target is not the same rule`() {
        val r = ForwardRegistry()
        r.hold("me@a:22", local(8080, target = 80), alive)
        assertFalse(r.alreadyOpen("me@a:22", local(8080, target = 443)))
        assertFalse(r.alreadyOpen("me@a:22", local(8080, host = "elsewhere", target = 80)))
    }

    @Test
    fun `a user or a port makes it a different host`() {
        val r = ForwardRegistry()
        r.hold("me@a:22", local(8080), alive)
        assertFalse(r.alreadyOpen("you@a:22", local(8080)))
        assertFalse(r.alreadyOpen("me@a:2222", local(8080)))
    }

    @Test
    fun `a remote rule is a port on its own server`() {
        val r = ForwardRegistry()
        r.hold("me@a:22", remote(9000), alive)
        assertTrue(r.alreadyOpen("me@a:22", remote(9000)))
        // 9000 on another server is another port entirely: nothing stands in its way.
        assertFalse(r.alreadyOpen("me@b:22", remote(9000)))
    }

    @Test
    fun `a local and a remote rule on the same number do not shadow each other`() {
        val r = ForwardRegistry()
        r.hold("me@a:22", local(9000), alive)
        assertFalse(r.alreadyOpen("me@a:22", remote(9000)))
    }

    @Test
    fun `the bind address is part of where a rule listens`() {
        val r = ForwardRegistry()
        r.hold("me@a:22", local(8080, bind = "0.0.0.0"), alive)
        // Loopback and every-interface are not the same socket, and the default is loopback.
        assertFalse(r.alreadyOpen("me@a:22", local(8080)))
        assertTrue(r.alreadyOpen("me@a:22", local(8080, bind = "0.0.0.0")))
    }

    @Test
    fun `a holder whose session has gone holds nothing`() {
        val r = ForwardRegistry()
        r.hold("me@a:22", local(8080), dead)
        assertFalse(r.alreadyOpen("me@a:22", local(8080)))
        assertEquals(0, r.size())
    }

    @Test
    fun `a rule reopened by a later session replaces the one that died`() {
        val r = ForwardRegistry()
        r.hold("me@a:22", local(8080), dead)
        r.hold("me@a:22", local(8080), alive)
        assertTrue(r.alreadyOpen("me@a:22", local(8080)))
        assertEquals(1, r.size())
    }
}
