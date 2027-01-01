package com.patchpilot.app.network

import android.util.Base64
import com.patchpilot.app.data.AppSettings
import com.patchpilot.app.data.ManagedRepo
import com.patchpilot.app.data.PatchLogEntry
import com.patchpilot.app.data.PatchMode
import com.patchpilot.app.data.PatchNoteGenerator
import com.patchpilot.app.data.RemoteRepoItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.ConnectionSpec
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID
import java.util.concurrent.TimeUnit

class GitHubApiClient {

    private val client = OkHttpClient.Builder()
        .connectionSpecs(listOf(ConnectionSpec.MODERN_TLS, ConnectionSpec.COMPATIBLE_TLS))
        .followRedirects(false)
        .followSslRedirects(false)
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()
    private val baseUrl = "https://api.github.com"

    private fun Request.Builder.withGitHubHeaders(token: String): Request.Builder {
        return this
            .header("Accept", "application/vnd.github+json")
            .header("Authorization", "Bearer $token")
            .header("X-GitHub-Api-Version", "2022-11-28")
            .header("User-Agent", "PatchPilot-Android/2.1")
    }

    suspend fun verifyToken(token: String): Result<String> = withContext(Dispatchers.IO) {
        if (token.isBlank()) return@withContext Result.failure(Exception("Personal Access Token is required"))
        runCatching {
            val req = Request.Builder()
                .url("$baseUrl/user")
                .withGitHubHeaders(token.trim())
                .get()
                .build()
            client.newCall(req).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    val msg = runCatching { JSONObject(body).optString("message") }.getOrDefault("HTTP ${resp.code}")
                    throw Exception("Authentication failed (${resp.code}): $msg")
                }
                JSONObject(body).getString("login")
            }
        }
    }

    suspend fun fetchUserRepos(token: String): Result<List<RemoteRepoItem>> = withContext(Dispatchers.IO) {
        if (token.isBlank()) return@withContext Result.failure(Exception("Link your GitHub token in Security & Config first"))
        runCatching {
            val req = Request.Builder()
                .url("$baseUrl/user/repos?per_page=100&sort=updated&affiliation=owner")
                .withGitHubHeaders(token.trim())
                .get()
                .build()
            client.newCall(req).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    throw Exception("Unable to retrieve repositories (HTTP ${resp.code})")
                }
                val arr = JSONArray(body)
                val out = mutableListOf<RemoteRepoItem>()
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val ownerObj = obj.getJSONObject("owner")
                    out.add(
                        RemoteRepoItem(
                            owner = ownerObj.getString("login"),
                            repoName = obj.getString("name"),
                            defaultBranch = obj.optString("default_branch", "main"),
                            isPrivate = obj.optBoolean("private", false),
                            description = obj.optString("description", "")
                                .let { if (it == "null") "" else it }
                        )
                    )
                }
                out
            }
        }
    }

    private fun fetchLatestTag(token: String, owner: String, repo: String): String? {
        val relReq = Request.Builder()
            .url("$baseUrl/repos/$owner/$repo/releases/latest")
            .withGitHubHeaders(token)
            .get()
            .build()
        client.newCall(relReq).execute().use { resp ->
            if (resp.isSuccessful) {
                val tag = runCatching {
                    JSONObject(resp.body?.string().orEmpty()).optString("tag_name", "")
                }.getOrDefault("")
                if (tag.isNotBlank()) return tag
            }
        }

        val tagReq = Request.Builder()
            .url("$baseUrl/repos/$owner/$repo/tags?per_page=1")
            .withGitHubHeaders(token)
            .get()
            .build()
        client.newCall(tagReq).execute().use { resp ->
            if (resp.isSuccessful) {
                val arr = runCatching { JSONArray(resp.body?.string().orEmpty()) }.getOrNull()
                if (arr != null && arr.length() > 0) {
                    val tag = arr.getJSONObject(0).optString("name", "")
                    if (tag.isNotBlank()) return tag
                }
            }
        }
        return null
    }

    private data class RemoteFile(val sha: String, val decodedContent: String)

    private fun getFileContent(
        token: String,
        owner: String,
        repo: String,
        path: String,
        branch: String
    ): RemoteFile? {
        val req = Request.Builder()
            .url("$baseUrl/repos/$owner/$repo/contents/$path?ref=$branch")
            .withGitHubHeaders(token)
            .get()
            .build()
        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return null
            val obj = JSONObject(resp.body?.string().orEmpty())
            val sha = obj.optString("sha", "")
            val encoded = obj.optString("content", "").replace("\n", "")
            val decoded = if (encoded.isNotBlank()) {
                String(Base64.decode(encoded, Base64.DEFAULT), Charsets.UTF_8)
            } else ""
            return RemoteFile(sha, decoded)
        }
    }

    private fun putFileContent(
        token: String,
        owner: String,
        repo: String,
        path: String,
        branch: String,
        content: String,
        message: String,
        existingSha: String?
    ) {
        val encoded = Base64.encodeToString(content.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
        val payload = JSONObject().apply {
            put("message", message)
            put("content", encoded)
            put("branch", branch)
            if (!existingSha.isNullOrBlank()) {
                put("sha", existingSha)
            }
        }
        val req = Request.Builder()
            .url("$baseUrl/repos/$owner/$repo/contents/$path")
            .withGitHubHeaders(token)
            .put(payload.toString().toRequestBody(jsonMediaType))
            .build()
        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) {
                val errBody = resp.body?.string().orEmpty()
                val msg = runCatching { JSONObject(errBody).optString("message") }.getOrDefault("HTTP ${resp.code}")
                throw Exception("Commit to $path failed: $msg")
            }
        }
    }

    private fun createGitHubRelease(
        token: String,
        owner: String,
        repo: String,
        tagName: String,
        releaseName: String,
        body: String,
        branch: String
    ) {
        val payload = JSONObject().apply {
            put("tag_name", tagName)
            put("target_commitish", branch)
            put("name", releaseName)
            put("body", body)
            put("draft", false)
            put("prerelease", false)
        }
        val req = Request.Builder()
            .url("$baseUrl/repos/$owner/$repo/releases")
            .withGitHubHeaders(token)
            .post(payload.toString().toRequestBody(jsonMediaType))
            .build()
        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) {
                val errBody = resp.body?.string().orEmpty()
                val msg = runCatching { JSONObject(errBody).optString("message") }.getOrDefault("HTTP ${resp.code}")
                throw Exception("Release publish failed: $msg")
            }
        }
    }

    private fun triggerWorkflowDispatch(
        token: String,
        owner: String,
        repo: String,
        workflowFile: String,
        branch: String
    ): Boolean {
        if (workflowFile.isBlank()) return false
        val payload = JSONObject().apply {
            put("ref", branch)
        }
        val req = Request.Builder()
            .url("$baseUrl/repos/$owner/$repo/actions/workflows/$workflowFile/dispatches")
            .withGitHubHeaders(token)
            .post(payload.toString().toRequestBody(jsonMediaType))
            .build()
        client.newCall(req).execute().use { resp ->
            return resp.isSuccessful
        }
    }

    suspend fun runPatchForRepo(
        repo: ManagedRepo,
        settings: AppSettings,
        onStage: (String) -> Unit = {}
    ): Pair<PatchLogEntry, String?> = withContext(Dispatchers.IO) {
        val token = settings.githubToken.trim()
        if (token.isBlank()) {
            val fail = PatchLogEntry(
                id = UUID.randomUUID().toString(),
                repoFullName = repo.fullName,
                displayName = repo.displayName,
                tagCreated = "-",
                success = false,
                summary = "GitHub Personal Access Token not configured",
                notes = "",
                timestamp = System.currentTimeMillis()
            )
            return@withContext Pair(fail, null)
        }

        try {
            onStage("Resolving latest release tag...")
            val latestTag = fetchLatestTag(token, repo.owner, repo.repoName)
                ?: repo.lastKnownTag.ifBlank { null }
            val nextTag = PatchNoteGenerator.computeNextPatchTag(latestTag)
            val preview = PatchNoteGenerator.buildPreviewModel(
                appName = repo.displayName,
                tag = nextTag,
                style = settings.patchStyle,
                customTemplate = settings.customNotesTemplate,
                seed = PatchNoteGenerator.dailyDeterministicSeed(repo.fullName.hashCode())
            )
            val notes = preview.markdown
            val releaseTitle = PatchNoteGenerator.generateReleaseTitle(repo.displayName, nextTag)

            val actionsDone = mutableListOf<String>()

            if (repo.patchMode == PatchMode.SAFE_LOG_AND_RELEASE ||
                repo.patchMode == PatchMode.BUMP_GRADLE_AND_RELEASE
            ) {
                onStage("Updating PATCH_LOG.md...")
                val existingLog = getFileContent(
                    token, repo.owner, repo.repoName, "PATCH_LOG.md", repo.defaultBranch
                )
                val updatedLog = PatchNoteGenerator.buildPatchLogMarkdown(
                    existingLog?.decodedContent, nextTag, notes
                )
                putFileContent(
                    token = token,
                    owner = repo.owner,
                    repo = repo.repoName,
                    path = "PATCH_LOG.md",
                    branch = repo.defaultBranch,
                    content = updatedLog,
                    message = "chore(release): security & maintenance patch $nextTag (${PatchNoteGenerator.currentIsoDate()})",
                    existingSha = existingLog?.sha
                )
                actionsDone.add("PATCH_LOG.md updated")
            }

            if (repo.patchMode == PatchMode.BUMP_GRADLE_AND_RELEASE) {
                onStage("Incrementing Gradle version...")
                val ktsFile = getFileContent(
                    token, repo.owner, repo.repoName, "app/build.gradle.kts", repo.defaultBranch
                )
                val groovyFile = if (ktsFile == null) {
                    getFileContent(token, repo.owner, repo.repoName, "app/build.gradle", repo.defaultBranch)
                } else null

                val targetPath = if (ktsFile != null) "app/build.gradle.kts" else "app/build.gradle"
                val targetFile = ktsFile ?: groovyFile

                if (targetFile != null) {
                    val (newGradle, didChange) = PatchNoteGenerator.bumpGradleContent(targetFile.decodedContent)
                    if (didChange) {
                        putFileContent(
                            token = token,
                            owner = repo.owner,
                            repo = repo.repoName,
                            path = targetPath,
                            branch = repo.defaultBranch,
                            content = newGradle,
                            message = "chore(version): bump build metadata for $nextTag",
                            existingSha = targetFile.sha
                        )
                        actionsDone.add("Gradle incremented")
                    }
                }
            }

            onStage("Publishing Release $nextTag...")
            createGitHubRelease(
                token = token,
                owner = repo.owner,
                repo = repo.repoName,
                tagName = nextTag,
                releaseName = releaseTitle,
                body = notes,
                branch = repo.defaultBranch
            )
            actionsDone.add("Release $nextTag published")

            if (repo.workflowFile.isNotBlank()) {
                onStage("Dispatching ${repo.workflowFile}...")
                val triggered = triggerWorkflowDispatch(
                    token, repo.owner, repo.repoName, repo.workflowFile.trim(), repo.defaultBranch
                )
                if (triggered) actionsDone.add("Workflow dispatched")
            }

            val log = PatchLogEntry(
                id = UUID.randomUUID().toString(),
                repoFullName = repo.fullName,
                displayName = repo.displayName,
                tagCreated = nextTag,
                success = true,
                summary = actionsDone.joinToString(" • "),
                notes = notes,
                timestamp = System.currentTimeMillis()
            )
            Pair(log, nextTag)
        } catch (e: Exception) {
            val log = PatchLogEntry(
                id = UUID.randomUUID().toString(),
                repoFullName = repo.fullName,
                displayName = repo.displayName,
                tagCreated = "-",
                success = false,
                summary = e.message ?: "Unexpected GitHub API error",
                notes = "",
                timestamp = System.currentTimeMillis()
            )
            Pair(log, null)
        }
    }
}
