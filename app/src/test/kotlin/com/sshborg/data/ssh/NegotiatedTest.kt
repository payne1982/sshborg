package com.sshborg.data.ssh

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The two lists we propose, and the one question the panel asks of what came back.
 *
 * The order is the whole point and it is not a matter of taste: in SSH the **client's** order
 * decides, so an algorithm added at the end of a list is an algorithm that will be reached only
 * by a server that supports nothing before it.
 */
class NegotiatedTest {

    /** JSch's own default, as the shipped jar carries it. */
    private val jschDefault =
        "mlkem768x25519-sha256,curve25519-sha256,curve25519-sha256@libssh.org,ecdh-sha2-nistp256," +
            "ecdh-sha2-nistp384,ecdh-sha2-nistp521,diffie-hellman-group-exchange-sha256," +
            "diffie-hellman-group16-sha512,diffie-hellman-group18-sha512,diffie-hellman-group14-sha256"

    @Test
    fun `sntrup goes behind ML-KEM and in front of everything classical`() {
        val names = kexProposal(jschDefault).split(',')
        assertEquals("mlkem768x25519-sha256", names[0])
        assertEquals("sntrup761x25519-sha512@openssh.com", names[1])
        // The case this is really about: OpenSSH 9.0–9.8 has no ML-KEM, and if sntrup sat behind
        // curve25519 those servers would pick curve25519 — the whole point lost to an append.
        assertTrue(
            "sntrup must come before the classical exchanges",
            names.indexOf("sntrup761x25519-sha512@openssh.com") < names.indexOf("curve25519-sha256"),
        )
    }

    @Test
    fun `nothing else is dropped or reordered`() {
        val before = jschDefault.split(',')
        val after = kexProposal(jschDefault).split(',')
        assertEquals(before.size + 1, after.size)
        assertEquals(before, after.filterNot { it == "sntrup761x25519-sha512@openssh.com" })
    }

    @Test
    fun `a list that already offers sntrup is left exactly as it is`() {
        val already = "mlkem768x25519-sha256,sntrup761x25519-sha512@openssh.com,curve25519-sha256"
        assertEquals(already, kexProposal(already))
    }

    @Test
    fun `an empty list still gets the one algorithm we add`() {
        assertEquals("sntrup761x25519-sha512@openssh.com", kexProposal(""))
    }

    @Test
    fun `the 256-bit cipher is preferred and the rest keep their order`() {
        val offered = "aes128-gcm@openssh.com,aes256-gcm@openssh.com,aes128-ctr,aes192-ctr,aes256-ctr"
        assertEquals(
            "aes256-gcm@openssh.com,aes128-gcm@openssh.com,aes128-ctr,aes192-ctr,aes256-ctr",
            cipherProposal(offered),
        )
    }

    @Test
    fun `a list without it is not invented into one`() {
        // The legacy path adds CBC ciphers to whatever is already there; a server offered only
        // those is not improved by naming an algorithm this client would then have to decline.
        val legacy = "aes128-ctr,aes192-ctr,3des-cbc"
        assertEquals(legacy, cipherProposal(legacy))
    }

    @Test
    fun `the verdict goes by family, because the names keep growing`() {
        assertTrue(Negotiated.isQuantumSafe("mlkem768x25519-sha256"))
        assertTrue(Negotiated.isQuantumSafe("mlkem1024nistp384-sha384"))
        assertTrue(Negotiated.isQuantumSafe("sntrup761x25519-sha512@openssh.com"))
        assertFalse(Negotiated.isQuantumSafe("curve25519-sha256"))
        assertFalse(Negotiated.isQuantumSafe("ecdh-sha2-nistp256"))
        assertFalse(Negotiated.isQuantumSafe("diffie-hellman-group14-sha256"))
        assertFalse("nothing to go on is not a reason to claim safety", Negotiated.isQuantumSafe(""))
    }
}
