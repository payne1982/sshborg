package com.sshborg.terminal

/**
 * VT100/VT220/xterm terminal emulator.
 * Feed incoming bytes via [process]; the state is reflected in [buffer].
 */
class TerminalEmulator(columns: Int, rows: Int, maxScrollback: Int = TerminalBuffer.DEFAULT_SCROLLBACK) {

    val buffer = TerminalBuffer(columns, rows, maxScrollback)

    // Parser state machine
    private var state = State.NORMAL
    private val params = mutableListOf<Int>()
    private val oscBuf = java.io.ByteArrayOutputStream()
    private var oscOverflowed = false

    /** How the last OSC string ended, so an answer can end the same way. */
    private var oscEndedWithBel = true
    private var csiIntermediate = ""
    private var privMode = false   // '?' was seen after CSI

    // Alternate screen
    private var onAltScreen = false

    /** True while a full-screen app (vim, less, tmux…) is drawing on the alternate screen. */
    val altScreenActive: Boolean get() = onAltScreen
    private var savedMainScreen: Array<Array<TerminalBuffer.Cell>>? = null
    private var savedMainWrapFlags: BooleanArray? = null

    // Application cursor key mode (DECCKM, set by ESC[?1h / cleared by ESC[?1l)
    var applicationCursorKeys = false

    // Mouse reporting: 0 = off, otherwise the DECSET mode the app turned on (1000 = clicks,
    // 1002 = clicks and drags, 1003 = every motion). [mouseSgr] is the ?1006 encoding.
    private var mouseMode = 0
    private var mouseSgr = false

    /** True while the remote app has asked to be sent mouse events. */
    val mouseReporting: Boolean get() = mouseMode != 0

    /**
     * Whether the stream feeding this terminal ever uses the alternate screen.
     *
     * True for everything that sends a program's own output, which is all of SSH. False for a
     * *synchronised* screen — mosh's — where the far end keeps the terminal and sends us only what
     * it looks like: it handles `?1049h` itself and never passes it on, so a full-screen program
     * is indistinguishable from the shell. Measured, not assumed: see `MoshTerminalTransportTest`,
     * which holds mosh to forwarding `?1000h` and `?1006h` and to never forwarding `?1049h`.
     *
     * Not a branch in the parsing — nothing here reads it — but a statement about what the stream
     * can contain, and the one thing [wheelBelongsToApplication] cannot work out for itself.
     */
    var hasAlternateScreen = true

    /**
     * Whether a wheel notch is the far side's business rather than our own scrollback's.
     *
     * A program drawing a whole screen scrolls itself — in tmux, its own copy-mode history — so
     * the wheel has to reach it. At a shell prompt the wheel belongs to our scrollback, even if
     * some program left mouse reporting switched on behind it, which is why the alternate screen
     * is part of the question at all. Where there is no alternate screen to go by, mouse reporting
     * alone decides, and that is honest there: the synchronised stream turns the modes off
     * explicitly when the program that wanted them has gone, which is visible in the recording in
     * that same test.
     */
    val wheelBelongsToApplication: Boolean
        get() = mouseReporting && (onAltScreen || !hasAlternateScreen)

    // Pending title / callback
    var onTitleChanged: ((String) -> Unit)? = null
    var onBell: (() -> Unit)? = null
    // Called when the terminal must send a response back to the remote (e.g. CPR, DA replies)
    var onSendResponse: ((ByteArray) -> Unit)? = null

    /**
     * Text the far end has asked to put on the device clipboard with `OSC 52`, already decoded.
     *
     * Only that it asked. Whether it is allowed to, and whether anybody is looking at the screen,
     * is decided above — see [handleClipboard].
     */
    var onClipboard: ((String) -> Unit)? = null

    private enum class State { NORMAL, ESC, CSI, OSC, SS3, CHARSET }

    // UTF-8 multi-byte decoder state
    private var utf8Remaining  = 0
    private var utf8Codepoint  = 0

    // --- Public API ---

    fun process(data: ByteArray, offset: Int = 0, length: Int = data.size) {
        val end = offset + length
        var i = offset
        while (i < end) {
            val b = data[i].toInt() and 0xFF
            processByte(b)
            i++
        }
    }

    fun process(text: String) = process(text.toByteArray(Charsets.UTF_8))

    /**
     * Encodes one wheel notch as a mouse report, or null when the app has not asked for mouse
     * events. [col] and [row] are 0-based cell coordinates; the wire format is 1-based.
     */
    fun mouseWheelReport(up: Boolean, col: Int, row: Int): ByteArray? {
        if (mouseMode == 0) return null
        return encodeMouse(if (up) 64 else 65, col, row, release = false)
    }

