package com.sshborg.mosh

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/**
 * The transport state machine, driven by a clock the test owns.
 *
 * Timing is the part of a protocol that cannot be checked by looking at it: a heartbeat that never
 * fires and a retransmission that fires forever both look reasonable in the source. So the
 * transport takes the time as an argument and hands back datagrams, and everything below happens
 * in a few microseconds of wall clock at whatever simulated times the test chooses.
 *
 * The other half of the arrangement is a hand-built server: these tests mint datagrams with the
 * server's direction bit, which is also the only way to exercise what we do with what arrives.
 */
class MoshTransportTest {

    private val crypto = MoshCrypto.fromPrintableKey(MoshVectors.SESSION_KEY)

    private val hostOutput = StringBuilder()
    private var resizes = ArrayList<Pair<Int, Int>>()
    private var echoAcks = ArrayList<Long>()

    /** The states the screen says it can be put back to, and the ones it was asked to. */
    private val canReturnTo = HashSet<Long>()
    private val reached = ArrayList<Long>()
    private val returned = ArrayList<Long>()

    private val listener = object : MoshTransport.Listener {
        override fun onHostBytes(bytes: ByteArray) {
            hostOutput.append(String(bytes, Charsets.ISO_8859_1))
        }

        override fun onStateReached(number: Long) {
            reached.add(number)
        }

        override fun onReturnToState(number: Long): Boolean {
            if (number !in canReturnTo) return false
            returned.add(number)
            return true
        }

        override fun onHostResize(width: Int, height: Int) {
            resizes.add(width to height)
        }

        override fun onEchoAck(number: Long) {
            echoAcks.add(number)
        }
    }

    private val transport = MoshTransport(crypto, listener)

    private var serverSequence = 100L
    private var serverFragmentId = 1000L

    /** What we would have put on the wire, read back as the server would read it. */
    private fun ours(datagram: ByteArray): MoshInstruction {
        val opened = checkNotNull(crypto.open(datagram)) { "we sealed it ourselves, so it must open" }
        assertTrue("the client's packets are addressed to the server", !opened.nonce.toClient)
        val packet = MoshPacket.decode(opened.plaintext)
        val payload = MoshFragmentAssembly().add(MoshFragment.decode(packet.payload))
        return MoshInstruction.decode(checkNotNull(payload) { "a short instruction fits one fragment" })
    }

    private fun reassemble(datagrams: List<ByteArray>): MoshInstruction {
        val assembly = MoshFragmentAssembly()
        var payload: ByteArray? = null
        for (datagram in datagrams) {
            val packet = MoshPacket.decode(checkNotNull(crypto.open(datagram)).plaintext)
            payload = assembly.add(MoshFragment.decode(packet.payload)) ?: payload
        }
        return MoshInstruction.decode(checkNotNull(payload))
    }

    private fun fromServer(
        now: Long,
        oldNumber: Long = 0,
        newNumber: Long = 1,
        ackNumber: Long = 0,
        diff: ByteArray = ByteArray(0),
        reply: Int = MoshTiming.NONE,
        fragmentId: Long = serverFragmentId++,
    ): ByteArray {
        val instruction = MoshInstruction(
            oldNumber = oldNumber, newNumber = newNumber, ackNumber = ackNumber, diff = diff,
        )
        val fragment = MoshFragment(fragmentId, 0, final = true, contents = instruction.encode())
        val packet = MoshPacket(MoshTiming.stamp(now), reply, fragment.encode())
        return crypto.seal(MoshNonce(serverSequence++, toClient = true), packet.encode())
    }

    private fun hostBytes(text: String): ByteArray =
        ProtoWriter().bytes(
            1,
            ProtoWriter().bytes(2, ProtoWriter().bytes(4, text.toByteArray()).toByteArray()).toByteArray(),
        ).toByteArray()

    /**
     * Brings the session to where a real one is after its first exchange.
     *
     * It matters because mosh starts from a deliberately pessimistic round trip of a second, which
     * makes the frame rate four a second: until a real measurement arrives, typing waits up to
     * 250 ms to go out. The server's log says the same thing in its own words — `frame rate=4.00`
     * on the first packets. After one echoed timestamp the estimate is the truth and the frame
     * rate is mosh's 50 a second.
     */
    private fun handshake() {
        transport.tick(1_000)
        transport.onDatagram(fromServer(now = 1_050, reply = MoshTiming.stamp(1_030)), 1_050)
        assertEquals(20.0, transport.timing.srtt, 0.01)
    }

