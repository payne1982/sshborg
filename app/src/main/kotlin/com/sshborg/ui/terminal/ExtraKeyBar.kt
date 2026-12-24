package com.sshborg.ui.terminal

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Spellcheck
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sshborg.R
import com.sshborg.data.BarAction
import com.sshborg.data.ExtraBar
import com.sshborg.data.ExtraBarPresets
import com.sshborg.data.ExtraKeyDef
import com.sshborg.data.ModKey
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

private val ExtraKeyFont = com.sshborg.ui.common.condensedFont
/**
 * Arrow glyphs in the terminal's own font, which the app already ships — the Nerd Font is a
 * superset of plain JetBrains Mono, so a second copy in res/font would have been half a
 * megabyte of duplicate outlines for four arrows.
 */
@Composable
private fun arrowKeyFont(): FontFamily = com.sshborg.ui.common.monoFont()

/** Toggle states the bar reflects and the callbacks it drives; owned by the terminal screen. */
class ExtraBarState(
    val ctrlActive: Boolean,
    val altActive: Boolean,
    val wordMode: Boolean,
    val pinned: Boolean,
    val keyboardVisible: Boolean,
    /** Whether a tap is being handed to the application as a click, for this session. */
    val tapAsClick: Boolean,
    /** Whether an application is asking for the mouse at all: without one there is nothing to hand. */
    val mouseWanted: Boolean,
    val onCtrlToggle: () -> Unit,
    val onAltToggle: () -> Unit,
    val onWordModeToggle: () -> Unit,
    val onPinToggle: () -> Unit,
    val onKeyboardToggle: () -> Unit,
    val onTapClickToggle: () -> Unit,
    val onDisconnect: () -> Unit,
    /** Raw bytes to the session; the screen applies the sticky Ctrl/Alt to single bytes. */
    val onKey: (ByteArray) -> Unit,
    val cursorKeys: (Char) -> ByteArray,
)

/** Display name of a bar: custom bars carry their own, presets are localised. */
@Composable
fun extraBarName(bar: ExtraBar): String =
    if (bar.isPreset) stringResource(ExtraBarPresets.nameRes(bar.id)) else bar.name

/**
 * The extra-key bar, rendered from an [ExtraBar] description (issue #12). Rows with
 * `fit` share the width between their keys; other rows keep natural widths and
 * scroll horizontally. [bars] feeds the on-bar switch menu (custom first, then presets).
 */
