package com.sshborg.data.ssh

import java.util.concurrent.ConcurrentHashMap

/**
 * The forwards this process holds, so that the second session to a host finds the first one's
 * work instead of fighting it.
 *
 * Two sessions of the same host — a terminal and a file browser — carry the same rules, and a
 * listening socket cannot be opened twice. Without this the second one's bind fails, which
 * before [ForwardOutcome] existed meant the second *connection* failed. The tunnel the first
 * session opened is a tunnel; the second has nothing to do but say so.
 *
 * Only the same rule to the same host counts as already open. A different host wanting the same
 * port is a real clash — the tunnel there goes somewhere else — and is left to fail on its own,
 * so that what is reported is what the OS or the server actually said rather than a guess of
 * ours. A holder whose session has gone is forgotten on the way past; nothing watches.
 */
internal class ForwardRegistry {

    private class Held(val host: String, val rule: PortForwarding, val alive: () -> Boolean)

    private val held = ConcurrentHashMap<String, Held>()

    /** Where a rule listens: the one thing two rules cannot share. */
    private fun key(host: String, rule: PortForwarding): String = when (rule.direction) {
        // A port on this phone, whoever the session belongs to.
        ForwardDirection.LOCAL -> "L ${rule.bindAddress ?: "127.0.0.1"}:${rule.bindPort}"
        // A port on that server, so the same number on two servers is two different things.
        ForwardDirection.REMOTE -> "R $host ${rule.bindAddress ?: "localhost"}:${rule.bindPort}"
    }

    /** Whether this exact rule is already open, for this host, from a session still alive. */
    fun alreadyOpen(host: String, rule: PortForwarding): Boolean {
        sweep()
        val h = held[key(host, rule)] ?: return false
        return h.host == host && h.rule == rule
    }

    /** Records a rule that opened, and how to tell later that its session has gone. */
    fun hold(host: String, rule: PortForwarding, alive: () -> Boolean) {
        held[key(host, rule)] = Held(host, rule, alive)
    }

    private fun sweep() {
        held.entries.removeIf { !it.value.alive() }
    }

    /** How many rules are held — for the tests, and for nothing else. */
    internal fun size(): Int { sweep(); return held.size }
}
