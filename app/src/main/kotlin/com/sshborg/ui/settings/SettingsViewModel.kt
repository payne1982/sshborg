package com.sshborg.ui.settings

import android.app.Application
import android.net.Uri
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.AndroidViewModel
import com.sshborg.R
import androidx.lifecycle.viewModelScope
import com.sshborg.SshBorgApp
import com.sshborg.data.AppPreferences
import com.sshborg.data.MoshPatience
import com.sshborg.data.ExtraBar
import com.sshborg.data.ExtraBarPresets
import com.sshborg.data.KeystoreManager
import com.sshborg.data.db.HostEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

class SettingsViewModel(app: Application) : AndroidViewModel(app) {

    private val sshBorgApp   = app as SshBorgApp
    private val prefs        = sshBorgApp.appPreferences
    private val appLock      = sshBorgApp.appLockManager
    private val keyDao       = sshBorgApp.db.sshKeyDao()
    private val hostDao      = sshBorgApp.db.hostDao()
    private val groupDao     = sshBorgApp.db.groupDao()

    val lockMode: StateFlow<Int> =
        prefs.lockMode.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000),
            com.sshborg.data.AppPreferences.LOCK_NONE,
        )

    val keystoreEncryption: StateFlow<Boolean> =
        prefs.keystoreEncryption.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val confirmExit: StateFlow<Boolean> =
        prefs.confirmExit.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val invertTerminalScroll: StateFlow<Boolean> =
        prefs.invertTerminalScroll.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val sftpSortDirsFirst: StateFlow<Boolean> =
        prefs.sftpSortDirsFirst.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val nightMode: StateFlow<Int> =
        prefs.nightMode.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)

    val allowScreenshots: StateFlow<Boolean> =
        prefs.allowScreenshots.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val scrollbackLines: StateFlow<Int> =
        prefs.scrollbackLines.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 2000)

    val moshSessionMinutes: StateFlow<Int> =
        prefs.moshSessionMinutes.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), MoshPatience.DEFAULT_MINUTES)

    val terminalFontSize: StateFlow<Int> =
        prefs.terminalFontSize.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000),
            com.sshborg.data.AppPreferences.DEFAULT_TERMINAL_FONT_SIZE,
        )

    val keepScreenOn: StateFlow<Boolean> =
        prefs.keepScreenOn.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val terminalBarAutoHide: StateFlow<Boolean> =
        prefs.terminalBarAutoHide.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val terminalHideStatusBar: StateFlow<Boolean> =
        prefs.terminalHideStatusBar.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val terminalColorScheme: StateFlow<Int> =
        prefs.terminalColorScheme.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000),
            com.sshborg.data.AppPreferences.TERMINAL_SCHEME_DARK,
        )

    val doubleTapAction: StateFlow<Int> =
        prefs.doubleTapAction.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000),
            com.sshborg.data.AppPreferences.DOUBLE_TAP_NONE,
        )

    val historySuggestions: StateFlow<Boolean> =
        prefs.historySuggestions.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val tapIsClick: StateFlow<Boolean> =
        prefs.tapIsClick.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    fun setTapIsClick(on: Boolean) = viewModelScope.launch { prefs.setTapIsClick(on) }

    val suggestionsBarSticky: StateFlow<Boolean> =
        prefs.suggestionsBarSticky.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val extraKeysBarPinned: StateFlow<Boolean> =
        prefs.extraKeysBarPinned.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val hostSortMode: StateFlow<Int> =
        prefs.hostSortMode.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), AppPreferences.HOST_SORT_ALPHA,
        )

    fun setHostSortMode(mode: Int) {
        viewModelScope.launch { prefs.setHostSortMode(mode) }
    }

    /** The extra-key bar in use, for the Settings row label. */
    val extraBar: StateFlow<ExtraBar> =
        prefs.extraBar.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ExtraBarPresets.all.first())

    val lockTimeoutSeconds: StateFlow<Int> =
        prefs.lockTimeoutSeconds.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 60)

    private val _isMigrating = MutableStateFlow(false)
    val isMigrating: StateFlow<Boolean> = _isMigrating

    /**
     * True while a new PIN/passphrase is being hashed.
     *
     * The dialog that collects it closes before this starts — deliberately, since the secret is
     * already in hand — so there is no dialog left to say that anything is happening, and on a
     * slow device the wait is seconds. The screen shows it where it shows the encryption
     * migration, which is the same kind of promise.
     */
    private val _savingLockSecret = MutableStateFlow(false)
    val savingLockSecret: StateFlow<Boolean> = _savingLockSecret

    private val _error = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val error: SharedFlow<String> = _error

    private val _message = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val message: SharedFlow<String> = _message

    /** The BCP-47 tag of the currently forced locale, or "" for system default. */
    val currentLocaleTag: String
        get() {
            val locales = AppCompatDelegate.getApplicationLocales()
            return if (locales.isEmpty) "" else locales[0]?.toLanguageTag() ?: ""
        }

    fun setLocale(tag: String) {
        val localeList = if (tag.isEmpty()) LocaleListCompat.getEmptyLocaleList()
                         else LocaleListCompat.forLanguageTags(tag)
        AppCompatDelegate.setApplicationLocales(localeList)
    }

    fun setLockMode(mode: Int) {
        viewModelScope.launch {
            // Leaving the in-app lock discards its stored secret.
            if (mode != com.sshborg.data.AppPreferences.LOCK_SECRET) appLock.clear()
            prefs.setLockMode(mode)
        }
    }

    /** Confirms the current PIN/passphrase (no throttling) before allowing a change. */
    suspend fun checkAppLockSecret(input: CharArray): Boolean = appLock.checkSecret(input)

    /** Stores a new PIN/passphrase and switches to the in-app lock mode. */
    fun setAppLockSecret(kind: com.sshborg.data.AppLockManager.Kind, secret: CharArray) {
        viewModelScope.launch {
            _savingLockSecret.value = true
            try {
                appLock.setSecret(kind, secret)
                secret.fill(' ')
                prefs.setLockMode(com.sshborg.data.AppPreferences.LOCK_SECRET)
            } finally {
                _savingLockSecret.value = false
            }
        }
    }

    fun setConfirmExit(enabled: Boolean) {
        viewModelScope.launch { prefs.setConfirmExit(enabled) }
    }

    fun setInvertTerminalScroll(enabled: Boolean) {
        viewModelScope.launch { prefs.setInvertTerminalScroll(enabled) }
    }

    fun setSftpSortDirsFirst(enabled: Boolean) {
        viewModelScope.launch { prefs.setSftpSortDirsFirst(enabled) }
    }

    fun setLockTimeoutSeconds(seconds: Int) {
        viewModelScope.launch { prefs.setLockTimeoutSeconds(seconds) }
    }

    fun setNightMode(mode: Int) {
        viewModelScope.launch { prefs.setNightMode(mode) }
    }

    fun setAllowScreenshots(enabled: Boolean) {
        viewModelScope.launch { prefs.setAllowScreenshots(enabled) }
    }

    fun setScrollbackLines(lines: Int) {
        viewModelScope.launch { prefs.setScrollbackLines(lines) }
    }

    fun setMoshSessionMinutes(minutes: Int) {
        viewModelScope.launch { prefs.setMoshSessionMinutes(minutes) }
    }

    fun setTerminalFontSize(sp: Int) {
        viewModelScope.launch { prefs.setTerminalFontSize(sp) }
    }

    fun setKeepScreenOn(enabled: Boolean) {
        viewModelScope.launch { prefs.setKeepScreenOn(enabled) }
    }

    fun setTerminalBarAutoHide(enabled: Boolean) {
        viewModelScope.launch { prefs.setTerminalBarAutoHide(enabled) }
    }

    fun setTerminalHideStatusBar(enabled: Boolean) {
        viewModelScope.launch { prefs.setTerminalHideStatusBar(enabled) }
    }

    fun setDoubleTapAction(action: Int) {
        viewModelScope.launch { prefs.setDoubleTapAction(action) }
    }

    fun setTerminalColorScheme(scheme: Int) {
        viewModelScope.launch { prefs.setTerminalColorScheme(scheme) }
    }

    fun setHistorySuggestions(enabled: Boolean) {
        viewModelScope.launch { prefs.setHistorySuggestions(enabled) }
    }

    fun setSuggestionsBarSticky(enabled: Boolean) {
        viewModelScope.launch { prefs.setSuggestionsBarSticky(enabled) }
    }

    fun setExtraKeysBarPinned(enabled: Boolean) {
        viewModelScope.launch { prefs.setExtraKeysBarPinned(enabled) }
    }

    /** Encrypts all existing plain-text SSH keys and host passwords with Android Keystore. */
    fun enableKeystoreEncryption() {
        _isMigrating.value = true
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                keyDao.getAllOnce().forEach { key ->
                    if (key.encryptedBlob == null && key.privateKeyPem.isNotBlank()) {
                        val blob = KeystoreManager.encrypt(key.privateKeyPem)
                        keyDao.upsert(key.copy(privateKeyPem = "", encryptedBlob = blob))
                    }
                }
                hostDao.getAllOnce().forEach { host ->
                    if (host.encryptedPassword == null && !host.password.isNullOrEmpty()) {
                        val blob = KeystoreManager.encrypt(host.password)
                        hostDao.upsert(host.copy(password = null, encryptedPassword = blob))
                    }
                }
                prefs.setKeystoreEncryption(true)
            }.onFailure { _error.tryEmit(it.message ?: getApplication<Application>().getString(R.string.error_encryption_failed)) }
            _isMigrating.value = false
        }
    }

    fun exportHosts(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                val hosts = hostDao.getAllOnce()
                val groups = groupDao.getAllOnce()
                val groupNameById = groups.associate { it.id to it.name }
                // Export the key by name, not by local row id: the id is meaningless on
                // another install, but a same-named key can be matched on import.
                val keyLabelById = keyDao.getAllOnce().associate { it.id to it.label }
                val groupsArr = JSONArray()
                groups.forEach { g ->
                    groupsArr.put(JSONObject().apply {
                        put("name", g.name)
                        put("color", g.color)
                        g.position?.let { put("position", it) }
                    })
                }
                val arr = JSONArray()
                hosts.forEach { h ->
                    arr.put(JSONObject().apply {
                        put("label", h.label)
                        put("hostname", h.hostname)
                        put("port", h.port)
                        put("username", h.username)
                        put("agentForwarding", h.agentForwarding)
                        put("jumpMode", h.jumpMode)
                        put("sftpStartMode", h.sftpStartMode)
                        put("sftpShowHidden", h.sftpShowHidden)
                        put("allowLegacyCiphers", h.allowLegacyCiphers)
                        // Backup version 8. Written for every host rather than only when on, so
                        // that restoring over a host which has it on turns it off again: the
                        // backup is what the hosts were, not a set of things to add.
                        put("mosh", h.mosh)
                        // Backup version 9. Only when they say something: a host left on the
                        // defaults carries nothing, and a backup from 8 or earlier reads as the
                        // defaults, which is what those hosts had.
                        if (h.moshFamily != "auto") put("moshFamily", h.moshFamily)
                        h.moshPorts?.let { put("moshPorts", it) }
                        h.moshCommand?.let { put("moshCommand", it) }
                        // Backup version 11. Only when it is on: a host that cannot write to the
                        // clipboard carries nothing, and a backup from 10 or earlier reads as off
                        // — which is what every host in it had, the setting not existing yet.
                        if (h.clipboardWrite) put("clipboardWrite", true)
                        h.jumpHosts?.let { put("jumpHosts", it) }
                        h.jumpHostIdList?.let { put("jumpHostIdList", it) }
                        h.portForwardings?.let { put("portForwardings", it) }
                        h.sftpStartDir?.let { put("sftpStartDir", it) }
                        h.keyId?.let { id -> keyLabelById[id]?.let { put("keyLabel", it) } }
                        h.groupId?.let { gid -> groupNameById[gid]?.let { put("group", it) } }
                        h.color?.let { put("color", it) }
                        // Host list order (#16): without these a restore loses the manual
                        // arrangement and both usage-based orders start from scratch.
                        h.position?.let { put("position", it) }
                        h.lastConnected?.let { put("lastConnected", it) }
                        if (h.connectCount > 0) put("connectCount", h.connectCount)
                    })
                }
                val json = JSONObject().apply {
                    put("version", 11)
                    put("exported_at", java.time.Instant.now().toString())
                    put("groups", groupsArr)
                    put("hosts", arr)
                    put("settings", prefs.exportSettingsJson())
                }.toString(2)
                getApplication<Application>().contentResolver.openOutputStream(uri)?.use {
                    it.write(json.toByteArray(Charsets.UTF_8))
                }
                _message.tryEmit(getApplication<Application>().getString(R.string.backup_export_success, hosts.size))
            }.onFailure {
                _error.tryEmit(it.message ?: getApplication<Application>().getString(R.string.error_unknown))
            }
        }
    }

    fun importHosts(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                val jsonText = getApplication<Application>().contentResolver
                    .openInputStream(uri)?.use { it.readBytes().toString(Charsets.UTF_8) }
                    ?: throw IllegalStateException(getApplication<Application>().getString(R.string.error_unknown))
                val root = JSONObject(jsonText)

                // Groups (backup version >= 2): upsert by name, keeping existing IDs.
                val groupIdByName = mutableMapOf<String, Long>()
                root.optJSONArray("groups")?.let { groupsArr ->
                    for (i in 0 until groupsArr.length()) {
                        val g = groupsArr.getJSONObject(i)
                        val name = g.getString("name")
                        val color = g.optInt("color", com.sshborg.data.db.GroupEntity.SWATCHES[0])
                        val position = if (g.has("position")) g.getInt("position") else null
                        val existing = groupDao.getByName(name)
                        groupIdByName[name] =
                            if (existing != null) {
                                groupDao.upsert(existing.copy(color = color, position = existing.position ?: position)); existing.id
                            } else {
                                groupDao.upsert(com.sshborg.data.db.GroupEntity(name = name, color = color, position = position))
                            }
                    }
                }
                suspend fun resolveGroupId(name: String?): Long? {
                    if (name.isNullOrEmpty()) return null
                    groupIdByName[name]?.let { return it }
                    // Host references a group missing from the backup: recreate it.
                    val existing = groupDao.getByName(name)
                    val id = existing?.id ?: groupDao.upsert(
                        com.sshborg.data.db.GroupEntity(name = name, color = com.sshborg.data.db.GroupEntity.SWATCHES[0])
                    )
                    groupIdByName[name] = id
                    return id
                }

                // Match the exported key name to a local key: an id from another install is
                // meaningless, but a key created with the same name here can be re-linked.
                // A missing/unknown name resolves to null, so the host simply stays keyless.
                val keyIdByLabel = keyDao.getAllOnce().associateBy({ it.label }, { it.id })

                val arr = root.getJSONArray("hosts")
                val toImport = (0 until arr.length()).map { i ->
                    val o = arr.getJSONObject(i)
                    HostEntity(
                        id = 0,
                        label = o.getString("label"),
                        hostname = o.getString("hostname"),
                        port = o.optInt("port", 22),
                        username = o.getString("username"),
                        keyId = o.optString("keyLabel").takeIf { it.isNotEmpty() }?.let { keyIdByLabel[it] },
                        password = null,
                        encryptedPassword = null,
                        knownHostsEntry = null,
                        agentForwarding = o.optBoolean("agentForwarding", false),
                        lastConnected = if (o.has("lastConnected")) o.getLong("lastConnected") else null,
                        jumpHosts = o.optString("jumpHosts").takeIf { it.isNotEmpty() },
                        jumpHostKeys = null,
                        portForwardings = o.optString("portForwardings").takeIf { it.isNotEmpty() },
                        // "simple" and not the entity's new default: a backup old enough not to
                        // carry this field was written when the text string was the only mode
                        // there was, so that is what it meant.
                        jumpMode = o.optString("jumpMode", "simple"),
                        jumpHostIdList = o.optString("jumpHostIdList").takeIf { it.isNotEmpty() },
                        sftpStartMode = o.optString("sftpStartMode", "last"),
                        sftpStartDir = o.optString("sftpStartDir").takeIf { it.isNotEmpty() },
                        sftpShowHidden = o.optBoolean("sftpShowHidden", false),
                        allowLegacyCiphers = o.optBoolean("allowLegacyCiphers", false),
                        // Absent in backups up to version 7, where no host could have it on.
                        mosh = o.optBoolean("mosh", false),
                        moshFamily = o.optString("moshFamily").takeIf { it.isNotEmpty() } ?: "auto",
                        moshPorts = o.optString("moshPorts").takeIf { it.isNotEmpty() },
                        moshCommand = o.optString("moshCommand").takeIf { it.isNotEmpty() },
                        // Absent in backups up to version 10, and off is the only safe reading of
                        // a silence: a restore must not grant a machine the clipboard.
                        clipboardWrite = o.optBoolean("clipboardWrite", false),
                        groupId = resolveGroupId(o.optString("group").takeIf { it.isNotEmpty() }),
                        color = if (o.has("color")) o.getInt("color") else null,
                        position = if (o.has("position")) o.getInt("position") else null,
                        connectCount = o.optInt("connectCount", 0),
                    )
                }
                val existingByLabel = hostDao.getAllOnce().associateBy { it.label }
                var inserted = 0; var updated = 0
                toImport.forEach { host ->
                    val existing = existingByLabel[host.label]
                    if (existing != null) {
                        // Preserve the fields the backup never carries so re-importing over
                        // an existing host doesn't wipe its credentials or saved state:
                        // the password always stays, and so does local usage data (last
                        // connection, counter, manual position) — the backup only fills in
                        // what this install has never recorded. The key link is
                        // kept too, but a host with no key adopts a same-named key resolved
                        // from the backup (existing.keyId ?: host.keyId) — never overwriting
                        // one already set, and never clearing it when the backup omits the name.
                        //
                        // Pinned host keys are kept only while the endpoint they were pinned
                        // to is unchanged, mirroring the edit screen: a stored host key is a
                        // TOFU anchor bound to a specific target, so if the import repoints
                        // the host we drop it and re-verify on next connect instead of
                        // carrying a stale pin (which would prompt forever on the main host,
                        // or hard-fail a jump host). knownHostsEntry follows hostname+port;
                        // jumpHostKeys (simple mode) follows the jumpHosts string.
                        val keepHostKey  = existing.hostname == host.hostname && existing.port == host.port
                        val keepJumpKeys = host.jumpMode == "simple" && existing.jumpHosts == host.jumpHosts
                        hostDao.upsert(host.copy(
                            id                = existing.id,
                            keyId             = existing.keyId ?: host.keyId,
                            password          = existing.password,
                            encryptedPassword = existing.encryptedPassword,
                            knownHostsEntry   = if (keepHostKey) existing.knownHostsEntry else null,
                            jumpHostKeys      = if (keepJumpKeys) existing.jumpHostKeys else null,
                            // Local usage data and manual position win when present; the
                            // backup's values fill in only what this install doesn't have.
                            lastConnected     = existing.lastConnected ?: host.lastConnected,
                            connectCount      = maxOf(existing.connectCount, host.connectCount),
                            position          = existing.position ?: host.position,
                        ))
                        updated++
                    } else { hostDao.upsert(host); inserted++ }
                }
                // App settings (backup version >= 3): applied reactively via DataStore.
                root.optJSONObject("settings")?.let { prefs.importSettingsJson(it) }

                _message.tryEmit(
                    getApplication<Application>().getString(R.string.backup_import_success, inserted, updated)
                )
            }.onFailure {
                _error.tryEmit(it.message ?: getApplication<Application>().getString(R.string.error_unknown))
            }
        }
    }

    /** Decrypts all SSH keys and host passwords back to plain-text and removes the Keystore key. */
    fun disableKeystoreEncryption() {
        _isMigrating.value = true
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                keyDao.getAllOnce().forEach { key ->
                    if (key.encryptedBlob != null) {
                        val pem = KeystoreManager.decrypt(key.encryptedBlob)
                        keyDao.upsert(key.copy(privateKeyPem = pem, encryptedBlob = null))
                    }
                }
                hostDao.getAllOnce().forEach { host ->
                    if (host.encryptedPassword != null) {
                        val pwd = KeystoreManager.decrypt(host.encryptedPassword)
                        hostDao.upsert(host.copy(password = pwd, encryptedPassword = null))
                    }
                }
                KeystoreManager.deleteKey()
                prefs.setKeystoreEncryption(false)
            }.onFailure { _error.tryEmit(it.message ?: getApplication<Application>().getString(R.string.error_decryption_failed)) }
            _isMigrating.value = false
        }
    }
}