@Composable
fun ExtraKeyBar(
    bar: ExtraBar,
    state: ExtraBarState,
    bars: List<ExtraBar>,
    onSelectBar: (String) -> Unit,
    modifier: Modifier = Modifier,
    /** Editor preview: keys select instead of sending; [selected] is (row, index). */
    editing: Boolean = false,
    selected: Pair<Int, Int>? = null,
    onSelectKey: (Pair<Int, Int>) -> Unit = {},
) {
    val fontSize = bar.fontScale.sp.sp
    // The switch key swaps the keys for a row of bar names in place: same height, no
    // popup window, so the soft keyboard stays where it is and the terminal doesn't resize.
    var choosing by remember { mutableStateOf(false) }
    BackHandler(choosing) { choosing = false }

    Box(
        modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
      // IntrinsicSize.Min is what lets the key beside the rows be exactly as tall as they are:
      // the row takes the height its own content asks for, and a child filling that height gets
      // the same number. Without it the key is its own small self and sits centred against two
      // or three rows of keys, which is where this started.
      Row(
          Modifier.fillMaxWidth().height(IntrinsicSize.Min),
          horizontalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        // The way back, and it may not be a key among the keys: the rows scroll sideways, so
        // anything inside one can be scrolled out of reach — and while a tap is a click this is
        // the only thing left that opens the keyboard. Outside the rows it cannot be scrolled
        // away. It is here only while the tap is actually being diverted; the rest of the time
        // the bar looks exactly as it always did.
        if (state.tapAsClick && state.mouseWanted && !editing) {
            IconKey(
                Icons.Filled.Keyboard, stringResource(R.string.terminal_keyboard_cd),
                // Padded first and filled after, so the inset is outside the key and the key
                // reaches exactly as far as the rows beside it do.
                Modifier.padding(start = 2.dp, top = 2.dp, bottom = 2.dp).fillMaxHeight(),
                active = state.keyboardVisible, onClick = state.onKeyboardToggle,
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .then(if (choosing) Modifier.alpha(0f).focusProperties { canFocus = false } else Modifier)
                .padding(horizontal = 2.dp, vertical = 2.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            bar.rows.forEachIndexed { r, row ->
                val rowModifier =
                    if (row.fit) Modifier.fillMaxWidth()
                    else Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
                Row(rowModifier, horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                    row.keys.forEachIndexed { i, key ->
                        val keyModifier = if (row.fit) Modifier.weight(1f) else Modifier
                        val pos = r to i
                        ExtraKeyItem(
                            key, state, fontSize, keyModifier, fit = row.fit,
                            onSwitch = { choosing = true },
                            selectOverride = if (editing) ({ onSelectKey(pos) }) else null,
                            highlighted = editing && selected == pos,
                        )
                    }
                }
            }
        }
      }
        if (choosing) {
            Row(
                modifier = Modifier
                    .matchParentSize()
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .pointerInput(Unit) { detectTapGestures { } }   // swallow taps between chips
                    .padding(horizontal = 2.dp, vertical = 2.dp)
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                IconKey(Icons.Filled.Close, stringResource(android.R.string.cancel), Modifier) { choosing = false }
                bars.forEach { b ->
                    ExtraKey(
                        label = extraBarName(b), fontSize = fontSize, active = b.id == bar.id,
                        onClick = { onSelectBar(b.id); choosing = false },
                    )
                }
            }
        }
    }
}

@Composable
private fun RowScope.ExtraKeyItem(
    key: ExtraKeyDef,
    state: ExtraBarState,
    fontSize: androidx.compose.ui.unit.TextUnit,
    modifier: Modifier,
    fit: Boolean,
    onSwitch: () -> Unit,
    /** Editor preview: replaces every key's action with "select me". */
    selectOverride: (() -> Unit)? = null,
    highlighted: Boolean = false,
) {
    // Stretched keys get their room from the weight; a narrow phone with 9 columns
    // can't afford 8dp of padding each side around "Home" or "PgUp".
    val hPad = if (fit) 2.dp else 8.dp
    val editing = selectOverride != null
    fun click(real: () -> Unit): () -> Unit = selectOverride ?: real
    when (key) {
        is ExtraKeyDef.Special -> ExtraKey(
            label = key.displayLabel, fontSize = fontSize, modifier = modifier, hPad = hPad,
            active = highlighted, isArrow = key.key.isArrow, repeatOnHold = key.repeatOnHold && !editing,
            onClick = click { state.onKey(key.key.bytes(state.cursorKeys)) },
        )
        is ExtraKeyDef.Modifier -> ExtraKey(
            label = key.displayLabel, fontSize = fontSize, modifier = modifier, hPad = hPad,
            active = highlighted || (if (key.mod == ModKey.CTRL) state.ctrlActive else state.altActive),
            onClick = click(if (key.mod == ModKey.CTRL) state.onCtrlToggle else state.onAltToggle),
        )
        is ExtraKeyDef.Text -> ExtraKey(
            label = key.displayLabel, fontSize = fontSize, modifier = modifier, hPad = hPad,
            active = highlighted,
            onClick = click { state.onKey(key.unescaped.toByteArray(Charsets.UTF_8)) },
        )
        is ExtraKeyDef.Action -> when (key.action) {
            BarAction.PASTE -> {
                val clipboard = LocalClipboard.current
                val scope = rememberCoroutineScope()
                IconKey(Icons.Filled.ContentPaste, stringResource(R.string.terminal_paste_cd), modifier,
                    active = highlighted, iconSize = 24.dp, hPad = hPad,
                    onClick = click {
                        scope.launch {
                            clipboard.getClipEntry()?.clipData?.getItemAt(0)?.text?.toString()
                                ?.toByteArray(Charsets.UTF_8)
                                ?.let { state.onKey(it) }
                        }
                    },
                )
            }
            BarAction.PIN -> IconKey(
                if (state.pinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                stringResource(R.string.terminal_pin_keys_cd), modifier, active = highlighted || state.pinned, hPad = hPad,
                onClick = click(state.onPinToggle),
            )
            BarAction.WORD_MODE -> IconKey(
                // Named like every other key on the bar: it was the one left without a label,
                // which left a screen reader with a button that says nothing.
                Icons.Filled.Spellcheck, stringResource(R.string.extra_key_action_word_mode),
                modifier, active = highlighted || state.wordMode, hPad = hPad,
                onClick = click(state.onWordModeToggle),
            )
            BarAction.KEYBOARD -> IconKey(
                Icons.Filled.Keyboard, stringResource(R.string.terminal_keyboard_cd), modifier, hPad = hPad,
                active = highlighted || state.keyboardVisible, onClick = click(state.onKeyboardToggle),
            )
            BarAction.TAP_CLICK -> IconKey(
                Icons.Filled.TouchApp, stringResource(R.string.extra_key_action_tap_click),
                // Dim while no application is asking for the mouse: there the switch is on but
                // changes nothing, and a key that looks ready when it is idle tells a lie.
                modifier.alpha(if (state.mouseWanted || editing) 1f else 0.4f),
                active = highlighted || state.tapAsClick, hPad = hPad,
                onClick = click(state.onTapClickToggle),
            )
            BarAction.DISCONNECT -> IconKey(
                Icons.Filled.Close, stringResource(R.string.extra_key_action_disconnect), modifier,
                active = highlighted, hPad = hPad, onClick = click(state.onDisconnect),
            )
            BarAction.SWITCH_BAR -> IconKey(
                Icons.Filled.SwapHoriz, stringResource(R.string.terminal_switch_bar_cd), modifier, hPad = hPad,
                active = highlighted, onClick = click(onSwitch),
            )
        }
    }
}

/** A no-op state for previews (editor): nothing toggles, nothing is sent. */
fun previewExtraBarState() = ExtraBarState(
    ctrlActive = false, altActive = false, wordMode = false, pinned = false, keyboardVisible = false, tapAsClick = false, mouseWanted = false,
    onCtrlToggle = {}, onAltToggle = {}, onWordModeToggle = {}, onPinToggle = {}, onKeyboardToggle = {}, onTapClickToggle = {}, onDisconnect = {},
    onKey = {}, cursorKeys = { byteArrayOf() },
)

@Composable
private fun IconKey(
    icon: ImageVector,
    contentDescription: String?,
    modifier: Modifier,
    active: Boolean = false,
    iconSize: Dp = 18.dp,
    hPad: Dp = 8.dp,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .background(
                if (active) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surface,
                MaterialTheme.shapes.extraSmall,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = hPad, vertical = if (iconSize >= 24.dp) 4.dp else 7.dp),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(iconSize),
            tint = if (active) MaterialTheme.colorScheme.onPrimaryContainer
                   else MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun ExtraKey(
    label: String,
    fontSize: androidx.compose.ui.unit.TextUnit,
    modifier: Modifier = Modifier,
    hPad: Dp = 8.dp,
    active: Boolean = false,
    isArrow: Boolean = false,
    // Hold-to-repeat, like the keyboard's own backspace (issue #11): tap = one press,
    // hold = keep firing until released. Off by default so ordinary keys still tap once.
    repeatOnHold: Boolean = false,
    onClick: () -> Unit,
) {
    val bg        = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
    val textColor = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
    val interaction = remember { MutableInteractionSource() }
    // For repeat keys we drive the gesture ourselves (fire on down, then auto-repeat),
    // so clickable is replaced by pointerInput + an explicit ripple to keep the press
    // feedback. Timings follow the system key-repeat values, matching backspace.
    //
    // Two rules keep the repeat from outliving the finger (it used to: the key kept
    // firing after release, cursor moving on its own). The gesture must NOT be keyed on
    // the click lambda — the terminal screen builds a fresh ExtraBarState on every
    // recomposition, so the lambda changes identity mid-press, pointerInput restarts and
    // the gesture coroutine dies while suspended in waitForUpOrCancellation(); we read the
    // latest lambda through rememberUpdatedState instead. And the repeat must be a child of
    // the gesture's own scope, stopped in a finally, so a cancelled gesture takes it with
    // it — the composition scope it used to run in survives a pointerInput restart.
    val click = rememberUpdatedState(onClick)
    val pressModifier = if (repeatOnHold) {
        Modifier
            .indication(interaction, ripple())
            .pointerInput(Unit) {
                coroutineScope {
                    val gestureScope = this
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val press = PressInteraction.Press(down.position)
                        interaction.tryEmit(press)
                        click.value()  // immediate first press, like backspace on key-down
                        var released = false
                        val repeatJob = gestureScope.launch {
                            delay(android.view.ViewConfiguration.getKeyRepeatTimeout().toLong())
                            while (isActive) {
                                click.value()
                                delay(android.view.ViewConfiguration.getKeyRepeatDelay().toLong())
                            }
                        }
                        try {
                            released = waitForUpOrCancellation() != null
                        } finally {
                            repeatJob.cancel()
                            interaction.tryEmit(
                                if (released) PressInteraction.Release(press)
                                else PressInteraction.Cancel(press)
                            )
                        }
                    }
                }
            }
    } else {
        Modifier.clickable(onClick = onClick)
    }
    Box(
        modifier = modifier
            .background(bg, MaterialTheme.shapes.extraSmall)
            .then(pressModifier)
            .padding(horizontal = if (isArrow && hPad >= 8.dp) 10.dp else hPad, vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            fontSize = fontSize,
            fontFamily = if (isArrow) arrowKeyFont() else ExtraKeyFont,
            fontWeight = if (active || isArrow) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            color = textColor,
        )
    }
}
