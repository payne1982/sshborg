package com.sshborg.ui.sftp

import android.app.Application
import android.content.ContentUris
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import com.sshborg.BuildConfig
import com.sshborg.R
import androidx.lifecycle.viewModelScope
import com.sshborg.SshBorgApp
import com.sshborg.data.db.HostEntity
import com.sshborg.data.KeystoreManager
import com.sshborg.data.ssh.*
import android.webkit.MimeTypeMap
import com.sshborg.service.BackgroundTransfer
import com.sshborg.service.DownloadIntents
import com.sshborg.service.FileFailure
import com.sshborg.service.SessionManager
import com.sshborg.service.SshForegroundService
import com.sshborg.service.TransferTask
import com.sshborg.ui.editor.EDITOR_MAX_BYTES
import com.sshborg.ui.editor.EditorState
import com.sshborg.ui.editor.TextFile
import com.sshborg.ui.common.ErrorReport
import com.sshborg.ui.common.ErrorReportDialog
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

private const val PROGRESS_STEP = 64L * 1024

class SftpViewModel(app: Application) : AndroidViewModel(app) {

    sealed interface State {
        object Connecting : State
        object Preparing : State
        /** @param changed the host had a key pinned and this is not it. */
        data class HostKeyPrompt(val hostname: String, val fingerprint: String, val changed: Boolean) : State
        /** @param banner what the server said before letting anyone in, if it said anything. */
        data class PasswordPrompt(
            val hostname: String,
            val wrongPassword: Boolean = false,
            val banner: String? = null,
        ) : State
        data class Listing(val path: String, val entries: List<SftpEntry>, val nonce: Long = 0L) : State
        data class Downloading(val filename: String, val location: String, val bytesReceived: Long, val fileIndex: Int = 1, val totalFiles: Int = 1, val startedAt: Long = 0L) : State
        data class Downloaded(
            val filename: String,
            val location: String,
            val totalFiles: Int = 1,
            val skippedFiles: Int = 0,
            val startedAt: Long = 0L,
            val completedAt: Long = 0L,
            /** The skipped files' report, reopenable from the completion screen. */
            val report: ErrorReport? = null,
        ) : State
        data class Deleting(val name: String, val index: Int = 1, val total: Int = 1) : State
        data class Uploading(val filename: String, val bytesSent: Long, val fileIndex: Int = 1, val totalFiles: Int = 1) : State
        data class Error(val message: String, val detail: String? = null) : State
        object Disconnected : State
    }

    /**
     * Subfolder inside Downloads used for all downloads.
     * Debug builds get their own folder so they never conflict with the release app,
     * since Android scoped storage prevents cross-package file visibility/deletion.
     */
    val downloadFolder =
        "${Environment.DIRECTORY_DOWNLOADS}/SSHBorg${if (BuildConfig.DEBUG) "-debug" else ""}/"

    private val sshBorgApp      = app as SshBorgApp
    private val sessionManager  = sshBorgApp.sessionManager
    private val transferManager = sshBorgApp.transferManager
    private val hostDao         = sshBorgApp.db.hostDao()
    private val keyDao          = sshBorgApp.db.sshKeyDao()

    private var sessionId: String? = null

    private val _state = MutableStateFlow<State>(State.Connecting)
    val state: StateFlow<State> = _state

    /** Short notices (not errors) shown as a snackbar. */
    private val _opError = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val opError: SharedFlow<String> = _opError

    /**
     * Emitted when this browser's session was closed from outside it, which means **Disconnect
     * all** in the notification: the screen then leaves, because what it is showing is a listing
     * of a server nothing is connected to any more.
     *
     * The browser cannot notice this by itself. It holds a directory it has already fetched and
     * asks nothing until the person touches something, so without this the files stayed on the
     * screen and the first tap answered with an error about a closed stream.
     */
    private val _navBack = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val navBack: SharedFlow<Unit> = _navBack

    private var externalCloseJob: Job? = null

    /** The failure report on screen, if any; it stays until [dismissReport]. */
    private val _report = MutableStateFlow<ErrorReport?>(null)
    val report: StateFlow<ErrorReport?> = _report

    fun dismissReport() { _report.value = null }

    /** The file open in the editor, if any. See [openEditor]. */
    private val _editor = MutableStateFlow<EditorState?>(null)
    val editor: StateFlow<EditorState?> = _editor

    /**
     * The open file's bytes, kept as they arrived so another charset can be tried against them
     * without going back to the server — and so saving always starts from the original.
     */
    @Volatile private var editorBytes: ByteArray? = null
    @Volatile private var editorBytesPath: String? = null

    private fun hold(path: String, bytes: ByteArray) {
        editorBytes = bytes
        editorBytesPath = path
    }

    private fun heldBytes(path: String): ByteArray? =
        editorBytes?.takeIf { editorBytesPath == path }

    /**
     * Opens [remotePath]: reads it whole, then decides what to do with it.
     *
     * Reading first and asking afterwards, rather than the other way round, because both
     * answers need the bytes anyway — the editor and the hex editor — and because it is the
     * only way to know what the file *is* without stopping a transfer halfway, which is how a
     * channel ends up out of step with the server. The one question asked before reading is
     * the one the size alone can answer: too big to hold.
     */
    fun openEditor(
        remotePath: String,
        /** Set by "open as text anyway" on the not-text dialog. */
        asText: Boolean = false,
    ) {
        val session = sftpSession ?: return
        _editor.value = EditorState.Loading(remotePath)
        viewModelScope.launch(Dispatchers.IO) {
            val size = runCatching { session.sizeOf(remotePath) }.getOrNull()
            if (size != null && size > EDITOR_MAX_BYTES) {
                _editor.value = EditorState.Unsupported(remotePath, EditorState.Reason.TOO_LARGE, size)
                return@launch
            }
            _editor.value = EditorState.Loading(remotePath, size ?: 0L)
            val bytes = read(session, remotePath, size) ?: return@launch
            // The user may have walked away from the wait; the file they left is not reopened.
            if (!stillLoading(remotePath)) return@launch
            hold(remotePath, bytes)
            decide(remotePath, bytes, asText)
        }
    }

    private fun stillLoading(remotePath: String) =
        (_editor.value as? EditorState.Loading)?.path == remotePath

    /**
     * Reads the whole file, keeping [editor] posted on how far it has got, or leaves the right
     * failure there and returns null. Progress is only pushed every so often: a state flow
     * updated per packet would repaint the screen far more than a moving number needs.
     */
    private suspend fun read(session: SftpSession, remotePath: String, size: Long?): ByteArray? {
        var announced = 0L
        return try {
            session.readFile(remotePath, EDITOR_MAX_BYTES) { received ->
                if (received - announced >= PROGRESS_STEP) {
                    announced = received
                    _editor.update { at ->
                        (at as? EditorState.Loading)?.takeIf { it.path == remotePath }
                            ?.copy(received = received) ?: at
                    }
                }
            }
        } catch (e: FileTooLargeException) {
            _editor.value = EditorState.Unsupported(remotePath, EditorState.Reason.TOO_LARGE, e.size)
            null
        } catch (e: Exception) {
            editorFailed(remotePath, e)
            null
        }
    }

