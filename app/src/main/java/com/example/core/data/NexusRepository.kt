package com.example.core.data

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
import com.example.core.database.NexusDao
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
import com.example.core.model.NexusError
import com.example.core.model.NexusResult
import com.example.core.model.TaskStatus
import kotlinx.coroutines.flow.Flow
import java.util.UUID

/**
 * Offline-first repository backed by Room.
 * Designed so Supabase Auth / PostgreSQL / Realtime / LiveKit adapters
 * can plug in behind these exact domain-facing contracts.
 */
class NexusRepository(private val dao: NexusDao) {

    suspend fun ensureSeeded() {
        NexusSeedData.seedIfEmpty(dao)
    }

    fun observeCommunities(): Flow<List<CommunityEntity>> = dao.observeCommunities()
    fun observeMembers(communityId: String): Flow<List<MemberEntity>> = dao.observeMembers(communityId)
    fun observeInvitations(communityId: String): Flow<List<InvitationEntity>> = dao.observeInvitations(communityId)
    fun observeSpaces(communityId: String): Flow<List<SpaceEntity>> = dao.observeSpaces(communityId)
    fun observeChannels(communityId: String): Flow<List<ChannelEntity>> = dao.observeChannels(communityId)
    fun observeChannelMessages(channelId: String): Flow<List<MessageEntity>> = dao.observeChannelMessages(channelId)
    fun observeAllMessages(communityId: String): Flow<List<MessageEntity>> = dao.observeAllCommunityMessages(communityId)
    fun observeThreadReplies(parentId: String): Flow<List<MessageEntity>> = dao.observeThreadReplies(parentId)
    fun observeBookmarkedMessages(communityId: String): Flow<List<MessageEntity>> = dao.observeBookmarkedMessages(communityId)
    fun observeLiveSessions(communityId: String): Flow<List<LiveSessionEntity>> = dao.observeLiveSessions(communityId)
    fun observeIdeas(communityId: String): Flow<List<IdeaEntity>> = dao.observeIdeas(communityId)
    fun observeIdeaComments(ideaId: String): Flow<List<IdeaCommentEntity>> = dao.observeIdeaComments(ideaId)
    fun observeArticles(communityId: String): Flow<List<ArticleEntity>> = dao.observeArticles(communityId)
    fun observeExperiments(communityId: String): Flow<List<ExperimentEntity>> = dao.observeExperiments(communityId)
    fun observeProjects(communityId: String): Flow<List<ProjectEntity>> = dao.observeProjects(communityId)
    fun observeAllTasks(): Flow<List<ProjectTaskEntity>> = dao.observeAllTasks()
    fun observeProjectFiles(projectId: String): Flow<List<ProjectFileEntity>> = dao.observeProjectFiles(projectId)
    fun observeProjectCommits(projectId: String): Flow<List<ProjectCommitEntity>> = dao.observeProjectCommits(projectId)
    fun observeProjectDesigns(projectId: String): Flow<List<ProjectDesignEntity>> = dao.observeProjectDesigns(projectId)
    fun observeAllProjectDesigns(): Flow<List<ProjectDesignEntity>> = dao.observeAllProjectDesigns()
    fun observeThoughts(communityId: String): Flow<List<ThoughtEntity>> = dao.observeThoughts(communityId)
    fun observeThoughtReplies(thoughtId: String): Flow<List<ThoughtReplyEntity>> = dao.observeThoughtReplies(thoughtId)
    fun observeEvents(communityId: String): Flow<List<EventEntity>> = dao.observeEvents(communityId)
    fun observeNotifications(communityId: String): Flow<List<NotificationEntity>> = dao.observeNotifications(communityId)
    fun observeAuditLogs(communityId: String): Flow<List<AuditLogEntity>> = dao.observeAuditLogs(communityId)
    fun observePendingOperations(communityId: String): Flow<List<PendingOperationEntity>> = dao.observePendingOperations(communityId)

