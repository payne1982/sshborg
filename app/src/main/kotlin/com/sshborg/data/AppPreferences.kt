package com.sshborg.data

import com.sshborg.terminal.saneScrollback
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.appcompat.app.AppCompatDelegate
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONObject

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "app_prefs")

class AppPreferences(private val context: Context) {

    private object Keys {
        val BIOMETRIC_LOCK           = booleanPreferencesKey("biometric_lock")
        val LOCK_MODE                = intPreferencesKey("lock_mode")
        val KEYSTORE_ENCRYPTION      = booleanPreferencesKey("keystore_encryption")
        val CONFIRM_EXIT             = booleanPreferencesKey("confirm_exit")
        val LOCK_TIMEOUT_SECONDS      = intPreferencesKey("lock_timeout_seconds")
        val ROOT_WARNING_ACKNOWLEDGED = booleanPreferencesKey("root_warning_acknowledged")
        val INVERT_TERMINAL_SCROLL    = booleanPreferencesKey("invert_terminal_scroll")
        val NIGHT_MODE                = intPreferencesKey("night_mode")
        val ALLOW_SCREENSHOTS         = booleanPreferencesKey("allow_screenshots")
        val SCROLLBACK_LINES          = intPreferencesKey("scrollback_lines")
        val MOSH_SESSION_MINUTES      = intPreferencesKey("mosh_session_minutes")
        val TERMINAL_FONT_SIZE        = intPreferencesKey("terminal_font_size")
        val KEEP_SCREEN_ON            = booleanPreferencesKey("keep_screen_on")
        val TERMINAL_BAR_AUTO_HIDE    = booleanPreferencesKey("terminal_bar_auto_hide")
        val TERMINAL_HIDE_STATUS_BAR  = booleanPreferencesKey("terminal_hide_status_bar")
        val TERMINAL_COLOR_SCHEME     = intPreferencesKey("terminal_color_scheme")
        val DOUBLE_TAP_ACTION         = intPreferencesKey("double_tap_action")
        val SFTP_SORT_DIRS_FIRST      = booleanPreferencesKey("sftp_sort_dirs_first")
        val HISTORY_SUGGESTIONS          = booleanPreferencesKey("history_suggestions")
        val TAP_IS_CLICK                 = booleanPreferencesKey("tap_is_click")
        val SUGGESTIONS_BAR_STICKY       = booleanPreferencesKey("suggestions_bar_sticky")
        val EXTRA_KEYS_BAR_PINNED        = booleanPreferencesKey("extra_keys_bar_pinned")
        val HOST_SORT_MODE               = intPreferencesKey("host_sort_mode")
        val EXTRA_BAR_SELECTED           = stringPreferencesKey("extra_bar_selected")   // ExtraBar id
        val EXTRA_BAR_CUSTOM             = stringPreferencesKey("extra_bar_custom")     // JSON array
        val SECURITY_REMINDER_DISMISSED  = booleanPreferencesKey("security_reminder_dismissed")
        val PRIVACY_POLICY_ACCEPTED      = booleanPreferencesKey("privacy_policy_accepted")
        // In-app lock secret (mode LOCK_SECRET): a salted PBKDF2 hash, never the secret itself.
        val LOCK_SECRET_KIND     = stringPreferencesKey("lock_secret_kind")   // "pin" | "passphrase"
        val LOCK_SECRET_SALT     = stringPreferencesKey("lock_secret_salt")   // base64
        val LOCK_SECRET_HASH     = stringPreferencesKey("lock_secret_hash")   // base64
        val LOCK_SECRET_ITER     = intPreferencesKey("lock_secret_iterations")
        val LOCK_FAILED_ATTEMPTS = intPreferencesKey("lock_failed_attempts")
        val LOCK_LOCKOUT_UNTIL   = longPreferencesKey("lock_lockout_until")   // epoch millis
    }

