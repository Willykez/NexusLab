package com.example.core.github

import android.net.Uri
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

class GitHubApiException(val code: Int, message: String) : Exception(message)

/**
 * Lightweight GitHub REST API v3 client backed by OkHttp and org.json.
 * Strictly pinned to https://api.github.com with redirects disabled so bearer tokens cannot leak.
 */
class GitHubApiClient {
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .writeTimeout(25, TimeUnit.SECONDS)
        .followRedirects(false)
        .followSslRedirects(false)
        .build()

    private val jsonMedia = "application/json; charset=utf-8".toMediaType()

    @Volatile
    var lastRateRemaining: Int = -1
        private set

    @Volatile
    var lastRateLimit: Int = -1
        private set

    suspend fun fetchAccount(token: String): GitHubAccount = withContext(Dispatchers.IO) {
        val (body, headers) = execute(token, "GET", "/user")
        val obj = JSONObject(body)
        val scopes = headers["X-OAuth-Scopes"]
            ?.split(",")
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?: emptyList()
        GitHubAccount(
            login = obj.optString("login"),
            displayName = obj.optString("name").takeIf { it.isNotBlank() && it != "null" } ?: obj.optString("login"),
            bio = obj.optString("bio").takeIf { it != "null" }.orEmpty(),
            publicRepos = obj.optInt("public_repos", 0),
            privateRepos = obj.optInt("total_private_repos", obj.optInt("owned_private_repos", 0)),
            scopes = scopes,
            rateLimitRemaining = lastRateRemaining,
            rateLimitLimit = lastRateLimit,
            lastSyncedAt = System.currentTimeMillis()
        )
    }