    /** What the pointer did, as the screen saw it. The shape it takes on the wire is decided here. */
    enum class Pointer { Press, Release, Drag, Hover }

    /**
     * One thing the mouse did, as a report, or null when the far end has not asked for it.
     *
     * The mode decides what counts, which is why this lives here rather than in the view: `?1000`
     * wants buttons going down and coming up and nothing else, `?1002` adds movement **while a
     * button is held**, and `?1003` adds movement with no button at all — which only a real mouse
     * can do, a finger having nowhere to hover.
     *
     * @param button 0 left, 1 middle, 2 right; ignored for [Pointer.Hover], which has none.
     * @param modifiers shift 4, alt 8, ctrl 16, summed: the same bits the wire uses.
     */
    fun mousePointerReport(
        what: Pointer,
        button: Int,
        col: Int,
        row: Int,
        modifiers: Int = 0,
    ): ByteArray? {
        when (what) {
            Pointer.Press, Pointer.Release -> if (mouseMode == 0) return null
            Pointer.Drag -> if (mouseMode != 1002 && mouseMode != 1003) return null
            Pointer.Hover -> if (mouseMode != 1003) return null
        }
        if (what != Pointer.Hover && button !in 0..2) return null
        // 3 is "no button": what a hover carries, and the only thing the old encoding can say
        // about a release — there it cannot name the button that came up, while `?1006` can.
        val code = when (what) {
            Pointer.Press -> button
            Pointer.Release -> if (mouseSgr) button else 3
            Pointer.Drag -> button + 32
            Pointer.Hover -> 3 + 32
        }
        return encodeMouse(code + modifiers, col, row, release = what == Pointer.Release)
    }

    /**
     * The two encodings, which differ in more than their shape.
     *
     * `?1006` writes the numbers out, so it can address a screen of any size and can say which
     * button was released. The original can do neither: one byte a field offset by 32, which runs
     * out at **223**, and a release that names no button. Everything modern asks for `?1006`;
     * what is left here is for whatever does not.
     */
    private fun encodeMouse(button: Int, col: Int, row: Int, release: Boolean): ByteArray? {
        val c = col.coerceAtLeast(0) + 1
        val r = row.coerceAtLeast(0) + 1
        if (mouseSgr) {
            val end = if (release) 'm' else 'M'
            return "\u001b[<$button;$c;$r$end".toByteArray(Charsets.US_ASCII)
        }
        if (c > 223 || r > 223) return null
        return byteArrayOf(
            0x1B, '['.code.toByte(), 'M'.code.toByte(),
            (32 + button).toByte(), (32 + c).toByte(), (32 + r).toByte(),
        )
    }

    fun resize(cols: Int, rows: Int) {
        buffer.resize(cols, rows)
    }

    // --- Private processing ---

    private fun processByte(b: Int) {
        when (state) {
            State.NORMAL  -> processNormal(b)
            State.ESC     -> processEsc(b)
            State.CSI     -> processCsi(b)
            State.OSC     -> processOsc(b)
            State.SS3     -> processSs3(b)
            State.CHARSET -> state = State.NORMAL // consume designator byte (B, 0, A, …) and ignore
        }
    }

    private fun processNormal(b: Int) {
        // UTF-8 continuation byte (10xxxxxx) — accumulate into current codepoint
        if (b in 0x80..0xBF) {
            if (utf8Remaining > 0) {
                utf8Codepoint = (utf8Codepoint shl 6) or (b and 0x3F)
                utf8Remaining--
                if (utf8Remaining == 0) printChar(utf8Codepoint)
            }
            return
        }
        // Any non-continuation byte resets a partial sequence (handles invalid UTF-8 gracefully)
        utf8Remaining = 0
        utf8Codepoint = 0

        when {
            b <= 0x06 -> {}                          // NUL..ACK ignored
            b == 0x07 -> onBell?.invoke()            // BEL
            b == 0x08 -> { if (buffer.cursorCol > 0) buffer.cursorCol-- } // BS
            b == 0x09 -> {                           // HT (tab)
                val next = ((buffer.cursorCol / 8) + 1) * 8
                buffer.cursorCol = next.coerceAtMost(buffer.columns - 1)
            }
            b in 0x0A..0x0C -> lineFeed()            // LF, VT, FF
            b == 0x0D -> buffer.cursorCol = 0        // CR
            b == 0x0E || b == 0x0F -> {}             // SO/SI charset (ignored)
            b == 0x1B -> state = State.ESC           // ESC
            b == 0x9B -> {                           // 8-bit CSI
                state = State.CSI; params.clear(); csiIntermediate = ""; privMode = false
            }
            b in 0x20..0x7F -> printChar(b)          // printable ASCII
            b in 0xC0..0xDF -> { utf8Remaining = 1; utf8Codepoint = b and 0x1F } // 2-byte start
            b in 0xE0..0xEF -> { utf8Remaining = 2; utf8Codepoint = b and 0x0F } // 3-byte start
            b in 0xF0..0xF7 -> { utf8Remaining = 3; utf8Codepoint = b and 0x07 } // 4-byte start
        }
    }

