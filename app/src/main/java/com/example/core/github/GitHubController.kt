package com.example.core.github

import com.example.core.database.NexusDao
import com.example.core.database.ProjectCommitEntity
import com.example.core.database.ProjectEntity
import com.example.core.database.ProjectFileEntity
import com.example.core.database.ProjectTaskEntity
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Coordinates encrypted token storage, live GitHub REST API calls, and offline-first Room caching.
 */
class GitHubController(
    private val dao: NexusDao,
    private val tokenStore: GitHubTokenStore,
    private val api: GitHubApiClient = GitHubApiClient(),
    private val onToast: (String) -> Unit
) {
    private val _connectionState = MutableStateFlow(
        GitHubConnectionState(
            isConnected = tokenStore.hasToken(),
            account = tokenStore.readAccount()
        )
    )
    val connectionState: StateFlow<GitHubConnectionState> = _connectionState.asStateFlow()

    private val _liveRepo = MutableStateFlow<GitHubRepoLiveBundle?>(null)
    val liveRepo: StateFlow<GitHubRepoLiveBundle?> = _liveRepo.asStateFlow()

    private val _currentDirPath = MutableStateFlow("")
    val currentDirPath: StateFlow<String> = _currentDirPath.asStateFlow()

    private val _isRepoBusy = MutableStateFlow(false)
    val isRepoBusy: StateFlow<Boolean> = _isRepoBusy.asStateFlow()

    private val _openRemoteFile = MutableStateFlow<GitHubFileContent?>(null)
    val openRemoteFile: StateFlow<GitHubFileContent?> = _openRemoteFile.asStateFlow()

    private fun refreshRateLimit(account: GitHubAccount): GitHubAccount {
        return account.copy(
            rateLimitRemaining = if (api.lastRateRemaining >= 0) api.lastRateRemaining else account.rateLimitRemaining,
            rateLimitLimit = if (api.lastRateLimit >= 0) api.lastRateLimit else account.rateLimitLimit
        )
    }

    suspend fun connect(rawToken: String, communityId: String): Result<GitHubAccount> {
        val token = rawToken.trim()
        if (token.isEmpty()) {
            val err = IllegalArgumentException("Please paste your GitHub personal access token.")
            _connectionState.value = _connectionState.value.copy(errorMessage = err.message)
            return Result.failure(err)
        }
        _connectionState.value = _connectionState.value.copy(isSyncing = true, errorMessage = null)
        return try {
            val account = api.fetchAccount(token)
            tokenStore.saveToken(token)
            tokenStore.saveAccount(account)
            val repos = api.listRepositories(token)
            cacheRepositories(communityId, repos)
            val updated = refreshRateLimit(account).copy(lastSyncedAt = System.currentTimeMillis())
            tokenStore.saveAccount(updated)
            _connectionState.value = GitHubConnectionState(isConnected = true, isSyncing = false, account = updated)
            onToast("Connected to GitHub as @${updated.login} (${repos.size} repos synced)")
            Result.success(updated)
        } catch (e: Exception) {
            val msg = e.message ?: "Failed to verify GitHub token."
            _connectionState.value = _connectionState.value.copy(isSyncing = false, errorMessage = msg)
            Result.failure(e)
        }
    }

    suspend fun disconnect(communityId: String) {
        tokenStore.clear()
        dao.deleteGitHubProjects(communityId)
        _liveRepo.value = null
        _openRemoteFile.value = null
        _currentDirPath.value = ""
        _connectionState.value = GitHubConnectionState(isConnected = false)
        onToast("GitHub disconnected and token wiped")
    }

    suspend fun syncRepositories(communityId: String) {
        val token = tokenStore.readToken() ?: run {
            _connectionState.value = GitHubConnectionState(isConnected = false, errorMessage = "Reconnect GitHub token.")
            return
        }
        _connectionState.value = _connectionState.value.copy(isSyncing = true, errorMessage = null)
        try {
            val account = api.fetchAccount(token)
            val repos = api.listRepositories(token)
            cacheRepositories(communityId, repos)
            val updated = refreshRateLimit(account).copy(lastSyncedAt = System.currentTimeMillis())
            tokenStore.saveAccount(updated)
            _connectionState.value = GitHubConnectionState(isConnected = true, isSyncing = false, account = updated)
            onToast("Synced ${repos.size} repositories from GitHub")
        } catch (e: Exception) {
            val msg = e.message ?: "Unable to sync GitHub repositories."
            _connectionState.value = _connectionState.value.copy(isSyncing = false, errorMessage = msg)
            onToast(msg)
        }
    }

    private suspend fun cacheRepositories(communityId: String, repos: List<GitHubRepo>) {
        val entities = repos.map { r ->
            ProjectEntity(
                id = "gh-${r.id}",
                communityId = communityId,
                name = r.name,
                description = r.description,
                status = if (r.isArchived) "COMPLETED" else "ACTIVE",
                repositoryUrl = r.htmlUrl,
                milestoneTitle = if (r.isPrivate) "Private" else "Public",
                contributorCount = 1,
                defaultBranch = r.defaultBranch,
                primaryLanguage = r.primaryLanguage,
                starsCount = r.starsCount,
                watchersCount = r.watchersCount,
                isStarred = r.isStarred,
                license = r.license,
                readmeMarkdown = "",
                isGitHubLinked = true,
                githubFullName = r.fullName,
                isPrivate = r.isPrivate,
                forksCount = r.forksCount,
                openIssuesCount = r.openIssuesCount,
                updatedAt = r.updatedAtMillis
            )
        }
        dao.insertProjects(entities)
    }

    suspend fun createRepository(
        communityId: String,
        name: String,
        description: String,
        isPrivate: Boolean,
        autoInit: Boolean
    ): Result<ProjectEntity> {
        val token = tokenStore.readToken() ?: return Result.failure(IllegalStateException("Connect GitHub first."))
        _connectionState.value = _connectionState.value.copy(isSyncing = true, errorMessage = null)
        return try {
            val repo = api.createRepository(token, name, description, isPrivate, autoInit)
            val entity = ProjectEntity(
                id = "gh-${repo.id}",
                communityId = communityId,
                name = repo.name,
                description = repo.description.ifBlank { "GitHub repository" },
                status = "ACTIVE",
                repositoryUrl = repo.htmlUrl,
                milestoneTitle = if (repo.isPrivate) "Private" else "Public",
                contributorCount = 1,
                defaultBranch = repo.defaultBranch,
                primaryLanguage = repo.primaryLanguage,
                starsCount = 0,
                watchersCount = 0,
                isStarred = false,
                license = repo.license,
                isGitHubLinked = true,
                githubFullName = repo.fullName,
                isPrivate = repo.isPrivate,
                forksCount = 0,
                openIssuesCount = 0,
                updatedAt = System.currentTimeMillis()
            )
            dao.upsertProject(entity)
            updateAccountRateLimit()
            _connectionState.value = _connectionState.value.copy(isSyncing = false)
            onToast("Created repository ${repo.fullName}")
            Result.success(entity)
        } catch (e: Exception) {
            val msg = e.message ?: "Failed to create repository."
            _connectionState.value = _connectionState.value.copy(isSyncing = false, errorMessage = msg)
            onToast(msg)
            Result.failure(e)
        }
    }

    suspend fun updateRepository(project: ProjectEntity, description: String, isPrivate: Boolean): Boolean {
        val token = tokenStore.readToken() ?: return false
        _isRepoBusy.value = true
        return try {
            api.updateRepository(token, project.githubFullName, description, isPrivate)
            dao.upsertProject(
                project.copy(
                    description = description.trim(),
                    isPrivate = isPrivate,
                    milestoneTitle = if (isPrivate) "Private" else "Public",
                    updatedAt = System.currentTimeMillis()
                )
            )
            updateAccountRateLimit()
            onToast("Repository settings updated")
            true
        } catch (e: Exception) {
            onToast(e.message ?: "Failed to update repository.")
            false
        } finally {
            _isRepoBusy.value = false
        }
    }

    suspend fun toggleStar(project: ProjectEntity): Boolean {
        val token = tokenStore.readToken() ?: return false
        val newStar = !project.isStarred
        return try {
            api.setStarred(token, project.githubFullName, newStar)
            dao.upsertProject(
                project.copy(
                    isStarred = newStar,
                    starsCount = (project.starsCount + if (newStar) 1 else -1).coerceAtLeast(0)
                )
            )
            updateAccountRateLimit()
            true
        } catch (e: Exception) {
            onToast(e.message ?: "Could not update star on GitHub.")
            false
        }
    }

    suspend fun loadRepo(project: ProjectEntity, requestedBranch: String? = null) {
        if (!project.isGitHubLinked || project.githubFullName.isBlank()) return
        val token = tokenStore.readToken() ?: return
        val branch = requestedBranch?.takeIf { it.isNotBlank() } ?: project.defaultBranch
        _isRepoBusy.value = true
        _currentDirPath.value = ""
        _openRemoteFile.value = null
        try {
            val bundle = coroutineScope {
                val branchesD = async { runCatching { api.listBranches(token, project.githubFullName) }.getOrDefault(emptyList()) }
                val itemsD = async { runCatching { api.listContents(token, project.githubFullName, "", branch) }.getOrDefault(emptyList()) }
                val commitsD = async { runCatching { api.listCommits(token, project.githubFullName, branch) }.getOrDefault(emptyList()) }
                val issuesD = async { runCatching { api.listIssues(token, project.githubFullName) }.getOrDefault(emptyList()) }
                val pullsD = async { runCatching { api.listPullRequests(token, project.githubFullName) }.getOrDefault(emptyList()) }
                val runsD = async { runCatching { api.listWorkflowRuns(token, project.githubFullName) }.getOrDefault(emptyList()) }
                val readmeD = async { api.fetchReadme(token, project.githubFullName, branch) }
                GitHubRepoLiveBundle(
                    fullName = project.githubFullName,
                    branch = branch,
                    branches = branchesD.await(),
                    items = itemsD.await(),
                    commits = commitsD.await(),
                    issues = issuesD.await(),
                    pulls = pullsD.await(),
                    runs = runsD.await(),
                    readmeMarkdown = readmeD.await()
                )
            }
            _liveRepo.value = bundle

            // Cache snapshot into Room for offline browsing
            if (bundle.readmeMarkdown.isNotBlank()) {
                dao.upsertProject(project.copy(readmeMarkdown = bundle.readmeMarkdown, openIssuesCount = bundle.issues.count { it.state == "open" }))
            }
            if (bundle.commits.isNotEmpty()) {
                dao.deleteProjectCommits(project.id)
                dao.insertProjectCommits(
                    bundle.commits.map { c ->
                        ProjectCommitEntity(
                            id = "${project.id}-${c.sha.take(12)}",
                            projectId = project.id,
                            shortHash = c.shortHash,
                            authorName = c.authorName,
                            message = c.message,
                            branch = branch,
                            additions = 0,
                            deletions = 0,
                            createdAt = c.createdAtMillis
                        )
                    }
                )
            }
            if (bundle.issues.isNotEmpty()) {
                dao.deleteGitHubTasksForProject(project.id)
                dao.insertTasks(
                    bundle.issues.map { iss ->
                        ProjectTaskEntity(
                            id = "${project.id}-iss-${iss.number}",
                            projectId = project.id,
                            title = iss.title,
                            assigneeName = iss.authorLogin,
                            status = if (iss.state == "closed") "DONE" else "TODO",
                            priority = if (iss.labels.any { it.contains("bug", true) || it.contains("urgent", true) }) 1 else 2,
                            description = iss.body,
                            labels = iss.labels.joinToString(","),
                            githubIssueNumber = iss.number,
                            createdAt = iss.createdAtMillis,
                            updatedAt = iss.updatedAtMillis
                        )
                    }
                )
            }
            if (bundle.items.isNotEmpty()) {
                dao.deleteProjectFiles(project.id)
                dao.insertProjectFiles(
                    bundle.items.map { item ->
                        ProjectFileEntity(
                            id = "${project.id}-${item.path.hashCode()}",
                            projectId = project.id,
                            path = item.path,
                            name = item.name,
                            isDirectory = item.type == "dir",
                            language = if (item.type == "dir") "Folder" else item.name.substringAfterLast('.', "File"),
                            content = "",
                            sizeLabel = if (item.type == "dir") "dir" else formatBytes(item.sizeBytes),
                            lastCommitMsg = branch,
                            updatedAt = System.currentTimeMillis()
                        )
                    }
                )
            }
            updateAccountRateLimit()
        } catch (e: Exception) {
            onToast(e.message ?: "Could not load repository from GitHub.")
        } finally {
            _isRepoBusy.value = false
        }
    }

    suspend fun browseDirectory(project: ProjectEntity, path: String, branch: String) {
        val token = tokenStore.readToken() ?: return
        _isRepoBusy.value = true
        try {
            val items = api.listContents(token, project.githubFullName, path, branch)
            _currentDirPath.value = path.trim('/')
            _liveRepo.value = _liveRepo.value?.copy(branch = branch, items = items)
            updateAccountRateLimit()
        } catch (e: Exception) {
            onToast(e.message ?: "Could not open folder.")
        } finally {
            _isRepoBusy.value = false
        }
    }

    suspend fun openFile(project: ProjectEntity, path: String, branch: String) {
        val token = tokenStore.readToken() ?: return
        _isRepoBusy.value = true
        try {
            val file = api.fetchFileContent(token, project.githubFullName, path, branch)
            _openRemoteFile.value = file
            updateAccountRateLimit()
        } catch (e: Exception) {
            onToast(e.message ?: "Could not fetch file content.")
        } finally {
            _isRepoBusy.value = false
        }
    }

    fun closeRemoteFile() {
        _openRemoteFile.value = null
    }

    suspend fun commitFile(
        project: ProjectEntity,
        path: String,
        branch: String,
        content: String,
        commitMessage: String,
        existingSha: String? = null
    ): Boolean {
        val token = tokenStore.readToken() ?: return false
        _isRepoBusy.value = true
        return try {
            val updatedFile = api.putFileContent(
                token = token,
                fullName = project.githubFullName,
                path = path,
                branch = branch,
                content = content,
                commitMessage = commitMessage,
                existingSha = existingSha
            )
            _openRemoteFile.value = updatedFile
            val commits = runCatching { api.listCommits(token, project.githubFullName, branch) }.getOrNull()
            val dirItems = runCatching { api.listContents(token, project.githubFullName, _currentDirPath.value, branch) }.getOrNull()
            _liveRepo.value = _liveRepo.value?.let { cur ->
                cur.copy(
                    commits = commits ?: cur.commits,
                    items = dirItems ?: cur.items
                )
            }
            updateAccountRateLimit()
            onToast("Committed ${updatedFile.name} to $branch")
            true
        } catch (e: Exception) {
            onToast(e.message ?: "Commit failed.")
            false
        } finally {
            _isRepoBusy.value = false
        }
    }

    suspend fun createIssue(project: ProjectEntity, title: String, body: String, labelsCsv: String): Boolean {
        val token = tokenStore.readToken() ?: return false
        _isRepoBusy.value = true
        return try {
            val labels = labelsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
            val created = api.createIssue(token, project.githubFullName, title, body, labels)
            _liveRepo.value = _liveRepo.value?.let { cur ->
                cur.copy(issues = listOf(created) + cur.issues)
            }
            dao.upsertTask(
                ProjectTaskEntity(
                    id = "${project.id}-iss-${created.number}",
                    projectId = project.id,
                    title = created.title,
                    assigneeName = created.authorLogin,
                    status = "TODO",
                    priority = 2,
                    description = created.body,
                    labels = created.labels.joinToString(","),
                    githubIssueNumber = created.number,
                    createdAt = created.createdAtMillis,
                    updatedAt = created.updatedAtMillis
                )
            )
            dao.upsertProject(project.copy(openIssuesCount = project.openIssuesCount + 1, updatedAt = System.currentTimeMillis()))
            updateAccountRateLimit()
            onToast("Opened GitHub Issue #${created.number}")
            true
        } catch (e: Exception) {
            onToast(e.message ?: "Could not create issue.")
            false
        } finally {
            _isRepoBusy.value = false
        }
    }

    suspend fun toggleIssueState(project: ProjectEntity, issue: GitHubIssue): Boolean {
        val token = tokenStore.readToken() ?: return false
        val newState = if (issue.state == "open") "closed" else "open"
        _isRepoBusy.value = true
        return try {
            api.setIssueState(token, project.githubFullName, issue.number, newState)
            _liveRepo.value = _liveRepo.value?.let { cur ->
                cur.copy(issues = cur.issues.map { if (it.number == issue.number) it.copy(state = newState) else it })
            }
            dao.upsertTask(
                ProjectTaskEntity(
                    id = "${project.id}-iss-${issue.number}",
                    projectId = project.id,
                    title = issue.title,
                    assigneeName = issue.authorLogin,
                    status = if (newState == "closed") "DONE" else "TODO",
                    priority = if (issue.labels.any { it.contains("bug", true) }) 1 else 2,
                    description = issue.body,
                    labels = issue.labels.joinToString(","),
                    githubIssueNumber = issue.number,
                    createdAt = issue.createdAtMillis,
                    updatedAt = System.currentTimeMillis()
                )
            )
            updateAccountRateLimit()
            onToast("Issue #${issue.number} ${if (newState == "closed") "closed" else "reopened"}")
            true
        } catch (e: Exception) {
            onToast(e.message ?: "Failed to update issue state.")
            false
        } finally {
            _isRepoBusy.value = false
        }
    }

    suspend fun rerunWorkflow(project: ProjectEntity, runId: Long) {
        val token = tokenStore.readToken() ?: return
        _isRepoBusy.value = true
        try {
            api.rerunWorkflow(token, project.githubFullName, runId)
            val runs = api.listWorkflowRuns(token, project.githubFullName)
            _liveRepo.value = _liveRepo.value?.copy(runs = runs)
            updateAccountRateLimit()
            onToast("Workflow re-run triggered")
        } catch (e: Exception) {
            onToast(e.message ?: "Could not re-run workflow.")
        } finally {
            _isRepoBusy.value = false
        }
    }

    fun clearLiveRepo() {
        _liveRepo.value = null
        _openRemoteFile.value = null
        _currentDirPath.value = ""
    }

    private fun updateAccountRateLimit() {
        val current = _connectionState.value.account ?: return
        val updated = refreshRateLimit(current)
        tokenStore.saveAccount(updated)
        _connectionState.value = _connectionState.value.copy(account = updated)
    }

    private fun formatBytes(bytes: Long): String = when {
        bytes < 1024 -> "${bytes} B"
        bytes < 1024 * 1024 -> String.format(java.util.Locale.US, "%.1f KB", bytes / 1024f)
        else -> String.format(java.util.Locale.US, "%.1f MB", bytes / (1024f * 1024f))
    }
}