    /**
     * What to do with the bytes now they are here. There is nothing left to ask about size:
     * anything small enough to hold is small enough to edit.
     */
    private fun decide(remotePath: String, bytes: ByteArray, asText: Boolean) {
        val decoded = TextFile.decode(bytes, allowBinary = asText)
        _editor.value = decoded?.let { EditorState.Ready(remotePath, it) }
            ?: EditorState.Unsupported(remotePath, EditorState.Reason.BINARY, bytes.size.toLong())
        if (decoded != null) findCharsets(remotePath, bytes)
    }

    /** Picks up "open as text anyway" on the file already in hand — see [decide]. */
    fun continueAsText() {
        val path = _editor.value?.path ?: return
        val bytes = heldBytes(path) ?: run { openEditor(path, asText = true); return }
        decide(path, bytes, asText = true)
    }

    /**
     * Reads the open file again as [charset] — the bytes are already here, so this only changes
     * how they are read. The caller has already dealt with any unsaved text; a charset that
     * cannot hold these bytes is not offered in the first place, so failing here is a bug.
     *
     * On a background thread because decoding megabytes is not something to do while the
     * screen waits for a tap to finish.
     */
    fun setEditorCharset(charset: java.nio.charset.Charset) {
        val open = _editor.value as? EditorState.Ready ?: return
        val bytes = editorBytes ?: return
        viewModelScope.launch(Dispatchers.IO) {
            val decoded = TextFile.decodeWith(bytes, charset, open.decoded.bom) ?: return@launch
            _editor.update { at ->
                (at as? EditorState.Ready)?.takeIf { it.path == open.path }
                    ?.copy(decoded = decoded, savedAt = 0L) ?: at
            }
        }
    }

    /**
     * Opens [remotePath] in the hex editor. It reaches as far as the read-only view does: the
     * rows are drawn by us, so nothing here costs what a text field costs.
     */
    fun openHex(remotePath: String) {
        heldBytes(remotePath)?.let {
            _editor.value = EditorState.Hex(remotePath, it.size)
            return
        }
        val session = sftpSession ?: return
        _editor.value = EditorState.Loading(remotePath)
        viewModelScope.launch(Dispatchers.IO) {
            val size = runCatching { session.sizeOf(remotePath) }.getOrNull()
            _editor.value = EditorState.Loading(remotePath, size ?: 0L)
            val bytes = read(session, remotePath, size) ?: return@launch
            if (!stillLoading(remotePath)) return@launch
            hold(remotePath, bytes)
            _editor.value = EditorState.Hex(remotePath, bytes.size)
        }
    }

    /** The bytes the hex editor starts from; null once the editor is closed. */
    fun hexBytes(): ByteArray? = editorBytes

    /** Writes [bytes] back. The length never changes, so this replaces the file as it stands. */
    fun saveHex(bytes: ByteArray) {
        val open = _editor.value as? EditorState.Hex ?: return
        val session = sftpSession ?: return
        if (open.saving) return
        _editor.value = open.copy(saving = true, problem = null)
        viewModelScope.launch(Dispatchers.IO) {
            try {
                session.writeFile(open.path, bytes)
            } catch (e: Exception) {
                if (sftpSession?.isConnected != true) {
                    editorFailed(open.path, e)
                } else {
                    _editor.value = open.copy(saving = false, problem = FileFailure.of(open.name, e))
                }
                return@launch
            }
            hold(open.path, bytes)
            _editor.value = open.copy(saving = false, savedAt = System.currentTimeMillis())
            refreshListing()
        }
    }

    /**
     * The charsets the open file can be read as, worked out once in the background while the
     * user is already reading the file.
     *
     * Every candidate is decoded and re-encoded whole to prove the round trip, so on a file of
     * megabytes this is seconds of work — done when the picker is tapped, it was a frozen
     * screen; done here, it is ready before anyone looks for it.
     */
    private val _editorCharsets = MutableStateFlow<List<java.nio.charset.Charset>>(emptyList())
    val editorCharsets: StateFlow<List<java.nio.charset.Charset>> = _editorCharsets

    private fun findCharsets(remotePath: String, bytes: ByteArray) {
        _editorCharsets.value = emptyList()
        viewModelScope.launch(Dispatchers.Default) {
            val found = TextFile.readableAs(bytes)
            if (_editor.value?.path == remotePath) _editorCharsets.value = found
        }
    }

    fun dismissEditorProblem() {
        _editor.update {
            when (it) {
                is EditorState.Ready -> it.copy(problem = null)
                is EditorState.Hex -> it.copy(problem = null)
                else -> it
            }
        }
    }

    /** Writes [text] back to the open file, keeping its encoding, line endings and mode. */
    fun saveEditor(text: String) {
        val open = _editor.value as? EditorState.Ready ?: return
        val session = sftpSession ?: return
        if (open.saving) return
        val bytes = TextFile.encode(text, open.decoded)
        if (bytes == null) {
            _editor.value = open.copy(problem = FileFailure(
                name    = "",
                message = str(R.string.editor_cannot_encode, open.decoded.charset.name()),
                detail  = "",
            ))
            return
        }
        _editor.value = open.copy(saving = true, problem = null)
        viewModelScope.launch(Dispatchers.IO) {
            try {
                session.writeFile(open.path, bytes)
            } catch (e: Exception) {
                // A failed save must never cost the user their text, so the editor stays open
                // with the problem on top of it — unless the connection itself is gone.
                if (sftpSession?.isConnected != true) {
                    editorFailed(open.path, e)
                } else {
                    _editor.value = open.copy(saving = false, problem = FileFailure.of(open.name, e))
                }
                return@launch
            }
            // The text just written is the new baseline: the file on the server now matches it.
            hold(open.path, bytes)
            _editor.value = open.copy(
                decoded = open.decoded.copy(text = text),
                saving = false,
                savedAt = System.currentTimeMillis(),
            )
            refreshListing()
        }
    }

    /**
     * Reports a failed read or write. A dead connection goes through [report], which takes the
     * screen to the connection-lost error; anything else stays inside the editor, so the user
     * keeps the text they were working on and can try again.
     */
    private fun editorFailed(remotePath: String, e: Exception) {
        val failure = FileFailure.of(remotePath.substringAfterLast('/'), e)
        if (sftpSession?.isConnected != true) {
            _editor.value = null
            report(ErrorReport(str(R.string.editor_failed), listOf(failure)), refresh = false)
        } else {
            _editor.value = EditorState.Failed(remotePath, failure)
        }
    }

    fun closeEditor() {
        _editor.value = null
        _editorCharsets.value = emptyList()
        editorBytes = null
        editorBytesPath = null
    }

    /** The last listing shown, to go back to when an operation fails without losing the connection. */
    @Volatile private var lastListing: State.Listing? = null

    init {
        viewModelScope.launch { _state.collect { if (it is State.Listing) lastListing = it } }
    }

    fun showReport(r: ErrorReport) { _report.value = r }

    /** Reopens the errors of a finished background transfer (a tap on its row). */
    fun showTransferReport(t: BackgroundTransfer) { _report.value = transferReport(t) }

    private fun transferReport(t: BackgroundTransfer) = ErrorReport(
        title = if (t.totalFiles == 1) str(R.string.error_download_failed)
                else str(R.string.sftp_report_downloaded_n_of_m, t.doneFiles, t.totalFiles),
        failures     = t.failures,
        notAttempted = t.notAttempted,
    )

