package com.patchpilot.app.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.patchpilot.app.data.PatchLogEntry
import com.patchpilot.app.data.PatchNoteGenerator
import com.patchpilot.app.data.ScheduleFrequency
import com.patchpilot.app.data.StorageManager
import com.patchpilot.app.network.GitHubApiClient
import java.util.Calendar
import java.util.concurrent.TimeUnit

class MonthlyPatchWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val storage = StorageManager(applicationContext)
        val settings = storage.loadSettings()

        if (!settings.autoScheduleEnabled || settings.githubToken.isBlank()) {
            return Result.success()
        }

        val currentPeriod = PatchNoteGenerator.currentPeriodKey(settings.scheduleFrequency)
        if (settings.lastAutoRunPeriod == currentPeriod) {
            return Result.success()
        }

        if (settings.scheduleFrequency == ScheduleFrequency.MONTHLY) {
            val todayDay = Calendar.getInstance().get(Calendar.DAY_OF_MONTH)
            if (todayDay < settings.scheduleDayOfMonth) {
                return Result.success()
            }
        }

        val repos = storage.loadRepos()
        val enabledRepos = repos.filter { it.enabled }
        if (enabledRepos.isEmpty()) {
            return Result.success()
        }

        val api = GitHubApiClient(applicationContext.cacheDir)
        val updatedRepos = repos.toMutableList()
        val logs = mutableListOf<PatchLogEntry>()
        var successCount = 0

        enabledRepos.forEach { repo ->
            val (log, newTag) = api.runPatchForRepo(repo, settings)
            logs.add(log)
            if (log.success && newTag != null) {
                successCount++
                val idx = updatedRepos.indexOfFirst { it.id == repo.id }
                if (idx != -1) {
                    updatedRepos[idx] = updatedRepos[idx].copy(
                        lastKnownTag = newTag,
                        lastPatchedAt = System.currentTimeMillis()
                    )
                }
            }
        }

        storage.saveRepos(updatedRepos)
        storage.appendLogs(logs)
        storage.saveSettings(settings.copy(lastAutoRunPeriod = currentPeriod))

        val appWord = if (enabledRepos.size == 1) "repository" else "repositories"
        sendSummaryNotification(
            title = "PatchPilot ${settings.scheduleFrequency.label} Cycle Complete",
            body = "$successCount of ${enabledRepos.size} $appWord published (${PatchNoteGenerator.currentIsoDate()})."
        )

        return Result.success()
    }

    private fun sendSummaryNotification(title: String, body: String) {
        val channelId = "patchpilot_schedule_channel"
        val manager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Scheduled Release Updates",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            manager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(android.R.drawable.stat_sys_upload_done)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .build()

        runCatching {
            manager.notify(1001, notification)
        }
    }

    companion object {
        private const val WORK_NAME = "patchpilot_auto_patch_schedule"

        fun syncSchedule(context: Context, enabled: Boolean) {
            val wm = WorkManager.getInstance(context)
            if (!enabled) {
                wm.cancelUniqueWork(WORK_NAME)
                return
            }
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val request = PeriodicWorkRequestBuilder<MonthlyPatchWorker>(6, TimeUnit.HOURS)
                .setConstraints(constraints)
                .build()

            wm.enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                request
            )
        }
    }
}
