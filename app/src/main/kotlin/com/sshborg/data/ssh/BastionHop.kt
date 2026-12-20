package com.sshborg.data.ssh

/**
 * The one `ssh` line typed into a bastion's own terminal to reach the host behind it.
 *
 * It exists because mosh cannot be tunnelled. A jump hop is an SSH channel inside the hop's own
 * connection, and mosh has no channels at all: it carries one terminal's screen state over UDP
 * and nothing else. So when a host's first hop is itself a mosh host, the session is made *to
 * the bastion* over mosh and the rest of the way is walked by the bastion's own ssh client.
 *
 * That is not a consolation prize. The terminal then lives on a machine whose network does not
 * change, which is the arrangement mosh's own documentation recommends over any attempt to jump:
 * the phone's walk from Wi-Fi to a carrier touches only the hop mosh protects, and the inward
 * `ssh` is server to server and never notices.
 *
 * The rest of the chain is handed over as `-J` rather than typed one hop at a time. `ssh h1;
 * ssh h2` does not nest — `;` runs the second one back on the bastion once the first has exited
 * — and writing the lines ahead of one another is a race against every prompt the hops raise,
 * where a host-key question or a password prompt eats the line that was already in flight. One
 * command, walked by a client that knows how to wait for its own prompts.
 *
 * It ends with `; exit`, so that logging out of the target ends the session instead of leaving
 * the person on a bastion they never asked to be on: the shell goes, `mosh-server` goes with it,
 * and the terminal closes the way it does for any other host. The `;` is the same property that
 * makes it the wrong separator for chaining hops — it runs back on the bastion once ssh has
 * exited — which here is exactly the moment the shell has nothing left to do.
 *
 * A bare `exit`, and not `[ $? = 255 ] || exit` to keep ssh's own failures on screen. The line is
 * typed into whatever login shell the bastion happens to run, and `$?` is not that shell's exit
 * status everywhere: tcsh spells it `$status`, and fish has a parse error written specially for
 * `$?`, which would mean the whole line is refused and **not even the ssh runs**. `exit` is the
 * one word sh, bash, zsh, ash, fish and tcsh all read the same way, and a jump that works
 * everywhere is worth more than an error message that survives.
 *
 * What it costs is that error message: a refused host key, three wrong passwords, no route — ssh
 * prints why and the shell exiting behind it carries the screen away. Before, the person was left
 * on the bastion to read it.
 */
object BastionHop {

    /** A machine on the composed command line. */
    data class Endpoint(val user: String, val host: String, val port: Int)

    /**
     * What may appear in a name that we put on somebody else's shell command line.
     *
     * The line is typed into an interactive shell on the bastion, so a name carrying a space, a
     * quote or a `$` would stop being one argument. Everything a host name or a user name can
     * legally hold is in here, brackets and `%` included for an IPv6 literal with a scope id;
     * anything else means the line is not composed at all.
     *
     * Quoting every name would have worked too, and it was the first thing tried. It was dropped
     * because this line is read by the person it is typed in front of — and edited by them, which
     * is the other thing they do with it — and `ssh '…'@'…'` is not a line anyone wants to meet.
     */
    private val SAFE = Regex("""[A-Za-z0-9._\-:\[\]%]+""")

    /** The port that needs no `-p` and no `:suffix`. */
    private const val DEFAULT_PORT = 22

    /**
     * The command, or null when a name on it would not survive the shell it is typed into.
     *
     * Ends with `; exit`: see the class for why the exit is part of this line rather than a
     * second one typed after it, and why it is a bare `exit`.
     *
     * @param target the host actually being reached — the row the person tapped.
     * @param through the hops after the bastion, in order; empty when the bastion is the only one.
     */
    fun compose(target: Endpoint, through: List<Endpoint> = emptyList()): String? {
        if (!isSafe(target)) return null
        if (through.any { !isSafe(it) }) return null
        return buildString {
            append("ssh")
            if (through.isNotEmpty()) {
                append(" -J ")
                append(through.joinToString(",") { hop ->
                    val port = if (hop.port != DEFAULT_PORT) ":${hop.port}" else ""
                    "${hop.user}@${bracketed(hop.host)}$port"
                })
            }
            if (target.port != DEFAULT_PORT) append(" -p ${target.port}")
            append(" ${target.user}@${target.host}")
            append("; exit")
        }
    }

