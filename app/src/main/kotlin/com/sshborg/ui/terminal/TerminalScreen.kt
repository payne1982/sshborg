package com.sshborg.ui.terminal

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import kotlinx.coroutines.launch
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.findViewTreeLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sshborg.R
import com.sshborg.SshBorgApp
import com.sshborg.isTelevision
import com.sshborg.isTouchless
import com.sshborg.data.AppPreferences
import com.sshborg.service.SessionManager
import com.sshborg.terminal.TerminalView
import com.sshborg.data.ssh.MoshUnavailable
import com.sshborg.ui.common.hideKeyboard
import com.sshborg.ui.common.ProblemContent
import com.sshborg.ui.common.ServerBanner
import com.sshborg.ui.common.ForwardNotice
import com.sshborg.ui.common.monoFont
import kotlinx.coroutines.delay

/** How long the auto-hiding title bar stays down after the tap that called it. */
private const val TITLE_BAR_LINGER_MS = 3_000L

/**
 * How long it takes to slide back up. Deliberately slower than the default spring and slower than
 * its own arrival: coming down it is answering a tap, so it should be quick, but going away it is
 * acting on its own, and something that leaves the screen abruptly reads as a glitch. The slow
 * retreat also keeps it reachable a moment longer — a tap during it reverses the animation.
 */
private const val TITLE_BAR_RETRACT_MS = 700

/**
 * How long the far end has to be silent before the terminal says so.
 *
 * Six seconds, which is two of mosh's three-second heartbeats: long enough that a packet lost
 * once says nothing, short enough that somebody typing into a session that has stopped answering
 * finds out before they wonder whether the app has frozen.
 */
private const val OUT_OF_CONTACT_AFTER_S = 6

