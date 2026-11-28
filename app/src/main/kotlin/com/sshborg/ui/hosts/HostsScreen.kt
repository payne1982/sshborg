package com.sshborg.ui.hosts

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sshborg.R
import com.sshborg.data.AppPreferences
import com.sshborg.data.LastSeen
import com.sshborg.data.lastSeen
import com.sshborg.data.db.GroupEntity
import com.sshborg.data.db.HostEntity
import com.sshborg.isTouchless
import com.sshborg.ui.common.onMenuKey
import com.sshborg.service.SessionManager
import com.sshborg.ui.common.condensedFont
import java.text.DateFormat
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HostsScreen(
    sessions: List<SessionManager.ActiveSession>,
    onNewTerminal: (hostId: Long, hostLabel: String) -> Unit,
    onResumeTerminal: (sessionId: String) -> Unit,
    onNewSftp: (hostId: Long, hostLabel: String) -> Unit,
    onResumeSftp: (sessionId: String) -> Unit,
    onAddHost: () -> Unit,
    onEditHost: (Long) -> Unit,
    onKeysClick: () -> Unit,
    onSettingsClick: () -> Unit,
    vm: HostsViewModel = viewModel(),
) {
    val hosts       by vm.hosts.collectAsState()
    val groups      by vm.groups.collectAsState()
    val sortMode    by vm.hostSortMode.collectAsState()
    val confirmExit by vm.confirmExit.collectAsState()
    // Move up/down only makes sense while the list follows the manual order; in every other
    // mode the arrows would appear to do nothing, so they are not offered.
    val manualOrder = sortMode == AppPreferences.HOST_SORT_MANUAL
    val context     = LocalContext.current

    // Double-back-to-exit
    var lastBackPress by remember { mutableLongStateOf(0L) }
    val pressBackToExit = stringResource(R.string.hosts_press_back_to_exit)
    BackHandler(enabled = confirmExit) {
        val now = System.currentTimeMillis()
        if (now - lastBackPress < 2_000L) {
            (context as Activity).finish()
        } else {
            lastBackPress = now
            Toast.makeText(context, pressBackToExit, Toast.LENGTH_SHORT).show()
        }
    }

    var hostToDelete  by remember { mutableStateOf<HostEntity?>(null) }
    var groupToEdit   by remember { mutableStateOf<GroupEntity?>(null) }
    var groupToDelete by remember { mutableStateOf<GroupEntity?>(null) }

    // Bottom sheet state for session picker
    var sessionPickerHost by remember { mutableStateOf<HostEntity?>(null) }
    var sessionPickerType by remember { mutableStateOf(SessionManager.SessionType.Shell) }

    // Touchless devices can't long-press a group header: show a focusable ⋮ instead.
    val isTouchless = remember { isTouchless(context) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.hosts_title)) },
                actions = {
                    IconButton(onClick = onKeysClick) {
                        Icon(Icons.Default.Key, contentDescription = stringResource(R.string.hosts_manage_keys_cd))
                    }
                    IconButton(onClick = onSettingsClick) {
                        Icon(Icons.Default.Settings, contentDescription = stringResource(R.string.hosts_settings_cd))
                    }
                    IconButton(onClick = {
                        // Reading the guide is a trip out of the app like choosing a file, not a
                        // reason to ask for the PIN again on the way back. It sits next to the
                        // other two icons, so it is also the easiest one to hit by mistake.
                        (context.applicationContext as com.sshborg.SshBorgApp).allowPickerTrip()
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://sshborg.com")))
                    }) {
                        Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = stringResource(R.string.hosts_help_cd))
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddHost) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.hosts_add_host_cd))
            }
        },
    ) { padding ->
        // Host rows for one section; groupColor tints the leading icon (null = default).
        fun LazyListScope.hostItems(list: List<HostEntity>, groupColor: Color?) {
            itemsIndexed(list, key = { _, host -> host.id }) { index, host ->
                val shellSessions = sessions.filter {
                    it.hostId == host.id && it.type == SessionManager.SessionType.Shell
                }
                val sftpSessions = sessions.filter {
                    it.hostId == host.id && it.type == SessionManager.SessionType.Sftp
                }
                HostItem(
                    host          = host,
                    groupColor    = groupColor,
                    shellCount    = shellSessions.size,
                    sftpCount     = sftpSessions.size,
                    onClick       = {
                        when (shellSessions.size) {
                            0    -> onNewTerminal(host.id, host.label)
                            1    -> onResumeTerminal(shellSessions[0].id)
                            else -> { sessionPickerHost = host; sessionPickerType = SessionManager.SessionType.Shell }
                        }
                    },
                    onSftp        = {
                        when (sftpSessions.size) {
                            0    -> onNewSftp(host.id, host.label)
                            1    -> onResumeSftp(sftpSessions[0].id)
                            else -> { sessionPickerHost = host; sessionPickerType = SessionManager.SessionType.Sftp }
                        }
                    },
                    onEdit        = { onEditHost(host.id) },
                    onClone       = { vm.cloneHost(host) { newId -> onEditHost(newId) } },
                    onDelete      = { hostToDelete = host },
                    onNewTerminal = { onNewTerminal(host.id, host.label) },
                    onNewSftp     = { onNewSftp(host.id, host.label) },
                    showMove      = manualOrder,
                    canMoveUp     = index > 0,
                    canMoveDown   = index < list.lastIndex,
                    onMove        = { delta -> vm.moveHost(host, delta) },
                )
            }
        }

        if (hosts.isEmpty() && groups.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.hosts_empty), style = MaterialTheme.typography.bodyLarge)
            }
        } else {
            // Ungrouped hosts first (no header — with zero groups the list looks
            // exactly as it always did), then one collapsible section per group.
            // Hosts pointing at a missing group (e.g. odd imports) fall back to ungrouped.
            val groupIds = groups.map { it.id }.toSet()
            val ungrouped = hosts.filter { it.groupId == null || it.groupId !in groupIds }
            val hostsByGroup = hosts.filter { it.groupId != null && it.groupId in groupIds }
                .groupBy { it.groupId!! }

            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                // Extra bottom space so the last host row can scroll clear of the
                // floating "+" button (FAB ~56dp + 16dp margins), which otherwise
                // covers it when the list fills the screen.
                contentPadding = PaddingValues(bottom = 88.dp),
            ) {
                hostItems(ungrouped, groupColor = null)
                groups.forEachIndexed { index, group ->
                    item(key = "g-${group.id}") {
                        GroupHeader(
                            group    = group,
                            count    = hostsByGroup[group.id].orEmpty().size,
                            onToggle = { vm.toggleGroupCollapsed(group) },
                            onEdit   = { groupToEdit = group },
                            onDelete = { groupToDelete = group },
                            showOverflow = isTouchless,
                            showMove     = manualOrder,
                            canMoveUp    = index > 0,
                            canMoveDown  = index < groups.lastIndex,
                            onMove       = { delta -> vm.moveGroup(group, delta) },
                        )
                    }
                    if (!group.collapsed) {
                        hostItems(hostsByGroup[group.id].orEmpty(), groupColor = Color(group.color))
                    }
                }
            }
        }
    }

    // Delete confirmation
    hostToDelete?.let { host ->
        AlertDialog(
            onDismissRequest = { hostToDelete = null },
            title = { Text(stringResource(R.string.hosts_delete_title)) },
            text  = { Text(stringResource(R.string.hosts_delete_message, host.label)) },
            confirmButton = {
                OutlinedButton(
                    onClick = { vm.deleteHost(host); hostToDelete = null },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.error)),
                ) { Text(stringResource(R.string.action_delete)) }
            },
            dismissButton = {
                TextButton(onClick = { hostToDelete = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }

    // Group edit (rename / recolor)
    groupToEdit?.let { group ->
        GroupDialog(
            title        = stringResource(R.string.group_dialog_title_edit),
            initialName  = group.name,
            initialColor = group.color,
            onConfirm    = { name, color ->
                vm.saveGroup(group.copy(name = name, color = color))
                groupToEdit = null
            },
            onDismiss    = { groupToEdit = null },
        )
    }

    // Group delete confirmation (hosts are kept, they just become ungrouped)
    groupToDelete?.let { group ->
        AlertDialog(
            onDismissRequest = { groupToDelete = null },
            title = { Text(stringResource(R.string.group_delete_title)) },
            text  = { Text(stringResource(R.string.group_delete_message, group.name)) },
            confirmButton = {
                OutlinedButton(
                    onClick = { vm.deleteGroup(group); groupToDelete = null },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.error)),
                ) { Text(stringResource(R.string.action_delete)) }
            },
            dismissButton = {
                TextButton(onClick = { groupToDelete = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }

    // Session picker bottom sheet (for hosts with multiple active sessions)
    sessionPickerHost?.let { host ->
        val activeSessions = sessions.filter {
            it.hostId == host.id && it.type == sessionPickerType
        }
        SessionPickerSheet(
            host        = host,
            type        = sessionPickerType,
            sessions    = activeSessions,
            onResume    = { id ->
                sessionPickerHost = null
                if (sessionPickerType == SessionManager.SessionType.Shell) onResumeTerminal(id)
                else onResumeSftp(id)
            },
            onNew       = {
                sessionPickerHost = null
                if (sessionPickerType == SessionManager.SessionType.Shell) onNewTerminal(host.id, host.label)
                else onNewSftp(host.id, host.label)
            },
            onDismiss   = { sessionPickerHost = null },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
private fun SessionPickerSheet(
    host: HostEntity,
    type: SessionManager.SessionType,
    sessions: List<SessionManager.ActiveSession>,
    onResume: (String) -> Unit,
    onNew: () -> Unit,
    onDismiss: () -> Unit,
) {
    val typeName = if (type == SessionManager.SessionType.Shell)
        stringResource(R.string.session_type_terminal)
    else
        stringResource(R.string.session_type_files)
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Text(
            stringResource(R.string.session_picker_title, host.label, typeName),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )
        sessions.forEachIndexed { index, session ->
            val statusText = when (session.status) {
                SessionManager.Status.Connected    -> stringResource(R.string.session_status_connected)
                SessionManager.Status.Connecting   -> stringResource(R.string.session_status_connecting)
                SessionManager.Status.Disconnected -> stringResource(R.string.session_status_disconnected)
                SessionManager.Status.Error        -> stringResource(R.string.session_status_error)
            }
            ListItem(
                modifier = Modifier.combinedClickable(onClick = { onResume(session.id) }),
                leadingContent = {
                    Icon(
                        if (type == SessionManager.SessionType.Shell) Icons.Default.Terminal else Icons.Default.Folder,
                        contentDescription = null,
                    )
                },
                headlineContent  = { Text(stringResource(R.string.session_picker_session_label, index + 1)) },
                supportingContent = { Text(statusText) },
            )
            HorizontalDivider(thickness = 0.5.dp)
        }
        ListItem(
            modifier = Modifier.combinedClickable(onClick = onNew),
            leadingContent = { Icon(Icons.Default.Add, contentDescription = null) },
            headlineContent = { Text(stringResource(R.string.session_picker_new_session, typeName)) },
        )
        Spacer(Modifier.height(16.dp))
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun GroupHeader(
    group: GroupEntity,
    count: Int,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    showOverflow: Boolean = false,
    showMove: Boolean = false,
    canMoveUp: Boolean = false,
    canMoveDown: Boolean = false,
    onMove: (Int) -> Unit = {},
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Box {
        ListItem(
            modifier = Modifier
                .onMenuKey { menuExpanded = true }   // D-pad "options" key opens the group menu
                .combinedClickable(
                    onClick     = onToggle,
                    onLongClick = { menuExpanded = true },
                ),
            leadingContent = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        if (group.collapsed) Icons.Default.ChevronRight else Icons.Default.ExpandMore,
                        contentDescription = null,
                    )
                    Box(Modifier.size(12.dp).background(Color(group.color), CircleShape))
                }
            },
            headlineContent = {
                Text(
                    "${group.name} ($count)",
                    style = MaterialTheme.typography.titleSmall,
                )
            },
            trailingContent = if (showOverflow) {
                {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = stringResource(R.string.hosts_options_cd))
                    }
                }
            } else null,
        )
        Box(Modifier.align(Alignment.TopEnd)) {
            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
                offset = DpOffset(x = (-8).dp, y = 0.dp),
            ) {
                if (showMove) {
                    MoveMenuItems(canMoveUp, canMoveDown) { delta -> menuExpanded = false; onMove(delta) }
                    HorizontalDivider()
                }
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.action_edit)) },
                    leadingIcon = { Icon(Icons.Default.Edit, null) },
                    onClick = { menuExpanded = false; onEdit() },
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.action_delete)) },
                    leadingIcon = { Icon(Icons.Default.Delete, null) },
                    onClick = { menuExpanded = false; onDelete() },
                )
            }
        }
    }
    HorizontalDivider(thickness = 0.5.dp)
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HostItem(
    host: HostEntity,
    groupColor: Color?,
    shellCount: Int,
    sftpCount: Int,
    onClick: () -> Unit,
    onSftp: () -> Unit,
    onEdit: () -> Unit,
    onClone: () -> Unit,
    onDelete: () -> Unit,
    onNewTerminal: () -> Unit,
    onNewSftp: () -> Unit,
    showMove: Boolean = false,
    canMoveUp: Boolean = false,
    canMoveDown: Boolean = false,
    onMove: (Int) -> Unit = {},
) {
    var menuExpanded by remember { mutableStateOf(false) }

    ListItem(
        modifier = Modifier
            .onMenuKey { menuExpanded = true }   // D-pad "options" key opens the host menu
            .combinedClickable(
                onClick     = onClick,
                onLongClick = { menuExpanded = true },
            ),
        headlineContent = { Text(host.label) },
        supportingContent = { HostSupportingLine(host) },
        leadingContent = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    Icons.Default.Computer,
                    contentDescription = null,
                    // Host's own color wins over the group color
                    tint = host.color?.let { Color(it) } ?: groupColor ?: LocalContentColor.current,
                )
                if (shellCount > 0 || sftpCount > 0) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                        horizontalAlignment = Alignment.Start,
                    ) {
                        if (shellCount > 0) {
                            Box(
                                modifier = Modifier
                                    .clickable { onClick() }
                                    .padding(4.dp),
                            ) {
                                SessionBadge(
                                    count = shellCount,
                                    color = MaterialTheme.colorScheme.primary,
                                    onColor = MaterialTheme.colorScheme.onPrimary,
                                )
                            }
                        }
                        if (sftpCount > 0) {
                            Box(
                                modifier = Modifier
                                    .clickable { onSftp() }
                                    .padding(4.dp),
                            ) {
                                SftpBadge(count = sftpCount)
                            }
                        }
                    }
                }
            }
        },
        trailingContent = {
            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(Icons.Default.MoreVert, contentDescription = stringResource(R.string.hosts_options_cd))
                }
                DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                    // "Connect" — resumes if 1 active, picks if >1, creates if 0
                    DropdownMenuItem(
                        text = {
                            Text(
                                if (shellCount > 0)
                                    stringResource(R.string.host_menu_resume_terminal, shellCount)
                                else
                                    stringResource(R.string.host_menu_connect)
                            )
                        },
                        leadingIcon = { Icon(Icons.Default.Terminal, null) },
                        onClick = { menuExpanded = false; onClick() },
                    )
                    if (shellCount > 0) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.host_menu_new_terminal)) },
                            leadingIcon = { Icon(Icons.Default.Add, null) },
                            onClick = { menuExpanded = false; onNewTerminal() },
                        )
                    }
                    DropdownMenuItem(
                        text = {
                            Text(
                                if (sftpCount > 0)
                                    stringResource(R.string.host_menu_resume_files, sftpCount)
                                else
                                    stringResource(R.string.host_menu_files)
                            )
                        },
                        leadingIcon = { Icon(Icons.Default.Folder, null) },
                        onClick = { menuExpanded = false; onSftp() },
                    )
                    if (sftpCount > 0) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.host_menu_new_files_session)) },
                            leadingIcon = { Icon(Icons.Default.Add, null) },
                            onClick = { menuExpanded = false; onNewSftp() },
                        )
                    }
                    HorizontalDivider()
                    if (showMove) {
                        MoveMenuItems(canMoveUp, canMoveDown) { delta -> menuExpanded = false; onMove(delta) }
                        HorizontalDivider()
                    }
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.action_edit)) },
                        leadingIcon = { Icon(Icons.Default.Edit, null) },
                        onClick = { menuExpanded = false; onEdit() },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.action_duplicate)) },
                        leadingIcon = { Icon(Icons.Default.ContentCopy, null) },
                        onClick = { menuExpanded = false; onClone() },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.action_delete)) },
                        leadingIcon = { Icon(Icons.Default.Delete, null) },
                        onClick = { menuExpanded = false; onDelete() },
                    )
                }
            }
        },
    )
    HorizontalDivider(thickness = 0.5.dp)
}

