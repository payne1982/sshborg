package com.sshborg.ui.sftp

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.core.content.ContextCompat
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.InsertDriveFile
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.pullToRefresh
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.*
import androidx.compose.foundation.Canvas
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import kotlinx.coroutines.launch
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.platform.LocalContext
import com.sshborg.R
import com.sshborg.isTouchless
import com.sshborg.ui.common.onMenuKey
import com.sshborg.ui.editor.EditorLoading
import com.sshborg.ui.editor.EditorScreen
import com.sshborg.ui.editor.EditorState
import com.sshborg.ui.editor.HexBuffer
import com.sshborg.ui.editor.HexEditorScreen
import com.sshborg.ui.editor.EditorUnsupportedDialog
import com.sshborg.data.ssh.SftpEntry
import com.sshborg.service.BackgroundTransfer
import com.sshborg.ui.common.ProblemContent
import com.sshborg.ui.common.ServerBanner
import com.sshborg.ui.common.ErrorReport
import com.sshborg.ui.common.ErrorReportDialog
import com.sshborg.ui.common.ForwardNotice
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun SftpScreen(
    sessionId: String,
    onBack: () -> Unit,
    vm: SftpViewModel = viewModel(),
) {
    val context = LocalContext.current
    // Touchless devices (TVs, D-pad) can't long-press a row, so its context menu
    // is surfaced as a focusable overflow ("⋮") button instead.
    val isTouchless = remember { isTouchless(context) }
    val state by vm.state.collectAsState()
    val showHidden by vm.showHidden.collectAsState()
    val sortDirsFirst by vm.sortDirsFirst.collectAsState()
    val backgroundTransfers by vm.backgroundTransfers.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var selectionMode by remember { mutableStateOf(false) }
    var selectedEntries by remember { mutableStateOf(setOf<SftpEntry>()) }
    /** Whether the path bar is a field right now. See [SftpPathBar]. */
    var editingPath by remember { mutableStateOf(false) }
    val hostLabel by vm.hostLabel.collectAsState()

    LaunchedEffect(sessionId) {
        vm.attach(sessionId)
        if (vm.state.value == SftpViewModel.State.Connecting) {
            vm.connect()
        }
    }

    // Android 9 and below have no Downloads collection: a download is a filesystem write into the
    // public folder, and that needs the user's permission. Asked for on the way in rather than at
    // the moment of a download, so the question does not land on top of a conflict dialog — and
    // asked for only where it means anything, since from Android 10 the media store wants nothing.
    val askForStorage = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* a refusal is reported by the download that fails, not by a second dialog */ }
    LaunchedEffect(Unit) {
        if (DownloadStore.needsStoragePermission &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) !=
                PackageManager.PERMISSION_GRANTED
        ) {
            askForStorage.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        }
    }

    // The session closed under the browser: "Disconnect all" in the notification. Nothing failed
    // and there is nothing left to show, so the screen leaves — the same way out as the toolbar's
    // own disconnect, and without calling it: the session is already gone. See
    // [SessionManager.closedFromOutside].
    LaunchedEffect(Unit) {
        vm.navBack.collect { onBack() }
    }

    // Short notices shown as a snackbar without leaving the listing. Errors don't come this way:
    // they go to the report dialog below, which stays until closed and can be copied.
    val unknownError = stringResource(R.string.error_unknown)
    LaunchedEffect(Unit) {
        vm.opError.collect { message ->
            val display = message.takeIf { it.isNotBlank() } ?: unknownError
            snackbarHostState.showSnackbar(display, duration = SnackbarDuration.Short)
        }
    }

    val currentPath = (state as? SftpViewModel.State.Listing)?.path ?: ""

    // Clear selection when navigating to a different directory
    LaunchedEffect(currentPath) {
        editingPath = false
        if (selectionMode) {
            selectionMode = false
            selectedEntries = emptySet()
        }
    }

    val listPositions = remember { ListPositions() }

    // While a file is open the editor takes the whole screen: it brings its own top bar and its
    // own back handling, and nothing underneath should be reachable. Files that cannot be edited
    // (too big, not text) and failed reads stay as dialogs over the listing instead.
    val editor by vm.editor.collectAsState()
    when (val e = editor) {
        is EditorState.Loading -> { EditorLoading(e, onCancel = vm::closeEditor); return }
        is EditorState.Hex -> {
            // The buffer is remembered against the file, so the edits survive a recomposition
            // but a different file starts clean.
            val bytes = vm.hexBytes()
            if (bytes != null) {
                val buffer = remember(e.path, bytes) { HexBuffer(bytes) }
                LaunchedEffect(e.savedAt) { if (e.savedAt > 0L) buffer.markSaved() }
                HexEditorScreen(
                    state = e,
                    buffer = buffer,
                    onSave = vm::saveHex,
                    onClose = vm::closeEditor,
                    onDismissProblem = vm::dismissEditorProblem,
                )
            }
            return
        }
        is EditorState.Ready -> {
            val charsets by vm.editorCharsets.collectAsState()
            EditorScreen(
                state = e,
                onSave = vm::saveEditor,
                onClose = vm::closeEditor,
                charsets = { charsets },
                onCharset = vm::setEditorCharset,
                onDismissProblem = vm::dismissEditorProblem,
            )
            return
        }
        else -> Unit
    }

    val atRoot    = currentPath == "/" || currentPath.isEmpty()
    val isListing = state is SftpViewModel.State.Listing

    // Hardware back: exit selection mode first; then navigate up; at root, disconnect and go back
    BackHandler {
        when {
            editingPath -> editingPath = false
            selectionMode -> { selectionMode = false; selectedEntries = emptySet() }
            !vm.navigateUp() -> { vm.disconnect(); onBack() }
        }
    }

    // Dialog states (local UI only — operations go through ViewModel)
    var pendingBulkDelete by remember { mutableStateOf<List<SftpEntry>?>(null) }
    var entryToDelete    by remember { mutableStateOf<SftpEntry?>(null) }
    var entryToRename    by remember { mutableStateOf<SftpEntry?>(null) }
    var showMkdirDialog  by remember { mutableStateOf(false) }
    var pendingConflict  by remember { mutableStateOf<SftpViewModel.ConflictData?>(null) }
    var pendingBatchConflict by remember { mutableStateOf<SftpViewModel.BatchConflictData?>(null) }
    var pendingUploadConflict by remember { mutableStateOf<SftpViewModel.UploadConflict?>(null) }
    var pendingMoveConflict by remember { mutableStateOf<SftpViewModel.MoveConflict?>(null) }
    val pendingCut by vm.cut.collectAsState()

    LaunchedEffect(Unit) {
        vm.conflictEvent.collect { pendingConflict = it }
    }
    LaunchedEffect(Unit) {
        vm.batchConflictEvent.collect { pendingBatchConflict = it }
    }
    LaunchedEffect(Unit) {
        vm.uploadConflictEvent.collect { pendingUploadConflict = it }
    }
    LaunchedEffect(Unit) {
        vm.moveConflictEvent.collect { pendingMoveConflict = it }
    }

    // File picker — opens system file chooser, result forwarded to ViewModel
    val filePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetMultipleContents()
    ) { uris -> if (uris.isNotEmpty()) vm.uploadFiles(uris) }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        if (selectionMode) {
                            Text(stringResource(R.string.sftp_n_selected, selectedEntries.size))
                        } else {
                            Text(
                                hostLabel.ifEmpty { "SFTP" },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = {
                            if (selectionMode) { selectionMode = false; selectedEntries = emptySet() }
                            else onBack()
                        }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.sftp_back_cd))
                        }
                    },
                    actions = {
                        if (isListing) {
                            if (selectionMode) {
                                IconButton(
                                    onClick = {
                                        vm.downloadEntries(selectedEntries.toList(), currentPath)
                                        selectionMode = false
                                        selectedEntries = emptySet()
                                    },
                                    enabled = selectedEntries.isNotEmpty(),
                                ) {
                                    Icon(Icons.Default.Download, stringResource(R.string.sftp_download_selected_cd))
                                }
                                IconButton(
                                    onClick = {
                                        vm.cutEntries(selectedEntries.toList(), currentPath)
                                        selectionMode = false
                                        selectedEntries = emptySet()
                                    },
                                    enabled = selectedEntries.isNotEmpty(),
                                ) {
                                    Icon(Icons.Default.ContentCut, stringResource(R.string.sftp_cut_cd))
                                }
                                IconButton(
                                    onClick = { pendingBulkDelete = selectedEntries.toList() },
                                    enabled = selectedEntries.isNotEmpty(),
                                ) {
                                    Icon(
                                        Icons.Default.Delete,
                                        stringResource(R.string.sftp_delete_selected_cd),
                                        tint = if (selectedEntries.isNotEmpty()) MaterialTheme.colorScheme.error
                                               else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
                                    )
                                }
                            } else {
                                IconButton(onClick = { vm.toggleHidden() }) {
                                    HiddenFilesEye(
                                        active = showHidden,
                                        contentDesc = stringResource(
                                            if (showHidden) R.string.sftp_hide_hidden_cd
                                            else R.string.sftp_show_hidden_cd
                                        ),
                                    )
                                }
                                IconButton(onClick = { selectionMode = true }) {
                                    Icon(Icons.Default.CheckBox, stringResource(R.string.sftp_select_items_cd))
                                }
                                IconButton(onClick = { vm.refreshListing() }) {
                                    Icon(Icons.Default.Refresh, stringResource(R.string.sftp_refresh_cd))
                                }
                            }
                        }
                        if (!selectionMode) {
                            IconButton(onClick = { vm.disconnect(); onBack() }) {
                                Icon(Icons.Default.Close, stringResource(R.string.sftp_disconnect_cd))
                            }
                        }
                    },
                )
                // Not in selection mode: there the toolbar says how many are picked and a tap on a
                // crumb would be a navigation in the middle of choosing files.
                if (isListing && !selectionMode) {
                    SftpPathBar(
                        path         = currentPath.ifEmpty { "/" },
                        editing      = editingPath,
                        onEdit       = { editingPath = true },
                        onCancelEdit = { editingPath = false },
                        onGo         = { typed -> editingPath = false; vm.navigateToTyped(typed) },
                        onJump       = { target -> vm.navigateTo(target) },
                    )
                }
            }
        },
        floatingActionButton = {
            if (isListing && !selectionMode) {
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    SmallFloatingActionButton(onClick = { showMkdirDialog = true }) {
                        Icon(Icons.Default.CreateNewFolder, stringResource(R.string.sftp_new_folder_cd))
                    }
                    FloatingActionButton(onClick = { (context.applicationContext as com.sshborg.SshBorgApp).allowPickerTrip(); filePicker.launch("*/*") }) {
                        Icon(Icons.Default.Upload, stringResource(R.string.sftp_upload_file_cd))
                    }
                }
            }
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when (val s = state) {

                is SftpViewModel.State.Connecting -> {
                    CircularProgressIndicator(Modifier.align(Alignment.Center))
                }

                is SftpViewModel.State.Preparing -> {
                    Column(
                        Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        CircularProgressIndicator()
                        Text(stringResource(R.string.sftp_preparing))
                        TextButton(onClick = { vm.cancelDownload() }) {
                            Text(stringResource(R.string.action_cancel))
                        }
                    }
                }

                is SftpViewModel.State.HostKeyPrompt -> {
                    HostKeyDialog(
                        hostname    = s.hostname,
                        fingerprint = s.fingerprint,
                        changed     = s.changed,
                        onAccept    = vm::acceptHostKey,
                        onReject    = { vm.rejectHostKey(); onBack() },
                    )
                }

                is SftpViewModel.State.PasswordPrompt -> {
                    PasswordDialog(
                        hostname      = s.hostname,
                        wrongPassword = s.wrongPassword,
                        banner        = s.banner,
                        onSubmit      = vm::submitPassword,
                        onCancel      = { vm.submitPassword(""); onBack() },
                    )
                }

                is SftpViewModel.State.Listing -> {
                    var isRefreshing by remember { mutableStateOf(false) }
                    LaunchedEffect(s) { isRefreshing = false }
                    val listState = listPositions.stateFor(s.path)
                    // Pull-to-refresh, but only on a touchscreen: with a D-pad the focus
                    // "bumping" the top edge would otherwise trigger it accidentally. Touchless
                    // devices refresh via the toolbar button instead.
                    val ptrState = rememberPullToRefreshState()
                    Box(
                        Modifier
                            .fillMaxSize()
                            .pullToRefresh(
                                isRefreshing = isRefreshing,
                                state = ptrState,
                                enabled = !isTouchless,
                                onRefresh = { isRefreshing = true; vm.refreshListing() },
                            ),
                    ) {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = 240.dp),
                        ) {
                            // What was cut, where you can see it and get out of it: how many
                            // things are waiting, where they came from, and the two buttons.
                            // Sticky rather than an icon in the toolbar, because an icon alone
                            // answers none of those three questions.
                            pendingCut?.let { c ->
                                stickyHeader(key = "cut") {
                                    CutBar(
                                        count    = c.entries.size,
                                        fromDir  = c.fromDir,
                                        onPaste  = { vm.paste(s.path) },
                                        onCancel = { vm.clearCut() },
                                    )
                                }
                            }
                            // ".." row — go up one level (hidden at root, not selectable)
                            if (!atRoot) {
                                item(key = "..") {
                                    ListItem(
                                        modifier = Modifier.clickable { vm.navigateUp() },
                                        leadingContent = {
                                            Icon(Icons.Default.SubdirectoryArrowLeft, null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                        },
                                        headlineContent = { Text("..") },
                                    )
                                    HorizontalDivider(thickness = 0.5.dp)
                                }
                            }
                            // Dotfiles are hidden unless the per-host toggle is on. ".." is a
                            // synthetic row above, never in entries, so it is never affected.
                            val filteredEntries =
                                if (showHidden) s.entries
                                else s.entries.filter { !it.name.startsWith(".") }
                            // listDir returns dirs-first; when the preference is off, re-sort by
                            // name only so folders and files interleave alphabetically.
                            val visibleEntries =
                                if (sortDirsFirst) filteredEntries
                                else filteredEntries.sortedBy { it.name.lowercase() }
                            if (visibleEntries.isEmpty()) {
                                item {
                                    Box(Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                                        Text(
                                            stringResource(R.string.sftp_empty_directory),
                                            style = MaterialTheme.typography.bodyLarge,
                                        )
                                    }
                                }
                            } else {
                                items(visibleEntries, key = { it.name }) { entry ->
                                    SftpEntryItem(
                                        entry          = entry,
                                        selectionMode  = selectionMode,
                                        isSelected     = entry in selectedEntries,
                                        onClick        = {
                                            if (selectionMode) {
                                                selectedEntries = if (entry in selectedEntries)
                                                    selectedEntries - entry
                                                else
                                                    selectedEntries + entry
                                            } else {
                                                if (entry.isDir) vm.navigateTo("${s.path.trimEnd('/')}/${entry.name}")
                                                else vm.downloadFile(entry, s.path)
                                            }
                                        },
                                        onDownloadFolder = { vm.downloadEntries(listOf(entry), s.path) },
                                        onDownloadInBackground = if (!entry.isDir) {
                                            { vm.downloadFileInBackground(entry, s.path) }
                                        } else null,
                                        onEdit = if (!entry.isDir) {
                                            { vm.openEditor("${s.path.trimEnd('/')}/${entry.name}") }
                                        } else null,
                                        onHex = if (!entry.isDir) {
                                            { vm.openHex("${s.path.trimEnd('/')}/${entry.name}") }
                                        } else null,
                                        onRename       = { entryToRename = entry },
                                        onDelete       = { entryToDelete = entry },
                                        onCut          = { vm.cutEntries(listOf(entry), s.path) },
                                        showOverflow   = isTouchless,
                                    )
                                }
                            }
                        }
                        PullToRefreshDefaults.Indicator(
                            state = ptrState,
                            isRefreshing = isRefreshing,
                            modifier = Modifier.align(Alignment.TopCenter),
                        )
                    }
                }

                is SftpViewModel.State.Deleting -> {
                    TransferProgress(
                        label = buildString {
                            append(stringResource(R.string.sftp_deleting_label))
                            if (s.total > 1) append(" (${s.index}/${s.total})")
                        },
                        sublabel = s.name,
                        bytes    = 0L,
                        icon     = Icons.Default.Delete,
                        onCancel = vm::cancelDelete,
                    )
                }

                is SftpViewModel.State.Downloading -> {
                    TransferProgress(
                        label = buildString {
                            append(stringResource(R.string.sftp_downloading_label))
                            if (s.totalFiles > 1) append(" (${s.fileIndex}/${s.totalFiles})")
                        },
                        sublabel     = s.filename,
                        location     = s.location,
                        bytes        = s.bytesReceived,
                        icon         = Icons.Default.Download,
                        startedAt    = s.startedAt,
                        onCancel     = vm::cancelDownload,
                        onBackground = vm::sendToBackground,
                    )
                }

                is SftpViewModel.State.Downloaded -> {
                    DownloadComplete(
                        filename     = s.filename,
                        location     = s.location,
                        totalFiles   = s.totalFiles,
                        skippedFiles = s.skippedFiles,
                        startedAt    = s.startedAt,
                        completedAt  = s.completedAt,
                        onOpen       = { vm.openDownloadedFile(s.filename, s.location) },
                        onDone       = vm::dismissDownloaded,
                        onShowErrors = s.report?.let { r -> { vm.showReport(r) } },
                    )
                }

                is SftpViewModel.State.Uploading -> {
                    val uploadLabel = buildString {
                        append(stringResource(R.string.sftp_uploading, s.filename))
                        if (s.totalFiles > 1) append(" (${s.fileIndex}/${s.totalFiles})")
                    }
                    TransferProgress(
                        label   = uploadLabel,
                        bytes   = s.bytesSent,
                        icon    = Icons.Default.Upload,
                    )
                }

                is SftpViewModel.State.Error -> {
                    ProblemContent(
                        title        = s.message,
                        summary      = null,
                        detail       = s.detail,
                        primaryLabel = stringResource(R.string.action_go_back),
                        onPrimary    = onBack,
                        modifier     = Modifier.align(BiasAlignment(0f, -0.5f)).padding(24.dp),
                        icon         = Icons.Default.ErrorOutline,
                        iconTint     = MaterialTheme.colorScheme.error,
                    )
                }

                SftpViewModel.State.Disconnected -> {
                    Text(stringResource(R.string.sftp_disconnected), Modifier.align(Alignment.Center))
                }
            }

            // Background downloads panel — shown whenever there are active or recent transfers.
            // Right padding avoids the FAB column when it is visible.
            if (backgroundTransfers.isNotEmpty()) {
                BackgroundTransfersPanel(
                    transfers  = backgroundTransfers,
                    onCancel   = vm::cancelBackgroundTransfer,
                    onDismiss  = vm::dismissBackgroundTransfer,
                    onOpen     = { vm.openDownloadedFile(it.filename, it.localDir) },
                    onShowErrors = vm::showTransferReport,
                    modifier   = Modifier.align(Alignment.BottomCenter),
                    endPadding = if (isListing && !selectionMode) 80.dp else 12.dp,
                )
            }
        }
    }

    vm.report.collectAsState().value?.let { ErrorReportDialog(it, onDismiss = vm::dismissReport) }

    // A forwarding rule that did not open. The file browser opens the host's rules too, so it is
    // as likely as the terminal to be the screen that has to say so.
    ForwardNotice(
        outcomes = vm.forwards.collectAsState().value,
        snackbarHostState = snackbarHostState,
        onShown = vm::forwardsReported,
    )

    when (val e = editor) {
        is EditorState.Unsupported -> EditorUnsupportedDialog(
            state = e,
            onHex = { vm.openHex(e.path) },
            onAsText = { vm.continueAsText() },
            onDismiss = vm::closeEditor,
        )
        is EditorState.Failed -> ErrorReportDialog(
            ErrorReport(stringResource(R.string.editor_failed), listOf(e.failure)),
            onDismiss = vm::closeEditor,
        )
        else -> Unit
    }

    // Bulk delete confirmation dialog
    pendingBulkDelete?.let { entries ->
        val folderCount = entries.count { it.isDir }
        val fileCount   = entries.count { !it.isDir }
        val message = buildString {
            append(stringResource(R.string.sftp_bulk_delete_message_prefix))
            append(" ")
            if (folderCount > 0) {
                append(stringResource(R.string.sftp_bulk_delete_folders, folderCount))
                if (fileCount > 0) append(" ")
            }
            if (fileCount > 0) {
                append(stringResource(R.string.sftp_bulk_delete_files, fileCount))
            }
            append("\n")
            append(stringResource(R.string.sftp_delete_message_suffix))
        }
        AlertDialog(
            onDismissRequest = { pendingBulkDelete = null },
            title = { Text(stringResource(R.string.sftp_bulk_delete_title)) },
            text  = { Text(message) },
            confirmButton = {
                OutlinedButton(
                    onClick = {
                        vm.deleteEntries(entries, currentPath)
                        pendingBulkDelete = null
                        selectionMode = false
                        selectedEntries = emptySet()
                    },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.error)),
                ) { Text(stringResource(R.string.action_delete_all)) }
            },
            dismissButton = {
                TextButton(onClick = { pendingBulkDelete = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }

    // Delete confirmation dialog
    entryToDelete?.let { entry ->
        AlertDialog(
            onDismissRequest = { entryToDelete = null },
            title = {
                Text(
                    if (entry.isDir) stringResource(R.string.sftp_delete_folder_title)
                    else stringResource(R.string.sftp_delete_file_title)
                )
            },
            text  = { Text(stringResource(R.string.sftp_delete_message, entry.name)) },
            confirmButton = {
                OutlinedButton(
                    onClick = { vm.deleteEntry(entry, currentPath); entryToDelete = null },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.error)),
                ) { Text(stringResource(R.string.action_delete)) }
            },
            dismissButton = {
                TextButton(onClick = { entryToDelete = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }

    // Rename dialog
    entryToRename?.let { entry ->
        var newName by remember(entry) { mutableStateOf(entry.name) }
        AlertDialog(
            onDismissRequest = { entryToRename = null },
            title = { Text(stringResource(R.string.sftp_rename_title)) },
            text  = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    label = { Text(stringResource(R.string.sftp_rename_new_name)) },
                    singleLine = true,
                )
            },
            confirmButton = {
                OutlinedButton(
                    onClick = {
                        if (newName.isNotBlank() && newName != entry.name) {
                            vm.renameEntry(entry, currentPath, newName.trim())
                        }
                        entryToRename = null
                    },
                    enabled = newName.isNotBlank(),
                ) { Text(stringResource(R.string.action_rename)) }
            },
            dismissButton = {
                TextButton(onClick = { entryToRename = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }

    // Download conflict dialogs
    pendingConflict?.let { conflict ->
        FileConflictDialog(
            // The folder is passed in, not written into the string: a debug build downloads
            // into Download/SSHBorg-debug/ and the message used to name the release folder,
            // so it told you about an app you were not using.
            message    = stringResource(
                R.string.sftp_conflict_message, conflict.entry.name, vm.downloadFolder,
            ),
            onKeepBoth = { pendingConflict = null; vm.downloadKeepBoth(conflict) },
            onOverwrite = { pendingConflict = null; vm.downloadOverwrite(conflict) },
            onCancel   = { pendingConflict = null },
        )
    }
    pendingBatchConflict?.let { batchConflict ->
        val decide = { d: SftpViewModel.BatchConflictDecision -> pendingBatchConflict = null; vm.resolveBatchConflict(d) }
        BatchConflictDialog(
            message       = stringResource(R.string.sftp_batch_conflict_message, batchConflict.conflictCount, batchConflict.totalCount),
            onSkip        = { decide(SftpViewModel.BatchConflictDecision.SKIP_EXISTING) },
            onOverwriteAll = { decide(SftpViewModel.BatchConflictDecision.OVERWRITE_ALL) },
            onCancel      = { decide(SftpViewModel.BatchConflictDecision.CANCEL) },
        )
    }

    // Upload conflict dialogs: the same two, about the remote folder
    pendingUploadConflict?.let { conflict ->
        val decide = { d: SftpViewModel.UploadDecision -> pendingUploadConflict = null; vm.resolveUploadConflict(d) }
        when (conflict) {
            is SftpViewModel.UploadConflict.Single -> FileConflictDialog(
                message     = stringResource(R.string.sftp_upload_conflict_message, conflict.name),
                onKeepBoth  = { decide(SftpViewModel.UploadDecision.KEEP_BOTH) },
                onOverwrite = { decide(SftpViewModel.UploadDecision.OVERWRITE) },
                onCancel    = { decide(SftpViewModel.UploadDecision.CANCEL) },
            )
            is SftpViewModel.UploadConflict.Batch -> BatchConflictDialog(
                message        = stringResource(R.string.sftp_upload_batch_conflict_message, conflict.conflictCount, conflict.totalCount),
                onSkip         = { decide(SftpViewModel.UploadDecision.SKIP_EXISTING) },
                onOverwriteAll = { decide(SftpViewModel.UploadDecision.OVERWRITE) },
                onCancel       = { decide(SftpViewModel.UploadDecision.CANCEL) },
            )
        }
    }

    // Move conflict: the same two dialogs, about a name already taken in the destination. A
    // folder collision gets no Overwrite — nothing in SFTP can merge two folders, and `mv`
    // refuses as well, so the only honest offers are to keep both or to stop.
    pendingMoveConflict?.let { conflict ->
        val decide = { d: SftpViewModel.MoveDecision -> pendingMoveConflict = null; vm.resolveMoveConflict(d) }
        when (conflict) {
            is SftpViewModel.MoveConflict.Single -> FileConflictDialog(
                message     = stringResource(
                    if (conflict.folder) R.string.sftp_move_folder_exists
                    else R.string.sftp_upload_conflict_message,
                    conflict.name,
                ),
                onKeepBoth  = { decide(SftpViewModel.MoveDecision.KEEP_BOTH) },
                onOverwrite = if (conflict.folder) null else {
                    { decide(SftpViewModel.MoveDecision.OVERWRITE) }
                },
                onCancel    = { decide(SftpViewModel.MoveDecision.CANCEL) },
            )
            is SftpViewModel.MoveConflict.Batch -> FileConflictDialog(
                message     = stringResource(
                    if (conflict.folder) R.string.sftp_move_batch_folder_exists
                    else R.string.sftp_upload_batch_conflict_message,
                    conflict.conflictCount, conflict.totalCount,
                ),
                onKeepBoth  = { decide(SftpViewModel.MoveDecision.KEEP_BOTH) },
                onOverwrite = if (conflict.folder) null else {
                    { decide(SftpViewModel.MoveDecision.OVERWRITE) }
                },
                onCancel    = { decide(SftpViewModel.MoveDecision.CANCEL) },
            )
        }
    }

    // New folder dialog
    if (showMkdirDialog) {
        var folderName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showMkdirDialog = false; folderName = "" },
            title = { Text(stringResource(R.string.sftp_mkdir_title)) },
            text  = {
                OutlinedTextField(
                    value = folderName,
                    onValueChange = { folderName = it },
                    label = { Text(stringResource(R.string.sftp_mkdir_folder_name)) },
                    singleLine = true,
                )
            },
            confirmButton = {
                OutlinedButton(
                    onClick = {
                        if (folderName.isNotBlank()) {
                            vm.createDirectory(currentPath, folderName.trim())
                        }
                        showMkdirDialog = false
                        folderName = ""
                    },
                    enabled = folderName.isNotBlank(),
                ) { Text(stringResource(R.string.action_create)) }
            },
            dismissButton = {
                TextButton(onClick = { showMkdirDialog = false; folderName = "" }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }
}

@Composable
private fun BoxScope.TransferProgress(
    label: String,
    sublabel: String = "",
    location: String = "",
    bytes: Long,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    startedAt: Long = 0L,
    onCancel: (() -> Unit)? = null,
    onBackground: (() -> Unit)? = null,
) {
    Column(
        Modifier
            .align(Alignment.Center)
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CircularProgressIndicator()
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(icon, null, modifier = Modifier.size(18.dp))
            Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (sublabel.isNotEmpty()) {
            Text(
                sublabel,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (location.isNotEmpty()) {
            Text(
                location,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        // Always reserve space for size text to prevent layout shifts when bytes become available
        Text(
            if (bytes > 0) formatSize(bytes) else "",
            style = MaterialTheme.typography.bodySmall,
        )
        if (startedAt > 0L) {
            TransferTimestamps(startedAt = startedAt, completedAt = null)
        }
        if (onBackground != null || onCancel != null) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (onBackground != null) {
                    TextButton(onClick = onBackground) {
                        Text(stringResource(R.string.sftp_send_to_background))
                    }
                }
                if (onCancel != null) {
                    TextButton(onClick = onCancel) {
                        Text(stringResource(R.string.action_cancel))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SftpEntryItem(
    entry: SftpEntry,
    selectionMode: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    onDownloadFolder: () -> Unit,
    onDownloadInBackground: (() -> Unit)?,
    onEdit: (() -> Unit)?,
    onHex: (() -> Unit)?,
    onRename: () -> Unit,
    onDelete: () -> Unit,
    onCut: () -> Unit,
    showOverflow: Boolean = false,
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Box {
        ListItem(
            modifier = Modifier
                // Remote/keyboard Menu key opens the action menu. Trailing buttons aren't
                // D-pad-focusable and a long-press isn't practical with a remote.
                .onMenuKey(enabled = showOverflow && !selectionMode) { menuExpanded = true }
                .combinedClickable(
                    // A tap on a FOLDER enters it — that is the one gesture nobody doubts in a
                    // file browser, and a menu there would make browsing twice as slow. A tap on
                    // a FILE opens the menu, for two reasons given in issue #17: the actions on a
                    // remote file (download, edit, hex, rename, delete) were reachable only by
                    // long-pressing, which nothing on screen announces, so the editor could not
                    // be found at all; and the old tap started a download of any size with no
                    // confirmation, which is the most consequential thing on the row. Downloading
                    // is now the button on the right and the first item of the menu, so the old
                    // habit costs one extra tap at worst.
                    onClick = {
                        if (selectionMode || entry.isDir) onClick() else menuExpanded = true
                    },
                    onLongClick = { menuExpanded = true },
                ),
            leadingContent = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (selectionMode) {
                        Checkbox(
                            checked = isSelected,
                            onCheckedChange = null, // row onClick handles toggle
                        )
                    }
                    Box {
                        Icon(
                            if (entry.isDir) Icons.Default.Folder else Icons.AutoMirrored.Filled.InsertDriveFile,
                            contentDescription = null,
                            tint = if (entry.isDir) MaterialTheme.colorScheme.primary
                                   else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (entry.isLink) {
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .align(Alignment.BottomEnd)
                                    .background(
                                        color  = MaterialTheme.colorScheme.tertiary,
                                        shape  = RoundedCornerShape(2.dp),
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    Icons.Default.SubdirectoryArrowLeft,
                                    contentDescription = null,
                                    modifier = Modifier.size(11.dp),
                                    tint = MaterialTheme.colorScheme.onTertiary,
                                )
                            }
                        }
                    }
                }
            },
            headlineContent = {
                Text(entry.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
            },
            supportingContent = {
                if (!entry.isDir) {
                    val locale = androidx.compose.ui.platform.LocalConfiguration.current.locales[0]
                    val date = SimpleDateFormat("dd MMM yyyy HH:mm", locale)
                        .format(Date(entry.modTimeSeconds.toLong() * 1000))
                    Text("${formatSize(entry.size)}  ·  $date",
                        style = MaterialTheme.typography.bodySmall)
                }
            },
            trailingContent = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Both are real buttons and the same size: before, a folder's download icon
                    // was a button and a file's was decoration, in the same place with the same
                    // glyph. Hidden while selecting, where the row's job is to tick a box.
                    //
                    // Wide but not tall, on purpose. A file's row is a two-line ListItem and a
                    // folder's is one line, so a 48dp-tall button fits inside the first and pushes
                    // the second past its 56dp — folders grew and files did not. 40dp of height
                    // keeps every row the size it was, and the 8dp of slop above and below lands on
                    // the row's own padding, which opens the menu: a harmless neighbour. Width is
                    // where a real neighbour is, so that is where the target is generous — and only
                    // that generous: aiming at the row and hitting download starts a transfer you
                    // did not want, while aiming at download and hitting the row costs one tap,
                    // because Download is the first item of the menu.
                    if (!selectionMode && (!entry.isDir || !entry.isLink)) {
                        IconButton(
                            onClick = if (entry.isDir) onDownloadFolder else onClick,
                            modifier = Modifier.size(width = 48.dp, height = 40.dp),
                        ) {
                            Icon(
                                Icons.Default.Download,
                                contentDescription = stringResource(
                                    if (entry.isDir) R.string.sftp_download_folder_cd
                                    else R.string.sftp_download_cd
                                ),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            },
        )
        Box(Modifier.align(Alignment.TopEnd)) {
        DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false },
            offset = DpOffset(x = (-8).dp, y = 0.dp),
        ) {
            // First, because a tap used to download and this menu is what a tap now opens: the
            // habit survives as one extra tap instead of becoming a dead end.
            if (!selectionMode) {
                if (entry.isDir) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.sftp_menu_open)) },
                        leadingIcon = { Icon(Icons.Default.Folder, null) },
                        onClick = { menuExpanded = false; onClick() },
                    )
                    if (!entry.isLink) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.sftp_download_folder_cd)) },
                            leadingIcon = { Icon(Icons.Default.Download, null) },
                            onClick = { menuExpanded = false; onDownloadFolder() },
                        )
                    }
                } else {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.sftp_download_cd)) },
                        leadingIcon = { Icon(Icons.Default.Download, null) },
                        onClick = { menuExpanded = false; onClick() },
                    )
                }
            }
            if (onDownloadInBackground != null) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.sftp_menu_download_in_background)) },
                    leadingIcon = { Icon(Icons.Default.DownloadForOffline, null) },
                    onClick = { menuExpanded = false; onDownloadInBackground() },
                )
            }
            if (onEdit != null) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.sftp_menu_edit)) },
                    leadingIcon = { Icon(Icons.Default.EditNote, null) },
                    onClick = { menuExpanded = false; onEdit() },
                )
            }
            if (onHex != null) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.sftp_menu_hex)) },
                    leadingIcon = { Icon(Icons.Default.DataArray, null) },
                    onClick = { menuExpanded = false; onHex() },
                )
            }
            // Cut sits with rename rather than with the download actions: both are things you
            // do to the entry where it lives, and neither moves a byte over the network.
            DropdownMenuItem(
                text = { Text(stringResource(R.string.sftp_menu_cut)) },
                leadingIcon = { Icon(Icons.Default.ContentCut, null) },
                onClick = { menuExpanded = false; onCut() },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.sftp_menu_rename)) },
                leadingIcon = { Icon(Icons.Default.DriveFileRenameOutline, null) },
                onClick = { menuExpanded = false; onRename() },
            )
            DropdownMenuItem(
                text = {
                    Text(
                        stringResource(R.string.sftp_menu_delete),
                        color = MaterialTheme.colorScheme.error,
                    )
                },
                leadingIcon = {
                    Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error)
                },
                onClick = { menuExpanded = false; onDelete() },
            )
        }
        }
    }
    HorizontalDivider(thickness = 0.5.dp)
}