    private fun processEsc(b: Int) {
        utf8Remaining = 0; utf8Codepoint = 0
        state = State.NORMAL
        when (b) {
            '['.code -> { state = State.CSI; params.clear(); csiIntermediate = ""; privMode = false }
            ']'.code -> { state = State.OSC; oscBuf.reset(); oscOverflowed = false }
            'O'.code -> { state = State.SS3 }
            '7'.code -> buffer.saveCursor()
            '8'.code -> buffer.restoreCursor()
            'M'.code -> reverseLineFeed()
            'c'.code -> resetTerminal()
            'D'.code -> lineFeed()
            'E'.code -> { buffer.cursorCol = 0; lineFeed() }
            'H'.code -> {} // Tab set (ignored)
            // Character set designation: ESC ( X or ESC ) X — consume the designator byte
            '('.code, ')'.code, '*'.code, '+'.code -> state = State.CHARSET
            else -> {} // unknown escape
        }
    }

    private fun processCsi(b: Int) {
        when {
            b in 0x3C..0x3F && params.isEmpty() && csiIntermediate.isEmpty() -> privMode = true // ?, >, <, = private markers
            b in 0x30..0x39 -> { // digit
                if (params.isEmpty()) params.add(0)
                val last = params.last()
                // Saturating, not wrapping: `last * 10 + digit` on a long enough run of digits
                // overflows into a negative number, and a negative count reaches operations that
                // only bound theirs from above — one of them reads outside its own row.
                params[params.size - 1] = minOf(last * 10 + (b - 0x30), MAX_PARAM)
            }
            // Parameter / sub-parameter separator. Nothing real sends more than a handful; a
            // stream of semicolons is an unbounded list, so past the limit they stop being kept.
            b == ';'.code || b == ':'.code -> if (params.size < MAX_PARAMS) params.add(0)
            b in 0x20..0x2F ->                                      // intermediate bytes
                if (csiIntermediate.length < MAX_INTERMEDIATE) csiIntermediate += b.toChar()
            b in 0x40..0x7E -> { // final byte
                executeCsi(b.toChar())
                state = State.NORMAL
                privMode = false
            }
            else -> state = State.NORMAL
        }
    }

    private fun processOsc(b: Int) {
        when (b) {
            // BEL (0x07) terminates OSC. 0x9C (8-bit ST) is intentionally NOT treated as a
            // terminator because in UTF-8 mode 0x9C is a valid continuation byte (e.g. U+2726
            // ✦ encodes as E2 9C A6), so treating it as ST would corrupt multi-byte titles.
            0x07 -> { oscEndedWithBel = true; endOsc() }
            0x1B -> { /* ESC \ terminator – wait for next byte */ }
            '\\'.code -> { oscEndedWithBel = false; endOsc() }
            // A string that never ends would otherwise grow for as long as the far end keeps
            // typing. Past the limit the bytes are read and dropped: the parser still has to
            // reach the terminator, but nothing is kept and the string is not acted on.
            else -> if (oscBuf.size() < MAX_OSC) oscBuf.write(b) else oscOverflowed = true
        }
    }

    private fun endOsc() {
        if (!oscOverflowed) handleOsc(oscBuf.toByteArray().toString(Charsets.UTF_8))
        oscBuf.reset()
        oscOverflowed = false
        state = State.NORMAL
    }

    private fun processSs3(b: Int) {
        state = State.NORMAL
        // Application keypad/cursor keys – ignore for now
    }

    // --- CSI dispatch ---

    /**
     * A parameter as a number, or [default] where the far end sent nothing (an absent parameter
     * and a zero are the same thing to the standard, which is why `CSI H` and `CSI 1;1H` mean the
     * same).
     *
     * Clamped to 0..[MAX_PARAM]. The accumulator already saturates there, so this is the second
     * line rather than the first: every count that drives a loop or indexes a row comes through
     * here, and nothing downstream should have to wonder whether the number is sane.
     */
    private fun param(index: Int, default: Int = 0): Int {
        val v = params.getOrElse(index) { default }
        return (if (v == 0) default else v).coerceIn(0, MAX_PARAM)
    }

