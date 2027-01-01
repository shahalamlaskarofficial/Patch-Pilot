package com.patchpilot.app.data

import androidx.compose.runtime.Immutable

enum class PatchMode(val label: String, val shortDesc: String) {
    SAFE_LOG_AND_RELEASE(
        label = "Patch Log + Release",
        shortDesc = "Updates PATCH_LOG.md (zero code touched) and publishes a GitHub Release."
    ),
    BUMP_GRADLE_AND_RELEASE(
        label = "Bump Version + Release",
        shortDesc = "Updates PATCH_LOG.md, increments app/build.gradle version, and publishes a Release."
    ),
    RELEASE_ONLY(
        label = "Release Only",
        shortDesc = "Publishes a fresh GitHub Release & tag without committing any file changes."
    )
}

enum class PatchStyle(val label: String) {
    SECURITY_STABILITY("Security & Stability"),
    PERFORMANCE_OPT("Performance & Optimization"),
    MAINTENANCE("Routine Maintenance"),
    CUSTOM("Custom Notes")
}

@Immutable
data class ManagedRepo(
    val id: String,
    val owner: String,
    val repoName: String,
    val displayName: String,
    val defaultBranch: String = "main",
    val enabled: Boolean = true,
    val patchMode: PatchMode = PatchMode.SAFE_LOG_AND_RELEASE,
    val workflowFile: String = "",
    val lastKnownTag: String = "",
    val lastPatchedAt: Long = 0L
) {
    val fullName: String get() = "$owner/$repoName"
}

@Immutable
data class RemoteRepoItem(
    val owner: String,
    val repoName: String,
    val defaultBranch: String,
    val isPrivate: Boolean,
    val description: String
) {
    val fullName: String get() = "$owner/$repoName"
}

@Immutable
data class PatchLogEntry(
    val id: String,
    val repoFullName: String,
    val displayName: String,
    val tagCreated: String,
    val success: Boolean,
    val summary: String,
    val notes: String,
    val timestamp: Long
)

@Immutable
data class AppSettings(
    val githubToken: String = "",
    val githubUsername: String = "",
    val autoScheduleEnabled: Boolean = false,
    val scheduleDayOfMonth: Int = 1,
    val patchStyle: PatchStyle = PatchStyle.SECURITY_STABILITY,
    val customNotesTemplate: String = "",
    val lastAutoRunMonth: String = ""
)

@Immutable
data class LiveRepoProgress(
    val repoId: String,
    val displayName: String,
    val statusText: String,
    val isDone: Boolean = false,
    val isSuccess: Boolean = true
)
