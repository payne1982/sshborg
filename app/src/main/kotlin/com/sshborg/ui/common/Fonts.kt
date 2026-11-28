package com.sshborg.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.sshborg.R

/**
 * The terminal's own font, for everywhere else that needs columns to line up.
 *
 * [FontFamily.Monospace] is whatever the device calls monospace, and what it hands back for a
 * character it does not have is not monospaced at all — which is how a hex dump ends up with
 * ragged columns. This is the font the app already ships for the terminal, so it costs nothing
 * to use and it looks the same on every phone.
 */
@Composable
fun monoFont(): FontFamily {
    val assets = LocalContext.current.assets
    return remember(assets) {
        FontFamily(
            Font("fonts/JetBrainsMonoNerdFontMono-Regular.ttf", assets),
            Font("fonts/JetBrainsMonoNerdFontMono-Bold.ttf", assets, FontWeight.Bold),
        )
    }
}

/**
 * The narrow face, for text that has to fit rather than line up.
 *
 * Monospace costs 0.6em a character whatever font it is — ours measures exactly as wide as the
 * device's own, when the device really has one — and that is the right price where characters are
 * compared or columns align: a fingerprint, a public key, a PEM, the output in an error. It is the
 * wrong price for a label that is merely technical, in a row of a list that is already short of
 * width. Measured at bodySmall, `payne@microserver.thepayne.net:22` is 662px monospaced, 533px in
 * the body font and **477px here**.
 *
 * Already in the app for the keys on the extra bar, where `PGDN` has to fit on a key.
 */
val condensedFont = FontFamily(
    Font(R.font.roboto_condensed_regular),
    Font(R.font.roboto_condensed_bold, FontWeight.Bold),
)