    // ───────────────────────────── opening and heartbeat ─────────────────────────────

    @Test fun `the first tick opens the conversation`() {
        val datagrams = transport.tick(1_000)
        assertEquals(1, datagrams.size)
        val instruction = ours(datagrams.single())
        assertEquals(MoshInstruction.PROTOCOL_VERSION, instruction.protocolVersion)
        assertEquals(0L, instruction.oldNumber)
        assertEquals("an empty state we have not sent before", 1L, instruction.newNumber)
        assertEquals(0, instruction.diff.size)
    }

    @Test fun `with nothing happening, one heartbeat every three seconds`() {
        transport.tick(1_000)
        assertTrue("silence until the heartbeat is due", transport.tick(2_000).isEmpty())
        assertTrue(transport.tick(3_999).isEmpty())
        assertEquals(1, transport.tick(4_000).size)
        assertTrue(transport.tick(5_000).isEmpty())
        assertEquals(1, transport.tick(7_000).size)
    }

    @Test fun `the heartbeat backs off while nothing answers`() {
        handshake()                                  // last heard at 1_050
        // Drive the loop the way the socket loop does — sleep until nextWakeup, tick there — and
        // write down when a datagram actually leaves. Nothing answers for the whole run.
        val gaps = ArrayList<Long>()
        var last = 1_000L                            // the handshake's own tick was the last send
        while (last - 1_000L <= 60 * 60_000L && gaps.size < 500) {
            val now = transport.nextWakeup()
            if (transport.tick(now).isNotEmpty()) {
                gaps.add(now - last)
                last = now
            }
        }

        assertEquals("the first probes are still mosh's three seconds",
            listOf(MoshTransport.ACK_INTERVAL, MoshTransport.ACK_INTERVAL, MoshTransport.ACK_INTERVAL),
            gaps.take(3))
        assertEquals("it never speeds up again on its own", gaps.sorted(), gaps)
        assertEquals("and it stops growing at the ceiling",
            MoshTransport.MAX_ACK_INTERVAL, gaps.last())
        // The number that matters, and the reason a session may now be told to last a whole day:
        // an hour of silence costs 86 packets where a flat three seconds costs 1200.
        assertEquals("an hour of silence, in packets", 86, gaps.size)
    }

    @Test fun `typing after an outage puts the probe back to three seconds`() {
        handshake()
        var last = 1_050L
        repeat(60) {
            val now = transport.nextWakeup()
            if (transport.tick(now).isNotEmpty()) last = now
        }
        // Backed off to the ceiling by now, with the network still gone.
        assertEquals(last + MoshTransport.MAX_ACK_INTERVAL, transport.nextWakeup())

        // Somebody picks the phone up and types. The tick that follows a keystroke is part of the
        // contract — the loop ticks after every event — and from there the keystroke leaves at the
        // frame rate rather than waiting out the backed-off heartbeat.
        val typedAt = last + 1_000
        transport.type("x".toByteArray())
        assertTrue("the tick after a keystroke carries nothing yet", transport.tick(typedAt).isEmpty())
        assertTrue("but it schedules the send at once, not a minute out",
            transport.nextWakeup() <= typedAt + MoshTransport.ACK_INTERVAL)
        var sentAt = -1L
        repeat(10) {
            if (sentAt < 0) {
                val now = maxOf(transport.nextWakeup(), typedAt)
                if (transport.tick(now).isNotEmpty()) sentAt = now
            }
        }
        assertTrue("the typed state left the phone", sentAt > 0)
        assertEquals("and the next probe is back at three seconds",
            sentAt + MoshTransport.ACK_INTERVAL, transport.nextWakeup())
    }

    @Test fun `the wakeup time is when something is actually due`() {
        transport.tick(1_000)
        assertEquals(4_000L, transport.nextWakeup())
    }

    // ───────────────────────────── typing ─────────────────────────────

