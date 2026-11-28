package com.sshborg.data.ssh

/**
 * What became of one forwarding rule when the session came up.
 *
 * A rule used to be able to end a connection: the loop that activated them ran inside the
 * connect, so a port already taken threw, and an SSH session that was perfectly good was thrown
 * away with it. A rule is a wish about a port, not a condition of the login, and this is how the
 * wish reports back instead.
 */
data class ForwardOutcome(
    val rule: PortForwarding,
    val state: State,
    /** Why it did not open, in the words of whoever refused — the OS here, or sshd there. */
    val reason: String? = null,
) {
    enum class State {
        /** Listening, by this session. */
        OPEN,

        /**
         * The same rule to the same host is already open from another session of this app — the
         * terminal and the file browser on one host are two sessions, and they would otherwise
         * both try to bind the same port, the second one failing for having succeeded.
         */
        ALREADY_OPEN,

        /** It did not open. [reason] says what was said. */
        FAILED,
    }
}

/** The rule written the way the host editor takes it, which is how it is shown back. */
fun PortForwarding.spec(): String = buildString {
    append(if (direction == ForwardDirection.REMOTE) "-R " else "-L ")
    bindAddress?.let { append(it).append(':') }
    append(bindPort).append(':').append(targetHost).append(':').append(targetPort)
}
