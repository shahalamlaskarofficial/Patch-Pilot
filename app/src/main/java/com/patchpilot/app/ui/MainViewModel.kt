package com.patchpilot.app.ui

import android.app.Application
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.patchpilot.app.data.AppSettings
import com.patchpilot.app.data.LiveRepoProgress
import com.patchpilot.app.data.ManagedRepo
import com.patchpilot.app.data.PatchLogEntry
import com.patchpilot.app.data.PatchMode
import com.patchpilot.app.data.PatchNoteGenerator
import com.patchpilot.app.data.PatchPreviewModel
import com.patchpilot.app.data.PatchStyle
import com.patchpilot.app.data.RemoteRepoItem
import com.patchpilot.app.data.ScheduleFrequency
import com.patchpilot.app.data.StorageManager
import com.patchpilot.app.network.GitHubApiClient
import com.patchpilot.app.worker.MonthlyPatchWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

@Immutable
data class MainUiState(
    val settings: AppSettings = AppSettings(),
    val repos: List<ManagedRepo> = emptyList(),
    val logs: List<PatchLogEntry> = emptyList(),
    val activeDateIso: String = PatchNoteGenerator.currentIsoDate(),
    val activeDisplayDate: String = PatchNoteGenerator.currentDisplayDate(),
    val isVerifyingToken: Boolean = false,
    val isFetchingRemoteRepos: Boolean = false,
    val remoteRepos: List<RemoteRepoItem> = emptyList(),
    val isPatchingBatch: Boolean = false,
    val liveProgress: List<LiveRepoProgress> = emptyList(),
    val preview: PatchPreviewModel = PatchNoteGenerator.buildPreviewModel(
        appName = "Managed App",
        tag = "v1.0.1",
        style = PatchStyle.SECURITY_STABILITY,
        customTemplate = ""
    ),
    val snackbarMessage: String? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val storage = StorageManager(application)
    private val api = GitHubApiClient(application.cacheDir)

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        val settings = storage.loadSettings()
        val repos = storage.loadRepos()
        val logs = storage.loadLogs()
        val preview = PatchNoteGenerator.buildPreviewModel(
            appName = repos.firstOrNull()?.displayName ?: "Managed App",
            tag = "v1.0.1",
            style = settings.patchStyle,
            customTemplate = settings.customNotesTemplate,
            seed = PatchNoteGenerator.dailyDeterministicSeed()
        )
        _uiState.value = MainUiState(
            settings = settings,
            repos = repos,
            logs = logs,
            activeDateIso = PatchNoteGenerator.currentIsoDate(),
            activeDisplayDate = PatchNoteGenerator.currentDisplayDate(),
            preview = preview
        )
        MonthlyPatchWorker.syncSchedule(application, settings.autoScheduleEnabled)
    }

    fun refreshDailyStateIfNeeded() {
        val todayIso = PatchNoteGenerator.currentIsoDate()
        if (_uiState.value.activeDateIso != todayIso) {
            val s = _uiState.value.settings
            val freshPreview = PatchNoteGenerator.buildPreviewModel(
                appName = _uiState.value.repos.firstOrNull()?.displayName ?: "Managed App",
                tag = "v1.0.1",
                style = s.patchStyle,
                customTemplate = s.customNotesTemplate,
                seed = PatchNoteGenerator.dailyDeterministicSeed()
            )
            _uiState.update {
                it.copy(
                    activeDateIso = todayIso,
                    activeDisplayDate = PatchNoteGenerator.currentDisplayDate(),
                    preview = freshPreview
                )
            }
        }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun shufflePreviewNotes() {
        val s = _uiState.value.settings
        val fresh = PatchNoteGenerator.buildPreviewModel(
            appName = _uiState.value.repos.firstOrNull()?.displayName ?: "Managed App",
            tag = "v1.0.1",
            style = s.patchStyle,
            customTemplate = s.customNotesTemplate,
            seed = Random.nextInt()
        )
        _uiState.update {
            it.copy(
                activeDateIso = PatchNoteGenerator.currentIsoDate(),
                activeDisplayDate = PatchNoteGenerator.currentDisplayDate(),
                preview = fresh
            )
        }
    }

    fun saveTokenAndVerify(token: String) {
        val clean = token.trim()
        val updated = _uiState.value.settings.copy(githubToken = clean)
        storage.saveSettings(updated)
        _uiState.update { it.copy(settings = updated, isVerifyingToken = true) }

        viewModelScope.launch {
            val res = api.verifyToken(clean)
            res.onSuccess { username ->
                val verified = _uiState.value.settings.copy(githubUsername = username)
                storage.saveSettings(verified)
                _uiState.update {
                    it.copy(
                        settings = verified,
                        isVerifyingToken = false,
                        snackbarMessage = "Encrypted & verified for @$username"
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isVerifyingToken = false,
                        snackbarMessage = err.message ?: "Token verification failed"
                    )
                }
            }
        }
    }

    fun revokeLocalToken() {
        storage.wipeTokenOnly()
        val cleared = _uiState.value.settings.copy(githubToken = "", githubUsername = "")
        _uiState.update {
            it.copy(
                settings = cleared,
                remoteRepos = emptyList(),
                snackbarMessage = "Local GitHub token securely erased"
            )
        }
    }

    fun toggleAppLock(enabled: Boolean) {
        val updated = _uiState.value.settings.copy(appLockEnabled = enabled)
        storage.saveSettings(updated)
        _uiState.update {
            it.copy(
                settings = updated,
                snackbarMessage = if (enabled) "Biometric / PIN App Lock enabled" else "App Lock disabled"
            )
        }
    }

    fun toggleScreenPrivacy(enabled: Boolean) {
        val updated = _uiState.value.settings.copy(screenPrivacyEnabled = enabled)
        storage.saveSettings(updated)
        _uiState.update {
            it.copy(
                settings = updated,
                snackbarMessage = if (enabled) "Screenshot & preview protection active" else "Screenshot protection disabled"
            )
        }
    }

    fun toggleGlobalCarryOverApk(enabled: Boolean) {
        val updated = _uiState.value.settings.copy(globalCarryOverApk = enabled)
        storage.saveSettings(updated)
        _uiState.update {
            it.copy(
                settings = updated,
                snackbarMessage = if (enabled) {
                    "Automatic APK carry-over enabled for all apps"
                } else {
                    "Automatic APK carry-over paused"
                }
            )
        }
    }

    fun updatePatchStyle(style: PatchStyle) {
        val updated = _uiState.value.settings.copy(patchStyle = style)
        storage.saveSettings(updated)
        val preview = PatchNoteGenerator.buildPreviewModel(
            appName = _uiState.value.repos.firstOrNull()?.displayName ?: "Managed App",
            tag = "v1.0.1",
            style = style,
            customTemplate = updated.customNotesTemplate,
            seed = PatchNoteGenerator.dailyDeterministicSeed()
        )
        _uiState.update { it.copy(settings = updated, preview = preview) }
    }

    fun updateCustomNotesTemplate(template: String) {
        val updated = _uiState.value.settings.copy(customNotesTemplate = template)
        storage.saveSettings(updated)
        val preview = PatchNoteGenerator.buildPreviewModel(
            appName = _uiState.value.repos.firstOrNull()?.displayName ?: "Managed App",
            tag = "v1.0.1",
            style = updated.patchStyle,
            customTemplate = template,
            seed = PatchNoteGenerator.dailyDeterministicSeed()
        )
        _uiState.update { it.copy(settings = updated, preview = preview) }
    }

    fun toggleAutoSchedule(enabled: Boolean) {
        val updated = _uiState.value.settings.copy(autoScheduleEnabled = enabled)
        storage.saveSettings(updated)
        MonthlyPatchWorker.syncSchedule(getApplication(), enabled)
        _uiState.update {
            it.copy(
                settings = updated,
                snackbarMessage = if (enabled) {
                    "${updated.scheduleFrequency.label} automated release cycle enabled"
                } else {
                    "Automated release cycle paused"
                }
            )
        }
    }

    fun updateScheduleFrequency(frequency: ScheduleFrequency) {
        val updated = _uiState.value.settings.copy(
            scheduleFrequency = frequency,
            lastAutoRunPeriod = ""
        )
        storage.saveSettings(updated)
        if (updated.autoScheduleEnabled) {
            MonthlyPatchWorker.syncSchedule(getApplication(), true)
        }
        _uiState.update {
            it.copy(
                settings = updated,
                snackbarMessage = "Schedule cadence set to ${frequency.label}"
            )
        }
    }

    fun updateScheduleDay(day: Int) {
        val clamped = day.coerceIn(1, 28)
        val updated = _uiState.value.settings.copy(scheduleDayOfMonth = clamped)
        storage.saveSettings(updated)
        _uiState.update { it.copy(settings = updated) }
    }

    fun fetchRemoteRepos() {
        val token = _uiState.value.settings.githubToken
        if (token.isBlank()) {
            _uiState.update { it.copy(snackbarMessage = "Configure your GitHub token in Config first") }
            return
        }
        _uiState.update { it.copy(isFetchingRemoteRepos = true) }
        viewModelScope.launch {
            val result = api.fetchUserRepos(token)
            result.onSuccess { list ->
                _uiState.update {
                    it.copy(isFetchingRemoteRepos = false, remoteRepos = list)
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isFetchingRemoteRepos = false,
                        snackbarMessage = err.message ?: "Unable to fetch repositories"
                    )
                }
            }
        }
    }

    fun importSelectedRemoteRepos(selected: List<RemoteRepoItem>) {
        val current = _uiState.value.repos.toMutableList()
        val existingIds = current.map { it.fullName.lowercase() }.toSet()
        var added = 0
        selected.forEach { item ->
            if (!existingIds.contains(item.fullName.lowercase())) {
                current.add(
                    ManagedRepo(
                        id = item.fullName,
                        owner = item.owner,
                        repoName = item.repoName,
                        displayName = item.repoName.replace("-", " ").replace("_", " "),
                        defaultBranch = item.defaultBranch,
                        enabled = true,
                        patchMode = PatchMode.SAFE_LOG_AND_RELEASE,
                        carryOverApk = true
                    )
                )
                added++
            }
        }
        storage.saveRepos(current)
        val label = if (added == 1) "repository" else "repositories"
        _uiState.update {
            it.copy(
                repos = current,
                snackbarMessage = if (added > 0) "Imported $added $label" else "Selected repositories already added"
            )
        }
    }

    fun addManualRepo(owner: String, repoName: String, displayName: String, branch: String) {
        val o = owner.trim()
        val r = repoName.trim()
        if (o.isBlank() || r.isBlank()) return
        val full = "$o/$r"
        val current = _uiState.value.repos.toMutableList()
        if (current.any { it.fullName.equals(full, ignoreCase = true) }) {
            _uiState.update { it.copy(snackbarMessage = "$full is already managed") }
            return
        }
        current.add(
            ManagedRepo(
                id = full,
                owner = o,
                repoName = r,
                displayName = displayName.trim().ifBlank { r },
                defaultBranch = branch.trim().ifBlank { "main" },
                carryOverApk = true
            )
        )
        storage.saveRepos(current)
        _uiState.update { it.copy(repos = current, snackbarMessage = "Added $full") }
    }

    fun updateRepo(updatedRepo: ManagedRepo) {
        val list = _uiState.value.repos.map { if (it.id == updatedRepo.id) updatedRepo else it }
        storage.saveRepos(list)
        _uiState.update { it.copy(repos = list) }
    }

    fun deleteRepo(repoId: String) {
        val list = _uiState.value.repos.filterNot { it.id == repoId }
        storage.saveRepos(list)
        _uiState.update { it.copy(repos = list, snackbarMessage = "Repository removed") }
    }

    fun runBatchPatch(targetRepos: List<ManagedRepo>? = null) {
        if (_uiState.value.isPatchingBatch) return
        val settings = _uiState.value.settings
        if (settings.githubToken.isBlank()) {
            _uiState.update { it.copy(snackbarMessage = "Link your GitHub token in Config first") }
            return
        }
        val toRun = targetRepos ?: _uiState.value.repos.filter { it.enabled }
        if (toRun.isEmpty()) {
            _uiState.update { it.copy(snackbarMessage = "Enable at least one repository first") }
            return
        }

        val initialProgress = toRun.map {
            LiveRepoProgress(
                repoId = it.id,
                displayName = it.displayName,
                statusText = "Queued"
            )
        }
        _uiState.update {
            it.copy(isPatchingBatch = true, liveProgress = initialProgress)
        }

        viewModelScope.launch {
            val allRepos = _uiState.value.repos.toMutableList()
            val newLogs = mutableListOf<PatchLogEntry>()
            var okCount = 0

            for (repo in toRun) {
                val (log, newTag) = api.runPatchForRepo(repo, settings) { stage ->
                    _uiState.update { state ->
                        state.copy(
                            liveProgress = state.liveProgress.map { p ->
                                if (p.repoId == repo.id) p.copy(statusText = stage) else p
                            }
                        )
                    }
                }
                newLogs.add(log)
                if (log.success && newTag != null) {
                    okCount++
                    val idx = allRepos.indexOfFirst { it.id == repo.id }
                    if (idx != -1) {
                        allRepos[idx] = allRepos[idx].copy(
                            lastKnownTag = newTag,
                            lastPatchedAt = System.currentTimeMillis()
                        )
                    }
                }
                _uiState.update { state ->
                    state.copy(
                        liveProgress = state.liveProgress.map { p ->
                            if (p.repoId == repo.id) {
                                val doneLabel = if (log.success) {
                                    if (log.summary.contains("APK attached")) {
                                        "Published → ${log.tagCreated} (+APK)"
                                    } else {
                                        "Published → ${log.tagCreated}"
                                    }
                                } else log.summary
                                p.copy(
                                    statusText = doneLabel,
                                    isDone = true,
                                    isSuccess = log.success
                                )
                            } else p
                        }
                    )
                }
            }

            storage.saveRepos(allRepos)
            storage.appendLogs(newLogs)
            val refreshedLogs = storage.loadLogs()
            val noun = if (toRun.size == 1) "repository" else "repositories"

            _uiState.update {
                it.copy(
                    repos = allRepos,
                    logs = refreshedLogs,
                    isPatchingBatch = false,
                    snackbarMessage = "Deployment complete: $okCount of ${toRun.size} $noun updated"
                )
            }
        }
    }

    fun clearLogs() {
        storage.clearLogs()
        _uiState.update { it.copy(logs = emptyList(), snackbarMessage = "Audit history cleared") }
    }
}