/**
 * How long ago, said in whichever unit [lastSeen] picked: a count up to six days, and the date
 * itself beyond that, because "47 days ago" is a number nobody converts back.
 *
 * It is read off the clock at composition and does not tick. That is on purpose: the list is redrawn
 * whenever a connection updates the row in the database and whenever the screen is entered, which
 * covers everything a minute of staring at the list could change.
 */
/**
 * The line under a host's name: where it is, and when it was last used.
 *
 * Both facts share one line. A second line costs height on every row in the list and, because
 * the item then becomes a three-line one, Material moves the leading icon to the top of it — so
 * the price of saying "3 days ago" was a taller list with its icons out of line. The address
 * yields first when there is not enough width, since the row's own name is in the headline above.
 *
 * The address is in the app's narrow face and not its fixed-width one. Monospace is for text
 * that is compared character by character or lines up in columns; an address is read. See
 * [condensedFont] for the measurement that decided it.
 *
 * **The two are aligned by baseline, and that is load-bearing.** They are in different fonts —
 * the address in the narrow face, the date in the body font — and two fonts centred
 * against each other sit on different baselines. `ListItem` reads the first and last baseline of
 * its supporting content, finds them apart, and lays the item out as a three-line one: 88dp
 * instead of 72dp, an empty band under every host that has ever been connected to. Measured on
 * the emulator at density 2.625: 231px against 189px.
 */