    private fun executeCsi(final: Char) {
        if (privMode) { executePrivateCsi(final); return }
        when (final) {
            // Cursor movement
            'A' -> moveCursor(-param(0, 1), 0)
            'B' -> moveCursor(param(0, 1), 0)
            'C' -> moveCursorCol(param(0, 1))
            'D' -> moveCursorCol(-param(0, 1))
            'E' -> { buffer.cursorRow = (buffer.cursorRow + param(0, 1)).coerceAtMost(buffer.rows - 1); buffer.cursorCol = 0 }
            'F' -> { buffer.cursorRow = (buffer.cursorRow - param(0, 1)).coerceAtLeast(0); buffer.cursorCol = 0 }
            'G' -> buffer.cursorCol = (param(0, 1) - 1).coerceIn(0, buffer.columns - 1)
            'H', 'f' -> {
                buffer.cursorRow = (param(0, 1) - 1).coerceIn(0, buffer.rows - 1)
                buffer.cursorCol = (param(1, 1) - 1).coerceIn(0, buffer.columns - 1)
            }
            // Erase
            'J' -> buffer.eraseInDisplay(param(0, 0))
            'K' -> buffer.eraseInLine(param(0, 0))
            'X' -> buffer.eraseChars(param(0, 1))
            // Insert/delete
            'L' -> buffer.insertLines(buffer.cursorRow, param(0, 1))
            'M' -> buffer.deleteLines(buffer.cursorRow, param(0, 1))
            'P' -> buffer.deleteChars(param(0, 1))
            '@' -> buffer.insertChars(param(0, 1))
            // Scroll
            'S' -> buffer.scrollUp(param(0, 1))
            'T' -> buffer.scrollDown(param(0, 1))
            // SGR (colors/attributes)
            'm' -> handleSgr()
            // Device Status Report: ESC[5n → OK, ESC[6n → cursor position
            'n' -> when (param(0, 0)) {
                5 -> onSendResponse?.invoke("\u001b[0n".toByteArray())
                6 -> onSendResponse?.invoke(
                    "\u001b[${buffer.cursorRow + 1};${buffer.cursorCol + 1}R".toByteArray()
                )
            }
            // Primary Device Attributes: ESC[c → report as VT100 with AVO
            'c' -> if (param(0, 0) == 0) onSendResponse?.invoke("\u001b[?1;2c".toByteArray())
            // Scroll region
            'r' -> {
                buffer.scrollTop = (param(0, 1) - 1).coerceIn(0, buffer.rows - 1)
                buffer.scrollBottom = (param(1, buffer.rows) - 1).coerceIn(buffer.scrollTop, buffer.rows - 1)
                buffer.cursorRow = 0; buffer.cursorCol = 0
            }
            // Save/restore cursor (ANSI.SYS)
            's' -> buffer.saveCursor()
            'u' -> buffer.restoreCursor()
            // Cursor visibility
            'd' -> buffer.cursorRow = (param(0, 1) - 1).coerceIn(0, buffer.rows - 1)
            // Repeat
            'b' -> {
                val cp = lastPrintedCodePoint
                // No more than a screenful: the whole point of REP is filling a line, and a
                // count of a billion is a loop that never comes back with the screen's lock in
                // its hand.
                if (cp >= 0) repeat(param(0, 1).coerceAtMost(buffer.columns * buffer.rows)) { printChar(cp) }
            }
            else -> {} // unhandled
        }
    }

    /**
     * `DECSET` and `DECRST`, every parameter of them.
     *
     * One at a time was wrong and it was htop that showed it: on the way out it sends
     * `ESC[?1006;1000l`, meaning "stop reporting with the SGR encoding **and** stop reporting at
     * all". Reading only the first left `mouseMode` at 1000 — a terminal still convinced the
     * program wanted the mouse, in the old encoding. Nothing could go wrong while there was no
     * button report to send; the moment there was one, every click after quitting htop would have
     * gone to the shell as rubbish.
     */
    private fun executePrivateCsi(final: Char) {
        if (params.isEmpty()) executeOnePrivateCsi(final, 0)
        else for (i in params.indices) executeOnePrivateCsi(final, param(i, 0))
    }

    private fun executeOnePrivateCsi(final: Char, p: Int) {
        when (final) {
            'h' -> when (p) {
                1    -> applicationCursorKeys = true
                25   -> buffer.cursorVisible = true
                47, 1047 -> switchToAltScreen()
                1049 -> { buffer.saveCursor(); switchToAltScreen() }
                1000, 1002, 1003 -> mouseMode = p
                1006 -> mouseSgr = true
                else -> {}
            }
            'l' -> when (p) {
                1    -> applicationCursorKeys = false
                25   -> buffer.cursorVisible = false
                47, 1047 -> switchToMainScreen()
                1049 -> { switchToMainScreen(); buffer.restoreCursor() }
                // Apps usually clear all three; only the one actually in force may turn it off,
                // so a blanket reset can't cancel a higher mode the app still wants.
                1000, 1002, 1003 -> if (mouseMode == p) mouseMode = 0
                1006 -> mouseSgr = false
                else -> {}
            }
            else -> {}
        }
    }