    /**
     * How soon after the line is typed a clean end means the ssh failed rather than somebody
     * having logged out.
     *
     * Two seconds, and it is deliberately **mean**. Without a reading of ssh's exit status this
     * window is a guess, and the two ways of being wrong do not cost the same: a failure reported
     * as a logout costs somebody a reconnection to see the reason again, while a logout reported
     * as a failure is the app telling them something false about what just happened in front of
     * them. A guess is allowed to miss. It is not allowed to invent.
     *
     * Ten was tried, on the reasoning that the interval is not all ssh's: the inner ssh runs on
     * the bastion, so the phone's network has nothing to do with how fast a target refuses, but
     * the two ends of the interval are the phone's — the line going out, the end of the session
     * coming back — and the second carries `MoshTerminalTransport.FAREWELL_GRACE` with it on
     * every link there is. True, and not worth what it buys: ten seconds is long enough to hold a
     * real session that somebody opened by mistake and left at once, and that one would be told
     * its login had failed when it had not. Two seconds holds nothing that is not a failure.
     *
     * What this catches, then, is ssh's own refusals and only the immediate ones — a host key it
     * will not accept, no route to the target, a connection refused, a name that does not resolve
     * — each of which is printed before any prompt appears. Three wrong passwords take longer and
     * are not caught, and nor is a connection that times out, which takes ssh a couple of minutes.
     * Both are losses of a message, which is the cheap way to be wrong.
     */
    const val FAILED_WITHIN_MS = 2_000L

    /**
     * Whether a session that ended cleanly ended because this line failed.
     *
     * It has to be asked of the clock, because it cannot be asked of the shell. The line ends
     * with `; exit`, so ssh's own failure takes the bastion's shell with it and reaches us as an
     * ordinary clean exit — by then indistinguishable from a logout. The exit status would say
     * which of the two it was, and reading that status is the one thing no portable line can do:
     * see this object's own documentation for `$?` and the shells that do not have it. The time
     * between the line going out and the session ending is ours, measured on the phone, and needs
     * to know nothing about the shell on the other side.
     *
     * @param typedAt when the line went to the far end, or 0 when no line was ever typed — which
     *  is every session that is not a jump walked from a bastion, and they all answer false. That
     *  is the whole of the gate: nothing else changes behaviour because nothing else has a line.
     */
    fun failedRatherThanLoggedOut(typedAt: Long, endedAt: Long): Boolean =
        typedAt != 0L && endedAt - typedAt in 0..FAILED_WITHIN_MS

    /**
     * An IPv6 literal inside `-J` needs its brackets: `user@2001:db8::1:2222` has no reading, and
     * ssh's own answer to that is `user@[2001:db8::1]:2222`. The final target never takes a port
     * suffix — it gets `-p` — so it is left exactly as it was typed.
     */
    private fun bracketed(host: String): String =
        if (host.contains(':') && !host.startsWith("[")) "[$host]" else host

    /**
     * A name that begins with `-` is read by ssh as an option and not as a name, which is a way
     * onto the command line that the character whitelist does not close by itself: `-oSomething`
     * is made only of characters a host name may contain. Nothing legitimate starts with one.
     */
    private fun isSafe(e: Endpoint): Boolean =
        e.user.isNotBlank() && e.host.isNotBlank() &&
            !e.user.startsWith("-") && !e.host.startsWith("-") &&
            SAFE.matches(e.user) && SAFE.matches(e.host) && e.port in 1..65535
}
