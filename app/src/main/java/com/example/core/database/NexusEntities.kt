package com.example.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "communities")
data class CommunityEntity(
    @PrimaryKey val id: String,
    val name: String,
    val slug: String,
    val description: String,
    val ownerId: String,
    val isPrivate: Boolean = true,
    val memberCount: Int = 1,
    val createdAt: Long
)

@Entity(tableName = "members")
data class MemberEntity(
    @PrimaryKey val id: String,
    val communityId: String,
    val username: String,
    val fullName: String,
    val role: String,
    val bio: String,
    val timezone: String,
    val skillsSerialized: String, // name|category|proficiency|status;;
    val isOnline: Boolean = true,
    val isActive: Boolean = true,
    val isCurrentUser: Boolean = false
)

@Entity(tableName = "invitations")
data class InvitationEntity(
    @PrimaryKey val id: String,
    val communityId: String,
    val invitedEmail: String,
    val invitedBy: String,
    val tokenHint: String,
    val tokenHash: String,
    val intendedRole: String,
    val status: String,
    val expiresAt: Long,
    val createdAt: Long
)

@Entity(tableName = "spaces")
data class SpaceEntity(
    @PrimaryKey val id: String,
    val communityId: String,
    val name: String,
    val slug: String,
    val description: String,
    val isPrivate: Boolean = false
)

@Entity(tableName = "channels")
data class ChannelEntity(
    @PrimaryKey val id: String,
    val communityId: String,
    val spaceId: String,
    val name: String,
    val description: String,
    val type: String,
    val isPrivate: Boolean = false,
    val isDirectMessage: Boolean = false,
    val unreadCount: Int = 0,
    val lastMessagePreview: String = "",
    val lastActivityAt: Long = 0L
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey val id: String,
    val communityId: String,
    val channelId: String,
    val senderId: String,
    val senderName: String,
    val senderRole: String,
    val parentMessageId: String? = null,
    val content: String,
    val clientMessageId: String,
    val syncState: String = "SYNCED", // PENDING, SYNCED
    val isBookmarked: Boolean = false,
    val reactionsSerialized: String = "", // emoji:count:mine|emoji:count:mine
    val createdAt: Long,
    val editedAt: Long? = null
)

@Entity(tableName = "live_sessions")
data class LiveSessionEntity(
    @PrimaryKey val id: String,
    val communityId: String,
    val hostId: String,
    val hostName: String,
    val title: String,
    val description: String,
    val type: String, // VOICE, VIDEO, STAGE
    val status: String, // SCHEDULED, LIVE, ENDED
    val scheduledAt: Long,
    val participantCount: Int,
    val speakerCount: Int,
    val notes: String = ""
)

@Entity(tableName = "ideas")
data class IdeaEntity(
    @PrimaryKey val id: String,
    val communityId: String,
    val authorName: String,
    val title: String,
    val description: String,
    val status: String,
    val voteCount: Int,
    val userVote: Int = 0, // -1, 0, 1
    val commentCount: Int = 0,
    val tags: String = "",
    val createdAt: Long
)

@Entity(tableName = "idea_comments")
data class IdeaCommentEntity(
    @PrimaryKey val id: String,
    val ideaId: String,
    val authorName: String,
    val content: String,
    val createdAt: Long
)

@Entity(tableName = "articles")
data class ArticleEntity(
    @PrimaryKey val id: String,
    val communityId: String,
    val authorName: String,
    val title: String,
    val slug: String,
    val summary: String,
    val category: String,
    val tags: String,
    val bodyMarkdown: String,
    val status: String,
    val versionNumber: Int,
    val versionHistorySerialized: String, // v|editor|summary|ts|body@@
    val updatedAt: Long
)

@Entity(tableName = "experiments")
data class ExperimentEntity(
    @PrimaryKey val id: String,
    val communityId: String,
    val creatorName: String,
    val title: String,
    val description: String,
    val language: String,
    val fileName: String,
    val codeContent: String,
    val runStatus: String,
    val notes: String,
    val updatedAt: Long
)

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey val id: String,
    val communityId: String,
    val name: String,
    val description: String,
    val status: String,
    val repositoryUrl: String,
    val milestoneTitle: String,
    val contributorCount: Int,
    val updatedAt: Long
)

@Entity(tableName = "project_tasks")
data class ProjectTaskEntity(
    @PrimaryKey val id: String,
    val projectId: String,
    val title: String,
    val assigneeName: String,
    val status: String,
    val priority: Int,
    val createdAt: Long
)

@Entity(tableName = "events")
data class EventEntity(
    @PrimaryKey val id: String,
    val communityId: String,
    val title: String,
    val description: String,
    val hostName: String,
    val startsAt: Long,
    val durationMinutes: Int,
    val isRegistered: Boolean = false,
    val registeredCount: Int = 0,
    val linkedSessionId: String? = null
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val communityId: String,
    val title: String,
    val body: String,
    val type: String,
    val isRead: Boolean = false,
    val createdAt: Long
)

@Entity(tableName = "audit_logs")
data class AuditLogEntity(
    @PrimaryKey val id: String,
    val communityId: String,
    val actorName: String,
    val action: String,
    val targetType: String,
    val details: String,
    val createdAt: Long
)

@Entity(tableName = "pending_operations")
data class PendingOperationEntity(
    @PrimaryKey val id: String,
    val communityId: String,
    val operationType: String,
    val entityId: String,
    val summary: String,
    val status: String = "QUEUED",
    val createdAt: Long
)
