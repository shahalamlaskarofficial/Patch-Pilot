@file:OptIn(ExperimentalMaterial3Api::class)

package com.patchpilot.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.patchpilot.app.data.ManagedRepo
import com.patchpilot.app.data.PatchLogEntry
import com.patchpilot.app.data.PatchMode
import com.patchpilot.app.data.PatchNoteGenerator
import com.patchpilot.app.data.PatchStyle
import com.patchpilot.app.data.RemoteRepoItem
import com.patchpilot.app.ui.theme.AccentAmber
import com.patchpilot.app.ui.theme.AccentGreen
import com.patchpilot.app.ui.theme.AccentRed
import com.patchpilot.app.ui.theme.CrispWhite
import com.patchpilot.app.ui.theme.MutedGrey
import com.patchpilot.app.ui.theme.ObsidianBg
import com.patchpilot.app.ui.theme.ObsidianBorder
import com.patchpilot.app.ui.theme.ObsidianSurface
import com.patchpilot.app.ui.theme.ObsidianSurfaceElevated
import com.patchpilot.app.ui.theme.SoftGrey
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class NavTab(val label: String, val icon: ImageVector) {
    CONTROL("Control", Icons.Rounded.Home),
    APPS("Apps", Icons.Rounded.Apps),
    LOGS("Logs", Icons.Rounded.History),
    CONFIG("Config", Icons.Rounded.Settings)
}

@Composable
fun PatchPilotApp(vm: MainViewModel = viewModel()) {
    val state by vm.uiState.collectAsState()
    var currentTab by remember { mutableStateOf(NavTab.CONTROL) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            vm.clearSnackbar()
        }
    }

    Scaffold(
        containerColor = ObsidianBg,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            CapsuleNavBar(
                selected = currentTab,
                onSelect = { currentTab = it }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                NavTab.CONTROL -> DashboardScreen(
                    state = state,
                    onRunAll = { vm.runBatchPatch() },
                    onShufflePreview = { vm.shufflePreviewNotes() },
                    onGoToApps = { currentTab = NavTab.APPS },
                    onGoToConfig = { currentTab = NavTab.CONFIG }
                )
                NavTab.APPS -> AppsScreen(
                    state = state,
                    onFetchRemote = { vm.fetchRemoteRepos() },
                    onImportSelected = { vm.importSelectedRemoteRepos(it) },
                    onAddManual = { o, r, d, b -> vm.addManualRepo(o, r, d, b) },
                    onUpdateRepo = { vm.updateRepo(it) },
                    onDeleteRepo = { vm.deleteRepo(it) },
                    onPatchSingle = { vm.runBatchPatch(listOf(it)) }
                )
                NavTab.LOGS -> LogsScreen(
                    logs = state.logs,
                    onClear = { vm.clearLogs() }
                )
                NavTab.CONFIG -> SettingsScreen(
                    state = state,
                    onSaveToken = { vm.saveTokenAndVerify(it) },
                    onToggleAuto = { vm.toggleAutoSchedule(it) },
                    onChangeDay = { vm.updateScheduleDay(it) },
                    onChangeStyle = { vm.updatePatchStyle(it) },
                    onChangeCustomTemplate = { vm.updateCustomNotesTemplate(it) }
                )
            }
        }
    }
}

