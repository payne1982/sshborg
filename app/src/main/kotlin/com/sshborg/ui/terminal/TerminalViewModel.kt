package com.sshborg.ui.terminal

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.sshborg.R
import com.sshborg.data.MoshPatience
import androidx.lifecycle.viewModelScope
import com.sshborg.BuildConfig
import com.sshborg.SshBorgApp
import com.sshborg.data.db.HostEntity
import com.sshborg.data.ExtraBar
import com.sshborg.data.ExtraBarPresets
import com.sshborg.data.KeystoreManager
import com.sshborg.data.ssh.*
import com.sshborg.data.terminal.MoshTerminalTransport
import com.sshborg.data.terminal.SshTerminalTransport
import com.sshborg.data.terminal.TerminalTransport
import com.sshborg.service.SessionManager
import com.sshborg.service.SshForegroundService
import com.sshborg.data.terminal.ScreenPast
import com.sshborg.terminal.TerminalEmulator
import com.sshborg.terminal.TerminalScreenHistory
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.*
import java.io.ByteArrayOutputStream

sealed interface ConnectionState {
    object Connecting : ConnectionState
    object Connected : ConnectionState
    /** @param changed the host had a key pinned and this is not it. */
    data class HostKeyPrompt(val hostname: String, val fingerprint: String, val changed: Boolean) : ConnectionState
    /**
     * @param banner what the server said before letting anyone in, if it said anything. It is
     *               read before typing or not at all, which is why it comes with the prompt.
     */
    data class PasswordPrompt(
        val hostname: String,
        val wrongPassword: Boolean = false,
        val banner: String? = null,
    ) : ConnectionState
    data class Error(val message: String, val detail: String? = null) : ConnectionState
    /**
     * Mosh was asked for and could not be had. There is no silent fall back to SSH: the switch is
     * per host and explicit, so somebody who asked for mosh and did not get it is owed the reason
     * and the choice. The SSH session is already open and healthy underneath, which is why
     * carrying on over it costs nothing.
     *
     * @param detail what the server said, with the handover line taken out of it; null when the
     *   failure was silence, which has nothing to show.
     */
    data class MoshFailed(
        val reason: MoshUnavailable.Reason,
        val detail: String? = null,
    ) : ConnectionState
    /**
     * @param summary short, human-readable line shown under the title (all non-clean cases).
     * @param detail  full technical cause (exception text + recent JSch log tail), shown
     *                in the expandable, scrollable, copyable section. Null → no details section.
     */
    data class Disconnected(val summary: String? = null, val detail: String? = null) : ConnectionState
}

class TerminalViewModel(app: Application) : AndroidViewModel(app) {

    private val sshBorgApp    = app as SshBorgApp
    private val sessionManager = sshBorgApp.sessionManager
    private val hostDao        = sshBorgApp.db.hostDao()
    private val keyDao         = sshBorgApp.db.sshKeyDao()
    private val prefs          = sshBorgApp.appPreferences

    private var scrollbackLines = 2000
    init {
        viewModelScope.launch {
            scrollbackLines = prefs.scrollbackLines.first()
        }
    }

    private var sessionId: String? = null

    /** Emulator for the current session — initialized in attach(). */
    private val _emulator = MutableStateFlow(TerminalEmulator(80, 24))
    val emulatorFlow: StateFlow<TerminalEmulator> = _emulator.asStateFlow()

    private val _state = MutableStateFlow<ConnectionState>(ConnectionState.Connecting)
    val state: StateFlow<ConnectionState> = _state

    private val _title = MutableStateFlow("")
    val title: StateFlow<String> = _title

    var onNeedsRedraw: (() -> Unit)? = null

    private var shellSession: ShellSession? = null

    /**
     * What became of the host's forwarding rules, for the screen to report — emptied once it
     * has, so that coming back to this tab does not say it again. See [ForwardOutcome].
     */
    private val _forwards = MutableStateFlow<List<ForwardOutcome>>(emptyList())
    val forwards: StateFlow<List<ForwardOutcome>> = _forwards.asStateFlow()

    fun forwardsReported() { _forwards.value = emptyList() }

    /**
     * Remembers word mode for as long as the session lives. See [SessionManager.ActiveSession]:
     * the screen's own state does not survive the terminal leaving the composition, and nothing
     * about this belongs in the database.
     */
    fun setWordMode(on: Boolean) {
        val id = sessionId ?: return
        sessionManager.update(id) { it.copy(wordMode = on) }
    }

    /**
     * Whether an application is asking for the mouse, for the key bar to show or dim its switch.
     *
     * Kept as state rather than read from the emulator when needed: the emulator changes under
     * the reading thread and tells nobody, while this is written exactly where host bytes are
     * applied — the one place that knows a mode may just have changed.
     */
    private val _mouseWanted = MutableStateFlow(false)
    val mouseWanted: StateFlow<Boolean> = _mouseWanted

    /** Remembers for this session, the same way [setWordMode] does and for the same reason. */
    fun setTapAsClick(on: Boolean) {
        val id = sessionId ?: return
        sessionManager.update(id) { it.copy(tapAsClick = on) }
    }

    /**
     * Where the terminal's bytes come from. Separate from [shellSession] on purpose: the SSH
     * session carries SFTP, port forwarding, the agent and the shell history, and it stays even
     * when the terminal itself is riding something else.
     */
    private var transport: TerminalTransport? = null
    private var readerJob: Job? = null
    private var connectJob: Job? = null

    private val hostKeyResult  = MutableSharedFlow<Boolean>(extraBufferCapacity = 1)
    /** True = carry on over SSH, false = leave. See [ConnectionState.MoshFailed]. */
    private val moshFailureResult = MutableSharedFlow<Boolean>(extraBufferCapacity = 1)
    private val passwordResult = MutableSharedFlow<String>(extraBufferCapacity = 1)

    // ── Command history suggestions ───────────────────────────────────────────

    /** Commands loaded from the server's shell history file, most-recent first. */
    private val _commandHistory = MutableStateFlow<List<String>>(emptyList())

    /** Filtered suggestions for the current partial input. */
    private val _suggestions = MutableStateFlow<List<String>>(emptyList())
    val suggestions: StateFlow<List<String>> = _suggestions

    val suggestionsBarSticky: StateFlow<Boolean> =
        prefs.suggestionsBarSticky.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    /**
     * Effective "pinned" state of the extra-keys bar: the cluster-scoped override from
     * [SessionManager] if the user has toggled the on-bar pin, otherwise the settings
     * default. When true the bar stays visible with the keyboard closed.
     */
    val extraBarPinned: StateFlow<Boolean> =
        combine(sessionManager.extraBarPinned, prefs.extraKeysBarPinned) { override, default ->
            override ?: default
        }.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    /** Flips the pin, storing a concrete override for the current terminal cluster. */
    fun toggleExtraBarPinned() {
        sessionManager.setExtraBarPinned(!extraBarPinned.value)
    }

    /** Layout of the extra-key bar (issue #12) and the list offered by its switch menu. */
    val extraBar: StateFlow<ExtraBar> =
        prefs.extraBar.stateIn(viewModelScope, SharingStarted.Eagerly, ExtraBarPresets.all.first())
    val allExtraBars: StateFlow<List<ExtraBar>> =
        prefs.allExtraBars.stateIn(viewModelScope, SharingStarted.Eagerly, ExtraBarPresets.all)

