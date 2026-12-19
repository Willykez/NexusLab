package com.example.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        CommunityEntity::class,
        MemberEntity::class,
        InvitationEntity::class,
        SpaceEntity::class,
        ChannelEntity::class,
        MessageEntity::class,
        LiveSessionEntity::class,
        IdeaEntity::class,
        IdeaCommentEntity::class,
        ArticleEntity::class,
        ExperimentEntity::class,
        ProjectEntity::class,
        ProjectTaskEntity::class,
        ProjectFileEntity::class,
        ProjectCommitEntity::class,
        ProjectDesignEntity::class,
        ThoughtEntity::class,
        ThoughtReplyEntity::class,
        EventEntity::class,
        NotificationEntity::class,
        AuditLogEntity::class,
        PendingOperationEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class NexusDatabase : RoomDatabase() {
    abstract fun nexusDao(): NexusDao

    companion object {
        @Volatile
        private var INSTANCE: NexusDatabase? = null

        fun getInstance(context: Context): NexusDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NexusDatabase::class.java,
                    "nexuslab_workspace.db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