@Composable
private fun CapsuleNavBar(
    selected: NavTab,
    onSelect: (NavTab) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = ObsidianSurfaceElevated.copy(alpha = 0.96f),
            shape = RoundedCornerShape(32.dp),
            border = BorderStroke(1.dp, ObsidianBorder),
            shadowElevation = 12.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NavTab.entries.forEach { tab ->
                    val isSelected = tab == selected
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(24.dp))
                            .background(if (isSelected) CrispWhite else Color.Transparent)
                            .clickable { onSelect(tab) }
                            .padding(horizontal = 14.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = if (isSelected) ObsidianBg else SoftGrey,
                            modifier = Modifier.size(18.dp)
                        )
                        if (isSelected) {
                            Text(
                                text = tab.label,
                                color = ObsidianBg,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardScreen(
    state: MainUiState,
    onRunAll: () -> Unit,
    onShufflePreview: () -> Unit,
    onGoToApps: () -> Unit,
    onGoToConfig: () -> Unit
) {
    val enabledCount = state.repos.count { it.enabled }
    val isConnected = state.settings.githubToken.isNotBlank()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "PATCHPILOT",
                        color = MutedGrey,
                        fontSize = 11.sp,
                        letterSpacing = 2.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = PatchNoteGenerator.currentMonthYear(),
                        color = CrispWhite,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                StatusPill(
                    text = if (isConnected) {
                        state.settings.githubUsername.ifBlank { "Connected" }
                    } else "Not Linked",
                    dotColor = if (isConnected) AccentGreen else AccentAmber,
                    onClick = onGoToConfig
                )
            }
        }

        // Metrics row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard(
                    modifier = Modifier.weight(1f),
                    label = "ACTIVE APPS",
                    value = "$enabledCount / ${state.repos.size}",
                    onClick = onGoToApps
                )
                StatCard(
                    modifier = Modifier.weight(1f),
                    label = "AUTO CYCLE",
                    value = if (state.settings.autoScheduleEnabled) {
                        "Day ${state.settings.scheduleDayOfMonth}"
                    } else "Manual",
                    onClick = onGoToConfig
                )
            }
        }

        // Primary action card
        item {
            ObsidianCard {
                Text(
                    text = "One-Tap Monthly Patch",
                    color = CrispWhite,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Pushes a clean security & optimization patch release to all enabled GitHub app repos without changing core code.",
                    color = SoftGrey,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
                Spacer(Modifier.height(14.dp))

                Button(
                    onClick = onRunAll,
                    enabled = !state.isPatchingBatch && enabledCount > 0 && isConnected,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrispWhite,
                        contentColor = ObsidianBg,
                        disabledContainerColor = ObsidianSurfaceElevated,
                        disabledContentColor = MutedGrey
                    )
                ) {
                    if (state.isPatchingBatch) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = CrispWhite
                        )
                        Spacer(Modifier.width(10.dp))
                        Text("Patching Apps...", fontWeight = FontWeight.SemiBold)
                    } else {
                        Icon(Icons.Rounded.RocketLaunch, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (enabledCount > 0) "Patch $enabledCount Apps Now" else "Add Apps First",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                if (!isConnected) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Link your GitHub token in Config to unlock patching.",
                        color = AccentAmber,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Live progress feed during/after batch run
        if (state.liveProgress.isNotEmpty()) {
            item {
                ObsidianCard {
                    val doneCount = state.liveProgress.count { it.isDone }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "LIVE EXECUTION",
                            color = MutedGrey,
                            fontSize = 11.sp,
                            letterSpacing = 1.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "$doneCount / ${state.liveProgress.size}",
                            color = CrispWhite,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = {
                            if (state.liveProgress.isEmpty()) 0f
                            else doneCount.toFloat() / state.liveProgress.size.toFloat()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = CrispWhite,
                        trackColor = ObsidianBorder
                    )
                    Spacer(Modifier.height(10.dp))

                    state.liveProgress.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.displayName,
                                    color = CrispWhite,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = item.statusText,
                                    color = when {
                                        !item.isDone -> SoftGrey
                                        item.isSuccess -> AccentGreen
                                        else -> AccentRed
                                    },
                                    fontSize = 11.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (!item.isDone) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = SoftGrey
                                )
                            } else {
                                Icon(
                                    imageVector = if (item.isSuccess) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = if (item.isSuccess) AccentGreen else AccentRed,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Preview card
        item {
            ObsidianCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "PATCH NOTE PREVIEW",
                            color = MutedGrey,
                            fontSize = 11.sp,
                            letterSpacing = 1.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = state.settings.patchStyle.label,
                            color = SoftGrey,
                            fontSize = 12.sp
                        )
                    }
                    IconButton(onClick = onShufflePreview) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Shuffle preview",
                            tint = CrispWhite
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ObsidianBg)
                        .border(1.dp, ObsidianBorder, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = state.previewNotes,
                        color = Color(0xFFD1D5DB),
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        lineHeight = 17.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun AppsScreen(
    state: MainUiState,
    onFetchRemote: () -> Unit,
    onImportSelected: (List<RemoteRepoItem>) -> Unit,
    onAddManual: (String, String, String, String) -> Unit,
    onUpdateRepo: (ManagedRepo) -> Unit,
    onDeleteRepo: (String) -> Unit,
    onPatchSingle: (ManagedRepo) -> Unit
) {
    var showImportSheet by remember { mutableStateOf(false) }
    var showManualDialog by remember { mutableStateOf(false) }
    var editingRepo by remember { mutableStateOf<ManagedRepo?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "REPOSITORIES",
                        color = MutedGrey,
                        fontSize = 11.sp,
                        letterSpacing = 2.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${state.repos.size} Managed Apps",
                        color = CrispWhite,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            onFetchRemote()
                            showImportSheet = true
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ObsidianBorder),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp), tint = CrispWhite)
                        Spacer(Modifier.width(6.dp))
                        Text("Import", color = CrispWhite, fontSize = 12.sp)
                    }
                    Button(
                        onClick = { showManualDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CrispWhite, contentColor = ObsidianBg),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Add", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        if (state.repos.isEmpty()) {
            item {
                ObsidianCard {
                    Text(
                        text = "No apps added yet",
                        color = CrispWhite,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Tap Import to pull all your GitHub repos automatically, or tap Add to enter an owner/repo manually.",
                        color = SoftGrey,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                }
            }
        } else {
            items(state.repos, key = { it.id }) { repo ->
                RepoItemCard(
                    repo = repo,
                    isBusy = state.isPatchingBatch,
                    onToggle = { enabled -> onUpdateRepo(repo.copy(enabled = enabled)) },
                    onEdit = { editingRepo = repo },
                    onPatchNow = { onPatchSingle(repo) }
                )
            }
        }
    }

    if (showImportSheet) {
        ImportReposSheet(
            isLoading = state.isFetchingRemoteRepos,
            remoteRepos = state.remoteRepos,
            alreadyAdded = state.repos.map { it.fullName.lowercase() }.toSet(),
            onDismiss = { showImportSheet = false },
            onConfirm = { picked ->
                onImportSelected(picked)
                showImportSheet = false
            }
        )
    }

    if (showManualDialog) {
        AddManualRepoDialog(
            defaultOwner = state.settings.githubUsername,
            onDismiss = { showManualDialog = false },
            onConfirm = { o, r, d, b ->
                onAddManual(o, r, d, b)
                showManualDialog = false
            }
        )
    }

    editingRepo?.let { repo ->
        EditRepoDialog(
            repo = repo,
            onDismiss = { editingRepo = null },
            onSave = { updated ->
                onUpdateRepo(updated)
                editingRepo = null
            },
            onDelete = {
                onDeleteRepo(repo.id)
                editingRepo = null
            }
        )
    }
}

@Composable
private fun RepoItemCard(
    repo: ManagedRepo,
    isBusy: Boolean,
    onToggle: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onPatchNow: () -> Unit
) {
    ObsidianCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = repo.displayName,
                    color = CrispWhite,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${repo.fullName}  •  ${repo.defaultBranch}",
                    color = MutedGrey,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Switch(
                checked = repo.enabled,
                onCheckedChange = onToggle,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = ObsidianBg,
                    checkedTrackColor = CrispWhite,
                    uncheckedThumbColor = SoftGrey,
                    uncheckedTrackColor = ObsidianSurfaceElevated
                )
            )
        }

        Spacer(Modifier.height(10.dp))
        HorizontalDivider(color = ObsidianBorder)
        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = repo.patchMode.label,
                    color = SoftGrey,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = if (repo.lastKnownTag.isNotBlank()) "Latest: ${repo.lastKnownTag}" else "Not patched yet",
                    color = MutedGrey,
                    fontSize = 11.sp
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                IconButton(onClick = onEdit, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Rounded.Tune, contentDescription = "Configure", tint = SoftGrey, modifier = Modifier.size(18.dp))
                }
                OutlinedButton(
                    onClick = onPatchNow,
                    enabled = !isBusy,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, ObsidianBorder),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.height(34.dp)
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = CrispWhite, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(3.dp))
                    Text("Patch", color = CrispWhite, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
private fun LogsScreen(
    logs: List<PatchLogEntry>,
    onClear: () -> Unit
) {
    val formatter = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "ACTIVITY",
                        color = MutedGrey,
                        fontSize = 11.sp,
                        letterSpacing = 2.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Patch History",
                        color = CrispWhite,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (logs.isNotEmpty()) {
                    TextButton(onClick = onClear) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = SoftGrey, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Clear", color = SoftGrey, fontSize = 12.sp)
                    }
                }
            }
        }

        if (logs.isEmpty()) {
            item {
                ObsidianCard {
                    Text(
                        text = "No patch runs yet",
                        color = CrispWhite,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Every manual and scheduled monthly patch release will be logged here.",
                        color = SoftGrey,
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            items(logs, key = { it.id }) { log ->
                ObsidianCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = log.displayName,
                                color = CrispWhite,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = log.repoFullName,
                                color = MutedGrey,
                                fontSize = 11.sp
                            )
                        }
                        StatusPill(
                            text = if (log.success) log.tagCreated else "Failed",
                            dotColor = if (log.success) AccentGreen else AccentRed,
                            onClick = {}
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = log.summary,
                        color = if (log.success) SoftGrey else AccentRed,
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = formatter.format(Date(log.timestamp)),
                        color = MutedGrey,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(
    state: MainUiState,
    onSaveToken: (String) -> Unit,
    onToggleAuto: (Boolean) -> Unit,
    onChangeDay: (Int) -> Unit,
    onChangeStyle: (PatchStyle) -> Unit,
    onChangeCustomTemplate: (String) -> Unit
) {
    var tokenInput by remember(state.settings.githubToken) { mutableStateOf(state.settings.githubToken) }
    var showToken by remember { mutableStateOf(false) }
    var customInput by remember(state.settings.customNotesTemplate) { mutableStateOf(state.settings.customNotesTemplate) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = "CONFIGURATION",
                    color = MutedGrey,
                    fontSize = 11.sp,
                    letterSpacing = 2.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Settings",
                    color = CrispWhite,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // GitHub Token Card
        item {
            ObsidianCard {
                Text(
                    text = "GitHub Personal Access Token",
                    color = CrispWhite,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Stored only on your phone. Create a Classic token with 'repo' scope (or Fine-grained token with Contents & Releases write).",
                    color = SoftGrey,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = tokenInput,
                    onValueChange = { tokenInput = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("ghp_xxxxxxxxxxxx", color = MutedGrey, fontSize = 13.sp) },
                    visualTransformation = if (showToken) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showToken = !showToken }) {
                            Icon(
                                imageVector = if (showToken) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = "Toggle visibility",
                                tint = SoftGrey
                            )
                        }
                    },
                    colors = obsidianFieldColors(),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = { onSaveToken(tokenInput) },
                    enabled = !state.isVerifyingToken && tokenInput.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CrispWhite, contentColor = ObsidianBg)
                ) {
                    if (state.isVerifyingToken) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = ObsidianBg)
                        Spacer(Modifier.width(8.dp))
                        Text("Verifying...")
                    } else {
                        Text("Save & Verify Connection", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Monthly Auto Schedule Card
        item {
            ObsidianCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.Schedule, contentDescription = null, tint = CrispWhite, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Auto-Patch Every Month",
                                color = CrispWhite,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Runs silently in background via WorkManager",
                                color = SoftGrey,
                                fontSize = 11.sp
                            )
                        }
                    }
                    Switch(
                        checked = state.settings.autoScheduleEnabled,
                        onCheckedChange = onToggleAuto,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ObsidianBg,
                            checkedTrackColor = CrispWhite,
                            uncheckedThumbColor = SoftGrey,
                            uncheckedTrackColor = ObsidianSurfaceElevated
                        )
                    )
                }

                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Run on Day ${state.settings.scheduleDayOfMonth} of every month",
                    color = SoftGrey,
                    fontSize = 12.sp
                )
                Slider(
                    value = state.settings.scheduleDayOfMonth.toFloat(),
                    onValueChange = { onChangeDay(it.toInt()) },
                    valueRange = 1f..28f,
                    steps = 26
                )
            }
        }

        // Patch Text Style Card
        item {
            ObsidianCard {
                Text(
                    text = "Monthly Patch Text Style",
                    color = CrispWhite,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(10.dp))

                PatchStyle.entries.forEach { style ->
                    val selected = state.settings.patchStyle == style
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) ObsidianSurfaceElevated else ObsidianBg)
                            .border(
                                width = 1.dp,
                                color = if (selected) CrispWhite else ObsidianBorder,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { onChangeStyle(style) }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = style.label,
                            color = if (selected) CrispWhite else SoftGrey,
                            fontSize = 13.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                        )
                        if (selected) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(CrispWhite)
                            )
                        }
                    }
                }

                if (state.settings.patchStyle == PatchStyle.CUSTOM) {
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = customInput,
                        onValueChange = {
                            customInput = it
                            onChangeCustomTemplate(it)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        placeholder = {
                            Text(
                                "Use {{APP}}, {{VERSION}}, {{MONTH}}, {{DATE}} placeholders...",
                                color = MutedGrey,
                                fontSize = 12.sp
                            )
                        },
                        colors = obsidianFieldColors(),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ImportReposSheet(
    isLoading: Boolean,
    remoteRepos: List<RemoteRepoItem>,
    alreadyAdded: Set<String>,
    onDismiss: () -> Unit,
    onConfirm: (List<RemoteRepoItem>) -> Unit
) {
    val selected = remember { mutableStateListOf<RemoteRepoItem>() }
    var search by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurface,
        contentColor = CrispWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 8.dp)
        ) {
            Text(
                text = "Import From GitHub",
                color = CrispWhite,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("Search your repos...", color = MutedGrey, fontSize = 13.sp) },
                colors = obsidianFieldColors(),
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(Modifier.height(10.dp))

            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = CrispWhite)
                }
            } else {
                val filtered = remoteRepos.filter {
                    search.isBlank() || it.repoName.contains(search, ignoreCase = true)
                }
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filtered, key = { it.fullName }) { item ->
                        val isExisting = alreadyAdded.contains(item.fullName.lowercase())
                        val isChecked = isExisting || selected.any { it.fullName == item.fullName }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(ObsidianSurfaceElevated)
                                .clickable(enabled = !isExisting) {
                                    if (selected.any { it.fullName == item.fullName }) {
                                        selected.removeAll { it.fullName == item.fullName }
                                    } else {
                                        selected.add(item)
                                    }
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isChecked,
                                enabled = !isExisting,
                                onCheckedChange = { checked ->
                                    if (!isExisting) {
                                        if (checked) selected.add(item)
                                        else selected.removeAll { it.fullName == item.fullName }
                                    }
                                }
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.repoName,
                                    color = if (isExisting) MutedGrey else CrispWhite,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = buildString {
                                        append(item.defaultBranch)
                                        if (item.isPrivate) append(" • Private")
                                        if (isExisting) append(" • Already added")
                                    },
                                    color = MutedGrey,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Button(
                onClick = { onConfirm(selected.toList()) },
                enabled = selected.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CrispWhite, contentColor = ObsidianBg)
            ) {
                Text("Add ${selected.size} Selected Repos", fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun AddManualRepoDialog(
    defaultOwner: String,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String) -> Unit
) {
    var owner by remember { mutableStateOf(defaultOwner) }
    var repoName by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("") }
    var branch by remember { mutableStateOf("main") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurface,
        titleContentColor = CrispWhite,
        textContentColor = SoftGrey,
        title = { Text("Add GitHub App Repo", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = owner,
                    onValueChange = { owner = it },
                    label = { Text("GitHub Username / Owner") },
                    singleLine = true,
                    colors = obsidianFieldColors()
                )
                OutlinedTextField(
                    value = repoName,
                    onValueChange = { repoName = it },
                    label = { Text("Repository Name") },
                    singleLine = true,
                    colors = obsidianFieldColors()
                )
                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it },
                    label = { Text("App Display Name (optional)") },
                    singleLine = true,
                    colors = obsidianFieldColors()
                )
                OutlinedTextField(
                    value = branch,
                    onValueChange = { branch = it },
                    label = { Text("Default Branch") },
                    singleLine = true,
                    colors = obsidianFieldColors()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(owner, repoName, displayName, branch) },
                enabled = owner.isNotBlank() && repoName.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = CrispWhite, contentColor = ObsidianBg)
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = SoftGrey)
            }
        }
    )
}