    fun selectExtraBar(id: String) {
        viewModelScope.launch { prefs.setExtraBarSelectedId(id) }
    }

    /** Prompt string detected from first terminal render, used to strip it from the input line. */
    private var promptPrefix = ""
    private var promptDetected = false
    private var promptDetectJob: Job? = null
    /**
     * The ssh line that still has to be typed into a bastion's shell to finish walking a jump
     * chain, and the clock that types it if no prompt is ever recognised.
     *
     * Volatile because it is armed on the connect's own thread and taken on the main one.
     */
    @Volatile private var pendingHopCommand: String? = null
    /** Re-armed by every chunk the login prints: it fires once the output has gone quiet. */
    private var hopQuietJob: Job? = null
    /** Armed once, and the reason a login that never stops talking is still typed into. */
    private var hopDeadlineJob: Job? = null

    /**
     * When the ssh line went out to the bastion, on the monotonic clock, or 0 when none ever did.
     *
     * Elapsed real time and not the wall clock: this is only ever read as an interval, and a wall
     * clock that an NTP sync moves while somebody is logging in would make that interval anything
     * at all. Read by [finishSession] on the reader's thread, written on another, hence volatile.
     */
    @Volatile private var hopTypedAt = 0L
    private var suggestionsUpdateJob: Job? = null

    /** Emitted when the remote shell exits cleanly — screen should navigate back automatically. */
    private val _navBack = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val navBack: SharedFlow<Unit> = _navBack

    private val _outOfContact = MutableStateFlow(0)

    /**
     * Seconds since the far end was last heard from, 0 while in contact or when the transport
     * cannot tell — see [TerminalTransport.outOfContactSeconds]. The screen shows a line once it
     * passes a threshold, and takes it away by itself when contact returns.
     */
    val outOfContact: StateFlow<Int> = _outOfContact.asStateFlow()

    private var contactJob: Job? = null

    private val _barWouldHideOutput = MutableStateFlow(false)

    /**
     * Whether a title bar lying over the top of this terminal would cover the host's own output
     * rather than rows deliberately left blank for it.
     *
     * The retracting bar is an overlay, and what keeps it from hiding anything is [rowsUnderTitleBar]
     * line feeds written into the emulator before the first byte arrives, so that the login begins
     * below it. That works because under SSH the output is a stream appended at the cursor.
     *
     * Under mosh it does not work and cannot be made to: the first frame homes the cursor and
     * clears the screen before painting at absolute positions, so the line feeds are erased —
     * measured on the wire rather than assumed. The screen is the server's there, and the
     * client is not allowed to edit it. So the bar starts out of the way instead, and a tap still
     * brings it back for as long as it is wanted.
     */
    val barWouldHideOutput: StateFlow<Boolean> = _barWouldHideOutput.asStateFlow()

    /**
     * Whether the host of this session may put text on the clipboard with `OSC 52`, kept current.
     *
     * Observed and not read once: the switch lives in the host editor, and the message the screen
     * shows when it happens carries a *Disable* of its own, so the answer can change while the
     * session is open.
     */
    private val clipboardAllowed = MutableStateFlow(false)

    private val _clipboardFromHost = MutableSharedFlow<String>(
        replay = 0, extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )

    /**
     * Text the far end has asked to put on the clipboard, for the screen to act on — or to drop.
     *
     * An event nobody is there for is **dropped rather than queued**: only the session on screen
     * is collected, and only while the app is in front, and a clipboard that changes minutes
     * later with no visible cause is the surprise this feature exists to avoid. The emulator
     * keeps parsing in the background — the sessions outlive the screen — so this is where that
     * is decided.
     *
     * **One slot and `DROP_OLDEST`, not a rendezvous.** The first attempt said "no buffer at
     * all", which reads like the strictest possible version of that rule and does the opposite:
     * on a rendezvous shared flow `tryEmit` fails whenever anybody *is* subscribed, because
     * delivery there needs the emitter to suspend, and succeeds when nobody is, dropping the
     * value. So the clipboard was written in exactly the case where nothing should happen and
     * never in the case it was built for — measured, after a phone reported the title changing
     * and the clipboard never doing. `ClipboardHandoffTest` holds the two apart. And `tryEmit`
     * rather than `emit` is not a detail: this is called on the thread that applies host bytes,
     * which must never be suspended by a screen that is slow or absent.
     */
    val clipboardFromHost: SharedFlow<String> = _clipboardFromHost.asSharedFlow()

    /**
     * Attaches this ViewModel to an existing session in [SessionManager].
     * Must be called before [connect]. If the session is already connected, starts reading.
     */
    fun attach(id: String) {
        sessionId = id
        val session = sessionManager.get(id) ?: run {
            _state.value = ConnectionState.Error(getApplication<Application>().getString(R.string.error_session_not_found))
            return
        }

        // Get or create the emulator for this session
        val em = session.emulator ?: TerminalEmulator(80, 24, scrollbackLines).also { newEm ->
            sessionManager.update(id) { it.copy(emulator = newEm) }
        }
        em.onTitleChanged = { t -> _title.value = t }
        em.onClipboard = { text -> if (clipboardAllowed.value) _clipboardFromHost.tryEmit(text) }
        _emulator.value = em

        // The host's own answer about the clipboard, followed rather than fetched: the list is
        // already observable, and this way the switch moving in the editor — or the Disable on
        // the message itself — is in force at once, without a session having to be reopened.
        viewModelScope.launch {
            hostDao.getAll()
                .map { hosts -> hosts.firstOrNull { it.id == session.hostId }?.clipboardWrite == true }
                .distinctUntilChanged()
                .collect { clipboardAllowed.value = it }
        }

        // Asked of the host rather than of the transport, because the bar's own countdown is
        // shorter than a login: by the time there is a transport to ask, it would already have
        // covered the first screenful. Corrected from the transport once there is one, so a
        // session that fell back to SSH is not left with a stale answer.
        viewModelScope.launch {
            _barWouldHideOutput.value = hostDao.getById(session.hostId)?.mosh == true
        }

        // Restore suggestion state cached on the session. When switching tabs the
        // ViewModel is recreated, and attach() (not connect()) runs, so without this
        // the loaded command history and detected prompt would be lost and the
        // suggestion bar would stay empty until a full reconnect.
        _commandHistory.value = session.commandHistory
        if (session.promptPrefix.isNotEmpty()) {
            promptPrefix = session.promptPrefix
            promptDetected = true
        }

        // If already connected, resume reading
        if (session.shellSession != null) {
            shellSession = session.shellSession
            val resumed = session.transport ?: SshTerminalTransport(session.shellSession).also { made ->
                sessionManager.update(id) { it.copy(transport = made) }
            }
            transport = resumed
            if (resumed.isConnected) {
                _state.value = ConnectionState.Connected
                startReading(resumed)
                // Still owed its ssh line: the ViewModel that armed it was thrown away by a tab
                // switch before the prompt it was waiting for came. Here and not up with the rest
                // of the restored state, because the prompt it waits on has been restored by now
                // — so a session whose prompt is already known is typed into at once.
                session.pendingHopCommand?.let { armHopCommand(it) }
            } else {
                // Session dropped while backgrounded: no exception to catch here, so show JSch's
                // own last disconnect reason as the summary (falls back to a generic line).
                _state.value = ConnectionState.Disconnected(
                    summary = com.sshborg.data.ssh.SshDiagnostics.lastDisconnectReason()
                        ?: getApplication<Application>().getString(R.string.terminal_connection_lost),
                    detail = com.sshborg.data.ssh.SshDiagnostics.lastDisconnectDetail(),
                )
                sessionManager.update(id) { it.copy(status = SessionManager.Status.Disconnected) }
            }
        }
        // else: fresh session — maybeConnect() will start it once a real size is known.
        attached = true
        maybeConnect()
    }

