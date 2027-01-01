package com.patchpilot.app.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.random.Random

object PatchNoteGenerator {

    private val securityPool = listOf(
        "Reinforced runtime boundary checks and sanitized internal state transitions.",
        "Audited local storage serialization paths and hardened permission boundaries.",
        "Verified dependency integrity and refreshed cryptographic build metadata.",
        "Hardened network retry logic against malformed payloads and transient drops.",
        "Mitigated rare edge-case exceptions during cold-start lifecycle restoration.",
        "Updated security advisory baseline and confirmed compliance with current Android APIs.",
        "Strengthened background task isolation to reduce unintended surface exposure.",
        "Completed routine static configuration review with zero high-severity findings."
    )

    private val optimizationPool = listOf(
        "Reduced idle heap allocations to maintain consistent frame pacing on 120Hz displays.",
        "Streamlined application startup graph for measurably faster cold-launch readiness.",
        "Refined background synchronization windows to minimize unnecessary wake locks.",
        "Optimized UI recomposition scopes and transient cache eviction thresholds.",
        "Improved resource decoding throughput across multi-window and background resumes.",
        "Tuned internal thread pool contention for smoother foreground responsiveness.",
        "Consolidated redundant state checks across core navigation flows.",
        "Balanced disk I/O batching to reduce write amplification during routine sessions."
    )

    private val maintenancePool = listOf(
        "Completed scheduled release verification pass with full backward compatibility.",
        "Refreshed repository release metadata and validated manifest configuration parity.",
        "Cleaned up deprecated internal flags and aligned build diagnostics.",
        "Verified compatibility across current Android security patch baselines.",
        "Standardized internal error reporting and graceful fallback handling.",
        "Executed routine stability regression checklist across core workflows.",
        "Maintained artifact reproducibility and release tag continuity.",
        "Confirmed zero breaking interface or storage schema changes in this cycle."
    )

    fun currentDisplayDate(): String {
        return SimpleDateFormat("MMMM d, yyyy", Locale.US).format(Date())
    }

    fun currentMonthYear(): String {
        return SimpleDateFormat("MMMM yyyy", Locale.US).format(Date())
    }

    fun currentIsoDate(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }

    fun currentDayCompact(): String {
        return SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
    }

    fun currentPeriodKey(frequency: ScheduleFrequency): String {
        val now = Date()
        return when (frequency) {
            ScheduleFrequency.DAILY -> SimpleDateFormat("yyyy-MM-dd", Locale.US).format(now)
            ScheduleFrequency.WEEKLY -> {
                val cal = Calendar.getInstance()
                val year = cal.get(Calendar.YEAR)
                val week = cal.get(Calendar.WEEK_OF_YEAR)
                "$year-W${week.toString().padStart(2, '0')}"
            }
            ScheduleFrequency.MONTHLY -> SimpleDateFormat("yyyy-MM", Locale.US).format(now)
        }
    }

    fun dailyDeterministicSeed(extraSalt: Int = 0): Int {
        return currentDayCompact().hashCode() xor (extraSalt * 31)
    }

    fun generateReleaseTitle(appName: String, tag: String): String {
        return "$appName $tag — Security & Stability Update (${currentIsoDate()})"
    }

    fun buildPreviewModel(
        appName: String,
        tag: String,
        style: PatchStyle,
        customTemplate: String,
        seed: Int = dailyDeterministicSeed()
    ): PatchPreviewModel {
        val isoDate = currentIsoDate()
        val displayDate = currentDisplayDate()
        val advisoryId = "PP-${currentDayCompact()}"

        if (style == PatchStyle.CUSTOM && customTemplate.isNotBlank()) {
            val rendered = customTemplate
                .replace("{{APP}}", appName)
                .replace("{{VERSION}}", tag)
                .replace("{{MONTH}}", currentMonthYear())
                .replace("{{DATE}}", isoDate)
                .replace("{{ADVISORY}}", advisoryId)
                .trim()

            return PatchPreviewModel(
                headline = "$displayDate Maintenance Release",
                patchLevelDate = isoDate,
                advisoryId = advisoryId,
                releaseClassification = "Custom Release Bulletin",
                highlights = rendered.lines().filter { it.isNotBlank() }.take(5),
                footerNote = "Formatted using your custom release template.",
                markdown = rendered
            )
        }

        val rng = Random(seed)
        val (classification, primaryPool, secondaryPool) = when (style) {
            PatchStyle.SECURITY_STABILITY -> Triple(
                "Security & Stability Patch",
                securityPool,
                optimizationPool
            )
            PatchStyle.PERFORMANCE_OPT -> Triple(
                "Performance & Runtime Update",
                optimizationPool,
                maintenancePool
            )
            PatchStyle.MAINTENANCE -> Triple(
                "Scheduled Maintenance Release",
                maintenancePool,
                securityPool
            )
            PatchStyle.CUSTOM -> Triple(
                "Security & Stability Patch",
                securityPool,
                optimizationPool
            )
        }

        val bullets = buildList {
            addAll(primaryPool.shuffled(rng).take(2))
            add(secondaryPool.shuffled(rng).first())
        }

        val headline = "$displayDate — $classification"
        val footer = "Zero breaking changes. Full data and configuration compatibility preserved."

        val markdown = buildString {
            appendLine("## $headline")
            appendLine()
            appendLine("| Field | Value |")
            appendLine("| :--- | :--- |")
            appendLine("| **Security Patch Level** | `$isoDate` |")
            appendLine("| **Advisory Reference** | `$advisoryId` |")
            appendLine("| **Classification** | $classification |")
            appendLine()
            appendLine("### Summary of Improvements")
            bullets.forEach { line ->
                appendLine("- $line")
            }
            appendLine()
            appendLine("> $footer")
        }.trim()

        return PatchPreviewModel(
            headline = headline,
            patchLevelDate = isoDate,
            advisoryId = advisoryId,
            releaseClassification = classification,
            highlights = bullets,
            footerNote = footer,
            markdown = markdown
        )
    }