    suspend fun clearChannelUnread(channelId: String) = dao.clearChannelUnread(channelId)

    suspend fun sendMessage(
        communityId: String,
        channelId: String,
        sender: MemberEntity,
        content: String,
        parentMessageId: String? = null
    ): NexusResult<MessageEntity> {
        val trimmed = content.trim()
        if (trimmed.isEmpty()) return NexusResult.Failure(NexusError.Validation("Message cannot be empty."))
        val now = System.currentTimeMillis()
        val clientId = UUID.randomUUID().toString()
        val entity = MessageEntity(
            id = clientId,
            communityId = communityId,
            channelId = channelId,
            senderId = sender.id,
            senderName = sender.fullName,
            senderRole = sender.role,
            parentMessageId = parentMessageId,
            content = trimmed,
            clientMessageId = clientId,
            syncState = "PENDING",
            createdAt = now
        )
        dao.upsertMessage(entity)
        if (parentMessageId == null) {
            dao.updateChannelPreview(channelId, trimmed.replace("\n", " ").take(72), now)
        }
        dao.upsertPendingOperation(
            PendingOperationEntity(
                id = UUID.randomUUID().toString(),
                communityId = communityId,
                operationType = if (parentMessageId == null) "MESSAGE_SEND" else "THREAD_REPLY",
                entityId = clientId,
                summary = "Queued message in channel",
                createdAt = now
            )
        )
        return NexusResult.Success(entity)
    }

    suspend fun toggleReaction(message: MessageEntity, emoji: String) {
        val map = parseReactions(message.reactionsSerialized).toMutableMap()
        val existing = map[emoji]
        if (existing == null) {
            map[emoji] = 1 to true
        } else {
            val (count, mine) = existing
            if (mine) {
                if (count <= 1) map.remove(emoji) else map[emoji] = (count - 1) to false
            } else {
                map[emoji] = (count + 1) to true
            }
        }
        val serialized = map.entries.joinToString("|") { "${it.key}:${it.value.first}:${it.value.second}" }
        dao.upsertMessage(message.copy(reactionsSerialized = serialized))
    }

    suspend fun toggleBookmark(message: MessageEntity) {
        dao.upsertMessage(message.copy(isBookmarked = !message.isBookmarked))
    }

    suspend fun createChannel(
        communityId: String,
        spaceId: String,
        name: String,
        description: String,
        type: String,
        isPrivate: Boolean,
        actor: MemberEntity
    ): NexusResult<ChannelEntity> {
        val role = actor.role.lowercase()
        if (role != "owner" && role != "admin" && role != "moderator") {
            return NexusResult.Failure(NexusError.Forbidden)
        }
        val slug = name.trim().lowercase().replace(Regex("[^a-z0-9-]"), "-")
        if (slug.isBlank()) return NexusResult.Failure(NexusError.Validation("Channel name is required."))
        val entity = ChannelEntity(
            id = "ch-${UUID.randomUUID()}",
            communityId = communityId,
            spaceId = spaceId,
            name = slug,
            description = description.trim().ifBlank { "Collaborative channel" },
            type = type,
            isPrivate = isPrivate,
            isDirectMessage = false,
            unreadCount = 0,
            lastMessagePreview = "Channel created by ${actor.fullName}",
            lastActivityAt = System.currentTimeMillis()
        )
        dao.upsertChannel(entity)
        dao.upsertAuditLog(
            AuditLogEntity(
                id = UUID.randomUUID().toString(),
                communityId = communityId,
                actorName = actor.fullName,
                action = "CHANNEL_CREATED",
                targetType = "channels",
                details = "Created #$slug ($type${if (isPrivate) ", private" else ""}).",
                createdAt = System.currentTimeMillis()
            )
        )
        return NexusResult.Success(entity)
    }

    suspend fun findMemberActiveLiveSession(communityId: String, memberId: String): LiveSessionEntity? {
        return dao.getActiveLiveSessions(communityId).firstOrNull { session ->
            val ids = parseCsv(session.participantIdsCsv)
            memberId == session.hostId || memberId in ids
        }
    }