    @Test fun `a burst of keys leaves as one packet`() {
        handshake()
        transport.type("a".toByteArray())
        // Within the minimum delay nothing goes out: that is what makes a burst one packet.
        assertTrue(transport.tick(1_062).isEmpty())
        transport.type("b".toByteArray())
        transport.type("c".toByteArray())

        val datagrams = transport.tick(1_075)
        assertEquals(1, datagrams.size)
        val instruction = ours(datagrams.single())
        assertEquals("the keys are coalesced", listOf("abc"), keystrokesIn(instruction.diff))
    }

    @Test fun `a resize travels in order with the typing around it`() {
        handshake()
        transport.type("x".toByteArray())
        transport.resize(100, 40)
        transport.type("y".toByteArray())

        transport.tick(1_060)                       // notices it and schedules
        val instruction = ours(transport.tick(1_075).single())
        val extensions = ArrayList<Int>()
        val outer = ProtoReader(instruction.diff)
        outer.forEachField { _, _ ->
            val inner = ProtoReader(outer.readBytes())
            inner.forEachField { ext, wire ->
                extensions.add(ext)
                inner.skip(wire)
            }
        }
        assertEquals("keystroke, resize, keystroke", listOf(2, 3, 2), extensions)
    }

    @Test fun `a long paste is split across datagrams and arrives whole`() {
        handshake()
        // Deliberately incompressible: a repeating pattern of this length would come out of zlib
        // small enough to fit one datagram and the fragmentation would never be exercised.
        val paste = ByteArray(4_000)
        java.util.Random(7).nextBytes(paste)
        transport.type(paste)
        transport.tick(1_060)
        val datagrams = transport.tick(1_075)
        assertTrue("4000 incompressible bytes do not fit in one datagram", datagrams.size > 1)
        assertEquals(listOf(String(paste, Charsets.ISO_8859_1)), keystrokesIn(reassemble(datagrams).diff))
    }

    // ───────────────────────────── acknowledgement and retransmission ─────────────────────────────

    @Test fun `a state nobody acknowledges is offered again`() {
        handshake()
        transport.type("hello".toByteArray())
        transport.tick(1_060)
        val first = ours(transport.tick(1_075).single())
        assertTrue(transport.tick(1_100).isEmpty())

        // Past the round-trip timeout with no acknowledgement, the state stops being assumed
        // received and the same diff goes out again under the same number.
        val again = ours(transport.tick(1_300).single())
        assertEquals("the same state, offered again", first.newNumber, again.newNumber)
        assertEquals("carrying the same typing", keystrokesIn(first.diff), keystrokesIn(again.diff))
        // And computed from further back: by now we do not believe the earlier state arrived
        // either, so the diff is rebuilt from the oldest one the server can still be holding.
        assertTrue("rewound from ${first.oldNumber} to ${again.oldNumber}", again.oldNumber < first.oldNumber)
    }

    @Test fun `an acknowledged state is not offered again`() {
        handshake()
        transport.type("hello".toByteArray())
        transport.tick(1_060)
        val sent = ours(transport.tick(1_075).single())

        transport.onDatagram(fromServer(now = 1_100, oldNumber = 1, newNumber = 2, ackNumber = sent.newNumber), 1_100)
        // Only the heartbeat from here on: there is nothing outstanding.
        val later = transport.tick(1_300)
        assertTrue("nothing to retransmit", later.isEmpty() || ours(later.single()).diff.isEmpty())
    }

    @Test fun `what the host says reaches the listener and is acknowledged quickly`() {
        handshake()
        transport.onDatagram(fromServer(now = 1_100, oldNumber = 1, newNumber = 2, diff = hostBytes("hi there")), 1_100)
        assertEquals("hi there", hostOutput.toString())

        // Data owes an acknowledgement within a hundred milliseconds rather than at the next
        // heartbeat, and the tick that notices it is what schedules it: an I/O loop therefore has
        // to tick after every datagram and then wait until nextWakeup, which is what the socket loop does.
        assertTrue(transport.tick(1_150).isEmpty())
        assertEquals(1_250L, transport.nextWakeup())
        assertEquals(2L, ours(transport.tick(1_250).single()).ackNumber)
    }

