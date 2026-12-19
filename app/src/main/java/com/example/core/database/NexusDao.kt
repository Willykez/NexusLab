package com.example.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface NexusDao {
    // Communities
    @Query("SELECT * FROM communities ORDER BY createdAt ASC")
    fun observeCommunities(): Flow<List<CommunityEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCommunities(items: List<CommunityEntity>)

    // Members
    @Query("SELECT * FROM members WHERE communityId = :communityId ORDER BY isCurrentUser DESC, role ASC, fullName ASC")
    fun observeMembers(communityId: String): Flow<List<MemberEntity>>

    @Query("SELECT * FROM members WHERE id = :id LIMIT 1")
    suspend fun getMemberById(id: String): MemberEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMembers(items: List<MemberEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMember(item: MemberEntity)

    // Invitations
    @Query("SELECT * FROM invitations WHERE communityId = :communityId ORDER BY createdAt DESC")
    fun observeInvitations(communityId: String): Flow<List<InvitationEntity>>

    @Query("SELECT * FROM invitations WHERE tokenHash = :hash LIMIT 1")
    suspend fun findInvitationByHash(hash: String): InvitationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertInvitation(item: InvitationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvitations(items: List<InvitationEntity>)

    // Spaces & Channels
    @Query("SELECT * FROM spaces WHERE communityId = :communityId ORDER BY name ASC")
    fun observeSpaces(communityId: String): Flow<List<SpaceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSpaces(items: List<SpaceEntity>)

    @Query("SELECT * FROM channels WHERE communityId = :communityId ORDER BY isDirectMessage ASC, name ASC")
    fun observeChannels(communityId: String): Flow<List<ChannelEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChannels(items: List<ChannelEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChannel(item: ChannelEntity)

    @Query("UPDATE channels SET unreadCount = 0 WHERE id = :channelId")
    suspend fun clearChannelUnread(channelId: String)

    @Query("UPDATE channels SET lastMessagePreview = :preview, lastActivityAt = :ts WHERE id = :channelId")
    suspend fun updateChannelPreview(channelId: String, preview: String, ts: Long)

    // Messages
    @Query("SELECT * FROM messages WHERE channelId = :channelId AND parentMessageId IS NULL ORDER BY createdAt ASC")
    fun observeChannelMessages(channelId: String): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE communityId = :communityId ORDER BY createdAt DESC")
    fun observeAllCommunityMessages(communityId: String): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE parentMessageId = :parentId ORDER BY createdAt ASC")
    fun observeThreadReplies(parentId: String): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE communityId = :communityId AND isBookmarked = 1 ORDER BY createdAt DESC")
    fun observeBookmarkedMessages(communityId: String): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE id = :id LIMIT 1")
    suspend fun getMessageById(id: String): MessageEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMessage(item: MessageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessages(items: List<MessageEntity>)

    @Query("UPDATE messages SET syncState = 'SYNCED' WHERE communityId = :communityId AND syncState = 'PENDING'")
    suspend fun markAllMessagesSynced(communityId: String)

    // Live Sessions
    @Query("SELECT * FROM live_sessions WHERE communityId = :communityId ORDER BY CASE WHEN status = 'LIVE' THEN 0 WHEN status = 'SCHEDULED' THEN 1 ELSE 2 END, scheduledAt ASC")
    fun observeLiveSessions(communityId: String): Flow<List<LiveSessionEntity>>

    @Query("SELECT * FROM live_sessions WHERE communityId = :communityId AND status = 'LIVE'")
    suspend fun getActiveLiveSessions(communityId: String): List<LiveSessionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLiveSession(item: LiveSessionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLiveSessions(items: List<LiveSessionEntity>)

    // Ideas
    @Query("SELECT * FROM ideas WHERE communityId = :communityId ORDER BY voteCount DESC, createdAt DESC")
    fun observeIdeas(communityId: String): Flow<List<IdeaEntity>>

    @Query("SELECT * FROM idea_comments WHERE ideaId = :ideaId ORDER BY createdAt ASC")
    fun observeIdeaComments(ideaId: String): Flow<List<IdeaCommentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertIdea(item: IdeaEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIdeas(items: List<IdeaEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertIdeaComment(item: IdeaCommentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIdeaComments(items: List<IdeaCommentEntity>)

    // Articles
    @Query("SELECT * FROM articles WHERE communityId = :communityId ORDER BY updatedAt DESC")
    fun observeArticles(communityId: String): Flow<List<ArticleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertArticle(item: ArticleEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArticles(items: List<ArticleEntity>)

    // Experiments
    @Query("SELECT * FROM experiments WHERE communityId = :communityId ORDER BY updatedAt DESC")
    fun observeExperiments(communityId: String): Flow<List<ExperimentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExperiment(item: ExperimentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExperiments(items: List<ExperimentEntity>)

    // Projects & Tasks
    @Query("SELECT * FROM projects WHERE communityId = :communityId ORDER BY updatedAt DESC")
    fun observeProjects(communityId: String): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM project_tasks WHERE projectId = :projectId ORDER BY priority ASC, createdAt ASC")
    fun observeProjectTasks(projectId: String): Flow<List<ProjectTaskEntity>>

    @Query("SELECT * FROM project_tasks ORDER BY priority ASC, createdAt ASC")
    fun observeAllTasks(): Flow<List<ProjectTaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProject(item: ProjectEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProjects(items: List<ProjectEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTask(item: ProjectTaskEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(items: List<ProjectTaskEntity>)

    @Query("DELETE FROM project_tasks WHERE id = :taskId")
    suspend fun deleteTaskById(taskId: String)

    @Query("DELETE FROM project_tasks WHERE projectId = :projectId AND githubIssueNumber > 0")
    suspend fun deleteGitHubTasksForProject(projectId: String)

    @Query("DELETE FROM projects WHERE communityId = :communityId AND isGitHubLinked = 1")
    suspend fun deleteGitHubProjects(communityId: String)

    // Project Files (GitHub-style explorer)
    @Query("SELECT * FROM project_files WHERE projectId = :projectId ORDER BY isDirectory DESC, path ASC")
    fun observeProjectFiles(projectId: String): Flow<List<ProjectFileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProjectFiles(items: List<ProjectFileEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProjectFile(item: ProjectFileEntity)

    @Query("DELETE FROM project_files WHERE projectId = :projectId")
    suspend fun deleteProjectFiles(projectId: String)

    // Project Commits
    @Query("SELECT * FROM project_commits WHERE projectId = :projectId ORDER BY createdAt DESC")
    fun observeProjectCommits(projectId: String): Flow<List<ProjectCommitEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProjectCommits(items: List<ProjectCommitEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProjectCommit(item: ProjectCommitEntity)

    @Query("DELETE FROM project_commits WHERE projectId = :projectId")
    suspend fun deleteProjectCommits(projectId: String)

    // Project Designs
    @Query("SELECT * FROM project_designs WHERE projectId = :projectId ORDER BY updatedAt DESC")
    fun observeProjectDesigns(projectId: String): Flow<List<ProjectDesignEntity>>

    @Query("SELECT * FROM project_designs ORDER BY updatedAt DESC")
    fun observeAllProjectDesigns(): Flow<List<ProjectDesignEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProjectDesigns(items: List<ProjectDesignEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProjectDesign(item: ProjectDesignEntity)

    // Thoughts & Insights
    @Query("SELECT * FROM thoughts WHERE communityId = :communityId ORDER BY createdAt DESC")
    fun observeThoughts(communityId: String): Flow<List<ThoughtEntity>>

    @Query("SELECT * FROM thought_replies WHERE thoughtId = :thoughtId ORDER BY createdAt ASC")
    fun observeThoughtReplies(thoughtId: String): Flow<List<ThoughtReplyEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertThoughts(items: List<ThoughtEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertThought(item: ThoughtEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertThoughtReplies(items: List<ThoughtReplyEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertThoughtReply(item: ThoughtReplyEntity)

    // Events
    @Query("SELECT * FROM events WHERE communityId = :communityId ORDER BY startsAt ASC")
    fun observeEvents(communityId: String): Flow<List<EventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEvent(item: EventEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvents(items: List<EventEntity>)

    // Notifications
    @Query("SELECT * FROM notifications WHERE communityId = :communityId ORDER BY createdAt DESC")
    fun observeNotifications(communityId: String): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNotification(item: NotificationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotifications(items: List<NotificationEntity>)

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markNotificationRead(id: String)

    @Query("UPDATE notifications SET isRead = 1 WHERE communityId = :communityId")
    suspend fun markAllNotificationsRead(communityId: String)

    @Query("DELETE FROM notifications WHERE communityId = :communityId AND isRead = 1")
    suspend fun clearReadNotifications(communityId: String)

    // Audit Logs
    @Query("SELECT * FROM audit_logs WHERE communityId = :communityId ORDER BY createdAt DESC")
    fun observeAuditLogs(communityId: String): Flow<List<AuditLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAuditLog(item: AuditLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLogs(items: List<AuditLogEntity>)

    // Pending Operations
    @Query("SELECT * FROM pending_operations WHERE communityId = :communityId ORDER BY createdAt DESC")
    fun observePendingOperations(communityId: String): Flow<List<PendingOperationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPendingOperation(item: PendingOperationEntity)

    @Query("DELETE FROM pending_operations WHERE communityId = :communityId")
    suspend fun clearPendingOperations(communityId: String)

    // Seed check
    @Query("SELECT COUNT(*) FROM communities")
    suspend fun communityCount(): Int
}
