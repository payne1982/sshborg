package com.sshborg.ui.hosts

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.sshborg.data.db.HostEntity
import com.sshborg.ui.theme.SshBorgTheme
import java.util.concurrent.ConcurrentHashMap
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * A host row is the same height whether or not it has ever been connected to.
 *
 * It was not, and the cause is worth a test rather than a comment. The address is in the app's
 * fixed-width font and the date beside it is in the body font; centred against each other, two
 * fonts sit on different baselines, and Material's `ListItem` reads the first and last baseline
 * of its supporting content to decide how many lines it is holding. Finding them apart it built
 * a three-line item — 88dp where 72dp was wanted — so every host that had ever been used got an
 * empty band under it, and the icons of those rows stopped lining up with the rest.
 *
 * Asserting the two heights are equal rather than a number of dp: it is the difference that was
 * the defect, and the equality holds whatever the device's font scale.
 */
@RunWith(AndroidJUnit4::class)
class HostRowHeightTest {

    @get:Rule val compose = createComposeRule()

    private val heights = ConcurrentHashMap<String, Int>()

    @Test fun aDateDoesNotMakeTheRowTaller() {
        compose.setContent {
            SshBorgTheme {
                androidx.compose.foundation.layout.Column(Modifier.fillMaxWidth()) {
                    Row("never", HostEntity(label = "a", hostname = "h", username = "u"))
                    Row(
                        "used",
                        HostEntity(
                            label = "b", hostname = "h", username = "u",
                            lastConnected = System.currentTimeMillis() - 2 * 24 * 3600_000L,
                        ),
                    )
                }
            }
        }
        compose.waitForIdle()

        val never = heights["never"] ?: error("the row that was never connected was not laid out")
        val used = heights["used"] ?: error("the row with a date was not laid out")
        assertEquals(
            "a host with a last-used date must not be taller than one without: $used vs $never. " +
                "The usual cause is the two texts in HostSupportingLine losing alignByBaseline(), " +
                "which makes ListItem take the row for a three-line one.",
            never, used,
        )
    }

    @androidx.compose.runtime.Composable
    private fun Row(tag: String, host: HostEntity) {
        ListItem(
            modifier = Modifier.onGloballyPositioned { heights[tag] = it.size.height },
            headlineContent = { Text(host.label) },
            supportingContent = { HostSupportingLine(host) },
            leadingContent = { Icon(Icons.Default.Computer, contentDescription = null) },
        )
    }
}
