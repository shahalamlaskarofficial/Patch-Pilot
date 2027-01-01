@file:OptIn(ExperimentalMaterial3Api::class)

package com.patchpilot.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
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
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Snackbar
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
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
import com.patchpilot.app.ui.theme.ObsidianBorderSubtle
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

private val ScreenHorizontalPadding = 20.dp
private val ScreenTopPadding = 14.dp
private val ScreenBottomClearance = 108.dp
private val SectionSpacing = 14.dp

@Composable
fun PatchPilotApp(vm: MainViewModel = viewModel()) {
    val state by vm.uiState.collectAsState()
    var currentTab by remember { mutableStateOf(NavTab.CONTROL) }
    val snackbarHostState = remember { SnackbarHostState() }
    val haptics = LocalHapticFeedback.current

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            vm.clearSnackbar()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .statusBarsPadding()
    ) {
        // Direction-aware smooth tab transition (120Hz-friendly spring/tween)
        AnimatedContent(
            targetState = currentTab,
            transitionSpec = {
                val forward = targetState.ordinal > initialState.ordinal
                val slideIn = slideInHorizontally(
                    animationSpec = tween(220, easing = FastOutSlowInEasing),
                    initialOffsetX = { fullWidth -> if (forward) fullWidth / 14 else -fullWidth / 14 }
                ) + fadeIn(animationSpec = tween(200, easing = FastOutSlowInEasing))
                val slideOut = slideOutHorizontally(
                    animationSpec = tween(180, easing = FastOutSlowInEasing),
                    targetOffsetX = { fullWidth -> if (forward) -fullWidth / 14 else fullWidth / 14 }
                ) + fadeOut(animationSpec = tween(150, easing = FastOutSlowInEasing))
                slideIn togetherWith slideOut
            },
            label = "TabContentTransition",
            modifier = Modifier.fillMaxSize()
        ) { tab ->
            when (tab) {
                NavTab.CONTROL -> DashboardScreen(
                    state = state,
                    onRunAll = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        vm.runBatchPatch()
                    },
                    onShufflePreview = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        vm.shufflePreviewNotes()
                    },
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
                    onPatchSingle = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        vm.runBatchPatch(listOf(it))
                    }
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

        // Soft bottom fade scrim so scrolling cards glide smoothly under the floating capsule bar
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(112.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            ObsidianBg.copy(alpha = 0.85f),
                            ObsidianBg
                        )
                    )
                )
        )

        // Floating Snackbar cleanly positioned above the capsule nav bar
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 84.dp)
        ) { data ->
            Snackbar(
                snackbarData = data,
                containerColor = ObsidianSurfaceElevated,
                contentColor = CrispWhite,
                shape = RoundedCornerShape(14.dp)
            )
        }

        // Floating Glass-Obsidian Capsule Navigation Bar
        CapsuleNavBar(
            selected = currentTab,
            onSelect = { tab ->
                if (tab != currentTab) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    currentTab = tab
                }
            },
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun ScreenHeader(
    overline: String,
    title: String,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = overline,
                color = MutedGrey,
                fontSize = 11.sp,
                letterSpacing = 2.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = title,
                color = CrispWhite,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (trailing != null) {
            Spacer(Modifier.width(12.dp))
            trailing()
        }
    }
}

