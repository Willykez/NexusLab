package com.example.core.model

sealed interface NexusResult<out T> {
    data class Success<T>(val data: T) : NexusResult<T>
    data class Failure(val error: NexusError) : NexusResult<Nothing>
}

sealed interface NexusError {
    data object Unauthorized : NexusError
    data object Forbidden : NexusError
    data object NotFound : NexusError
    data object Network : NexusError
    data object Conflict : NexusError
    data class Validation(val message: String) : NexusError
    data class Unknown(val message: String) : NexusError
}

enum class CommunityRole(val label: String) {
    OWNER("Owner"),
    ADMIN("Admin"),
    MODERATOR("Moderator"),
    MEMBER("Member");

    val canManageChannels: Boolean get() = this == OWNER || this == ADMIN || this == MODERATOR
    val canInviteMembers: Boolean get() = this == OWNER || this == ADMIN
    val canModerateLive: Boolean get() = this == OWNER || this == ADMIN || this == MODERATOR
}

enum class ChannelType(val label: String) {
    TEXT("Text"),
    ANNOUNCEMENT("Announcement"),
    FORUM("Forum"),
    QA("Q&A"),
    RESOURCE("Resource")
}

enum class InvitationStatus(val label: String) {
    PENDING("Pending"),
    ACCEPTED("Accepted"),
    REVOKED("Revoked"),
    EXPIRED("Expired")
}

enum class LiveSessionType(val label: String) {
    VOICE("Voice Room"),
    VIDEO("Video Meeting"),
    STAGE("Live Stage")
}

enum class LiveSessionStatus(val label: String) {
    SCHEDULED("Scheduled"),
    LIVE("Live"),
    ENDED("Ended"),
    CANCELLED("Cancelled")
}

enum class IdeaStatus(val label: String) {
    PROPOSED("Proposed"),
    DISCUSSING("Discussing"),
    APPROVED("Approved"),
    IN_PROGRESS("In Progress"),
    COMPLETED("Completed"),
    REJECTED("Rejected"),
    ARCHIVED("Archived")
}

enum class ProjectStatus(val label: String) {
    PLANNING("Planning"),
    ACTIVE("Active"),
    PAUSED("Paused"),
    COMPLETED("Completed"),
    ARCHIVED("Archived")
}

enum class TaskStatus(val label: String) {
    TODO("To Do"),
    IN_PROGRESS("In Progress"),
    REVIEW("Review"),
    DONE("Done"),
    CANCELLED("Cancelled");

    fun next(): TaskStatus = when (this) {
        TODO -> IN_PROGRESS
        IN_PROGRESS -> REVIEW
        REVIEW -> DONE
        DONE -> TODO
        CANCELLED -> TODO
    }
}

enum class ArticleStatus(val label: String) {
    DRAFT("Draft"),
    PUBLISHED("Published"),
    ARCHIVED("Archived")
}

data class SkillItem(
    val name: String,
    val category: String,
    val proficiency: Int,
    val learningStatus: String
)

data class LiveParticipantUi(
    val userId: String,
    val name: String,
    val role: String, // host, speaker, listener
    val isMuted: Boolean = true,
    val isSpeaking: Boolean = false,
    val handRaised: Boolean = false
)

data class ArticleBlock(
    val type: String, // heading, paragraph, code, callout
    val content: String,
    val meta: String = ""
)

data class ArticleRevision(
    val versionNumber: Int,
    val editorName: String,
    val summary: String,
    val body: String,
    val createdAt: Long
)

data class SyncDiagnostics(
    val pendingOperations: Int,
    val lastSyncedLabel: String,
    val supabaseConfigured: Boolean,
    val liveKitConfigured: Boolean,
    val activeCommunitySlug: String
)
