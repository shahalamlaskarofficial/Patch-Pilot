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
import com.patchpilot.app.data.PatchStyle
import com.patchpilot.app.data.RemoteRepoItem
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
    val isVerifyingToken: Boolean = false,
    val isFetchingRemoteRepos: Boolean = false,
    val remoteRepos: List<RemoteRepoItem> = emptyList(),
    val isPatchingBatch: Boolean = false,
    val liveProgress: List<LiveRepoProgress> = emptyList(),
    val previewNotes: String = "",
    val snackbarMessage: String? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val storage = StorageManager(application)
    private val api = GitHubApiClient()

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        val settings = storage.loadSettings()
        val repos = storage.loadRepos()
        val logs = storage.loadLogs()
        val preview = PatchNoteGenerator.generatePatchNotes(
            appName = "Sample App",
            tag = "v1.0.1",
            style = settings.patchStyle,
            customTemplate = settings.customNotesTemplate
        )
        _uiState.value = MainUiState(
            settings = settings,
            repos = repos,
            logs = logs,
            previewNotes = preview
        )
        MonthlyPatchWorker.syncSchedule(application, settings.autoScheduleEnabled)
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun shufflePreviewNotes() {
        val s = _uiState.value.settings
        val notes = PatchNoteGenerator.generatePatchNotes(
            appName = "Sample App",
            tag = "v1.0.1",
            style = s.patchStyle,
            customTemplate = s.customNotesTemplate,
            seed = Random.nextInt()
        )
        _uiState.update { it.copy(previewNotes = notes) }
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
                        snackbarMessage = "Connected as @$username"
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

    fun updatePatchStyle(style: PatchStyle) {
        val updated = _uiState.value.settings.copy(patchStyle = style)
        storage.saveSettings(updated)
        _uiState.update { it.copy(settings = updated) }
        shufflePreviewNotes()
    }

    fun updateCustomNotesTemplate(template: String) {
        val updated = _uiState.value.settings.copy(customNotesTemplate = template)
        storage.saveSettings(updated)
        _uiState.update { it.copy(settings = updated) }
        shufflePreviewNotes()
    }

    fun toggleAutoSchedule(enabled: Boolean) {
        val updated = _uiState.value.settings.copy(autoScheduleEnabled = enabled)
        storage.saveSettings(updated)
        MonthlyPatchWorker.syncSchedule(getApplication(), enabled)
        _uiState.update {
            it.copy(
                settings = updated,
                snackbarMessage = if (enabled) {
                    "Auto-patch enabled (Day ${updated.scheduleDayOfMonth} of every month)"
                } else {
                    "Auto-patch disabled"
                }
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
            _uiState.update { it.copy(snackbarMessage = "Add your GitHub token in Config first") }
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
                        snackbarMessage = err.message ?: "Failed to load repositories"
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
                        patchMode = PatchMode.SAFE_LOG_AND_RELEASE
                    )
                )
                added++
            }
        }
        storage.saveRepos(current)
        _uiState.update {
            it.copy(
                repos = current,
                snackbarMessage = if (added > 0) "Added $added app repositories" else "Selected repos already added"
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
            _uiState.update { it.copy(snackbarMessage = "$full is already in your list") }
            return
        }
        current.add(
            ManagedRepo(
                id = full,
                owner = o,
                repoName = r,
                displayName = displayName.trim().ifBlank { r },
                defaultBranch = branch.trim().ifBlank { "main" }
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
            _uiState.update { it.copy(snackbarMessage = "Connect your GitHub token in Config first") }
            return
        }
        val toRun = targetRepos ?: _uiState.value.repos.filter { it.enabled }
        if (toRun.isEmpty()) {
            _uiState.update { it.copy(snackbarMessage = "Enable or add at least one app repo first") }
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
                                p.copy(
                                    statusText = if (log.success) "Patched → ${log.tagCreated}" else log.summary,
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

            _uiState.update {
                it.copy(
                    repos = allRepos,
                    logs = refreshedLogs,
                    isPatchingBatch = false,
                    snackbarMessage = "Done: $okCount/${toRun.size} apps updated on GitHub"
                )
            }
        }
    }

    fun clearLogs() {
        storage.clearLogs()
        _uiState.update { it.copy(logs = emptyList(), snackbarMessage = "Patch history cleared") }
    }
}
