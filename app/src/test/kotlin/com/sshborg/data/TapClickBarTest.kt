package com.sshborg.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Where the two keys that came with the mouse are, and above all where they are not.
 *
 * The switch is on the standard bar because that is the one somebody has who has chosen nothing;
 * the presets below it are what somebody chose *instead*, so adding to them would be answering a
 * question they already answered. Disconnect is on no bar at all: it ends the session without
 * asking, and a key like that belongs on a bar built deliberately, by hand.
 */
class TapClickBarTest {

    private fun actions(bar: ExtraBar): List<BarAction> =
        bar.rows.flatMap { it.keys }.filterIsInstance<ExtraKeyDef.Action>().map { it.action }

    private fun preset(id: String) = ExtraBarPresets.all.first { it.id == id }

    @Test fun `the standard bar carries the switch, before the function keys`() {
        val keys = preset(ExtraBarPresets.STANDARD).rows.flatMap { it.keys }
        val switch = keys.indexOfFirst { it is ExtraKeyDef.Action && it.action == BarAction.TAP_CLICK }
        val firstF = keys.indexOfFirst { it is ExtraKeyDef.Special && it.key.name.startsWith("F") }
        assertTrue("the switch is not on the standard bar", switch >= 0)
        assertTrue("there are no function keys to be before", firstF >= 0)
        assertTrue("the switch should come before the function keys", switch < firstF)
    }

    @Test fun `the bars somebody chose on purpose are left alone`() {
        for (id in listOf(
            ExtraBarPresets.NATURAL, ExtraBarPresets.NATURAL_2,
            ExtraBarPresets.NATURAL_3, ExtraBarPresets.MINIMAL,
        )) {
            assertFalse("$id grew a switch", actions(preset(id)).contains(BarAction.TAP_CLICK))
        }
    }

    @Test fun `disconnect is on no preset at all`() {
        for (bar in ExtraBarPresets.all) {
            assertFalse("${bar.id} carries disconnect", actions(bar).contains(BarAction.DISCONNECT))
        }
    }

    @Test fun `both are offered to a bar somebody builds`() {
        // The picker lists BarAction.entries, so being in the enum is being in the pool.
        assertTrue(BarAction.entries.contains(BarAction.TAP_CLICK))
        assertTrue(BarAction.entries.contains(BarAction.DISCONNECT))
    }

    @Test fun `the keyboard key is still only in the pool`() {
        // Worth holding: it is what the reporter on #23 asked for, and the answer is that it is
        // available but on no preset — the one that appears by itself appears outside the rows,
        // while the tap is being diverted, and is not this key.
        for (bar in ExtraBarPresets.all) {
            assertFalse("${bar.id} grew a keyboard key", actions(bar).contains(BarAction.KEYBOARD))
        }
        assertEquals(7, BarAction.entries.size)
    }
}
