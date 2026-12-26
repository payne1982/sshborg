package com.sshborg.service

import com.sshborg.data.ssh.SftpEntry
import com.sshborg.data.ssh.ShellSession
import com.sshborg.data.terminal.TerminalTransport
import com.sshborg.data.ssh.SftpSession
import com.sshborg.terminal.TerminalEmulator
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

class SessionManager {

    enum class SessionType { Shell, Sftp }

    enum class Status { Connecting, Connected, Disconnected, Error }

    data class ActiveSession(
        val id: String,
        val hostId: Long,
        val hostLabel: String,
        val type: SessionType,
        val status: Status = Status.Connecting,
        // Shell-specific
        val shellSession: ShellSession? = null,
        /**
         * Where this terminal's bytes come from. Held here rather than in the ViewModel because a
         * tab switch recreates the ViewModel and a transport may be carrying state that cannot be
         * rebuilt — a mosh session's sequence counter, for one.
         */
        val transport: TerminalTransport? = null,
        val emulator: TerminalEmulator? = null,
        /**
         * Whether the keyboard is in word mode for this session.
         *
         * Here rather than in the screen's own state because that state is dropped whenever the
         * terminal leaves the composition — going to the background and coming back is enough —
         * and the mode was then off again without anyone turning it off. Here rather than on the
         * host row because it is deliberately **not** a setting: it lasts as long as the session
         * and no longer, which is what was asked for.
         */
        val wordMode: Boolean = false,
        /**
         * Whether a tap is handed to the application as a click, for this session.
         *
         * Here for the same reason as [wordMode]: the screen's own state is dropped whenever the
         * terminal leaves the composition, and a mode that switched itself off while you were
         * reading a notification would be worse than not having it. Starts from the global
         * preference and is switched from the key bar after that.
         */
        val tapAsClick: Boolean = false,
        // Terminal suggestion state — cached here so it survives the ViewModel
        // being recreated when switching between sibling tabs.
        val commandHistory: List<String> = emptyList(),
        val promptPrefix: String = "",
        /**
         * The ssh line that still has to be typed into a bastion's shell to finish walking a
         * jump chain, or null once it has been. Here for the same reason as the rest: it is
         * armed a moment after the session connects, and a tab switch inside that moment would
         * otherwise leave the session sitting on the bastion for ever.
         */
        val pendingHopCommand: String? = null,
        // SFTP-specific
        val sftpSession: SftpSession? = null,
        val sftpCurrentPath: String = "/",
        val sftpCut: SftpCut? = null,
    )

    /**
     * Entries cut in the SFTP browser, waiting to be pasted somewhere else on the same server.
     *
     * Held on the session rather than in the browser's ViewModel, which is recreated when you
     * step into a terminal tab and back — and deliberately scoped to one session, because a cut
     * is a rename on one server: pasting it onto another host would be a transfer, which SFTP
     * cannot do at all.
     */
    data class SftpCut(val fromDir: String, val entries: List<SftpEntry>)

    private val _sessions = MutableStateFlow<List<ActiveSession>>(emptyList())
    val sessions: StateFlow<List<ActiveSession>> = _sessions.asStateFlow()

    /**
     * Transient flag set while the terminal is switching between sibling tabs.
     * The leaving screen consumes it to skip hiding the soft keyboard, so the
     * keyboard stays up across a tab switch instead of being dismissed by the
     * outgoing screen's onDispose. Not part of session state on purpose.
     */
    @Volatile
    var switchingTab: Boolean = false

    /**
     * Whether the soft keyboard was up when each terminal session was last on screen, by session
     * id. A session not in here has never been on screen, and a new one opens with the keyboard
     * up — that one moment is the only time anything raises it by itself. From then on the
     * terminal records what the user does with it and restores that on the way back in, so a
     * keyboard put away stays away across tab switches and re-entries.
     *
     * Not part of session state on purpose: it is where the keyboard was, not what the session is,
     * and writing it through [update] would recompose every screen watching the session list.
     */
    private val keyboardUp = java.util.concurrent.ConcurrentHashMap<String, Boolean>()

    fun keyboardWasUp(id: String): Boolean = keyboardUp[id] ?: true