    /**
     * Rows at the top of the grid that the retracting title bar lies over, as the screen measures
     * them (0 when the bar is fixed and the terminal starts below it). Used once, at login, by
     * [connect].
     */
    var rowsUnderTitleBar = 0

    /** Set once [attach] has run, so a size callback that races ahead of it doesn't try to connect early. */
    private var attached = false
    /** Last real geometry reported by the view (0 until the first measurement). */
    private var lastCols = 0
    private var lastRows = 0

    /**
     * Called by the view every time it measures its size. For a fresh session this drives the
     * initial connection: we connect only once we have BOTH an attached session and a real
     * measurement, at that measurement, so the login banner is generated and rendered at the
     * correct width from the start instead of being printed at a default 80 cols and then
     * truncated by the later shrink. Later measurements are plain resizes.
     */
    fun onTerminalSize(cols: Int, rows: Int) {
        lastCols = cols; lastRows = rows
        if (shellSession != null) resize(cols, rows) else maybeConnect()
    }

    /** Connects a fresh session as soon as it is both attached and has a real measured size. */
    private fun maybeConnect() {
        if (shellSession != null || connectJob != null || !attached) return
        if (lastCols > 0 && lastRows > 0) connect(lastCols, lastRows)
        // else: no measurement yet — wait for the first onTerminalSize (connectWithDefaultsIfPending covers the never-measured case)
    }

    /** Fallback: if a fresh session is still unconnected (e.g. no measurement arrived), connect it. */
    fun connectWithDefaultsIfPending() {
        if (shellSession != null || connectJob != null || !attached) return
        if (lastCols > 0 && lastRows > 0) connect(lastCols, lastRows) else connect()
    }

