package com.patchpilot.app.data

import android.content.Context
import com.patchpilot.app.security.TokenVault
import org.json.JSONArray
import org.json.JSONObject

class StorageManager(context: Context) {

    private val prefs = context.getSharedPreferences("patch_pilot_prefs", Context.MODE_PRIVATE)

    fun loadSettings(): AppSettings {
        val styleName = prefs.getString("patch_style", PatchStyle.SECURITY_STABILITY.name)
            ?: PatchStyle.SECURITY_STABILITY.name
        val style = runCatching { PatchStyle.valueOf(styleName) }
            .getOrDefault(PatchStyle.SECURITY_STABILITY)

        val freqName = prefs.getString("schedule_frequency", ScheduleFrequency.DAILY.name)
            ?: ScheduleFrequency.DAILY.name
        val frequency = runCatching { ScheduleFrequency.valueOf(freqName) }
            .getOrDefault(ScheduleFrequency.DAILY)

        val encryptedStored = prefs.getString("github_token_enc", null)
        val token = if (!encryptedStored.isNullOrBlank()) {
            TokenVault.decrypt(encryptedStored)
        } else {
            val legacyPlain = prefs.getString("github_token", "") ?: ""
            if (legacyPlain.isNotBlank()) {
                val enc = TokenVault.encrypt(legacyPlain)
                prefs.edit()
                    .putString("github_token_enc", enc)
                    .remove("github_token")
                    .apply()
            }
            legacyPlain
        }

        val lastPeriod = prefs.getString("last_auto_run_period", null)
            ?: prefs.getString("last_auto_run_month", "")
            ?: ""

        return AppSettings(
            githubToken = token,
            githubUsername = prefs.getString("github_username", "") ?: "",
            autoScheduleEnabled = prefs.getBoolean("auto_schedule_enabled", false),
            scheduleFrequency = frequency,
            scheduleDayOfMonth = prefs.getInt("schedule_day", 1).coerceIn(1, 28),
            patchStyle = style,
            customNotesTemplate = prefs.getString("custom_notes", "") ?: "",
            lastAutoRunPeriod = lastPeriod,
            appLockEnabled = prefs.getBoolean("app_lock_enabled", false),
            screenPrivacyEnabled = prefs.getBoolean("screen_privacy_enabled", true),
            globalCarryOverApk = prefs.getBoolean("global_carry_over_apk", true)
        )
    }

    fun saveSettings(settings: AppSettings) {
        val encryptedToken = if (settings.githubToken.isNotBlank()) {
            TokenVault.encrypt(settings.githubToken.trim())
        } else ""

        prefs.edit()
            .putString("github_token_enc", encryptedToken)
            .remove("github_token")
            .putString("github_username", settings.githubUsername.trim())
            .putBoolean("auto_schedule_enabled", settings.autoScheduleEnabled)
            .putString("schedule_frequency", settings.scheduleFrequency.name)
            .putInt("schedule_day", settings.scheduleDayOfMonth.coerceIn(1, 28))
            .putString("patch_style", settings.patchStyle.name)
            .putString("custom_notes", settings.customNotesTemplate)
            .putString("last_auto_run_period", settings.lastAutoRunPeriod)
            .putBoolean("app_lock_enabled", settings.appLockEnabled)
            .putBoolean("screen_privacy_enabled", settings.screenPrivacyEnabled)
            .putBoolean("global_carry_over_apk", settings.globalCarryOverApk)
            .apply()
    }

    fun wipeTokenOnly() {
        prefs.edit()
            .remove("github_token_enc")
            .remove("github_token")
            .remove("github_username")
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
                        carryOverApk = obj.optBoolean("carryOverApk", true),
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
                put("carryOverApk", repo.carryOverApk)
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
        val combined = (newEntries + existing).take(150)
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
