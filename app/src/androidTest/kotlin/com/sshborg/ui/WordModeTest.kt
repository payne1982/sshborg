package com.sshborg.ui

import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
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
import com.sshborg.data.ssh.SshManager
import com.sshborg.service.SessionManager
import com.sshborg.terminal.TerminalView
import java.io.File
import java.util.Properties
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Word mode lasts as long as the session.
 *
 * It used to last as long as the screen was composed, which meant that going to the background
 * and coming back turned it off without anyone turning it off. The activity is recreated here
 * rather than backgrounded: it is the same thing from the composition's point of view, only
 * harsher — the whole screen is built again against a session that was never interrupted.
 *
 * Deliberately nothing in the database: the mode belongs to this session and goes with it.
 */
@RunWith(AndroidJUnit4::class)
class WordModeTest {

    @get:Rule val compose = createEmptyComposeRule()

    private lateinit var scenario: ActivityScenario<MainActivity>

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext
    private fun text(id: Int) = context.getString(id)

    private var host: HostEntity? = null
    private var key: SshKeyEntity? = null

    @After fun cleanUp() {
        if (::scenario.isInitialized) scenario.close()
        TestApp.app.sessionManager.removeAll()
        runBlocking {
            TestApp.app.appPreferences.setExtraKeysBarPinned(false)
            host?.let { TestApp.app.db.hostDao().delete(it) }
            key?.let { TestApp.app.db.sshKeyDao().delete(it) }
        }
    }

    @Test fun wordModeSurvivesTheScreenBeingBuiltAgain() {
        arrange()
        openASession()

        compose.onNodeWithContentDescription(text(R.string.extra_key_action_word_mode)).performClick()
        compose.waitUntil(5_000) { sessionWordMode() }
        assertTrue("the press did not reach the session", sessionWordMode())
        assertTrue("the terminal view was not put into word mode", terminalViewWordMode())

        scenario.recreate()
        compose.waitUntil(20_000) {
            compose.onAllNodesWithContentDescription(text(R.string.terminal_disconnect_cd))
                .fetchSemanticsNodes().isNotEmpty()
        }
        compose.waitForIdle()

        assertTrue("the session forgot word mode", sessionWordMode())
        compose.waitUntil(5_000) { terminalViewWordMode() }
        assertTrue(
            "the screen was built again and did not put the session's word mode back on the view",
            terminalViewWordMode(),
        )
    }

    private fun sessionWordMode() =
        TestApp.app.sessionManager.sessions.value.any { it.wordMode }

    /** The real view, found in the activity: word mode is an inputType, not a piece of state. */
    private fun terminalViewWordMode(): Boolean {
        var found = false
        scenario.onActivity { activity ->
            val root = activity.findViewById<ViewGroup>(android.R.id.content)
            found = root.firstTerminalView()?.wordMode == true
        }
        return found
    }

    private fun View.firstTerminalView(): TerminalView? {
        if (this is TerminalView) return this
        if (this !is ViewGroup) return null
        for (i in 0 until childCount) children(i)?.let { return it }
        return null
    }

    private fun ViewGroup.children(i: Int): TerminalView? = getChildAt(i).firstTerminalView()

    // ── arranging ───────────────────────────────────────────────────────────────

    private fun arrange() {
        val settings = File(context.getExternalFilesDir(null), "demo.properties")
        val keyFile = File(context.getExternalFilesDir(null), "demo.key")
        assumeTrue(
            "no server on this device to open a session against: ${settings.path}",
            settings.isFile && keyFile.isFile,
        )
        val demo = Properties().apply { settings.reader().use { load(it) } }
        val address = demo.getProperty("host").orEmpty()
        val user = demo.getProperty("user").orEmpty()
        assumeTrue("demo.properties carries no host and user", address.isNotBlank() && user.isNotBlank())

        TestApp.asReturningUser()
        runBlocking {
            // The bar comes and goes with the keyboard by default, and the key being pressed here
            // is on it: pinned, it is on screen without a keyboard in the way. Put back after.
            TestApp.app.appPreferences.setExtraKeysBarPinned(true)
        }
        runBlocking {
            val db = TestApp.app.db
            db.hostDao().getAllOnce().filter { it.label == HOST_LABEL }.forEach { db.hostDao().delete(it) }
            db.sshKeyDao().getAllOnce().filter { it.label == KEY_LABEL }.forEach { db.sshKeyDao().delete(it) }
            val imported = SshManager.importPrivateKey(keyFile.readText())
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
                HostEntity(label = HOST_LABEL, hostname = address, username = user, keyId = keyId),
            )
            host = db.hostDao().getById(hostId)
        }
        scenario = ActivityScenario.launch(MainActivity::class.java)
        compose.waitForIdle()
    }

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
        const val HOST_LABEL = "wordmode-test"
        const val KEY_LABEL = "wordmode-test-key"
    }
}