    /**
     * Shows [r] — unless the connection is what failed. Then the listing can't come back, so the
     * screen goes to the connection-lost error carrying this report, which is the real cause:
     * refreshing first would only put its own "inputstream is closed" there instead.
     */
    private fun report(r: ErrorReport, refresh: Boolean) {
        if (sftpSession?.isConnected != true) {
            connectionLost(r.asText(getApplication()))
            return
        }
        // Never let a later failure (typically the refresh that follows) hide an earlier one:
        // the first report is the cause, anything after it is added below it.
        _report.update { shown -> shown?.let { it.copy(failures = it.failures + r.failures, notAttempted = it.notAttempted + r.notAttempted) } ?: r }
        if (refresh) refreshListing()
    }

    private fun connectionLost(detail: String?) {
        _state.value = State.Error(str(R.string.terminal_connection_lost), detail)
        sessionId?.let { id -> sessionManager.update(id) { s -> s.copy(status = SessionManager.Status.Error) } }
    }

    private fun str(id: Int, vararg args: Any): String = getApplication<Application>().getString(id, *args)

    /**
     * Whether dotfiles (names starting with ".") are shown. Persisted per-host on
     * [HostEntity.sftpShowHidden]; the toolbar toggle and the host editor both write that field, so
     * the choice is permanent for the host. Default is hidden. The screen filters on this flag, so
     * toggling is instant and never re-fetches the directory.
     */
    private val _showHidden = MutableStateFlow(false)
    val showHidden: StateFlow<Boolean> = _showHidden

    /**
     * App-wide preference: list folders before files. When off, entries are sorted
     * by name only. Applied at display time in the screen; never re-fetches.
     */
    val sortDirsFirst: StateFlow<Boolean> =
        sshBorgApp.appPreferences.sftpSortDirsFirst
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    /** Emitted when a file to be downloaded already exists in [downloadFolder]. */
    data class ConflictData(val entry: SftpEntry, val remotePath: String, val existing: DownloadRef, val localDir: String)
    private val _conflictEvent = MutableSharedFlow<ConflictData>(extraBufferCapacity = 1)
    val conflictEvent: SharedFlow<ConflictData> = _conflictEvent

    private var sftpSession: SftpSession? = null
    private val pathStack = mutableListOf<String>()

    // Guards directory navigation. A single SFTP channel is not thread-safe, so two
    // overlapping listDir() calls corrupt the stream ("pipe closed"). Taps arriving
    // while a navigation is in flight are dropped, not queued — matching what the user
    // expects (a fast double-tap on a folder or on ".." should not walk several levels).
    private val navigating = java.util.concurrent.atomic.AtomicBoolean(false)

    private val hostKeyResult  = MutableSharedFlow<Boolean>(extraBufferCapacity = 1)
    private val passwordResult = MutableSharedFlow<String>(extraBufferCapacity = 1)

    /** User's choice when a batch download finds existing files. */
    enum class BatchConflictDecision { OVERWRITE_ALL, SKIP_EXISTING, CANCEL }

    /** Emitted when a batch download finds that some files already exist locally. */
    data class BatchConflictData(val conflictCount: Int, val totalCount: Int)
    private val _batchConflictEvent = MutableSharedFlow<BatchConflictData>(extraBufferCapacity = 1)
    val batchConflictEvent: SharedFlow<BatchConflictData> = _batchConflictEvent
    private val batchConflictDecision = MutableSharedFlow<BatchConflictDecision>(extraBufferCapacity = 1)

    fun resolveBatchConflict(decision: BatchConflictDecision) { batchConflictDecision.tryEmit(decision) }

    /** Emitted when files about to be uploaded already exist in the remote folder. */
    sealed interface UploadConflict {
        data class Single(val name: String) : UploadConflict
        data class Batch(val conflictCount: Int, val totalCount: Int) : UploadConflict
    }
    enum class UploadDecision { OVERWRITE, KEEP_BOTH, SKIP_EXISTING, CANCEL }
    private val _uploadConflictEvent = MutableSharedFlow<UploadConflict>(extraBufferCapacity = 1)
    val uploadConflictEvent: SharedFlow<UploadConflict> = _uploadConflictEvent
    private val uploadDecision = MutableSharedFlow<UploadDecision>(extraBufferCapacity = 1)

    fun resolveUploadConflict(decision: UploadDecision) { uploadDecision.tryEmit(decision) }

    /** Emitted when a paste finds something already using a name in the destination. */
    sealed interface MoveConflict {
        data class Single(val name: String, val folder: Boolean) : MoveConflict
        data class Batch(val conflictCount: Int, val totalCount: Int, val folder: Boolean) : MoveConflict
    }
    /** No OVERWRITE for folders: see [paste]. */
    enum class MoveDecision { OVERWRITE, KEEP_BOTH, CANCEL }
    private val _moveConflictEvent = MutableSharedFlow<MoveConflict>(extraBufferCapacity = 1)
    val moveConflictEvent: SharedFlow<MoveConflict> = _moveConflictEvent
    private val moveDecision = MutableSharedFlow<MoveDecision>(extraBufferCapacity = 1)

    fun resolveMoveConflict(decision: MoveDecision) { moveDecision.tryEmit(decision) }

    /**
     * What became of the host's forwarding rules, for the screen to report once. The file
     * browser opens them too — a host's rules belong to the host, not to the terminal — so it
     * is also the screen that has to explain a rule that did not open. See [ForwardOutcome].
     */
    private val _forwards = MutableStateFlow<List<ForwardOutcome>>(emptyList())
    val forwards: StateFlow<List<ForwardOutcome>> = _forwards.asStateFlow()

    fun forwardsReported() { _forwards.value = emptyList() }

    private val _hostLabel = MutableStateFlow("")
    /**
     * The host this session is on, which is the screen's title now that the path has a bar of its
     * own. Taken from the session rather than the host row: it is what the tab was opened as.
     */
    val hostLabel: StateFlow<String> = _hostLabel.asStateFlow()

    private val _cut = MutableStateFlow<SessionManager.SftpCut?>(null)
    /** What is waiting to be pasted, or null. Mirrors the session's own copy. */
    val cut: StateFlow<SessionManager.SftpCut?> = _cut.asStateFlow()

    /** Job covering the Preparing phase of a batch download. */
    private var preparationJob: Job? = null
    /** ID of the transfer currently shown in the foreground (mirrored to [_state]). */
    private val _foregroundTransferId = MutableStateFlow<String?>(null)
    private var foregroundTransferId: String?
        get() = _foregroundTransferId.value
        set(value) { _foregroundTransferId.value = value }
    private var foregroundObserveJob: Job? = null

    // ── Session attach / connect ──────────────────────────────────────────────