    @Test fun `a resize and an echo ack from the host are passed on`() {
        handshake()
        val diff = ProtoWriter()
            .bytes(1, ProtoWriter().bytes(3, ProtoWriter().varint(5, 132).varint(6, 43).toByteArray()).toByteArray())
            .bytes(1, ProtoWriter().bytes(7, ProtoWriter().varint(8, 9).toByteArray()).toByteArray())
            .toByteArray()
        transport.onDatagram(fromServer(now = 1_100, oldNumber = 1, newNumber = 2, diff = diff), 1_100)
        assertEquals(listOf(132 to 43), resizes)
        assertEquals(listOf(9L), echoAcks)
    }

    @Test fun `the same frame twice is applied once`() {
        handshake()
        transport.onDatagram(fromServer(now = 1_100, oldNumber = 1, newNumber = 2, diff = hostBytes("once")), 1_100)
        // A retransmission: a new fragment id, the same instruction.
        transport.onDatagram(fromServer(now = 1_150, oldNumber = 1, newNumber = 2, diff = hostBytes("once")), 1_150)
        assertEquals("once", hostOutput.toString())
    }

    @Test fun `a diff against a state we do not hold is left alone`() {
        handshake()
        // We hold state 1. This one claims to start from 5, so applying it would corrupt the
        // screen; it must not be applied, and what we acknowledge must still be what we hold.
        transport.onDatagram(fromServer(now = 1_100, oldNumber = 5, newNumber = 6, diff = hostBytes("lost")), 1_100)
        assertEquals("", hostOutput.toString())
        assertEquals(
            "still acknowledging the state we really hold",
            1L, ours(transport.tick(1_150).single()).ackNumber,
        )
    }

    @Test fun `a frame we cannot use still gets an answer at once`() {
        handshake()
        // The server is behind: it does not yet know which state we hold, so it is sending — and
        // resending, at frame rate — a diff we have to throw away. It goes on doing that until it
        // hears which state we hold, so the acknowledgement is due *now* and not [ACK_DELAY]
        // later: on a real link, at a hundred milliseconds of round trip, those delayed
        // acknowledgements were measured as half a second a keystroke.
        transport.onDatagram(fromServer(now = 1_100, oldNumber = 0, newNumber = 7, diff = hostBytes("lost")), 1_100)
        assertEquals("the ack is owed at once, not after a delay", 1_100L, transport.nextWakeup())
        assertEquals(1L, ours(transport.tick(1_150).single()).ackNumber)
    }

    @Test fun `a frame from a state the screen can go back to is used, not thrown away`() {
        handshake()
        // We hold state 1 and the screen can be put back to it — which is what the glue answers
        // when it has a copy. The far end is a state behind, as a round trip of latency makes it:
        // it diffs from 1 while we are already showing 1's successor.
        transport.onDatagram(fromServer(now = 1_100, oldNumber = 1, newNumber = 2, diff = hostBytes("first")), 1_100)
        assertEquals("first", hostOutput.toString())
        // State 1 is the handshake's own frame; 2 is this one.
        assertEquals("every state reached is offered for keeping", listOf(1L, 2L), reached)

        canReturnTo.add(1)
        transport.onDatagram(fromServer(now = 1_200, oldNumber = 1, newNumber = 3, diff = hostBytes("-again")), 1_200)
        assertEquals("the frame was applied on top of the screen it was computed against",
            "first-again", hostOutput.toString())
        assertEquals("and the screen was asked to go back to exactly that state", listOf(1L), returned)
        assertEquals(1, transport.returnedToState)
        assertEquals(0, transport.staleFrames)
        assertEquals("and the newer state is what we now hold", listOf(1L, 2L, 3L), reached)
        // Whichever tick carries it — the loop ticks after every datagram and again on the
        // deadline — the next thing we send acknowledges the state the frame produced.
        val answers = transport.tick(1_200) + transport.tick(1_300)
        assertEquals("acknowledging the state the frame produced", 3L, ours(answers.first()).ackNumber)
    }

    @Test fun `a frame from a state the screen cannot go back to is still thrown away`() {
        handshake()
        // Nothing in canReturnTo: the past is too old, or the terminal has changed shape.
        transport.onDatagram(fromServer(now = 1_100, oldNumber = 5, newNumber = 6, diff = hostBytes("lost")), 1_100)
        assertEquals("", hostOutput.toString())
        assertEquals(1, transport.staleFrames)
        assertEquals(0, transport.returnedToState)
        assertEquals("and said so at once", 1L, ours(transport.tick(1_150).single()).ackNumber)
    }

