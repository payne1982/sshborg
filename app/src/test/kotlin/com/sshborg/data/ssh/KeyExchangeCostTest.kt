package com.sshborg.data.ssh

import com.sshborg.TestConfig
import java.security.Security
import kotlinx.coroutines.runBlocking
import org.bouncycastle.jce.provider.BouncyCastleProvider
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.BeforeClass
import org.junit.Test

/**
 * What the post-quantum handshake costs, in milliseconds, against a server that will do only one.
 *
 * The question it answers is the one a person actually asks — *is it slower now?* — and it cannot
 * be answered by connecting to an ordinary server: every machine here runs OpenSSH 10.x, where
 * ML-KEM wins the negotiation whatever else is on offer. `scripts/sshd-lab.sh <algorithm>` stands
 * up a server that accepts one exchange and nothing else, which is what makes the three numbers
 * comparable at all.
 *
 *     scripts/sshd-lab.sh curve25519-sha256                 # the classical baseline
 *     scripts/sshd-lab.sh mlkem768x25519-sha256             # what we agree on with 9.9+
 *     scripts/sshd-lab.sh sntrup761x25519-sha512@openssh.com
 *
 * with `SSHD_LAB_CLASS=com.sshborg.data.ssh.KeyExchangeCostTest`, and
 * `SSHD_LAB_CIPHERS=aes128-gcm@openssh.com` to put the cipher reordering under the same light.
 *
 * It prints and does not judge. A threshold in milliseconds would be a gate that fails on a busy
 * machine and passes on an idle one, which is worse than no gate; the comparison between runs is
 * the measurement, and it belongs to whoever is reading the output.
 */
class KeyExchangeCostTest {

    private val configured = TestConfig.sshServer()

    private fun login(): ShellSession {
        val s = configured!!
        return runBlocking {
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
    }

    @Test fun `what a handshake costs, and what the channel then carries`() {
        assumeTrue(TestConfig.NO_SERVER, configured != null)

        // One throwaway connection first: the first handshake of a JVM pays for class loading,
        // BouncyCastle's provider and the JIT still being cold, and that cost is not the
        // algorithm's. It is reported anyway, because on a phone the first connection after the
        // app starts is exactly this one.
        val firstAt = System.nanoTime()
        val first = login()
        val firstMs = (System.nanoTime() - firstAt) / 1_000_000
        val settled = first.negotiated
        first.disconnect()

        val times = (1..CONNECTIONS).map {
            val at = System.nanoTime()
            val session = login()
            val ms = (System.nanoTime() - at) / 1_000_000
            session.disconnect()
            ms
        }.sorted()

        println("  exchange:  ${settled?.keyExchange}")
        println("  cipher:    ${settled?.cipherFromServer}")
        println("  first:     $firstMs ms (cold: classes, provider, JIT)")
        println("  then:      min ${times.first()} ms, median ${times[times.size / 2]} ms, max ${times.last()} ms")
        println("  all:       ${times.joinToString(", ")}")

        bulkThroughput()

        assertTrue("no connection completed at all", times.isNotEmpty())
    }

    /**
     * Where the **cipher** is paid for, as opposed to the exchange: bytes in bulk.
     *
     * Over SFTP and deliberately not over the shell. A shell channel carries a PTY, and a PTY's
     * line discipline is so much slower than any cipher that the first attempt at this measured
     * 0.1 MiB/s for every algorithm — the terminal's own cost, with the thing under test invisible
     * underneath it. SFTP has no PTY, so what is left is the transfer.
     */
    private fun bulkThroughput() {
        val s = configured!!
        val params = SshConnectionParams(
            hostname = s.host,
            port = s.port,
            username = s.user,
            auth = SshAuth.PublicKey(s.key("i_plain")),
            jumpHosts = emptyList(),
        )
        val shell = login()
        try {
            // The marker is put together by the far end — `printf 'made%s'` — because the PTY
            // echoes the line we type, and a marker written whole in it would be matched in that
            // echo before the file existed. Which is exactly what happened the first time.
            shell.write("head -c $BULK_BYTES /dev/zero > $BULK_PATH; printf 'made%s\\n' '-$BULK_MARK'\n".toByteArray())
            val made = shell.await("made-$BULK_MARK", 120_000)
            assumeTrue("the far end would not make a file to download", made)
        } finally {
            shell.disconnect()
        }

        val sftp = runBlocking { SshManager.openSftp(params) { _, _, _, _ -> true } }
        try {
            val sink = java.io.OutputStream.nullOutputStream()
            val at = System.nanoTime()
            sftp.downloadFile(BULK_PATH, sink)
            val nanos = System.nanoTime() - at
            val rate = BULK_BYTES.toDouble() / (1 shl 20) / (nanos / 1_000_000_000.0)
            println("  bulk:      %.1f MiB/s over SFTP, ${sftp.negotiated?.cipherFromServer}".format(rate))
        } finally {
            runCatching { sftp.deleteFile(BULK_PATH) }
            sftp.disconnect()
        }
    }

    /** Waits for [marker] to come back from the shell. */
    private fun ShellSession.await(marker: String, timeoutMs: Long): Boolean {
        val deadline = System.currentTimeMillis() + timeoutMs
        val seen = StringBuilder()
        val buffer = ByteArray(8192)
        while (System.currentTimeMillis() < deadline) {
            if (inputStream.available() > 0) {
                val read = inputStream.read(buffer)
                if (read < 0) return false
                seen.append(String(buffer, 0, read))
                if (seen.contains(marker)) return true
            } else {
                Thread.sleep(10)
            }
        }
        return false
    }

    companion object {
        private const val CONNECTIONS = 7
        private const val BULK_BYTES = 32L * 1024 * 1024
        private const val BULK_MARK = "sshborg-bulk"
        private const val BULK_PATH = "/tmp/sshborg-bulk.zero"

        @BeforeClass @JvmStatic fun useOurBouncyCastle() {
            Security.removeProvider("BC")
            Security.addProvider(BouncyCastleProvider())
        }
    }
}