    /**
     * Attaches to an existing SFTP session in [SessionManager].
     * If already connected, restores the last-known path.
     */
    fun attach(id: String) {
        sessionId = id
        externalCloseJob?.cancel()
        externalCloseJob = viewModelScope.launch {
            sessionManager.closedFromOutside.collect { closed -> if (closed == id) _navBack.tryEmit(Unit) }
        }
        _cut.value = sessionManager.get(id)?.sftpCut
        seedShowHidden()
        val session = sessionManager.get(id) ?: run {
            _state.value = State.Error(getApplication<Application>().getString(R.string.error_session_not_found)); return
        }

        _hostLabel.value = session.hostLabel

        if (session.sftpSession != null) {
            sftpSession = session.sftpSession
            val path = session.sftpCurrentPath
            pathStack.clear()
            _state.value = State.Listing(path, emptyList())
            navigateTo(path)
        }
        // else: new session, connect() will be called next
    }

    /** Starts the SFTP connection for a newly created session. */
    /** Seeds [showHidden] from the current session's host row (called on attach). */
    private fun seedShowHidden() {
        val hostId = sessionId?.let { sessionManager.get(it)?.hostId } ?: return
        viewModelScope.launch { _showHidden.value = hostDao.getById(hostId)?.sftpShowHidden ?: false }
    }

    /** Flips dotfile visibility and persists it on the host, so the choice sticks for this host. */
    fun toggleHidden() {
        val hostId = sessionId?.let { sessionManager.get(it)?.hostId }
        val newValue = !_showHidden.value
        _showHidden.value = newValue
        if (hostId != null) viewModelScope.launch {
            hostDao.getById(hostId)?.let { hostDao.upsert(it.copy(sftpShowHidden = newValue)) }
        }
    }

