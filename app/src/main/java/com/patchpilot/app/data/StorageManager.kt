package com.patchpilot.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class StorageManager(context: Context) {

    private val prefs = context.getSharedPreferences("patch_pilot_prefs", Context.MODE_PRIVATE)

    fun loadSettings(): AppSettings {
        val styleName = prefs.getString("patch_style", PatchStyle.SECURITY_STABILITY.name)
            ?: PatchStyle.SECURITY_STABILITY.name
        val style = runCatching { PatchStyle.valueOf(styleName) }
            .getOrDefault(PatchStyle.SECURITY_STABILITY)

        return AppSettings(
            githubToken = prefs.getString("github_token", "") ?: "",
            githubUsername = prefs.getString("github_username", "") ?: "",
            autoScheduleEnabled = prefs.getBoolean("auto_schedule_enabled", false),
            scheduleDayOfMonth = prefs.getInt("schedule_day", 1).coerceIn(1, 28),
            patchStyle = style,
            customNotesTemplate = prefs.getString("custom_notes", "") ?: "",
            lastAutoRunMonth = prefs.getString("last_auto_run_month", "") ?: ""
        )
    }

    fun saveSettings(settings: AppSettings) {
        prefs.edit()
            .putString("github_token", settings.githubToken.trim())
            .putString("github_username", settings.githubUsername.trim())
            .putBoolean("auto_schedule_enabled", settings.autoScheduleEnabled)
            .putInt("schedule_day", settings.scheduleDayOfMonth.coerceIn(1, 28))
            .putString("patch_style", settings.patchStyle.name)
            .putString("custom_notes", settings.customNotesTemplate)
            .putString("last_auto_run_month", settings.lastAutoRunMonth)
            .apply()
    }

    fun loadRepos(): List<ManagedRepo> {
        val raw = prefs.getString("managed_repos", "[]") ?: "[]"
        val list = mutableListOf<ManagedRepo>()
        runCatching {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val modeName = obj.optString("patchMode", PatchMode.SAFE_LOG_AND_RELEASE.name)
                val mode = runCatching { PatchMode.valueOf(modeName) }
                    .getOrDefault(PatchMode.SAFE_LOG_AND_RELEASE)
                list.add(
                    ManagedRepo(
                        id = obj.optString("id", "${obj.optString("owner")}/${obj.optString("repoName")}"),
                        owner = obj.optString("owner"),
                        repoName = obj.optString("repoName"),
                        displayName = obj.optString("displayName", obj.optString("repoName")),
                        defaultBranch = obj.optString("defaultBranch", "main"),
                        enabled = obj.optBoolean("enabled", true),
                        patchMode = mode,
                        workflowFile = obj.optString("workflowFile", ""),
                        lastKnownTag = obj.optString("lastKnownTag", ""),
                        lastPatchedAt = obj.optLong("lastPatchedAt", 0L)
                    )
                )
            }
        }
        return list
    }

    fun saveRepos(repos: List<ManagedRepo>) {
        val arr = JSONArray()
        repos.forEach { repo ->
            val obj = JSONObject().apply {
                put("id", repo.id)
                put("owner", repo.owner)
                put("repoName", repo.repoName)
                put("displayName", repo.displayName)
                put("defaultBranch", repo.defaultBranch)
                put("enabled", repo.enabled)
                put("patchMode", repo.patchMode.name)
                put("workflowFile", repo.workflowFile)
                put("lastKnownTag", repo.lastKnownTag)
                put("lastPatchedAt", repo.lastPatchedAt)
            }
            arr.put(obj)
        }
        prefs.edit().putString("managed_repos", arr.toString()).apply()
    }

    fun loadLogs(): List<PatchLogEntry> {
        val raw = prefs.getString("patch_logs", "[]") ?: "[]"
        val list = mutableListOf<PatchLogEntry>()
        runCatching {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(
                    PatchLogEntry(
                        id = obj.optString("id"),
                        repoFullName = obj.optString("repoFullName"),
                        displayName = obj.optString("displayName"),
                        tagCreated = obj.optString("tagCreated"),
                        success = obj.optBoolean("success", false),
                        summary = obj.optString("summary"),
                        notes = obj.optString("notes"),
                        timestamp = obj.optLong("timestamp", 0L)
                    )
                )
            }
        }
        return list
    }

    fun appendLogs(newEntries: List<PatchLogEntry>) {
        val existing = loadLogs()
        val combined = (newEntries + existing).take(120)
        val arr = JSONArray()
        combined.forEach { item ->
            val obj = JSONObject().apply {
                put("id", item.id)
                put("repoFullName", item.repoFullName)
                put("displayName", item.displayName)
                put("tagCreated", item.tagCreated)
                put("success", item.success)
                put("summary", item.summary)
                put("notes", item.notes)
                put("timestamp", item.timestamp)
            }
            arr.put(obj)
        }
        prefs.edit().putString("patch_logs", arr.toString()).apply()
    }

    fun clearLogs() {
        prefs.edit().putString("patch_logs", "[]").apply()
    }
}