/**
 * One scroll position per folder, held at screen level. The list is only composed while the
 * state is Listing, so a state kept inside it was thrown away by every progress screen (delete,
 * upload, foreground download) and the refresh afterwards came back at the top.
 * Entering a folder starts at the top; going back up to one restores where it was.
 */
private class ListPositions {
    private val states = mutableMapOf<String, LazyListState>()
    private var lastPath: String? = null

    fun stateFor(path: String): LazyListState {
        val prev = lastPath
        if (prev != path) {
            val goingUp = prev != null && prev.startsWith(path.trimEnd('/') + "/")
            if (!goingUp) states.remove(path)
            lastPath = path
        }
        return states.getOrPut(path) { LazyListState() }
    }
}

@Composable
private fun BackgroundTransfersPanel(
    transfers: List<BackgroundTransfer>,
    onCancel: (String) -> Unit,
    onDismiss: (String) -> Unit,
    onOpen: (BackgroundTransfer) -> Unit,
    onShowErrors: (BackgroundTransfer) -> Unit,
    modifier: Modifier = Modifier,
    endPadding: Dp = 12.dp,
) {
    ElevatedCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = endPadding, top = 8.dp, bottom = 8.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp),
    ) {
        Column(modifier = Modifier.padding(vertical = 4.dp)) {
            Text(
                text = stringResource(R.string.sftp_background_downloads_title),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )
            transfers.forEach { t ->
                // A finished transfer that left files behind opens its error report on tap.
                val hasReport = t.status != BackgroundTransfer.Status.Running &&
                    (t.failures.isNotEmpty() || t.notAttempted.isNotEmpty())
                val partial = t.status == BackgroundTransfer.Status.Done && hasReport
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (hasReport) Modifier.clickable { onShowErrors(t) } else Modifier)
                        .padding(horizontal = 12.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = if (partial) Icons.Default.Warning else when (t.status) {
                            BackgroundTransfer.Status.Done      -> Icons.Default.CheckCircle
                            BackgroundTransfer.Status.Error     -> Icons.Default.ErrorOutline
                            BackgroundTransfer.Status.Cancelled -> Icons.Default.Cancel
                            BackgroundTransfer.Status.Running   -> Icons.Default.Downloading
                        },
                        contentDescription = null,
                        tint = if (partial) PartialTransferColor else when (t.status) {
                            BackgroundTransfer.Status.Done      -> MaterialTheme.colorScheme.primary
                            BackgroundTransfer.Status.Error     -> MaterialTheme.colorScheme.error
                            BackgroundTransfer.Status.Cancelled -> MaterialTheme.colorScheme.onSurfaceVariant
                            BackgroundTransfer.Status.Running   -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(18.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        // Filename and byte count share the top line; the size is pinned
                        // to the right so it never overlaps the timestamp lines below.
                        // A very long filename is ellipsised to make room for the size.
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            // A completed single-file download's name is tappable (primary
                            // colour + an "open" icon) and opens the file; anything else is plain.
                            val openable = t.status == BackgroundTransfer.Status.Done && t.totalFiles == 1
                            if (openable) {
                                Row(
                                    modifier = Modifier.weight(1f).clickable { onOpen(t) },
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = t.filename,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.weight(1f, fill = false),
                                    )
                                    Icon(
                                        Icons.Default.FileOpen,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(14.dp),
                                    )
                                }
                            } else {
                                Text(
                                    text = t.filename,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (t.bytesReceived > 0) {
                                Text(
                                    text = formatSize(t.bytesReceived),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        if (hasReport) {
                            Text(
                                text = stringResource(R.string.sftp_report_tap_for_details),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (partial) PartialTransferColor else MaterialTheme.colorScheme.error,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        TransferTimestamps(
                            startedAt   = t.startedAt,
                            completedAt = t.completedAt,
                            cancelled   = t.status == BackgroundTransfer.Status.Cancelled,
                        )
                    }
                    IconButton(
                        onClick = {
                            if (t.status == BackgroundTransfer.Status.Running) onCancel(t.id)
                            else onDismiss(t.id)
                        },
                        modifier = Modifier.size(32.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(
                                if (t.status == BackgroundTransfer.Status.Running)
                                    R.string.action_cancel
                                else
                                    R.string.sftp_background_dismiss_cd,
                            ),
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }
    }
}

/** A transfer that finished but skipped some files: not an error, not a clean success. */
private val PartialTransferColor = Color(0xFFF57C00)

private fun formatSize(bytes: Long): String = when {
    bytes < 1_024               -> "$bytes B"
    bytes < 1_048_576           -> "%.1f KB".format(bytes / 1_024.0)
    bytes < 1_073_741_824       -> "%.1f MB".format(bytes / 1_048_576.0)
    else                        -> "%.2f GB".format(bytes / 1_073_741_824.0)
}

// "2026/06/20 15:36:01 CEST" — fixed numeric format, locale-independent digits.
private val transferDateFormat = SimpleDateFormat("yyyy/MM/dd HH:mm:ss", Locale.US)

// Android's ICU often returns only "GMT+2" for non-US zones; this curated map
// restores the usual abbreviation (e.g. CEST) for the regions SSHBorg ships in.
// Pair = (standard-time abbreviation, daylight-time abbreviation).
private val ZONE_ABBREV: Map<String, Pair<String, String>> = mapOf(
    "Europe/Rome"       to ("CET" to "CEST"),
    "Europe/Berlin"     to ("CET" to "CEST"),
    "Europe/Paris"      to ("CET" to "CEST"),
    "Europe/Madrid"     to ("CET" to "CEST"),
    "Europe/Amsterdam"  to ("CET" to "CEST"),
    "Europe/Brussels"   to ("CET" to "CEST"),
    "Europe/Vienna"     to ("CET" to "CEST"),
    "Europe/Zurich"     to ("CET" to "CEST"),
    "Europe/Warsaw"     to ("CET" to "CEST"),
    "Europe/Prague"     to ("CET" to "CEST"),
    "Europe/Stockholm"  to ("CET" to "CEST"),
    "Europe/Copenhagen" to ("CET" to "CEST"),
    "Europe/Oslo"       to ("CET" to "CEST"),
    "Europe/Budapest"   to ("CET" to "CEST"),
    "Europe/Lisbon"     to ("WET" to "WEST"),
    "Europe/London"     to ("GMT" to "BST"),
    "Europe/Dublin"     to ("GMT" to "IST"),
    "Europe/Kyiv"       to ("EET" to "EEST"),
    "Europe/Kiev"       to ("EET" to "EEST"),
    "Europe/Athens"     to ("EET" to "EEST"),
    "Europe/Helsinki"   to ("EET" to "EEST"),
    "Europe/Bucharest"  to ("EET" to "EEST"),
)

private fun zoneAbbreviation(zone: TimeZone, instant: Long): String {
    val daylight = zone.inDaylightTime(Date(instant))
    val icu = zone.getDisplayName(daylight, TimeZone.SHORT, Locale.US)
    // ICU gave a real abbreviation (e.g. "CEST") — use it.
    if (!icu.startsWith("GMT") && !icu.startsWith("UTC")) return icu
    // ICU fell back to a GMT/UTC offset; restore the abbreviation when we know it.
    val mapped = ZONE_ABBREV[zone.id] ?: return icu
    return if (daylight) mapped.second else mapped.first
}

private fun formatTransferTime(epochMillis: Long): String {
    val zone = TimeZone.getDefault()
    return "${transferDateFormat.format(Date(epochMillis))} ${zoneAbbreviation(zone, epochMillis)}"
}

/** Small, dimmed start/finish timestamps shown under a transfer. */
@Composable
private fun TransferTimestamps(startedAt: Long, completedAt: Long?, cancelled: Boolean = false) {
    val color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
    if (startedAt > 0L) {
        Text(
            text = stringResource(R.string.sftp_started_at, formatTransferTime(startedAt)),
            style = MaterialTheme.typography.labelSmall,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
    if (completedAt != null && completedAt > 0L) {
        Text(
            text = stringResource(
                if (cancelled) R.string.sftp_cancelled_at else R.string.sftp_finished_at,
                formatTransferTime(completedAt),
            ),
            style = MaterialTheme.typography.labelSmall,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Persistent foreground download-complete screen with start/finish times and a Done button. */
@Composable
private fun BoxScope.DownloadComplete(
    filename: String,
    location: String,
    totalFiles: Int,
    skippedFiles: Int,
    startedAt: Long,
    completedAt: Long,
    onOpen: () -> Unit,
    onDone: () -> Unit,
    onShowErrors: (() -> Unit)?,
) {
    Column(
        Modifier
            .align(Alignment.Center)
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            Icons.Default.CheckCircle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(48.dp),
        )
        Text(
            stringResource(R.string.sftp_download_complete),
            style = MaterialTheme.typography.titleMedium,
        )
        val singleFile = totalFiles == 1 && skippedFiles == 0
        val summary = when {
            singleFile -> filename
            skippedFiles > 0 ->
                stringResource(R.string.sftp_downloaded_n_files_skipped, totalFiles - skippedFiles, skippedFiles)
            else ->
                stringResource(R.string.sftp_downloaded_n_files, totalFiles)
        }
        // A single file's name is tappable (primary colour + an "open" icon) and opens the
        // file; a multi-file summary is just a count, so it stays plain text.
        if (singleFile) {
            Row(
                modifier = Modifier.fillMaxWidth().clickable(onClick = onOpen),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = summary,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f, fill = false),
                )
                Icon(
                    Icons.Default.FileOpen,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(start = 6.dp).size(16.dp),
                )
            }
        } else {
            Text(
                text = summary,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (location.isNotEmpty()) {
            Text(
                text = location,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            TransferTimestamps(startedAt = startedAt, completedAt = completedAt)
        }
        if (onShowErrors != null) {
            TextButton(onClick = onShowErrors) {
                Text(stringResource(R.string.sftp_report_show_errors), color = PartialTransferColor)
            }
        }
        Button(onClick = onDone) {
            Text(stringResource(R.string.action_done))
        }
    }
}

/** "This file already exists": keep both, overwrite, or cancel. Used for downloads and uploads. */
@Composable
private fun FileConflictDialog(
    message: String,
    onKeepBoth: () -> Unit,
    // Null hides the button: two folders of the same name cannot be merged by any SFTP request,
    // so offering to replace one would mean deleting a tree nobody has looked at.
    onOverwrite: (() -> Unit)?,
    onCancel: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(stringResource(R.string.sftp_conflict_title)) },
        text  = { Text(message) },
        confirmButton = {
            // The two real choices stacked in one full-width column, Cancel beside the
            // lower one. Side by side they had to share the width and the longer label
            // broke over two lines; stacked, each gets the whole column. Overwrite sits
            // at the bottom, nearest the thumb, and the label is the same width as the
            // other choice so neither reads as the default.
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(onClick = onKeepBoth, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.action_keep_both))
                    }
                    if (onOverwrite != null) {
                        OutlinedButton(
                            onClick = onOverwrite,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            ),
                            border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(
                                brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.error)
                            ),
                        ) {
                            Text(stringResource(R.string.action_overwrite))
                        }
                    }
                }
                TextButton(onClick = onCancel) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        },
    )
}

/**
 * The pending cut, above the listing: what is waiting, where it came from, Paste and cancel.
 *
 * Deliberately a row of its own and not an icon in the toolbar: a cut is a mode the user is in,
 * and a mode has to say what it holds and how to leave it.
 */
@Composable
private fun CutBar(count: Int, fromDir: String, onPaste: () -> Unit, onCancel: () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.secondaryContainer, tonalElevation = 2.dp) {
        Row(
            Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                pluralStringResource(R.plurals.sftp_cut_pending, count, count, fromDir),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodySmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            TextButton(onClick = onPaste) { Text(stringResource(R.string.sftp_paste)) }
            IconButton(onClick = onCancel) {
                Icon(Icons.Default.Close, stringResource(R.string.sftp_cut_cancel_cd))
            }
        }
    }
}

/** "Some files already exist": skip them, overwrite all, or cancel. Downloads and uploads. */
@Composable
private fun BatchConflictDialog(
    message: String,
    onSkip: () -> Unit,
    onOverwriteAll: () -> Unit,
    onCancel: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(stringResource(R.string.sftp_batch_conflict_title)) },
        text  = { Text(message) },
        confirmButton = {
            // Laid out like the single-file conflict: the two choices stacked in the left
            // column, Cancel beside the lower one. Side by side these two are the longest
            // label pair in the app (41 characters together in German), so a plain Row
            // squeezed both and broke them over two lines.
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
                Column(Modifier.weight(1f)) {
                    TextButton(onClick = onSkip) { Text(stringResource(R.string.action_skip_existing)) }
                    TextButton(onClick = onOverwriteAll) {
                        Text(stringResource(R.string.action_overwrite_all), color = MaterialTheme.colorScheme.error)
                    }
                }
                TextButton(onClick = onCancel) { Text(stringResource(R.string.action_cancel)) }
            }
        },
    )
}

@Composable
private fun HostKeyDialog(
    hostname: String, fingerprint: String, changed: Boolean,
    onAccept: () -> Unit, onReject: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onReject,
        // The same two questions as in the terminal, told apart the same way.
        title = { Text(stringResource(if (changed) R.string.hostkey_changed_title else R.string.hostkey_title)) },
        text  = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (changed) {
                    Text(
                        stringResource(R.string.hostkey_changed_warning),
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                    )
                    Text(stringResource(R.string.hostkey_changed_explain), style = MaterialTheme.typography.bodySmall)
                }
                Text(stringResource(R.string.hostkey_sftp_body, hostname, fingerprint))
            }
        },
        confirmButton = {
            OutlinedButton(onClick = onAccept) {
                Text(stringResource(if (changed) R.string.hostkey_changed_accept else R.string.action_trust))
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onReject,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.error)),
            ) { Text(stringResource(R.string.action_reject)) }
        },
    )
}

