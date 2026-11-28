package com.sshborg.ui.sftp

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.sshborg.R
import com.sshborg.data.ssh.SftpPaths
import com.sshborg.ui.common.monoFont

/** One line of crumbs; past that the front of the path is dropped. */
private const val MAX_LINES = 1

/**
 * The path, under the toolbar, as somewhere to go rather than something to read.
 *
 * Two things live here. Every folder along the path is its own tap target, so a path walked down
 * can be walked back up in one go — and the scroll positions of the folders in between survive,
 * since the browser already treats an ancestor as going up. And the whole bar turns into a text
 * field in place, for the paths no amount of tapping reaches quickly.
 *
 * One line: a second one was tried and is one too many above a list of files — it costs a row of
 * the listing to show what the `…` already stands for.
 *
 * It replaces the path that used to be the toolbar's title, where it was one line ellipsized at
 * the END — which cut off the folder you were in, the only part of a path that cannot be guessed
 * from the rest. Here the end always survives and the front is what goes, behind a `…` that opens
 * the whole path as a menu, so nothing on the way becomes unreachable.
 */
@Composable
internal fun SftpPathBar(
    path: String,
    editing: Boolean,
    onEdit: () -> Unit,
    onCancelEdit: () -> Unit,
    onGo: (String) -> Unit,
    onJump: (String) -> Unit,
) {
    // The app's own fixed-width font, not the device's idea of one: on a phone whose system
    // monospace is not monospaced the path came out in the proportional face, and a path is
    // the kind of text whose characters should not change width. See [monoFont].
    val mono = monoFont()
    Surface(color = MaterialTheme.colorScheme.surfaceContainer) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 44.dp).padding(start = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (editing) {
                PathField(path = path, mono = mono, onGo = onGo, onCancel = onCancelEdit)
            } else {
                Crumbs(path = path, mono = mono, onJump = onJump, modifier = Modifier.weight(1f))
                BarIcon(
                    icon = Icons.Default.EditNote,
                    description = stringResource(R.string.sftp_path_edit_cd),
                    onClick = onEdit,
                )
            }
        }
    }
}

/** The bar as a field: the current path, the cursor at its end, and the keyboard open. */
@Composable
private fun RowScope.PathField(
    path: String,
    mono: FontFamily,
    onGo: (String) -> Unit,
    onCancel: () -> Unit,
) {
    var value by remember(path) { mutableStateOf(TextFieldValue(path, TextRange(path.length))) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    BasicTextField(
        value = value,
        onValueChange = { value = it },
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyMedium.copy(
            fontFamily = mono,
            color = MaterialTheme.colorScheme.onSurface,
        ),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        // A path is not prose: no capital at the front, no corrections, and the action key goes.
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.None,
            autoCorrectEnabled = false,
            imeAction = ImeAction.Go,
        ),
        keyboardActions = KeyboardActions(onGo = { onGo(value.text) }),
        modifier = Modifier
            .weight(1f)
            .focusRequester(focus)
            .background(MaterialTheme.colorScheme.surfaceContainerHighest, RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 8.dp),
    )
    BarIcon(
        icon = Icons.Default.Close,
        description = stringResource(R.string.sftp_path_cancel_cd),
        onClick = onCancel,
    )
    BarIcon(
        icon = Icons.Default.Check,
        description = stringResource(R.string.sftp_path_go_cd),
        onClick = { onGo(value.text) },
    )
}

/** A button sized for a bar this short, rather than the 48dp a toolbar gives. */
@Composable
private fun BarIcon(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
) {
    IconButton(onClick = onClick, modifier = Modifier.size(40.dp)) {
        Icon(icon, description, Modifier.size(20.dp))
    }
}

/**
 * The crumbs, wrapped over at most [MAX_LINES] lines, cut at the front by [crumbsToDrop].
 *
 * The cut needs the crumbs' measured widths, which is why this is a [Layout] and not a row of
 * chips: the children are all measured, and the ones that did not make it are simply not placed.
 */