    /** Starts the SSH connection for a newly created session. */
    fun connect(columns: Int = 80, rows: Int = 24) {
        val id     = sessionId ?: return
        val hostId = sessionManager.get(id)?.hostId ?: return
        if (connectJob?.isActive == true) return

        // Size the emulator to the real terminal geometry before any bytes arrive, so the
        // login banner is laid out at the right width from the start. This avoids the
        // shrink-and-truncate that happened when we opened at a default 80x24 and only
        // resized after the banner had already been printed.
        synchronized(_emulator.value) { _emulator.value.resize(columns, rows) }

        connectJob = viewModelScope.launch(Dispatchers.IO) {
            val host = hostDao.getById(hostId) ?: run {
                _state.value = ConnectionState.Error(getApplication<Application>().getString(R.string.error_host_not_found)); return@launch
            }
            // Pre-loaded for host-list mode so they can be looked up in onHostKeyVerify, and
            // so the first of them can be recognised as a bastion just below.
            val jumpHostEntities = if (host.jumpMode == "host_list") {
                buildJumpHostEntities(host.jumpHostIdList)
            } else emptyList()

            // Mosh cannot be tunnelled through a jump chain, so a host whose first hop is itself
            // a mosh host is reached from the other end: the session is made *to that bastion*
            // over mosh, and the rest of the way is typed into it as one ssh command. See
            // [BastionHop] for why one command and not a hop at a time.
            //
            // The bastion's own switch is the whole decision, and there is deliberately nothing
            // to tick on this row: a second consent would only be a second way to be puzzled,
            // and a host's mosh switch already means "reach me over mosh" wherever it is read
            // from. A chain whose first hop has mosh off is tunnelled exactly as it always was.
            //
            // Only the terminal works this way. The SFTP tab opens a session of its own through
            // the whole chain exactly as it did before, because that one is SSH and can be
            // tunnelled.
            //
            // A saved password on this row does not change it. Past the bastion every login is
            // run by the bastion's own ssh, which cannot be handed a password we hold — so it
            // asks, in the terminal, and the person answers it there. That is true of the hops
            // in the middle and it is just as true of the destination: a prompt is not a
            // failure. What a saved password costs here is being typed instead of being used,
            // which the form says plainly; what it used to cost was mosh.
            val bastion = jumpHostEntities.firstOrNull()?.takeIf { it.mosh }
            val hopCommand = bastion?.let {
                BastionHop.compose(
                    target  = BastionHop.Endpoint(host.username, host.hostname, host.port),
                    through = jumpHostEntities.drop(1)
                        .map { h -> BastionHop.Endpoint(h.username, h.hostname, h.port) },
                )
            }
            // A name no shell can be trusted with is the one way out of the arrangement: the
            // bastion is given up on and the ordinary chain is walked instead, which is what this
            // host did before any of this existed.
            val via = bastion?.takeIf { hopCommand != null }
            // The machine this session dials and logs in to: the host itself, or its bastion.
            // Everything about the login belongs to that machine — credentials, host key, legacy
            // ciphers, which mosh-server is started — while everything about the destination
            // still belongs to the host: the ssh line, the connection count, the SFTP tab.
            val target = via ?: host

            var auth: SshAuth = buildAuth(target)
            // The person closed the password prompt instead of answering it. The attempt then
            // ends as an authentication failure, which must not be read as one worth retrying.
            var passwordCancelled = false
            // A server has refused a password at some point, so every prompt from here on says
            // so — including one raised on a later attempt, which starts counting again.
            var passwordRefused = false
            // Whether this attempt got as far as asking. Without it, a server that offers no
            // password method at all would fail, be retried, and fail again for ever.
            var passwordAsked = false

            while (true) {
                _state.value = ConnectionState.Connecting
                passwordAsked = false

                // Empty when the bastion walks the chain: there is nothing left for SSH to
                // tunnel, and what was the first hop is the machine being dialled.
                val jumpHosts = if (via != null) emptyList()
                else if (host.jumpMode == "host_list") {
                    jumpHostEntities.mapNotNull { jumpHost ->
                        val jumpAuth = buildJumpAuth(jumpHost) ?: return@mapNotNull null
                        JumpHost(
                            host             = jumpHost.hostname,
                            port             = jumpHost.port,
                            username         = jumpHost.username,
                            knownHostsEntry  = jumpHost.knownHostsEntry,
                            auth             = jumpAuth,
                            hostId           = jumpHost.id,
                        )
                    }
                } else {
                    parseJumpHosts(host.jumpHosts, host.jumpHostKeys)
                }

                val result = runCatching {
                    SshManager.openShell(
                        params = SshConnectionParams(
                            hostname           = target.hostname,
                            port               = target.port,
                            username           = target.username,
                            auth               = auth,
                            // Either row asking for it is enough. The hop that needs the key is
                            // the bastion, and the host that needs it is the one behind it, so
                            // demanding the switch on both would only mean the ssh line failing
                            // for a reason nobody would look for in the other host's form.
                            agentForwarding    = host.agentForwarding || via?.agentForwarding == true,
                            knownHostsEntry    = target.knownHostsEntry,
                            jumpHosts          = jumpHosts,
                            // The destination's rules, on the bastion's session — the one session
                            // SSH still has when the rest of the way is walked by the bastion's
                            // own client. A rule naming a machine reaches it exactly as before,
                            // the bastion being on the same side of the door. A rule saying
                            // `localhost` does not: it is resolved by the far end of the session,
                            // and that end is now the bastion rather than the host behind it.
                            portForwardings    = parsePortForwardings(host.portForwardings),
                            allowLegacyCiphers = target.allowLegacyCiphers,
                            // Only mosh has a reason to care which family a session is born on,
                            // and only its own hosts carry an answer.
                            addressFamily      = if (target.mosh) target.moshFamily else "auto",
                        ),
                        columns = columns,
                        rows    = rows,
                        // Raised from inside the connect, because the banner only exists there
                        // (see [SshAuth.Interactive]). Blocks the JSch thread while the person
                        // reads and types, exactly as the host-key question below does.
                        onPasswordNeeded = { hostname, banner, retry ->
                            runBlocking {
                                passwordAsked = true
                                if (retry) passwordRefused = true
                                _state.value = ConnectionState.PasswordPrompt(
                                    hostname      = hostname,
                                    wrongPassword = passwordRefused,
                                    banner        = banner,
                                )
                                val pwd = passwordResult.first()
                                if (pwd.isEmpty()) {
                                    passwordCancelled = true
                                    null
                                } else {
                                    _state.value = ConnectionState.Connecting
                                    pwd
                                }
                            }
                        },
                        onHostKeyVerify = { hostname, fingerprint, keyLine, changed ->
                            runBlocking {
                                _state.value = ConnectionState.HostKeyPrompt(hostname, fingerprint, changed)
                                val accepted = hostKeyResult.first()
                                if (accepted) {
                                    _state.value = ConnectionState.Connecting
                                    val current = hostDao.getById(hostId)
                                    if (current != null) {
                                        // Asked of the machine being dialled, which through a
                                        // bastion is the bastion: its key is its own, and goes on
                                        // its own row rather than on the row that named it.
                                        if (hostname == target.hostname) {
                                            val dialled = hostDao.getById(target.id)
                                            // Whatever was pinned for this algorithm gives way to
                                            // what was just accepted. Pinning it only when nothing
                                            // was pinned yet is what made the dialog ask again on
                                            // every connection after a key really did change.
                                            if (dialled != null)
                                                hostDao.upsert(dialled.copy(
                                                    knownHostsEntry = KnownHosts.replacing(dialled.knownHostsEntry, keyLine),
                                                ))
                                        } else if (host.jumpMode == "host_list") {
                                            // Host-list: persist key to the jump host's own entity
                                            val jumpEntity = jumpHostEntities.find { it.hostname == hostname }
                                            if (jumpEntity != null) {
                                                val jCurrent = hostDao.getById(jumpEntity.id)
                                                if (jCurrent != null)
                                                    hostDao.upsert(jCurrent.copy(
                                                        knownHostsEntry = KnownHosts.replacing(jCurrent.knownHostsEntry, keyLine),
                                                    ))
                                            }
                                        } else {
                                            // Simple mode: persist to target's jumpHostKeys blob,
                                            // where the accepted line takes the place of the one
                                            // pinned for that hop and algorithm. Appending beside
                                            // it would leave the old key trusted for good.
                                            val merged = KnownHosts.replacing(current.jumpHostKeys, keyLine)
                                            if (merged != current.jumpHostKeys)
                                                hostDao.upsert(current.copy(jumpHostKeys = merged))
                                        }
                                    }
                                }
                                accepted
                            }
                        },
                    )
                }

                val session = result.getOrNull()
                if (session != null) {
                    shellSession = session
                    _forwards.value = session.forwards
                    val em = _emulator.value
                    // Mosh when the machine being dialled asks for it and there is no chain left
                    // for SSH to walk. [target] is what makes that one test instead of two: it is
                    // the host for a direct session and the bastion for a walked one, and either
                    // way it is the row whose switch is being honoured.
                    //
                    // The second half is belt and braces as it always was — the form cannot save
                    // mosh together with a chain of its own — except that it now also catches a
                    // chain which could not be turned into an ssh line and is being tunnelled.
                    val made = (if (target.mosh && jumpHosts.isEmpty()) {
                        moshOrAnswerFor(session, target, em)
                    } else {
                        SshTerminalTransport(session)
                    }) ?: run {
                        // Asked, told why, and the answer was to leave.
                        runCatching { session.disconnect() }
                        withContext(Dispatchers.Main.immediate) {
                            _state.value = ConnectionState.Disconnected()
                        }
                        sessionManager.remove(id)
                        if (sessionManager.sessions.value.isEmpty()) SshForegroundService.stop(getApplication())
                        return@launch
                    }
                    transport = made
                    synchronized(em) {
                        made.resize(em.buffer.columns, em.buffer.rows)
                        // mosh keeps the terminal on its own side and sends us only what it looks
                        // like, so it never forwards `?1049h` and there is no alternate screen
                        // here to go by. Without this a scroll gesture inside tmux went to our
                        // scrollback instead of to tmux — found on a real device. Asked of the
                        // transport rather than remembered, so the two cannot drift apart: a
                        // session that carried on over SSH after mosh failed gets it right too.
                        em.hasAlternateScreen = !made.screenIsSynchronised
                    }
                    _barWouldHideOutput.value = made.screenIsSynchronised
                    if (made is MoshTerminalTransport) watchMoshInDebug(made)
                    withContext(Dispatchers.Main.immediate) {
                        sessionManager.update(id) {
                            it.copy(shellSession = session, transport = made, status = SessionManager.Status.Connected)
                        }
                        _state.value = ConnectionState.Connected
                    }
                    val dialled = hostDao.getById(target.id) ?: target
                    val pinned = KnownHosts.replacing(dialled.knownHostsEntry, session.hostKeyLine)
                    if (pinned != dialled.knownHostsEntry)
                        hostDao.upsert(dialled.copy(knownHostsEntry = pinned))
                    // Simple mode: new jump keys → target's jumpHostKeys blob
                    if (session.newJumpHostKeyLines.isNotEmpty()) {
                        val current = hostDao.getById(hostId) ?: host
                        val merged = session.newJumpHostKeyLines
                            .fold(current.jumpHostKeys) { blob, line -> KnownHosts.replacing(blob, line) }
                        if (merged != current.jumpHostKeys)
                            hostDao.upsert(current.copy(jumpHostKeys = merged))
                    }
                    // Host-list mode: new jump keys → each jump host's own knownHostsEntry
                    for ((jumpHostId, keyLine) in session.newJumpHostKeyUpdates) {
                        val jCurrent = hostDao.getById(jumpHostId) ?: continue
                        hostDao.upsert(jCurrent.copy(
                            knownHostsEntry = KnownHosts.replacing(jCurrent.knownHostsEntry, keyLine),
                        ))
                    }
                    hostDao.recordConnection(hostId, System.currentTimeMillis())
                    // A login that prints two lines leaves both of them under the title bar, and
                    // the screen reads as empty until the bar retracts. So the first prompt starts
                    // below the bar: as many line feeds as the bar covers, into our own grid,
                    // before the first byte of the banner arrives. Nothing is sent to the server
                    // and nothing enters the scrollback — the cursor simply begins further down.
                    //
                    // Here and not in [startReading], which also runs for a session being picked
                    // up again after the app was away: that one already has its output on screen
                    // and must not be nudged.
                    // Not when the screen is the far side's: writing into our own emulator then
                    // puts us out of step with the frames being computed against it, and the bar
                    // is kept out of the way instead (see [barWouldHideOutput]). It was a race as
                    // well as a mistake — whether these landed before the first frame's clear or
                    // after it decided whether the session was merely odd or actually corrupt,
                    // which is why it showed up as "sometimes three blank rows, sometimes not,
                    // and then the line jumps to the top after a few words".
                    val blankRows = if (made.screenIsSynchronised) 0 else {
                        rowsUnderTitleBar.coerceIn(0, (em.buffer.rows - 1).coerceAtLeast(0))
                    }
                    if (blankRows > 0) synchronized(em) { em.process("\n".repeat(blankRows)) }
                    startReading(made)
                    hopCommand?.takeIf { via != null }?.let { armHopCommand(it) }
                    if (prefs.historySuggestions.first()) loadCommandHistory(session)
                    // The global default, applied once: from here the key bar owns it.
                    if (prefs.tapIsClick.first()) setTapAsClick(true)
                    return@launch
                }

                val err = result.exceptionOrNull()
                // Closing the prompt is an answer: leave, and don't ask again.
                if (passwordCancelled) {
                    _state.value = ConnectionState.Disconnected()
                    sessionManager.remove(id)
                    if (sessionManager.sessions.value.isEmpty()) SshForegroundService.stop(getApplication())
                    return@launch
                }
                // A refused password is worth one more attempt, and the person is asked during
                // it — a saved password that no longer works becomes a question, with whatever
                // the server has to say in front of it. Only when this attempt did ask, or had
                // something saved to try: otherwise there is nobody to ask and nothing changes.
                val worthAsking = auth !is SshAuth.Interactive || passwordAsked
                if (isAuthFailure(err) && auth !is SshAuth.PublicKey && worthAsking) {
                    passwordRefused = true
                    auth = SshAuth.Interactive
                } else {
                    val summary = err?.message?.takeIf { it.isNotBlank() }
                        ?: getApplication<Application>().getString(R.string.error_connection_failed)
                    // The handshake trace goes with it: a connection that never opened has no
                    // negotiated algorithms to report, so without it the detail is a stack trace
                    // and nothing about what the two sides were trying to agree on.
                    val detail = listOfNotNull(err?.stackTraceToString(), SshDiagnostics.handshakeTrace())
                        .joinToString("\n\n").takeIf { it.isNotBlank() }
                    _state.value = ConnectionState.Error(summary, detail)
                    sessionManager.remove(id)
                    if (sessionManager.sessions.value.isEmpty()) SshForegroundService.stop(getApplication())
                    return@launch
                }
            }
        }
    }

