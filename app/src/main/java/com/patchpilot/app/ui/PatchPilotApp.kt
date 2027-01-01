@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)

package com.patchpilot.app.ui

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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import com.patchpilot.app.data.ManagedRepo
import com.patchpilot.app.data.PatchLogEntry
import com.patchpilot.app.data.PatchMode
import com.patchpilot.app.data.PatchStyle
import com.patchpilot.app.data.RemoteRepoItem
import com.patchpilot.app.data.ScheduleFrequency
import com.patchpilot.app.security.TokenVault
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
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class NavTab(val label: String, val icon: ImageVector) {
    CONTROL("Control", Icons.Rounded.Home),
    APPS("Apps", Icons.Rounded.Apps),
    LOGS("Audit", Icons.Rounded.History),
    CONFIG("Config", Icons.Rounded.Settings)
}

private val ScreenHorizontalPadding = 20.dp
private val ScreenTopPadding = 14.dp
private val ScreenBottomClearance = 114.dp
private val SectionSpacing = 14.dp

@Composable
fun PatchPilotApp(
    isLocked: Boolean,
    onRequestUnlock: () -> Unit,
    onScreenPrivacyChanged: (Boolean) -> Unit,
    onAppLockChanged: (Boolean) -> Unit,
    vm: MainViewModel = viewModel()
) {
    val state by vm.uiState.collectAsState()
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { NavTab.entries.size })
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val haptics = LocalHapticFeedback.current
    val lifecycleOwner = LocalLifecycleOwner.current

    fun navigateTo(tab: NavTab) {
        if (pagerState.targetPage != tab.ordinal) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        scope.launch {
            pagerState.animateScrollToPage(
                page = tab.ordinal,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
    }

    LaunchedEffect(state.settings.screenPrivacyEnabled) {
        onScreenPrivacyChanged(state.settings.screenPrivacyEnabled)
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                vm.refreshDailyStateIfNeeded()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            vm.clearSnackbar()
        }
    }

    if (isLocked) {
        AppLockScreen(onUnlock = onRequestUnlock)
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .statusBarsPadding()
    ) {
        HorizontalPager(
            state = pagerState,
            beyondBoundsPageCount = 3,
            key = { index -> NavTab.entries[index].name },
            modifier = Modifier.fillMaxSize()
        ) { pageIndex ->
            when (NavTab.entries[pageIndex]) {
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
                    onGoToApps = { navigateTo(NavTab.APPS) },
                    onGoToConfig = { navigateTo(NavTab.CONFIG) }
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
                    onRevokeToken = { vm.revokeLocalToken() },
                    onToggleAuto = { vm.toggleAutoSchedule(it) },
                    onChangeFrequency = { vm.updateScheduleFrequency(it) },
                    onChangeDay = { vm.updateScheduleDay(it) },
                    onChangeStyle = { vm.updatePatchStyle(it) },
                    onChangeCustomTemplate = { vm.updateCustomNotesTemplate(it) },
                    onToggleGlobalCarryApk = { vm.toggleGlobalCarryOverApk(it) },
                    onToggleAppLock = { enabled ->
                        vm.toggleAppLock(enabled)
                        onAppLockChanged(enabled)
                    },
                    onToggleScreenPrivacy = { vm.toggleScreenPrivacy(it) }
                )
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(14.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(ObsidianBg, Color.Transparent)
                    )
                )
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(114.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            ObsidianBg.copy(alpha = 0.88f),
                            ObsidianBg
                        )
                    )
                )
        )

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 86.dp)
        ) { data ->
            Snackbar(
                snackbarData = data,
                containerColor = ObsidianSurfaceElevated,
                contentColor = CrispWhite,
                shape = RoundedCornerShape(14.dp)
            )
        }

        FluidCapsuleNavBar(
            pagerState = pagerState,
            onSelect = { tab -> navigateTo(tab) },
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun FluidCapsuleNavBar(
    pagerState: PagerState,
    onSelect: (NavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = NavTab.entries
    val density = LocalDensity.current
    val activeIndex by remember {
        derivedStateOf { pagerState.currentPage }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .clip(RoundedCornerShape(30.dp))
                .background(ObsidianSurfaceElevated.copy(alpha = 0.96f))
                .border(1.dp, ObsidianBorder, RoundedCornerShape(30.dp))
                .padding(5.dp)
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val slotWidth = maxWidth / tabs.size
                val slotWidthPx = with(density) { slotWidth.toPx() }

                Box(
                    modifier = Modifier
                        .width(slotWidth)
                        .fillMaxHeight()
                        .graphicsLayer {
                            val exactPage = (pagerState.currentPage + pagerState.currentPageOffsetFraction)
                                .coerceIn(0f, (tabs.size - 1).toFloat())
                            translationX = exactPage * slotWidthPx
                        }
                        .clip(RoundedCornerShape(25.dp))
                        .background(CrispWhite)
                )

                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tabs.forEachIndexed { index, tab ->
                        val isSelected = activeIndex == index
                        val tint by animateColorAsState(
                            targetValue = if (isSelected) ObsidianBg else SoftGrey,
                            animationSpec = tween(150, easing = FastOutSlowInEasing),
                            label = "navTint_$index"
                        )

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(25.dp))
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { onSelect(tab) },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label,
                                tint = tint,
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = tab.label,
                                color = tint,
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppLockScreen(onUnlock: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .padding(28.dp),
        contentAlignment = Alignment.Center
    ) {
        ObsidianCard {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    color = ObsidianSurfaceElevated,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, ObsidianBorder),
                    modifier = Modifier.size(60.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Locked",
                            tint = CrispWhite,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "PatchPilot Locked",
                    color = CrispWhite,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Authenticate with biometrics or device PIN to access your release console.",
                    color = SoftGrey,
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )
                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = onUnlock,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CrispWhite, contentColor = ObsidianBg)
                ) {
                    Icon(Icons.Rounded.Fingerprint, contentDescription = null, modifier = Modifier.size(19.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Authenticate",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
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
                maxLines = 1,
                softWrap = false
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = title,
                color = CrispWhite,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false,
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
private fun DashboardScreen(
    state: MainUiState,
    onRunAll: () -> Unit,
    onShufflePreview: () -> Unit,
    onGoToApps: () -> Unit,
    onGoToConfig: () -> Unit
) {
    val enabledCount = state.repos.count { it.enabled }
    val isConnected = state.settings.githubToken.isNotBlank()
    var showRawMarkdown by remember { mutableStateOf(false) }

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
                overline = "RELEASE CONSOLE",
                title = state.activeDisplayDate,
                trailing = {
                    StatusPill(
                        text = if (isConnected) {
                            "@${state.settings.githubUsername.ifBlank { "linked" }}"
                        } else "Unlinked",
                        dotColor = if (isConnected) AccentGreen else AccentAmber,
                        onClick = onGoToConfig
                    )
                }
            )
        }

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
                    label = "ACTIVE REPOS",
                    value = "$enabledCount / ${state.repos.size}",
                    onClick = onGoToApps
                )
                StatCard(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    label = "APK CARRY-OVER",
                    value = if (state.settings.globalCarryOverApk) "Active" else "Off",
                    onClick = onGoToConfig
                )
            }
        }

        item(key = "dash_action", contentType = "action") {
            val interactionSource = remember { MutableInteractionSource() }
            val pressed by interactionSource.collectIsPressedAsState()
            val scale by animateFloatAsState(
                targetValue = if (pressed) 0.985f else 1f,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "btnScale"
            )

            val deployLabel = when {
                enabledCount <= 0 -> "Add Repositories First"
                enabledCount == 1 -> "Publish Patch to 1 Repository"
                else -> "Publish Patch to $enabledCount Repositories"
            }

            ObsidianCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Release Dispatch",
                        color = CrispWhite,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(ObsidianSurfaceElevated)
                            .border(1.dp, ObsidianBorder, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = state.activeDateIso,
                            color = SoftGrey,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (state.settings.globalCarryOverApk) {
                        "Publishes versioned security releases and carries over each app's latest APK automatically — zero repo edits required."
                    } else {
                        "Publishes versioned security and stability releases across all active GitHub repositories without altering core source code."
                    },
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
                        Text(
                            text = "Publishing Releases...",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.RocketLaunch,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = deployLabel,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (!isConnected) {
                    Text(
                        text = "Configure your encrypted GitHub token in Config to authorize releases.",
                        color = AccentAmber,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 10.dp)
                    )
                }
            }
        }

        if (state.liveProgress.isNotEmpty()) {
            item(key = "dash_progress", contentType = "progress") {
                ObsidianCard {
                    val doneCount = state.liveProgress.count { it.isDone }
                    val targetFraction = if (state.liveProgress.isEmpty()) 0f
                    else doneCount.toFloat() / state.liveProgress.size.toFloat()
                    val animatedProgress by animateFloatAsState(
                        targetValue = targetFraction,
                        animationSpec = tween(220, easing = FastOutSlowInEasing),
                        label = "batchProgress"
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "DEPLOYMENT PIPELINE",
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

        item(key = "dash_preview", contentType = "preview") {
            ObsidianCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "DAILY RELEASE BULLETIN",
                            color = MutedGrey,
                            fontSize = 11.sp,
                            letterSpacing = 1.6.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = state.settings.patchStyle.label,
                            color = SoftGrey,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .height(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(ObsidianSurfaceElevated)
                                .border(1.dp, ObsidianBorder, RoundedCornerShape(10.dp))
                                .clickable { showRawMarkdown = !showRawMarkdown }
                                .padding(horizontal = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (showRawMarkdown) "Formatted" else "Markdown",
                                color = CrispWhite,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(ObsidianSurfaceElevated)
                                .border(1.dp, ObsidianBorder, CircleShape)
                                .clickable { onShufflePreview() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Regenerate bulletin",
                                tint = CrispWhite,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(ObsidianBg)
                        .border(1.dp, ObsidianBorderSubtle, RoundedCornerShape(14.dp))
                        .padding(14.dp)
                ) {
                    val model = state.preview
                    if (showRawMarkdown) {
                        Text(
                            text = model.markdown,
                            color = Color(0xFFD1D5DB),
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            lineHeight = 17.sp
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = model.headline,
                                color = CrispWhite,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = 19.sp
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MetaTag(
                                    label = "PATCH",
                                    value = model.patchLevelDate,
                                    modifier = Modifier.weight(1f)
                                )
                                MetaTag(
                                    label = "ADVISORY",
                                    value = model.advisoryId,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            HorizontalDivider(color = ObsidianBorderSubtle)

                            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                model.highlights.forEach { bullet ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .padding(top = 7.dp)
                                                .size(5.dp)
                                                .clip(CircleShape)
                                                .background(SoftGrey)
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Text(
                                            text = bullet,
                                            color = Color(0xFFD6DAE3),
                                            fontSize = 12.sp,
                                            lineHeight = 18.sp,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }

                            Text(
                                text = model.footerNote,
                                color = MutedGrey,
                                fontSize = 11.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetaTag(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(ObsidianSurface)
            .border(1.dp, ObsidianBorderSubtle, RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 7.dp)
    ) {
        Text(
            text = label,
            color = MutedGrey,
            fontSize = 9.sp,
            letterSpacing = 1.2.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            softWrap = false
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            color = CrispWhite,
            fontSize = 12.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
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

    val countTitle = if (state.repos.size == 1) "1 Repository" else "${state.repos.size} Repositories"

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
                overline = "PORTFOLIO",
                title = countTitle
            )
        }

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
                        .height(48.dp),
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
                    Text(
                        text = "Import",
                        color = CrispWhite,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        softWrap = false
                    )
                }
                Button(
                    onClick = { showManualDialog = true },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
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
                    Text(
                        text = "Add Manual",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        if (state.repos.isEmpty()) {
            item(key = "apps_empty", contentType = "empty") {
                ObsidianCard {
                    Text(
                        text = "No repositories configured",
                        color = CrispWhite,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Select Import to load repositories directly from your GitHub account, or Add Manual to register an owner/repository pair.",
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
                    globalCarryOver = state.settings.globalCarryOverApk,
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
    globalCarryOver: Boolean,
    isBusy: Boolean,
    onToggle: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onPatchNow: () -> Unit
) {
    val carryActive = globalCarryOver && repo.carryOverApk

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
                    text = buildString {
                        append(repo.patchMode.label)
                        if (carryActive) append(" • APK Carry")
                    },
                    color = SoftGrey,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (repo.lastKnownTag.isNotBlank()) "Latest: ${repo.lastKnownTag}" else "No release published yet",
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
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(ObsidianSurfaceElevated)
                        .border(1.dp, ObsidianBorder, RoundedCornerShape(10.dp))
                        .clickable { onEdit() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = "Configure repository",
                        tint = SoftGrey,
                        modifier = Modifier.size(17.dp)
                    )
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
                        text = "Publish",
                        color = if (isBusy) MutedGrey else CrispWhite,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        softWrap = false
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
                overline = "TELEMETRY",
                title = "Audit History",
                trailing = if (logs.isNotEmpty()) {
                    {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(ObsidianSurfaceElevated)
                                .border(1.dp, ObsidianBorder, RoundedCornerShape(50))
                                .clickable { onClear() }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = null,
                                    tint = SoftGrey,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "Clear",
                                    color = SoftGrey,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    softWrap = false
                                )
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
                        text = "No release activity recorded",
                        color = CrispWhite,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Manual and scheduled release dispatches will appear here with full timestamps and changelogs.",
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
        animateResize = true,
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
                        text = if (expanded) "Hide bulletin" else "View bulletin",
                        color = SoftGrey,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        softWrap = false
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
            enter = fadeIn(tween(150)) + expandVertically(tween(180)),
            exit = fadeOut(tween(100)) + shrinkVertically(tween(150))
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
    onRevokeToken: () -> Unit,
    onToggleAuto: (Boolean) -> Unit,
    onChangeFrequency: (ScheduleFrequency) -> Unit,
    onChangeDay: (Int) -> Unit,
    onChangeStyle: (PatchStyle) -> Unit,
    onChangeCustomTemplate: (String) -> Unit,
    onToggleGlobalCarryApk: (Boolean) -> Unit,
    onToggleAppLock: (Boolean) -> Unit,
    onToggleScreenPrivacy: (Boolean) -> Unit
) {
    var tokenInput by remember { mutableStateOf("") }
    var showToken by remember { mutableStateOf(false) }
    var customInput by remember(state.settings.customNotesTemplate) { mutableStateOf(state.settings.customNotesTemplate) }
    val hasStoredToken = state.settings.githubToken.isNotBlank()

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
                overline = "SECURITY & CONFIG",
                title = "Settings"
            )
        }

        // Encrypted GitHub Vault Card
        item(key = "cfg_token", contentType = "token") {
            ObsidianCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = if (hasStoredToken) AccentGreen else CrispWhite,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "GitHub Token Vault",
                            color = CrispWhite,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(ObsidianSurfaceElevated)
                            .border(1.dp, ObsidianBorder, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "AES-256-GCM",
                            color = SoftGrey,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (hasStoredToken) {
                        "Active encrypted credential: ${TokenVault.maskToken(state.settings.githubToken)} (@${state.settings.githubUsername.ifBlank { "verified" }})"
                    } else {
                        "Encrypted at rest with Android Keystore hardware keys. Never transmitted outside api.github.com."
                    },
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
                    placeholder = {
                        Text(
                            text = if (hasStoredToken) "Paste new token to rotate..." else "ghp_xxxxxxxxxxxxxxxxxxxx",
                            color = MutedGrey,
                            fontSize = 13.sp
                        )
                    },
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            onSaveToken(tokenInput)
                            tokenInput = ""
                        },
                        enabled = !state.isVerifyingToken && tokenInput.isNotBlank(),
                        modifier = Modifier
                            .weight(1f)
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
                            Text("Verifying...", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                        } else {
                            Text(
                                text = if (hasStoredToken) "Rotate Token" else "Encrypt & Verify",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    if (hasStoredToken) {
                        OutlinedButton(
                            onClick = onRevokeToken,
                            modifier = Modifier.height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, AccentRed.copy(alpha = 0.55f)),
                            contentPadding = PaddingValues(horizontal = 14.dp)
                        ) {
                            Text(
                                text = "Erase",
                                color = AccentRed,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }

        // Automatic APK Carry-Over Card (Zero Repo Edits Needed!)
        item(key = "cfg_apk_carry", contentType = "apk_carry") {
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
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(ObsidianSurfaceElevated)
                                .border(1.dp, ObsidianBorder, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Android,
                                contentDescription = null,
                                tint = CrispWhite,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Carry Over Previous APK",
                                color = CrispWhite,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "Auto-attaches last APK to every new patch release",
                                color = SoftGrey,
                                fontSize = 11.sp,
                                lineHeight = 15.sp
                            )
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Switch(
                        checked = state.settings.globalCarryOverApk,
                        onCheckedChange = onToggleGlobalCarryApk,
                        colors = obsidianSwitchColors()
                    )
                }
            }
        }

        // Device Security Card
        item(key = "cfg_security", contentType = "security") {
            ObsidianCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Security,
                        contentDescription = null,
                        tint = CrispWhite,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Device Security",
                        color = CrispWhite,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(Modifier.height(14.dp))

                SecurityToggleRow(
                    title = "Biometric / PIN App Lock",
                    subtitle = "Require device authentication whenever PatchPilot opens",
                    checked = state.settings.appLockEnabled,
                    onCheckedChange = onToggleAppLock
                )

                HorizontalDivider(
                    color = ObsidianBorderSubtle,
                    modifier = Modifier.padding(vertical = 12.dp)
                )

                SecurityToggleRow(
                    title = "Screen Capture Protection",
                    subtitle = "Block screenshots, screen recordings & app-switcher previews",
                    checked = state.settings.screenPrivacyEnabled,
                    onCheckedChange = onToggleScreenPrivacy
                )
            }
        }

        // Auto Release Schedule Card
        item(key = "cfg_schedule", contentType = "schedule") {
            ObsidianCard(animateResize = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(ObsidianSurfaceElevated)
                                .border(1.dp, ObsidianBorder, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = CrispWhite,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Auto Release",
                                color = CrispWhite,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "Background sync via WorkManager",
                                color = SoftGrey,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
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
                Spacer(Modifier.height(14.dp))

                Text(
                    text = "Update Cadence",
                    color = SoftGrey,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ObsidianBg)
                        .border(1.dp, ObsidianBorder, RoundedCornerShape(12.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ScheduleFrequency.entries.forEach { freq ->
                        val isSelected = state.settings.scheduleFrequency == freq
                        val bg by animateColorAsState(
                            targetValue = if (isSelected) CrispWhite else Color.Transparent,
                            animationSpec = tween(150),
                            label = "freqBg_${freq.name}"
                        )
                        val fg by animateColorAsState(
                            targetValue = if (isSelected) ObsidianBg else SoftGrey,
                            animationSpec = tween(150),
                            label = "freqFg_${freq.name}"
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(bg)
                                .clickable { onChangeFrequency(freq) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = freq.label,
                                color = fg,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                AnimatedVisibility(
                    visible = state.settings.scheduleFrequency == ScheduleFrequency.MONTHLY,
                    enter = fadeIn(tween(150)) + expandVertically(tween(180)),
                    exit = fadeOut(tween(100)) + shrinkVertically(tween(150))
                ) {
                    Column(modifier = Modifier.padding(top = 14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Monthly Execution Day",
                                color = SoftGrey,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ObsidianSurfaceElevated)
                                    .border(1.dp, ObsidianBorder, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "Day ${state.settings.scheduleDayOfMonth}",
                                    color = CrispWhite,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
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
            }
        }

        // Release Bulletin Format Card
        item(key = "cfg_style", contentType = "style") {
            ObsidianCard(animateResize = true) {
                Text(
                    text = "Release Bulletin Format",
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
                            animationSpec = tween(150),
                            label = "styleBorder_${style.name}"
                        )
                        val rowBg by animateColorAsState(
                            targetValue = if (selected) ObsidianSurfaceElevated else ObsidianBg,
                            animationSpec = tween(150),
                            label = "styleBg_${style.name}"
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(rowBg)
                                .border(1.dp, borderColor, RoundedCornerShape(12.dp))
                                .clickable { onChangeStyle(style) }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = style.label,
                                    color = if (selected) CrispWhite else SoftGrey,
                                    fontSize = 13.sp,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = style.subtitle,
                                    color = MutedGrey,
                                    fontSize = 11.sp
                                )
                            }
                            if (selected) {
                                Spacer(Modifier.width(10.dp))
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = CrispWhite,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                AnimatedVisibility(
                    visible = state.settings.patchStyle == PatchStyle.CUSTOM,
                    enter = fadeIn(tween(150)) + expandVertically(tween(180)),
                    exit = fadeOut(tween(100)) + shrinkVertically(tween(150))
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
                                "Placeholders: {{APP}}, {{VERSION}}, {{DATE}}, {{MONTH}}, {{ADVISORY}}",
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
private fun SecurityToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = CrispWhite,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = SoftGrey,
                fontSize = 11.sp,
                lineHeight = 16.sp
            )
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = obsidianSwitchColors()
        )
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
                    text = "Import Repositories",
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
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false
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
                placeholder = { Text("Filter repositories...", color = MutedGrey, fontSize = 13.sp) },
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
                                        if (isExisting) append(" • Added")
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
            val btnLabel = if (selected.size == 1) "Import 1 Repository" else "Import ${selected.size} Repositories"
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
                Text(
                    text = btnLabel,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    softWrap = false
                )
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
        title = { Text("Add GitHub Repository", fontSize = 18.sp, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = owner,
                    onValueChange = { owner = it },
                    label = { Text("GitHub Owner / Username") },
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
                    label = { Text("Display Name (optional)") },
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
                Text("Add", fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = SoftGrey, maxLines = 1, softWrap = false)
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
    var carryOverApk by remember { mutableStateOf(repo.carryOverApk) }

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
                    label = { Text("Display Name") },
                    singleLine = true,
                    colors = obsidianFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = branch,
                    onValueChange = { branch = it },
                    label = { Text("Target Branch") },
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

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ObsidianBg)
                        .border(1.dp, ObsidianBorder, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Carry Over Previous APK",
                            color = CrispWhite,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Copies last APK to this release's Assets",
                            color = MutedGrey,
                            fontSize = 10.sp
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Switch(
                        checked = carryOverApk,
                        onCheckedChange = { carryOverApk = it },
                        colors = obsidianSwitchColors()
                    )
                }

                Spacer(Modifier.height(2.dp))
                Text("Release Mode", color = CrispWhite, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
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
                            patchMode = selectedMode,
                            carryOverApk = carryOverApk
                        )
                    )
                },
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CrispWhite, contentColor = ObsidianBg)
            ) {
                Text("Save", fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = SoftGrey, maxLines = 1, softWrap = false)
            }
        }
    )
}

@Composable
private fun ObsidianCard(
    animateResize: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    val base = Modifier
        .fillMaxWidth()
        .clip(shape)
        .background(ObsidianSurface)
        .border(1.dp, ObsidianBorder, shape)
        .let { if (onClick != null) it.clickable { onClick() } else it }
        .let {
            if (animateResize) {
                it.animateContentSize(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            } else it
        }
        .padding(16.dp)

    Column(modifier = base, content = content)
}

@Composable
private fun StatCard(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(ObsidianSurface)
            .border(1.dp, ObsidianBorder, shape)
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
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
                maxLines = 1,
                softWrap = false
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
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun StatusPill(
    text: String,
    dotColor: Color,
    onClick: (() -> Unit)? = null
) {
    val shape = RoundedCornerShape(50)
    Row(
        modifier = Modifier
            .clip(shape)
            .background(ObsidianSurfaceElevated)
            .border(1.dp, ObsidianBorder, shape)
            .let { if (onClick != null) it.clickable { onClick() } else it }
            .padding(horizontal = 11.dp, vertical = 6.dp),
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
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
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
