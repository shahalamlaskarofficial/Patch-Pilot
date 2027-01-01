package com.patchpilot.app.data

import androidx.compose.runtime.Immutable

enum class PatchMode(val label: String, val shortDesc: String) {
    SAFE_LOG_AND_RELEASE(
        label = "Changelog & Release",
        shortDesc = "Updates PATCH_LOG.md with zero source code edits and publishes a GitHub Release."
    ),
    BUMP_GRADLE_AND_RELEASE(
        label = "Version Bump & Release",
        shortDesc = "Updates PATCH_LOG.md, increments Gradle versionCode/versionName, and publishes a Release."
    ),
    RELEASE_ONLY(
        label = "Release Tag Only",
        shortDesc = "Publishes a GitHub Release tag without committing any repository files."
    )
}

enum class PatchStyle(val label: String, val subtitle: String) {
    SECURITY_STABILITY("Security Bulletin", "Hardening, integrity verification & advisory notes"),
    PERFORMANCE_OPT("Runtime Optimization", "Memory efficiency, frame pacing & startup tuning"),
    MAINTENANCE("Service Maintenance", "Routine compatibility & build health verification"),
    CUSTOM("Custom Template", "Define your own structured release note template")
}

enum class ScheduleFrequency(val label: String) {
    DAILY("Daily"),
    WEEKLY("Weekly"),
    MONTHLY("Monthly")
}

@Immutable
data class PatchPreviewModel(
    val headline: String,
    val patchLevelDate: String,
    val advisoryId: String,
    val releaseClassification: String,
    val highlights: List<String>,
    val footerNote: String,
    val markdown: String
)

@Immutable
data class ManagedRepo(
    val id: String,
    val owner: String,
    val repoName: String,
    val displayName: String,
    val defaultBranch: String = "main",
    val enabled: Boolean = true,
    val patchMode: PatchMode = PatchMode.SAFE_LOG_AND_RELEASE,
    val carryOverApk: Boolean = true,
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
    val scheduleFrequency: ScheduleFrequency = ScheduleFrequency.DAILY,
    val scheduleDayOfMonth: Int = 1,
    val patchStyle: PatchStyle = PatchStyle.SECURITY_STABILITY,
    val customNotesTemplate: String = "",
    val lastAutoRunPeriod: String = "",
    val appLockEnabled: Boolean = false,
    val screenPrivacyEnabled: Boolean = true,
    val globalCarryOverApk: Boolean = true
)

@Immutable
data class LiveRepoProgress(
    val repoId: String,
    val displayName: String,
    val statusText: String,
    val isDone: Boolean = false,
    val isSuccess: Boolean = true
)
