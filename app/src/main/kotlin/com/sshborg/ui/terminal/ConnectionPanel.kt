package com.sshborg.ui.terminal

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sshborg.R
import com.sshborg.data.ssh.Negotiated

/**
 * What this session settled on, on demand.
 *
 * Deliberately a panel somebody opens and not a notice that arrives: on a good connection there is
 * nothing to do about any of it, and a snackbar at every login would be noise. The one line a
 * person can act on is the first — *post-quantum* or *classical* — because the answer to
 * "classical" is to update the server's sshd, and nothing else here suggests an action at all.
 *
 * Not written into the terminal, which would have been the easiest place to put it and is the one
 * forbidden one: over mosh anything we paint ourselves makes the far end's picture of the screen
 * false (see `TerminalTransport.screenIsSynchronised`).
 */
@Composable
fun ConnectionPanel(
    negotiated: Negotiated,
    overMosh: Boolean,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val verdict = stringResource(
        if (negotiated.quantumSafeExchange) R.string.connection_post_quantum
        else R.string.connection_classical
    )
    val integrity =
        if (negotiated.macFromServer.isBlank()) stringResource(R.string.connection_integrity_aead)
        else sameOrBoth(negotiated.macToServer, negotiated.macFromServer)

    val rows = listOf(
        stringResource(R.string.connection_key_exchange) to
            (negotiated.keyExchange.ifBlank { "?" } + "  ($verdict)"),
        stringResource(R.string.connection_host_key) to negotiated.hostKey.ifBlank { "?" },
        stringResource(R.string.connection_encryption) to
            sameOrBoth(negotiated.cipherToServer, negotiated.cipherFromServer),
        stringResource(R.string.connection_integrity) to integrity,
        stringResource(R.string.connection_strict_kex) to
            stringResource(if (negotiated.strictKex) R.string.connection_yes else R.string.connection_no),
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.connection_title)) },
        text = {
            Column {
                rows.forEach { (label, value) ->
                    Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Text(
                        value,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                    )
                    Spacer(Modifier.height(8.dp))
                }
                // Said only where it is true, and it is the one thing about mosh a person could
                // otherwise get wrong: the UDP half has no handshake of its own to show.
                if (overMosh) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        stringResource(R.string.connection_mosh_note),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { copy(context, asText(rows)) }) {
                    Text(stringResource(R.string.action_copy))
                }
                Spacer(Modifier.width(4.dp))
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_close)) }
            }
        },
    )
}

/** One value when both directions agreed, which is the normal case, and both when they did not. */
private fun sameOrBoth(toServer: String, fromServer: String): String = when {
    toServer.isBlank() && fromServer.isBlank() -> "?"
    toServer == fromServer -> toServer
    else -> "$fromServer / $toServer"
}

private fun asText(rows: List<Pair<String, String>>): String =
    rows.joinToString("\n") { (label, value) -> "$label: $value" }

private fun copy(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("connection", text))
    Toast.makeText(context, R.string.action_copied, Toast.LENGTH_SHORT).show()
}