    suspend fun createLiveSession(
        communityId: String,
        host: MemberEntity,
        title: String,
        description: String,
        type: String,
        startNow: Boolean
    ): NexusResult<LiveSessionEntity> {
        if (title.trim().isBlank()) return NexusResult.Failure(NexusError.Validation("Session title is required."))
        if (startNow) {
            val activeConflict = findMemberActiveLiveSession(communityId, host.id)
            if (activeConflict != null) {
                return NexusResult.Failure(
                    NexusError.Validation("You're already live in \"${activeConflict.title}\". Leave or end it before starting another.")
                )
            }
        }
        val now = System.currentTimeMillis()
        val entity = LiveSessionEntity(
            id = "live-${UUID.randomUUID()}",
            communityId = communityId,
            hostId = host.id,
            hostName = "${host.fullName} (${host.username})",
            title = title.trim(),
            description = description.trim().ifBlank { "Live collaborative engineering session." },
            type = type,
            status = if (startNow) "LIVE" else "SCHEDULED",
            scheduledAt = if (startNow) now else now + 3_600_000L,
            participantCount = 1,
            speakerCount = 1,
            participantIdsCsv = host.id,
            notes = ""
        )
        dao.upsertLiveSession(entity)
        addNotification(
            communityId = communityId,
            title = if (startNow) "Live ${type.lowercase().replaceFirstChar { it.uppercase() }} Started" else "Session Scheduled",
            body = "${host.username.ifBlank { host.fullName }} created \"${entity.title}\".",
            type = "LIVE",
            targetType = "LIVE",
            targetId = entity.id
        )
        return NexusResult.Success(entity)
    }

    suspend fun joinOrSwitchLiveSession(
        communityId: String,
        targetSession: LiveSessionEntity,
        member: MemberEntity
    ): LiveSessionEntity {
        // Remove member from any other active LIVE session so nobody is live in two places at once.
        val activeSessions = dao.getActiveLiveSessions(communityId)
        for (other in activeSessions) {
            if (other.id == targetSession.id) continue
            val othersIds = parseCsv(other.participantIdsCsv).toMutableList()
            if (othersIds.remove(member.id)) {
                dao.upsertLiveSession(
                    other.copy(
                        participantIdsCsv = othersIds.joinToString(","),
                        participantCount = othersIds.size.coerceAtLeast(if (other.hostId == member.id) 0 else 1)
                    )
                )
            }
        }
        val currentIds = parseCsv(targetSession.participantIdsCsv).toMutableSet()
        currentIds.add(member.id)
        val updated = targetSession.copy(
            participantIdsCsv = currentIds.joinToString(","),
            participantCount = currentIds.size
        )
        dao.upsertLiveSession(updated)
        return updated
    }

    suspend fun leaveLiveSession(session: LiveSessionEntity, member: MemberEntity) {
        if (session.status != "LIVE") return
        val ids = parseCsv(session.participantIdsCsv).toMutableList()
        if (ids.remove(member.id)) {
            dao.upsertLiveSession(
                session.copy(
                    participantIdsCsv = ids.joinToString(","),
                    participantCount = ids.size
                )
            )
        }
    }

    suspend fun updateLiveNotes(session: LiveSessionEntity, notes: String) {
        dao.upsertLiveSession(session.copy(notes = notes))
    }

    suspend fun endLiveSession(session: LiveSessionEntity) {
        dao.upsertLiveSession(session.copy(status = "ENDED", participantCount = parseCsv(session.participantIdsCsv).size))
    }

