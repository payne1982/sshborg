package com.sshborg.mosh

import java.security.SecureRandom

/**
 * The transport state machine: what to send, when to send it, and what to do with what arrives.
 *
 * It owns no socket and starts no thread. Every entry point takes the current time and [tick]
 * hands back the datagrams to put on the wire, so the whole of the protocol's timing can be driven
 * by a test with a clock it controls — which is the only honest way to check retransmission and
 * heartbeats, and the reason this class has no `Thread.sleep` and no `System.currentTimeMillis`
 * anywhere in it. The socket, the port hopping and the service lifecycle belong to the layer above.
 *
 * ### What the client has to keep
 *
 * Upward, a list of states we have sent (a state being a count of user actions, see
 * [MoshUserStream]) and the newest one we believe the server holds. Downward, **one** state only:
 * the live terminal. Mosh's own client keeps a queue of terminal snapshots so that it can apply a
 * diff computed against an older one; we deliberately do not, because our terminal is a live
 * emulator and copying it per frame is not a trade we want. An instruction whose `old_num` is not
 * the state we hold is therefore dropped, unacknowledged, and the server — which diffs from what
 * we last acknowledged — sends one we can use. The cost is an occasional extra retransmission; the
 * gain is that the screen has exactly one copy.
 */
class MoshTransport(
    private val crypto: MoshCrypto,
    private val listener: Listener,
    private var mtu: Int = DEFAULT_MTU,
    private val random: SecureRandom = SecureRandom(),
) {

    interface Listener {
        /**
         * Terminal output to apply. The emulator may answer it (device status and identification
         * replies); that answer belongs in [type], not in a discarded buffer.
         */
        fun onHostBytes(bytes: ByteArray)

        fun onHostResize(width: Int, height: Int) {}

        /** Predictive echo only; there is no prediction engine yet, so this is for the record. */
        fun onEchoAck(number: Long) {}

        /**
         * The screen now *is* the state numbered [number]. A copy of it taken here is what makes
         * [onReturnToState] possible later.
         */
        fun onStateReached(number: Long) {}

        /**
         * Asks for the screen to be put back as it was at state [number], because a frame has
         * arrived that was computed against it and we have moved on since.
         *
         * @return true if it will be — the frame is then applied on top and supersedes what we
         *   had, since it is the newer state. False, which is the default, and the frame is
         *   dropped unacknowledged, as it was before anything could go back.
         */
        fun onReturnToState(number: Long): Boolean = false
    }

    /**
     * What an arriving datagram turned out to be, for the layer that owns the socket: it is the
     * difference between hearing from the server and merely hearing *something*.
     */
    enum class Arrival {
        /** Did not open under our key. Anyone can send one, and it says nothing about anything. */
        Stray,

        /** Opened, but its sequence number is not ahead of what we have seen: a copy of the past. */
        Duplicate,

        /** Opened under our key and never seen before. The only kind that proves the far end is there. */
        Fresh,
    }

    private class SentState(var timestamp: Long, val number: Long, val actionCount: Long)

    private val sequence = MoshSequence()
    private val replay = MoshReplayFilter(weAreClient = true)
    private val assembly = MoshFragmentAssembly()
    private val fragmenter = MoshFragmenter()
    private val user = MoshUserStream()

    /** Exposed because the round-trip estimate is the most useful thing to show in a diagnostic. */
    val timing = MoshTiming()

    /** The largest number of fragments one arriving instruction has been split into. */
    val largestAssembly: Int get() = assembly.largestAssembly

    /** See [MoshFragmentAssembly.conflictingFragments]; anything but zero is a broken assumption. */
    val conflictingFragments: Int get() = assembly.conflictingFragments

    /**
     * Frames thrown away because they were diffed against a state we no longer hold.
     *
     * The price of keeping one terminal instead of mosh's queue of them, and the number to look at
     * when typing feels slow: each one costs a round trip plus [ACK_DELAY] before the server sends
     * a frame we can use.
     */
    var staleFrames = 0
        private set

    /**
     * Frames that would have been thrown away and were not, because the screen could be put back
     * to what they were computed against.
     *
     * The pair of numbers to read together: against a far end that is a state or two behind — what
     * a round trip makes of any link with latency in it — every one of these is a round trip the
     * screen did not have to wait for.
     */
    var returnedToState = 0
        private set

    /** Datagrams from the far end that opened and parsed. */
    var receivedDatagrams = 0
        private set

    /**
     * Datagrams the far end sent that never reached us, counted from the gaps it leaves in its own
     * sequence numbers.
     *
     * The one number that tells a lossy link from a protocol that is merely getting in its own
     * way, and the two have the same symptom: a frame diffed against a state we no longer hold.
     * Reordering counts here too — a datagram that arrives late is already past [expected] and the
     * replay filter drops it — which is the right way round for a diagnostic, because to the
     * protocol a late datagram and a lost one are the same thing.
     */
    var missedDatagrams = 0

    /**
     * Datagrams that did not authenticate: too short, or a failed tag. Anyone can send one to an
     * open UDP port, so this is not a fault of the session's and is counted apart from
     * [MoshProtocolException], which is reserved for what arrived *under our key*.
     */
    var strayDatagrams = 0
        private set

    private var highestSequence = -1L

    /**
     * The state numbers of the last frame we had to throw away: what it was diffed against, what
     * it would have produced, and what we actually hold.
     *
     * Three shapes tell three different stories, and until one of them is on the screen there is
     * no point guessing which: `old` one behind `held` is the far end being optimistic and a
     * round trip stale, `old` far behind is it having given up on our acknowledgements and fallen
     * back to its oldest unacknowledged state, and `new` equal to a number we have already seen
     * is a retransmission we are counting twice.
     */
    var lastStaleFrame = ""
        private set

    private val sent = ArrayList<SentState>().apply { add(SentState(0, 0, 0)) }
    private var assumedReceiver = 0

    private var ackNumber = 0L
    private var heldState = 0L

    /**
     * The newest state ever applied to the screen, which is not always the one we hold: a frame
     * diffed against an older state puts the screen back before drawing on top, and [heldState]
     * goes with it. This one only ever goes up, and it is what decides whether an arriving frame
     * has anything to tell us.
     */
    private var highestState = 0L
    private var pendingDataAck = false

    private var lastHeard = 0L
    /**
     * When the person last did something, which counts as a reason to probe again even though
     * nothing has answered. Taken from [MoshUserStream.count] changing rather than from a call of
     * its own: the loop ticks after every event, so the first tick after a keystroke sees it.
     */
    private var lastUserAction = 0L
    private var knownUserCount = -1L
    private var lastRoundtrip = 0L
    private var nextAckTime = 0L
    private var nextSendTime = NEVER
    private var mindelayClock = NEVER

    private var shutdownStart = NEVER
    private var shutdownTries = 0

    var shutdownInProgress = false
        private set

    /** True once the server has acknowledged our shutdown, or said it is going away itself. */
    var shutdownAcknowledged = false
        private set

    var counterpartyShutdown = false
        private set

    // ─────────────────────────── what the user does ───────────────────────────

    fun type(bytes: ByteArray) = user.type(bytes)

    fun resize(width: Int, height: Int) = user.resize(width, height)

    /**
     * Begin the closing handshake: from here on every packet claims the shutdown state number, and
     * the session is over when the server acknowledges it or [shutdownTimedOut] gives up on it.
     */
    fun startShutdown(now: Long) {
        if (shutdownInProgress) return
        shutdownInProgress = true
        shutdownStart = now
    }

    fun shutdownTimedOut(now: Long): Boolean =
        shutdownInProgress && (shutdownTries >= SHUTDOWN_RETRIES || now - shutdownStart >= ACTIVE_RETRY_TIMEOUT)

    // ─────────────────────────── the clock ───────────────────────────

    /**
     * When [tick] next has something to do, so an I/O loop can wait rather than spin.
     *
     * The contract, which mosh's own main loop follows too: **tick after every event** — a
     * keystroke, a resize, an arriving datagram — and again when this time comes. A tick is what
     * schedules work as well as what performs it, so the tick that first notices a keystroke
     * computes when it may go out (never sooner than [SEND_MINDELAY], so that a burst of keys
     * becomes one packet) and the tick at that moment is the one that sends it.
     */
    fun nextWakeup(): Long = minOf(nextAckTime, nextSendTime)

    /**
     * The datagrams to send now, if any.
     *
     * Three things can make a packet: a diff we have not sent, an acknowledgement we owe (within
     * [ACK_DELAY] of hearing something), and the [ACK_INTERVAL] heartbeat that tells the server we
     * are still here. The heartbeat is also what the battery note in the plan is about: three
     * seconds is mosh's figure, not ours.
     */
    fun tick(now: Long): List<ByteArray> {
        calculateTimers(now)
        if (now < nextAckTime && now < nextSendTime) return emptyList()

        val diff = user.diffFrom(sent[assumedReceiver].actionCount)
        return when {
            diff.isEmpty() && now >= nextAckTime -> sendEmptyAck(now)
            diff.isEmpty() -> {
                if (now >= nextSendTime) {
                    nextSendTime = NEVER
                    mindelayClock = NEVER
                }
                emptyList()
            }
            now >= nextSendTime || now >= nextAckTime -> sendDiff(diff, now)
            else -> emptyList()
        }
    }

    /**
     * Drops to [FALLBACK_MTU] after the kernel has refused a datagram as too big.
     *
     * The budget is a guess about the path, and the one thing that proves it wrong is EMSGSIZE.
     * There is no way back up: mosh does not probe for a larger one either, and a session that
     * works slightly less efficiently is the right end of that trade.
     */
    fun useFallbackMtu() {
        mtu = FALLBACK_MTU
    }

    /**
     * True when nothing has made it there and back for [PORT_HOP_INTERVAL]: the cure is a new
     * local port, because the usual reason is a NAT binding that has gone stale. Only the client
     * does this — the server adopts whatever address it hears from, which is the roaming.
     */
    fun shouldHopLocalPort(now: Long, lastHopAt: Long): Boolean =
        now - lastRoundtrip > PORT_HOP_INTERVAL && now - lastHopAt > PORT_HOP_INTERVAL

    // ─────────────────────────── what arrives ───────────────────────────

    /**
     * A datagram that did not authenticate is dropped here and tallied in [strayDatagrams]: anyone
     * can send one, and it says nothing about the session.
     *
     * @return what it was, so that the caller can tell the one kind that proves there is a far
     *   end from the two kinds that anybody could have sent. Liveness, first contact and the
     *   roaming all hang on that difference, and the address a datagram arrived from is not it.
     * @throws MoshProtocolException if the datagram *did* authenticate and is still not usable —
     *   our own traffic played back, or an instruction we cannot parse. That came from the real
     *   peer, so the reason is worth having. Either way the caller carries on: it is not a reason
     *   to end the session.
     */
    fun onDatagram(datagram: ByteArray, now: Long): Arrival {
        val opened = crypto.open(datagram) ?: run { strayDatagrams++; return Arrival.Stray }
        receivedDatagrams++
        val sequence = opened.nonce.sequence
        if (highestSequence >= 0 && sequence > highestSequence + 1) {
            missedDatagrams += (sequence - highestSequence - 1).toInt()
        }
        if (sequence > highestSequence) highestSequence = sequence
        val fresh = replay.accept(opened.nonce)
        val packet = MoshPacket.decode(opened.plaintext)

        if (fresh) {
            timing.onPacketReceived(packet.timestamp, packet.timestampReply, now)
            lastHeard = now
        }

        val payload = assembly.add(MoshFragment.decode(packet.payload)) ?: return arrival(fresh)
        val instruction = MoshInstruction.decode(payload)

        processAcknowledgement(instruction.ackNumber, now)

        if (instruction.newNumber == SHUTDOWN_NUMBER) {
            // The far end is going away — **and this same instruction carries the last thing it
            // painted**. Returning here without applying it is how the final screen was lost: the
            // line that was typed, and whatever the shell said about it, never arrived. The
            // session then ended showing the prompt as it had been before, which read as the
            // output having vanished. It is the reason the details of a failed jump came back
            // empty, and it was never only about jumps: any mosh session could lose what was
            // printed last before an exit.
            //
            // Applied **once**: the server retransmits this instruction until it is acknowledged,
            // and each retransmission arrives as a fresh packet with its own sequence number, so
            // the replay filter above lets every one of them through. Only the first may paint.
            //
            // And under the same rule as any other frame: a diff computed against a state this
            // screen is not at cannot be applied to it. The screen is asked whether it can go
            // back to that state, exactly as below; if it cannot, the frame is dropped rather
            // than drawn on something it was not computed against. There is no point acknowledging
            // our way out of it here — the far end has stopped listening for anything but the
            // shutdown.
            if (!counterpartyShutdown) applyFinalDiff(instruction)
            counterpartyShutdown = true
            ackNumber = SHUTDOWN_NUMBER
            pendingDataAck = true
            return arrival(fresh)
        }
        // Nothing newer than what the screen has already been: a retransmission, a duplicate, or
        // a datagram that overtook its neighbour on the way here. The replay filter hands all of
        // those on deliberately, because being idempotent about them is *this* layer's job — and
        // until this rule existed it was not. A frame diffed against a state the screen could
        // still be put back to was applied on top of it, so two frames arriving the wrong way
        // round took the screen **backwards**, and anybody able to copy one datagram back onto
        // the wire could do the same on purpose, with no key and no forgery. Mosh's own client
        // keeps the states in order and never makes an old one current, for this reason.
        //
        // Unsigned, because a state number is a uint64 on the wire. The shutdown number is the
        // largest of them and is dealt with above, before this can refuse it.
        if (java.lang.Long.compareUnsigned(instruction.newNumber, highestState) <= 0) return arrival(fresh)
        // We keep one state, the live terminal. A diff against anything else is unusable, and
        // applying it would corrupt the screen — but the server is sending it because it does not
        // yet know which state we hold, and it will go on sending it at frame rate until it does.
        // So the frame is dropped *and* an acknowledgement is scheduled straight away: in the lab
        // that turned a 1.3-second stall at the start of every session, during which the prompt
        // was being retransmitted and thrown away, into one round trip.
        if (instruction.oldNumber != heldState) {
            // We hold one screen, not mosh's list of them — but we can be put back. If the screen
            // can return to what this frame was computed against, it is applied on top and
            // supersedes what we had, being the newer state.
            if (listener.onReturnToState(instruction.oldNumber)) {
                returnedToState++
                heldState = instruction.oldNumber
            } else {
                staleFrames++
                lastStaleFrame = "old=${instruction.oldNumber} new=${instruction.newNumber} held=$heldState"
                // And acknowledged *now*, not in [ACK_DELAY]. The delay exists to batch
                // acknowledgements, which is right when one is merely owed; here the far end is
                // sending frames we cannot use and will go on doing so until it learns which state
                // we hold, so every millisecond of batching is a millisecond of the screen not
                // moving.
                pendingDataAck = true
                nextAckTime = now
                return arrival(fresh)
            }
        }

        if (instruction.diff.isNotEmpty()) {
            for (action in MoshDiffs.decodeHostDiff(instruction.diff)) {
                when (action) {
                    is MoshDiffs.HostAction.HostBytes -> listener.onHostBytes(action.bytes)
                    is MoshDiffs.HostAction.Resize -> listener.onHostResize(action.width, action.height)
                    is MoshDiffs.HostAction.EchoAck -> listener.onEchoAck(action.number)
                }
            }
        }
        heldState = instruction.newNumber
        highestState = instruction.newNumber
        ackNumber = instruction.newNumber
        listener.onStateReached(instruction.newNumber)
        // Every state we accept is worth saying so about, and within [ACK_DELAY] rather than
        // whenever we next happen to send something. Mosh only marks a *data* acknowledgement
        // owed, and can afford to: its client keeps a history of screens, so a far end that has
        // lost track of which state we hold costs it nothing — the frame is applied from the older
        // screen instead of thrown away. We keep one screen and throw the frame away, so being
        // slow to say where we are is the one thing we cannot afford.
        pendingDataAck = true
        return arrival(fresh)
    }

    /**
     * The last frame of a session, carried by the instruction that says the far end is leaving.
     *
     * Everything the ordinary path does about *which* state a diff belongs to, and nothing it does
     * about bookkeeping: there is no next frame for the numbers to matter to. [heldState] moves
     * only so that a stray late frame cannot be applied on top of a screen that has already shown
     * its last word.
     */
    private fun applyFinalDiff(instruction: MoshInstruction) {
        if (instruction.oldNumber != heldState && !listener.onReturnToState(instruction.oldNumber)) {
            staleFrames++
            lastStaleFrame = "final old=${instruction.oldNumber} held=$heldState"
            return
        }
        for (action in MoshDiffs.decodeHostDiff(instruction.diff)) {
            when (action) {
                is MoshDiffs.HostAction.HostBytes -> listener.onHostBytes(action.bytes)
                is MoshDiffs.HostAction.Resize -> listener.onHostResize(action.width, action.height)
                is MoshDiffs.HostAction.EchoAck -> listener.onEchoAck(action.number)
            }
        }
        heldState = instruction.newNumber
        highestState = instruction.newNumber
    }

    private fun arrival(fresh: Boolean) = if (fresh) Arrival.Fresh else Arrival.Duplicate

    // ─────────────────────────── the sender ───────────────────────────

    private fun calculateTimers(now: Long) {
        updateAssumedReceiver(now)
        user.dropThrough(sent.first().actionCount)

        if (user.count != knownUserCount) {
            knownUserCount = user.count
            lastUserAction = now
        }

        if (pendingDataAck && nextAckTime > now + ACK_DELAY) nextAckTime = now + ACK_DELAY

        val last = sent.last()
        val active = lastHeard + ACTIVE_RETRY_TIMEOUT > now
        nextSendTime = when {
            // Something typed that has not gone out yet: as soon as the frame rate allows, but
            // never within SEND_MINDELAY of noticing it, so a burst of keys becomes one packet.
            user.count != last.actionCount -> {
                if (mindelayClock == NEVER) mindelayClock = now
                maxOf(mindelayClock + SEND_MINDELAY, last.timestamp + timing.sendInterval())
            }
            // Sent, not acknowledged, and the session is alive: keep offering it at frame rate.
            user.count != sent[assumedReceiver].actionCount && active ->
                maxOf(last.timestamp + timing.sendInterval(), if (mindelayClock == NEVER) 0 else mindelayClock + SEND_MINDELAY)
            // Something older is still unacknowledged: retransmit on the round-trip timeout.
            user.count != sent.first().actionCount && active -> last.timestamp + timing.rto() + ACK_DELAY
            else -> NEVER
        }

        if (shutdownInProgress || ackNumber == SHUTDOWN_NUMBER) {
            nextAckTime = last.timestamp + timing.sendInterval()
        }
    }

    /**
     * How long until the next heartbeat, given how long it is since anything happened.
     *
     * [ACK_INTERVAL] is mosh's own figure and the right one for a session that is being used: it is
     * what tells the server we are here, and it is what holds the NAT mapping open on the way.
     *
     * While **nothing is coming back**, though, three seconds buys nothing. The server cannot be
     * told anything — it is not listening, or the path is gone — and the only thing the probe can
     * still do is notice the network returning. So it slows to an eighth of however long the
     * silence has lasted, up to [MAX_ACK_INTERVAL]: a minute into an outage it probes every eight
     * seconds, eight minutes in every minute. That is what makes a session allowed to last hours
     * affordable, because a phone waking the radio every three seconds all night is a battery
     * regression and nothing else.
     *
     * **Anything the person does resets it**, which is what keeps the cost invisible: coming back
     * to the app and typing starts the probe at three seconds again, so the wait for a network
     * that has just returned is never the minute the back-off had reached. What is not wired yet
     * is the app merely coming to the front, with nothing typed — that still waits for the current
     * interval to come round.
     */
    private fun ackInterval(now: Long): Long {
        // Nothing has ever answered: this is first contact, not an outage, and the session is
        // given up on in seconds rather than backed off from.
        if (lastHeard == 0L) return ACK_INTERVAL
        val quiet = now - maxOf(lastHeard, lastUserAction)
        return (quiet / BACKOFF_SHARE).coerceIn(ACK_INTERVAL, MAX_ACK_INTERVAL)
    }

    /** Gives recently sent states the benefit of the doubt, as mosh does, instead of assuming loss. */
    private fun updateAssumedReceiver(now: Long) {
        assumedReceiver = 0
        val window = timing.rto() + ACK_DELAY
        for (i in 1 until sent.size) {
            if (now - sent[i].timestamp < window) assumedReceiver = i else return
        }
    }

    private fun sendDiff(diff: ByteArray, now: Long): List<ByteArray> {
        val last = sent.last()
        val number = when {
            shutdownInProgress -> SHUTDOWN_NUMBER
            user.count == last.actionCount -> last.number
            else -> last.number + 1
        }
        if (number == last.number) last.timestamp = now else addSentState(SentState(now, number, user.count))

        val datagrams = sendInFragments(diff, number, now)
        assumedReceiver = sent.lastIndex
        nextAckTime = now + ackInterval(now)
        nextSendTime = NEVER
        mindelayClock = NEVER
        return datagrams
    }

    private fun sendEmptyAck(now: Long): List<ByteArray> {
        val number = if (shutdownInProgress) SHUTDOWN_NUMBER else sent.last().number + 1
        addSentState(SentState(now, number, user.count))
        val datagrams = sendInFragments(EMPTY, number, now)
        nextAckTime = now + ackInterval(now)
        nextSendTime = NEVER
        return datagrams
    }

    private fun sendInFragments(diff: ByteArray, number: Long, now: Long): List<ByteArray> {
        val instruction = MoshInstruction(
            oldNumber = sent[assumedReceiver].number,
            newNumber = number,
            ackNumber = ackNumber,
            throwawayNumber = sent.first().number,
            diff = diff,
            chaff = chaff(),
        )
        if (number == SHUTDOWN_NUMBER) shutdownTries++
        pendingDataAck = false

        // The budget is what is left of the path MTU once the nonce, the timestamps and the tag
        // have taken their share; the fragment header comes out of it inside the fragmenter.
        val budget = mtu - NONCE_AND_TIMESTAMPS - MoshCrypto.TAG_BYTES
        return fragmenter.fragments(instruction, budget).map { fragment ->
            val packet = MoshPacket(
                timestamp = MoshTiming.stamp(now),
                // Only the first datagram of a burst carries the reply: it is consumed when used.
                timestampReply = timing.timestampReplyFor(now),
                payload = fragment.encode(),
            )
            crypto.seal(MoshNonce(sequence.next(), toClient = false), packet.encode())
        }
    }

    private fun addSentState(state: SentState) {
        sent.add(state)
        // Mosh's ceiling, and its way of keeping it: drop from the middle, where a gap costs one
        // retransmission, rather than the oldest, which everything else is still measured against.
        if (sent.size > MAX_SENT_STATES) sent.removeAt(sent.size - 16)
    }

    private fun processAcknowledgement(ack: Long, now: Long) {
        if (sent.none { it.number == ack }) return   // acknowledging something we have already freed
        val before = sent.size
        sent.removeAll { java.lang.Long.compareUnsigned(it.number, ack) < 0 }
        if (before != sent.size || ack == sent.first().number) lastRoundtrip = now
        if (ack == SHUTDOWN_NUMBER) shutdownAcknowledged = true
        assumedReceiver = assumedReceiver.coerceAtMost(sent.lastIndex)
    }

    private fun chaff(): ByteArray {
        // Random padding, 0 to 16 bytes. It is not decoration: without it the length of a datagram
        // tells an observer how much was typed, which is the sort of thing a keystroke-timing
        // attack is built on.
        val length = random.nextInt(CHAFF_MAX + 1)
        return if (length == 0) EMPTY else ByteArray(length).also { random.nextBytes(it) }
    }

    companion object {
        /**
         * The UDP payload we are allowed to fill, per address family.
         *
         * Mosh aims at a 1280-byte **IP datagram** — not a 1280-byte payload — and takes the IP
         * and UDP headers out of it before anything else (`network.h:104-130`, `network.cc:200`).
         * The lab caught us getting this wrong: we were treating 1280 as the payload, so our
         * datagrams went out at up to 1308 bytes on IPv4 and 1328 on IPv6, the second of which is
         * over the minimum MTU every IPv6 path is required to carry. Mosh's own comment explains
         * why it stays low: tunnels and mobile networks drop more than Ethernet's 1500 suggests,
         * and it names a real network that dropped anything from 1320 bytes up.
         *
         * For IPv4 it guesses the minimum header (20 + 8) because fragmentation there is merely
         * wasteful; for IPv6 it is deliberately pessimistic (40 base + 16 for two extension
         * headers + 8) because fragmentation there is not allowed on the path. The default is the
         * IPv6 figure, which is safe on both — the layer that owns the socket passes the IPv4 one
         * once the socket has told it which family it got.
         */
        const val IPV4_MTU = 1280 - (20 + 8)                 // 1252
        const val IPV6_MTU = 1280 - (40 + 16 + 8)            // 1216
        const val DEFAULT_MTU = IPV6_MTU

        /** Mosh's payload MTU of last resort, used after the kernel refuses a datagram as too big. */
        const val FALLBACK_MTU = 500

        const val SEND_MINDELAY = 8L
        const val ACK_DELAY = 100L
        const val ACK_INTERVAL = 3_000L

        /** The slowest the heartbeat gets while nothing answers. See [ackInterval]. */
        const val MAX_ACK_INTERVAL = 60_000L

        /** The fraction of the silence the heartbeat is allowed to cost. See [ackInterval]. */
        const val BACKOFF_SHARE = 8
        const val ACTIVE_RETRY_TIMEOUT = 10_000L
        const val PORT_HOP_INTERVAL = 10_000L
        const val SHUTDOWN_RETRIES = 16

        /** The state number that means "I am going away": all ones, as an unsigned 64-bit value. */
        const val SHUTDOWN_NUMBER = -1L

        private const val MAX_SENT_STATES = 32
        private const val CHAFF_MAX = 16
        private const val NONCE_AND_TIMESTAMPS = MoshCrypto.NONCE_WIRE_BYTES + 4
        private const val NEVER = Long.MAX_VALUE
        private val EMPTY = ByteArray(0)
    }
}
