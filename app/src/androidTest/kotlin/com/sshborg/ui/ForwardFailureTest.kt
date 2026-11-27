package com.sshborg.ui

import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.sshborg.MainActivity
import com.sshborg.R
import com.sshborg.TestApp
import com.sshborg.data.db.HostEntity
import com.sshborg.data.db.SshKeyEntity
import com.sshborg.data.ssh.ForwardOutcome
import com.sshborg.data.ssh.SshAuth
import com.sshborg.data.ssh.SshConnectionParams
import com.sshborg.data.ssh.SshManager
import com.sshborg.data.ssh.parsePortForwardings
import com.sshborg.service.SessionManager
import java.io.File
import java.net.InetSocketAddress
import java.net.Socket
import java.util.Properties
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Forwarding rules against a real server: one that cannot open, one that does, and one that is
 * already open.
 *
 * A rule used to be able to end a connection — the loop that activated them ran inside the
 * connect — and the case that proves it is not a contrived one: the terminal and the file
 * browser on one host are two sessions carrying the same rules, and the second bind of the same
 * port cannot succeed. The whole point of the change is that neither session is lost over it,
 * and only a real server can show that.
 *
 * Needs the same `demo.properties` the clipboard test uses, pushed by `make-screenshots.sh`.
 */
@RunWith(AndroidJUnit4::class)
class ForwardFailureTest {

    @get:Rule val compose = createEmptyComposeRule()

    private lateinit var scenario: ActivityScenario<MainActivity>

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext
    private fun text(id: Int) = context.getString(id)

    private var host: HostEntity? = null
    private var key: SshKeyEntity? = null
    private var pem: String = ""
    private var address: String = ""
    private var user: String = ""

    @After fun cleanUp() {
        if (::scenario.isInitialized) scenario.close()
        TestApp.app.sessionManager.removeAll()
        runBlocking {
            host?.let { TestApp.app.db.hostDao().delete(it) }
            key?.let { TestApp.app.db.sshKeyDao().delete(it) }
        }
    }

    /**
     * Port 22 is below 1024, so no app on Android may listen on it. The rule is therefore certain
     * to fail, and the session it belongs to is just as certainly fine.
     */
    @Test fun aRuleThatCannotOpenLeavesTheSessionAlone() {
        arrange("-L 22:localhost:22")
        openASession()

        assertTrue(
            "the rule could not bind, and the session was lost with it",
            TestApp.app.sessionManager.sessions.value.any { it.status == SessionManager.Status.Connected },
        )
        val said = context.resources.getQuantityString(R.plurals.forward_not_opened, 1, 1)
        compose.waitUntil(10_000) {
            compose.onAllNodesWithText(said).fetchSemanticsNodes().isNotEmpty()
        }
    }

    /**
     * The other half, and the one that says the tunnel is a tunnel: the phone dials its own
     * forwarded port and the server's SSH banner comes back through it.
     */
    @Test fun aRuleThatOpensCarriesTheServerAndSaysNothing() {
        arrange("-L $LOCAL_PORT:localhost:22")
        openASession()

        val banner = Socket().use { s ->
            s.connect(InetSocketAddress("127.0.0.1", LOCAL_PORT), 10_000)
            s.soTimeout = 10_000
            s.getInputStream().bufferedReader().readLine()
        }
        assertTrue(
            "the forwarded port answered with \"$banner\", which is not a server",
            banner.orEmpty().startsWith("SSH-2.0-"),
        )
        val said = context.resources.getQuantityString(R.plurals.forward_not_opened, 1, 1)
        assertTrue(
            "nothing failed, so nothing should have been said about it",
            compose.onAllNodesWithText(said).fetchSemanticsNodes().isEmpty(),
        )
    }