    suspend fun logDirectCall(
        communityId: String,
        caller: MemberEntity,
        peer: MemberEntity,
        isVideo: Boolean,
        durationSeconds: Int
    ) {
        val dmChannelId = "dm-${peer.username.lowercase()}"
        val mins = durationSeconds / 60
        val secs = durationSeconds % 60
        val durLabel = if (durationSeconds <= 0) "missed / cancelled" else "%02d:%02d".format(mins, secs)
        val kind = if (isVideo) "Video call" else "Voice call"
        val now = System.currentTimeMillis()
        val msg = MessageEntity(
            id = "call-${UUID.randomUUID()}",
            communityId = communityId,
            channelId = dmChannelId,
            senderId = caller.id,
            senderName = "${caller.fullName} (${caller.username})",
            senderRole = caller.role,
            content = "$kind with @${peer.username} · $durLabel",
            clientMessageId = UUID.randomUUID().toString(),
            syncState = "SYNCED",
            createdAt = now
        )
        dao.upsertMessage(msg)
        dao.updateChannelPreview(dmChannelId, "$kind · $durLabel", now)
        addNotification(
            communityId = communityId,
            title = "$kind · ${peer.username}",
            body = "Call duration: $durLabel",
            type = "CALL",
            targetType = "CHANNEL",
            targetId = dmChannelId
        )
    }

    suspend fun createIdea(
        communityId: String,
        author: MemberEntity,
        title: String,
        description: String,
        tags: String
    ): NexusResult<IdeaEntity> {
        if (title.trim().isBlank()) return NexusResult.Failure(NexusError.Validation("Proposal title is required."))
        val entity = IdeaEntity(
            id = "idea-${UUID.randomUUID()}",
            communityId = communityId,
            authorName = author.fullName,
            title = title.trim(),
            description = description.trim().ifBlank { "Proposed technical improvement." },
            status = "PROPOSED",
            voteCount = 1,
            userVote = 1,
            commentCount = 0,
            tags = tags.trim().ifBlank { "engineering" },
            createdAt = System.currentTimeMillis()
        )
        dao.upsertIdea(entity)
        return NexusResult.Success(entity)
    }

    suspend fun voteIdea(idea: IdeaEntity, direction: Int) {
        val newVote = if (idea.userVote == direction) 0 else direction
        val delta = newVote - idea.userVote
        dao.upsertIdea(idea.copy(userVote = newVote, voteCount = idea.voteCount + delta))
    }

    suspend fun addIdeaComment(idea: IdeaEntity, author: MemberEntity, content: String) {
        val trimmed = content.trim()
        if (trimmed.isEmpty()) return
        dao.upsertIdeaComment(
            IdeaCommentEntity(
                id = UUID.randomUUID().toString(),
                ideaId = idea.id,
                authorName = author.fullName,
                content = trimmed,
                createdAt = System.currentTimeMillis()
            )
        )
        dao.upsertIdea(idea.copy(commentCount = idea.commentCount + 1))
    }

    suspend fun convertIdeaToProject(idea: IdeaEntity, actor: MemberEntity): ProjectEntity {
        val now = System.currentTimeMillis()
        val project = ProjectEntity(
            id = "proj-${UUID.randomUUID()}",
            communityId = idea.communityId,
            name = idea.title,
            description = idea.description,
            status = "PLANNING",
            repositoryUrl = "github.com/nexuslab/${idea.title.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-')}",
            milestoneTitle = "M0 · Discovery & Spec",
            contributorCount = 1,
            updatedAt = now
        )
        dao.upsertProject(project)
        dao.upsertIdea(idea.copy(status = "IN_PROGRESS"))
        dao.upsertAuditLog(
            AuditLogEntity(
                id = UUID.randomUUID().toString(),
                communityId = idea.communityId,
                actorName = actor.fullName,
                action = "IDEA_CONVERTED_TO_PROJECT",
                targetType = "projects",
                details = "Converted idea '${idea.title}' into active project.",
                createdAt = now
            )
        )
        return project
    }