@Suppress("UNUSED_VARIABLE")

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TerminalScreen(
    sessionId: String,
    sessions: List<SessionManager.ActiveSession>,
    onBack: () -> Unit,
    onSwitchSession: (String) -> Unit,
    vm: TerminalViewModel = viewModel(),
) {
    val state    by vm.state.collectAsState()
    val title    by vm.title.collectAsState()
    val emulator by vm.emulatorFlow.collectAsState()

    val app = LocalContext.current.applicationContext as SshBorgApp
    val ctx = LocalContext.current
    // On a TV the soft keyboard is a floating window that overlaps the extra-key bar
    // instead of pushing it up; hide the bar while that keyboard is showing (a TV terminal
    // is meant for a physical keyboard anyway). No effect on touch devices.
    val isTv = remember { isTelevision(ctx) }
    var inSelectionMode by remember { mutableStateOf(false) }
    // Held here rather than in the ViewModel: the ViewModel outlives the composition,
    // so a View reference there keeps the Activity alive after the screen is gone.
    var terminalView by remember { mutableStateOf<TerminalView?>(null) }
    val invertScroll  by app.appPreferences.invertTerminalScroll.collectAsState(initial = false)
    val fontSize      by app.appPreferences.terminalFontSize.collectAsState(
        initial = com.sshborg.data.AppPreferences.DEFAULT_TERMINAL_FONT_SIZE
    )
    val keepScreenOn  by app.appPreferences.keepScreenOn.collectAsState(initial = false)
    val terminalScheme by app.appPreferences.terminalColorScheme.collectAsState(
        initial = AppPreferences.TERMINAL_SCHEME_DARK
    )
    val doubleTapAction by app.appPreferences.doubleTapAction.collectAsState(
        initial = AppPreferences.DOUBLE_TAP_NONE
    )
    val nightMode     by app.appPreferences.nightMode.collectAsState(
        initial = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
    )
    // Mirrors SshBorgTheme's darkTheme resolution so "follow app" matches the chrome
    val appDark = when (nightMode) {
        AppCompatDelegate.MODE_NIGHT_YES -> true
        AppCompatDelegate.MODE_NIGHT_NO  -> false
        else -> isSystemInDarkTheme()
    }
    val terminalLight = when (terminalScheme) {
        AppPreferences.TERMINAL_SCHEME_LIGHT      -> true
        AppPreferences.TERMINAL_SCHEME_FOLLOW_APP -> !appDark
        else                                      -> false
    }

    // The title bar as an overlay that retracts by itself (the default) rather than a fixed bar
    // that costs the terminal about five lines for good. A device with no touchscreen has no tap
    // to call it back, so there it stays fixed whatever the setting says.
    val touchless = remember { isTouchless(ctx) }
    val barAutoHidePref by app.appPreferences.terminalBarAutoHide.collectAsState(initial = true)
    val hideStatusBar   by app.appPreferences.terminalHideStatusBar.collectAsState(initial = false)
    val barAutoHide = barAutoHidePref && !touchless
    // Down on arrival, which teaches the gesture without a word, then it goes. Every tap on the
    // terminal re-arms the wait, and a finger resting on the bar suspends it: reaching for the
    // disconnect button cannot lose the bar half way there.
    var barShown by remember { mutableStateOf(true) }
    // Unless it would be lying over the host's own output instead of over rows left blank for it,
    // which is a mosh session: there the screen belongs to the server and nothing can be pushed
    // clear of the bar. See TerminalViewModel.barWouldHideOutput. Only the arrival changes — a tap
    // brings the bar back as always, and the countdown then takes it away as always.
    val barWouldHideOutput by vm.barWouldHideOutput.collectAsState()
    // How long the far end has been silent, 0 when in contact or when the transport cannot tell.
    val outOfContact by vm.outOfContact.collectAsState()
    LaunchedEffect(barWouldHideOutput, barAutoHide) {
        // Only the overlay can cover anything: a bar the user has chosen to keep fixed is above
        // the terminal, not over it, and on a television it is fixed whatever the setting says.
        if (barWouldHideOutput && barAutoHide) barShown = false
    }
    var barHeld  by remember { mutableStateOf(false) }
    var barTick  by remember { mutableIntStateOf(0) }
    // What the selection covers on screen, and how tall the selection bar is: between them,
    // enough to tell whether that bar — sitting in its usual corner — would be hiding the very
    // text it is offering to copy, and where to put it instead.
    var selectionBand      by remember { mutableStateOf<TerminalView.SelectionBand?>(null) }
    var selectionBarHeight by remember { mutableIntStateOf(0) }
    val suggestions   by vm.suggestions.collectAsState()
    val extraBarPinned by vm.extraBarPinned.collectAsState()
    val extraBar       by vm.extraBar.collectAsState()
    val allExtraBars   by vm.allExtraBars.collectAsState()
    val rootView = LocalView.current

    /**
     * Leaving this screen for good. The keyboard goes away now, at the tap, rather than in
     * onDispose: Navigation destroys a screen only once its transition has finished, so a
     * keyboard put away there hangs over the host list for the length of the animation. The
     * session's memory is sealed first — this hide is ours, not the user putting the keyboard
     * away, and it must not be recorded as such — and the seal comes off when the session is
     * next on screen.
     */
    val leave: () -> Unit = {
        app.sessionManager.freezeKeyboard(sessionId)
        hideKeyboard(rootView)
        onBack()
    }

    // The title bar's overflow, and the panel it opens. Both are state of this screen and of
    // nothing else: what they show is read from the session at the moment they are opened.
    var menuOpen by remember { mutableStateOf(false) }
    var connectionPanelUp by remember { mutableStateOf(false) }

    // Tab bar data. All open Shell sessions, grouped by host (order preserved).
    // One host  -> per-session tabs (#1 #2 …); many hosts -> one tab per host.
    val currentSession = sessions.find { it.id == sessionId }
    val allShellSessions = sessions.filter { it.type == SessionManager.SessionType.Shell }
    val shellHostGroups = allShellSessions.groupBy { it.hostId }.values.toList()

    var ctrlActive by remember { mutableStateOf(false) }
    var altActive  by remember { mutableStateOf(false) }
    // Ctrl and Alt are momentary and belong to the screen; word mode belongs to the session, or
    // it is off again every time the terminal has been in the background. See
    // [SessionManager.ActiveSession.wordMode].
    val wordMode = currentSession?.wordMode == true
    // Whether a tap goes to the application as a click, and whether there is an application
    // asking for one: the switch belongs to the session, the asking belongs to the far end.
    val tapAsClick = currentSession?.tapAsClick == true
    val mouseWanted by vm.mouseWanted.collectAsState()
    val divertingTap = tapAsClick && mouseWanted

    val sendInput: (ByteArray) -> Unit = { bytes ->
        val out = when {
            ctrlActive && bytes.size == 1 -> {
                ctrlActive = false
                val ch = bytes[0].toInt() and 0xFF
                when (ch) {
                    in 0x40..0x5F -> byteArrayOf((ch - 0x40).toByte())
                    in 0x61..0x7A -> byteArrayOf((ch - 0x60).toByte())
                    else -> bytes
                }
            }
            altActive && bytes.size == 1 -> { altActive = false; byteArrayOf(0x1B, bytes[0]) }
            else -> bytes
        }
        vm.sendInput(out)
    }

    // Reject host key on hardware back during verification
    BackHandler(state is ConnectionState.HostKeyPrompt) { vm.rejectHostKey() }
    // Cancel password prompt on hardware back
    BackHandler(state is ConnectionState.PasswordPrompt) { vm.submitPassword(""); leave() }
    // Back out of a mosh failure the same way its own button does: SSH is already connected
    // underneath, so leaving has to be said out loud and not simply by the screen going away.
    BackHandler(state is ConnectionState.MoshFailed) { vm.leaveAfterMoshFailed(); leave() }

    // The countdown waits for the session to be up. Measured from the moment the screen appears
    // instead, it runs out while the user is still answering a password prompt or trusting a host
    // key, and they arrive at a terminal whose bar has already gone — never having seen it, so
    // never having learnt that a tap brings it back. With a key the connection is quick enough that
    // it was only ever visible by luck.
    val sessionUp = state is ConnectionState.Connected
    LaunchedEffect(barAutoHide, barShown, barHeld, barTick, sessionUp) {
        if (barAutoHide && barShown && !barHeld && sessionUp) {
            delay(TITLE_BAR_LINGER_MS)
            barShown = false
        }
    }

    // Android's own strip, hidden for the length of this screen only and put back on the way out
    // whatever happens. The transient-bars behaviour is what lets a swipe from the top edge bring
    // it back for a moment without leaving the terminal.
    DisposableEffect(hideStatusBar) {
        val controller = (rootView.context as? Activity)
            ?.let { WindowCompat.getInsetsController(it.window, rootView) }
        if (hideStatusBar && controller != null) {
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.statusBars())
        }
        onDispose {
            if (hideStatusBar) controller?.show(WindowInsetsCompat.Type.statusBars())
        }
    }

    val imeVisible = WindowInsets.isImeVisible

    // The keyboard: the one moment it comes up by itself, and the memory that replaces the rest.
    //
    // Arriving: a session that has never been on screen opens with the keyboard up — that is the
    // one automatic raise left in the app. Any session that has been here before, whether it was
    // a sibling tab a moment ago or backgrounded for an hour, gets back exactly what it had when
    // it left. Applied, not merely allowed: a keyboard that has to go down is put down, because
    // the screen being left deliberately leaves it up.
    //
    // Leaving: whatever the user then does with it is recorded against the session, the tap on the
    // terminal and the bar's own key included, since both of them end up in this inset. Recording
    // only starts once the IME has settled, or the frames before it opens would be read as "put
    // away" and the memory would be wrong from the first moment.
    var keyboardSettled by remember { mutableStateOf(false) }
    LaunchedEffect(sessionId, sessionUp, terminalView, app.lockGateUp) {
        if (!sessionUp || terminalView == null) return@LaunchedEffect
        // Nothing is recorded while this runs: a reconnect restarts the effect, and the keyboard
        // moving because we moved it is not the user's doing. The seal from the last time this
        // session was left comes off here, now that it is the one on screen.
        keyboardSettled = false
        // The gate going up stops this screen having any say in the keyboard: the gate puts it
        // away itself, over every screen and not only this one. Standing down here is what keeps
        // the session's memory intact — `keyboardSettled` stays false for as long as the gate is
        // up, so that hide is not read back as the user putting the keyboard away, and when the
        // gate comes down this effect runs again and gives the session what it had.
        if (app.lockGateUp) return@LaunchedEffect
        val wanted = app.sessionManager.keyboardWasUp(sessionId)
        app.sessionManager.thawKeyboard(sessionId)
        if (wanted) {
            // The wait is for the view: asked sooner, the IME has nothing attached to open onto.
            delay(300)
            // Not behind the lock gate: it is drawn over this screen, not instead of it, so a
            // session that finishes connecting while the app is locked would open a keyboard on
            // top of the PIN pad.
            if (!app.lockGateUp) terminalView?.showKeyboard()
        } else {
            // Put down at once, with no wait: after a tab switch the keyboard is on screen this
            // very frame, and a third of a second of it sliding away reads as a glitch.
            hideKeyboard(rootView)
        }
        delay(500)
        keyboardSettled = true
    }
    LaunchedEffect(imeVisible, keyboardSettled, sessionId) {
        if (keyboardSettled) app.sessionManager.setKeyboardUp(sessionId, imeVisible)
    }

    // The system's furniture along the top edge, which both the terminal and anything floating
    // over it have to keep clear of: the status bar while it is there, and the camera cut-out when
    // it is not — in landscape that hole sits on a short edge, where it would eat the first
    // characters of every line. With a fixed title bar there is nothing to do, because the bar is
    // the Scaffold's and has already made the room.
    val topFurniture: Modifier = when {
        !barAutoHide  -> Modifier
        hideStatusBar -> Modifier.windowInsetsPadding(WindowInsets.displayCutout)
        else          -> Modifier.windowInsetsPadding(
            WindowInsets.statusBars.only(WindowInsetsSides.Top)
        )
    }

    // How much of the terminal the retracting bar lies over. Measured rather than assumed, and
    // then less the strip the two share: the bar brings its own top inset (TopAppBar's default)
    // and the terminal has the same one from `topFurniture`, so that part covers nothing and
    // cancels out. What remains is fed to the view model, which starts the first prompt below it.
    val density = LocalDensity.current
    var titleBarHeightPx by remember { mutableIntStateOf(0) }
    val sharedTopInsetPx = when {
        !barAutoHide  -> 0
        hideStatusBar -> WindowInsets.displayCutout.getTop(density)
        else          -> WindowInsets.statusBars.getTop(density)
    }
    val titleBarOverlapPx = (titleBarHeightPx - sharedTopInsetPx).coerceAtLeast(0).toFloat()

    val titleBar: @Composable () -> Unit = {
        TopAppBar(
            title = {
                Text(
                    title.ifEmpty { currentSession?.hostLabel ?: stringResource(R.string.terminal_title_default) },
                    maxLines = 1
                )
            },
            navigationIcon = {
                // Back = send to background (don't disconnect)
                IconButton(onClick = { vm.background(); leave() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.action_back))
                }
            },
            actions = {
                // Disconnect button
                IconButton(onClick = { vm.disconnect(); leave() }) {
                    Icon(Icons.Default.Close, contentDescription = stringResource(R.string.terminal_disconnect_cd))
                }
                // The overflow goes last, where Android puts it, and holds what is worth knowing
                // rather than what is worth doing — one entry for now. Its contents are composed
                // when it opens, so what they read from the session is read then.
                IconButton(onClick = { menuOpen = true }) {
                    Icon(Icons.Default.MoreVert, contentDescription = stringResource(R.string.terminal_more_cd))
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.connection_title)) },
                        // Nothing to show until the handshake is over, and a panel of question
                        // marks would be worse than an entry that is plainly not ready yet.
                        enabled = vm.negotiated() != null,
                        onClick = { menuOpen = false; connectionPanelUp = true },
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                // Opaque on purpose: over a terminal a translucent bar makes both itself and the
                // text under it unreadable.
                containerColor = MaterialTheme.colorScheme.surface,
            ),
        )
    }

    // OSC 52: the host asking to put text on the clipboard. Three gates stand between the request
    // and the clipboard, and none of them is in the parser:
    //
    //  - the **host's** own switch, which the ViewModel applies before anything reaches here;
    //  - **RESUMED**, so a session running in the background cannot do it. The sessions outlive
    //    this screen and keep parsing, which is exactly why this is tied to the lifecycle and not
    //    to the composition, and why nothing is buffered: an event nobody is there for is dropped;
    //  - the **lock gate**, because the screen being covered is not somebody looking at it.
    //
    // And it is never silent: the message names what happened and carries the way to stop it.
    val snackbarHostState = remember { SnackbarHostState() }
    // From the view tree rather than by casting the context: the cast is the usual way and it
    // works until something wraps the context, and then the whole feature is simply silent.
    val lifecycleOwner = rootView.findViewTreeLifecycleOwner() ?: ctx as? LifecycleOwner
    val clipboardWritten = stringResource(R.string.terminal_clipboard_from_host)
    val clipboardDisable = stringResource(R.string.terminal_clipboard_disable)
    LaunchedEffect(lifecycleOwner, sessionId) {
        val lifecycle = lifecycleOwner?.lifecycle ?: return@LaunchedEffect
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            vm.clipboardFromHost.collect { text ->
                if (app.lockGateUp) return@collect
                val cb = ctx.getSystemService(android.content.Context.CLIPBOARD_SERVICE)
                        as android.content.ClipboardManager
                cb.setPrimaryClip(android.content.ClipData.newPlainText("terminal", text))
                val answer = snackbarHostState.showSnackbar(
                    message = clipboardWritten,
                    actionLabel = clipboardDisable,
                    duration = SnackbarDuration.Long,
                )
                if (answer == SnackbarResult.ActionPerformed) vm.refuseClipboardFromHost()
            }
        }
    }

    // A forwarding rule that did not open: said once, here, where the session was asked for.
    ForwardNotice(
        outcomes = vm.forwards.collectAsState().value,
        snackbarHostState = snackbarHostState,
        onShown = vm::forwardsReported,
    )

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        // The Scaffold's own insets are zero because the terminal takes them itself, row by
        // measured row — so the snackbar has to be given the ones it needs, or it sits under the
        // navigation bar and behind the keyboard. Same bottom inset the terminal uses.
        snackbarHost = {
            SnackbarHost(
                snackbarHostState,
                modifier = Modifier.windowInsetsPadding(
                    WindowInsets.ime.union(WindowInsets.navigationBars)
                        .only(WindowInsetsSides.Bottom)
                ),
            )
        },
        // Fixed: the bar is the Scaffold's, and the terminal starts below it, exactly as before.
        // Auto-hiding: the Scaffold has no top bar at all and the terminal owns the whole height,
        // with the bar drawn over it further down.
        topBar = { if (!barAutoHide) titleBar() },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            // Bottom padding = max(IME, navigation bar): with the keyboard up the IME
            // inset wins (as before); when the extra-key bar is pinned with the keyboard
            // closed, the navigation-bar inset keeps that bar clear of the system bar.
            Column(
                Modifier
                    .fillMaxSize()
                    // Keep the grid inside the visible display, including waterfall edges.
                    // This handles devices with bezel-covered pixels. Apply before
                    // measuring TerminalView so its SSH column count uses the safe width.
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)
                    )
                    .windowInsetsPadding(
                        WindowInsets.ime.union(WindowInsets.navigationBars)
                            .only(WindowInsetsSides.Bottom)
                    )
                    .then(topFurniture)
            ) {
                // Terminal view
                AndroidView(
                    factory = { factoryCtx ->
                        TerminalView(factoryCtx).also { view ->
                            view.emulator             = vm.emulatorFlow.value
                            view.fontSizeSp            = fontSize.toFloat()
                            view.invertScroll          = invertScroll
                            view.doubleTapAction       = doubleTapAction
                            view.keepScreenOn          = keepScreenOn
                            view.lightScheme           = terminalLight
                            view.onInput              = sendInput
                            view.onResize             = { cols, rows -> vm.onTerminalSize(cols, rows) }
                            view.onSelectionModeChanged = { active -> inSelectionMode = active }
                            view.onSelectionBandChanged = { band -> selectionBand = band }
                            view.onTapConfirmed        = { barTick++; barShown = true }
                            view.tapAsClick            = tapAsClick
                            vm.onNeedsRedraw           = { view.postInvalidate() }
                            terminalView               = view
                        }
                    },
                    update = { view ->
                        view.emulator             = emulator
                        view.fontSizeSp            = fontSize.toFloat()
                        view.invertScroll          = invertScroll
                        view.doubleTapAction       = doubleTapAction
                        view.keepScreenOn          = keepScreenOn
                        view.lightScheme           = terminalLight
                        view.onInput              = sendInput
                        view.onResize             = { cols, rows -> vm.onTerminalSize(cols, rows) }
                        view.onSelectionModeChanged = { active -> inSelectionMode = active }
                        view.onSelectionBandChanged = { band -> selectionBand = band }
                        view.onTapConfirmed        = { barTick++; barShown = true }
                        view.tapAsClick            = tapAsClick
                        vm.onNeedsRedraw           = { view.postInvalidate() }
                        terminalView               = view
                        // Without asking for the keyboard: this assignment is also how the
                        // mode is put back onto a view built on the way back from the background.
                        view.setWordMode(wordMode, askForKeyboard = false)
                        // Re-read on every recomposition, not inside onResize: the bar is measured
                        // a frame after the terminal, and no resize follows to ask again.
                        vm.rowsUnderTitleBar =
                            if (barAutoHide) view.rowsCovering(titleBarOverlapPx) else 0
                        view.postInvalidate()
                    },
                    onRelease = {
                        // onNeedsRedraw captures the view, so it has to go too
                        terminalView     = null
                        vm.onNeedsRedraw = null
                    },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(if (terminalLight) Color.White else Color.Black)
                        .padding(horizontal = 4.dp),
                )

                // Tab chips. Many hosts -> one tab per host (tap a multi-session host
                // for a numbered popup); a single host with siblings -> per-session tabs.
                if (shellHostGroups.size > 1) {
                    HostTabRow(
                        hostGroups = shellHostGroups,
                        currentId  = sessionId,
                        onSwitch   = onSwitchSession,
                    )
                } else if (allShellSessions.size > 1) {
                    SessionTabRow(
                        sessions       = allShellSessions,
                        currentId      = sessionId,
                        onSwitch       = onSwitchSession,
                    )
                }

                // History suggestion chips — when keyboard is open and there are suggestions,
                // or always when sticky mode is enabled (to prevent terminal resizing)
                val suggestionsBarSticky by vm.suggestionsBarSticky.collectAsState()
                // Paused in word mode: the keyboard shows its own suggestion strip there, and
                // ours would compete with it. Emptying the list rather than hiding the row keeps
                // sticky mode's promise — reserved height, so the terminal doesn't resize.
                val shownSuggestions = if (wordMode) emptyList() else suggestions
                if (imeVisible && (shownSuggestions.isNotEmpty() || suggestionsBarSticky)) {
                    SuggestionRow(
                        suggestions = shownSuggestions,
                        sticky = suggestionsBarSticky,
                        onSelect = { cmd ->
                            val currentInput = vm.getCurrentInputForCompletion()
                            if (currentInput.isNotEmpty() && cmd.startsWith(currentInput)) {
                                // Complete in place: send only the remaining suffix
                                sendInput(cmd.removePrefix(currentInput).toByteArray(Charsets.UTF_8))
                            } else {
                                // Fallback: clear line and retype full command
                                sendInput(byteArrayOf(0x15))
                                sendInput(cmd.toByteArray(Charsets.UTF_8))
                            }
                        },
                    )
                }

                // Extra key bar — when the soft keyboard is open, or pinned to stay put.
                // On a TV, suppress it while the soft keyboard shows (it would just overlap).
                // Also while the tap is being diverted, keyboard or no keyboard: the way back
                // lives on this bar, and a bar that goes away with the keyboard would take it.
                if ((imeVisible || extraBarPinned || divertingTap) && !(isTv && imeVisible)) {
                    ExtraKeyBar(
                        bar   = extraBar,
                        bars  = allExtraBars,
                        onSelectBar = { vm.selectExtraBar(it) },
                        state = ExtraBarState(
                            ctrlActive       = ctrlActive,
                            altActive        = altActive,
                            wordMode         = wordMode,
                            pinned           = extraBarPinned,
                            tapAsClick       = tapAsClick,
                            mouseWanted      = mouseWanted,
                            keyboardVisible  = imeVisible,
                            onCtrlToggle     = { ctrlActive = !ctrlActive },
                            onAltToggle      = { altActive  = !altActive  },
                            onWordModeToggle = {
                                // The view first, so the IME is restarted by the press itself.
                                terminalView?.setWordMode(!wordMode, askForKeyboard = true)
                                vm.setWordMode(!wordMode)
                            },
                            onPinToggle      = { vm.toggleExtraBarPinned() },
                            onKeyboardToggle = {
                                // The title bar comes back with it. While the tap is a click it
                                // has no other way back, and the two are the same wish: give me
                                // the furniture again for a moment.
                                barTick++
                                barShown = true
                                if (imeVisible) hideKeyboard(rootView)
                                else terminalView?.showKeyboard()
                            },
                            onTapClickToggle = { vm.setTapAsClick(!tapAsClick) },
                            onDisconnect     = { vm.disconnect(); leave() },
                            onKey            = { bytes -> sendInput(bytes) },
                            cursorKeys       = { vm.cursorKeyBytes(it) },
                        ),
                    )
                }
            }

            // The title bar, drawn over the terminal's top rows instead of pushing them down, so
            // the grid never changes size and the remote program never sees a resize. Suppressed in
            // selection mode, where the tap means "dismiss the selection" and the selection bar is
            // already in this corner.
            if (barAutoHide) {
                AnimatedVisibility(
                    visible = barShown && !inSelectionMode,
                    enter = slideInVertically { -it },
                    exit = slideOutVertically(
                        animationSpec = tween(TITLE_BAR_RETRACT_MS, easing = FastOutSlowInEasing),
                    ) { -it },
                    modifier = Modifier.align(Alignment.TopCenter),
                ) {
                    Box(
                        Modifier
                            // How tall the bar is, which is how much terminal it hides.
                            .onSizeChanged { titleBarHeightPx = it.height }
                            .pointerInput(Unit) {
                                // Watched on the Initial pass and never consumed, so the bar's own
                                // buttons still get their taps; a finger down here only suspends
                                // the countdown that would take the bar away.
                                awaitPointerEventScope {
                                    while (true) {
                                        val event = awaitPointerEvent(PointerEventPass.Initial)
                                        barHeld = event.changes.any { it.pressed }
                                    }
                                }
                            }
                    ) { titleBar() }
                }
            }

            // Contact lost, and still trying. The one thing a synchronised screen owes whoever is
            // looking at it: a terminal nothing is arriving at looks exactly like a terminal with
            // nothing to say, and without this line the difference is invisible for as long as the
            // transport is willing to wait. It appears by itself and goes by itself.
            //
            // Placed where the error overlays are placed, a quarter from the top, and for both of
            // the reasons that position exists. At the top it landed on the front camera of the
            // first tablet it was tried on — the same strip that put the selection bar under a
            // camera once — and at the true centre the soft keyboard can cover it, since the
            // terminal does not always give the keyboard its space back.
            if (outOfContact >= OUT_OF_CONTACT_AFTER_S) {
                val sinceLabel = if (outOfContact < 60) {
                    stringResource(R.string.terminal_no_contact_seconds, outOfContact)
                } else {
                    stringResource(R.string.terminal_no_contact_minutes, outOfContact / 60)
                }
                Box(Modifier.fillMaxSize(), contentAlignment = BiasAlignment(0f, -0.5f)) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer,
                        shape = MaterialTheme.shapes.small,
                        shadowElevation = 4.dp,
                    ) {
                        Text(
                            sinceLabel,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }
            }

            // Selection action bar — floats over the terminal while a selection is held.
            if (inSelectionMode) {
                val strCopied    = stringResource(R.string.action_copied)
                val strSelection = stringResource(R.string.terminal_copy_selection)
                val strAll       = stringResource(R.string.terminal_copy_all)
                val strPaste     = stringResource(R.string.terminal_paste_cd)
                // Reading the clip *description* (mime type), not its contents, so this does
                // not fire the system clipboard-access notification — only the paste tap,
                // which reads the actual text, does. Evaluated when the bar appears.
                val cbCheck = ctx.getSystemService(android.content.Context.CLIPBOARD_SERVICE)
                        as android.content.ClipboardManager
                val hasClipText = cbCheck.hasPrimaryClip() &&
                    cbCheck.primaryClipDescription?.let {
                        it.hasMimeType(android.content.ClipDescription.MIMETYPE_TEXT_PLAIN) ||
                        it.hasMimeType(android.content.ClipDescription.MIMETYPE_TEXT_HTML)
                    } == true
                // It follows the selection, the way a text field's own toolbar does: resting on
                // the selection's upper edge, and dropping below its lower one when there is not
                // the room above. That second case is the one that was wrong — a selection near
                // the top of the screen left the bar under the status bar and, on a phone whose
                // camera sits in that strip, under the camera, while it covered the very text it
                // was offering to copy.
                //
                // It keeps the top alignment and moves by an offset, clamped to the terminal's
                // own height: sending it to the bottom of the screen instead was tried first and
                // the jump across the extra-key bar read as a glitch. Comparing the offset
                // against the band works because the bar carries the same top inset as the
                // terminal, so the two share an origin.
                val band = selectionBand
                val barOffsetPx = if (band == null) 0 else {
                    val above = band.top - selectionBarHeight
                    (if (above >= 0f) above else band.bottom).toInt()
                        .coerceIn(0, (band.viewHeight - selectionBarHeight).coerceAtLeast(0))
                }
                SelectionBar(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .then(topFurniture)
                        // Measured inside the inset, so this is the band of terminal the bar
                        // actually covers — which is what the selection is compared against.
                        .onSizeChanged { selectionBarHeight = it.height }
                        .offset { IntOffset(0, barOffsetPx) }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    labelCopySelection = strSelection,
                    labelCopyAll       = strAll,
                    onCopySelection = {
                        val text = terminalView?.getSelectedText() ?: ""
                        if (text.isNotEmpty()) {
                            val cb = ctx.getSystemService(android.content.Context.CLIPBOARD_SERVICE)
                                    as android.content.ClipboardManager
                            cb.setPrimaryClip(android.content.ClipData.newPlainText("terminal", text))
                            android.widget.Toast.makeText(ctx, strCopied, android.widget.Toast.LENGTH_SHORT).show()
                        }
                        terminalView?.exitSelectionMode()
                    },
                    onCopyAll = {
                        val text = terminalView?.getAllText() ?: ""
                        if (text.isNotEmpty()) {
                            val cb = ctx.getSystemService(android.content.Context.CLIPBOARD_SERVICE)
                                    as android.content.ClipboardManager
                            cb.setPrimaryClip(android.content.ClipData.newPlainText("terminal", text))
                            android.widget.Toast.makeText(ctx, strCopied, android.widget.Toast.LENGTH_SHORT).show()
                        }
                        terminalView?.exitSelectionMode()
                    },
                    labelPaste = if (hasClipText) strPaste else null,
                    onPaste = if (hasClipText) {
                        {
                            val cb = ctx.getSystemService(android.content.Context.CLIPBOARD_SERVICE)
                                    as android.content.ClipboardManager
                            val pasteText = cb.primaryClip?.getItemAt(0)?.coerceToText(ctx)?.toString()
                            if (!pasteText.isNullOrEmpty()) sendInput(pasteText.toByteArray(Charsets.UTF_8))
                            terminalView?.exitSelectionMode()
                        }
                    } else null,
                )
            }

            // State overlays
            when (val s = state) {
                is ConnectionState.Connecting      -> LoadingOverlay(stringResource(R.string.terminal_connecting))
                is ConnectionState.PasswordPrompt  -> PasswordDialog(
                    hostname      = s.hostname,
                    wrongPassword = s.wrongPassword,
                    banner        = s.banner,
                    onConfirm     = vm::submitPassword,
                    onDismiss     = { vm.submitPassword(""); leave() },
                )
                is ConnectionState.HostKeyPrompt   -> HostKeyDialog(
                    hostname    = s.hostname,
                    fingerprint = s.fingerprint,
                    changed     = s.changed,
                    onAccept    = { vm.acceptHostKey() },
                    onReject    = { vm.rejectHostKey() },
                )
                is ConnectionState.MoshFailed      -> MoshFailedDialog(
                    reason     = s.reason,
                    detail     = s.detail,
                    onCarryOn  = { vm.carryOnOverSsh() },
                    onLeave    = { vm.leaveAfterMoshFailed(); leave() },
                )
                is ConnectionState.Error           -> ErrorOverlay(message = s.message, detail = s.detail, onBack = onBack)
                is ConnectionState.Disconnected    -> DisconnectedOverlay(
                    summary = s.summary,
                    detail  = s.detail,
                    onClose = { vm.disconnect(); leave() },
                )
                is ConnectionState.Connected       -> { /* normal */ }
            }
        }
    }

    if (connectionPanelUp) {
        val settled = vm.negotiated()
        if (settled == null) connectionPanelUp = false
        else ConnectionPanel(
            negotiated = settled,
            overMosh   = vm.moshInUse,
            onDismiss  = { connectionPanelUp = false },
        )
    }

    // Attach on first composition. The connection itself is started by the first
    // terminal-size measurement (vm.onTerminalSize) so the PTY opens at the real
    // width; this only arms a fallback in case that measurement is slow to arrive.
    LaunchedEffect(sessionId) {
        vm.attach(sessionId)
        delay(400)
        vm.connectWithDefaultsIfPending()
    }

    // Auto-navigate back when the remote shell exits cleanly
    LaunchedEffect(Unit) {
        vm.navBack.collect { leave() }
    }

    // Dismiss keyboard on screen exit — unless we're just switching to a
    // sibling tab, in which case the incoming screen keeps the keyboard up.
    val view = LocalView.current
    DisposableEffect(Unit) {
        onDispose {
            if (app.sessionManager.switchingTab) {
                app.sessionManager.switchingTab = false
            } else {
                hideKeyboard(view)
            }
        }
    }
}