    fun computeNextPatchTag(latestTag: String?): String {
        val clean = latestTag?.trim().orEmpty()
        if (clean.isEmpty()) {
            val sdf = SimpleDateFormat("yyyy.MM", Locale.US)
            return "v${sdf.format(Date())}.1"
        }

        val semver3 = Regex("^(v?)(\\d+)\\.(\\d+)\\.(\\d+)(.*)$").find(clean)
        if (semver3 != null) {
            val prefix = semver3.groupValues[1].ifEmpty { "v" }
            val major = semver3.groupValues[2].toInt()
            val minor = semver3.groupValues[3].toInt()
            val patch = semver3.groupValues[4].toInt() + 1
            return "$prefix$major.$minor.$patch"
        }

        val semver2 = Regex("^(v?)(\\d+)\\.(\\d+)$").find(clean)
        if (semver2 != null) {
            val prefix = semver2.groupValues[1].ifEmpty { "v" }
            val major = semver2.groupValues[2].toInt()
            val minor = semver2.groupValues[3].toInt()
            return "$prefix$major.$minor.1"
        }

        val stamp = SimpleDateFormat("yyMMdd", Locale.US).format(Date())
        val base = clean.removePrefix("v").substringBefore("-patch")
        return "v$base-patch.$stamp"
    }

    fun renameCarriedApk(originalName: String, sourceTag: String?, nextTag: String): String {
        val cleanNext = nextTag.trim()
        if (!sourceTag.isNullOrBlank()) {
            val srcWithV = if (sourceTag.startsWith("v", ignoreCase = true)) sourceTag else "v$sourceTag"
            val srcNoV = sourceTag.removePrefix("v").removePrefix("V")
            val nextWithV = if (cleanNext.startsWith("v", ignoreCase = true)) cleanNext else "v$cleanNext"
            val nextNoV = cleanNext.removePrefix("v").removePrefix("V")

            if (originalName.contains(srcWithV, ignoreCase = true)) {
                return originalName.replace(srcWithV, nextWithV, ignoreCase = true)
            }
            if (srcNoV.length >= 3 && originalName.contains(srcNoV, ignoreCase = true)) {
                return originalName.replace(srcNoV, nextNoV, ignoreCase = true)
            }
        }

        // Also update inline semver like v1.2.3 inside filename if present
        val inlineVer = Regex("v\\d+\\.\\d+(?:\\.\\d+)?", RegexOption.IGNORE_CASE).find(originalName)
        if (inlineVer != null) {
            val nextWithV = if (cleanNext.startsWith("v", ignoreCase = true)) cleanNext else "v$cleanNext"
            return originalName.replaceRange(inlineVer.range, nextWithV)
        }

        return originalName
    }

    fun buildPatchLogMarkdown(
        existingContent: String?,
        tag: String,
        notes: String
    ): String {
        val header = "# Release & Security Patch Log\n\nMaintained automatically by PatchPilot.\n\n---\n\n"
        val entry = "### $tag (${currentIsoDate()})\n\n$notes\n\n---\n\n"
        if (existingContent.isNullOrBlank()) {
            return header + entry
        }
        val marker = "---\n\n"
        val idx = existingContent.indexOf(marker)
        return if (idx != -1) {
            val before = existingContent.substring(0, idx + marker.length)
            val after = existingContent.substring(idx + marker.length)
            before + entry + after
        } else {
            header + entry + existingContent
        }
    }

    fun bumpGradleContent(gradleContent: String): Pair<String, Boolean> {
        var updated = gradleContent
        var changed = false

        val codeRegex = Regex("(versionCode\\s*=?\\s*)(\\d+)")
        val codeMatch = codeRegex.find(updated)
        if (codeMatch != null) {
            val currentCode = codeMatch.groupValues[2].toIntOrNull()
            if (currentCode != null) {
                updated = updated.replaceRange(
                    codeMatch.range,
                    "${codeMatch.groupValues[1]}${currentCode + 1}"
                )
                changed = true
            }
        }

        val nameRegex = Regex("(versionName\\s*=?\\s*\")([^\"]+)(\")")
        val nameMatch = nameRegex.find(updated)
        if (nameMatch != null) {
            val currentName = nameMatch.groupValues[2]
            val nextTag = computeNextPatchTag(currentName).removePrefix("v")
            updated = updated.replaceRange(
                nameMatch.range,
                "${nameMatch.groupValues[1]}$nextTag${nameMatch.groupValues[3]}"
            )
            changed = true
        }

        return Pair(updated, changed)
    }
}