    suspend fun saveArticle(
        communityId: String,
        existing: ArticleEntity?,
        author: MemberEntity,
        title: String,
        summary: String,
        category: String,
        body: String,
        revisionSummary: String
    ): NexusResult<ArticleEntity> {
        if (title.trim().isBlank() || body.trim().isBlank()) {
            return NexusResult.Failure(NexusError.Validation("Title and content are required."))
        }
        val now = System.currentTimeMillis()
        val newVersion = (existing?.versionNumber ?: 0) + 1
        val revEntry = "$newVersion|${author.fullName}|${revisionSummary.ifBlank { "Updated article" }}|$now|${body.trim()}"
        val history = if (existing == null || existing.versionHistorySerialized.isBlank()) {
            revEntry
        } else {
            "$revEntry@@${existing.versionHistorySerialized}"
        }
        val entity = ArticleEntity(
            id = existing?.id ?: "art-${UUID.randomUUID()}",
            communityId = communityId,
            authorName = existing?.authorName ?: author.fullName,
            title = title.trim(),
            slug = title.trim().lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-'),
            summary = summary.trim().ifBlank { body.trim().take(110) },
            category = category.ifBlank { "Architecture" },
            tags = existing?.tags ?: category.lowercase(),
            bodyMarkdown = body.trim(),
            status = "PUBLISHED",
            versionNumber = newVersion,
            versionHistorySerialized = history,
            updatedAt = now
        )
        dao.upsertArticle(entity)
        return NexusResult.Success(entity)
    }

    suspend fun restoreArticleVersion(article: ArticleEntity, versionBody: String, restoredFrom: Int, actor: MemberEntity) {
        val now = System.currentTimeMillis()
        val newVersion = article.versionNumber + 1
        val revEntry = "$newVersion|${actor.fullName}|Restored from v$restoredFrom|$now|$versionBody"
        dao.upsertArticle(
            article.copy(
                bodyMarkdown = versionBody,
                versionNumber = newVersion,
                versionHistorySerialized = "$revEntry@@${article.versionHistorySerialized}",
                updatedAt = now
            )
        )
    }

    suspend fun createExperiment(
        communityId: String,
        creator: MemberEntity,
        title: String,
        description: String,
        language: String,
        fileName: String,
        code: String
    ): NexusResult<ExperimentEntity> {
        if (title.trim().isBlank() || code.trim().isBlank()) {
            return NexusResult.Failure(NexusError.Validation("Title and code snippet are required."))
        }
        val entity = ExperimentEntity(
            id = "exp-${UUID.randomUUID()}",
            communityId = communityId,
            creatorName = creator.fullName,
            title = title.trim(),
            description = description.trim().ifBlank { "Technical lab experiment." },
            language = language,
            fileName = fileName.trim().ifBlank { "snippet.${language.lowercase()}" },
            codeContent = code.trim(),
            runStatus = "SANDBOX",
            notes = "Stored locally; isolated runner pending.",
            updatedAt = System.currentTimeMillis()
        )
        dao.upsertExperiment(entity)
        return NexusResult.Success(entity)
    }