    private fun isAuthFailure(err: Throwable?): Boolean {
        val msg = err?.message ?: return false
        return msg.contains("Auth fail", ignoreCase = true) ||
               msg.contains("Auth cancel", ignoreCase = true) ||
               msg.contains("USERAUTH", ignoreCase = true) ||
               msg.contains("authentication", ignoreCase = true)
    }

    private suspend fun buildJumpHostEntities(idList: String?): List<HostEntity> {
        if (idList.isNullOrBlank()) return emptyList()
        return idList.split(",").mapNotNull { it.trim().toLongOrNull() }
            .mapNotNull { hostDao.getById(it) }
    }

    /**
     * Public-key auth for [host]. A stored key is always unlocked — an encrypted one is unlocked
     * at import — so nothing has to be asked for here. Null when the host has no key, or its key
     * cannot be read.
     */
    private suspend fun keyAuthFor(host: HostEntity): SshAuth.PublicKey? {
        val key = host.keyId?.let { keyDao.getById(it) } ?: return null
        val pem = KeystoreManager.getPrivateKeyPem(key) ?: return null
        return SshAuth.PublicKey(pem)
    }

    /** Non-interactive auth for jump hosts — password must already be saved. */
    private suspend fun buildJumpAuth(host: HostEntity): SshAuth? {
        val keyAuth = keyAuthFor(host)
        return when {
            keyAuth != null -> keyAuth
            !host.encryptedPassword.isNullOrEmpty() ->
                runCatching { SshAuth.Password(KeystoreManager.decrypt(host.encryptedPassword)) }.getOrNull()
            !host.password.isNullOrEmpty() -> SshAuth.Password(host.password)
            else -> null
        }
    }

    private suspend fun buildAuth(host: HostEntity): SshAuth {
        val keyAuth = keyAuthFor(host)
        return if (keyAuth != null) {
            keyAuth
        } else if (!host.encryptedPassword.isNullOrEmpty()) {
            SshAuth.Password(KeystoreManager.decrypt(host.encryptedPassword))
        } else if (!host.password.isNullOrEmpty()) {
            SshAuth.Password(host.password)
        } else {
            // Nothing saved: the question is put during the connection instead of before it,
            // so the server's banner can be read before anything is typed.
            SshAuth.Interactive
        }
    }

    /**
     * Starts feeding the emulator from [transport], and decides what to do when it ends.
     *
     * The loop itself is three lines; everything that used to make it long — EOF against a late
     * exit status, a session that goes away without an EOF, JSch closing the pipe instead of
     * returning one — belongs to the transport, because every bit of it is specific to SSH. What
     * is left here is what the *terminal* has to do: feed the emulator, ask for a redraw, keep the
     * prompt detection and the suggestions fed, and close the session down when it is over.
     */
    private fun startReading(transport: TerminalTransport) {
        val em = _emulator.value
        // Whatever this transport knows about being out of contact, passed on to the screen. SSH
        // knows nothing, and then the number stays at zero and no line is ever shown.
        contactJob?.cancel()
        _outOfContact.value = 0
        transport.outOfContactSeconds?.let { seconds ->
            contactJob = viewModelScope.launch { seconds.collect { _outOfContact.value = it } }
        }
        em.onSendResponse = { bytes ->
            runCatching { transport.write(bytes) }
        }
        readerJob?.cancel()
        readerJob = viewModelScope.launch(Dispatchers.IO) {
            val end = transport.read { buffer, n ->
                synchronized(em) { em.process(buffer, 0, n) }
                noteEcho()
                onNeedsRedraw?.invoke()
                detectPromptIfNeeded()
                scheduleUpdateSuggestions()
                val wanted = synchronized(em) { em.mouseReporting }
                if (_mouseWanted.value != wanted) _mouseWanted.value = wanted
                noteHopOutput()
            }

            // Cancelled by background(): the session stays alive and is not ours to end.
            if (!isActive) return@launch
            finishSession(transport, end)
        }
    }