    fun connect() {
        val id     = sessionId ?: return
        val hostId = sessionManager.get(id)?.hostId ?: return

        viewModelScope.launch(Dispatchers.IO) {
            val host = hostDao.getById(hostId) ?: run {
                _state.value = State.Error(getApplication<Application>().getString(R.string.error_host_not_found)); return@launch
            }
            _showHidden.value = host.sftpShowHidden
            var auth: SshAuth = buildAuth(host)
            // Same three as in the terminal, and for the same reasons: the prompt is raised
            // from inside the connect now, so closing it, a refusal and "was anyone even
            // asked" all have to be carried out of the attempt. See [TerminalViewModel.connect].
            var passwordCancelled = false
            var passwordRefused = false
            var passwordAsked = false

            val jumpHostEntities = if (host.jumpMode == "host_list") {
                buildJumpHostEntities(host.jumpHostIdList)
            } else emptyList()

            while (true) {
                _state.value = State.Connecting
                passwordAsked = false

                val jumpHosts = if (host.jumpMode == "host_list") {
                    jumpHostEntities.mapNotNull { jumpHost ->
                        val jumpAuth = buildJumpAuth(jumpHost) ?: return@mapNotNull null
                        JumpHost(
                            host            = jumpHost.hostname,
                            port            = jumpHost.port,
                            username        = jumpHost.username,
                            knownHostsEntry = jumpHost.knownHostsEntry,
                            auth            = jumpAuth,
                            hostId          = jumpHost.id,
                        )
                    }
                } else {
                    parseJumpHosts(host.jumpHosts, host.jumpHostKeys)
                }

                val result = runCatching {
                    SshManager.openSftp(
                        SshConnectionParams(
                            hostname           = host.hostname,
                            port               = host.port,
                            username           = host.username,
                            auth               = auth,
                            agentForwarding    = host.agentForwarding,
                            knownHostsEntry    = host.knownHostsEntry,
                            jumpHosts          = jumpHosts,
                            portForwardings    = parsePortForwardings(host.portForwardings),
                            allowLegacyCiphers = host.allowLegacyCiphers,
                        ),
                        onPasswordNeeded = { hostname, banner, retry ->
                            runBlocking {
                                passwordAsked = true
                                if (retry) passwordRefused = true
                                _state.value = State.PasswordPrompt(
                                    hostname      = hostname,
                                    wrongPassword = passwordRefused,
                                    banner        = banner,
                                )
                                val pwd = passwordResult.first()
                                if (pwd.isEmpty()) {
                                    passwordCancelled = true
                                    null
                                } else {
                                    _state.value = State.Connecting
                                    pwd
                                }
                            }
                        },
                    ) { hostname, fingerprint, keyLine, changed ->
                        runBlocking {
                            _state.value = State.HostKeyPrompt(hostname, fingerprint, changed)
                            val accepted = hostKeyResult.first()
                            if (accepted) {
                                _state.value = State.Connecting
                                val current = hostDao.getById(hostId)
                                if (current != null) {
                                    if (hostname == host.hostname) {
                                        // See the same spot in TerminalViewModel: accepting a key
                                        // has to replace the one it was offered against.
                                        hostDao.upsert(current.copy(
                                            knownHostsEntry = KnownHosts.replacing(current.knownHostsEntry, keyLine),
                                        ))
                                    } else if (host.jumpMode == "host_list") {
                                        val jumpEntity = jumpHostEntities.find { it.hostname == hostname }
                                        if (jumpEntity != null) {
                                            val jCurrent = hostDao.getById(jumpEntity.id)
                                            if (jCurrent != null)
                                                hostDao.upsert(jCurrent.copy(
                                                    knownHostsEntry = KnownHosts.replacing(jCurrent.knownHostsEntry, keyLine),
                                                ))
                                        }
                                    } else {
                                        val merged = KnownHosts.replacing(current.jumpHostKeys, keyLine)
                                        if (merged != current.jumpHostKeys)
                                            hostDao.upsert(current.copy(jumpHostKeys = merged))
                                    }
                                }
                            }
                            accepted
                        }
                    }
                }

                val session = result.getOrNull()
                if (session != null) {
                    sftpSession = session
                    _forwards.value = session.forwards
                    sessionManager.update(id) { it.copy(sftpSession = session, status = SessionManager.Status.Connected) }
                    val saved = hostDao.getById(hostId) ?: host
                    val pinned = KnownHosts.replacing(saved.knownHostsEntry, session.hostKeyLine)
                    if (pinned != saved.knownHostsEntry)
                        hostDao.upsert(saved.copy(knownHostsEntry = pinned))
                    if (session.newJumpHostKeyLines.isNotEmpty()) {
                        val current = hostDao.getById(hostId) ?: saved
                        val merged = session.newJumpHostKeyLines
                            .fold(current.jumpHostKeys) { blob, line -> KnownHosts.replacing(blob, line) }
                        if (merged != current.jumpHostKeys)
                            hostDao.upsert(current.copy(jumpHostKeys = merged))
                    }
                    for ((jumpHostId, keyLine) in session.newJumpHostKeyUpdates) {
                        val jCurrent = hostDao.getById(jumpHostId) ?: continue
                        hostDao.upsert(jCurrent.copy(
                            knownHostsEntry = KnownHosts.replacing(jCurrent.knownHostsEntry, keyLine),
                        ))
                    }
                    val startPaths = when (host.sftpStartMode) {
                        "last", "fixed" -> listOfNotNull(
                            host.sftpStartDir?.takeIf { it.isNotBlank() },
                            session.homePath,
                            "/",
                        )
                        else -> listOf(session.homePath, "/")
                    }
                    for (path in startPaths) {
                        val entries = runCatching { sftpSession!!.listDir(path) }.getOrNull() ?: continue
                        pathStack.add(path)
                        sessionManager.update(id) { it.copy(sftpCurrentPath = path) }
                        _state.value = State.Listing(path, entries)
                        return@launch
                    }
                    _state.value = State.Error(getApplication<Application>().getString(R.string.error_cannot_list_directory))
                    sessionManager.update(id) { it.copy(status = SessionManager.Status.Error) }
                    return@launch
                }

                val err = result.exceptionOrNull()
                if (passwordCancelled) {
                    _state.value = State.Disconnected
                    sessionManager.update(id) { it.copy(status = SessionManager.Status.Error) }
                    return@launch
                }
                val worthAsking = auth !is SshAuth.Interactive || passwordAsked
                if (isAuthFailure(err) && auth !is SshAuth.PublicKey && worthAsking) {
                    passwordRefused = true
                    auth = SshAuth.Interactive
                } else {
                    _state.value = State.Error(
                        err?.message ?: getApplication<Application>().getString(R.string.error_connection_failed),
                        // Same as the terminal: an attempt that never opened has nothing negotiated
                        // to show, so the handshake trace is what there is to go on.
                        listOfNotNull(err?.stackTraceToString(), SshDiagnostics.handshakeTrace())
                            .joinToString("\n\n").takeIf { it.isNotBlank() },
                    )
                    sessionManager.update(id) { it.copy(status = SessionManager.Status.Error) }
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

    // ── Navigation ────────────────────────────────────────────────────────────

    fun navigateTo(path: String) = navigate(path, typed = false)

    /**
     * Goes where the user wrote, which is a shell habit and not a path: it is resolved against the
     * directory they are standing in and the home the connection opened in (see [SftpPaths]), and
     * then checked to be a directory, which a tapped folder never needs to be.
     *
     * A path that is not there is left as it was found: nothing moves, and the failure goes to the
     * error report carrying the server's own words for it.
     */
    fun navigateToTyped(input: String) {
        val here = (state.value as? State.Listing)?.path?.ifEmpty { "/" } ?: "/"
        val target = SftpPaths.resolve(input, here, sftpSession?.homePath ?: "/") ?: return
        if (target == here) return
        navigate(target, typed = true)
    }

    private fun navigate(path: String, typed: Boolean) {
        // Drop the tap if a navigation is already running (see [navigating]).
        if (!navigating.compareAndSet(false, true)) return
        viewModelScope.launch(Dispatchers.IO) {
            try {
                runCatching {
                    // Inside the guard: one SFTP channel serves one exchange at a time.
                    if (typed && !sftpSession!!.isDirectory(path)) {
                        throw java.io.IOException(str(R.string.sftp_not_a_directory))
                    }
                    val entries = sftpSession!!.listDir(path)
                    pathStack.add(path)
                    sessionManager.update(sessionId ?: return@launch) { it.copy(sftpCurrentPath = path) }
                    _state.value = State.Listing(path, entries)
                }.onFailure {
                    report(ErrorReport(str(R.string.error_cannot_list_directory), listOf(FileFailure.of(path, it))), refresh = false)
                }
            } finally {
                navigating.set(false)
            }
        }
    }

    fun navigateUp(): Boolean {
        // Busy: swallow the request (return "handled") so a hardware-back during a
        // navigation neither pops the stack nor falls through to disconnect().
        if (navigating.get()) return true
        val current = (state.value as? State.Listing)?.path ?: return false
        if (current == "/" || current.isEmpty()) return false
        val parent = current.substringBeforeLast("/").ifEmpty { "/" }
        if (pathStack.isNotEmpty()) pathStack.removeAt(pathStack.lastIndex)
        navigateTo(parent)
        return true
    }

    // ── Single-file download (shows conflict dialog on collision) ─────────────

    fun downloadFile(entry: SftpEntry, currentPath: String) {
        val session = sftpSession ?: return
        val id = sessionId ?: return
        val remotePath = "${currentPath.trimEnd('/')}/${entry.name}"
        viewModelScope.launch(Dispatchers.IO) {
            val existing = findExistingDownload(entry.name, downloadFolder)
            if (existing != null) {
                _conflictEvent.tryEmit(ConflictData(entry, remotePath, existing, downloadFolder))
                return@launch
            }
            startForegroundObservation(transferManager.enqueue(id, session, remotePath, entry.name))
        }
    }

    fun downloadOverwrite(conflict: ConflictData) {
        val session = sftpSession ?: return
        val id = sessionId ?: return
        viewModelScope.launch(Dispatchers.IO) {
            DownloadStore.remove(getApplication(), conflict.existing)
            startForegroundObservation(transferManager.enqueue(id, session, conflict.remotePath, conflict.entry.name, conflict.localDir))
        }
    }

    fun downloadKeepBoth(conflict: ConflictData) {
        val session = sftpSession ?: return
        val id = sessionId ?: return
        viewModelScope.launch(Dispatchers.IO) {
            val unique = uniqueFilename(conflict.entry.name, conflict.localDir)
            startForegroundObservation(transferManager.enqueue(id, session, conflict.remotePath, unique, conflict.localDir))
        }
    }

    // ── Batch download (files + folders; skips existing files silently) ───────

    /**
     * Downloads [entries] (files and/or folders) from [currentPath].
     * Folders are expanded recursively. Files that already exist locally are skipped.
     * Cancellable via [cancelDownload].
     */
    fun downloadEntries(entries: List<SftpEntry>, currentPath: String) {
        val session = sftpSession ?: return
        val id = sessionId ?: return
        val context = getApplication<Application>()
        preparationJob = viewModelScope.launch(Dispatchers.IO) {
            _state.value = State.Preparing

            // Phase 1: collect all file tasks (expand folders recursively)
            val allTasks = mutableListOf<TransferTask>()
            val unlisted = mutableListOf<FileFailure>()
            for (entry in entries) {
                ensureActive()
                val entryPath = "${currentPath.trimEnd('/')}/${entry.name}"
                if (entry.isDir && !entry.isLink) {
                    collectDirTasks(entryPath, "$downloadFolder${entry.name}/", allTasks, unlisted)
                } else if (!entry.isDir) {
                    allTasks.add(TransferTask(entryPath, entry.name, downloadFolder))
                }
            }

            if (allTasks.isEmpty()) {
                if (unlisted.isEmpty()) {
                    _opError.tryEmit(context.getString(R.string.sftp_nothing_to_download))
                    refreshListing()
                } else {
                    report(ErrorReport(str(R.string.error_download_failed), unlisted), refresh = true)
                }
                return@launch
            }

            // Phase 2: detect conflicts and ask the user how to proceed
            val conflicting = allTasks.filter { findExistingDownload(it.filename, it.localDir) != null }
            val tasksToDownload: List<TransferTask>
            if (conflicting.isEmpty()) {
                tasksToDownload = allTasks
            } else {
                _batchConflictEvent.tryEmit(BatchConflictData(conflicting.size, allTasks.size))
                val plan = DownloadConflicts.plan(allTasks, conflicting, batchConflictDecision.first())
                // The rows go first: see DownloadConflicts.plan for why this is not a write over
                // the top. A cancelled batch plans nothing, and the empty check below ends it.
                plan.toDelete.forEach { task ->
                    findExistingDownload(task.filename, task.localDir)
                        ?.let { DownloadStore.remove(context, it) }
                }
                tasksToDownload = plan.toDownload
            }

            if (tasksToDownload.isEmpty()) { refreshListing(); return@launch }

            preparationJob = null
            startForegroundObservation(transferManager.enqueue(id, session, tasksToDownload, unlisted))
        }
    }

    fun cancelDownload() {
        preparationJob?.cancel()
        preparationJob = null
        val tid = foregroundTransferId
        foregroundObserveJob?.cancel()
        foregroundObserveJob = null
        foregroundTransferId = null
        // Dismiss too: the observer that normally dismisses terminal transfers was just
        // cancelled, so without this the entry would linger in the background panel.
        tid?.let { transferManager.cancel(it); transferManager.dismiss(it) }
        refreshListing()
    }

    fun sendToBackground() {
        foregroundObserveJob?.cancel()
        foregroundObserveJob = null
        foregroundTransferId = null
        refreshListing()
    }

    private fun startForegroundObservation(transferId: String) {
        foregroundObserveJob?.cancel()
        foregroundTransferId = transferId
        foregroundObserveJob = viewModelScope.launch {
            val thisJob = coroutineContext[Job]!!
            transferManager.transfers
                .mapNotNull { list -> list.find { it.id == transferId } }
                .collect { t ->
                    when (t.status) {
                        BackgroundTransfer.Status.Running ->
                            _state.value = State.Downloading(t.filename, t.localDir, t.bytesReceived, t.fileIndex, t.totalFiles, t.startedAt)
                        BackgroundTransfer.Status.Done -> {
                            transferManager.dismiss(transferId)
                            val failed = t.failures.takeIf { it.isNotEmpty() }?.let { transferReport(t) }
                            _state.value = State.Downloaded(
                                t.filename, t.localDir, t.totalFiles, t.skippedFiles,
                                t.startedAt, t.completedAt ?: System.currentTimeMillis(),
                                failed,
                            )
                            // The user watched this one: show what was skipped right away.
                            failed?.let { _report.value = it }
                            foregroundTransferId = null
                            foregroundObserveJob = null
                            thisJob.cancel()
                        }
                        BackgroundTransfer.Status.Error -> {
                            transferManager.dismiss(transferId)
                            report(transferReport(t), refresh = true)
                            foregroundTransferId = null
                            foregroundObserveJob = null
                            thisJob.cancel()
                        }
                        BackgroundTransfer.Status.Cancelled -> {
                            transferManager.dismiss(transferId)
                            refreshListing()
                            foregroundTransferId = null
                            foregroundObserveJob = null
                            thisJob.cancel()
                        }
                    }
                }
        }
    }

    // ── Background downloads (from context menu — never blocks foreground) ──────

    /** Transfers for this session visible in the background panel (excludes the foreground transfer). */
    val backgroundTransfers: StateFlow<List<BackgroundTransfer>> =
        combine(transferManager.transfers, _foregroundTransferId) { transfers, fgId ->
            transfers.filter { it.sessionId == sessionId && it.id != fgId }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    /** Starts a background download without blocking the UI. Skips if the file already exists. */
    fun downloadFileInBackground(entry: SftpEntry, currentPath: String) {
        val session = sftpSession ?: return
        val id = sessionId ?: return
        val remotePath = "${currentPath.trimEnd('/')}/${entry.name}"
        if (findExistingDownload(entry.name, downloadFolder) != null) {
            _opError.tryEmit(getApplication<Application>().getString(R.string.sftp_background_skipped_exists, entry.name))
            return
        }
        transferManager.enqueue(id, session, remotePath, entry.name)
    }

    fun cancelBackgroundTransfer(transferId: String) = transferManager.cancel(transferId)
    fun dismissBackgroundTransfer(transferId: String) = transferManager.dismiss(transferId)

    // ── Download helpers ──────────────────────────────────────────────────────

    fun dismissDownloaded() = refreshListing()

    private suspend fun collectDirTasks(
        remotePath: String,
        localDir: String,
        tasks: MutableList<TransferTask>,
        unlisted: MutableList<FileFailure>,
    ) {
        runCatching {
            val entries = sftpSession!!.listDir(remotePath)
            for (entry in entries) {
                val entryPath = "$remotePath/${entry.name}"
                if (entry.isDir && !entry.isLink) {
                    collectDirTasks(entryPath, "$localDir${entry.name}/", tasks, unlisted)
                } else if (!entry.isDir) {
                    tasks.add(TransferTask(entryPath, entry.name, localDir))
                }
            }
        }.onFailure { unlisted += FileFailure.of(remotePath, it) }   // the rest of the batch continues
    }

    /**
     * Opens a completed download: resolves its MediaStore uri from name + folder and fires the
     * shared [DownloadIntents] intent (view the file, or the Downloads screen for an APK). Fails
     * silently if the file is gone or nothing can open it.
     */
    fun openDownloadedFile(filename: String, localDir: String) {
        val context = getApplication<Application>()
        val ref = findExistingDownload(filename, localDir) ?: return
        val mime = MimeTypeMap.getSingleton()
            .getMimeTypeFromExtension(filename.substringAfterLast('.', "").lowercase())
        runCatching {
            context.startActivity(
                DownloadIntents.open(DownloadStore.viewUri(context, ref), mime, filename)
            )
        }
    }

    /** @see DownloadStore.find */
    private fun findExistingDownload(filename: String, localDir: String): DownloadRef? =
        DownloadStore.find(getApplication(), filename, localDir)

    /** Returns a name like "file(1).txt" that is not in [taken] (the remote folder's names). */
    private fun uniqueRemoteName(original: String, taken: Set<String>): String =
        DownloadConflicts.firstFreeName(original) { it in taken }

    /** Returns a filename like "file(1).txt" that does not yet exist in [localDir]. */
    private fun uniqueFilename(original: String, localDir: String): String =
        DownloadConflicts.firstFreeName(original) { findExistingDownload(it, localDir) != null }

    // ── Upload ────────────────────────────────────────────────────────────────

    fun uploadFiles(uris: List<Uri>) {
        if (uris.isEmpty()) return
        val context = getApplication<Application>()
        val currentPath = (state.value as? State.Listing)?.path ?: return
        val total = uris.size

        viewModelScope.launch(Dispatchers.IO) {
            // Names first, so files a lost connection never reaches can still be listed.
            val names = uris.map { uri ->
                context.contentResolver
                    .query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                    ?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
                    ?: uri.lastPathSegment ?: "file"
            }

            // Ask before replacing anything already on the server. The names come from a fresh
            // listing, not the one on screen, which may be stale.
            val existing = runCatching { sftpSession!!.listDir(currentPath).map { it.name }.toSet() }
                .getOrElse {
                    report(ErrorReport(str(R.string.error_upload_failed), listOf(FileFailure.of(currentPath, it))), refresh = true)
                    return@launch
                }
            val clashing = names.filter { it in existing }
            var targets = names   // remote name for each uri; null = skipped
                .map<String, String?> { it }
            if (clashing.isNotEmpty()) {
                _uploadConflictEvent.tryEmit(
                    if (total == 1) UploadConflict.Single(names.first())
                    else UploadConflict.Batch(clashing.size, total)
                )
                when (uploadDecision.first()) {
                    UploadDecision.CANCEL -> return@launch
                    UploadDecision.OVERWRITE -> Unit
                    UploadDecision.KEEP_BOTH -> {
                        val taken = existing.toMutableSet()
                        targets = names.map { n -> if (n in existing) uniqueRemoteName(n, taken).also { taken += it } else n }
                    }
                    UploadDecision.SKIP_EXISTING -> targets = names.map { n -> n.takeIf { it !in existing } }
                }
            }
            val plan = uris.indices.mapNotNull { i -> targets[i]?.let { uris[i] to it } }
            if (plan.isEmpty()) { refreshListing(); return@launch }
            val planTotal = plan.size

            val failures = mutableListOf<FileFailure>()
            var notAttempted = emptyList<String>()
            var uploaded = 0
            for ((index, item) in plan.withIndex()) {
                val (uri, filename) = item
                // One failed file doesn't stop the batch, but a dead connection does: every
                // remaining file would fail the same way.
                if (sftpSession?.isConnected != true) {
                    notAttempted = plan.drop(index).map { it.second }
                    break
                }
                val remotePath = "${currentPath.trimEnd('/')}/$filename"
                _state.value = State.Uploading(filename, 0L, index + 1, planTotal)
                runCatching {
                    context.contentResolver.openInputStream(uri)!!.use { stream ->
                        sftpSession!!.uploadFile(stream, remotePath) { bytes ->
                            _state.value = State.Uploading(filename, bytes, index + 1, planTotal)
                        }
                    }
                }.onSuccess { uploaded++ }
                 .onFailure { failures += FileFailure.of(filename, it) }
            }
            if (failures.isEmpty() && notAttempted.isEmpty()) {
                // The view model refreshes by itself; the screen only shows the notice. (It used
                // to be the screen, from an effect on an "Uploaded" state — an effect that can
                // run twice, and did: two listings at once on the one channel.)
                val msg = if (planTotal == 1) str(R.string.sftp_uploaded, plan.last().second)
                          else str(R.string.sftp_uploaded_n_files, planTotal)
                _opError.tryEmit(msg)
                SshForegroundService.notifyUploadComplete(getApplication(), msg)
                refreshListing()
                return@launch
            }
            val title = if (planTotal == 1) str(R.string.error_upload_failed)
                        else str(R.string.sftp_report_uploaded_n_of_m, uploaded, planTotal)
            report(ErrorReport(title, failures, notAttempted), refresh = true)
        }
    }

    // ── File operations ───────────────────────────────────────────────────────

    private var deleteJob: Job? = null

    fun deleteEntry(entry: SftpEntry, currentPath: String) {
        val path = "${currentPath.trimEnd('/')}/${entry.name}"
        deleteJob = viewModelScope.launch(Dispatchers.IO) {
            coroutineContext[Job]!!.invokeOnCompletion { cause ->
                if (cause is CancellationException) refreshListing()
            }
            _state.value = State.Deleting(entry.name)
            runCatching {
                if (entry.isDir && !entry.isLink) deleteRecursive(path) else sftpSession!!.deleteFile(path)
            }.onFailure {
                if (it is CancellationException) throw it
                report(ErrorReport(str(R.string.error_delete_failed), listOf(FileFailure.of(entry.name, it))), refresh = true)
                return@launch
            }
            refreshListing()
        }
    }

    fun deleteEntries(entries: List<SftpEntry>, currentPath: String) {
        val total = entries.size
        deleteJob = viewModelScope.launch(Dispatchers.IO) {
            coroutineContext[Job]!!.invokeOnCompletion { cause ->
                if (cause is CancellationException) refreshListing()
            }
            val failures = mutableListOf<FileFailure>()
            var notAttempted = emptyList<String>()
            for ((index, entry) in entries.withIndex()) {
                ensureActive()
                if (sftpSession?.isConnected != true) {
                    notAttempted = entries.drop(index).map { it.name }
                    break
                }
                _state.value = State.Deleting(entry.name, index + 1, total)
                val path = "${currentPath.trimEnd('/')}/${entry.name}"
                runCatching {
                    if (entry.isDir && !entry.isLink) deleteRecursive(path, index + 1, total)
                    else sftpSession!!.deleteFile(path)
                }.onFailure {
                    if (it is CancellationException) throw it
                    failures += FileFailure.of(entry.name, it)
                }
            }
            if (failures.isEmpty() && notAttempted.isEmpty()) refreshListing()
            else report(ErrorReport(str(R.string.error_delete_failed), failures, notAttempted), refresh = true)
        }
    }

    fun cancelDelete() {
        deleteJob?.cancel()
        deleteJob = null
    }

    private suspend fun deleteRecursive(path: String, index: Int = 1, total: Int = 1) {
        for (entry in sftpSession!!.listDir(path)) {
            currentCoroutineContext().ensureActive()
            val childPath = "$path/${entry.name}"
            _state.value = State.Deleting(entry.name, index, total)
            // Never recurse into symlinks even if they report isDir=true
            if (entry.isDir && !entry.isLink) deleteRecursive(childPath, index, total)
            else sftpSession!!.deleteFile(childPath)
        }
        sftpSession!!.deleteDir(path)
    }

    fun renameEntry(entry: SftpEntry, currentPath: String, newName: String) {
        val oldPath = "${currentPath.trimEnd('/')}/${entry.name}"
        val newPath = "${currentPath.trimEnd('/')}/$newName"
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { sftpSession!!.rename(oldPath, newPath) }
                .onSuccess { refreshListing() }
                .onFailure { report(ErrorReport(str(R.string.error_rename_failed), listOf(FileFailure.of(entry.name, it))), refresh = false) }
        }
    }

    // ── Move: cut and paste ───────────────────────────────────────────────────

    fun cutEntries(entries: List<SftpEntry>, fromDir: String) {
        if (entries.isEmpty()) return
        val c = SessionManager.SftpCut(fromDir.trimEnd('/'), entries)
        _cut.value = c
        sessionId?.let { id -> sessionManager.update(id) { it.copy(sftpCut = c) } }
    }

    fun clearCut() {
        _cut.value = null
        sessionId?.let { id -> sessionManager.update(id) { it.copy(sftpCut = null) } }
    }

    /**
     * Moves what was cut into [toDir], with SFTP alone: every step here is a rename, which the
     * server performs on its own filesystem without a byte crossing the network. There is no
     * copy in the protocol and no shell involved, so nothing here works on a file's contents.
     *
     * The destination is always checked first. That is not caution for its own sake: a rename
     * onto a name that exists overwrites silently on a server offering posix-rename@openssh.com
     * and fails on one that does not, so leaving the decision to the server would mean the same
     * gesture destroying a file on one host and refusing on another. docs/sftp-move.md has the
     * details and the same rule for the iOS side.
     *
     * Folders that collide are never replaced. POSIX rename can only replace an empty directory,
     * two directories cannot be merged by any SFTP request, and `mv` itself refuses — so the
     * dialog offers to keep both or to stop, and says why.
     */
    fun paste(toDir: String) {
        val session = sftpSession ?: return
        val c = _cut.value ?: return
        val dest = toDir.trimEnd('/')
        // Already where it was asked to go: nothing to do, and the clipboard has served.
        if (c.fromDir == dest) { clearCut(); return }

        viewModelScope.launch(Dispatchers.IO) {
            // A folder cannot be moved inside itself: the server would either refuse or strand
            // the tree, and the test is a prefix of the path.
            val intoItself = c.entries.filter { it.isDir && !it.isLink }.filter { e ->
                dest == "${c.fromDir}/${e.name}" || dest.startsWith("${c.fromDir}/${e.name}/")
            }
            if (intoItself.isNotEmpty()) {
                report(
                    ErrorReport(
                        str(R.string.error_move_failed),
                        intoItself.map {
                            FileFailure(it.name, str(R.string.sftp_move_into_itself), "")
                        },
                    ),
                    refresh = false,
                )
                return@launch
            }

            val taken = c.entries.mapNotNull { e ->
                session.lstatOrNull("$dest/${e.name}")?.let { e to it }
            }.toMap()

            var policy = MoveDecision.OVERWRITE
            if (taken.isNotEmpty()) {
                // One folder anywhere in the collision takes the overwrite option away for the
                // whole paste: a button that replaces some names and refuses others would be
                // worse than one that does not appear.
                val folder = taken.any { (entry, existing) -> entry.isDir || existing.isDir }
                _moveConflictEvent.tryEmit(
                    if (c.entries.size == 1)
                        MoveConflict.Single(c.entries.first().name, folder)
                    else
                        MoveConflict.Batch(taken.size, c.entries.size, folder)
                )
                policy = moveDecision.first()
                if (policy == MoveDecision.CANCEL) return@launch
            }

            val failures = mutableListOf<FileFailure>()
            for (entry in c.entries) {
                val src = "${c.fromDir}/${entry.name}"
                runCatching {
                    when {
                        entry !in taken -> session.rename(src, "$dest/${entry.name}")
                        policy == MoveDecision.KEEP_BOTH ->
                            session.rename(src, "$dest/${freeName(session, dest, entry)}")
                        else -> replace(session, src, "$dest/${entry.name}")
                    }
                }.onFailure { failures += FileFailure.of(entry.name, it) }
            }
            clearCut()
            if (failures.isEmpty()) refreshListing()
            else report(ErrorReport(str(R.string.error_move_failed), failures), refresh = true)
        }
    }

    /**
     * Overwriting, done by us rather than asked of the server: park what is in the way under a
     * free name, move the source into place, then delete the parked copy — and if the move
     * fails, put the parked file back. Every rename here has a free destination, which is what
     * makes it behave identically on every server and under both of this project's SFTP
     * clients, and at no point does the user's file exist under no name at all.
     *
     * Only ever called for a file: a folder collision does not offer this.
     */
    private fun replace(session: SftpSession, src: String, dst: String) {
        val parked = "$dst.sshborg-replaced-${System.currentTimeMillis()}"
        session.rename(dst, parked)
        try {
            session.rename(src, dst)
        } catch (e: Exception) {
            runCatching { session.rename(parked, dst) }
            throw e
        }
        runCatching { session.deleteFile(parked) }
    }

    /** "name(1)", "name(2)"… the first the destination does not hold; the same shape downloads use. */
    private fun freeName(session: SftpSession, dir: String, entry: SftpEntry): String {
        val dot = if (entry.isDir) -1 else entry.name.lastIndexOf('.')
        val base = if (dot > 0) entry.name.substring(0, dot) else entry.name
        val ext  = if (dot > 0) entry.name.substring(dot) else ""
        var n = 1
        while (true) {
            val candidate = "$base($n)$ext"
            if (session.lstatOrNull("$dir/$candidate") == null) return candidate
            n++
        }
    }

    fun createDirectory(currentPath: String, name: String) {
        val path = "${currentPath.trimEnd('/')}/$name"
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { sftpSession!!.mkdir(path) }
                .onSuccess { refreshListing() }
                .onFailure { report(ErrorReport(str(R.string.error_create_directory_failed), listOf(FileFailure.of(name, it))), refresh = false) }
        }
    }

    fun refreshListing() {
        val current = pathStack.lastOrNull() ?: return
        // One refresh at a time: a request arriving while one runs is folded into a single
        // rerun when it ends, so bursts of requests never become parallel listings.
        if (!refreshing.compareAndSet(false, true)) { refreshAgain = true; return }
        viewModelScope.launch(Dispatchers.IO) {
            try { doRefresh(current) } finally {
                refreshing.set(false)
                if (refreshAgain) { refreshAgain = false; refreshListing() }
            }
        }
    }

    private val refreshing = java.util.concurrent.atomic.AtomicBoolean(false)
    @Volatile private var refreshAgain = false

    private fun doRefresh(current: String) {
        runCatching {
            _state.value = State.Listing(current, sftpSession!!.listDir(current), System.currentTimeMillis())
        }.onFailure {
            // If the session is gone, report() goes to the connection-lost screen: a dialog
            // alone would leave the current state (e.g. the Downloading overlay) with no way out.
            report(ErrorReport(str(R.string.error_refresh_failed), listOf(FileFailure.of(current, it))), refresh = false)
            // Still connected: get off the progress screen that launched this refresh, back
            // to the listing we had, so the screen doesn't hang on a spinner.
            if (sftpSession?.isConnected == true && _state.value !is State.Listing) {
                lastListing?.let { l -> _state.value = l }
            }
        }
    }

    // ── Auth callbacks ────────────────────────────────────────────────────────

    fun acceptHostKey() { hostKeyResult.tryEmit(true) }
    fun rejectHostKey() { hostKeyResult.tryEmit(false) }
    fun submitPassword(pwd: String) { passwordResult.tryEmit(pwd) }

    // ── Session lifecycle ─────────────────────────────────────────────────────

    /** Disconnects and removes the session from [SessionManager]. */
    fun disconnect() {
        preparationJob?.cancel()
        preparationJob = null
        foregroundObserveJob?.cancel()
        foregroundObserveJob = null
        foregroundTransferId = null
        deleteJob?.cancel()
        deleteJob = null
        sessionId?.let { transferManager.cancelBySession(it) }
        val id = sessionId ?: return
        val hostId   = sessionManager.get(id)?.hostId
        val lastPath = pathStack.lastOrNull()
        sftpSession = null
        pathStack.clear()
        sessionManager.remove(id)
        _state.value = State.Disconnected
        if (sessionManager.sessions.value.isEmpty()) {
            SshForegroundService.stop(getApplication())
        }
        if (hostId != null && !lastPath.isNullOrBlank()) {
            viewModelScope.launch(Dispatchers.IO) {
                val host = hostDao.getById(hostId) ?: return@launch
                if (host.sftpStartMode == "last") {
                    hostDao.upsert(host.copy(sftpStartDir = lastPath))
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        // Clean up sessions that never fully connected (connecting or failed)
        val id = sessionId ?: return
        val status = sessionManager.get(id)?.status
        if (status == SessionManager.Status.Connecting || status == SessionManager.Status.Error) {
            sessionManager.remove(id)
            if (sessionManager.sessions.value.isEmpty()) {
                SshForegroundService.stop(getApplication())
            }
        }
    }

    // ── Internal helpers ──────────────────────────────────────────────────────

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
            // Nothing saved: asked for during the connection, so the server's banner can be
            // read before anything is typed (see [SshAuth.Interactive]).
            SshAuth.Interactive
        }
    }
}