    /**
     * App-lock mode. Backward compatible with the old boolean [Keys.BIOMETRIC_LOCK]:
     * if the new int key was never written, an old `biometric_lock = true` maps to
     * [LOCK_BIOMETRIC], everything else to [LOCK_NONE]. So users who had the biometric
     * lock on keep it, and nobody who had it off is suddenly locked.
     */
    val lockMode: Flow<Int> =
        context.dataStore.data.map { p ->
            p[Keys.LOCK_MODE] ?: if (p[Keys.BIOMETRIC_LOCK] == true) LOCK_BIOMETRIC else LOCK_NONE
        }

    val keystoreEncryption: Flow<Boolean> =
        context.dataStore.data.map { it[Keys.KEYSTORE_ENCRYPTION] ?: false }

    val confirmExit: Flow<Boolean> =
        context.dataStore.data.map { it[Keys.CONFIRM_EXIT] ?: false }

    /** Lock timeout in seconds. 0 = lock immediately on every app switch. Default 60 (1 minute). */
    val lockTimeoutSeconds: Flow<Int> =
        context.dataStore.data.map { it[Keys.LOCK_TIMEOUT_SECONDS] ?: DEFAULT_LOCK_TIMEOUT_SECONDS }

    val rootWarningAcknowledged: Flow<Boolean> =
        context.dataStore.data.map { it[Keys.ROOT_WARNING_ACKNOWLEDGED] ?: false }

    val invertTerminalScroll: Flow<Boolean> =
        context.dataStore.data.map { it[Keys.INVERT_TERMINAL_SCROLL] ?: false }

    val nightMode: Flow<Int> =
        context.dataStore.data.map { it[Keys.NIGHT_MODE] ?: AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM }

    suspend fun setLockMode(mode: Int) {
        context.dataStore.edit { it[Keys.LOCK_MODE] = mode }
        lockSnapshot()
    }

    suspend fun setKeystoreEncryption(enabled: Boolean) {
        context.dataStore.edit { it[Keys.KEYSTORE_ENCRYPTION] = enabled }
    }

    suspend fun setConfirmExit(enabled: Boolean) {
        context.dataStore.edit { it[Keys.CONFIRM_EXIT] = enabled }
    }

    suspend fun setLockTimeoutSeconds(seconds: Int) {
        context.dataStore.edit { it[Keys.LOCK_TIMEOUT_SECONDS] = seconds }
        lockSnapshot()
    }

    suspend fun setRootWarningAcknowledged() {
        context.dataStore.edit { it[Keys.ROOT_WARNING_ACKNOWLEDGED] = true }
    }

    suspend fun setInvertTerminalScroll(enabled: Boolean) {
        context.dataStore.edit { it[Keys.INVERT_TERMINAL_SCROLL] = enabled }
    }

    /**
     * The terminal's title bar slides away by itself and comes back on a tap. Default true: the
     * bar costs about five lines of terminal, and as an overlay it takes none — it draws over the
     * top rows instead of pushing them down, so the grid never resizes and the remote program
     * never sees a SIGWINCH. Turn it off to have it fixed, as it was before.
     */
    val terminalBarAutoHide: Flow<Boolean> =
        context.dataStore.data.map { it[Keys.TERMINAL_BAR_AUTO_HIDE] ?: true }

    suspend fun setTerminalBarAutoHide(enabled: Boolean) {
        context.dataStore.edit { it[Keys.TERMINAL_BAR_AUTO_HIDE] = enabled }
    }

    /** Hide Android's status bar while a terminal is on screen. Default false. */
    val terminalHideStatusBar: Flow<Boolean> =
        context.dataStore.data.map { it[Keys.TERMINAL_HIDE_STATUS_BAR] ?: false }

    suspend fun setTerminalHideStatusBar(enabled: Boolean) {
        context.dataStore.edit { it[Keys.TERMINAL_HIDE_STATUS_BAR] = enabled }
    }