@Composable
private fun Crumbs(
    path: String,
    mono: FontFamily,
    onJump: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val names = SftpPaths.segments(path)
    // The slash of a separator belongs to the crumb before it, so the line reads as a path and
    // every character of it is part of a target. The root is a crumb of its own.
    val labels = listOf("/") + names.mapIndexed { i, n -> if (i < names.lastIndex) "$n/" else n }
    val targets = listOf("/") + names.indices.map { SftpPaths.ancestor(path, it + 1) }

    Layout(
        modifier = modifier,
        content = {
            // Measured always, placed only when something was dropped. Its menu is the whole
            // path, so what it offers never depends on where the line happened to be cut.
            AncestorsCrumb(labels = labels, targets = targets, mono = mono, onJump = onJump)
            labels.forEachIndexed { i, label ->
                Crumb(label = label, mono = mono, onClick = { onJump(targets[i]) })
            }
        },
    ) { measurables, constraints ->
        val bound = if (constraints.hasBoundedWidth) constraints.maxWidth else Int.MAX_VALUE
        val measured = measurables.map { it.measure(Constraints(maxWidth = bound)) }
        val ellipsis = measured.first()
        val crumbs = measured.drop(1)
        val drop =
            if (bound == Int.MAX_VALUE) 0
            else crumbsToDrop(crumbs.map { it.width }, ellipsis.width, bound, MAX_LINES)

        val shown = ArrayList<Placeable>(crumbs.size + 1)
        if (drop > 0) shown.add(ellipsis)
        shown.addAll(crumbs.drop(drop))

        // The same greedy wrap [crumbsToDrop] counted lines with.
        val rows = mutableListOf(mutableListOf<Placeable>())
        var used = 0
        for (p in shown) {
            val row = rows.last()
            if (row.isNotEmpty() && used + p.width > bound) {
                rows.add(mutableListOf(p)); used = p.width
            } else {
                row.add(p); used += p.width
            }
        }
        val rowHeights = rows.map { r -> r.maxOfOrNull { it.height } ?: 0 }
        val width = if (bound == Int.MAX_VALUE) shown.sumOf { it.width } else bound
        layout(width, rowHeights.sum()) {
            var y = 0
            rows.forEachIndexed { i, row ->
                var x = 0
                for (p in row) { p.placeRelative(x, y); x += p.width }
                y += rowHeights[i]
            }
        }
    }
}

/** The `…` that stands for the crumbs there was no room for: a menu of the whole path. */
@Composable
private fun AncestorsCrumb(
    labels: List<String>,
    targets: List<String>,
    mono: FontFamily,
    onJump: (String) -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    Box {
        Crumb(label = "…/", mono = mono, onClick = { open = true })
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            labels.forEachIndexed { i, label ->
                DropdownMenuItem(
                    text = {
                        Text(
                            if (i == 0) "/" else label.trimEnd('/'),
                            fontFamily = mono,
                        )
                    },
                    onClick = { open = false; onJump(targets[i]) },
                )
            }
        }
    }
}

/**
 * One folder of the path.
 *
 * A clickable [Surface] cannot be used here: Material gives one a 48dp minimum, which pads a short
 * crumb out to the size of a button and breaks the path into a row of widely spaced words. A
 * crumb is read before it is tapped, so it keeps its own width — and `clickable` still carries the
 * ripple and the focus a D-pad needs.
 */
@Composable
private fun Crumb(label: String, mono: FontFamily, onClick: () -> Unit) {
    // No padding across: the crumbs have to abut, or the separators read as spaces and the path
    // comes out as "/ home/ payne". The slash of each crumb is what divides them.
    Box(
        Modifier
            .clip(RoundedCornerShape(4.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 9.dp),
    ) {
        Text(
            label,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            fontFamily = mono,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}