    // --- SGR (Select Graphic Rendition) ---

    private fun handleSgr() {
        if (params.isEmpty()) { buffer.currentStyle = TextStyle.DEFAULT; return }
        var s = buffer.currentStyle
        var i = 0
        while (i < params.size) {
            when (val p = params[i]) {
                0  -> s = TextStyle.DEFAULT
                1  -> s = s.copy(bold = true)
                3  -> s = s.copy(italic = true)
                4  -> s = s.copy(underline = true)
                5, 6 -> s = s.copy(blink = true)
                7  -> s = s.copy(inverse = true)
                8  -> s = s.copy(invisible = true)
                9  -> s = s.copy(strikethrough = true)
                22 -> s = s.copy(bold = false)
                23 -> s = s.copy(italic = false)
                24 -> s = s.copy(underline = false)
                25 -> s = s.copy(blink = false)
                27 -> s = s.copy(inverse = false)
                28 -> s = s.copy(invisible = false)
                29 -> s = s.copy(strikethrough = false)
                in 30..37 -> s = s.copy(fg = p - 30)
                38 -> {
                    val color = parseSgrColor(i); if (color != null) { s = s.copy(fg = color.first); i += color.second }
                }
                39 -> s = s.copy(fg = TextStyle.COLOR_DEFAULT)
                in 40..47 -> s = s.copy(bg = p - 40)
                48 -> {
                    val color = parseSgrColor(i); if (color != null) { s = s.copy(bg = color.first); i += color.second }
                }
                49 -> s = s.copy(bg = TextStyle.COLOR_DEFAULT)
                in 90..97  -> s = s.copy(fg = p - 90 + 8)  // bright fg
                in 100..107 -> s = s.copy(bg = p - 100 + 8) // bright bg
                else -> {}
            }
            i++
        }
        buffer.currentStyle = s
    }

    /** Returns (color, paramsConsumed) for 38/48;2/5 sequences, or null. */
    private fun parseSgrColor(idx: Int): Pair<Int, Int>? {
        return when (params.getOrElse(idx + 1) { -1 }) {
            5 -> {
                val n = params.getOrElse(idx + 2) { 0 }
                Pair(n, 2) // 256-color
            }
            2 -> {
                val r = params.getOrElse(idx + 2) { 0 }
                val g = params.getOrElse(idx + 3) { 0 }
                val bv = params.getOrElse(idx + 4) { 0 }
                Pair(0x1000000 or (r shl 16) or (g shl 8) or bv, 4) // 24-bit RGB
            }
            else -> null
        }
    }

    // --- The colours the far end may choose (OSC 4, 10, 11 and their undo) ---

    /**
     * What the screen paints with when nothing has been asked for, pushed in by the view.
     *
     * The palette belongs to the terminal — a far end that sets colour 1 to red expects colour 1
     * to *be* red — while which colours it starts from is the app's theme, which the terminal has
     * no business knowing about. So the view hands them over and they are used for two things
     * only: as the answer to a query about a colour nobody has overridden, and as nothing else.
     * Drawing still reads the theme's own copy.
     */
    private var themePalette: IntArray? = null
    private var themeForeground: Int? = null
    private var themeBackground: Int? = null

    /**
     * The colours chosen over the session, as opaque ARGB.
     *
     * They outlive a change of theme on purpose, and that was the user's call against mine: a
     * phone that turns dark at sunset would otherwise throw away a scheme the host had asked for,
     * in the middle of a session, because of a clock. Only `OSC 104/110/111` take them back, or
     * the session ending — the emulator is the session's, so there is nothing to clean up.
     *
     * Volatile because the screen reads them while drawing, which is not always under the lock.
     */
    private val paletteOverride = HashMap<Int, Int>()
    @Volatile private var foregroundOverride: Int? = null
    @Volatile private var backgroundOverride: Int? = null
    @Volatile private var cursorOverride: Int? = null

    /** Told by the view, whenever it knows or its theme changes. */
    fun useThemeColours(palette: IntArray, foreground: Int, background: Int) {
        themePalette = palette
        themeForeground = foreground
        themeBackground = background
    }

    /** The colour the far end gave [index], or null where the theme's own still stands. */
    fun chosenPaletteColour(index: Int): Int? = synchronized(paletteOverride) { paletteOverride[index] }

    /** The default text colour the far end chose, or null. */
    val chosenForeground: Int? get() = foregroundOverride