@Composable
private fun CapsuleNavBar(
    selected: NavTab,
    onSelect: (NavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = ObsidianSurfaceElevated.copy(alpha = 0.94f),
            shape = RoundedCornerShape(32.dp),
            border = BorderStroke(1.dp, ObsidianBorder),
            shadowElevation = 16.dp
        ) {
            Row(
                modifier = Modifier
                    .padding(horizontal = 7.dp, vertical = 6.dp)
                    .animateContentSize(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    ),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NavTab.entries.forEach { tab ->
                    val isSelected = tab == selected
                    val bgColor by animateColorAsState(
                        targetValue = if (isSelected) CrispWhite else Color.Transparent,
                        animationSpec = tween(200, easing = FastOutSlowInEasing),
                        label = "navBg"
                    )
                    val contentColor by animateColorAsState(
                        targetValue = if (isSelected) ObsidianBg else SoftGrey,
                        animationSpec = tween(200, easing = FastOutSlowInEasing),
                        label = "navTint"
                    )

                    Row(
                        modifier = Modifier
                            .height(42.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(bgColor)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onSelect(tab) }
                            .padding(horizontal = if (isSelected) 16.dp else 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = contentColor,
                            modifier = Modifier.size(19.dp)
                        )
                        AnimatedVisibility(
                            visible = isSelected,
                            enter = fadeIn(tween(180)) + slideInHorizontally(tween(180)) { -it / 3 },
                            exit = fadeOut(tween(120))
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Spacer(Modifier.width(7.dp))
                                Text(
                                    text = tab.label,
                                    color = contentColor,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            }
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
        contentPadding = PaddingValues(
            start = ScreenHorizontalPadding,
            end = ScreenHorizontalPadding,
            top = ScreenTopPadding,
            bottom = ScreenBottomClearance
        ),
        verticalArrangement = Arrangement.spacedBy(SectionSpacing)
    ) {
        item(key = "dash_header", contentType = "header") {
            ScreenHeader(
                overline = "PATCHPILOT",
                title = PatchNoteGenerator.currentMonthYear(),
                trailing = {
                    StatusPill(
                        text = if (isConnected) {
                            state.settings.githubUsername.ifBlank { "Connected" }
                        } else "Not Linked",
                        dotColor = if (isConnected) AccentGreen else AccentAmber,
                        onClick = onGoToConfig
                    )
                }
            )
        }

        // Equal-height aligned metrics row
        item(key = "dash_metrics", contentType = "metrics") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    label = "ACTIVE APPS",
                    value = "$enabledCount / ${state.repos.size}",
                    onClick = onGoToApps
                )
                StatCard(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    label = "AUTO CYCLE",
                    value = if (state.settings.autoScheduleEnabled) {
                        "Day ${state.settings.scheduleDayOfMonth}"
                    } else "Manual",
                    onClick = onGoToConfig
                )
            }
        }

        // Primary one-tap action card
        item(key = "dash_action", contentType = "action") {
            val interactionSource = remember { MutableInteractionSource() }
            val pressed by interactionSource.collectIsPressedAsState()
            val scale by animateFloatAsState(
                targetValue = if (pressed) 0.985f else 1f,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "btnScale"
            )

            ObsidianCard {
                Text(
                    text = "One-Tap Monthly Patch",
                    color = CrispWhite,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Pushes a clean security & optimization patch release to all enabled GitHub app repos without changing core code.",
                    color = SoftGrey,
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )
                Spacer(Modifier.height(16.dp))

                Button(
                    onClick = onRunAll,
                    enabled = !state.isPatchingBatch && enabledCount > 0 && isConnected,
                    interactionSource = interactionSource,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        },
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
                        Text("Patching Apps...", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.RocketLaunch,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (enabledCount > 0) "Patch $enabledCount Apps Now" else "Add Apps First",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                AnimatedVisibility(
                    visible = !isConnected,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Text(
                        text = "Link your GitHub token in Config to unlock patching.",
                        color = AccentAmber,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 10.dp)
                    )
                }
            }
        }

        // Smooth live progress feed
        if (state.liveProgress.isNotEmpty()) {
            item(key = "dash_progress", contentType = "progress") {
                ObsidianCard {
                    val doneCount = state.liveProgress.count { it.isDone }
                    val targetFraction = if (state.liveProgress.isEmpty()) 0f
                    else doneCount.toFloat() / state.liveProgress.size.toFloat()
                    val animatedProgress by animateFloatAsState(
                        targetValue = targetFraction,
                        animationSpec = tween(260, easing = FastOutSlowInEasing),
                        label = "batchProgress"
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "LIVE EXECUTION",
                            color = MutedGrey,
                            fontSize = 11.sp,
                            letterSpacing = 1.6.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "$doneCount / ${state.liveProgress.size}",
                            color = CrispWhite,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = CrispWhite,
                        trackColor = ObsidianBorder
                    )
                    Spacer(Modifier.height(12.dp))

                    state.liveProgress.forEachIndexed { idx, item ->
                        if (idx > 0) {
                            HorizontalDivider(
                                color = ObsidianBorderSubtle,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.displayName,
                                    color = CrispWhite,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(2.dp))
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
                            Spacer(Modifier.width(12.dp))
                            Box(
                                modifier = Modifier.size(22.dp),
                                contentAlignment = Alignment.Center
                            ) {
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
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Patch Note Preview card
        item(key = "dash_preview", contentType = "preview") {
            ObsidianCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "PATCH NOTE PREVIEW",
                            color = MutedGrey,
                            fontSize = 11.sp,
                            letterSpacing = 1.6.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = state.settings.patchStyle.label,
                            color = SoftGrey,
                            fontSize = 12.sp
                        )
                    }
                    Surface(
                        color = ObsidianSurfaceElevated,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, ObsidianBorder),
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .clickable { onShufflePreview() }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Shuffle preview",
                                tint = CrispWhite,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ObsidianBg)
                        .border(1.dp, ObsidianBorderSubtle, RoundedCornerShape(12.dp))
                        .padding(14.dp)
                ) {
                    AnimatedContent(
                        targetState = state.previewNotes,
                        transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                        label = "previewText"
                    ) { previewText ->
                        Text(
                            text = previewText,
                            color = Color(0xFFD1D5DB),
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            lineHeight = 18.sp
                        )
                    }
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
        contentPadding = PaddingValues(
            start = ScreenHorizontalPadding,
            end = ScreenHorizontalPadding,
            top = ScreenTopPadding,
            bottom = ScreenBottomClearance
        ),
        verticalArrangement = Arrangement.spacedBy(SectionSpacing)
    ) {
        item(key = "apps_header", contentType = "header") {
            ScreenHeader(
                overline = "REPOSITORIES",
                title = "${state.repos.size} Managed Apps"
            )
        }

        // Balanced full-width 50/50 action bar so buttons never crowd the header
        item(key = "apps_actions", contentType = "actions") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        onFetchRemote()
                        showImportSheet = true
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ObsidianBorder),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CloudDownload,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp),
                        tint = CrispWhite
                    )
                    Spacer(Modifier.width(7.dp))
                    Text("Import GitHub", color = CrispWhite, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
                Button(
                    onClick = { showManualDialog = true },
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CrispWhite, contentColor = ObsidianBg),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Add Repo", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        if (state.repos.isEmpty()) {
            item(key = "apps_empty", contentType = "empty") {
                ObsidianCard {
                    Text(
                        text = "No apps added yet",
                        color = CrispWhite,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Tap Import GitHub to pull all your repositories automatically, or tap Add Repo to enter one manually.",
                        color = SoftGrey,
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    )
                }
            }
        } else {
            items(state.repos, key = { it.id }, contentType = { "repo_card" }) { repo ->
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
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${repo.fullName}  •  ${repo.defaultBranch}",
                    color = MutedGrey,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(12.dp))
            Switch(
                checked = repo.enabled,
                onCheckedChange = onToggle,
                colors = obsidianSwitchColors()
            )
        }

        Spacer(Modifier.height(12.dp))
        HorizontalDivider(color = ObsidianBorderSubtle)
        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = repo.patchMode.label,
                    color = SoftGrey,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (repo.lastKnownTag.isNotBlank()) "Latest: ${repo.lastKnownTag}" else "Not patched yet",
                    color = MutedGrey,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = ObsidianSurfaceElevated,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, ObsidianBorder),
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onEdit() }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Configure",
                            tint = SoftGrey,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
                OutlinedButton(
                    onClick = onPatchNow,
                    enabled = !isBusy,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, ObsidianBorder),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = if (isBusy) MutedGrey else CrispWhite,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Patch",
                        color = if (isBusy) MutedGrey else CrispWhite,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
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
    val formatter = remember { SimpleDateFormat("dd MMM yyyy  •  hh:mm a", Locale.US) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = ScreenHorizontalPadding,
            end = ScreenHorizontalPadding,
            top = ScreenTopPadding,
            bottom = ScreenBottomClearance
        ),
        verticalArrangement = Arrangement.spacedBy(SectionSpacing)
    ) {
        item(key = "logs_header", contentType = "header") {
            ScreenHeader(
                overline = "ACTIVITY",
                title = "Patch History",
                trailing = if (logs.isNotEmpty()) {
                    {
                        Surface(
                            color = ObsidianSurfaceElevated,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, ObsidianBorder),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { onClear() }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = null,
                                    tint = SoftGrey,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text("Clear", color = SoftGrey, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                } else null
            )
        }

        if (logs.isEmpty()) {
            item(key = "logs_empty", contentType = "empty") {
                ObsidianCard {
                    Text(
                        text = "No patch runs yet",
                        color = CrispWhite,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Every manual and scheduled monthly patch release will be logged here.",
                        color = SoftGrey,
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    )
                }
            }
        } else {
            items(logs, key = { it.id }, contentType = { "log_card" }) { log ->
                LogEntryCard(log = log, formattedTime = formatter.format(Date(log.timestamp)))
            }
        }
    }
}

@Composable
private fun LogEntryCard(
    log: PatchLogEntry,
    formattedTime: String
) {
    var expanded by remember(log.id) { mutableStateOf(false) }
    val hasNotes = log.notes.isNotBlank()

    ObsidianCard(
        onClick = if (hasNotes) {
            { expanded = !expanded }
        } else null
    ) {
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
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = log.repoFullName,
                    color = MutedGrey,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(10.dp))
            StatusPill(
                text = if (log.success) log.tagCreated else "Failed",
                dotColor = if (log.success) AccentGreen else AccentRed,
                onClick = if (hasNotes) {
                    { expanded = !expanded }
                } else null
            )
        }

        Spacer(Modifier.height(10.dp))
        Text(
            text = log.summary,
            color = if (log.success) SoftGrey else AccentRed,
            fontSize = 12.sp,
            lineHeight = 17.sp
        )
        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = formattedTime,
                color = MutedGrey,
                fontSize = 11.sp
            )
            if (hasNotes) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = if (expanded) "Hide notes" else "View notes",
                        color = SoftGrey,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Icon(
                        imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = SoftGrey,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = expanded && hasNotes,
            enter = fadeIn(tween(180)) + expandVertically(tween(220)),
            exit = fadeOut(tween(120)) + shrinkVertically(tween(180))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ObsidianBg)
                    .border(1.dp, ObsidianBorderSubtle, RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Text(
                    text = log.notes,
                    color = Color(0xFFD1D5DB),
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    lineHeight = 16.sp
                )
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
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        contentPadding = PaddingValues(
            start = ScreenHorizontalPadding,
            end = ScreenHorizontalPadding,
            top = ScreenTopPadding,
            bottom = ScreenBottomClearance
        ),
        verticalArrangement = Arrangement.spacedBy(SectionSpacing)
    ) {
        item(key = "cfg_header", contentType = "header") {
            ScreenHeader(
                overline = "CONFIGURATION",
                title = "Settings"
            )
        }

        // GitHub Token Card
        item(key = "cfg_token", contentType = "token") {
            ObsidianCard {
                Text(
                    text = "GitHub Personal Access Token",
                    color = CrispWhite,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    text = "Stored strictly on your phone. Use a Fine-grained token (Contents: Read & Write) or Classic token with 'repo' scope.",
                    color = SoftGrey,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
                Spacer(Modifier.height(14.dp))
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
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { onSaveToken(tokenInput) },
                    enabled = !state.isVerifyingToken && tokenInput.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrispWhite,
                        contentColor = ObsidianBg,
                        disabledContainerColor = ObsidianSurfaceElevated,
                        disabledContentColor = MutedGrey
                    )
                ) {
                    if (state.isVerifyingToken) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = CrispWhite)
                        Spacer(Modifier.width(8.dp))
                        Text("Verifying...", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    } else {
                        Text("Save & Verify Connection", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Monthly Auto Schedule Card
        item(key = "cfg_schedule", contentType = "schedule") {
            ObsidianCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            color = ObsidianSurfaceElevated,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, ObsidianBorder),
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = CrispWhite,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Auto-Patch Every Month",
                                color = CrispWhite,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "Runs silently via Android WorkManager",
                                color = SoftGrey,
                                fontSize = 11.sp
                            )
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Switch(
                        checked = state.settings.autoScheduleEnabled,
                        onCheckedChange = onToggleAuto,
                        colors = obsidianSwitchColors()
                    )
                }

                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = ObsidianBorderSubtle)
                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Monthly Run Day",
                        color = SoftGrey,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Surface(
                        color = ObsidianSurfaceElevated,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, ObsidianBorder)
                    ) {
                        Text(
                            text = "Day ${state.settings.scheduleDayOfMonth}",
                            color = CrispWhite,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Slider(
                    value = state.settings.scheduleDayOfMonth.toFloat(),
                    onValueChange = { onChangeDay(it.toInt()) },
                    valueRange = 1f..28f,
                    colors = SliderDefaults.colors(
                        thumbColor = CrispWhite,
                        activeTrackColor = CrispWhite,
                        inactiveTrackColor = ObsidianBorder,
                        activeTickColor = Color.Transparent,
                        inactiveTickColor = Color.Transparent
                    )
                )
            }
        }

        // Patch Text Style Card
        item(key = "cfg_style", contentType = "style") {
            ObsidianCard {
                Text(
                    text = "Monthly Patch Text Style",
                    color = CrispWhite,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(12.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PatchStyle.entries.forEach { style ->
                        val selected = state.settings.patchStyle == style
                        val borderColor by animateColorAsState(
                            targetValue = if (selected) CrispWhite else ObsidianBorder,
                            animationSpec = tween(180),
                            label = "styleBorder"
                        )
                        val rowBg by animateColorAsState(
                            targetValue = if (selected) ObsidianSurfaceElevated else ObsidianBg,
                            animationSpec = tween(180),
                            label = "styleBg"
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(rowBg)
                                .border(1.dp, borderColor, RoundedCornerShape(12.dp))
                                .clickable { onChangeStyle(style) }
                                .padding(horizontal = 14.dp),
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
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = CrispWhite,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }
                }

                AnimatedVisibility(
                    visible = state.settings.patchStyle == PatchStyle.CUSTOM,
                    enter = fadeIn(tween(180)) + expandVertically(tween(220)),
                    exit = fadeOut(tween(120)) + shrinkVertically(tween(180))
                ) {
                    OutlinedTextField(
                        value = customInput,
                        onValueChange = {
                            customInput = it
                            onChangeCustomTemplate(it)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                            .height(124.dp),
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
        val filtered = remoteRepos.filter {
            search.isBlank() || it.repoName.contains(search, ignoreCase = true)
        }
        val selectableFiltered = filtered.filterNot { alreadyAdded.contains(it.fullName.lowercase()) }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Import From GitHub",
                    color = CrispWhite,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                if (!isLoading && selectableFiltered.isNotEmpty()) {
                    val allPicked = selectableFiltered.all { item -> selected.any { it.fullName == item.fullName } }
                    TextButton(
                        onClick = {
                            if (allPicked) {
                                selected.clear()
                            } else {
                                selectableFiltered.forEach { item ->
                                    if (selected.none { it.fullName == item.fullName }) {
                                        selected.add(item)
                                    }
                                }
                            }
                        }
                    ) {
                        Text(
                            text = if (allPicked) "Clear All" else "Select All",
                            color = CrispWhite,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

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
            Spacer(Modifier.height(12.dp))

            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = CrispWhite, strokeWidth = 2.5.dp)
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(310.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filtered, key = { it.fullName }) { item ->
                        val isExisting = alreadyAdded.contains(item.fullName.lowercase())
                        val isChecked = isExisting || selected.any { it.fullName == item.fullName }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(ObsidianSurfaceElevated)
                                .border(
                                    width = 1.dp,
                                    color = if (isChecked && !isExisting) CrispWhite.copy(alpha = 0.5f) else ObsidianBorderSubtle,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable(enabled = !isExisting) {
                                    if (selected.any { it.fullName == item.fullName }) {
                                        selected.removeAll { it.fullName == item.fullName }
                                    } else {
                                        selected.add(item)
                                    }
                                }
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isChecked,
                                enabled = !isExisting,
                                colors = CheckboxDefaults.colors(
                                    checkedColor = CrispWhite,
                                    checkmarkColor = ObsidianBg,
                                    uncheckedColor = SoftGrey,
                                    disabledCheckedColor = MutedGrey
                                ),
                                onCheckedChange = { checked ->
                                    if (!isExisting) {
                                        if (checked) selected.add(item)
                                        else selected.removeAll { it.fullName == item.fullName }
                                    }
                                }
                            )
                            Spacer(Modifier.width(4.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.repoName,
                                    color = if (isExisting) MutedGrey else CrispWhite,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(2.dp))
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

            Spacer(Modifier.height(14.dp))
            Button(
                onClick = { onConfirm(selected.toList()) },
                enabled = selected.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CrispWhite,
                    contentColor = ObsidianBg,
                    disabledContainerColor = ObsidianSurfaceElevated,
                    disabledContentColor = MutedGrey
                )
            ) {
                Text("Add ${selected.size} Selected Repos", fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(14.dp))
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
        shape = RoundedCornerShape(20.dp),
        title = { Text("Add GitHub App Repo", fontSize = 18.sp, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = owner,
                    onValueChange = { owner = it },
                    label = { Text("GitHub Username / Owner") },
                    singleLine = true,
                    colors = obsidianFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = repoName,
                    onValueChange = { repoName = it },
                    label = { Text("Repository Name") },
                    singleLine = true,
                    colors = obsidianFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it },
                    label = { Text("App Display Name (optional)") },
                    singleLine = true,
                    colors = obsidianFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = branch,
                    onValueChange = { branch = it },
                    label = { Text("Default Branch") },
                    singleLine = true,
                    colors = obsidianFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(owner, repoName, displayName, branch) },
                enabled = owner.isNotBlank() && repoName.isNotBlank(),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CrispWhite, contentColor = ObsidianBg)
            ) {
                Text("Add", fontWeight = FontWeight.SemiBold)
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
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = "Configure ${repo.repoName}",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it },
                    label = { Text("App Name") },
                    singleLine = true,
                    colors = obsidianFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = branch,
                    onValueChange = { branch = it },
                    label = { Text("Branch") },
                    singleLine = true,
                    colors = obsidianFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = workflowFile,
                    onValueChange = { workflowFile = it },
                    label = { Text("Workflow file (optional, e.g. build.yml)") },
                    singleLine = true,
                    colors = obsidianFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(2.dp))
                Text("Patch Mode", color = CrispWhite, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                PatchMode.entries.forEach { mode ->
                    val isSelected = mode == selectedMode
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) ObsidianSurfaceElevated else ObsidianBg)
                            .border(1.dp, if (isSelected) CrispWhite else ObsidianBorder, RoundedCornerShape(12.dp))
                            .clickable { selectedMode = mode }
                            .padding(12.dp)
                    ) {
                        Text(mode.label, color = CrispWhite, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(2.dp))
                        Text(mode.shortDesc, color = MutedGrey, fontSize = 11.sp, lineHeight = 15.sp)
                    }
                }
                TextButton(
                    onClick = onDelete,
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = AccentRed, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Remove Repository", color = AccentRed, fontSize = 12.sp, fontWeight = FontWeight.Medium)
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
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CrispWhite, contentColor = ObsidianBg)
            ) {
                Text("Save", fontWeight = FontWeight.SemiBold)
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
private fun ObsidianCard(
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val cardModifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(18.dp))
        .let { base -> if (onClick != null) base.clickable { onClick() } else base }

    Surface(
        modifier = cardModifier,
        color = ObsidianSurface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, ObsidianBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
                .padding(16.dp),
            content = content
        )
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
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() },
        color = ObsidianSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, ObsidianBorder)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    color = MutedGrey,
                    fontSize = 10.sp,
                    letterSpacing = 1.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = MutedGrey,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = value,
                color = CrispWhite,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun StatusPill(
    text: String,
    dotColor: Color,
    onClick: (() -> Unit)? = null
) {
    val pillModifier = Modifier
        .clip(RoundedCornerShape(50))
        .let { base -> if (onClick != null) base.clickable { onClick() } else base }

    Surface(
        modifier = pillModifier,
        color = ObsidianSurfaceElevated,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, ObsidianBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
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
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun obsidianSwitchColors() = SwitchDefaults.colors(
    checkedThumbColor = ObsidianBg,
    checkedTrackColor = CrispWhite,
    checkedBorderColor = CrispWhite,
    uncheckedThumbColor = SoftGrey,
    uncheckedTrackColor = ObsidianSurfaceElevated,
    uncheckedBorderColor = ObsidianBorder
)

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
