package com.sshborg.mosh

import com.sshborg.TestConfig
import org.junit.Assume.assumeTrue
import org.junit.Test

/**
 * Which `OSC` sequences survive the trip through a real `mosh-server`, and which it eats.
 *
 * It matters before building anything: the far end keeps the terminal and sends us a *picture* of
 * it, so a sequence mosh does not model is a sequence we will never see, however well we handle
 * it. Answering this against a live server is cheaper than finding out afterwards that a feature
 * works on SSH only.
 *
 * `MOSH_LAB_CLASS=com.sshborg.mosh.MoshOscPassthroughLabTest scripts/mosh-lab.sh --rerun-tasks`
 */
class MoshOscPassthroughLabTest {

    private val configured = TestConfig.moshServer()

    @Test fun `what reaches us of OSC 4, 10, 11, 12 and 52`() {
        assumeTrue(TestConfig.NO_MOSH_SERVER, configured != null)
        val session = MoshLabSession(configured!!)
        try {
            session.resize(80, 24)
            session.type("printf 'GO-%s\\n' now\r")
            check(session.awaitOutput("GO-now", 20_000)) { "the shell never answered" }
            session.awaitQuiet(quietMs = 800, timeoutMs = 20_000)

            // Each one sent on its own, with a marker after it so the episode can be found.
            val probes = listOf(
                "OSC4" to "\\033]4;1;#ff0000\\007",       // set palette entry 1
                "OSC10" to "\\033]10;#00ff00\\007",       // set default foreground
                "OSC11" to "\\033]11;#0000ff\\007",       // set default background
                "OSC11Q" to "\\033]11;?\\007",            // ask what the background is
                "OSC12" to "\\033]12;#ff00ff\\007",      // set the cursor's colour
                "OSC12Q" to "\\033]12;?\\007",            // ask what the cursor's colour is
                "OSC2" to "\\033]2;a-title\\007",         // set the window title, for contrast
                "OSC52" to "\\033]52;c;aGVsbG8=\\007",    // the clipboard, which we know arrives
            )
            for ((name, seq) in probes) {
                val mark = session.recorded.size()
                // The sleep is not padding. Mosh sends the *state*, at its own pace, and bash
                // rewrites the window title at every prompt — so a probe that let the prompt come
                // straight back measured "mosh swallowed it" for a title that had merely been
                // overwritten before a frame went out. Holding the state still for two seconds is
                // what makes the answer about mosh rather than about bash.
                // Two things this had to learn the hard way. The sleep is not padding: mosh
                // sends the *state* at its own pace and bash rewrites the window title at every
                // prompt, so a probe that let the prompt come straight back measured "swallowed"
                // for a title that had merely been overwritten first. And the wait is for the
                // marker, not for silence — with a sleep in the line the screen goes quiet during
                // it, so waiting for quiet closed the window before the sequence had gone out and
                // reported even OSC 52 missing, which we know perfectly well arrives.
                session.type("printf '$seq'; sleep 2; printf 'MARK-%s\\n' $name\r")
                check(session.awaitOutput("MARK-$name", 30_000)) { "probe $name never completed" }
                session.awaitQuiet(quietMs = 700, timeoutMs = 20_000)
                val all = session.recorded.toByteArray()
                val episode = String(all, mark, all.size - mark, Charsets.ISO_8859_1)
                // The echo of the typed line contains the literal backslash-033 text, not an ESC,
                // so a real escape in what came back can only have come from the far end.
                val arrived = episode.contains("\u001b]")
                println("  %-7s -> %s".format(name, if (arrived) "ARRIVES" else "swallowed by mosh"))
                if (arrived) {
                    println(
                        "            " + episode.split("\u001b]").drop(1).firstOrNull()
                            ?.take(40)?.replace("\u0007", "<BEL>")?.replace("\u001b", "<ESC>")
                    )
                }
            }
        } finally {
            session.close()
        }
    }
}