    /** The default background the far end chose, or null. */
    val chosenBackground: Int? get() = backgroundOverride

    /**
     * The cursor colour the far end chose, or null for the one the screen would use anyway.
     *
     * Its own colour rather than a share of the foreground's, because that is what `OSC 12` is
     * for: a scheme that wants the cursor to stand out against text it has just recoloured has no
     * other way to say so.
     */
    val chosenCursor: Int? get() = cursorOverride

    /**
     * `OSC 4 ; index ; colour` — one palette entry, or several in a row, or a question.
     *
     * Pairs, because xterm takes `4;1;#ff0000;2;#00ff00` and the scripts that install a colour
     * scheme send exactly that rather than one sequence per colour.
     */
    private fun paletteOsc(arg: String) {
        val parts = arg.split(';')
        var i = 0
        while (i + 1 < parts.size) {
            val index = parts[i].trim().toIntOrNull()
            val spec = parts[i + 1]
            if (index != null && index in 0..255) {
                if (spec.trim() == "?") {
                    val known = chosenPaletteColour(index) ?: themePalette?.getOrNull(index)
                    if (known != null) answerColour(4, index, known)
                } else {
                    parseColourSpec(spec)?.let { synchronized(paletteOverride) { paletteOverride[index] = it } }
                }
            }
            i += 2
        }
    }

    /**
     * `OSC 10` and `OSC 11` — the default text colour and the default background.
     *
     * A chain is allowed and is how xterm reads it: `OSC 10 ; fg ; bg ; cursor` sets all three,
     * each argument belonging to the next command number along — which is why one loop serves the
     * three of them and why the number is counted up rather than passed in again.
     */
    private fun defaultColoursOsc(first: Int, arg: String) {
        var which = first
        for (part in arg.split(';')) {
            when (which) {
                10 -> if (part.trim() == "?") answerColour(10, null, foregroundOverride ?: themeForeground ?: WHITE)
                      else parseColourSpec(part)?.let { foregroundOverride = it }
                11 -> if (part.trim() == "?") answerColour(11, null, backgroundOverride ?: themeBackground ?: BLACK)
                      else parseColourSpec(part)?.let { backgroundOverride = it }
                12 -> if (part.trim() == "?") answerColour(12, null, cursorOverride ?: foregroundOverride ?: themeForeground ?: WHITE)
                      else parseColourSpec(part)?.let { cursorOverride = it }
                else -> {}
            }
            which++
        }
    }

    /**
     * Types the answer to a colour question back into the session, the way xterm does:
     * `OSC <n> ; rgb:rrrr/gggg/bbbb` with the terminator the question itself used.
     *
     * This writes to the session, which is the machinery deliberately refused to `OSC 52`'s read
     * form — and the difference is what is being handed over. There it was the phone's clipboard,
     * which is quite often what a password manager put there a moment ago. Here it is a colour,
     * and a far end learning that this terminal is black has learned nothing. **Only colours are
     * ever answered**, the reply has a fixed shape and a fixed length, and the refusal in
     * [handleClipboard] stays exactly where it is.
     *
     * It is worth answering rather than ignoring because editors ask: `OSC 11 ; ?` is how they
     * find out whether they are on a light or a dark terminal, and an editor that gets no answer
     * guesses — often wrongly, and then nothing it prints is readable.
     */
    private fun answerColour(cmd: Int, index: Int?, argb: Int) {
        val r = (argb shr 16) and 0xFF
        val g = (argb shr 8) and 0xFF
        val b = argb and 0xFF
        val body = "rgb:%02x%02x/%02x%02x/%02x%02x".format(r, r, g, g, b, b)
        val head = if (index == null) "\u001b]$cmd;$body" else "\u001b]$cmd;$index;$body"
        val end = if (oscEndedWithBel) "\u0007" else "\u001b\\"
        onSendResponse?.invoke((head + end).toByteArray(Charsets.US_ASCII))
    }

    /**
     * `#rgb`, `#rrggbb` and the rest of that family, or `rgb:r/g/b` — one to four hex digits a
     * channel either way, which is what X11 accepts and what the colour-scheme scripts send.
     *
     * Anything else composes nothing rather than a guess: a name like `papayawhip` would need the
     * whole X11 table, and a colour nobody can read is worse than the one that was already there.
     */
    private fun parseColourSpec(spec: String): Int? {
        val s = spec.trim()
        if (s.startsWith("#")) {
            val hex = s.substring(1)
            if (hex.isEmpty() || hex.length % 3 != 0) return null
            val each = hex.length / 3
            if (each !in 1..4) return null
            return rgb(hex.substring(0, each), hex.substring(each, 2 * each), hex.substring(2 * each))
        }
        if (s.startsWith("rgb:", ignoreCase = true)) {
            val parts = s.substring(4).split('/')
            if (parts.size != 3) return null
            return rgb(parts[0], parts[1], parts[2])
        }
        return null
    }