@Composable
private fun PasswordDialog(
    hostname: String,
    wrongPassword: Boolean = false,
    banner: String? = null,
    onSubmit: (String) -> Unit,
    onCancel: () -> Unit,
) {
    var pwd by remember(wrongPassword) { mutableStateOf("") }
    var pwdVisible by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(stringResource(R.string.password_dialog_title, hostname)) },
        text  = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Above the field, because a banner is read before typing or not at all.
                if (!banner.isNullOrBlank()) ServerBanner(banner)
                if (wrongPassword) {
                    Text(
                        stringResource(R.string.password_auth_failed),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                OutlinedTextField(
                    value = pwd,
                    onValueChange = { pwd = it },
                    label = { Text(stringResource(R.string.password_field_label)) },
                    singleLine = true,
                    isError = wrongPassword,
                    visualTransformation = if (pwdVisible) androidx.compose.ui.text.input.VisualTransformation.None
                                           else androidx.compose.ui.text.input.PasswordVisualTransformation(),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.Password,
                        imeAction = androidx.compose.ui.text.input.ImeAction.Go,
                    ),
                    keyboardActions = androidx.compose.foundation.text.KeyboardActions(onGo = { onSubmit(pwd) }),
                    trailingIcon = {
                        TextButton(onClick = { pwdVisible = !pwdVisible }) {
                            Text(
                                if (pwdVisible) stringResource(R.string.action_hide)
                                else stringResource(R.string.action_show)
                            )
                        }
                    },
                )
            }
        },
        confirmButton = {
            OutlinedButton(onClick = { onSubmit(pwd) }) { Text(stringResource(R.string.action_connect)) }
        },
        dismissButton = {
            TextButton(onClick = onCancel) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}

/**
 * The "show hidden files" toggle icon: a normal eye when dotfiles are hidden, and the same eye
 * with a red iris/pupil when hidden files are being shown. Material's eye is a single-path vector,
 * so tinting it would recolour the whole eye — instead we keep the eye in the normal content colour
 * and overlay a small red disc over its pupil only when [active].
 */
@Composable
private fun HiddenFilesEye(active: Boolean, contentDesc: String) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.semantics { contentDescription = contentDesc },
    ) {
        Icon(Icons.Default.Visibility, contentDescription = null)
        if (active) {
            // Sits over the eye's iris/pupil; radius ≈ Material eye iris in a 24dp icon.
            Canvas(Modifier.size(24.dp)) {
                drawCircle(color = Color(0xFFE53935), radius = size.minDimension * 0.14f, center = center)
            }
        }
    }
}
