package com.sshborg.data.terminal

import com.sshborg.data.ssh.MoshBootstrap
import com.sshborg.mosh.MoshCrypto
import com.sshborg.mosh.MoshProtocolException
import com.sshborg.mosh.MoshTransport
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.io.IOException
import java.net.Inet4Address
import java.net.InetSocketAddress
import java.net.SocketAddress
import java.nio.ByteBuffer
import java.nio.channels.DatagramChannel
import java.nio.channels.SelectionKey
import java.nio.channels.Selector
import java.util.concurrent.ConcurrentLinkedQueue

/**
 * The terminal's bytes over mosh: [MoshTransport] with a socket and a clock around it.
 *
 * Everything the protocol decides is in [MoshTransport], which owns no socket and no thread so
 * that it can be driven by a test with a clock it controls. This is the other half: the loop that
 * asks it what to send, puts it on the wire, waits for an answer or for the next deadline, and
 * hands what arrives back. There is nothing of Android in here either, which is what lets the
 * whole thing be gated from the JVM against a real `mosh-server`.
 *
 * ### Why the loop lives here and not in the screen's ViewModel
 *
 * [SshTerminalTransport] reads when somebody is reading, and that is enough: nothing is lost while
 * the terminal is in the background because TCP holds what arrives. Mosh has no such place to put
 * anything. The session exists only for as long as we keep answering — three seconds of heartbeat
 * at a time — so the loop has to outlive the screen, and in particular the ViewModel, which is
 * recreated by a mere switch between sibling tabs. It therefore runs in a scope this object owns,
 * started by [start] and ended by [close], which is to say for exactly as long as the session is
 * in the [com.sshborg.service.SessionManager]. That is also exactly as long as the foreground
 * service lives, so the process stays alive and the Wi-Fi radio stays out of power-save without
 * anything new being asked of either. See [survivesUnattended], which is the declaration of this.
 *
 * Because the loop runs whether or not anybody is reading, the bytes have to go somewhere when
 * nobody is: [unattendedSink], which is the session's own emulator. They are applied rather than
 * queued on purpose — a program left running in the background would otherwise pile up frames
 * without limit, where the emulator has a bounded scrollback and is the thing that will be shown
 * when the user comes back.
 *
 * ### What the socket is for
 *
 * Roaming, which is the whole feature, is the server's doing: it adopts whatever address it hears
 * an authentic packet from. The client's half is smaller but not nothing — it changes its own
 * local port when nothing has made it there and back for [MoshTransport.PORT_HOP_INTERVAL], and
 * when a send fails outright, which is what a Wi-Fi interface going away looks like from here. The
 * old sockets stay readable for [RETIRED_SOCKET_GRACE] afterwards, because an answer to what was
 * sent from them is still on its way.
 */