@Composable
internal fun HostSupportingLine(host: HostEntity) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            "${host.username}@${host.hostname}:${host.port}",
            fontFamily = condensedFont,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false).alignByBaseline(),
        )
        // Only a host that has been connected has anything to say, and one that never has says
        // nothing rather than saying "never".
        host.lastConnected?.let { at ->
            val phrase = lastSeenPhrase(at)
            val spoken = stringResource(R.string.host_last_connected, phrase)
            Text(
                "  ·  $phrase",
                style = MaterialTheme.typography.bodySmall,
                color = LocalContentColor.current.copy(alpha = 0.7f),
                maxLines = 1,
                // What is read out is the whole sentence: on the screen the address beside it
                // supplies the context that a bare "3 days ago" is missing.
                modifier = Modifier.alignByBaseline().semantics { contentDescription = spoken },
            )
        }
    }
}

@Composable
private fun lastSeenPhrase(millis: Long): String =
    when (val seen = lastSeen(millis)) {
        LastSeen.JustNow    -> stringResource(R.string.host_last_just_now)
        LastSeen.Yesterday  -> stringResource(R.string.host_last_yesterday)
        is LastSeen.Minutes -> pluralStringResource(R.plurals.host_last_minutes, seen.count, seen.count)
        is LastSeen.Hours   -> pluralStringResource(R.plurals.host_last_hours, seen.count, seen.count)
        is LastSeen.Days    -> pluralStringResource(R.plurals.host_last_days, seen.count, seen.count)
        // The app's own language, not the system's: the configuration carries the per-app locale,
        // which is the same place the SFTP listing takes its date format from.
        LastSeen.Earlier    -> DateFormat
            .getDateInstance(DateFormat.MEDIUM, LocalConfiguration.current.locales[0])
            .format(Date(millis))
    }