    /**
     * Starts `mosh-server` over the SSH session and hands back the transport that rides it, or
     * asks the person what to do when it cannot be started at all.
     *
     * The SSH session is left open whatever happens — it carries SFTP, port forwarding, the agent
     * and the shell history — so "carry on over SSH" is simply the transport we would have made
     * anyway, with nothing to redial.
     *
     * The size is sent before the handshake, so that the server's very first frame is already the
     * right shape; the caller resizes again, which costs one more action in the same first
     * datagram and keeps the two paths identical from there on.
     *
     * @return the transport to use, or null when the answer was to leave.
     */
    private suspend fun moshOrAnswerFor(
        session: ShellSession,
        host: HostEntity,
        em: TerminalEmulator,
    ): TerminalTransport? {
        // Held so that it can be closed again if this never gets as far as handing it over. Its
        // loop is already running by then, and nothing else knows about it: a screen left during
        // the handshake would otherwise leave a pump answering a server for ever.
        var unowned: MoshTerminalTransport? = null
        // One setting, read here, used twice: the server is told the figure and the client is
        // given five minutes less of it. See MoshPatience for why that order and not the reverse.
        val patience = prefs.moshSessionMinutes.first()
        val failure = try {
            val handover = session.startMoshServer(
                networkTimeoutSeconds = MoshPatience.serverSeconds(patience),
                command = MoshBootstrap.serverCommand(host.moshCommand) ?: "mosh-server",
                ports = host.moshPorts,
            )
            // The sink of last resort takes the emulator and nothing else — in particular not
            // this ViewModel, which a tab switch throws away while the session carries on.
            // The screen's recent pasts, so that a frame the far end computed against a state we
            // have already passed can be used instead of costing a round trip. Every call into it
            // happens on the one thread that applies host bytes, under the emulator's own lock.
            val history = TerminalScreenHistory(em)
            val made = MoshTerminalTransport(
                handover,
                silenceLimitMs = MoshPatience.clientMillis(patience),
                past = object : ScreenPast {
                    override val depth get() = history.depth
                    override fun keep(state: Long) = synchronized(em) { history.keep(state) }
                    override fun restore(state: Long) = synchronized(em) { history.restore(state) }
                    override fun forget() = synchronized(em) { history.forget() }
                    override fun ignoreRepaint(lines: Int) =
                        synchronized(em) { history.ignoreRepaint(lines) }
                    override fun paintingFor(rows: Int) =
                        synchronized(em) { history.paintingFor(rows) }
                },
            ) { buffer, n ->
                synchronized(em) { em.process(buffer, 0, n) }
            }
            unowned = made
            synchronized(em) { made.resize(em.buffer.columns, em.buffer.rows) }
            made.start()
            if (made.awaitFirstContact()) {
                unowned = null
                return made
            }
            // Nothing came back. There is no error from the far end for a path that will not
            // carry UDP — it looks exactly like a server that has not spoken yet — so silence is
            // the whole diagnosis, and the server is told to go away again.
            val where = made.peerDescription
            made.close()
            unowned = null
            // Which port and, above all, which address family: a rule written for IPv4 does
            // nothing for a session SSH made over IPv6, and that is the mistake this failure looks
            // exactly like. Without it the dialog can only say "something is blocking UDP".
            MoshUnavailable(MoshUnavailable.Reason.NoUdpAnswer, where)
        } catch (e: CancellationException) {
            // Before the general catch, which would otherwise turn a screen being left into a
            // dialog nobody is there to answer.
            throw e
        } catch (e: MoshUnavailable) {
            e
        } catch (e: Exception) {
            // The exec channel itself went wrong. Same question, with whatever is known.
            MoshUnavailable(MoshUnavailable.Reason.NoConnectLine, e.message)
        } finally {
            unowned?.let { runCatching { it.close() } }
        }
        withContext(Dispatchers.Main.immediate) {
            _state.value = ConnectionState.MoshFailed(failure.reason, failure.detail)
        }
        if (!moshFailureResult.first()) return null
        withContext(Dispatchers.Main.immediate) { _state.value = ConnectionState.Connecting }
        return SshTerminalTransport(session)
    }

    /**
     * In a debug build, one line in the log every few seconds about how the mosh session is going.
     *
     * The lab can measure a keystroke against a real server from a desktop; it cannot tell us what
     * the same session costs on somebody's tablet, and the first field report was "half a second a
     * character" where the lab said seventeen milliseconds. This is how that gap gets a number
     * instead of a theory: `adb logcat -s SshBorgMosh`. Nothing in release builds, and nothing in
     * the line that is anybody's business but the session's own health.
     */
    private fun watchMoshInDebug(transport: MoshTerminalTransport) {
        if (!BuildConfig.DEBUG) return
        viewModelScope.launch {
            while (true) {
                delay(DIAGNOSTIC_INTERVAL_MS)
                if (!transport.isConnected) return@launch
                android.util.Log.i(TAG_MOSH, transport.diagnosticLine())
            }
        }
    }

    /**
     * What this connection settled on — the key exchange, the host key's algorithm, the ciphers.
     *
     * Read from the session on demand rather than mirrored into a flow: it is decided once, during
     * the handshake, and cannot change while the session lives. Taken from the [SessionManager]
     * and not from this ViewModel's own field so that it is still there after a tab switch, which
     * builds a new ViewModel over the same session.
     */
    fun negotiated(): Negotiated? = sessionId?.let { sessionManager.get(it)?.shellSession?.negotiated }

    /**
     * Whether this terminal is being driven over mosh rather than straight over the SSH channel.
     *
     * The fact it reads is [TerminalTransport.screenIsSynchronised] — the screen arriving from the
     * far end rather than being streamed to us — which only the mosh transport does. Here for the
     * connection panel, which says whose handshake the mosh key travelled through.
     */
    val moshInUse: Boolean get() = transport?.screenIsSynchronised == true

    /** Takes the session out of [SessionManager] and tells the screen why it ended. */
    private fun finishSession(transport: TerminalTransport, end: TerminalTransport.End) {
        val id = sessionId ?: return
        // Read before the session is taken out of the manager below, not after: the Lost branch
        // wants it and by then there would be nothing left to ask.
        val negotiated = negotiated()
        when (ReaderEnding.of(sessionManager.get(id), transport)) {
            ReaderEnding.NotOurs -> return
            // Closed from outside: the notification's "Disconnect all" is the one thing that does
            // it while a reader is still on the session. It is already out of the SessionManager,
            // so there is nothing to remove and nothing went wrong — the screen just has to stop
            // showing a terminal that no longer exists. See [ReaderEnding].
            ReaderEnding.ClosedFromOutside -> {
                _navBack.tryEmit(Unit)
                return
            }
            ReaderEnding.Ours -> Unit
        }
        sessionManager.remove(id)
        if (sessionManager.sessions.value.isEmpty()) {
            SshForegroundService.stop(getApplication())
        }
        when (end) {
            // A jump that ended before anybody could have logged out did not end, it failed. The
            // `; exit` on the typed line closes the bastion's shell behind ssh, so what ssh had to
            // say would otherwise leave with the screen and the person would be back at the host
            // list with no reason given. Only a session that typed such a line can answer true
            // here, so nothing else is affected: see [BastionHop.failedRatherThanLoggedOut].
            is TerminalTransport.End.CleanExit -> if (
                BastionHop.failedRatherThanLoggedOut(hopTypedAt, android.os.SystemClock.elapsedRealtime())
            ) {
                _state.value = ConnectionState.Disconnected(
                    summary = getApplication<Application>().getString(R.string.terminal_jump_ended_at_once),
                    detail  = screenTail(),
                )
            } else {
                _navBack.tryEmit(Unit)
            }
            // The detail is what gets pasted into an issue, so the handshake goes in it: twice now
            // a report has turned on which key exchange or cipher was in use, and by then the
            // session it describes is gone and nobody can ask it any more.
            is TerminalTransport.End.Lost -> _state.value = ConnectionState.Disconnected(
                summary = end.summary
                    ?: getApplication<Application>().getString(R.string.terminal_connection_lost),
                detail = listOfNotNull(end.detail, negotiated?.oneLine()).joinToString("\n\n")
                    .takeIf { it.isNotBlank() },
            )
        }
    }