@Composable
private fun SessionTabRow(
    sessions: List<SessionManager.ActiveSession>,
    currentId: String,
    onSwitch: (String) -> Unit,
) {
    // Browser-style tabs: rounded only at the top so each tab reads as a
    // little "page tab" sitting under the terminal. The active tab is filled
    // (surface, matching the terminal) with bold primary text; the inactive
    // ones are flat and dim with a thin outline so they look recessed.
    val tabShape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 4.dp)
            .padding(top = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        sessions.forEachIndexed { index, session ->
            val selected = session.id == currentId
            Box(
                modifier = Modifier
                    .clip(tabShape)
                    .background(
                        if (selected) MaterialTheme.colorScheme.surface
                        else MaterialTheme.colorScheme.surfaceVariant
                    )
                    .then(
                        if (selected) Modifier
                        else Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, tabShape)
                    )
                    .clickable(enabled = !selected) { onSwitch(session.id) }
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text       = "#${index + 1}",
                    fontSize   = 12.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                    color      = if (selected) MaterialTheme.colorScheme.primary
                                 else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                )
            }
        }
    }
}

/**
 * Cross-host tab bar: one tab per host. Tapping a host with a single session jumps
 * straight to it; a host with several sessions expands an in-layout numbered picker
 * ABOVE the tabs (an inline row, not a focus-stealing popup — so the soft keyboard
 * stays up and nothing shifts) to choose which session to open.
 */