@Composable
private fun EditRepoDialog(
    repo: ManagedRepo,
    onDismiss: () -> Unit,
    onSave: (ManagedRepo) -> Unit,
    onDelete: () -> Unit
) {
    var displayName by remember { mutableStateOf(repo.displayName) }
    var branch by remember { mutableStateOf(repo.defaultBranch) }
    var workflowFile by remember { mutableStateOf(repo.workflowFile) }
    var selectedMode by remember { mutableStateOf(repo.patchMode) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurface,
        titleContentColor = CrispWhite,
        title = { Text("Configure ${repo.repoName}", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it },
                    label = { Text("App Name") },
                    singleLine = true,
                    colors = obsidianFieldColors()
                )
                OutlinedTextField(
                    value = branch,
                    onValueChange = { branch = it },
                    label = { Text("Branch") },
                    singleLine = true,
                    colors = obsidianFieldColors()
                )
                OutlinedTextField(
                    value = workflowFile,
                    onValueChange = { workflowFile = it },
                    label = { Text("Workflow file (optional, e.g. build.yml)") },
                    singleLine = true,
                    colors = obsidianFieldColors()
                )
                Text("Patch Mode", color = CrispWhite, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                PatchMode.entries.forEach { mode ->
                    val isSelected = mode == selectedMode
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) ObsidianSurfaceElevated else ObsidianBg)
                            .border(1.dp, if (isSelected) CrispWhite else ObsidianBorder, RoundedCornerShape(10.dp))
                            .clickable { selectedMode = mode }
                            .padding(10.dp)
                    ) {
                        Text(mode.label, color = CrispWhite, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text(mode.shortDesc, color = MutedGrey, fontSize = 10.sp, lineHeight = 14.sp)
                    }
                }
                TextButton(onClick = onDelete) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = AccentRed, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Remove Repository", color = AccentRed, fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        repo.copy(
                            displayName = displayName.trim().ifBlank { repo.repoName },
                            defaultBranch = branch.trim().ifBlank { "main" },
                            workflowFile = workflowFile.trim(),
                            patchMode = selectedMode
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = CrispWhite, contentColor = ObsidianBg)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = SoftGrey)
            }
        }
    )
}

@Composable
private fun ObsidianCard(content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = ObsidianSurface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, ObsidianBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            content()
        }
    }
}

@Composable
private fun StatCard(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.clickable { onClick() },
        color = ObsidianSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, ObsidianBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = label,
                color = MutedGrey,
                fontSize = 10.sp,
                letterSpacing = 1.5.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = value,
                color = CrispWhite,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun StatusPill(
    text: String,
    dotColor: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.clickable { onClick() },
        color = ObsidianSurfaceElevated,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, ObsidianBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = text,
                color = CrispWhite,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun obsidianFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = CrispWhite,
    unfocusedTextColor = CrispWhite,
    focusedBorderColor = CrispWhite,
    unfocusedBorderColor = ObsidianBorder,
    focusedLabelColor = CrispWhite,
    unfocusedLabelColor = SoftGrey,
    cursorColor = CrispWhite
)