    /**
     * The last thing the screen had to say, for the copyable half of a disconnection report.
     *
     * The visible rows and not the scrollback. What ssh printed is the final line or two of them,
     * and above the screen there may be nothing to find at all: over mosh a line reaches the
     * history only when the far end expresses the change as scrolling, which a failure that prints
     * two lines and exits never gets the chance to do.
     *
     * Blank rows at the bottom go — the far end paints a whole screen whether or not it has
     * anything to put in it — and what is left is capped, because this is something somebody
     * pastes into an issue rather than the screen it was read off. Null when there is nothing,
     * which is the overlay showing no details at all instead of an empty block.
     */
    private fun screenTail(lines: Int = TAIL_LINES): String? {
        val em = _emulator.value
        val rows = synchronized(em) { (0 until em.buffer.rows).map { em.buffer.getRowText(it) } }
        return rows.dropLastWhile { it.isBlank() }
            .takeLast(lines)
            .joinToString("\n")
            .trim()
            .takeIf { it.isNotEmpty() }
    }

    /**
     * When the oldest keystroke still waiting for an answer was typed, or 0.
     *
     * Debug builds only, and the reason it exists is that a field report of "half a second a
     * character" and a lab measurement of seventeen milliseconds cannot both be acted on. It is
     * measured for *either* transport on purpose: the useful comparison is the same device, the
     * same network and the same finger, over SSH and over mosh.
     */
    @Volatile
    private var typedAt = 0L

    private fun noteKeystroke() {
        if (BuildConfig.DEBUG && typedAt == 0L) typedAt = System.currentTimeMillis()
    }

    private fun noteEcho() {
        if (!BuildConfig.DEBUG) return
        val typed = typedAt
        if (typed == 0L) return
        typedAt = 0L
        android.util.Log.i(
            // Not the mosh tag: this one is measured for either transport, which is the whole
            // point of it — the comparison is the same device, network and finger.
            TAG_TERMINAL,
            "echo=${System.currentTimeMillis() - typed}ms" +
                if (transport?.screenIsSynchronised == true) " mosh" else " ssh",
        )
    }

