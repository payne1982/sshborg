package com.sshborg.data.ssh

import com.jcraft.jsch.JSch
import com.jcraft.jsch.Logger
import com.sshborg.TestConfig
import java.security.Security
import java.util.concurrent.CopyOnWriteArrayList
import kotlinx.coroutines.runBlocking
import org.bouncycastle.jce.provider.BouncyCastleProvider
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
 * Skipped unless `test.properties` names a server, like the rest of the integration tests. The
 * server has to be OpenSSH 9.9 or newer for `mlkem768x25519-sha256`; 9.0 and newer would offer
 * `sntrup761x25519-sha512@openssh.com`, which JSch implements but does not propose by default.
 */
class KeyExchangeTest {

    private val configured = TestConfig.sshServer()

    @Test fun `the key exchange the app agrees on is post-quantum`() {
        assumeTrue(TestConfig.NO_SERVER, configured != null)
        val s = configured!!

        val said = CopyOnWriteArrayList<String>()
        JSch.setLogger(object : Logger {
            override fun isEnabled(level: Int) = true
            override fun log(level: Int, message: String) { said += message }
        })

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
        session.disconnect()

        // JSch says what it settled on, once per side, as `kex: <what>: <name>`.
        val settled = said.filter { it.startsWith("kex: ") }
        settled.forEach { println("  $it") }
        println("  proposal that survived JSch's own probe: ${JSch.getConfig("kex")}")

        val algorithm = settled.firstOrNull { it.startsWith("kex: algorithm: ") }
            ?.removePrefix("kex: algorithm: ")
            ?: error("JSch never said which key exchange it used")

        assertTrue(
            "the key exchange was $algorithm, which is not post-quantum: the ML-KEM fallback did " +
                "not load, or the server is older than OpenSSH 9.9",
            algorithm.contains("mlkem") || algorithm.contains("sntrup"),
        )
    }

    companion object {
        @BeforeClass @JvmStatic fun useOurBouncyCastle() {
            Security.removeProvider("BC")
            Security.addProvider(BouncyCastleProvider())
        }
    }
}