    /** In the SFTP browser, list folders before files. Default true (folders first). */
    val sftpSortDirsFirst: Flow<Boolean> =
        context.dataStore.data.map { it[Keys.SFTP_SORT_DIRS_FIRST] ?: true }

    suspend fun setSftpSortDirsFirst(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SFTP_SORT_DIRS_FIRST] = enabled }
    }

    suspend fun setNightMode(mode: Int) {
        context.dataStore.edit { it[Keys.NIGHT_MODE] = mode }
    }

    val allowScreenshots: Flow<Boolean> =
        context.dataStore.data.map { it[Keys.ALLOW_SCREENSHOTS] ?: false }

    suspend fun setAllowScreenshots(enabled: Boolean) {
        context.dataStore.edit { it[Keys.ALLOW_SCREENSHOTS] = enabled }
    }

    /** Number of scrollback lines kept in memory. Default 2000. */
    val scrollbackLines: Flow<Int> =
        context.dataStore.data.map { it[Keys.SCROLLBACK_LINES] ?: 2000 }

    suspend fun setScrollbackLines(lines: Int) {
        context.dataStore.edit { it[Keys.SCROLLBACK_LINES] = lines }
    }

    /**
     * How long a mosh session survives with no contact, in minutes. Default and floor one hour.
     *
     * It is the figure the *server* is told; what the client waits is derived from it, five minutes
     * shorter. [MoshPatience] holds both and says why.
     */
    val moshSessionMinutes: Flow<Int> =
        context.dataStore.data.map {
            MoshPatience.serverMinutes(it[Keys.MOSH_SESSION_MINUTES] ?: MoshPatience.DEFAULT_MINUTES)
        }

    suspend fun setMoshSessionMinutes(minutes: Int) {
        context.dataStore.edit { it[Keys.MOSH_SESSION_MINUTES] = MoshPatience.serverMinutes(minutes) }
    }

    /** Default terminal font size in sp. 13sp ≈ the 36px the app used before this setting. */
    val terminalFontSize: Flow<Int> =
        context.dataStore.data.map { it[Keys.TERMINAL_FONT_SIZE] ?: DEFAULT_TERMINAL_FONT_SIZE }

    suspend fun setTerminalFontSize(sp: Int) {
        context.dataStore.edit { it[Keys.TERMINAL_FONT_SIZE] = sp }
    }

    /** Keep the screen awake while a terminal is open. Default false (saves battery). */
    val keepScreenOn: Flow<Boolean> =
        context.dataStore.data.map { it[Keys.KEEP_SCREEN_ON] ?: false }

    suspend fun setKeepScreenOn(enabled: Boolean) {
        context.dataStore.edit { it[Keys.KEEP_SCREEN_ON] = enabled }
    }

    /** Terminal color scheme: dark (default), light, or following the app theme. */
    val terminalColorScheme: Flow<Int> =
        context.dataStore.data.map { it[Keys.TERMINAL_COLOR_SCHEME] ?: TERMINAL_SCHEME_DARK }

    suspend fun setTerminalColorScheme(scheme: Int) {
        context.dataStore.edit { it[Keys.TERMINAL_COLOR_SCHEME] = scheme }
    }

    /** What a double-tap on the terminal sends: nothing (default), one Tab, or two Tabs. */
    val doubleTapAction: Flow<Int> =
        context.dataStore.data.map { it[Keys.DOUBLE_TAP_ACTION] ?: DOUBLE_TAP_NONE }

    suspend fun setDoubleTapAction(action: Int) {
        context.dataStore.edit { it[Keys.DOUBLE_TAP_ACTION] = action }
    }

    companion object {
        const val DEFAULT_TERMINAL_FONT_SIZE = 13
        const val DEFAULT_LOCK_TIMEOUT_SECONDS = 60

        // Keys of the synchronous mirror (see [lockSnapshot]).
        private const val MIRROR_MODE    = "mode"
        private const val MIRROR_TIMEOUT = "timeout_seconds"
        private const val MIRROR_KIND    = "secret_kind"
        const val MIN_TERMINAL_FONT_SIZE = 8
        const val MAX_TERMINAL_FONT_SIZE = 32

        const val TERMINAL_SCHEME_DARK = 0
        const val TERMINAL_SCHEME_LIGHT = 1
        const val TERMINAL_SCHEME_FOLLOW_APP = 2

        const val HOST_SORT_ALPHA   = 0
        const val HOST_SORT_RECENT  = 1
        const val HOST_SORT_POPULAR = 2
        const val HOST_SORT_MANUAL  = 3

        const val DOUBLE_TAP_NONE = 0
        const val DOUBLE_TAP_TAB = 1
        const val DOUBLE_TAP_TAB_TWICE = 2

        // App-lock modes (see [lockMode]).
        const val LOCK_NONE = 0       // no lock (default)
        const val LOCK_BIOMETRIC = 1  // biometric only, device credential only if no biometric enrolled
        const val LOCK_DEVICE = 2     // any device screen lock: biometric, PIN, pattern, or password
        const val LOCK_SECRET = 3     // in-app PIN or passphrase (works without device hardware; see AppLockManager)
    }

    /**
     * Whether a session starts with the tap handed to an application as a click. Default **false**.
     *
     * Off on purpose for the version it arrives in: it changes what the commonest gesture on the
     * screen does, so the people who want it should find it and turn it on before anybody else
     * gets it by surprise. The default is worth revisiting once somebody has lived with it.
     */
    val tapIsClick: Flow<Boolean> =
        context.dataStore.data.map { it[Keys.TAP_IS_CLICK] ?: false }

    suspend fun setTapIsClick(enabled: Boolean) {
        context.dataStore.edit { it[Keys.TAP_IS_CLICK] = enabled }
    }

    /** Whether to show shell history suggestions above the keyboard. Default true. */
    val historySuggestions: Flow<Boolean> =
        context.dataStore.data.map { it[Keys.HISTORY_SUGGESTIONS] ?: true }

    suspend fun setHistorySuggestions(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HISTORY_SUGGESTIONS] = enabled }
    }

    /** Whether to keep the suggestion bar always visible (fixed height) to avoid terminal resizing. Default false. */
    val suggestionsBarSticky: Flow<Boolean> =
        context.dataStore.data.map { it[Keys.SUGGESTIONS_BAR_STICKY] ?: false }

    suspend fun setSuggestionsBarSticky(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SUGGESTIONS_BAR_STICKY] = enabled }
    }

    /**
     * Default "pinned" state of the extra-keys bar: when true the bar stays visible
     * even with the soft keyboard closed. This is only the starting value; the on-bar
     * pin overrides it for the lifetime of a terminal cluster. Default false.
     */
    val extraKeysBarPinned: Flow<Boolean> =
        context.dataStore.data.map { it[Keys.EXTRA_KEYS_BAR_PINNED] ?: false }

    suspend fun setExtraKeysBarPinned(enabled: Boolean) {
        context.dataStore.edit { it[Keys.EXTRA_KEYS_BAR_PINNED] = enabled }
    }

    /** Order of the host list and its groups; see [HostSort]. Default alphabetical, which is
     *  what the list has always shown. */
    val hostSortMode: Flow<Int> =
        context.dataStore.data.map { it[Keys.HOST_SORT_MODE] ?: HOST_SORT_ALPHA }

    suspend fun setHostSortMode(mode: Int) {
        context.dataStore.edit { it[Keys.HOST_SORT_MODE] = mode }
    }

    /** Id of the extra-key bar layout in use (a preset or a custom bar). */
    val extraBarSelectedId: Flow<String> =
        context.dataStore.data.map { it[Keys.EXTRA_BAR_SELECTED] ?: ExtraBarPresets.STANDARD }

    suspend fun setExtraBarSelectedId(id: String) {
        context.dataStore.edit { it[Keys.EXTRA_BAR_SELECTED] = id }
    }

    /** User-defined bars, stored as one JSON array. */
    val customExtraBars: Flow<List<ExtraBar>> =
        context.dataStore.data.map { ExtraBarJson.decodeAll(it[Keys.EXTRA_BAR_CUSTOM]) }

    suspend fun setCustomExtraBars(bars: List<ExtraBar>) {
        context.dataStore.edit { it[Keys.EXTRA_BAR_CUSTOM] = ExtraBarJson.encodeAll(bars) }
    }

    /** Custom bars first, then the presets — the order every picker shows. */
    val allExtraBars: Flow<List<ExtraBar>> =
        customExtraBars.map { it + ExtraBarPresets.all }

    /** The bar to render: the selected one, or the standard preset if it no longer exists. */
    val extraBar: Flow<ExtraBar> =
        combine(extraBarSelectedId, customExtraBars) { id, custom ->
            custom.find { it.id == id } ?: ExtraBarPresets.byId(id) ?: ExtraBarPresets.all.first()
        }

    val securityReminderDismissed: Flow<Boolean> =
        context.dataStore.data.map { it[Keys.SECURITY_REMINDER_DISMISSED] ?: false }

    suspend fun setSecurityReminderDismissed() {
        context.dataStore.edit { it[Keys.SECURITY_REMINDER_DISMISSED] = true }
    }

    val privacyPolicyAccepted: Flow<Boolean> =
        context.dataStore.data.map { it[Keys.PRIVACY_POLICY_ACCEPTED] ?: false }

    suspend fun setPrivacyPolicyAccepted() {
        context.dataStore.edit { it[Keys.PRIVACY_POLICY_ACCEPTED] = true }
    }

    // ── Lock state, readable without suspending ──────────────────────────────
    // MainActivity has to know whether to put the lock gate up in the *same frame* it starts:
    // an asynchronous read leaves a gap, and the opaque cover that used to hide that gap is
    // precisely what could stay on screen for good (see MainActivity). DataStore is
    // asynchronous by design, so every write that changes the lock also mirrors it into a
    // small SharedPreferences file, which can be read on the main thread.

    private val lockMirror by lazy {
        context.getSharedPreferences("lock_snapshot", Context.MODE_PRIVATE)
    }

    /** Everything needed to decide about the lock, with no suspension. */
    data class LockSnapshot(val mode: Int, val timeoutSeconds: Int, val secretKind: String?)

    /** The mirrored lock state, or null on the first start after the update: nothing mirrored yet. */
    fun lockSnapshotOrNull(): LockSnapshot? {
        if (!lockMirror.contains(MIRROR_MODE)) return null
        return LockSnapshot(
            mode = lockMirror.getInt(MIRROR_MODE, LOCK_NONE),
            timeoutSeconds = lockMirror.getInt(MIRROR_TIMEOUT, DEFAULT_LOCK_TIMEOUT_SECONDS),
            secretKind = lockMirror.getString(MIRROR_KIND, null),
        )
    }

    /** Reads the real lock state and refreshes the mirror [lockSnapshotOrNull] reads. */
    suspend fun lockSnapshot(): LockSnapshot {
        val p = context.dataStore.data.first()
        val snapshot = LockSnapshot(
            mode = p[Keys.LOCK_MODE]
                ?: if (p[Keys.BIOMETRIC_LOCK] == true) LOCK_BIOMETRIC else LOCK_NONE,
            timeoutSeconds = p[Keys.LOCK_TIMEOUT_SECONDS] ?: DEFAULT_LOCK_TIMEOUT_SECONDS,
            secretKind = p[Keys.LOCK_SECRET_KIND],
        )
        val e = lockMirror.edit()
        e.putInt(MIRROR_MODE, snapshot.mode)
        e.putInt(MIRROR_TIMEOUT, snapshot.timeoutSeconds)
        if (snapshot.secretKind == null) e.remove(MIRROR_KIND)
        else e.putString(MIRROR_KIND, snapshot.secretKind)
        e.apply()
        return snapshot
    }

    // ── In-app lock secret (PIN / passphrase) ─────────────────────────────────
    // Persisted only as a salted PBKDF2 hash (see AppLockManager). Deliberately NOT
    // part of the settings backup, like lock_mode — a security gate tied to this
    // install, never carried to another device.

    /** A stored lock secret: the hash and the parameters needed to re-derive it. */
    data class LockSecret(val kind: String, val saltB64: String, val hashB64: String, val iterations: Int)

    suspend fun readLockSecret(): LockSecret? {
        val p = context.dataStore.data.first()
        val kind = p[Keys.LOCK_SECRET_KIND] ?: return null
        val salt = p[Keys.LOCK_SECRET_SALT] ?: return null
        val hash = p[Keys.LOCK_SECRET_HASH] ?: return null
        val iter = p[Keys.LOCK_SECRET_ITER] ?: return null
        return LockSecret(kind, salt, hash, iter)
    }

    suspend fun writeLockSecret(secret: LockSecret) {
        context.dataStore.edit {
            it[Keys.LOCK_SECRET_KIND] = secret.kind
            it[Keys.LOCK_SECRET_SALT] = secret.saltB64
            it[Keys.LOCK_SECRET_HASH] = secret.hashB64
            it[Keys.LOCK_SECRET_ITER] = secret.iterations
        }
        lockSnapshot()
    }

    /** Removes the stored secret and resets the throttling counters. */
    suspend fun clearLockSecret() {
        context.dataStore.edit {
            it.remove(Keys.LOCK_SECRET_KIND); it.remove(Keys.LOCK_SECRET_SALT)
            it.remove(Keys.LOCK_SECRET_HASH); it.remove(Keys.LOCK_SECRET_ITER)
            it.remove(Keys.LOCK_FAILED_ATTEMPTS); it.remove(Keys.LOCK_LOCKOUT_UNTIL)
        }
        lockSnapshot()
    }

    /** (failedAttempts, lockoutUntilEpochMillis). */
    suspend fun readLockAttempts(): Pair<Int, Long> {
        val p = context.dataStore.data.first()
        return (p[Keys.LOCK_FAILED_ATTEMPTS] ?: 0) to (p[Keys.LOCK_LOCKOUT_UNTIL] ?: 0L)
    }

    suspend fun writeLockAttempts(failedAttempts: Int, lockoutUntil: Long) {
        context.dataStore.edit {
            it[Keys.LOCK_FAILED_ATTEMPTS] = failedAttempts
            it[Keys.LOCK_LOCKOUT_UNTIL] = lockoutUntil
        }
    }

    // ── Settings backup ──────────────────────────────────────────────────────
    // Only portable UI/terminal preferences are backed up. Deliberately excluded:
    // lock_mode and keystore_encryption (security gates tied to this device's
    // capabilities / actual Keystore crypto state — restoring blindly could lock
    // the user out or misrepresent whether data is encrypted), and the one-time
    // acknowledgement flags (root warning, security reminder, privacy consent),
    // which should re-appear on a fresh install rather than be auto-dismissed.

    /**
     * Complete snapshot of the backup-eligible preferences as a JSON object.
     * Every key is always written using the same default the Flow reads fall back
     * to, so a preference the user never touched (null in DataStore) still lands in
     * the backup. Otherwise restoring would be non-deterministic — it could only
     * ever reset the settings the user had already changed. Keep these defaults in
     * sync with the corresponding Flow getters above.
     *
     * **A new preference belongs here unless it is one of these three kinds**, and three of them
     * were quietly missed for releases at a time before an audit found them. Saying what is left
     * out, and why, is what makes the next audit a matter of reading rather than of guessing:
     *
     * - **the app lock** — [Keys.BIOMETRIC_LOCK], [Keys.LOCK_MODE], the `LOCK_SECRET_*` triple,
     *   [Keys.LOCK_FAILED_ATTEMPTS], [Keys.LOCK_LOCKOUT_UNTIL]. The backup is a plain file the
     *   person moves about: a PIN's hash and salt have no business in it, and restoring a lock —
     *   or a lockout — onto a device whose owner cannot answer it would lock them out of their own
     *   hosts. The lock is set up again where it is wanted. [Keys.LOCK_TIMEOUT_SECONDS] does
     *   travel, since on its own it unlocks nothing;
     * - **what is bound to this device** — [Keys.KEYSTORE_ENCRYPTION], because the Keystore key it
     *   names cannot leave the phone it was made on, so the flag would arrive pointing at nothing;
     * - **answers the person has given once** — [Keys.ROOT_WARNING_ACKNOWLEDGED],
     *   [Keys.SECURITY_REMINDER_DISMISSED], [Keys.PRIVACY_POLICY_ACCEPTED]. A warning dismissed on
     *   one phone was not read on the next one, and a privacy policy accepted is an act, not a
     *   setting.
     */
    suspend fun exportSettingsJson(): JSONObject {
        val p = context.dataStore.data.first()
        return JSONObject().apply {
            put("confirm_exit",           p[Keys.CONFIRM_EXIT] ?: false)
            put("lock_timeout_seconds",   p[Keys.LOCK_TIMEOUT_SECONDS] ?: 60)
            put("invert_terminal_scroll", p[Keys.INVERT_TERMINAL_SCROLL] ?: false)
            put("night_mode",             p[Keys.NIGHT_MODE] ?: AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
            put("allow_screenshots",      p[Keys.ALLOW_SCREENSHOTS] ?: false)
            put("scrollback_lines",       p[Keys.SCROLLBACK_LINES] ?: 2000)
            put("mosh_session_minutes",   p[Keys.MOSH_SESSION_MINUTES] ?: MoshPatience.DEFAULT_MINUTES)
            put("terminal_font_size",     p[Keys.TERMINAL_FONT_SIZE] ?: DEFAULT_TERMINAL_FONT_SIZE)
            put("keep_screen_on",         p[Keys.KEEP_SCREEN_ON] ?: false)
            put("terminal_bar_auto_hide", p[Keys.TERMINAL_BAR_AUTO_HIDE] ?: true)
            put("terminal_hide_status_bar", p[Keys.TERMINAL_HIDE_STATUS_BAR] ?: false)
            put("sftp_sort_dirs_first",   p[Keys.SFTP_SORT_DIRS_FIRST] ?: true)
            put("terminal_color_scheme",  p[Keys.TERMINAL_COLOR_SCHEME] ?: TERMINAL_SCHEME_DARK)
            put("history_suggestions",    p[Keys.HISTORY_SUGGESTIONS] ?: true)
            put("tap_is_click",           p[Keys.TAP_IS_CLICK] ?: false)
            put("suggestions_bar_sticky", p[Keys.SUGGESTIONS_BAR_STICKY] ?: false)
            put("extra_keys_bar_pinned",  p[Keys.EXTRA_KEYS_BAR_PINNED] ?: false)
            put("double_tap_action",      p[Keys.DOUBLE_TAP_ACTION] ?: DOUBLE_TAP_NONE)
            put("host_sort_mode",         p[Keys.HOST_SORT_MODE] ?: HOST_SORT_ALPHA)
            put("extra_bar_selected",     p[Keys.EXTRA_BAR_SELECTED] ?: ExtraBarPresets.STANDARD)
            put("extra_bar_custom",       org.json.JSONArray(ExtraBarJson.encodeAll(
                ExtraBarJson.decodeAll(p[Keys.EXTRA_BAR_CUSTOM]))))
        }
    }

    /** Applies a settings object produced by [exportSettingsJson]. Missing keys are
     *  left untouched; bounded values are clamped to guard hand-edited backups. */
    suspend fun importSettingsJson(obj: JSONObject) {
        context.dataStore.edit { p ->
            if (obj.has("confirm_exit"))           p[Keys.CONFIRM_EXIT] = obj.getBoolean("confirm_exit")
            if (obj.has("lock_timeout_seconds"))   p[Keys.LOCK_TIMEOUT_SECONDS] = obj.getInt("lock_timeout_seconds").coerceAtLeast(0)
            if (obj.has("invert_terminal_scroll")) p[Keys.INVERT_TERMINAL_SCROLL] = obj.getBoolean("invert_terminal_scroll")
            if (obj.has("night_mode"))             p[Keys.NIGHT_MODE] = obj.getInt("night_mode")
            if (obj.has("allow_screenshots"))      p[Keys.ALLOW_SCREENSHOTS] = obj.getBoolean("allow_screenshots")
            if (obj.has("scrollback_lines"))       p[Keys.SCROLLBACK_LINES] = saneScrollback(obj.getInt("scrollback_lines"))
            if (obj.has("mosh_session_minutes"))   p[Keys.MOSH_SESSION_MINUTES] = MoshPatience.serverMinutes(obj.getInt("mosh_session_minutes"))
            if (obj.has("terminal_font_size"))     p[Keys.TERMINAL_FONT_SIZE] = obj.getInt("terminal_font_size").coerceIn(MIN_TERMINAL_FONT_SIZE, MAX_TERMINAL_FONT_SIZE)
            if (obj.has("keep_screen_on"))         p[Keys.KEEP_SCREEN_ON] = obj.getBoolean("keep_screen_on")
            if (obj.has("terminal_bar_auto_hide")) p[Keys.TERMINAL_BAR_AUTO_HIDE] = obj.getBoolean("terminal_bar_auto_hide")
            if (obj.has("terminal_hide_status_bar")) p[Keys.TERMINAL_HIDE_STATUS_BAR] = obj.getBoolean("terminal_hide_status_bar")
            if (obj.has("sftp_sort_dirs_first"))   p[Keys.SFTP_SORT_DIRS_FIRST] = obj.getBoolean("sftp_sort_dirs_first")
            if (obj.has("terminal_color_scheme"))  p[Keys.TERMINAL_COLOR_SCHEME] = obj.getInt("terminal_color_scheme").coerceIn(TERMINAL_SCHEME_DARK, TERMINAL_SCHEME_FOLLOW_APP)
            if (obj.has("history_suggestions"))    p[Keys.HISTORY_SUGGESTIONS] = obj.getBoolean("history_suggestions")
            if (obj.has("tap_is_click"))           p[Keys.TAP_IS_CLICK] = obj.getBoolean("tap_is_click")
            if (obj.has("suggestions_bar_sticky")) p[Keys.SUGGESTIONS_BAR_STICKY] = obj.getBoolean("suggestions_bar_sticky")
            if (obj.has("extra_keys_bar_pinned"))  p[Keys.EXTRA_KEYS_BAR_PINNED] = obj.getBoolean("extra_keys_bar_pinned")
            if (obj.has("double_tap_action"))      p[Keys.DOUBLE_TAP_ACTION] = obj.getInt("double_tap_action").coerceIn(DOUBLE_TAP_NONE, DOUBLE_TAP_TAB_TWICE)
            // Custom bars replace the local set (they carry their own ids); a selected id that
            // resolves to nothing falls back to the standard preset at read time.
            val customBars = obj.optJSONArray("extra_bar_custom")?.toString()
            if (customBars != null) p[Keys.EXTRA_BAR_CUSTOM] = ExtraBarJson.encodeAll(ExtraBarJson.decodeAll(customBars))
            if (obj.has("host_sort_mode"))         p[Keys.HOST_SORT_MODE] = obj.getInt("host_sort_mode").coerceIn(HOST_SORT_ALPHA, HOST_SORT_MANUAL)
            if (obj.has("extra_bar_selected"))     p[Keys.EXTRA_BAR_SELECTED] = obj.getString("extra_bar_selected")
        }
    }
}
