package com.sshborg.data.ssh

import com.jcraft.jsch.Logger
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * What a failed connection is allowed to tell you, and what it must not.
 *
 * The lines here are real ones, taken from a run of JSch 2.28.10 against OpenSSH 10.0p2; the point
 * of the test is that the filter keeps the ones that say what was negotiated and drops the rest,
 * because this trace is written to be pasted into a public issue.
 */
class HandshakeTraceTest {

    @Test
    fun `the lines that say what was chosen are kept`() {
        for (line in listOf(
            "Remote version string: SSH-2.0-OpenSSH_10.0p2 Debian-7+deb13u4",
            "server proposal: KEX algorithms: mlkem768x25519-sha256,sntrup761x25519-sha512",
            "client proposal: KEX algorithms: mlkem768x25519-sha256,curve25519-sha256",
            "server proposal: ciphers c2s: chacha20-poly1305@openssh.com,aes128-gcm@openssh.com",
            "client proposal: ciphers c2s: aes256-gcm@openssh.com,aes128-gcm@openssh.com",
            "kex: algorithm: mlkem768x25519-sha256",
            "kex: host key algorithm: ssh-ed25519",
            "kex: server->client cipher: aes256-gcm@openssh.com MAC: <implicit> compression: none",
            "kex: client->server cipher: aes256-gcm@openssh.com MAC: <implicit> compression: none",
            "Doing strict KEX",
        )) {
            assertTrue(line, SshDiagnostics.isHandshakeLine(line))
        }
    }

    /** The one line that reveals a downgrade nothing else would show. */
    @Test
    fun `an algorithm the probe could not build is kept`() {
        assertTrue(SshDiagnostics.isHandshakeLine("mlkem768x25519-sha256 is not available."))
    }

    /**
     * The host's name is the one thing a copied trace would give away that the person did not
     * choose to give away, so the line carrying it is not in the list.
     */
    @Test
    fun `nothing that names the host or the account is kept`() {
        for (line in listOf(
            "Connecting to fileserver.example.org port 22",
            "Disconnecting from fileserver.example.org port 22",
            "Authentications that can continue: publickey,keyboard-interactive,password",
            "Next authentication method: publickey",
            "Permanently added 'fileserver.example.org' (EDDSA) to the list of known hosts.",
            "server-sig-algs=<ssh-ed25519,ecdsa-sha2-nistp256>",
        )) {
            assertFalse(line, SshDiagnostics.isHandshakeLine(line))
        }
    }

    @Test
    fun `a new attempt does not show the previous one's negotiation`() {
        SshDiagnostics.log(Logger.INFO, "Connecting to first.example.org port 22")
        SshDiagnostics.log(Logger.INFO, "kex: algorithm: mlkem768x25519-sha256")
        val first = SshDiagnostics.handshakeTrace()
        assertTrue(first.orEmpty().contains("mlkem768x25519-sha256"))

        SshDiagnostics.log(Logger.INFO, "Connecting to second.example.org port 22")
        assertNull("a fresh attempt starts with nothing", SshDiagnostics.handshakeTrace())

        SshDiagnostics.log(Logger.INFO, "kex: algorithm: curve25519-sha256")
        val second = SshDiagnostics.handshakeTrace().orEmpty()
        assertTrue(second.contains("curve25519-sha256"))
        assertFalse("the first attempt is gone", second.contains("mlkem"))
    }

    @Test
    fun `the trace never carries the host it was collected from`() {
        SshDiagnostics.log(Logger.INFO, "Connecting to fileserver.example.org port 22")
        SshDiagnostics.log(Logger.INFO, "Remote version string: SSH-2.0-OpenSSH_10.0p2")
        SshDiagnostics.log(Logger.INFO, "Authentications that can continue: publickey,password")
        val trace = SshDiagnostics.handshakeTrace().orEmpty()
        assertFalse(trace.contains("fileserver.example.org"))
        assertFalse(trace.contains("Authentications"))
        assertTrue(trace.contains("OpenSSH_10.0p2"))
    }

    /** A long proposal list is cut, so one runaway line cannot fill the dialog. */
    @Test
    fun `a single line is bounded`() {
        SshDiagnostics.log(Logger.INFO, "Connecting to first.example.org port 22")
        SshDiagnostics.log(Logger.INFO, "client proposal: KEX algorithms: " + "a".repeat(2000))
        val trace = SshDiagnostics.handshakeTrace().orEmpty()
        assertEquals(500, trace.lines().last().length)
    }
}
