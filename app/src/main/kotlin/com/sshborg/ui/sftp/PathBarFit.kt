package com.sshborg.ui.sftp

/**
 * How a path too long for the bar is cut.
 *
 * The end of a path is the part worth seeing — the folder you are in — so the crumbs that go are
 * the ones at the front, and the ellipsis stands where they were. That is the opposite of what a
 * [androidx.compose.ui.text.style.TextOverflow] does, which is why the bar measures its own
 * crumbs and this decides which of them to place.
 *
 * Pure integer arithmetic, so the rule can be checked without a screen.
 */

/**
 * How many leading crumbs to leave out so that the rest, with the ellipsis in front of them,
 * fits in [maxLines] lines [maxWidth] wide. [widths] are the measured crumbs, in path order.
 *
 * The last crumb is never dropped: when even that one does not fit on its own, it is shown and
 * ellipsizes itself, because a bar showing nothing at all would be worse than a cut name.
 */
internal fun crumbsToDrop(widths: List<Int>, ellipsisWidth: Int, maxWidth: Int, maxLines: Int): Int {
    if (widths.size <= 1 || maxWidth <= 0) return 0
    for (drop in 0 until widths.size) {
        val kept = buildList {
            if (drop > 0) add(ellipsisWidth)
            addAll(widths.subList(drop, widths.size))
        }
        if (linesNeeded(kept, maxWidth) <= maxLines) return drop
    }
    return widths.lastIndex
}

/** The lines [widths] take when laid out one after another and wrapped at [maxWidth]. */
internal fun linesNeeded(widths: List<Int>, maxWidth: Int): Int {
    if (widths.isEmpty()) return 0
    var lines = 1
    var used = 0
    for (w in widths) {
        if (used > 0 && used + w > maxWidth) { lines++; used = w } else used += w
    }
    return lines
}