    suspend fun toggleProjectStar(project: ProjectEntity) {
        val nextStarred = !project.isStarred
        val delta = if (nextStarred) 1 else -1
        dao.upsertProject(
            project.copy(
                isStarred = nextStarred,
                starsCount = (project.starsCount + delta).coerceAtLeast(0),
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun createTask(
        projectId: String,
        communityId: String,
        title: String,
        assigneeName: String,
        priority: Int,
        description: String = "",
        labels: String = ""
    ) {
        if (title.trim().isBlank()) return
        val now = System.currentTimeMillis()
        dao.upsertTask(
            ProjectTaskEntity(
                id = "task-${UUID.randomUUID()}",
                projectId = projectId,
                title = title.trim(),
                assigneeName = assigneeName.ifBlank { "Unassigned" },
                status = "TODO",
                priority = priority,
                description = description.trim(),
                labels = labels.trim(),
                createdAt = now,
                updatedAt = now
            )
        )
        addNotification(
            communityId = communityId,
            title = "New Issue Added",
            body = "\"${title.trim()}\" assigned to ${assigneeName.ifBlank { "Unassigned" }}.",
            type = "PROJECT",
            targetType = "PROJECT",
            targetId = projectId
        )
    }

    suspend fun cycleTaskStatus(task: ProjectTaskEntity) {
        val next = runCatching { TaskStatus.valueOf(task.status) }.getOrDefault(TaskStatus.TODO).next()
        dao.upsertTask(task.copy(status = next.name, updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteTask(taskId: String) {
        dao.deleteTaskById(taskId)
    }

    suspend fun createProjectDesign(
        projectId: String,
        communityId: String,
        title: String,
        category: String,
        screenName: String,
        specSummary: String,
        author: MemberEntity,
        accentHex: Long
    ) {
        if (title.trim().isBlank()) return
        val now = System.currentTimeMillis()
        dao.upsertProjectDesign(
            ProjectDesignEntity(
                id = "des-${UUID.randomUUID()}",
                projectId = projectId,
                title = title.trim(),
                category = category,
                screenName = screenName.trim().ifBlank { "ScreenSpec" },
                status = "Draft",
                authorName = "${author.fullName} (${author.username})",
                specSummary = specSummary.trim().ifBlank { "Design specification entry." },
                accentHex = accentHex,
                likes = 1,
                isLiked = true,
                updatedAt = now
            )
        )
        addNotification(
            communityId = communityId,
            title = "New Design Spec",
            body = "${author.username} added \"${title.trim()}\".",
            type = "PROJECT",
            targetType = "PROJECT",
            targetId = projectId
        )
    }

    suspend fun toggleDesignLike(design: ProjectDesignEntity) {
        val next = !design.isLiked
        dao.upsertProjectDesign(
            design.copy(
                isLiked = next,
                likes = (design.likes + if (next) 1 else -1).coerceAtLeast(0)
            )
        )
    }

    suspend fun cycleDesignStatus(design: ProjectDesignEntity) {
        val next = when (design.status) {
            "Draft" -> "In Review"
            "In Review" -> "Approved"
            else -> "Draft"
        }
        dao.upsertProjectDesign(design.copy(status = next, updatedAt = System.currentTimeMillis()))
    }

    suspend fun createProjectFile(
        projectId: String,
        path: String,
        language: String,
        content: String,
        commitMsg: String,
        author: MemberEntity
    ) {
        val cleanPath = path.trim().trimStart('/')
        if (cleanPath.isBlank()) return
        val name = cleanPath.substringAfterLast('/')
        val now = System.currentTimeMillis()
        val sizeKb = "%.1f KB".format((content.toByteArray().size / 1024f).coerceAtLeast(0.1f))
        dao.upsertProjectFile(
            ProjectFileEntity(
                id = "pf-${UUID.randomUUID()}",
                projectId = projectId,
                path = cleanPath,
                name = name,
                isDirectory = false,
                language = language,
                content = content,
                sizeLabel = sizeKb,
                lastCommitMsg = commitMsg.ifBlank { "feat: add $name" },
                updatedAt = now
            )
        )
        dao.upsertProjectCommit(
            ProjectCommitEntity(
                id = "cm-${UUID.randomUUID()}",
                projectId = projectId,
                shortHash = UUID.randomUUID().toString().take(7),
                authorName = "${author.fullName} (${author.username})",
                message = commitMsg.ifBlank { "feat: add $name" },
                branch = "main",
                additions = content.lines().size,
                deletions = 0,
                createdAt = now
            )
        )
    }

    suspend fun createThought(
        communityId: String,
        author: MemberEntity,
        category: String,
        body: String
    ): NexusResult<ThoughtEntity> {
        val trimmed = body.trim()
        if (trimmed.isEmpty()) return NexusResult.Failure(NexusError.Validation("Write a thought or insight first."))
        val entity = ThoughtEntity(
            id = "th-${UUID.randomUUID()}",
            communityId = communityId,
            authorId = author.id,
            authorName = author.fullName,
            authorHandle = author.username,
            category = category.ifBlank { "Insight" },
            body = trimmed,
            likesCount = 1,
            isLiked = true,
            isBookmarked = false,
            replyCount = 0,
            createdAt = System.currentTimeMillis()
        )
        dao.upsertThought(entity)
        addNotification(
            communityId = communityId,
            title = "New Thought · ${author.username}",
            body = trimmed.take(90),
            type = "THOUGHT",
            targetType = "THOUGHT",
            targetId = entity.id
        )
        return NexusResult.Success(entity)
    }

    suspend fun toggleThoughtLike(thought: ThoughtEntity) {
        val next = !thought.isLiked
        dao.upsertThought(
            thought.copy(
                isLiked = next,
                likesCount = (thought.likesCount + if (next) 1 else -1).coerceAtLeast(0)
            )
        )
    }

    suspend fun toggleThoughtBookmark(thought: ThoughtEntity) {
        dao.upsertThought(thought.copy(isBookmarked = !thought.isBookmarked))
    }

    suspend fun addThoughtReply(thought: ThoughtEntity, author: MemberEntity, content: String) {
        val trimmed = content.trim()
        if (trimmed.isEmpty()) return
        dao.upsertThoughtReply(
            ThoughtReplyEntity(
                id = UUID.randomUUID().toString(),
                thoughtId = thought.id,
                authorName = author.fullName,
                authorHandle = author.username,
                content = trimmed,
                createdAt = System.currentTimeMillis()
            )
        )
        dao.upsertThought(thought.copy(replyCount = thought.replyCount + 1))
    }

    suspend fun toggleEventRegistration(event: EventEntity) {
        val newState = !event.isRegistered
        val count = if (newState) event.registeredCount + 1 else (event.registeredCount - 1).coerceAtLeast(0)
        dao.upsertEvent(event.copy(isRegistered = newState, registeredCount = count))
    }

    suspend fun addNotification(
        communityId: String,
        title: String,
        body: String,
        type: String,
        targetType: String = "",
        targetId: String = ""
    ) {
        dao.upsertNotification(
            NotificationEntity(
                id = "notif-${UUID.randomUUID()}",
                communityId = communityId,
                title = title,
                body = body,
                type = type,
                targetType = targetType,
                targetId = targetId,
                isRead = false,
                createdAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun markNotificationRead(id: String) {
        dao.markNotificationRead(id)
    }

    suspend fun markAllNotificationsRead(communityId: String) {
        dao.markAllNotificationsRead(communityId)
    }

    suspend fun clearReadNotifications(communityId: String) {
        dao.clearReadNotifications(communityId)
    }

    suspend fun updateProfile(member: MemberEntity, bio: String, timezone: String) {
        dao.upsertMember(member.copy(bio = bio.trim(), timezone = timezone.trim()))
    }

    suspend fun createInvitation(
        communityId: String,
        email: String,
        role: String,
        actor: MemberEntity
    ): NexusResult<InvitationEntity> {
        if (actor.role.lowercase() !in setOf("owner", "admin")) {
            return NexusResult.Failure(NexusError.Forbidden)
        }
        val cleanEmail = email.trim()
        if (!cleanEmail.contains("@")) {
            return NexusResult.Failure(NexusError.Validation("Enter a valid email address."))
        }
        val code = "NX-${UUID.randomUUID().toString().take(6).uppercase()}"
        val now = System.currentTimeMillis()
        val invite = InvitationEntity(
            id = "inv-${UUID.randomUUID()}",
            communityId = communityId,
            invitedEmail = cleanEmail,
            invitedBy = actor.fullName,
            tokenHint = code,
            tokenHash = NexusSeedData.sha256(code),
            intendedRole = role.lowercase(),
            status = "PENDING",
            expiresAt = now + 72 * 3_600_000L,
            createdAt = now
        )
        dao.upsertInvitation(invite)
        dao.upsertAuditLog(
            AuditLogEntity(
                id = UUID.randomUUID().toString(),
                communityId = communityId,
                actorName = actor.fullName,
                action = "INVITATION_CREATED",
                targetType = "invitations",
                details = "Invited $cleanEmail as ${role.lowercase()} (hint $code).",
                createdAt = now
            )
        )
        return NexusResult.Success(invite)
    }

    suspend fun revokeInvitation(invite: InvitationEntity, actor: MemberEntity) {
        if (actor.role.lowercase() !in setOf("owner", "admin")) return
        dao.upsertInvitation(invite.copy(status = "REVOKED"))
        dao.upsertAuditLog(
            AuditLogEntity(
                id = UUID.randomUUID().toString(),
                communityId = invite.communityId,
                actorName = actor.fullName,
                action = "INVITATION_REVOKED",
                targetType = "invitations",
                details = "Revoked invitation for ${invite.invitedEmail}.",
                createdAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun addMember(
        communityId: String,
        fullName: String,
        username: String,
        role: String,
        bio: String,
        actor: MemberEntity
    ): NexusResult<MemberEntity> {
        if (actor.role.lowercase() !in setOf("owner", "admin")) {
            return NexusResult.Failure(NexusError.Forbidden)
        }
        val cleanName = fullName.trim()
        val cleanHandle = username.trim().uppercase().replace(Regex("[^A-Z0-9._-]"), "")
        if (cleanName.isBlank() || cleanHandle.isBlank()) {
            return NexusResult.Failure(NexusError.Validation("Name and nickname are required."))
        }
        val member = MemberEntity(
            id = "mem-${UUID.randomUUID()}",
            communityId = communityId,
            username = cleanHandle,
            fullName = cleanName,
            role = role.lowercase(),
            bio = bio.trim().ifBlank { "Member of NexusLab." },
            timezone = "Africa/Dar_es_Salaam",
            skillsSerialized = "Collaboration|Team|3|learning",
            isOnline = true,
            isActive = true,
            isCurrentUser = false
        )
        dao.upsertMember(member)
        dao.upsertAuditLog(
            AuditLogEntity(
                id = UUID.randomUUID().toString(),
                communityId = communityId,
                actorName = "${actor.fullName} (${actor.username})",
                action = "MEMBER_ADDED",
                targetType = "members",
                details = "Added $cleanName (@$cleanHandle) as ${role.lowercase()}.",
                createdAt = System.currentTimeMillis()
            )
        )
        return NexusResult.Success(member)
    }

    suspend fun validateInviteCode(rawCode: String): NexusResult<InvitationEntity> {
        val code = rawCode.trim()
        if (code.isBlank()) return NexusResult.Failure(NexusError.Validation("Enter an invitation code."))
        val invite = dao.findInvitationByHash(NexusSeedData.sha256(code))
            ?: return NexusResult.Failure(NexusError.NotFound)
        return when {
            invite.status == "REVOKED" -> NexusResult.Failure(NexusError.Forbidden)
            invite.status == "EXPIRED" || invite.expiresAt < System.currentTimeMillis() ->
                NexusResult.Failure(NexusError.Validation("Invitation expired."))
            else -> NexusResult.Success(invite)
        }
    }

    suspend fun simulateLocalSync(communityId: String) {
        dao.markAllMessagesSynced(communityId)
        dao.clearPendingOperations(communityId)
    }

    companion object {
        fun parseCsv(csv: String): List<String> =
            csv.split(",").map { it.trim() }.filter { it.isNotEmpty() }

        fun parseReactions(serialized: String): Map<String, Pair<Int, Boolean>> {
            if (serialized.isBlank()) return emptyMap()
            return serialized.split("|").mapNotNull { entry ->
                val parts = entry.split(":")
                if (parts.size == 3) {
                    val count = parts[1].toIntOrNull() ?: return@mapNotNull null
                    parts[0] to (count to parts[2].toBoolean())
                } else null
            }.toMap()
        }
    }
}
