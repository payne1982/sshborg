package com.sshborg.data.ssh

/** Which end of the connection listens. */
enum class ForwardDirection {
    /** `-L`: the phone listens, the server dials out. */
    LOCAL,

    /** `-R`: the server listens, the phone dials out. */
    REMOTE,
}

/**
 * One forwarding rule.
 *
 * [bindAddress] is where the listening end listens and [bindPort] the port it listens on; what
 * comes in is carried to [targetHost]:[targetPort], dialled from the *other* end. Which end is
 * which is [direction], and that is the whole difference between `-L` and `-R`.
 *
 * A null [bindAddress] means loopback at the listening end — 127.0.0.1 here, and for `-R`
 * whatever the server makes of `localhost`. It is never "every interface" by default: a rule
 * written in four words should not be what opens a port to the network around it.
 */
data class PortForwarding(
    val bindAddress: String? = null,
    val bindPort: Int,
    val targetHost: String,
    val targetPort: Int,
    val direction: ForwardDirection = ForwardDirection.LOCAL,
)

/**
 * Parses the host's forwarding field: one rule per line, in ssh's own syntax.
 *
 *     8080:localhost:80              a -L rule, listening on 127.0.0.1 here
 *     -L 0.0.0.0:8080:localhost:80   the same, open to the network this phone is on
 *     -R 9000:localhost:8080         the server listens, and reaches a server on this phone
 *     -R *:9000:localhost:8080       the same, on every interface the server allows
 *
 * The direction prefix is optional and `-L` is what a line without one has always meant, so
 * every rule written before `-R` existed still parses the same way.
 *
 * A line that cannot be read is skipped rather than refused. That is not kindness: this field is
 * free text in the host editor, and a half-typed rule should not be able to stop a connection.
 * What it costs — a rule silently doing nothing — is why each rule now reports what became of it.
 */
fun parsePortForwardings(raw: String?): List<PortForwarding> {
    if (raw.isNullOrBlank()) return emptyList()
    return raw.lines().mapNotNull { line ->
        var spec = line.trim()
        if (spec.isEmpty()) return@mapNotNull null
        val direction = when {
            spec.startsWith("-L", ignoreCase = true) -> ForwardDirection.LOCAL
            spec.startsWith("-R", ignoreCase = true) -> ForwardDirection.REMOTE
            else -> null
        }
        if (direction != null) spec = spec.substring(2).trim()
        if (spec.isEmpty()) return@mapNotNull null
        val parts = spec.split(":")
        val (bind, rest) = when (parts.size) {
            3 -> null to parts
            4 -> parts[0].trim().takeIf { it.isNotEmpty() } to parts.drop(1)
            else -> return@mapNotNull null
        }
        PortForwarding(
            bindAddress = bind,
            bindPort    = rest[0].trim().toIntOrNull() ?: return@mapNotNull null,
            targetHost  = rest[1].trim().takeIf { it.isNotEmpty() } ?: return@mapNotNull null,
            targetPort  = rest[2].trim().toIntOrNull() ?: return@mapNotNull null,
            direction   = direction ?: ForwardDirection.LOCAL,
        )
    }
}

/** A single jump host in a ProxyJump chain. */
data class JumpHost(
    val host: String,
    val port: Int,
    /** If null, the target host's username is used for this hop. */
    val username: String?,
    /** Known-hosts line for this jump host — null on first connect, non-null on subsequent connects. */
    val knownHostsEntry: String?,
    /**
     * Explicit auth for this hop. If null, the target host's auth is used (simple-mode behaviour).
     * Set when the jump host comes from the host-list (each hop has its own credentials).
     */
    val auth: SshAuth? = null,
    /**
     * DB id of the HostEntity this hop was built from (host-list mode only).
     * Used to persist newly-seen host keys back to the jump host's own record.
     */
    val hostId: Long? = null,
)