    suspend fun listRepositories(token: String): List<GitHubRepo> = withContext(Dispatchers.IO) {
        val (body, _) = execute(
            token,
            "GET",
            "/user/repos?per_page=50&sort=updated&affiliation=owner,collaborator,organization_member"
        )
        val arr = JSONArray(body)
        val starredSet = runCatching { fetchStarredFullNames(token) }.getOrDefault(emptySet())
        buildList(arr.length()) {
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val fullName = o.optString("full_name")
                val ownerObj = o.optJSONObject("owner")
                val licenseObj = o.optJSONObject("license")
                add(
                    GitHubRepo(
                        id = o.optLong("id"),
                        name = o.optString("name"),
                        fullName = fullName,
                        ownerLogin = ownerObj?.optString("login").orEmpty(),
                        description = o.optString("description").takeIf { it != "null" }.orEmpty()
                            .ifBlank { "GitHub repository" },
                        htmlUrl = safeGitHubUrl(o.optString("html_url")),
                        defaultBranch = o.optString("default_branch", "main").ifBlank { "main" },
                        primaryLanguage = o.optString("language").takeIf { it.isNotBlank() && it != "null" } ?: "Code",
                        isPrivate = o.optBoolean("private", false),
                        isArchived = o.optBoolean("archived", false),
                        starsCount = o.optInt("stargazers_count", 0),
                        watchersCount = o.optInt("watchers_count", 0),
                        forksCount = o.optInt("forks_count", 0),
                        openIssuesCount = o.optInt("open_issues_count", 0),
                        license = licenseObj?.optString("spdx_id")?.takeIf { it.isNotBlank() && it != "null" && it != "NOASSERTION" } ?: "None",
                        updatedAtMillis = parseIsoTime(o.optString("pushed_at").ifBlank { o.optString("updated_at") }),
                        isStarred = fullName in starredSet
                    )
                )
            }
        }
    }

    private fun fetchStarredFullNames(token: String): Set<String> {
        val (body, _) = execute(token, "GET", "/user/starred?per_page=100")
        val arr = JSONArray(body)
        return buildSet {
            for (i in 0 until arr.length()) {
                add(arr.getJSONObject(i).optString("full_name"))
            }
        }
    }

    suspend fun createRepository(
        token: String,
        name: String,
        description: String,
        isPrivate: Boolean,
        autoInit: Boolean
    ): GitHubRepo = withContext(Dispatchers.IO) {
        val cleanName = name.trim()
        require(REPO_NAME_REGEX.matches(cleanName)) {
            "Repository name may only contain letters, numbers, dots, dashes, or underscores."
        }
        val payload = JSONObject()
            .put("name", cleanName)
            .put("description", description.trim())
            .put("private", isPrivate)
            .put("auto_init", autoInit)
        val (body, _) = execute(token, "POST", "/user/repos", payload.toString())
        val o = JSONObject(body)
        val ownerObj = o.optJSONObject("owner")
        GitHubRepo(
            id = o.optLong("id"),
            name = o.optString("name"),
            fullName = o.optString("full_name"),
            ownerLogin = ownerObj?.optString("login").orEmpty(),
            description = o.optString("description").takeIf { it != "null" }.orEmpty(),
            htmlUrl = safeGitHubUrl(o.optString("html_url")),
            defaultBranch = o.optString("default_branch", "main").ifBlank { "main" },
            primaryLanguage = "Code",
            isPrivate = o.optBoolean("private", isPrivate),
            isArchived = o.optBoolean("archived", false),
            starsCount = 0,
            watchersCount = 0,
            forksCount = 0,
            openIssuesCount = 0,
            license = "None",
            updatedAtMillis = System.currentTimeMillis(),
            isStarred = false
        )
    }

    suspend fun updateRepository(
        token: String,
        fullName: String,
        description: String,
        isPrivate: Boolean
    ): Unit = withContext(Dispatchers.IO) {
        val (owner, repo) = parseOwnerRepo(fullName)
        val payload = JSONObject()
            .put("description", description.trim())
            .put("private", isPrivate)
        execute(token, "PATCH", "/repos/${enc(owner)}/${enc(repo)}", payload.toString())
    }

    suspend fun setStarred(token: String, fullName: String, star: Boolean): Unit = withContext(Dispatchers.IO) {
        val (owner, repo) = parseOwnerRepo(fullName)
        val method = if (star) "PUT" else "DELETE"
        execute(token, method, "/user/starred/${enc(owner)}/${enc(repo)}", if (star) "" else null)
    }

    suspend fun listBranches(token: String, fullName: String): List<GitHubBranch> = withContext(Dispatchers.IO) {
        val (owner, repo) = parseOwnerRepo(fullName)
        val (body, _) = execute(token, "GET", "/repos/${enc(owner)}/${enc(repo)}/branches?per_page=30")
        val arr = JSONArray(body)
        buildList(arr.length()) {
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(
                    GitHubBranch(
                        name = o.optString("name"),
                        sha = o.optJSONObject("commit")?.optString("sha").orEmpty(),
                        isProtected = o.optBoolean("protected", false)
                    )
                )
            }
        }
    }

    suspend fun listContents(
        token: String,
        fullName: String,
        path: String = "",
        branch: String = "main"
    ): List<GitHubContentItem> = withContext(Dispatchers.IO) {
        val (owner, repo) = parseOwnerRepo(fullName)
        val cleanPath = encodeRepoPath(path)
        val suffix = if (cleanPath.isEmpty()) "" else "/$cleanPath"
        val (body, _) = execute(
            token,
            "GET",
            "/repos/${enc(owner)}/${enc(repo)}/contents$suffix?ref=${enc(branch)}"
        )
        val trimmed = body.trim()
        if (!trimmed.startsWith("[")) return@withContext emptyList()
        val arr = JSONArray(trimmed)
        buildList(arr.length()) {
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(
                    GitHubContentItem(
                        path = o.optString("path"),
                        name = o.optString("name"),
                        type = o.optString("type", "file"),
                        sizeBytes = o.optLong("size", 0L),
                        sha = o.optString("sha")
                    )
                )
            }
        }.sortedWith(compareBy<GitHubContentItem>({ it.type != "dir" }, { it.name.lowercase() }))
    }

    suspend fun fetchFileContent(
        token: String,
        fullName: String,
        path: String,
        branch: String
    ): GitHubFileContent = withContext(Dispatchers.IO) {
        val (owner, repo) = parseOwnerRepo(fullName)
        val cleanPath = encodeRepoPath(path)
        require(cleanPath.isNotEmpty()) { "File path cannot be empty." }
        val (body, _) = execute(
            token,
            "GET",
            "/repos/${enc(owner)}/${enc(repo)}/contents/$cleanPath?ref=${enc(branch)}"
        )
        val o = JSONObject(body)
        val size = o.optLong("size", 0L)
        val name = o.optString("name", path.substringAfterLast('/'))
        val sha = o.optString("sha")
        val lang = guessLanguage(name)
        if (size > MAX_TEXT_BYTES) {
            return@withContext GitHubFileContent(
                path = path,
                name = name,
                sha = sha,
                sizeBytes = size,
                content = "",
                language = lang,
                isBinaryOrTooLarge = true
            )
        }
        val encoding = o.optString("encoding")
        val rawContent = if (encoding == "base64") {
            val cleaned = o.optString("content").replace("\n", "").replace("\r", "")
            val bytes = Base64.decode(cleaned, Base64.DEFAULT)
            val hasNull = bytes.take(1024).any { it == 0.toByte() }
            if (hasNull) {
                return@withContext GitHubFileContent(path, name, sha, size, "", lang, isBinaryOrTooLarge = true)
            }
            String(bytes, Charsets.UTF_8)
        } else {
            o.optString("content")
        }
        GitHubFileContent(path, name, sha, size, rawContent, lang, isBinaryOrTooLarge = false)
    }

    suspend fun fetchReadme(token: String, fullName: String, branch: String): String = withContext(Dispatchers.IO) {
        try {
            val (owner, repo) = parseOwnerRepo(fullName)
            val (body, _) = execute(token, "GET", "/repos/${enc(owner)}/${enc(repo)}/readme?ref=${enc(branch)}")
            val o = JSONObject(body)
            val cleaned = o.optString("content").replace("\n", "").replace("\r", "")
            if (cleaned.isBlank()) "" else String(Base64.decode(cleaned, Base64.DEFAULT), Charsets.UTF_8)
        } catch (_: Exception) {
            ""
        }
    }

    suspend fun putFileContent(
        token: String,
        fullName: String,
        path: String,
        branch: String,
        content: String,
        commitMessage: String,
        existingSha: String? = null
    ): GitHubFileContent = withContext(Dispatchers.IO) {
        val (owner, repo) = parseOwnerRepo(fullName)
        val cleanPath = encodeRepoPath(path)
        require(cleanPath.isNotEmpty()) { "File path cannot be empty." }
        val encodedContent = Base64.encodeToString(content.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
        val payload = JSONObject()
            .put("message", commitMessage.trim().ifBlank { "Update $path" })
            .put("content", encodedContent)
            .put("branch", branch)
        if (!existingSha.isNullOrBlank()) {
            payload.put("sha", existingSha)
        }
        val (body, _) = execute(
            token,
            "PUT",
            "/repos/${enc(owner)}/${enc(repo)}/contents/$cleanPath",
            payload.toString()
        )
        val root = JSONObject(body)
        val contentObj = root.optJSONObject("content")
        val newSha = contentObj?.optString("sha").orEmpty()
        val name = contentObj?.optString("name").orEmpty().ifBlank { path.substringAfterLast('/') }
        GitHubFileContent(
            path = path.trim('/'),
            name = name,
            sha = newSha,
            sizeBytes = content.toByteArray(Charsets.UTF_8).size.toLong(),
            content = content,
            language = guessLanguage(name)
        )
    }

    suspend fun listCommits(token: String, fullName: String, branch: String): List<GitHubCommit> = withContext(Dispatchers.IO) {
        val (owner, repo) = parseOwnerRepo(fullName)
        val (body, _) = execute(token, "GET", "/repos/${enc(owner)}/${enc(repo)}/commits?sha=${enc(branch)}&per_page=25")
        val arr = JSONArray(body)
        buildList(arr.length()) {
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val sha = o.optString("sha")
                val commitObj = o.optJSONObject("commit")
                val authorObj = commitObj?.optJSONObject("author")
                val ghAuthor = o.optJSONObject("author")
                val message = commitObj?.optString("message").orEmpty().lineSequence().firstOrNull().orEmpty()
                add(
                    GitHubCommit(
                        sha = sha,
                        shortHash = sha.take(7),
                        message = message.ifBlank { "Commit" },
                        authorName = ghAuthor?.optString("login")?.takeIf { it.isNotBlank() && it != "null" }
                            ?: authorObj?.optString("name").orEmpty().ifBlank { "Unknown" },
                        createdAtMillis = parseIsoTime(authorObj?.optString("date").orEmpty())
                    )
                )
            }
        }
    }

    suspend fun listIssues(token: String, fullName: String): List<GitHubIssue> = withContext(Dispatchers.IO) {
        val (owner, repo) = parseOwnerRepo(fullName)
        val (body, _) = execute(token, "GET", "/repos/${enc(owner)}/${enc(repo)}/issues?state=all&per_page=40")
        val arr = JSONArray(body)
        buildList {
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                // Skip pull requests returned by the issues endpoint
                if (o.has("pull_request")) continue
                val labelsArr = o.optJSONArray("labels")
                val labels = buildList {
                    if (labelsArr != null) {
                        for (j in 0 until labelsArr.length()) {
                            add(labelsArr.getJSONObject(j).optString("name"))
                        }
                    }
                }
                add(
                    GitHubIssue(
                        number = o.optInt("number"),
                        title = o.optString("title"),
                        body = o.optString("body").takeIf { it != "null" }.orEmpty(),
                        state = o.optString("state", "open"),
                        authorLogin = o.optJSONObject("user")?.optString("login").orEmpty(),
                        labels = labels,
                        commentsCount = o.optInt("comments", 0),
                        createdAtMillis = parseIsoTime(o.optString("created_at")),
                        updatedAtMillis = parseIsoTime(o.optString("updated_at"))
                    )
                )
            }
        }
    }

    suspend fun createIssue(
        token: String,
        fullName: String,
        title: String,
        bodyText: String,
        labels: List<String>
    ): GitHubIssue = withContext(Dispatchers.IO) {
        val (owner, repo) = parseOwnerRepo(fullName)
        val payload = JSONObject()
            .put("title", title.trim())
            .put("body", bodyText.trim())
        if (labels.isNotEmpty()) {
            payload.put("labels", JSONArray(labels))
        }
        val (body, _) = execute(token, "POST", "/repos/${enc(owner)}/${enc(repo)}/issues", payload.toString())
        val o = JSONObject(body)
        GitHubIssue(
            number = o.optInt("number"),
            title = o.optString("title"),
            body = o.optString("body").takeIf { it != "null" }.orEmpty(),
            state = o.optString("state", "open"),
            authorLogin = o.optJSONObject("user")?.optString("login").orEmpty(),
            labels = labels,
            commentsCount = 0,
            createdAtMillis = System.currentTimeMillis(),
            updatedAtMillis = System.currentTimeMillis()
        )
    }

    suspend fun setIssueState(
        token: String,
        fullName: String,
        issueNumber: Int,
        state: String
    ): Unit = withContext(Dispatchers.IO) {
        val (owner, repo) = parseOwnerRepo(fullName)
        require(issueNumber > 0) { "Invalid issue number" }
        val normalized = if (state == "closed") "closed" else "open"
        val payload = JSONObject().put("state", normalized)
        execute(
            token,
            "PATCH",
            "/repos/${enc(owner)}/${enc(repo)}/issues/$issueNumber",
            payload.toString()
        )
    }

    suspend fun listPullRequests(token: String, fullName: String): List<GitHubPullRequest> = withContext(Dispatchers.IO) {
        val (owner, repo) = parseOwnerRepo(fullName)
        val (body, _) = execute(token, "GET", "/repos/${enc(owner)}/${enc(repo)}/pulls?state=all&per_page=20")
        val arr = JSONArray(body)
        buildList(arr.length()) {
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(
                    GitHubPullRequest(
                        number = o.optInt("number"),
                        title = o.optString("title"),
                        state = o.optString("state", "open"),
                        isMerged = !o.optString("merged_at").let { it.isBlank() || it == "null" },
                        isDraft = o.optBoolean("draft", false),
                        authorLogin = o.optJSONObject("user")?.optString("login").orEmpty(),
                        headBranch = o.optJSONObject("head")?.optString("ref").orEmpty(),
                        baseBranch = o.optJSONObject("base")?.optString("ref").orEmpty(),
                        updatedAtMillis = parseIsoTime(o.optString("updated_at"))
                    )
                )
            }
        }
    }

    suspend fun listWorkflowRuns(token: String, fullName: String): List<GitHubWorkflowRun> = withContext(Dispatchers.IO) {
        try {
            val (owner, repo) = parseOwnerRepo(fullName)
            val (body, _) = execute(token, "GET", "/repos/${enc(owner)}/${enc(repo)}/actions/runs?per_page=12")
            val root = JSONObject(body)
            val arr = root.optJSONArray("workflow_runs") ?: return@withContext emptyList()
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        GitHubWorkflowRun(
                            id = o.optLong("id"),
                            name = o.optString("name", "Workflow"),
                            headBranch = o.optString("head_branch", "main"),
                            status = o.optString("status", "completed"),
                            conclusion = o.optString("conclusion").takeIf { it != "null" }.orEmpty(),
                            actorLogin = o.optJSONObject("actor")?.optString("login").orEmpty(),
                            runNumber = o.optInt("run_number", 0),
                            updatedAtMillis = parseIsoTime(o.optString("updated_at"))
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun rerunWorkflow(token: String, fullName: String, runId: Long): Unit = withContext(Dispatchers.IO) {
        val (owner, repo) = parseOwnerRepo(fullName)
        execute(token, "POST", "/repos/${enc(owner)}/${enc(repo)}/actions/runs/$runId/rerun", "")
    }

    private fun execute(
        token: String,
        method: String,
        pathAndQuery: String,
        jsonBody: String? = null
    ): Pair<String, okhttp3.Headers> {
        require(pathAndQuery.startsWith("/")) { "Invalid API path" }
        val url = "$BASE_URL$pathAndQuery"
        val builder = Request.Builder()
            .url(url)
            .header("Accept", "application/vnd.github+json")
            .header("X-GitHub-Api-Version", "2022-11-28")
            .header("Authorization", "Bearer ${token.trim()}")
            .header("User-Agent", "NexusLab-Android")

        when (method) {
            "GET" -> builder.get()
            "POST" -> builder.post((jsonBody ?: "").toRequestBody(jsonMedia))
            "PUT" -> builder.put((jsonBody ?: "").toRequestBody(jsonMedia))
            "PATCH" -> builder.patch((jsonBody ?: "").toRequestBody(jsonMedia))
            "DELETE" -> if (jsonBody != null) builder.delete(jsonBody.toRequestBody(jsonMedia)) else builder.delete()
            else -> throw IllegalArgumentException("Unsupported HTTP method")
        }

        try {
            client.newCall(builder.build()).execute().use { resp ->
                resp.header("X-RateLimit-Remaining")?.toIntOrNull()?.let { lastRateRemaining = it }
                resp.header("X-RateLimit-Limit")?.toIntOrNull()?.let { lastRateLimit = it }
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    val serverMsg = runCatching { JSONObject(body).optString("message") }.getOrNull().orEmpty()
                    val friendly = when (resp.code) {
                        401 -> "Invalid or expired GitHub access token."
                        403 -> if (lastRateRemaining == 0) {
                            "GitHub API rate limit reached. Try again later."
                        } else {
                            serverMsg.ifBlank { "Access denied. Check token repository permissions." }
                        }
                        404 -> serverMsg.ifBlank { "Repository or resource not found (check repo scope)." }
                        409 -> serverMsg.ifBlank { "Conflict with remote branch state. Refresh and retry." }
                        422 -> serverMsg.ifBlank { "GitHub rejected this request." }
                        else -> serverMsg.ifBlank { "GitHub request failed (HTTP ${resp.code})." }
                    }
                    throw GitHubApiException(resp.code, friendly)
                }
                return body to resp.headers
            }
        } catch (e: GitHubApiException) {
            throw e
        } catch (_: IOException) {
            throw GitHubApiException(-1, "Unable to reach GitHub. Check your internet connection.")
        }
    }

    private fun parseOwnerRepo(fullName: String): Pair<String, String> {
        val parts = fullName.trim().split("/")
        require(parts.size == 2 && SEGMENT_REGEX.matches(parts[0]) && SEGMENT_REGEX.matches(parts[1])) {
            "Invalid repository identifier."
        }
        require(parts[0] != ".." && parts[1] != "..") { "Invalid repository identifier." }
        return parts[0] to parts[1]
    }

    private fun encodeRepoPath(path: String): String {
        val trimmed = path.trim().trim('/')
        if (trimmed.isEmpty()) return ""
        return trimmed.split("/")
            .filter { it.isNotEmpty() }
            .onEach { seg -> require(seg != "." && seg != "..") { "Invalid file path." } }
            .joinToString("/") { enc(it) }
    }

    private fun safeGitHubUrl(raw: String): String {
        val clean = raw.trim()
        return if (clean.startsWith("https://github.com/")) clean else ""
    }

    private fun enc(segment: String): String = Uri.encode(segment)

    private fun parseIsoTime(iso: String): Long {
        if (iso.isBlank() || iso == "null") return System.currentTimeMillis()
        return runCatching {
            val fmt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
            fmt.timeZone = TimeZone.getTimeZone("UTC")
            fmt.parse(iso)?.time ?: System.currentTimeMillis()
        }.getOrDefault(System.currentTimeMillis())
    }

    private fun guessLanguage(fileName: String): String = when (fileName.substringAfterLast('.', "").lowercase()) {
        "kt", "kts" -> "Kotlin"
        "java" -> "Java"
        "ts", "tsx" -> "TypeScript"
        "js", "jsx" -> "JavaScript"
        "py" -> "Python"
        "sql" -> "SQL"
        "md" -> "Markdown"
        "yml", "yaml" -> "YAML"
        "json" -> "JSON"
        "xml" -> "XML"
        "toml" -> "TOML"
        "sh" -> "Shell"
        "gradle" -> "Gradle"
        "pro" -> "ProGuard"
        else -> "Text"
    }

    companion object {
        private const val BASE_URL = "https://api.github.com"
        private const val MAX_TEXT_BYTES = 350_000L
        private val SEGMENT_REGEX = Regex("^[A-Za-z0-9._-]+$")
        private val REPO_NAME_REGEX = Regex("^[A-Za-z0-9._-]{1,100}$")
    }
}
