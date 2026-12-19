package com.example.core.github

data class GitHubAccount(
    val login: String,
    val displayName: String,
    val bio: String = "",
    val publicRepos: Int = 0,
    val privateRepos: Int = 0,
    val scopes: List<String> = emptyList(),
    val rateLimitRemaining: Int = -1,
    val rateLimitLimit: Int = -1,
    val lastSyncedAt: Long = 0L
)

data class GitHubConnectionState(
    val isConnected: Boolean = false,
    val isSyncing: Boolean = false,
    val account: GitHubAccount? = null,
    val errorMessage: String? = null
)

data class GitHubRepo(
    val id: Long,
    val name: String,
    val fullName: String,
    val ownerLogin: String,
    val description: String,
    val htmlUrl: String,
    val defaultBranch: String,
    val primaryLanguage: String,
    val isPrivate: Boolean,
    val isArchived: Boolean,
    val starsCount: Int,
    val watchersCount: Int,
    val forksCount: Int,
    val openIssuesCount: Int,
    val license: String,
    val updatedAtMillis: Long,
    val isStarred: Boolean = false
)

data class GitHubContentItem(
    val path: String,
    val name: String,
    val type: String, // "file" or "dir"
    val sizeBytes: Long,
    val sha: String
)

data class GitHubFileContent(
    val path: String,
    val name: String,
    val sha: String,
    val sizeBytes: Long,
    val content: String,
    val language: String,
    val isBinaryOrTooLarge: Boolean = false
)

data class GitHubBranch(
    val name: String,
    val sha: String,
    val isProtected: Boolean
)

data class GitHubCommit(
    val sha: String,
    val shortHash: String,
    val message: String,
    val authorName: String,
    val createdAtMillis: Long
)

data class GitHubIssue(
    val number: Int,
    val title: String,
    val body: String,
    val state: String, // "open" or "closed"
    val authorLogin: String,
    val labels: List<String>,
    val commentsCount: Int,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)

data class GitHubPullRequest(
    val number: Int,
    val title: String,
    val state: String, // "open", "closed"
    val isMerged: Boolean,
    val isDraft: Boolean,
    val authorLogin: String,
    val headBranch: String,
    val baseBranch: String,
    val updatedAtMillis: Long
)

data class GitHubWorkflowRun(
    val id: Long,
    val name: String,
    val headBranch: String,
    val status: String, // "queued", "in_progress", "completed"
    val conclusion: String, // "success", "failure", "cancelled", ""
    val actorLogin: String,
    val runNumber: Int,
    val updatedAtMillis: Long
)

data class GitHubRepoLiveBundle(
    val fullName: String,
    val branch: String,
    val branches: List<GitHubBranch>,
    val items: List<GitHubContentItem>,
    val commits: List<GitHubCommit>,
    val issues: List<GitHubIssue>,
    val pulls: List<GitHubPullRequest>,
    val runs: List<GitHubWorkflowRun>,
    val readmeMarkdown: String
)