/** All parameters needed to open an SSH connection. */
data class SshConnectionParams(
    val hostname: String,
    val port: Int = 22,
    val username: String,
    val auth: SshAuth,
    val agentForwarding: Boolean = false,
    /** If null, fingerprint verification is skipped (only on first connect) */
    val knownHostsEntry: String? = null,
    /** Ordered list of SSH jump hosts to tunnel through before reaching the target. */
    val jumpHosts: List<JumpHost> = emptyList(),
    /** Local port-forwarding rules to activate after connecting. */
    val portForwardings: List<PortForwarding> = emptyList(),
    /** If true, legacy/weak ciphers are appended to the negotiation list (for old servers). */
    val allowLegacyCiphers: Boolean = false,
    /**
     * Which address family to prefer when the name has both: `auto`, `ipv4` or `ipv6`.
     *
     * `auto` is what this app has always done — the resolver's own order, which on Android
     * prefers IPv6. It is worth choosing only because of mosh, whose session is bound to the
     * family it was born on and can therefore only follow a phone between networks that both have
     * it. A preference and not a demand: if the chosen family has no address, the other is used.
     *
     * Ignored when the connection goes through a jump chain, where there is no socket of ours to
     * aim at an address. A mosh session reached from a bastion is not that case: the chain is
     * walked by the bastion's own ssh and this connection dials the bastion directly, so the
     * family asked for is the family it is born on, exactly as for a host with no chain.
     */
    val addressFamily: String = "auto",
)

sealed interface SshAuth {
    data class Password(val password: String) : SshAuth
    data class PublicKey(val privateKeyPem: String, val passphrase: String? = null) : SshAuth

    /**
     * No password in hand: it is asked for during the connection, at the moment the server asks
     * for it.
     *
     * That moment is the only one at which the server's banner can be put in front of the person
     * typing, because the banner arrives as part of authentication — a prompt raised before the
     * connect has nothing to show yet. It also means the host is known to be reachable before
     * anyone types anything.
     */
    object Interactive : SshAuth
}

/**
 * Parses a jump-hosts string ("user@host1:22,host2:port") and a newline-delimited known_hosts
 * blob into a list of [JumpHost].
 *
 * Each token format: [user@]host[:port]  — user and port are optional.
 */
fun parseJumpHosts(raw: String?, knownKeysBlob: String?): List<JumpHost> {
    if (raw.isNullOrBlank()) return emptyList()
    // Build a map: "host:port" -> known_hosts line.
    // JSch writes port-22 entries as "hostname ..." and non-22 entries as "[hostname]:port ...".
    // Normalise both to "host:port" so the lookup below always works regardless of port.
    val keysByHost: Map<String, String> = knownKeysBlob
        ?.lines()
        ?.filter { it.isNotBlank() }
        ?.mapNotNull { line ->
            val marker = line.substringBefore(" ")
            val canonical = if (marker.startsWith("[")) {
                // [host]:port format
                val h = marker.substringAfter("[").substringBefore("]")
                val p = marker.substringAfterLast("]:").toIntOrNull() ?: 22
                "$h:$p"
            } else {
                // bare hostname → port 22
                "$marker:22"
            }
            canonical to line
        }
        ?.toMap()
        ?: emptyMap()
    return raw.split(",").mapNotNull { token ->
        val trimmed = token.trim()
        if (trimmed.isEmpty()) return@mapNotNull null

        // Split off optional username: user@host:port
        val atIdx = trimmed.indexOf('@')
        val username: String?
        val hostPort: String
        if (atIdx != -1) {
            username = trimmed.substring(0, atIdx).takeIf { it.isNotEmpty() }
            hostPort = trimmed.substring(atIdx + 1)
        } else {
            username = null
            hostPort = trimmed
        }

        // Split host:port — only treat the suffix as a port if it's a valid port number,
        // so that plain hostnames with dots (e.g. server.example.com) are never mangled.
        val lastColon = hostPort.lastIndexOf(':')
        val host: String
        val port: Int
        if (lastColon == -1) {
            host = hostPort
            port = 22
        } else {
            val possiblePort = hostPort.substring(lastColon + 1).toIntOrNull()
            if (possiblePort != null && possiblePort in 1..65535) {
                host = hostPort.substring(0, lastColon)
                port = possiblePort
            } else {
                host = hostPort
                port = 22
            }
        }

        JumpHost(host, port, username, keysByHost["$host:$port"])
    }
}