    fun setKeyboardUp(id: String, up: Boolean) {
        if (id == frozenKeyboard) return
        keyboardUp[id] = up
    }

    /**
     * The one session whose keyboard memory is sealed: the tab being left, from the tap that
     * leaves it until it is on screen again.
     *
     * Without this the memory cannot be trusted at all. The IME insets belong to the window, not
     * to a screen, and the screen being left stays composed for the length of the tab transition
     * — longer than it takes the arriving tab to open the keyboard. The tab being left therefore
     * watched the arriving tab's keyboard and wrote it down as its own: leave a tab with the
     * keyboard away, arrive somewhere that opens it, and the tab you left is marked "up". Which
     * is exactly the keyboard that then came back, unasked, the next time you returned to it.
     *
     * One slot is enough: only one tab can be being left at a time.
     */
    @Volatile
    private var frozenKeyboard: String? = null

    fun freezeKeyboard(id: String) {
        frozenKeyboard = id
    }

    fun thawKeyboard(id: String) {
        if (frozenKeyboard == id) frozenKeyboard = null
    }

    /**
     * Cluster-scoped override for the extra-keys bar "pin". Null = untouched, so the
     * UI falls back to the settings default. Set to a concrete value when the user taps
     * the on-bar pin; it holds for as long as at least one session is open and resets to
     * null when the last one closes, so a fresh cluster starts from the settings default.
     * Not part of session state on purpose.
     */
    private val _extraBarPinned = MutableStateFlow<Boolean?>(null)
    val extraBarPinned: StateFlow<Boolean?> = _extraBarPinned.asStateFlow()

    fun setExtraBarPinned(pinned: Boolean) {
        _extraBarPinned.value = pinned
    }

    fun create(hostId: Long, hostLabel: String, type: SessionType): String {
        val id = UUID.randomUUID().toString()
        _sessions.update { it + ActiveSession(id, hostId, hostLabel, type) }
        return id
    }

    fun update(id: String, block: (ActiveSession) -> ActiveSession) {
        _sessions.update { list -> list.map { if (it.id == id) block(it) else it } }
    }

    fun remove(id: String) {
        val session = _sessions.value.find { it.id == id }
        runCatching { session?.transport?.close() }
        runCatching { session?.shellSession?.disconnect() }
        runCatching { session?.sftpSession?.disconnect() }
        _sessions.update { list -> list.filter { it.id != id } }
        keyboardUp.remove(id)
        thawKeyboard(id)
        if (_sessions.value.isEmpty()) _extraBarPinned.value = null
    }

    /**
     * Sessions closed by something other than the screen they belong to, by id.
     *
     * There is one such thing in the app: **Disconnect all** in the notification, which closes
     * every session at once and leaves whatever screen is up showing a session that no longer
     * exists. A screen that reads from its session finds that out by itself — the terminal's read
     * loop reaches the end of its transport and [com.sshborg.ui.terminal.ReaderEnding] tells it
     * what the end meant. The SFTP browser has no loop to reach the end of: it sits on a listing
     * it already fetched, so being told is the only way it can know.
     *
     * Not replayed and not buffered beyond the moment: a screen that was not there has nothing to
     * leave, and a session closed while nobody was watching is simply closed.
     */
    private val _closedFromOutside = MutableSharedFlow<String>(extraBufferCapacity = EXTERNAL_CLOSE_BUFFER)
    val closedFromOutside: SharedFlow<String> = _closedFromOutside.asSharedFlow()

    fun removeAll() {
        val closed = _sessions.value.map { it.id }
        _sessions.update { list ->
            list.forEach {
                runCatching { it.transport?.close() }
                runCatching { it.shellSession?.disconnect() }
                runCatching { it.sftpSession?.disconnect() }
            }
            emptyList()
        }
        _extraBarPinned.value = null
        closed.forEach { _closedFromOutside.tryEmit(it) }
    }

    fun get(id: String): ActiveSession? = _sessions.value.find { it.id == id }

    fun forHost(hostId: Long, type: SessionType): List<ActiveSession> =
        _sessions.value.filter { it.hostId == hostId && it.type == type }

    private companion object {
        /** Enough for every session the notification can close at once, and then some. */
        const val EXTERNAL_CLOSE_BUFFER = 32
    }
}