    @Test fun `a frame already applied cannot be applied a second time`() {
        handshake()
        // The screen can be put back to 1, which is the arrangement that makes a late frame
        // usable — and the same arrangement is what made a *replayed* one usable.
        canReturnTo.add(1)
        val frame = fromServer(now = 1_100, oldNumber = 1, newNumber = 2, diff = hostBytes("one"))
        assertEquals(MoshTransport.Arrival.Fresh, transport.onDatagram(frame, 1_100))
        transport.onDatagram(fromServer(now = 1_200, oldNumber = 2, newNumber = 3, diff = hostBytes("two")), 1_200)
        assertEquals("onetwo", hostOutput.toString())

        // The same datagram again, byte for byte. Nothing was forged and no key was needed: it is
        // a copy of one that already crossed the network, which anyone on the path can make. It
        // used to put the screen back to state 1 and draw state 2 on top, so the terminal showed
        // the past and acknowledged it — and plain reordering did the same thing by accident.
        assertEquals(MoshTransport.Arrival.Duplicate, transport.onDatagram(frame, 1_300))
        assertEquals("the screen did not go backwards", "onetwo", hostOutput.toString())
        assertEquals("and was not asked to", emptyList<Long>(), returned)
        assertEquals(listOf(1L, 2L, 3L), reached)
        val answers = transport.tick(1_400) + transport.tick(1_500)
        assertEquals(3L, ours(answers.first()).ackNumber)
    }

    @Test fun `two frames arriving the wrong way round leave the newer one in place`() {
        handshake()
        canReturnTo.add(1)
        // Both diffed against state 1, which is what a far end does while it waits to hear which
        // state we hold: the second is a newer picture of the same screen.
        val second = fromServer(now = 1_100, oldNumber = 1, newNumber = 2, diff = hostBytes("half"))
        val third = fromServer(now = 1_150, oldNumber = 1, newNumber = 3, diff = hostBytes("whole"))
        // They overtake each other on the way. Nothing is wrong with the network: this is UDP.
        transport.onDatagram(third, 1_200)
        assertEquals("whole", hostOutput.toString())
        assertEquals(MoshTransport.Arrival.Duplicate, transport.onDatagram(second, 1_210))
        assertEquals("the older picture was not drawn over the newer one", "whole", hostOutput.toString())
        assertEquals(listOf(1L, 3L), reached)
        val said = transport.tick(1_300) + transport.tick(1_400)
        assertEquals("and we still say we are at 3", 3L, ours(said.first()).ackNumber)
    }

    @Test fun `a datagram that does not authenticate is not even an arrival`() {
        handshake()
        val junk = ByteArray(40) { 7 }
        assertEquals(MoshTransport.Arrival.Stray, transport.onDatagram(junk, 1_100))
        assertEquals(1, transport.strayDatagrams)
    }

    @Test fun `every state we accept is acknowledged without waiting for the heartbeat`() {
        handshake()
        // Even one that carried nothing to show. Mosh marks only a *data* acknowledgement owed and
        // can afford to, because its client keeps a history of screens and applies a frame diffed
        // against an older one instead of dropping it. We keep one screen, so a far end that has
        // lost track of which state we hold costs us a round trip per frame — and being slow to
        // tell it is the one thing this design cannot afford.
        transport.onDatagram(fromServer(now = 1_100, oldNumber = 1, newNumber = 2, diff = ByteArray(0)), 1_100)
        // The scheduling happens in a tick, which is what the loop does after every datagram.
        assertTrue(transport.tick(1_100).isEmpty())
        assertEquals("nothing to show, and still an ack owed", 1_200L, transport.nextWakeup())
        assertEquals(2L, ours(transport.tick(1_200).single()).ackNumber)
    }

    @Test fun `our own datagram played back at us is refused`() {
        val mine = transport.tick(1_000).single()
        try {
            transport.onDatagram(mine, 1_100)
            fail("a to-server packet arriving at the client is our own")
        } catch (e: MoshProtocolException) {
            assertTrue(e.message!!.contains("played back"))
        }
    }

