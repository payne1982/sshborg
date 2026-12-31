package com.sshborg.data.ssh

import java.util.Properties
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * What the two proposal steps compose into when a host has the legacy switch on.
 *
 * The silent regression this guards: `applyLegacyCiphers` appends to lists that are now ours and
 * not JSch's, and reading JSch's global list back instead would still connect — to the legacy
 * server *and* to every modern one — while quietly dropping sntrup and the 256-bit cipher on
 * exactly the hosts whose owner already ticked a box saying "this server is old". Nothing would
 * have failed, which is why it is worth a test with no server in it.
 */
class LegacyProposalTest {

    private fun proposals(legacy: Boolean): Properties = Properties().apply {
        SshManager.applyOurPreferences(this)
        if (legacy) SshManager.applyLegacyCiphers(this)
    }

    @Test fun `the legacy switch adds to our preferences instead of replacing them`() {
        val kex = proposals(legacy = true).getProperty("kex").split(',')
        assertEquals("mlkem768x25519-sha256", kex[0])
        assertEquals("sntrup761x25519-sha512", kex[1])
        assertEquals("sntrup761x25519-sha512@openssh.com", kex[2])
        assertTrue("the old exchanges must be there too", kex.contains("diffie-hellman-group14-sha1"))
        assertTrue(
            "and behind everything modern",
            kex.indexOf("diffie-hellman-group14-sha1") > kex.indexOf("curve25519-sha256"),
        )
    }

    @Test fun `the 256-bit cipher stays first on a legacy host as well`() {
        val ciphers = proposals(legacy = true).getProperty("cipher.s2c").split(',')
        assertEquals("aes256-gcm@openssh.com", ciphers[0])
        assertTrue(ciphers.contains("aes128-cbc"))
        assertTrue(ciphers.indexOf("aes128-cbc") > ciphers.indexOf("aes128-gcm@openssh.com"))
    }

    @Test fun `without the switch nothing old is offered at all`() {
        val plain = proposals(legacy = false)
        assertFalse("no SHA-1 exchange", plain.getProperty("kex").contains("sha1"))
        assertFalse("no CBC cipher", plain.getProperty("cipher.s2c").contains("cbc"))
        assertEquals(null, plain.getProperty("server_host_key"))
    }
}
