package com.sshborg.data.ssh

import com.sshborg.TestConfig
import java.security.Security
import kotlinx.coroutines.runBlocking
import org.bouncycastle.jce.provider.BouncyCastleProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.BeforeClass
import org.junit.Test

/**
 * What the app actually agrees on with a real server — not what it proposes.
 *
 * The question this exists to answer is whether the **post-quantum** key exchange survives the
 * trip. JSch's default `kex` list begins with `mlkem768x25519-sha256`, but the ML-KEM class it
 * reaches for first lives in `META-INF/versions/24/` of the JSch jar, so it exists only on a Java
 * 24 runtime. Below that — this machine's JDK 21, and **Android, where D8 drops the versioned
 * entries altogether** — the only implementation left is the BouncyCastle one JSch falls back to.
 * And JSch *probes* its algorithms at startup and quietly removes the ones it cannot instantiate,
 * so a broken fallback does not fail: it downgrades, in silence, to `curve25519-sha256`.
 *
 * Which makes a test on this machine worth something for the phone as well: both run the same
 * BouncyCastle path, for the same reason.
 *
 * It asks the session the same way the connection panel does — [ShellSession.negotiated], filled
 * from JSch's own accessors while the handshake was fresh — so what it checks is what a person
 * will read on the screen, down to the same object.
 *
 * Skipped unless `test.properties` names a server, like the rest of the integration tests. The
 * server has to be OpenSSH 9.9 or newer for `mlkem768x25519-sha256`; 9.0 and newer would offer
 * `sntrup761x25519-sha512@openssh.com`, which this app proposes second for exactly that reason.
 */
class KeyExchangeTest {

    private val configured = TestConfig.sshServer()

    @Test fun `the key exchange the app agrees on is post-quantum`() {
        assumeTrue(TestConfig.NO_SERVER, configured != null)
        val s = configured!!

        val session = runBlocking {
            SshManager.openShell(
                SshConnectionParams(
                    hostname = s.host,
                    port = s.port,
                    username = s.user,
                    auth = SshAuth.PublicKey(s.key("i_plain")),
                    jumpHosts = emptyList(),
                )
            ) { _, _, _, _ -> true }
        }
        val settled = try {
            session.negotiated
        } finally {
            session.disconnect()
        } ?: error("a live session must know what it agreed on")

        println("  key exchange: ${settled.keyExchange}")
        println("  host key:     ${settled.hostKey}")
        println("  cipher:       ${settled.cipherFromServer} / ${settled.cipherToServer}")
        println("  strict kex:   ${settled.strictKex}")

        assertTrue(
            "the key exchange was ${settled.keyExchange}, which is not post-quantum: the ML-KEM " +
                "fallback did not load, or the server is older than OpenSSH 9.0",
            settled.quantumSafeExchange,
        )
        // Our own reordering, end to end: JSch offers aes128-gcm first and the client's order is
        // what decides, so before it this said 128 on every session against every server.
        assertEquals("aes256-gcm@openssh.com", settled.cipherFromServer)
        assertEquals("aes256-gcm@openssh.com", settled.cipherToServer)
    }

    companion object {
        @BeforeClass @JvmStatic fun useOurBouncyCastle() {
            Security.removeProvider("BC")
            Security.addProvider(BouncyCastleProvider())
        }
    }
}