    /**
     * A packet that fails its tag is dropped where it lands, without a word and without a throw:
     * anyone can send one to an open UDP port, so it is the weather rather than a fault of the
     * session's. What this asserts is therefore stronger than the exception it used to expect —
     * that nothing of it was believed, and that it was counted apart from what arrives under our
     * own key.
     */
    @Test fun `a packet that fails its integrity check is dropped and tallied`() {
        transport.tick(1_000)
        val before = transport.receivedDatagrams
        val bad = fromServer(now = 1_100).copyOf()
        bad[bad.size - 2] = (bad[bad.size - 2].toInt() xor 0xFF).toByte()

        transport.onDatagram(bad, 1_100)

        assertEquals("a tampered datagram must not count as heard", before, transport.receivedDatagrams)
        assertEquals("and it must be tallied as a stray", 1, transport.strayDatagrams)
    }

    // ───────────────────────────── timing and roaming ─────────────────────────────

    @Test fun `the round trip is measured from the echoed timestamp`() {
        transport.tick(1_000)
        assertEquals("mosh's pessimistic first guess", 1000.0, transport.timing.srtt, 0.01)
        // The server echoes a timestamp of ours from 40 ms ago.
        transport.onDatagram(fromServer(now = 2_000, reply = MoshTiming.stamp(1_960)), 2_000)
        assertEquals("the first measurement replaces the guess outright", 40.0, transport.timing.srtt, 0.01)
        assertEquals("and the frame rate follows it", MoshTiming.SEND_INTERVAL_MIN, transport.timing.sendInterval())
    }

    @Test fun `the local port is hopped only when nothing is getting through`() {
        handshake()
        transport.type("a".toByteArray())
        transport.tick(1_060)
        val sent = ours(transport.tick(1_075).single())
        transport.onDatagram(fromServer(now = 1_100, oldNumber = 1, newNumber = 2, ackNumber = sent.newNumber), 1_100)
        assertTrue("something round-tripped just now", !transport.shouldHopLocalPort(1_200, lastHopAt = 0))

        // Ten seconds of silence is mosh's threshold for suspecting the local binding.
        assertTrue(transport.shouldHopLocalPort(12_000, lastHopAt = 0))
        assertTrue("and not twice in a row", !transport.shouldHopLocalPort(12_000, lastHopAt = 11_000))
    }

    // ───────────────────────────── closing ─────────────────────────────

    @Test fun `the closing handshake claims the shutdown state until it is acknowledged`() {
        handshake()
        transport.startShutdown(1_100)
        val instruction = ours(transport.tick(1_200).single())
        assertEquals("all ones, as an unsigned 64-bit number", MoshTransport.SHUTDOWN_NUMBER, instruction.newNumber)
        assertTrue(!transport.shutdownAcknowledged)

        transport.onDatagram(
            fromServer(now = 1_300, oldNumber = 1, newNumber = 2, ackNumber = MoshTransport.SHUTDOWN_NUMBER), 1_300,
        )
        assertTrue("the server has seen us go", transport.shutdownAcknowledged)
    }

    @Test fun `a closing handshake nobody answers gives up`() {
        handshake()
        transport.startShutdown(1_100)
        assertTrue(!transport.shutdownTimedOut(1_200))
        assertTrue("after ten seconds there is nobody there", transport.shutdownTimedOut(11_200))
    }

    @Test fun `a server that goes away is acknowledged and reported`() {
        handshake()
        transport.onDatagram(fromServer(now = 1_100, oldNumber = 1, newNumber = MoshTransport.SHUTDOWN_NUMBER), 1_100)
        assertTrue(transport.counterpartyShutdown)
        assertEquals(MoshTransport.SHUTDOWN_NUMBER, ours(transport.tick(1_200).single()).ackNumber)
    }

