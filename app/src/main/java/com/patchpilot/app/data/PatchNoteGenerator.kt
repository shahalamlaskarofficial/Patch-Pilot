package com.patchpilot.app.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

object PatchNoteGenerator {

    private val securityPool = listOf(
        "Applied routine security hardening and dependency integrity checks.",
        "Updated internal validation safeguards and runtime permission hygiene.",
        "Strengthened local storage handling and background process isolation.",
        "Addressed minor edge-case exceptions during cold app startup.",
        "Verified build integrity and refreshed monthly security patch metadata.",
        "Improved resilience against malformed input and unexpected network drops."
    )

    private val optimizationPool = listOf(
        "Reduced idle memory footprint and smoothed frame pacing on high-refresh displays.",
        "Optimized cold-start initialization sequence for faster launch responsiveness.",
        "Refined background task scheduling to minimize battery wakeups.",
        "Streamlined UI state recomposition and cache cleanup routines.",
        "Improved asset loading efficiency and overall runtime stability.",
        "Tuned internal resource allocation for smoother multitasking."
    )

    private val maintenancePool = listOf(
        "Routine monthly maintenance cycle completed with zero breaking changes.",
        "General stability enhancements and minor internal code refinements.",
        "Refreshed release metadata and verified compatibility with current Android builds.",
        "Cleaned up redundant runtime checks for consistent day-to-day performance.",
        "Minor under-the-hood adjustments to maintain long-term reliability.",
        "Standard monthly health pass and diagnostics alignment."
    )

    fun currentMonthYear(): String {
        val sdf = SimpleDateFormat("MMMM yyyy", Locale.US)
        return sdf.format(Date())
    }

    fun currentYearMonthKey(): String {
        val sdf = SimpleDateFormat("yyyy-MM", Locale.US)
        return sdf.format(Date())
    }

    fun currentIsoDate(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date())
    }

    fun generateReleaseTitle(appName: String, tag: String): String {
        return "$appName $tag — ${currentMonthYear()} Patch"
    }

    fun generatePatchNotes(
        appName: String,
        tag: String,
        style: PatchStyle,
        customTemplate: String,
        seed: Int = Random.nextInt()
    ): String {
        val monthYear = currentMonthYear()
        val isoDate = currentIsoDate()

        if (style == PatchStyle.CUSTOM && customTemplate.isNotBlank()) {
            return customTemplate
                .replace("{{APP}}", appName)
                .replace("{{VERSION}}", tag)
                .replace("{{MONTH}}", monthYear)
                .replace("{{DATE}}", isoDate)
        }

        val rng = Random(seed)
        val primaryPool = when (style) {
            PatchStyle.SECURITY_STABILITY -> securityPool
            PatchStyle.PERFORMANCE_OPT -> optimizationPool
            PatchStyle.MAINTENANCE -> maintenancePool
            PatchStyle.CUSTOM -> securityPool
        }
        val secondaryPool = when (style) {
            PatchStyle.SECURITY_STABILITY -> optimizationPool
            PatchStyle.PERFORMANCE_OPT -> maintenancePool
            PatchStyle.MAINTENANCE -> securityPool
            PatchStyle.CUSTOM -> optimizationPool
        }

        val bullets = mutableListOf<String>()
        bullets.addAll(primaryPool.shuffled(rng).take(2))
        bullets.add(secondaryPool.shuffled(rng).first())

        return buildString {
            appendLine("## $monthYear Patch Update")
            appendLine()
            appendLine("- **Security Patch Level:** $isoDate")
            appendLine("- **Release Type:** Routine Optimization & Stability Patch")
            appendLine()
            appendLine("### What's Included")
            bullets.forEach { line ->
                appendLine("- $line")
            }
            appendLine()
            appendLine("_No major UI or breaking changes in this cycle._")
        }.trim()
    }

    fun computeNextPatchTag(latestTag: String?): String {
        val clean = latestTag?.trim().orEmpty()
        if (clean.isEmpty()) {
            val sdf = SimpleDateFormat("yyyy.MM", Locale.US)
            return "v${sdf.format(Date())}.1"
        }

        // Match semantic version like v1.2.3 or 1.2.3
        val semver3 = Regex("^(v?)(\\d+)\\.(\\d+)\\.(\\d+)(.*)$").find(clean)
        if (semver3 != null) {
            val prefix = semver3.groupValues[1].ifEmpty { "v" }
            val major = semver3.groupValues[2].toInt()
            val minor = semver3.groupValues[3].toInt()
            val patch = semver3.groupValues[4].toInt() + 1
            return "$prefix$major.$minor.$patch"
        }

        // Match 2-part version like v1.2 or 2.0
        val semver2 = Regex("^(v?)(\\d+)\\.(\\d+)$").find(clean)
        if (semver2 != null) {
            val prefix = semver2.groupValues[1].ifEmpty { "v" }
            val major = semver2.groupValues[2].toInt()
            val minor = semver2.groupValues[3].toInt()
            return "$prefix$major.$minor.1"
        }

        // Fallback: append patch month/day suffix
        val stamp = SimpleDateFormat("yyMMdd", Locale.US).format(Date())
        val base = clean.removePrefix("v").substringBefore("-patch")
        return "v$base-patch.$stamp"
    }

    fun buildPatchLogMarkdown(
        existingContent: String?,
        tag: String,
        notes: String
    ): String {
        val header = "# Monthly Patch History\n\nAutomatically maintained patch and security log.\n\n---\n\n"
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

        // Match versionCode = 12 or versionCode 12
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

        // Match versionName = "1.2.3" or versionName "1.2.3"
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