@Composable
private fun HostTabRow(
    hostGroups: List<List<SessionManager.ActiveSession>>,
    currentId: String,
    onSwitch: (String) -> Unit,
) {
    val tabShape  = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)
    val pillShape = RoundedCornerShape(8.dp)
    var expandedHostId by remember { mutableStateOf<Long?>(null) }
    val expandedGroup = hostGroups.find { it.first().hostId == expandedHostId }

    Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant)) {
        // Numbered session picker for the expanded multi-session host, drawn above the
        // tabs so it reads as opening "upward" from the host tab that spawned it.
        if (expandedGroup != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                expandedGroup.forEachIndexed { index, session ->
                    val here = session.id == currentId
                    Box(
                        modifier = Modifier
                            .clip(pillShape)
                            .background(
                                if (here) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                else MaterialTheme.colorScheme.surface
                            )
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, pillShape)
                            .clickable {
                                expandedHostId = null
                                if (!here) onSwitch(session.id)
                            }
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text       = "#${index + 1}",
                            fontSize   = 12.sp,
                            fontWeight = if (here) FontWeight.Bold else FontWeight.Normal,
                            color      = if (here) MaterialTheme.colorScheme.primary
                                         else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 4.dp)
                .padding(top = 3.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            hostGroups.forEach { group ->
                val selected = group.any { it.id == currentId }
                val expanded = group.first().hostId == expandedHostId
                val label    = group.first().hostLabel
                val color    = if (selected) MaterialTheme.colorScheme.primary
                               else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                Box(
                    modifier = Modifier
                        .clip(tabShape)
                        .background(
                            if (selected) MaterialTheme.colorScheme.surface
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                        .then(
                            if (selected) Modifier
                            else Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, tabShape)
                        )
                        .clickable {
                            if (group.size == 1) {
                                expandedHostId = null
                                if (group[0].id != currentId) onSwitch(group[0].id)
                            } else {
                                // toggle the picker for this host
                                expandedHostId = if (expanded) null else group.first().hostId
                            }
                        }
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text       = label,
                            fontSize   = 12.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            color      = color,
                            maxLines   = 1,
                            overflow   = TextOverflow.Ellipsis,
                            modifier   = Modifier.widthIn(max = 120.dp),
                        )
                        if (group.size > 1) {
                            Text(
                                text       = " (${group.size})",
                                fontSize   = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                color      = color,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SuggestionRow(suggestions: List<String>, sticky: Boolean, onSelect: (String) -> Unit) {
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .then(if (sticky) Modifier.heightIn(min = 40.dp) else Modifier),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 1.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        items(suggestions) { cmd ->
            Box(
                modifier = Modifier
                    .widthIn(max = 220.dp)
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(50))
                    .clickable { onSelect(cmd) }
                    .padding(horizontal = 10.dp, vertical = 3.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    cmd,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@Composable
private fun LoadingOverlay(message: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Surface(color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f), shape = MaterialTheme.shapes.medium) {
            Row(Modifier.padding(24.dp), verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(Modifier.size(24.dp))
                Spacer(Modifier.width(16.dp))
                Text(message)
            }
        }
    }
}

@Composable
private fun PasswordDialog(
    hostname: String,
    wrongPassword: Boolean = false,
    banner: String? = null,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var password by remember(wrongPassword) { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.password_dialog_title, hostname)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Above the field, because a banner is read before typing or not at all.
                if (!banner.isNullOrBlank()) ServerBanner(banner)
                if (wrongPassword) {
                    Text(
                        stringResource(R.string.password_auth_failed),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text(stringResource(R.string.password_field_label)) },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Go),
                    keyboardActions = KeyboardActions(onGo = { onConfirm(password) }),
                    singleLine = true,
                    isError = wrongPassword,
                    trailingIcon = {
                        TextButton(onClick = { passwordVisible = !passwordVisible }) {
                            Text(
                                if (passwordVisible) stringResource(R.string.action_hide)
                                else stringResource(R.string.action_show)
                            )
                        }
                    },
                )
            }
        },
        confirmButton = {
            OutlinedButton(onClick = { onConfirm(password) }) {
                Text(stringResource(R.string.action_connect))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}

/**
 * Mosh was asked for and could not be started: what went wrong, and the two things that can be
 * done about it.
 *
 * There is no third option and no silent one. The switch is per host and explicit, so falling back
 * to SSH without a word would be answering a question nobody asked — and three of the four causes
 * are on the server, where only the person reading this can do anything about them.
 */
@Composable
private fun MoshFailedDialog(
    reason: MoshUnavailable.Reason,
    detail: String?,
    onCarryOn: () -> Unit,
    onLeave: () -> Unit,
) {
    AlertDialog(
        // Not dismissible by tapping outside: the session is waiting for an answer, and there is
        // no sensible default to give it.
        onDismissRequest = {},
        title = { Text(stringResource(R.string.mosh_failed_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    stringResource(
                        when (reason) {
                            MoshUnavailable.Reason.NotInstalled -> R.string.mosh_failed_not_installed
                            MoshUnavailable.Reason.LocaleNotUtf8 -> R.string.mosh_failed_locale
                            MoshUnavailable.Reason.NoConnectLine -> R.string.mosh_failed_no_answer
                            MoshUnavailable.Reason.NoUdpAnswer -> R.string.mosh_failed_no_udp
                        }
                    )
                )
                // What the server actually said, for the one case where that is the diagnosis.
                // Selectable rather than copied by a button: it is short, and the dialog already
                // has two buttons that matter more. The handover line never reaches here — the
                // session key is taken out of it before anything else happens to the text.
                if (!detail.isNullOrBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = MaterialTheme.shapes.extraSmall,
                    ) {
                        SelectionContainer {
                            Text(
                                detail,
                                modifier = Modifier
                                    .heightIn(max = 160.dp)
                                    .verticalScroll(rememberScrollState())
                                    .padding(8.dp),
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = monoFont(),
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            OutlinedButton(onClick = onCarryOn) { Text(stringResource(R.string.mosh_action_carry_on)) }
        },
        dismissButton = {
            TextButton(onClick = onLeave) { Text(stringResource(R.string.mosh_action_leave)) }
        },
    )
}

@Composable
private fun HostKeyDialog(
    hostname: String,
    fingerprint: String,
    changed: Boolean,
    onAccept: () -> Unit,
    onReject: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onReject,
        // A host being introduced and the host we pinned offering a different key are not the
        // same question, and until now they were the same dialog. The second one is the only
        // place in the app where red is the right colour: it is the one check that says the
        // server is the server, and it has just failed.
        title = { Text(stringResource(if (changed) R.string.hostkey_changed_title else R.string.hostkey_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (changed) {
                    Text(
                        stringResource(R.string.hostkey_changed_warning),
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(stringResource(R.string.hostkey_changed_explain), style = MaterialTheme.typography.bodySmall)
                }
                Text(stringResource(R.string.hostkey_terminal_host, hostname))
                Text(stringResource(R.string.hostkey_terminal_fingerprint))
                Text(fingerprint, style = MaterialTheme.typography.bodySmall)
                Text(stringResource(R.string.hostkey_terminal_trust_question))
            }
        },
        confirmButton = {
            // What the button does, rather than how to feel about it: accepting a changed key
            // replaces the one that was pinned, and that is the part worth knowing before tapping.
            OutlinedButton(onClick = onAccept) {
                Text(stringResource(if (changed) R.string.hostkey_changed_accept else R.string.action_trust))
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onReject,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.error)),
            ) { Text(stringResource(R.string.action_reject)) }
        },
    )
}

@Composable
private fun ErrorOverlay(message: String, detail: String?, onBack: () -> Unit) {
    // Sit high (≈¼ from the top), not centred: on some devices the terminal keyboard stays up
    // and would hide the expanded Details if the box were centred.
    Box(Modifier.fillMaxSize(), contentAlignment = BiasAlignment(0f, -0.5f)) {
        Surface(color = MaterialTheme.colorScheme.errorContainer, shape = MaterialTheme.shapes.medium) {
            ProblemContent(
                title        = stringResource(R.string.terminal_connection_failed),
                summary      = message,
                detail       = detail,
                primaryLabel = stringResource(R.string.action_go_back),
                onPrimary    = onBack,
                modifier     = Modifier.padding(24.dp),
            )
        }
    }
}

@Composable
private fun SelectionBar(
    labelCopySelection: String,
    labelCopyAll: String,
    onCopySelection: () -> Unit,
    onCopyAll: () -> Unit,
    modifier: Modifier = Modifier,
    // Paste is offered here too (issue #9), a placement common in terminal apps. It pastes the
    // device clipboard at the cursor, not the current selection — a different layer, but
    // the placement users already expect. Shown only when the caller passes both, i.e.
    // when the clipboard actually holds text.
    labelPaste: String? = null,
    onPaste: (() -> Unit)? = null,
) {
    Surface(
        modifier       = modifier,
        color          = MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 4.dp,
        shadowElevation = 4.dp,
        shape          = MaterialTheme.shapes.medium,
    ) {
        Row(
            modifier              = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment     = Alignment.CenterVertically,
        ) {
            // "Copy all" used to sit right next to "Copy selection" with the same look and
            // the same first word, and got tapped by mistake. The two everyday actions keep
            // their plain style; the rare one goes last, after a gap, smaller and dimmer.
            TextButton(onClick = onCopySelection) { Text(labelCopySelection) }
            if (labelPaste != null && onPaste != null) {
                TextButton(onClick = onPaste) { Text(labelPaste) }
            }
            Spacer(Modifier.width(10.dp))
            TextButton(
                onClick = onCopyAll,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurfaceVariant),
            ) { Text(labelCopyAll, style = MaterialTheme.typography.labelMedium) }
        }
    }
}

@Composable
private fun DisconnectedOverlay(summary: String?, detail: String?, onClose: () -> Unit) {
    // See ErrorOverlay: high, not centred, so expanded Details clear a still-open keyboard.
    Box(Modifier.fillMaxSize(), contentAlignment = BiasAlignment(0f, -0.5f)) {
        Surface(color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f), shape = MaterialTheme.shapes.medium) {
            ProblemContent(
                title        = stringResource(R.string.terminal_disconnected),
                summary      = summary,
                detail       = detail,
                primaryLabel = stringResource(R.string.action_close),
                onPrimary    = onClose,
                modifier     = Modifier.padding(24.dp),
            )
        }
    }
}
