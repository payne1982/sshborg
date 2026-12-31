package com.sshborg.data.ssh

import com.jcraft.jsch.JSchException
import com.sshborg.TestConfig
import java.security.Security
import kotlinx.coroutines.runBlocking
import org.bouncycastle.jce.provider.BouncyCastleProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Assume.assumeTrue
import org.junit.BeforeClass
import org.junit.Test

/**
 * The host switch for old servers, against a server that accepts nothing modern.
 *
 * It exists because the switch's plumbing was rewritten: `applyLegacyCiphers` used to append its
 * algorithms to **JSch's global defaults**, which was fine while those were the only lists in
 * play. They are not any more — this app now proposes its own order — and reading the global list
 * back would have thrown our own preferences away on exactly the hosts that need help most, while
 * still connecting, so nothing would have complained.
 *
 * Both halves are the test. That a legacy server answers means nothing unless the same server
 * turns away a session **without** the switch: otherwise the result would be the same if the flag
 * did nothing at all.
 *
 *     SSHD_LAB_CIPHERS=aes128-cbc \
 *     SSHD_LAB_CLASS=com.sshborg.data.ssh.LegacyCiphersLabTest \
 *     scripts/sshd-lab.sh diffie-hellman-group14-sha1
 *
 * `ssh-dss` is in the switch's list too and cannot be tested here: OpenSSH 10 removed DSA
 * altogether, so no server on this machine can offer it. It stays in the list for the older
 * servers that are the point of the switch.
 */
class LegacyCiphersLabTest {

    private val configured = TestConfig.sshServer()

    private fun connect(legacy: Boolean): ShellSession {
        val s = configured!!
        return runBlocking {
            SshManager.openShell(
                SshConnectionParams(
                    hostname = s.host,
                    port = s.port,
                    username = s.user,
                    auth = SshAuth.PublicKey(s.key("i_plain")),
                    jumpHosts = emptyList(),
                    allowLegacyCiphers = legacy,
                )
            ) { _, _, _, _ -> true }
        }
    }

    @Test fun `the switch is what gets in, and nothing else does`() {
        assumeTrue(TestConfig.NO_SERVER, configured != null)
        // Only against a server that was told to accept these and nothing else. Pointed at an
        // ordinary one it would negotiate ML-KEM and fail for the right reason, which is the
        // worst kind of red — and that is exactly what it did the first time it ran in the suite.
        assumeTrue(TestConfig.NO_LAB, TestConfig.labKex() == "diffie-hellman-group14-sha1")
        assumeTrue(TestConfig.NO_LAB, TestConfig.labCipher() == "aes128-cbc")

        val session = connect(legacy = true)
        val settled = try {
            session.negotiated
        } finally {
            session.disconnect()
        } ?: error("a live session must know what it agreed on")

        println("  with the switch: ${settled.keyExchange} / ${settled.cipherFromServer}")
        assertEquals(TestConfig.labKex(), settled.keyExchange)
        assertEquals(TestConfig.labCipher(), settled.cipherFromServer)

        try {
            connect(legacy = false).disconnect()
            fail("without the switch this server must not be reachable at all")
        } catch (e: JSchException) {
            println("  without it:      ${e.message}")
            assertTrue(
                "refused, but not over the algorithms: ${e.message}",
                e.message?.contains("negotiation", ignoreCase = true) == true ||
                    e.message?.contains("algorithm", ignoreCase = true) == true,
            )
        }
    }

    companion object {
        @BeforeClass @JvmStatic fun useOurBouncyCastle() {
            Security.removeProvider("BC")
            Security.addProvider(BouncyCastleProvider())
        }
    }
}