    /**
     * The second session of a host: the terminal holds the port, the file browser asks for the
     * same rule. It cannot bind it and must not try to — the tunnel is already there.
     */
    @Test fun theSecondSessionOfAHostFindsTheTunnelAlreadyOpen() {
        arrange("-L $LOCAL_PORT:localhost:22")
        openASession()

        val sftp = runBlocking {
            SshManager.openSftp(
                params = SshConnectionParams(
                    hostname = address,
                    username = user,
                    auth = SshAuth.PublicKey(pem),
                    portForwardings = parsePortForwardings("-L $LOCAL_PORT:localhost:22"),
                ),
                onHostKeyVerify = { _, _, _, _ -> true },
            )
        }
        try {
            assertTrue("the second session did not come up at all", sftp.isConnected)
            assertEquals(
                "the rule the terminal already holds should be reported as open, not as a failure",
                listOf(ForwardOutcome.State.ALREADY_OPEN),
                sftp.forwards.map { it.state },
            )
        } finally {
            sftp.disconnect()
        }
    }

    // ── arranging ───────────────────────────────────────────────────────────────

    private fun arrange(rules: String) {
        val settings = File(context.getExternalFilesDir(null), "demo.properties")
        val keyFile = File(context.getExternalFilesDir(null), "demo.key")
        assumeTrue(
            "no server on this device to open a session against: ${settings.path}",
            settings.isFile && keyFile.isFile,
        )
        val demo = Properties().apply { settings.reader().use { load(it) } }
        address = demo.getProperty("host").orEmpty()
        user = demo.getProperty("user").orEmpty()
        assumeTrue("demo.properties carries no host and user", address.isNotBlank() && user.isNotBlank())

        TestApp.asReturningUser()
        runBlocking {
            val db = TestApp.app.db
            db.hostDao().getAllOnce().filter { it.label == HOST_LABEL }.forEach { db.hostDao().delete(it) }
            db.sshKeyDao().getAllOnce().filter { it.label == KEY_LABEL }.forEach { db.sshKeyDao().delete(it) }
            val imported = SshManager.importPrivateKey(keyFile.readText())
            pem = imported.pem
            val keyId = db.sshKeyDao().upsert(
                SshKeyEntity(
                    label = KEY_LABEL,
                    keyType = imported.keyType,
                    privateKeyPem = imported.pem,
                    publicKey = imported.publicKey,
                ),
            )
            key = db.sshKeyDao().getById(keyId)
            val hostId = db.hostDao().upsert(
                HostEntity(
                    label = HOST_LABEL, hostname = address, username = user, keyId = keyId,
                    portForwardings = rules,
                ),
            )
            host = db.hostDao().getById(hostId)
        }
        scenario = ActivityScenario.launch(MainActivity::class.java)
        compose.waitForIdle()
    }

    /** Tap the host, trust the key, wait for a shell — the same walk the other tests make. */
    private fun openASession() {
        compose.waitUntil(10_000) {
            compose.onAllNodesWithText(HOST_LABEL, substring = true).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText(HOST_LABEL, substring = true).performClick()
        runCatching {
            compose.waitUntil(20_000) {
                compose.onAllNodesWithText(text(R.string.action_trust)).fetchSemanticsNodes().isNotEmpty()
            }
        }
        if (compose.onAllNodesWithText(text(R.string.action_trust)).fetchSemanticsNodes().isNotEmpty()) {
            compose.onNodeWithText(text(R.string.action_trust)).performClick()
        }
        compose.waitUntil(40_000) {
            compose.onAllNodesWithContentDescription(text(R.string.terminal_disconnect_cd))
                .fetchSemanticsNodes().isNotEmpty()
        }
        compose.waitUntil(40_000) {
            TestApp.app.sessionManager.sessions.value.any { it.status == SessionManager.Status.Connected }
        }
        compose.waitForIdle()
    }

    private companion object {
        const val HOST_LABEL = "forward-test"
        const val KEY_LABEL = "forward-test-key"

        /** High enough for an app to bind, and nothing else on the emulator wants it. */
        const val LOCAL_PORT = 18080
    }
}