    fun sendInput(data: ByteArray) {
        noteKeystroke()
        // Enter (\r or \n) and Ctrl+C immediately clear suggestions — the line is gone.
        if (data.size == 1 && (data[0] == 0x0D.toByte() || data[0] == 0x0A.toByte() || data[0] == 0x03.toByte())) {
            _suggestions.value = emptyList()
        }
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { transport?.write(data) }
        }
    }

    /** Returns the correct escape sequence for a cursor key, respecting DECCKM mode. */
    fun cursorKeyBytes(code: Char): ByteArray {
        val appMode = _emulator.value.applicationCursorKeys
        return if (appMode) "\u001bO$code".toByteArray() else "\u001b[$code".toByteArray()
    }

    fun resize(cols: Int, rows: Int) {
        val em = _emulator.value
        synchronized(em) { em.resize(cols, rows) }
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { transport?.resize(cols, rows) }
        }
    }

    /**
     * Takes the clipboard away from this session's host, which is what the message's action does.
     *
     * Written to the host row rather than held for this session, because that is where the
     * decision belongs: it shows in the host editor afterwards, and it holds for the next session
     * too. Somebody who is surprised by their clipboard changing wants it to stop, not to stop
     * until they come back.
     */
    fun refuseClipboardFromHost() {
        val id = sessionId?.let { sessionManager.get(it) }?.hostId ?: return
        viewModelScope.launch(Dispatchers.IO) {
            hostDao.getById(id)?.let { hostDao.upsert(it.copy(clipboardWrite = false)) }
        }
    }

    fun carryOnOverSsh() { moshFailureResult.tryEmit(true) }
    fun leaveAfterMoshFailed() { moshFailureResult.tryEmit(false) }

    fun acceptHostKey() { hostKeyResult.tryEmit(true) }
    fun rejectHostKey() { hostKeyResult.tryEmit(false) }
    fun submitPassword(password: String) { passwordResult.tryEmit(password) }

    /** Stops the reading loop but keeps the session alive in [SessionManager]. */
    fun background() {
        readerJob?.cancel()
        readerJob = null
        contactJob?.cancel()
        contactJob = null
        onNeedsRedraw = null
    }

    /** Fully disconnects and removes the session from [SessionManager]. */
    fun disconnect() {
        val id = sessionId ?: return
        connectJob?.cancel()
        readerJob?.cancel()
        shellSession = null
        transport = null
        sessionManager.remove(id)
        _state.value = ConnectionState.Disconnected()
        if (sessionManager.sessions.value.isEmpty()) {
            SshForegroundService.stop(getApplication())
        }
    }

    // ── History suggestions helpers ───────────────────────────────────────────

    /**
     * Reads the shell history file over an SFTP channel on the terminal's own connection.
     * Tries ~/.bash_history, ~/.zsh_history, and fish history in order.
     * Silently does nothing if the channel or file read fails.
     *
     * It used to open a second SSH connection for this: a whole extra handshake and login
     * (twice through a jump host, a second OTP prompt for keyboard-interactive users), and one
     * that accepted whatever host key it was shown.
     */
    private fun loadCommandHistory(shell: ShellSession) {
        viewModelScope.launch(Dispatchers.IO) {
            val sftp = runCatching { shell.openSftpChannel() }.getOrNull() ?: return@launch
            try {
                val home = runCatching { sftp.home }.getOrNull() ?: return@launch
                val candidates = listOf(
                    "$home/.bash_history",
                    "$home/.zsh_history",
                    "$home/.local/share/fish/fish_history",
                )
                for (path in candidates) {
                    val content = runCatching {
                        val out = ByteArrayOutputStream()
                        sftp.get(path, out)
                        out.toString(Charsets.UTF_8.name())
                    }.getOrNull() ?: continue
                    val commands = parseHistory(path, content)
                    if (commands.isNotEmpty()) {
                        val cmds = commands
                            .reversed()
                            .filter { it.length > 1 }
                            .distinct()
                            .take(100_000)
                        _commandHistory.value = cmds
                        // Cache on the session so a tab switch (new ViewModel) keeps it.
                        sessionId?.let { id -> sessionManager.update(id) { it.copy(commandHistory = cmds) } }
                        break
                    }
                }
            } finally {
                runCatching { sftp.disconnect() }
            }
        }
    }

    private fun parseHistory(path: String, content: String): List<String> {
        val lines = content.lines()
        return when {
            path.endsWith("fish_history") ->
                // fish format: "- cmd: git status\n  when: 12345"
                lines.filter { it.startsWith("- cmd: ") }
                     .map { it.removePrefix("- cmd: ").trim() }
            path.endsWith("zsh_history") ->
                // Extended format: ": 1234567890:0;command" — or plain one-per-line
                lines.map { line ->
                    Regex("""^: \d+:\d+;(.*)$""").matchEntire(line)?.groupValues?.get(1) ?: line
                }.filter { it.isNotBlank() }
            else ->
                // bash_history: one command per line; timestamp lines start with '#'
                lines.filter { it.isNotBlank() && !it.startsWith('#') }
        }
    }

    /**
     * Schedules a prompt detection after a short debounce.
     * Runs only until the prompt is detected for the first time.
     */
    private fun detectPromptIfNeeded() {
        if (promptDetected) return
        promptDetectJob?.cancel()
        promptDetectJob = viewModelScope.launch {
            delay(300)
            val em = _emulator.value
            val lineText = synchronized(em) {
                em.buffer.getRowText(em.buffer.cursorRow).trimEnd()
            }
            if (lineText.isEmpty()) return@launch
            // Match everything up to and including a prompt marker ($, #, %, ❯, >) followed by a space
            val m = Regex("""^(.*?[\$#%❯>])\s""").find(lineText) ?: return@launch
            promptPrefix = m.groupValues[1] + " "
            promptDetected = true
            // Cache on the session so a tab switch (new ViewModel) keeps it.
            sessionId?.let { id -> sessionManager.update(id) { it.copy(promptPrefix = promptPrefix) } }
            // What a bastion's shell was being waited on for.
            typePendingHopCommand()
        }
    }

    /**
     * Types [command] into the session once its login has settled.
     *
     * Settled means the output has stopped, not that a prompt has been recognised. Recognising
     * one is a heuristic over somebody else's PS1 — and ours does not even fire at a bare prompt,
     * because it wants whitespace after the `$` and the row arrives with its trailing spaces
     * already gone, so it latches on the first thing typed instead. Waiting for silence needs to
     * know nothing about the shell: a login that has had nothing to say for
     * [HOP_COMMAND_QUIET_MS] is ready to be typed into, whatever its prompt looks like.
     *
     * Three things can trigger it, and the first one wins: the silence, a prompt if the detector
     * does happen to latch one, and [HOP_COMMAND_GRACE_MS] for a login that never stops printing.
     * Typing blind costs little anyway — authentication is long over, so the only thing listening
     * is a shell, and a shell keeps a line that arrives while it is still greeting. The one thing
     * that must not happen is typing it twice, which is why the line is taken rather than read.
     */
    private fun armHopCommand(command: String) {
        pendingHopCommand = command
        sessionId?.let { id -> sessionManager.update(id) { it.copy(pendingHopCommand = command) } }
        if (promptDetected) {
            typePendingHopCommand()
            return
        }
        hopDeadlineJob?.cancel()
        hopDeadlineJob = viewModelScope.launch {
            delay(HOP_COMMAND_GRACE_MS)
            typePendingHopCommand()
        }
        // Nothing may ever arrive — a session restored onto a shell that has already finished
        // saying everything it had to say — so the silence is counted from here too and not only
        // from the last chunk.
        noteHopOutput()
    }

    /**
     * The login has just printed something, so the silence starts again from now.
     *
     * Cheap on purpose: it runs on the path that applies host bytes, and does nothing at all
     * once the line has been typed.
     */
    private fun noteHopOutput() {
        if (pendingHopCommand == null) return
        hopQuietJob?.cancel()
        hopQuietJob = viewModelScope.launch {
            delay(HOP_COMMAND_QUIET_MS)
            typePendingHopCommand()
        }
    }

    /**
     * Types the pending line, once. Later calls find nothing left to do.
     *
     * Written straight to the transport rather than through [sendInput]: this is not a keystroke,
     * and counting it as one would put a line nobody typed into the echo measurement and clear a
     * suggestion list the person may be looking at.
     */
    private fun typePendingHopCommand() {
        val command = pendingHopCommand ?: return
        pendingHopCommand = null
        sessionId?.let { id -> sessionManager.update(id) { it.copy(pendingHopCommand = null) } }
        hopQuietJob?.cancel()
        hopDeadlineJob?.cancel()
        viewModelScope.launch(Dispatchers.IO) {
            // Before the write and not after it: what is being timed is how long the far end took
            // to come back, and a write that blocks is part of that and not of the timing.
            hopTypedAt = android.os.SystemClock.elapsedRealtime()
            runCatching { transport?.write((command + "\n").toByteArray()) }
        }
    }

    /**
     * Returns the portion of the current terminal line that the user is typing,
     * with the shell prompt stripped. Used for suggestion filtering.
     */
    fun getCurrentInputForCompletion(): String {
        if (!promptDetected || promptPrefix.isEmpty()) return ""
        val em = _emulator.value
        val lineText = synchronized(em) {
            em.buffer.getRowText(em.buffer.cursorRow, em.buffer.cursorCol)
        }
        if (lineText.startsWith(promptPrefix)) return lineText.removePrefix(promptPrefix)
        // Prompt changed (e.g. after cd) — heuristic: text after last prompt marker
        // Return "" rather than the raw line to avoid false positives
        val m = Regex("""[\$#%❯>]\s(.*)$""").find(lineText)
        return m?.groupValues?.get(1) ?: ""
    }

    /** Debounced update of the suggestions list based on current terminal input. */
    private fun scheduleUpdateSuggestions() {
        if (!promptDetected) return
        suggestionsUpdateJob?.cancel()
        suggestionsUpdateJob = viewModelScope.launch {
            delay(80)
            val history = _commandHistory.value
            if (history.isEmpty()) return@launch
            val input = getCurrentInputForCompletion()
            _suggestions.value = if (input.length < 2) emptyList()
            else history.filter { it.startsWith(input) && it != input }.take(8)
        }
    }

    override fun onCleared() {
        super.onCleared()
        // Stop reading loop — session stays alive in background
        background()
        // If the connection never completed, clean up the dangling session
        val id = sessionId ?: return
        if (sessionManager.get(id)?.status == SessionManager.Status.Connecting) {
            // A connection still being set up has nobody to hand over to. The SSH session only
            // reaches the SessionManager once the transport has been chosen, so until then it is
            // closed here or not at all — which matters for the window in which the mosh failure
            // dialog is waiting for an answer and the login underneath is already live.
            runCatching { shellSession?.disconnect() }
            sessionManager.remove(id)
            if (sessionManager.sessions.value.isEmpty()) {
                SshForegroundService.stop(getApplication())
            }
        }
    }

    private companion object {
        /**
         * How long a bastion's login has to say nothing before the ssh line is typed into it.
         *
         * Short, because this is the normal path and it is what the wait feels like: a login
         * prints its greeting in one burst, and a fifth of a second of silence after it is
         * already a shell waiting for input. Long enough not to fire between two chunks of a
         * greeting that arrives in pieces.
         */
        const val HOP_COMMAND_QUIET_MS = 200L

        /**
         * The outer limit, for a login that never goes quiet — a greeting that animates, a motd
         * that tails a log. Generous on purpose: the cost of being early is nil, while the cost
         * of never typing it is a session sitting on the wrong machine.
         */
        const val HOP_COMMAND_GRACE_MS = 5_000L

        /**
         * How many of the screen's last lines go into a disconnection report. Enough for what ssh
         * prints when it gives up, which is one line and sometimes a second saying where to look.
         */
        const val TAIL_LINES = 12

        /** How often a debug build says in the log how the mosh session is going. */
        const val DIAGNOSTIC_INTERVAL_MS = 2_000L

        /**
         * Logcat tags, in the shape the app already uses for `SshDiagnostics`: one for how a mosh
         * session is going, one for what a keystroke costs over whichever transport is carrying
         * it. `adb logcat -s SshBorgMosh` or `-s SshBorgTerminal`, debug builds only.
         */
        const val TAG_MOSH = "SshBorgMosh"
        const val TAG_TERMINAL = "SshBorgTerminal"
    }
}