/**
 * "Move up" / "Move down" for the manual list order (#16). Greyed out at the ends of the
 * section rather than hidden, so the row's own boundary is visible instead of the menu
 * changing shape as you travel through the list.
 */
@Composable
private fun MoveMenuItems(canMoveUp: Boolean, canMoveDown: Boolean, onMove: (Int) -> Unit) {
    DropdownMenuItem(
        text = { Text(stringResource(R.string.hosts_move_up)) },
        leadingIcon = { Icon(Icons.Default.KeyboardArrowUp, null) },
        enabled = canMoveUp,
        onClick = { onMove(-1) },
    )
    DropdownMenuItem(
        text = { Text(stringResource(R.string.hosts_move_down)) },
        leadingIcon = { Icon(Icons.Default.KeyboardArrowDown, null) },
        enabled = canMoveDown,
        onClick = { onMove(1) },
    )
}


@Composable
private fun SessionBadge(count: Int, color: Color, onColor: Color) {
    Box(
        modifier = Modifier
            .size(16.dp)
            .background(color, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "$count",
            color = onColor,
            fontSize = 9.sp,
            lineHeight = 9.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun SftpBadge(count: Int) {
    val textColor = if (isSystemInDarkTheme()) Color.Black else Color.White
    Box(contentAlignment = Alignment.Center) {
        Image(
            painter = rememberVectorPainter(Icons.Default.Folder),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            colorFilter = ColorFilter.tint(Color(0xFFF9A825)),
            modifier = Modifier.size(width = 18.dp, height = 22.dp),
        )
        Text(
            text = "$count",
            color = textColor,
            fontSize = 9.sp,
            lineHeight = 9.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 3.dp),
        )
    }
}