    private fun rgb(r: String, g: String, b: String): Int? {
        val rr = channel(r) ?: return null
        val gg = channel(g) ?: return null
        val bb = channel(b) ?: return null
        return (0xFF shl 24) or (rr shl 16) or (gg shl 8) or bb
    }

    /** One channel of one to four hex digits, brought down to the eight bits a screen has. */
    private fun channel(part: String): Int? {
        val t = part.trim()
        if (t.isEmpty() || t.length > 4) return null
        if (t.any { it.digitToIntOrNull(16) == null }) return null
        val value = t.toIntOrNull(16) ?: return null
        val full = (1 shl (4 * t.length)) - 1
        return value * 255 / full
    }

    // --- OSC ---

    private fun handleOsc(s: String) {
        val semi = s.indexOf(';')
        if (semi < 0) {
            // The three that take no argument at all. Everything else needs one and is dropped,
            // which is what this did for all of them before.
            when (s.trim().toIntOrNull()) {
                104 -> paletteOverride.clear()
                110 -> foregroundOverride = null
                111 -> backgroundOverride = null
                112 -> cursorOverride = null
            }
            return
        }
        val cmd = s.substring(0, semi).trim().toIntOrNull() ?: return
        val arg = s.substring(semi + 1)
        when (cmd) {
            0, 2 -> onTitleChanged?.invoke(arg) // set window title
            4 -> paletteOsc(arg)
            10, 11, 12 -> defaultColoursOsc(cmd, arg)
            52 -> handleClipboard(arg)
            104 -> arg.split(';').mapNotNull { it.trim().toIntOrNull() }.forEach { paletteOverride.remove(it) }
            110 -> foregroundOverride = null
            111 -> backgroundOverride = null
            112 -> cursorOverride = null
            else -> {}
        }
    }

    /**
     * `OSC 52` — the far end putting text on the clipboard, or asking to be given it.
     *
     * The argument is `<selection>;<base64>`, and **any** selection is taken to mean the
     * clipboard, the empty one included: that is what tmux sends, and insisting on `c` would fail
     * the commonest case there is. (Mosh insists on exactly `c`, which is why a copy made in tmux
     * never leaves a mosh server. Not something this end can mend.)
     *
     * The **read** form — `?` in place of the payload — is deliberately not implemented, and must
     * not be. It asks the terminal to type the clipboard back into the session, so anything able
     * to write to this terminal could walk off with it: a line of a log being tailed, a file that
     * gets `cat`-ed, the login message of a server somebody else administers. What it would be
     * taking is the clipboard of a phone, which quite often holds what a password manager put
     * there a moment ago. The machinery to answer is right there — [onSendResponse], which the
     * device-status replies use — and that is exactly why the refusal is written down here.
     *
     * Nothing else is decided here. Whether this host may write to the clipboard at all is the
     * host's own setting, and whether anybody is looking at the screen is the screen's business.
     */
    private fun handleClipboard(arg: String) {
        val semi = arg.indexOf(';')
        if (semi < 0) return
        val payload = arg.substring(semi + 1)
        if (payload == "?" || payload.isEmpty()) return
        // This cannot be allowed to throw. It runs on the thread that applies host bytes, inside
        // `process`, and the transports call that with no try/catch of their own: an exception
        // from a malformed payload would travel up and end the session. A payload that is not
        // base64 is simply ignored.
        //
        // The MIME decoder is the lenient one — it drops characters outside the alphabet, which
        // is what a sender that wrapped its lines leaves behind. And `java.util.Base64` on
        // purpose: `android.util.Base64` returns the default value under the unit tests'
        // `isReturnDefaultValues`, so a test written against it would prove nothing at all.
        val text = runCatching {
            String(java.util.Base64.getMimeDecoder().decode(payload), Charsets.UTF_8)
        }.getOrNull() ?: return
        if (text.isNotEmpty()) onClipboard?.invoke(text)
    }

    // --- Helpers ---

    private var lastPrintedCodePoint = -1

