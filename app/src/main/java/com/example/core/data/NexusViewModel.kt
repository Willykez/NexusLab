package com.example.core.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.database.ArticleEntity
import com.example.core.database.AuditLogEntity
import com.example.core.database.ChannelEntity
import com.example.core.database.CommunityEntity
import com.example.core.database.EventEntity
import com.example.core.database.ExperimentEntity
import com.example.core.database.IdeaCommentEntity
import com.example.core.database.IdeaEntity
import com.example.core.database.InvitationEntity
import com.example.core.database.LiveSessionEntity
import com.example.core.database.MemberEntity
import com.example.core.database.MessageEntity
import com.example.core.database.NexusDatabase
import com.example.core.database.NotificationEntity
import com.example.core.database.PendingOperationEntity
import com.example.core.database.ProjectCommitEntity
import com.example.core.database.ProjectDesignEntity
import com.example.core.database.ProjectEntity
import com.example.core.database.ProjectFileEntity
import com.example.core.database.ProjectTaskEntity
import com.example.core.database.SpaceEntity
import com.example.core.database.ThoughtEntity
import com.example.core.database.ThoughtReplyEntity
import com.example.core.github.GitHubConnectionState
import com.example.core.github.GitHubController
import com.example.core.github.GitHubFileContent
import com.example.core.github.GitHubIssue
import com.example.core.github.GitHubRepoLiveBundle
import com.example.core.github.GitHubTokenStore
import com.example.core.model.NexusError
import com.example.core.model.NexusResult
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class NexusViewModel(application: Application) : AndroidViewModel(application) {
    private val db = NexusDatabase.getInstance(application)
    private val repository = NexusRepository(db.nexusDao())
    private val prefs = NexusPreferences(application)
    private val gitHubTokenStore = GitHubTokenStore(application)
    private val gitHubController = GitHubController(
        dao = db.nexusDao(),
        tokenStore = gitHubTokenStore,
        onToast = { postToast(it) }
    )

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    val gitHubState: StateFlow<GitHubConnectionState> = gitHubController.connectionState
    val gitHubLiveRepo: StateFlow<GitHubRepoLiveBundle?> = gitHubController.liveRepo
    val gitHubDirPath: StateFlow<String> = gitHubController.currentDirPath
    val gitHubBusy: StateFlow<Boolean> = gitHubController.isRepoBusy
    val gitHubOpenFile: StateFlow<GitHubFileContent?> = gitHubController.openRemoteFile

    val themeMode: StateFlow<ThemeMode> = prefs.themeModeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ThemeMode.SYSTEM)

    val isUnlocked: StateFlow<Boolean> = prefs.isUnlockedFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val activeCommunityId: StateFlow<String> = prefs.activeCommunityIdFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), NexusSeedData.COMMUNITY_PRIMARY_ID)

    val communities: StateFlow<List<CommunityEntity>> = repository.observeCommunities()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val members: StateFlow<List<MemberEntity>> = activeCommunityId
        .flatMapLatest { repository.observeMembers(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val invitations: StateFlow<List<InvitationEntity>> = activeCommunityId
        .flatMapLatest { repository.observeInvitations(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val spaces: StateFlow<List<SpaceEntity>> = activeCommunityId
        .flatMapLatest { repository.observeSpaces(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val channels: StateFlow<List<ChannelEntity>> = activeCommunityId
        .flatMapLatest { repository.observeChannels(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allMessages: StateFlow<List<MessageEntity>> = activeCommunityId
        .flatMapLatest { repository.observeAllMessages(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarkedMessages: StateFlow<List<MessageEntity>> = activeCommunityId
        .flatMapLatest { repository.observeBookmarkedMessages(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val liveSessions: StateFlow<List<LiveSessionEntity>> = activeCommunityId
        .flatMapLatest { repository.observeLiveSessions(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val ideas: StateFlow<List<IdeaEntity>> = activeCommunityId
        .flatMapLatest { repository.observeIdeas(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val articles: StateFlow<List<ArticleEntity>> = activeCommunityId
        .flatMapLatest { repository.observeArticles(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val experiments: StateFlow<List<ExperimentEntity>> = activeCommunityId
        .flatMapLatest { repository.observeExperiments(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val projects: StateFlow<List<ProjectEntity>> = activeCommunityId
        .flatMapLatest { repository.observeProjects(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTasks: StateFlow<List<ProjectTaskEntity>> = repository.observeAllTasks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allDesigns: StateFlow<List<ProjectDesignEntity>> = repository.observeAllProjectDesigns()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val thoughts: StateFlow<List<ThoughtEntity>> = activeCommunityId
        .flatMapLatest { repository.observeThoughts(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val events: StateFlow<List<EventEntity>> = activeCommunityId
        .flatMapLatest { repository.observeEvents(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<NotificationEntity>> = activeCommunityId
        .flatMapLatest { repository.observeNotifications(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val auditLogs: StateFlow<List<AuditLogEntity>> = activeCommunityId
        .flatMapLatest { repository.observeAuditLogs(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pendingOperations: StateFlow<List<PendingOperationEntity>> = activeCommunityId
        .flatMapLatest { repository.observePendingOperations(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentUser: MemberEntity
        get() = members.value.firstOrNull { it.isCurrentUser }
            ?: members.value.firstOrNull()
            ?: MemberEntity(
                id = "mem-willykez",
                communityId = activeCommunityId.value,
                username = "WILLYKEZ",
                fullName = "Elia Mwenda",
                role = "owner",
                bio = "Lead Android & systems architect",
                timezone = "Africa/Dar_es_Salaam",
                skillsSerialized = "",
                isCurrentUser = true
            )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun consumeToast() {
        _toastMessage.value = null
    }

    private fun postToast(msg: String) {
        _toastMessage.value = msg
    }

    fun observeChannelMessages(channelId: String): Flow<List<MessageEntity>> =
        repository.observeChannelMessages(channelId)

    fun observeThreadReplies(parentId: String): Flow<List<MessageEntity>> =
        repository.observeThreadReplies(parentId)

    fun observeIdeaComments(ideaId: String): Flow<List<IdeaCommentEntity>> =
        repository.observeIdeaComments(ideaId)

    fun observeProjectFiles(projectId: String): Flow<List<ProjectFileEntity>> =
        repository.observeProjectFiles(projectId)

    fun observeProjectCommits(projectId: String): Flow<List<ProjectCommitEntity>> =
        repository.observeProjectCommits(projectId)

    fun observeProjectDesigns(projectId: String): Flow<List<ProjectDesignEntity>> =
        repository.observeProjectDesigns(projectId)

    fun observeThoughtReplies(thoughtId: String): Flow<List<ThoughtReplyEntity>> =
        repository.observeThoughtReplies(thoughtId)

    fun addEntityComment(entityId: String, content: String) {
        val trimmed = content.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            db.nexusDao().upsertIdeaComment(
                IdeaCommentEntity(
                    id = java.util.UUID.randomUUID().toString(),
                    ideaId = entityId,
                    authorName = currentUser.fullName,
                    content = trimmed,
                    createdAt = System.currentTimeMillis()
                )
            )
            postToast("Comment posted")
        }
    }

    fun startQuickLiveSession(title: String, type: String, onReady: (String) -> Unit) {
        viewModelScope.launch {
            when (val res = repository.createLiveSession(activeCommunityId.value, currentUser, title, "Instant collaborative $type session.", type, true)) {
                is NexusResult.Success -> onReady(res.data.id)
                is NexusResult.Failure -> postToast(errorText(res.error))
            }
        }
    }

    fun joinOrSwitchLiveSession(target: LiveSessionEntity, onJoined: (String) -> Unit) {
        viewModelScope.launch {
            val updated = repository.joinOrSwitchLiveSession(activeCommunityId.value, target, currentUser)
            onJoined(updated.id)
        }
    }

    fun leaveLiveSession(session: LiveSessionEntity) {
        viewModelScope.launch {
            repository.leaveLiveSession(session, currentUser)
        }
    }

    fun logDirectCall(peer: MemberEntity, isVideo: Boolean, durationSeconds: Int) {
        viewModelScope.launch {
            repository.logDirectCall(activeCommunityId.value, currentUser, peer, isVideo, durationSeconds)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefs.setThemeMode(mode) }
    }

    fun selectCommunity(id: String) {
        viewModelScope.launch {
            prefs.setActiveCommunityId(id)
            postToast("Switched community context")
        }
    }

    fun lockToInviteGate() {
        viewModelScope.launch { prefs.setUnlocked(false) }
    }

    fun attemptInviteUnlock(code: String, onError: (String) -> Unit) {
        viewModelScope.launch {
            when (val res = repository.validateInviteCode(code)) {
                is NexusResult.Success -> {
                    prefs.setUnlocked(true)
                    postToast("Invitation verified (${res.data.intendedRole})")
                }
                is NexusResult.Failure -> {
                    val msg = when (val err = res.error) {
                        NexusError.NotFound -> "Invalid invitation code. Try NEXUS-2026."
                        NexusError.Forbidden -> "This invitation was revoked by an administrator."
                        is NexusError.Validation -> err.message
                        else -> "Unable to verify invitation."
                    }
                    onError(msg)
                }
            }
        }
    }

    fun clearChannelUnread(channelId: String) {
        viewModelScope.launch { repository.clearChannelUnread(channelId) }
    }

    fun sendMessage(channelId: String, content: String, parentMessageId: String? = null) {
        viewModelScope.launch {
            when (val res = repository.sendMessage(activeCommunityId.value, channelId, currentUser, content, parentMessageId)) {
                is NexusResult.Success -> Unit
                is NexusResult.Failure -> postToast(errorText(res.error))
            }
        }
    }

    fun toggleReaction(message: MessageEntity, emoji: String) {
        viewModelScope.launch { repository.toggleReaction(message, emoji) }
    }

    fun toggleBookmark(message: MessageEntity) {
        viewModelScope.launch {
            repository.toggleBookmark(message)
            postToast(if (!message.isBookmarked) "Message bookmarked" else "Bookmark removed")
        }
    }

    fun createChannel(spaceId: String, name: String, description: String, type: String, isPrivate: Boolean) {
        viewModelScope.launch {
            when (val res = repository.createChannel(activeCommunityId.value, spaceId, name, description, type, isPrivate, currentUser)) {
                is NexusResult.Success -> postToast("Created #${res.data.name}")
                is NexusResult.Failure -> postToast(errorText(res.error))
            }
        }
    }

    fun createLiveSession(title: String, description: String, type: String, startNow: Boolean) {
        viewModelScope.launch {
            when (val res = repository.createLiveSession(activeCommunityId.value, currentUser, title, description, type, startNow)) {
                is NexusResult.Success -> postToast(if (startNow) "Live room started" else "Session scheduled")
                is NexusResult.Failure -> postToast(errorText(res.error))
            }
        }
    }

    fun updateLiveNotes(session: LiveSessionEntity, notes: String) {
        viewModelScope.launch {
            repository.updateLiveNotes(session, notes)
            postToast("Session notes saved locally")
        }
    }

    fun endLiveSession(session: LiveSessionEntity) {
        viewModelScope.launch {
            repository.endLiveSession(session)
            postToast("Session ended")
        }
    }

    fun createIdea(title: String, description: String, tags: String) {
        viewModelScope.launch {
            when (val res = repository.createIdea(activeCommunityId.value, currentUser, title, description, tags)) {
                is NexusResult.Success -> postToast("Idea proposed")
                is NexusResult.Failure -> postToast(errorText(res.error))
            }
        }
    }

    fun voteIdea(idea: IdeaEntity, direction: Int) {
        viewModelScope.launch { repository.voteIdea(idea, direction) }
    }

    fun addIdeaComment(idea: IdeaEntity, content: String) {
        viewModelScope.launch { repository.addIdeaComment(idea, currentUser, content) }
    }

    fun convertIdeaToProject(idea: IdeaEntity) {
        viewModelScope.launch {
            repository.convertIdeaToProject(idea, currentUser)
            postToast("Converted '${idea.title}' into a project")
        }
    }

    fun saveArticle(existing: ArticleEntity?, title: String, summary: String, category: String, body: String, revisionSummary: String) {
        viewModelScope.launch {
            when (val res = repository.saveArticle(activeCommunityId.value, existing, currentUser, title, summary, category, body, revisionSummary)) {
                is NexusResult.Success -> postToast("Saved v${res.data.versionNumber} of article")
                is NexusResult.Failure -> postToast(errorText(res.error))
            }
        }
    }

    fun restoreArticleVersion(article: ArticleEntity, versionBody: String, restoredFrom: Int) {
        viewModelScope.launch {
            repository.restoreArticleVersion(article, versionBody, restoredFrom, currentUser)
            postToast("Restored content from v$restoredFrom")
        }
    }

    fun createExperiment(title: String, description: String, language: String, fileName: String, code: String) {
        viewModelScope.launch {
            when (val res = repository.createExperiment(activeCommunityId.value, currentUser, title, description, language, fileName, code)) {
                is NexusResult.Success -> postToast("Experiment saved to Lab")
                is NexusResult.Failure -> postToast(errorText(res.error))
            }
        }
    }

    fun toggleProjectStar(project: ProjectEntity) {
        viewModelScope.launch {
            if (project.isGitHubLinked && gitHubState.value.isConnected) {
                gitHubController.toggleStar(project)
            } else {
                repository.toggleProjectStar(project)
            }
        }
    }

    fun connectGitHub(token: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            val res = gitHubController.connect(token, activeCommunityId.value)
            if (res.isSuccess) onSuccess()
        }
    }

    fun disconnectGitHub() {
        viewModelScope.launch { gitHubController.disconnect(activeCommunityId.value) }
    }

    fun syncGitHubRepos() {
        viewModelScope.launch { gitHubController.syncRepositories(activeCommunityId.value) }
    }

    fun createGitHubRepo(
        name: String,
        description: String,
        isPrivate: Boolean,
        autoInit: Boolean,
        onCreated: (ProjectEntity) -> Unit = {}
    ) {
        viewModelScope.launch {
            gitHubController.createRepository(activeCommunityId.value, name, description, isPrivate, autoInit)
                .onSuccess(onCreated)
        }
    }

    fun updateGitHubRepo(project: ProjectEntity, description: String, isPrivate: Boolean) {
        viewModelScope.launch { gitHubController.updateRepository(project, description, isPrivate) }
    }

    fun loadGitHubRepo(project: ProjectEntity, branch: String? = null) {
        viewModelScope.launch { gitHubController.loadRepo(project, branch) }
    }

    fun clearGitHubLiveRepo() {
        gitHubController.clearLiveRepo()
    }

    fun browseGitHubDir(project: ProjectEntity, path: String, branch: String) {
        viewModelScope.launch { gitHubController.browseDirectory(project, path, branch) }
    }

    fun openGitHubFile(project: ProjectEntity, path: String, branch: String) {
        viewModelScope.launch { gitHubController.openFile(project, path, branch) }
    }

    fun closeGitHubFile() {
        gitHubController.closeRemoteFile()
    }

    fun commitGitHubFile(
        project: ProjectEntity,
        path: String,
        branch: String,
        content: String,
        commitMessage: String,
        existingSha: String? = null,
        onDone: (Boolean) -> Unit = {}
    ) {
        viewModelScope.launch {
            val ok = gitHubController.commitFile(project, path, branch, content, commitMessage, existingSha)
            onDone(ok)
        }
    }

    fun createGitHubIssue(project: ProjectEntity, title: String, body: String, labelsCsv: String) {
        viewModelScope.launch { gitHubController.createIssue(project, title, body, labelsCsv) }
    }

    fun toggleGitHubIssueState(project: ProjectEntity, issue: GitHubIssue) {
        viewModelScope.launch { gitHubController.toggleIssueState(project, issue) }
    }

    fun rerunGitHubWorkflow(project: ProjectEntity, runId: Long) {
        viewModelScope.launch { gitHubController.rerunWorkflow(project, runId) }
    }

    fun createTask(
        projectId: String,
        title: String,
        assigneeName: String,
        priority: Int,
        description: String = "",
        labels: String = ""
    ) {
        viewModelScope.launch {
            repository.createTask(projectId, activeCommunityId.value, title, assigneeName, priority, description, labels)
            postToast("Issue created")
        }
    }

    fun cycleTaskStatus(task: ProjectTaskEntity) {
        viewModelScope.launch { repository.cycleTaskStatus(task) }
    }

    fun deleteTask(taskId: String) {
        viewModelScope.launch {
            repository.deleteTask(taskId)
            postToast("Issue deleted")
        }
    }

    fun createProjectDesign(
        projectId: String,
        title: String,
        category: String,
        screenName: String,
        specSummary: String,
        accentHex: Long
    ) {
        viewModelScope.launch {
            repository.createProjectDesign(projectId, activeCommunityId.value, title, category, screenName, specSummary, currentUser, accentHex)
            postToast("Design spec added")
        }
    }

    fun toggleDesignLike(design: ProjectDesignEntity) {
        viewModelScope.launch { repository.toggleDesignLike(design) }
    }

    fun cycleDesignStatus(design: ProjectDesignEntity) {
        viewModelScope.launch { repository.cycleDesignStatus(design) }
    }

    fun createProjectFile(projectId: String, path: String, language: String, content: String, commitMsg: String) {
        viewModelScope.launch {
            repository.createProjectFile(projectId, path, language, content, commitMsg, currentUser)
            postToast("Committed $path")
        }
    }

    fun createThought(category: String, body: String) {
        viewModelScope.launch {
            when (val res = repository.createThought(activeCommunityId.value, currentUser, category, body)) {
                is NexusResult.Success -> postToast("Thought published")
                is NexusResult.Failure -> postToast(errorText(res.error))
            }
        }
    }

    fun toggleThoughtLike(thought: ThoughtEntity) {
        viewModelScope.launch { repository.toggleThoughtLike(thought) }
    }

    fun toggleThoughtBookmark(thought: ThoughtEntity) {
        viewModelScope.launch {
            repository.toggleThoughtBookmark(thought)
            postToast(if (!thought.isBookmarked) "Insight saved" else "Removed from saved")
        }
    }

    fun addThoughtReply(thought: ThoughtEntity, content: String) {
        viewModelScope.launch {
            repository.addThoughtReply(thought, currentUser, content)
            postToast("Reply posted")
        }
    }

    fun toggleEventRegistration(event: EventEntity) {
        viewModelScope.launch {
            repository.toggleEventRegistration(event)
            postToast(if (!event.isRegistered) "Registered for workshop" else "Registration cancelled")
        }
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch { repository.markNotificationRead(id) }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch {
            repository.markAllNotificationsRead(activeCommunityId.value)
            postToast("All notifications marked read")
        }
    }

    fun clearReadNotifications() {
        viewModelScope.launch {
            repository.clearReadNotifications(activeCommunityId.value)
            postToast("Cleared read notifications")
        }
    }

    fun updateProfile(bio: String, timezone: String) {
        viewModelScope.launch {
            repository.updateProfile(currentUser, bio, timezone)
            postToast("Profile updated")
        }
    }

    fun createInvitation(email: String, role: String) {
        viewModelScope.launch {
            when (val res = repository.createInvitation(activeCommunityId.value, email, role, currentUser)) {
                is NexusResult.Success -> postToast("Invitation created (hint ${res.data.tokenHint})")
                is NexusResult.Failure -> postToast(errorText(res.error))
            }
        }
    }

    fun revokeInvitation(invite: InvitationEntity) {
        viewModelScope.launch {
            repository.revokeInvitation(invite, currentUser)
            postToast("Invitation revoked")
        }
    }

    fun addMember(fullName: String, username: String, role: String, bio: String) {
        viewModelScope.launch {
            when (val res = repository.addMember(activeCommunityId.value, fullName, username, role, bio, currentUser)) {
                is NexusResult.Success -> postToast("Added ${res.data.fullName} (@${res.data.username})")
                is NexusResult.Failure -> postToast(errorText(res.error))
            }
        }
    }

    fun flushLocalQueue() {
        viewModelScope.launch {
            repository.simulateLocalSync(activeCommunityId.value)
            postToast("Local queue reconciled (Supabase pending)")
        }
    }

    private fun errorText(err: NexusError): String = when (err) {
        NexusError.Unauthorized -> "Authentication required."
        NexusError.Forbidden -> "You do not have permission for this action."
        NexusError.NotFound -> "Resource not found."
        NexusError.Network -> "Network unavailable. Queued offline."
        NexusError.Conflict -> "Update conflict detected."
        is NexusError.Validation -> err.message
        is NexusError.Unknown -> err.message
    }
}
