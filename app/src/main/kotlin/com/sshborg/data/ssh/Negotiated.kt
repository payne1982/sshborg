package com.sshborg.data.ssh

import com.jcraft.jsch.JSch
import com.jcraft.jsch.Session

/**
 * What the two ends actually settled on, as opposed to what we offered.
 *
 * Read once, from JSch's own accessors, while the session is up — not parsed out of its log. The
 * log route was tried before, for the host key's fingerprint, and it failed in exactly the case
 * that mattered ([SshManager.fingerprintOf] carries the scar); these are public getters and
 * there is no reason to go near the text again.
 *
 * Everything here is a fact about one connection, so it travels with the session and is never
 * stored: a host's row says what to ask for, this says what was granted.
 */
data class Negotiated(
    val keyExchange: String,
    val hostKey: String,
    val cipherToServer: String,
    val cipherFromServer: String,
    val macToServer: String,
    val macFromServer: String,
    val strictKex: Boolean,
) {

    /** True when the key exchange would survive an adversary who keeps the recording. */
    val quantumSafeExchange: Boolean get() = isQuantumSafe(keyExchange)

    /** One line for a bug report: the two things a diagnosis asks about. */
    fun oneLine(): String = "$keyExchange / $cipherFromServer"

    companion object {

        /**
         * Whether a key-exchange name is one of the hybrids.
         *
         * By family rather than by a list of names, because the names grow: `mlkem768x25519`,
         * `mlkem768nistp256`, `mlkem1024nistp384`, `sntrup761x25519`, and whatever is added next
         * will still carry the family in its name. Nothing classical contains either word.
         */
        fun isQuantumSafe(keyExchange: String): Boolean =
            keyExchange.contains("mlkem", ignoreCase = true) ||
                keyExchange.contains("sntrup", ignoreCase = true)

        fun of(session: Session): Negotiated = Negotiated(
            keyExchange = session.kexAlgorithm.orEmpty(),
            hostKey = session.serverHostKeyAlgorithm.orEmpty(),
            cipherToServer = session.cipherAlgorithmC2S.orEmpty(),
            cipherFromServer = session.cipherAlgorithmS2C.orEmpty(),
            // Empty for an AEAD cipher, which carries its own integrity. Said that way where it
            // is shown, rather than left as a blank nobody can read.
            macToServer = session.macAlgorithmC2S.orEmpty(),
            macFromServer = session.macAlgorithmS2C.orEmpty(),
            strictKex = runCatching { session.isStrictKex }.getOrDefault(false),
        )
    }
}

/**
 * The key exchanges we offer, in the order we offer them.
 *
 * JSch's own list already begins with `mlkem768x25519-sha256`, which is OpenSSH 10's default and
 * covers every server from 9.9 on. The two **sntrup761x25519** names it implements — through
 * BouncyCastle — but does not offer, and those are the whole installed base of **OpenSSH 9.0 to
 * 9.8**: Debian 12 is 9.2, Ubuntu 24.04 is 9.6. Against those we fell back to plain curve25519,
 * although both ends could do better.
 *
 * They go **second and third, not last**. The client's order is what decides, so behind
 * `curve25519-sha256` they would never be reached by the only servers that need them — the append
 * that looks harmless is the one that changes nothing.
 *
 * With both names added this list is **OpenSSH 10's own**, name for name and in order
 * (`ssh -F /dev/null -G` prints it): JSch's default turned out to be exactly that list with these
 * two entries missing and nothing else changed. `sntrup761x25519-sha512` is the RFC 9941 name and
 * `…@openssh.com` the one OpenSSH 9.x actually announces; they are the same exchange, and the
 * plain name is here for an implementation that follows the RFC rather than OpenSSH.
 *
 * @param offered JSch's own list, which is read from its global config and may itself have been
 *   trimmed by the probe JSch runs over its algorithms at startup.
 */
fun kexProposal(offered: String = JSch.getConfig("kex").orEmpty()): String {
    val ours = listOf("sntrup761x25519-sha512", "sntrup761x25519-sha512@openssh.com")
    val names = offered.split(',').map { it.trim() }.filter { it.isNotEmpty() }.toMutableList()
    var at = if (names.isEmpty()) 0 else 1
    for (name in ours) {
        if (names.contains(name)) continue
        names.add(at.coerceAtMost(names.size), name)
        at++
    }
    return names.joinToString(",")
}

/**
 * The ciphers we offer, strongest first.
 *
 * JSch offers `aes128-gcm@openssh.com` before `aes256-gcm@openssh.com`, and the client's order
 * decides, so every session took the 128-bit one. Both are sound today; 256 bits is the half of
 * cryptography that a quantum computer is only known to **halve** rather than break, which makes
 * preferring it the cheapest thing on the whole post-quantum list — one reordering, no new
 * algorithm, nothing a server can fail to understand.
 */
fun cipherProposal(offered: String): String {
    val best = "aes256-gcm@openssh.com"
    val names = offered.split(',').map { it.trim() }.filter { it.isNotEmpty() }
    if (!names.contains(best)) return offered
    return (listOf(best) + names.filter { it != best }).joinToString(",")
}
