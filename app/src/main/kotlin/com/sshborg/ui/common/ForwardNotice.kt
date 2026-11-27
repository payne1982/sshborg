package com.sshborg.ui.common

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.sshborg.R
import com.sshborg.data.ssh.ForwardOutcome
import com.sshborg.data.ssh.spec
import com.sshborg.service.FileFailure

/**
 * Says that a forwarding rule did not open — and only then.
 *
 * A rule that opened is reported by the tunnel working, so success says nothing at all. A rule
 * that did not is a snackbar with the count and, behind it, the list: each rule as it was written
 * and what was said about it, copyable, because that is the text that goes into a bug report.
 *
 * The same thing happens on both screens that open sessions, which is why it is one composable
 * and not two: a host's rules are activated by whichever of the terminal and the file browser
 * connects, and either can be the one that has to explain itself.
 */
@Composable
fun ForwardNotice(
    outcomes: List<ForwardOutcome>,
    snackbarHostState: SnackbarHostState,
    onShown: () -> Unit,
) {
    val failed = outcomes.filter { it.state == ForwardOutcome.State.FAILED }
    var showing by remember { mutableStateOf(false) }
    val message = pluralStringResource(R.plurals.forward_not_opened, failed.size.coerceAtLeast(1), failed.size)
    val details = stringResource(R.string.terminal_error_details)
    val title = stringResource(R.string.forward_report_title)

    LaunchedEffect(outcomes) {
        if (failed.isEmpty()) return@LaunchedEffect
        val result = snackbarHostState.showSnackbar(
            message = message,
            actionLabel = details,
            duration = SnackbarDuration.Long,
        )
        showing = result == SnackbarResult.ActionPerformed
        // Whether it was read or waved away, it has now been said once: a snackbar that comes
        // back on every recomposition of the screen would be worse than the silence it replaced.
        if (!showing) onShown()
    }

    if (showing) {
        ErrorReportDialog(
            report = ErrorReport(
                title = title,
                failures = failed.map { FileFailure(it.rule.spec(), it.reason ?: "", "") },
            ),
            onDismiss = { showing = false; onShown() },
        )
    }
}
