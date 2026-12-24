package com.sshborg.terminal

import kotlin.math.roundToInt

/**
 * Where one cell's painted background begins and ends, in whole pixels.
 *
 * A cell is not a whole number of pixels. Its height comes from the font — `descent - ascent` —
 * and on the device this was measured on it is about **27.06**: a sixteenth of a pixel that
 * accumulates down the screen, wraps, and starts again. So the boundary between two rows almost
 * always falls *inside* a pixel, and that is where the painting went wrong.
 *
 * Asking the canvas to fill from 109.2 to 136.3 does not fill a pixel by halves. The paint carries
 * `ANTI_ALIAS_FLAG` — it is the same one the glyphs are drawn with — so the edge pixel is covered
 * partially, and partial coverage composites rather than adds: a pixel covered 20% by the row above
 * and then 80% by the row below ends at `0.80 + 0.20·0.20 = 0.84` of the colour, not all of it. The
 * missing sixth is whatever was underneath, which is [TerminalView]'s own background. One dim line
 * at every row boundary, and its dimness drifts as the sub-pixel offset creeps — measured on a
 * reporter's screenshot as a sawtooth sixteen rows long, the seam vanishing exactly where the row
 * pitch becomes 28 instead of 27 (issue #24).
 *
 * The cure is to put the boundary on a whole pixel, and to compute it **from the index** rather
 * than by adding a height to the row above. Then the bottom of row *r* and the top of row *r + 1*
 * are the same call with the same argument, so they are the same number — the rows tile exactly,
 * every pixel is covered once and fully, and no edge is ever partial.
 *
 * ### What this deliberately does not do
 *
 * It does not round the cell *size*. Terminals that are written for a desktop usually do — Ghostty
 * holds its font metrics as integers, Alacritty its cell width and height — and the result is
 * tidier, because then every row is the same height. Here the grid is derived from the cell:
 * `termColumns = floor(width / cellW)`, and an integer `cellW` moves that count by one or two
 * columns. A different column count is a different size told to the far end, which over mosh is a
 * repaint. This exists to fix a seam, not to move anybody's grid.
 *
 * It also does not move text. Glyphs keep their fractional positions, so nothing about the look of
 * a line changes: only the rectangle painted behind it is snapped.
 *
 * The rows were never all the same height anyway, and that is worth knowing before this looks like
 * it introduces unevenness: at 27.06 one row in sixteen is already 28 pixels tall, decided by the
 * canvas instead of here. This keeps that distribution — [edge] is never more than half a pixel
 * from the exact position, so a row is always `floor(cell)` or `ceil(cell)` tall, never further
 * out — and only makes the join clean.
 */
object CellGrid {

    /**
     * The whole-pixel position of the boundary before cell [index], for a cell of size [cell].
     *
     * Anchored to the index and not accumulated, which is what keeps it honest: the error against
     * the exact position stays under half a pixel for ever instead of growing with the row number.
     *
     * Pass `index + 1` for the far edge of a cell, and `index + 2` for the far edge of a wide one.
     */
    fun edge(index: Int, cell: Float): Float = (index * cell).roundToInt().toFloat()
}