class MoshTerminalTransport(
    bootstrap: MoshBootstrap,
    /**
     * How long to keep trying while nothing at all comes back, before calling the session lost.
     *
     * The caller derives it from the one figure a person actually sets — how long the *server*
     * keeps the session — and always comes out five minutes short of it; `MoshPatience` holds the
     * arithmetic and the reason. Short of it because the server is the one holding the shell:
     * outliving it would mean saying "still trying" about something that has already exited.
     *
     * Why there is a limit at all, rather than mosh's own client behaviour of trying for ever: a
     * terminal that cannot be reached and never says so is a photograph with nothing to explain
     * it. We now have somewhere to say it — the terminal shows how long contact has been lost —
     * so the limit is no longer a workaround, only the point past which a screen stops being
     * anybody's.
     */
    private val silenceLimitMs: Long = SILENCE_LIMIT,
    private val clock: () -> Long = { System.nanoTime() / 1_000_000 },
    /**
     * The screen's recent pasts, so that a frame computed against one of them can be used instead
     * of thrown away. Null is the old behaviour: every such frame costs a round trip, which on a
     * link with latency in it was measured as half a second a keystroke.
     */
    private val past: ScreenPast? = null,
    /** Where host bytes go while no [read] is attached: the session's own emulator. */
    private val unattendedSink: (ByteArray, Int) -> Unit,
) : TerminalTransport {

    /**
     * Where the server is. The port is the one it printed; the address is the one SSH used, which
     * is all the handover gives us and all the stock client uses either.
     *
     * Resolved here, so this must be constructed off the main thread — as the bootstrap that
     * precedes it already has to be, being an SSH round trip.
     *
     * One limit, inherited from the handover saying nothing about the address: `mosh-server -s`
     * binds to the address the SSH connection arrived on, so a host with several addresses whose
     * first one is not the one SSH ended up using would leave us talking to a port nobody is
     * listening on. It looks like a blocked path, which is reported, and the cure is to name the
     * address in the host instead of the name. The stock client avoids it by resolving the name
     * itself and then ssh-ing to the address; we cannot, because the SSH session is not ours to
     * re-dial by the time the question arises.
     */
    private val peer: InetSocketAddress = InetSocketAddress(bootstrap.host, bootstrap.port)

    private val mosh = MoshTransport(
        MoshCrypto.fromPrintableKey(bootstrap.key),
        object : MoshTransport.Listener {
            override fun onHostBytes(bytes: ByteArray) {
                // Handed over, not applied: see [toScreen].
                enqueueScreen(ToScreen.Bytes(bytes, clock()))
            }

            override fun onStateReached(number: Long) {
                if (past == null) return
                enqueueScreen(ToScreen.Keep(number))
                // The loop's own tally of what the screen can be put back to. It cannot ask the
                // screen directly: the answer is needed here, on this thread, before the frame is
                // either used or thrown away, and the copies themselves are made over there.
                kept.addLast(number)
                while (kept.size > past.depth) kept.removeFirst()
            }

            override fun onReturnToState(number: Long): Boolean {
                if (past == null || number !in kept) return false
                enqueueScreen(ToScreen.Restore(number))
                // Everything after it never happened.
                while (kept.isNotEmpty() && kept.last() != number) kept.removeLast()
                return true
            }
            /**
             * The far end saying how big it thinks the terminal is. Nothing here to obey — we
             * decide that and have already said so — but it is the **acknowledgement**, and that
             * is worth something: from this point every frame is painted for the shape we hold,
             * so a line leaving the screen is history again rather than somebody else's repaint.
             *
             * It arrives in the right place of its own accord. Mosh puts its new size in the
             * instruction *before* the one carrying the frame's bytes, so this lands in the
             * screen's queue ahead of the first frame painted for us.
             */
            override fun onHostResize(width: Int, height: Int) {
                if (width != toldColumns || height != toldRows) return
                unconfirmedTallest = 0
                enqueueScreen(ToScreen.PaintingFor(height))
            }
        },
        mtu = if (peer.address is Inet4Address) MoshTransport.IPV4_MTU else MoshTransport.IPV6_MTU,
    )

    /**
     * Host bytes on their way to the screen, and deliberately not delivered on the loop's thread.
     *
     * That is not tidiness. Applying them means taking the emulator's lock, and the thing that
     * draws the screen holds that same lock for as long as a draw takes — tens of milliseconds on
     * a weak device, for a terminal a hundred columns wide. A loop blocked there is a loop that is
     * not acknowledging frames, and a server whose frame has not been acknowledged retransmits
     * instead of advancing. Measured on a LAN against a real server, with a draw of 20 ms every
     * 30: the median keystroke went from 17 ms to 31 ms and every other one to **270 ms**, with
     * the stale frames nearly doubled. Under SSH the same contention only slows a reader, which
     * TCP covers for; here it slows the protocol itself, which is the difference this whole class
     * exists to respect.
     *
     * One consumer, so the order the server sent them in is the order the screen gets them in.
     *
     * Bounded, and the bound is [screenBudget]. Unbounded was the right shape for a server that
     * behaves and the wrong one for a peer that does not: nothing here applies back pressure, so
     * a far end sending faster than a screen can be drawn was growing our heap with no ceiling at
     * all. The channel's own capacity is the second of the two, structural rather than counted.
     */
    private val toScreen = Channel<ToScreen>(TerminalBacklog.MAX_EVENTS)

    /** What is held for the screen: see [TerminalBacklog] for why going over ends the session. */
    private val screenBudget = TerminalBacklog()

    /**
     * The coroutine that applies what is queued for the screen, so the session can wait for it.
     *
     * A session is over when the screen has been told everything, not when the socket is shut.
     */
    private var screenJob: Job? = null

    private fun ToScreen.byteCount(): Int = if (this is ToScreen.Bytes) bytes.size else 0

    /**
     * Puts one event in the queue, or ends the session.
     *
     * Thrown rather than returned because every caller is a protocol callback with nothing
     * sensible to do about it, and because [pump]'s own wrapper already turns anything thrown out
     * of the loop into a lost session — which is what this is. The message carries the numbers:
     * it reaches the error dialog, and somebody reading it needs to know this was a ceiling and
     * not a network.
     */
    private fun enqueueScreen(message: ToScreen) {
        val count = message.byteCount()
        if (!screenBudget.reserve(count) || toScreen.trySend(message).isFailure) {
            screenBudget.release(count)
            throw IllegalStateException(
                "mosh: output waiting for the screen is over budget, ${screenBudget.describe()}",
            )
        }
    }

    /**
     * What the loop sends the screen's way, in the order the far end sent it.
     *
     * The order is the point. "Put the screen back as it was at 233, then draw this on top" only
     * means something if the two arrive that way round, and keeping a copy of the screen only
     * means something if it is taken when the bytes of that state have been applied and not
     * before. One consumer, one queue, no exceptions.
     */
    private sealed interface ToScreen {
        /** A run of host bytes, with the moment it arrived so the wait can be seen. */
        class Bytes(val bytes: ByteArray, val at: Long) : ToScreen
        class Keep(val state: Long) : ToScreen
        class Restore(val state: Long) : ToScreen
        class IgnoreRepaint(val lines: Int) : ToScreen
        class PaintingFor(val rows: Int) : ToScreen
        object Forget : ToScreen
    }

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val selector: Selector = Selector.open()

    /** Our local ports, newest last. Only the newest sends; all of them are read. */
    private val sockets = ArrayList<LocalPort>()

    private class LocalPort(val channel: DatagramChannel) {
        /** When we stopped sending from it; [Long.MAX_VALUE] while it is the one in use. */
        var retiredAt = Long.MAX_VALUE
    }

    /**
     * What the user has done, waiting to be handed to the state machine.
     *
     * [write] and [resize] are called from whatever thread the screen is on; [MoshTransport] is
     * single-threaded by design and expects to be touched only by the loop. A queue plus a
     * [Selector.wakeup] is the whole of the handover, and it costs nothing in latency: a keystroke
     * is not sent the instant it is noticed anyway, but [MoshTransport.SEND_MINDELAY] later, so
     * that a burst of them becomes one packet.
     */
    private val pending = ConcurrentLinkedQueue<Event>()

    private sealed interface Event {
        class Typed(val bytes: ByteArray) : Event
        class Resized(val columns: Int, val rows: Int) : Event
    }

    private val ended = CompletableDeferred<TerminalTransport.End>()
    private val firstContact = CompletableDeferred<Boolean>()

    /** The live reader, if the terminal is on screen. Written by [read], read by the loop. */
    @Volatile
    private var attached: ((ByteArray, Int) -> Unit)? = null

    @Volatile
    private var started = false

    @Volatile
    private var closing = false

    /** State numbers the screen can be put back to, newest last. Touched by the loop only. */
    private val kept = ArrayDeque<Long>()

    /**
     * The size the far end has been told, and therefore the shape its frames are painted for.
     * Zero until it has been told anything. Touched by the loop only, like [kept].
     */
    private var toldColumns = 0
    private var toldRows = 0

    /**
     * The tallest shape the far end may still be painting for, while it has not confirmed ours.
     * Zero once it has: it is then painting for [toldRows] and nothing is skewed. See
     * [applyResize].
     */
    private var unconfirmedTallest = 0

    @Volatile
    private var hopRequested = false

    private var lastHeard = 0L
    private var hops = 0
    private var protocolErrors = 0
    private var failedSends = 0

    /** How many times we have moved to a new local port. Diagnostic, and asserted on by the gate. */
    val localPortHops: Int get() = hops

    /** How many of our ports are still open: the one we send from, plus the retired ones. */
    val openLocalPorts: Int get() = sockets.size

    /**
     * Where we were trying to talk, in the words somebody needs to go and look: the port and the
     * address family, which is the half of it that gets forgotten. A firewall rule written for
     * IPv4 does nothing for a session SSH happened to make over IPv6, and `mosh-server -s` binds
     * to the family the SSH connection arrived on — so a path can be open and the session still
     * hear nothing.
     *
     * The address itself is deliberately not here. This goes in a dialog with a copy button, and
     * somebody's server address is not something to make easy to paste into an issue.
     */
    val peerDescription: String
        get() = "UDP port ${peer.port} over " + if (peer.address is Inet4Address) "IPv4" else "IPv6"

    /** The smoothed round-trip estimate, which is what the frame rate is derived from. */
    val roundTripMs: Int get() = mosh.timing.srtt.toInt()

    /** See [MoshTransport.staleFrames]: what a far end a state or two behind costs us. */
    val staleFrames: Int get() = mosh.staleFrames

    /** See [MoshTransport.returnedToState]: and what the screen's recent pasts save of it. */
    val framesSavedByGoingBack: Int get() = mosh.returnedToState

    @Volatile
    private var worstScreenWait = 0L
    private var framesApplied = 0

    /**
     * Datagrams let go of on purpose because the screen had not caught up.
     *
     * Worth a counter of its own: on a session that is going well it is zero, and a session where
     * it is not tells you the phone cannot draw as fast as the server is talking — which looks
     * like nothing else, and nothing else looks like it.
     */
    private var droppedWhileBehind = 0

    /**
     * One line of how the session is actually going — for a debug build's log, which is the only
     * way to ask a real device the questions the lab cannot answer for it, and for the report the
     * user can copy when a session is lost. One format for both, so a number somebody pastes into
     * an issue and a number read over a cable mean the same thing.
     *
     * @param reset clears the worst case, so each logged line describes the interval since the
     *   last one. A report of how the session ended asks for it without resetting.
     *
     * No key, no address, no host name: the round trip, what the screen cost, and the counters
     * that say whether the protocol is fighting something.
     */
    fun diagnosticLine(reset: Boolean = true): String {
        val worst = worstScreenWait
        if (reset) worstScreenWait = 0
        return "rtt~${mosh.timing.srtt.toInt()}ms screen-wait<=${worst}ms applied=$framesApplied " +
            "stale=${mosh.staleFrames} got=${mosh.receivedDatagrams} missed=${mosh.missedDatagrams} " +
            "back=${mosh.returnedToState} hops=$hops refused=$failedSends bad=$protocolErrors " +
            "stray=${mosh.strayDatagrams} behind=$droppedWhileBehind " +
            "[${mosh.lastStaleFrame}]"
    }

    /**
     * Datagrams that authenticated under the session key and were still not usable. On a working
     * session this stays at zero — it means the peer sent something we could not parse — and it is
     * in the error report. Packets that never authenticated are not counted here but in
     * [com.sshborg.mosh.MoshTransport.strayDatagrams], because anyone can send one of those.
     */
    val undecipherableDatagrams: Int get() = protocolErrors

    override val isConnected: Boolean get() = !ended.isCompleted

    private val _outOfContactSeconds = MutableStateFlow(0)

    /**
     * How long the far end has been silent, in whole seconds, 0 while in contact.
     *
     * Whole seconds rather than milliseconds so that it changes at most once a second: the loop
     * comes round several times a second and the screen has no use for that.
     */
    override val outOfContactSeconds: StateFlow<Int> = _outOfContactSeconds.asStateFlow()

    override val screenIsSynchronised: Boolean get() = true

    override val survivesUnattended: Boolean get() = false

    /**
     * Opens the first socket and starts the loop. Idempotent; call it before [awaitFirstContact].
     *
     * Separate from the constructor because it has an effect on the network, and because the
     * caller wants the object in hand to close it if the handshake does not come off.
     */
    fun start() {
        if (started) return
        started = true
        // The state we begin at, which is a blank screen, and is worth being able to return to:
        // the far end's very first frame is computed against exactly that.
        if (past != null) {
            enqueueScreen(ToScreen.Keep(0))
            kept.addLast(0)
        }
        openSocket()
        screenJob = scope.launch {
            // Drains to the end: a channel that is closed hands out what is already in it first,
            // so the last frames of a session still reach the screen.
            for (message in toScreen) {
                // Released when it is done with, not when it is taken: an event being drawn is
                // still being held, and the ceiling is on what is held.
                try {
                    when (message) {
                        is ToScreen.Bytes -> {
                            (attached ?: unattendedSink)(message.bytes, message.bytes.size)
                            val waited = clock() - message.at
                            if (waited > worstScreenWait) worstScreenWait = waited
                            framesApplied++
                        }
                        is ToScreen.Keep -> past?.keep(message.state)
                        is ToScreen.Restore -> past?.restore(message.state)
                        is ToScreen.IgnoreRepaint -> past?.ignoreRepaint(message.lines)
                        is ToScreen.PaintingFor -> past?.paintingFor(message.rows)
                        is ToScreen.Forget -> past?.forget()
                    }
                } finally {
                    screenBudget.release(message.byteCount())
                }
            }
        }
        scope.launch {
            val end = try {
                pump()
            } catch (e: Exception) {
                TerminalTransport.End.Lost(null, "mosh: the session loop stopped\n" + e.stackTraceToString())
            }
            tearDown()
            // And then wait for the screen to have caught up. [tearDown] closes the queue, which
            // lets the consumer hand out what is already in it and stop — but *lets* is not
            // *has*, and the last frame of a session is the one most likely to still be in there:
            // it arrives with the far end's goodbye. A reader that woke up before it was applied
            // read the screen one frame short, which is how the details of a failed jump came
            // back empty even once the frame was no longer being thrown away.
            screenJob?.join()
            // After the sockets are gone and the screen has everything, in this order: a reader
            // waiting on [ended] wakes up to a transport that has finished letting go of
            // everything it held, and to a screen that has nothing left to show.
            firstContact.complete(false)
            ended.complete(end)
        }
    }

    /**
     * Waits for the first datagram to come back from the server, which is the only proof that
     * there is a path at all.
     *
     * There is no handshake in the protocol and no error from the far end for a blocked path: an
     * inbound UDP port the network will not carry looks exactly like a server that has not spoken
     * yet. So the one honest test is to send and wait, and false here is
     * [com.sshborg.data.ssh.MoshUnavailable.Reason.NoUdpAnswer] for the caller to report.
     */
    suspend fun awaitFirstContact(timeoutMs: Long = FIRST_CONTACT_TIMEOUT): Boolean =
        withTimeoutOrNull(timeoutMs) { firstContact.await() } ?: false

    /**
     * Sends from a new local port as soon as the loop comes round.
     *
     * The loop does this by itself when nothing has made it there and back for
     * [MoshTransport.PORT_HOP_INTERVAL], and when a send fails outright. This is for being *told*
     * instead of noticing: a network change is a thing Android announces, and acting on the
     * announcement is ten seconds faster than waiting to time out. The gate uses it to prove the
     * server follows us, which is the roaming the whole feature is for.
     */
    fun changeLocalPort() {
        if (closing || ended.isCompleted) return
        hopRequested = true
        selector.wakeup()
    }

    override fun write(data: ByteArray) {
        if (closing || ended.isCompleted) return
        pending.add(Event.Typed(data.copyOf()))
        selector.wakeup()
    }

    override fun resize(columns: Int, rows: Int) {
        if (closing || ended.isCompleted) return
        pending.add(Event.Resized(columns, rows))
        selector.wakeup()
    }

    override suspend fun read(onBytes: (ByteArray, Int) -> Unit): TerminalTransport.End {
        attached = onBytes
        try {
            return ended.await()
        } finally {
            // Only if nobody else has taken over in the meantime, which a tab switch does: it
            // starts the arriving screen's reader before the leaving one's job is cancelled.
            if (attached === onBytes) attached = null
        }
    }

    /**
     * Asks the server to go away, and stops the loop whether or not it answers.
     *
     * Saying goodbye is worth the moment it takes: without it the server detaches and sits there
     * until its own network timeout — minutes of a process, and of a terminal, for a session the
     * user has closed. It is not waited for, because this is called from the main thread while a
     * tab is being closed.
     */
    override fun close() {
        closing = true
        if (!started) {
            tearDown()
            ended.complete(TerminalTransport.End.CleanExit)
            return
        }
        selector.wakeup()
    }

    // ─────────────────────────── the loop ───────────────────────────

    private fun pump(): TerminalTransport.End {
        val buffer = ByteBuffer.allocateDirect(RECEIVE_BUFFER)
        var lastHopAt = clock()
        var hopWanted = false
        var closeDeadline = Long.MAX_VALUE
        var farewellDeadline = Long.MAX_VALUE
        val startedAt = clock()

        while (true) {
            var now = clock()
            drainPending()

            if (closing && !mosh.shutdownInProgress) {
                mosh.startShutdown(now)
                closeDeadline = now + CLOSE_GRACE
            }
            if (mosh.counterpartyShutdown && farewellDeadline == Long.MAX_VALUE) {
                // The server is going away — the shell exited, or it was told to. One more tick
                // gets our acknowledgement out so it can stop retrying and exit now rather than
                // on its timeout; then there is nothing left to be connected to.
                farewellDeadline = now + FAREWELL_GRACE
            }

            if (send(mosh.tick(now))) hopWanted = true

            if (mosh.shutdownAcknowledged) return TerminalTransport.End.CleanExit
            if (now >= closeDeadline) return TerminalTransport.End.CleanExit
            if (now >= farewellDeadline) return TerminalTransport.End.CleanExit
            val silentSince = if (lastHeard != 0L) lastHeard else startedAt
            val silent = now - silentSince
            if (silent > silenceLimitMs) return lost(silent)
            // Told to the screen, so that a terminal nothing is arriving at can say why.
            val seconds = (silent / 1000).toInt()
            if (_outOfContactSeconds.value != seconds) _outOfContactSeconds.value = seconds

            if (!closing && (hopWanted || hopRequested || mosh.shouldHopLocalPort(now, lastHopAt)) &&
                now - lastHopAt >= HOP_MIN_INTERVAL
            ) {
                hop(now)
                lastHopAt = now
                hopWanted = false
                hopRequested = false
            }
            pruneRetiredSockets(now)

            // Wait for an answer or for the state machine's next deadline, whichever is sooner. The
            // ceiling is there so that the clocks of the loop — giving up, hopping, saying goodbye
            // — are never further off than that, no matter how far away the protocol's next event.
            val wait = (mosh.nextWakeup() - now).coerceIn(1L, MAX_WAIT)
            selector.select(wait)
            now = clock()
            if (receive(buffer, now)) hopWanted = true
        }
    }

    private fun drainPending() {
        while (true) {
            when (val event = pending.poll() ?: return) {
                is Event.Typed -> mosh.type(event.bytes)
                is Event.Resized -> applyResize(event)
            }
        }
    }

    /**
     * Tells the far end a new size, and arms the repaint guard for no more than it can cost.
     *
     * The guard is there for one thing: until the far end has heard a new size its frames are
     * still painted for the old one, and a frame painted for a **taller** screen paints more rows
     * than we have, so the surplus scrolls off the bottom of ours. That is painting, not history,
     * and it was ending up in the scrollback — sixteen lines of somebody else's repaint at the
     * top of a session nobody had typed into (`SizeSkewTest`).
     *
     * Two things were wrong with arming it on every resize, and both only ever lost real history:
     *
     * - **A screen that grew cannot push anything off.** The surplus belongs to a screen that got
     *   *shorter*, and it is exactly the rows it lost. Arming on the way up swallowed the next
     *   screenful of genuine output, which is the whole of what a scrollback is for.
     * - **A resize that says nothing still armed it.** The view measures again whenever its
     *   pixels change and a tab switch measures from scratch, so the same shape arrives over and
     *   over. Mosh's own `Framebuffer::resize` returns immediately on an unchanged size and sends
     *   no frame at all — so there was nothing to guard against, while on this side it threw away
     *   every screen kept for a late frame as well.
     *
     * Before the far end has confirmed anything there is no way to know what shape it is painting
     * for, so a whole screen is the only safe bound — and it costs nothing there, because at the
     * first resize the screen holds nothing worth keeping.
     *
     * The disarm is the far end's own resize and not a timer; see `onHostResize` above.
     */
    private fun applyResize(event: Event.Resized) {
        if (event.columns == toldColumns && event.rows == toldRows) return
        mosh.resize(event.columns, event.rows)
        // The tallest shape it may still be painting for: what it was last told, or any taller
        // size it was told and we have since left without hearing back.
        val believed = maxOf(unconfirmedTallest, toldRows)
        val surplus = if (believed == 0) event.rows else believed - event.rows
        unconfirmedTallest = maxOf(believed, event.rows)
        toldColumns = event.columns
        toldRows = event.rows
        if (surplus > 0) enqueueScreen(ToScreen.IgnoreRepaint(surplus))
        // A screen of a different shape cannot be put back: nothing kept describes
        // this terminal any more.
        if (past != null) {
            kept.clear()
            enqueueScreen(ToScreen.Forget)
        }
    }

    /** @return true if the socket should be replaced. */
    private fun send(datagrams: List<ByteArray>): Boolean {
        if (datagrams.isEmpty()) return false
        val socket = sockets.last().channel
        var broken = false
        for (datagram in datagrams) {
            try {
                socket.send(ByteBuffer.wrap(datagram), peer)
            } catch (e: IOException) {
                failedSends++
                if (e.message?.contains("too long", ignoreCase = true) == true) {
                    // EMSGSIZE: the path will not carry what we guessed it would. The datagram is
                    // dropped and the state it carried is retransmitted, smaller, by the next tick.
                    mosh.useFallbackMtu()
                } else {
                    // No route, or the interface this socket was bound to has gone: which is what
                    // turning the Wi-Fi off looks like from here, and is cured by a new socket on
                    // whatever network the phone has now rather than by ending the session.
                    broken = true
                }
            }
        }
        return broken
    }

    /** @return true if the socket should be replaced. */
    private fun receive(buffer: ByteBuffer, now: Long): Boolean {
        val keys = selector.selectedKeys()
        if (keys.isEmpty()) return false
        val iterator = keys.iterator()
        var broken = false
        while (iterator.hasNext()) {
            val key = iterator.next()
            iterator.remove()
            val channel = key.channel() as DatagramChannel
            while (true) {
                buffer.clear()
                val from: SocketAddress? = try {
                    channel.receive(buffer)
                } catch (e: IOException) {
                    // A socket that cannot even be read from is finished; if it is the one we send
                    // from, the cure is the same as for a failed send.
                    if (channel === sockets.last().channel) broken = true
                    key.cancel()
                    break
                }
                if (from == null) break
                // Not from the server: dropped without a word. The crypto would refuse it anyway,
                // but counting it as a protocol error would blame the server for somebody else.
                if (from != peer) continue
                // The screen is too far behind to take any more. Dropping the datagram here,
                // before it is opened, is not a loss: to the protocol it is a packet that never
                // arrived, which is the one failure mosh is built around. Our acknowledgement
                // stays where it was, so the server cannot move past it — it keeps the output on
                // its own side, and the frame that does get through is one diff from the state we
                // confirmed with everything since folded into it. That is back pressure, which
                // nothing else here provides: the alternative was ending the session, and a `cat`
                // of a big file on a fast link is enough to fill the queue with output that is
                // perfectly legitimate. Nobody should lose a tab for that.
                // (The idea is the iOS side's; the mechanism is the same on both.)
                if (screenBudget.isBehind()) {
                    droppedWhileBehind++
                    continue
                }
                buffer.flip()
                val datagram = ByteArray(buffer.remaining())
                buffer.get(datagram)
                // Nothing is believed yet. The address a datagram came from is a claim and not a
                // proof: an open UDP port can be written to by anyone who can put the server's
                // address on a packet, and what we do with this one decides whether mosh is used
                // at all — [awaitFirstContact] is what the gate waits for — and whether a session
                // that has actually gone silent is allowed to time out. So the decision waits for
                // the key.
                val arrival = try {
                    mosh.onDatagram(datagram, now)
                } catch (_: MoshProtocolException) {
                    // Someone else's packet, a damaged one, or our own played back at us. Dropping
                    // it is the whole response — anyone can send us a datagram — but it is counted,
                    // because a session where this is not zero is worth knowing about.
                    protocolErrors++
                    MoshTransport.Arrival.Stray
                }
                // Only a datagram that opened under our key and had never arrived before. A
                // replayed one proves nothing it did not already prove when it was new, and a
                // stray one proves nothing at all.
                if (arrival == MoshTransport.Arrival.Fresh) {
                    lastHeard = now
                    if (_outOfContactSeconds.value != 0) _outOfContactSeconds.value = 0
                    firstContact.complete(true)
                }
                if (send(mosh.tick(now))) broken = true
            }
        }
        return broken
    }

    // ─────────────────────────── the sockets ───────────────────────────

    private fun openSocket(): LocalPort {
        val channel = DatagramChannel.open(
            if (peer.address is Inet4Address) java.net.StandardProtocolFamily.INET
            else java.net.StandardProtocolFamily.INET6
        )
        channel.configureBlocking(false)
        channel.bind(null)
        channel.register(selector, SelectionKey.OP_READ)
        return LocalPort(channel).also { sockets.add(it) }
    }

    /**
     * Sends from a new local port from now on.
     *
     * The old one is kept, readable, for [RETIRED_SOCKET_GRACE]: the server does not know about the
     * new one until a packet from it arrives, so what it is sending now is still addressed to the
     * old one, and throwing those away would mean losing a frame for no reason.
     */
    private fun hop(now: Long) {
        sockets.last().retiredAt = now
        openSocket()
        hops++
    }

    private fun pruneRetiredSockets(now: Long) {
        if (sockets.size <= 1) return
        val stale = sockets.filter { it.retiredAt != Long.MAX_VALUE && now - it.retiredAt > RETIRED_SOCKET_GRACE }
        // And a ceiling whatever the clock says, as mosh has: a session hopping faster than the
        // grace period must not be able to accumulate descriptors.
        val excess = (sockets.size - MAX_SOCKETS).coerceAtLeast(0)
        val done = (stale + sockets.take(excess)).distinct().filter { it !== sockets.last() }
        for (port in done) {
            runCatching { port.channel.close() }
            sockets.remove(port)
        }
    }

    private fun tearDown() {
        toScreen.close()
        for (port in sockets) runCatching { port.channel.close() }
        sockets.clear()
        runCatching { selector.close() }
    }

    /**
     * @param silentFor how long nothing has been heard, which is the only symptom there is.
     *
     * There is no summary: only the caller can reach the string resources, and it has a line in
     * every locale for exactly this. What is here is the detail — the same block that holds a
     * stack trace on the SSH side, and untranslated for the same reason: it exists to be pasted
     * into an issue, and a reader who has to act on it is better served by numbers whose names do
     * not change with the phone's language. It is the same line a debug build logs, so the two can
     * be compared, and it carries no key, no address and no host name.
     */
    private fun lost(silentFor: Long): TerminalTransport.End.Lost = TerminalTransport.End.Lost(
        summary = null,
        detail = "mosh silent=${silentFor / 1000}s limit=${silenceLimitMs / 1000}s\n" +
            diagnosticLine(reset = false),
    )

    private companion object {
        /** Enough for any datagram the protocol can produce, with room to see that it is too big. */
        const val RECEIVE_BUFFER = 4096

        /** The ceiling on how long the loop sleeps, so its own clocks stay roughly honest. */
        const val MAX_WAIT = 250L

        /** How long a session with no answer at all is given before it is called a failure. */
        const val FIRST_CONTACT_TIMEOUT = 10_000L

        /**
         * The default for [silenceLimitMs], for the callers that do not care — the tests and
         * anything built before the setting existed. Five minutes under the hour the server is
         * given by default, which is what `MoshPatience` would derive.
         */
        const val SILENCE_LIMIT = 55 * 60 * 1000L

        /** How long [close] waits for the server to acknowledge the goodbye. */
        const val CLOSE_GRACE = 1_000L

        /** How long to keep answering a server that has said it is going away. */
        const val FAREWELL_GRACE = 300L

        /** Never hop twice inside this, however many sends fail: hopping is not a cure for loss. */
        const val HOP_MIN_INTERVAL = 1_000L

        /** How long a port we no longer send from is still worth listening on. */
        const val RETIRED_SOCKET_GRACE = 60_000L

        /** Mosh's own ceiling (`network.h`: MAX_PORTS_OPEN), for the same reason. */
        const val MAX_SOCKETS = 9
    }
}