    /**
     * The last frame of a session rides on the goodbye, and used to be thrown away.
     *
     * `mosh-server` puts the final screen update in the very instruction that announces it is
     * leaving. Noticing the shutdown and returning lost whatever was printed last: the session
     * ended showing the prompt as it had been *before* the command, so the line typed and whatever
     * the shell answered never appeared. It is why the details of a failed jump came back empty,
     * and it was never only about jumps — any session could lose its last output before an exit.
     *
     * Found on the iOS client and reported as being here too, which it was.
     */
    @Test fun `the screen update carried by the goodbye is applied`() {
        handshake()
        transport.onDatagram(fromServer(now = 1_100, oldNumber = 1, newNumber = 2, diff = hostBytes("before")), 1_100)
        transport.onDatagram(
            fromServer(now = 1_150, oldNumber = 2, newNumber = MoshTransport.SHUTDOWN_NUMBER, diff = hostBytes("\r\nlast word")),
            1_150,
        )
        assertEquals("before\r\nlast word", hostOutput.toString())
        assertTrue("the shutdown is still noticed", transport.counterpartyShutdown)
    }

    @Test fun `and painted once, however often the goodbye is repeated`() {
        // The server repeats it until it is acknowledged, and every repeat is a fresh packet with
        // its own sequence number — the replay filter lets all of them through, so the guard
        // against painting twice has to be where the shutdown is handled.
        handshake()
        transport.onDatagram(fromServer(now = 1_100, oldNumber = 1, newNumber = 2, diff = hostBytes("before")), 1_100)
        for (now in longArrayOf(1_150, 1_200, 1_250, 1_300)) {
            transport.onDatagram(
                fromServer(now = now, oldNumber = 2, newNumber = MoshTransport.SHUTDOWN_NUMBER, diff = hostBytes("\r\nlast word")),
                now,
            )
        }
        assertEquals("before\r\nlast word", hostOutput.toString())
    }

    @Test fun `a goodbye computed against a screen we are not at is still refused`() {
        // Being the last frame does not make it safe to draw on a screen it was not computed
        // against: the rule the ordinary frames follow holds here too.
        handshake()
        transport.onDatagram(fromServer(now = 1_100, oldNumber = 1, newNumber = 2, diff = hostBytes("before")), 1_100)
        transport.onDatagram(
            fromServer(now = 1_150, oldNumber = 7, newNumber = MoshTransport.SHUTDOWN_NUMBER, diff = hostBytes("not ours")),
            1_150,
        )
        assertEquals("before", hostOutput.toString())
        assertTrue(transport.counterpartyShutdown)
    }

    @Test fun `and is applied when the screen can be put back to it`() {
        handshake()
        transport.onDatagram(fromServer(now = 1_100, oldNumber = 1, newNumber = 2, diff = hostBytes("before")), 1_100)
        canReturnTo.add(7)
        transport.onDatagram(
            fromServer(now = 1_150, oldNumber = 7, newNumber = MoshTransport.SHUTDOWN_NUMBER, diff = hostBytes("\r\nlast word")),
            1_150,
        )
        assertEquals("before\r\nlast word", hostOutput.toString())
        assertEquals(listOf(7L), returned)
    }

    // ───────────────────────────── chaff ─────────────────────────────

    @Test fun `two identical packets do not look identical on the wire`() {
        // The padding is random, so the length of a datagram says nothing about what was typed.
        handshake()
        transport.type("a".toByteArray())
        transport.tick(1_060)
        val first = transport.tick(1_075).single()
        val sizes = HashSet<Int>()
        repeat(40) {
            val t = MoshTransport(crypto, listener)
            t.tick(1_000)
            t.type("a".toByteArray())
            t.tick(1_200)
            sizes.add(t.tick(1_300).single().size)
        }
        assertTrue("the same keystroke does not always make the same size: $sizes", sizes.size > 1)
        assertNotEquals(0, first.size)
    }

    private fun keystrokesIn(diff: ByteArray): List<String> {
        val out = ArrayList<String>()
        val outer = ProtoReader(diff)
        outer.forEachField { _, _ ->
            val inner = ProtoReader(outer.readBytes())
            inner.forEachField { ext, wire ->
                if (ext == 2) {
                    val keystroke = ProtoReader(inner.readBytes())
                    keystroke.forEachField { field, w ->
                        if (field == 4) out.add(String(keystroke.readBytes(), Charsets.ISO_8859_1))
                        else keystroke.skip(w)
                    }
                } else {
                    inner.skip(wire)
                }
            }
        }
        return out
    }
}