    private fun printChar(codepoint: Int) {
        val w = CharWidth.of(codepoint)
        // Zero-width (combining marks, variation selectors, ZWJ): drop it so our column
        // count stays aligned with the host, which also counts it as 0. (Applying it to the
        // previous glyph is a later refinement.)
        if (w == 0) return
        lastPrintedCodePoint = codepoint
        // A wide character needs 2 columns; if it doesn't fit, wrap first (it can't straddle
        // the right margin). A narrow char defers the wrap until the next char, as before.
        if (buffer.cursorCol + w > buffer.columns) {
            // Auto-wrap: mark the full line as continuing onto the next one,
            // so copy/paste can join the two without inserting a fake newline
            buffer.setLineWrapped(buffer.cursorRow, true)
            buffer.cursorCol = 0
            lineFeed()
        }
        val row = buffer.cursorRow
        val col = buffer.cursorCol
        // Overwriting half of an existing wide char: clear its orphaned partner first.
        buffer.clearWidePairAt(row, col)
        if (w == 2) {
            buffer.clearWidePairAt(row, col + 1)
            buffer.setWide(row, col, codepoint)
        } else {
            buffer.setCodePoint(row, col, codepoint)
        }
        buffer.cursorCol += w
    }

    private fun lineFeed() {
        if (buffer.cursorRow == buffer.scrollBottom) {
            buffer.scrollUp()
        } else {
            buffer.cursorRow = (buffer.cursorRow + 1).coerceAtMost(buffer.rows - 1)
        }
    }

    private fun reverseLineFeed() {
        if (buffer.cursorRow == buffer.scrollTop) {
            buffer.scrollDown()
        } else {
            buffer.cursorRow = (buffer.cursorRow - 1).coerceAtLeast(0)
        }
    }

    private fun moveCursor(dRow: Int, dCol: Int) {
        buffer.cursorRow = (buffer.cursorRow + dRow).coerceIn(0, buffer.rows - 1)
        buffer.cursorCol = (buffer.cursorCol + dCol).coerceIn(0, buffer.columns - 1)
    }

    private fun moveCursorCol(d: Int) {
        buffer.cursorCol = (buffer.cursorCol + d).coerceIn(0, buffer.columns - 1)
    }

    private fun resetTerminal() {
        // RIS from the alternate screen: leave it first, or the buffer would stay flagged as
        // alt for good and silently stop recording history.
        switchToMainScreen()
        mouseMode = 0
        mouseSgr = false
        buffer.eraseInDisplay(2)
        buffer.cursorRow = 0; buffer.cursorCol = 0
        buffer.scrollTop = 0; buffer.scrollBottom = buffer.rows - 1
        buffer.currentStyle = TextStyle.DEFAULT
        buffer.cursorVisible = true
    }

    private fun switchToAltScreen() {
        if (!onAltScreen) {
            savedMainScreen = buffer.copyScreen()
            savedMainWrapFlags = buffer.copyWrapFlags()
            onAltScreen = true
            buffer.altScreen = true
            buffer.eraseInDisplay(2)
            buffer.cursorRow = 0; buffer.cursorCol = 0
        }
    }

    private fun switchToMainScreen() {
        if (onAltScreen) {
            onAltScreen = false
            buffer.altScreen = false
            val snapshot = savedMainScreen
            if (snapshot != null) {
                buffer.restoreScreen(snapshot)
                savedMainWrapFlags?.let { buffer.restoreWrapFlags(it) }
                savedMainScreen = null
                savedMainWrapFlags = null
            } else {
                buffer.eraseInDisplay(2)
                buffer.cursorRow = 0; buffer.cursorCol = 0
            }
        }
    }

    companion object {
        /**
         * The largest a CSI parameter can be. Every real one is a row, a column, a colour or a
         * count of either, so this is already far past anything a terminal can mean by it.
         */
        const val MAX_PARAM = 65535

        /** How many parameters one sequence can carry. The longest real ones are SGR, under ten. */
        const val MAX_PARAMS = 64

        /** How many intermediate bytes. The standard allows two; four is room to spare. */
        const val MAX_INTERMEDIATE = 4

        /**
         * How long an OSC string may be, in bytes.
         *
         * Sixteen kilobytes because of `OSC 52`: a clipboard payload is base64, so this carries
         * some twelve kilobytes of text, and it is the same ceiling mosh puts on an OSC string
         * (`MAXIMUM_CLIPBOARD_SIZE`, in its `terminaldispatcher.cc`) — so anything a mosh server
         * will hand us fits. Past the limit the bytes are read and dropped: the parser still has
         * to reach the terminator, but nothing is kept and the string is not acted on.
         */
        const val MAX_OSC = 16 * 1024

        /**
         * What a colour question is answered with before the screen has said what its theme is.
         *
         * Only reachable from a test, or from a question asked in the instant between a terminal
         * being built and the view attaching to it. Answering something is still better than
         * answering nothing: an editor that gets no reply assumes a dark terminal anyway.
         */
        private const val WHITE = 0xFFFFFFFF.toInt()
        private const val BLACK = 0xFF000000.toInt()
    }
}
