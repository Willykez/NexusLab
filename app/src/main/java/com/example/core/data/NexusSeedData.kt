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
import com.example.core.database.ProjectEntity
import com.example.core.database.ProjectTaskEntity
import com.example.core.database.SpaceEntity
import java.security.MessageDigest

object NexusSeedData {
    const val COMMUNITY_PRIMARY_ID = "comm-nexus-core"
    const val COMMUNITY_ARCHIVE_ID = "comm-systems-guild"

    fun sha256(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.trim().uppercase().toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    suspend fun seedIfEmpty(dao: NexusDao) {
        if (dao.communityCount() > 0) return

        val now = System.currentTimeMillis()
        val hour = 3_600_000L
        val day = 86_400_000L

        dao.insertCommunities(
            listOf(
                CommunityEntity(
                    id = COMMUNITY_PRIMARY_ID,
                    name = "NexusLab",
                    slug = "dizmacy-developers",
                    description = "Private invitation-only technology team founded by 5 core builders.",
                    ownerId = "mem-willykez",
                    isPrivate = true,
                    memberCount = 5,
                    createdAt = now - 30 * day
                ),
                CommunityEntity(
                    id = COMMUNITY_ARCHIVE_ID,
                    name = "Systems Study Guild",
                    slug = "systems-guild",
                    description = "Multi-community sandbox verifying tenant isolation across workspaces.",
                    ownerId = "mem-willykez",
                    isPrivate = true,
                    memberCount = 5,
                    createdAt = now - 14 * day
                )
            )
        )

        dao.insertMembers(
            listOf(
                MemberEntity(
                    id = "mem-willykez",
                    communityId = COMMUNITY_PRIMARY_ID,
                    username = "WILLYKEZ",
                    fullName = "Elia Mwenda",
                    role = "owner",
                    bio = "Lead Android & systems architect focused on Kotlin, Jetpack Compose, PostgreSQL RLS, and offline-first sync.",
                    timezone = "Africa/Dar_es_Salaam",
                    skillsSerialized = "Kotlin|Mobile|5|teaching;;Jetpack Compose|Mobile|4|building;;PostgreSQL RLS|Backend|4|building;;LiveKit WebRTC|Media|3|learning;;Supabase Edge|Backend|4|building",
                    isOnline = true,
                    isActive = true,
                    isCurrentUser = true
                ),
                MemberEntity(
                    id = "mem-dizaki",
                    communityId = COMMUNITY_PRIMARY_ID,
                    username = "DIZAKI",
                    fullName = "Ezekiel Enock",
                    role = "admin",
                    bio = "Co-founder & backend engineer leading architecture decisions, schema migrations, and API design.",
                    timezone = "Africa/Dar_es_Salaam",
                    skillsSerialized = "PostgreSQL|Backend|5|teaching;;TypeScript|Backend|4|building;;System Design|Architecture|4|building",
                    isOnline = true,
                    isActive = true
                ),
                MemberEntity(
                    id = "mem-mchibula",
                    communityId = COMMUNITY_PRIMARY_ID,
                    username = "MCHIBULA",
                    fullName = "Pili Machibula",
                    role = "moderator",
                    bio = "Developer focused on testing, documentation, live session moderation, and knowledge base quality.",
                    timezone = "Africa/Dar_es_Salaam",
                    skillsSerialized = "Documentation|Product|5|teaching;;Kotlin|Mobile|4|building;;QA Testing|Security|4|building",
                    isOnline = true,
                    isActive = true
                ),
                MemberEntity(
                    id = "mem-galaxy",
                    communityId = COMMUNITY_PRIMARY_ID,
                    username = "GALAXY",
                    fullName = "Gerald Karisha",
                    role = "member",
                    bio = "Builder exploring mobile engineering, LiveKit media rooms, CI/CD workflows, and lab experiments.",
                    timezone = "Africa/Dar_es_Salaam",
                    skillsSerialized = "Android SDK|Mobile|4|building;;LiveKit|Media|3|learning;;CI/CD|DevOps|4|building",
                    isOnline = true,
                    isActive = true
                ),
                MemberEntity(
                    id = "mem-zawadi",
                    communityId = COMMUNITY_PRIMARY_ID,
                    username = "ZAWADI",
                    fullName = "Zawadi Martine",
                    role = "member",
                    bio = "UI/UX & Compose engineer crafting accessible dark-first developer interfaces and collaborative flows.",
                    timezone = "Africa/Dar_es_Salaam",
                    skillsSerialized = "Compose UI|Mobile|4|building;;Design Systems|Design|5|teaching;;Research|Product|4|building",
                    isOnline = true,
                    isActive = true
                )
            )
        )

        dao.insertInvitations(
            listOf(
                InvitationEntity(
                    id = "inv-1",
                    communityId = COMMUNITY_PRIMARY_ID,
                    invitedEmail = "new.member@nexuslab.dev",
                    invitedBy = "Elia Mwenda (WILLYKEZ)",
                    tokenHint = "NEXUS-2026",
                    tokenHash = sha256("NEXUS-2026"),
                    intendedRole = "member",
                    status = "PENDING",
                    expiresAt = now + 7 * day,
                    createdAt = now - 5 * hour
                ),
                InvitationEntity(
                    id = "inv-2",
                    communityId = COMMUNITY_PRIMARY_ID,
                    invitedEmail = "ezekiel.enock@nexuslab.dev",
                    invitedBy = "Elia Mwenda (WILLYKEZ)",
                    tokenHint = "DIZ-0002",
                    tokenHash = sha256("DIZ-0002"),
                    intendedRole = "admin",
                    status = "ACCEPTED",
                    expiresAt = now + day,
                    createdAt = now - 10 * day
                ),
                InvitationEntity(
                    id = "inv-3",
                    communityId = COMMUNITY_PRIMARY_ID,
                    invitedEmail = "expired.guest@example.org",
                    invitedBy = "Ezekiel Enock (DIZAKI)",
                    tokenHint = "OLD-1042",
                    tokenHash = sha256("OLD-1042"),
                    intendedRole = "member",
                    status = "REVOKED",
                    expiresAt = now - day,
                    createdAt = now - 14 * day
                )
            )
        )

        dao.insertSpaces(
            listOf(
                SpaceEntity("sp-core", COMMUNITY_PRIMARY_ID, "Core Engineering", "core-engineering", "Architecture, releases, and team announcements", false),
                SpaceEntity("sp-android", COMMUNITY_PRIMARY_ID, "Android Guild", "android-guild", "Kotlin, Compose UI, Room, and offline sync", false),
                SpaceEntity("sp-backend", COMMUNITY_PRIMARY_ID, "Backend & DB", "backend-db", "Supabase, PostgreSQL migrations, RLS, and Edge Functions", false),
                SpaceEntity("sp-security", COMMUNITY_PRIMARY_ID, "Security Lab", "security-lab", "Private security reviews and authorization audits", true)
            )
        )

        dao.insertChannels(
            listOf(
                ChannelEntity("ch-announce", COMMUNITY_PRIMARY_ID, "sp-core", "announcements", "Release gates, sprint kickoffs, and key architectural freezes.", "ANNOUNCEMENT", false, false, 1, "WILLYKEZ: Team of 5 locked in for NexusLab v0.1.", now - 45 * 60_000L),
                ChannelEntity("ch-general", COMMUNITY_PRIMARY_ID, "sp-core", "general", "Daily engineering check-ins and cross-team technical discussion.", "TEXT", false, false, 2, "Pushed the modular Room DAO + typed NexusResult sealed errors.", now - 15 * 60_000L),
                ChannelEntity("ch-compose", COMMUNITY_PRIMARY_ID, "sp-android", "kotlin-compose", "Material 3 dark workspace tokens, adaptive layouts, and Compose state.", "FORUM", false, false, 1, "ZAWADI: Cosmic glass cards & live avatar rings ready!", now - 32 * 60_000L),
                ChannelEntity("ch-rls", COMMUNITY_PRIMARY_ID, "sp-backend", "postgres-rls", "Row Level Security helpers, composite FKs, and pgTAP policies.", "QA", false, false, 0, "DIZAKI: private.can_access_channel() avoids recursion.", now - 2 * hour),
                ChannelEntity("ch-livekit", COMMUNITY_PRIMARY_ID, "sp-android", "livekit-media", "Voice rooms, stage moderation grants, and Android 14+ foreground services.", "TEXT", false, false, 1, "GALAXY: Video meeting PiP and mic permission check look clean.", now - 3 * hour),
                ChannelEntity("ch-audit", COMMUNITY_PRIMARY_ID, "sp-security", "rls-audit", "Private security verification matrix for our workspace.", "RESOURCE", true, false, 0, "MCHIBULA: Cross-tenant test checklist updated.", now - 5 * hour),
                // Direct messages with the other 4 real members
                ChannelEntity("dm-dizaki", COMMUNITY_PRIMARY_ID, "sp-core", "DIZAKI (Ezekiel Enock)", "Direct message · Admin", "TEXT", true, true, 1, "Can you review migration 010 before our live talk?", now - 25 * 60_000L),
                ChannelEntity("dm-mchibula", COMMUNITY_PRIMARY_ID, "sp-core", "MCHIBULA (Pili Machibula)", "Direct message · Moderator", "TEXT", true, true, 0, "Shared notes and agenda are ready for tonight.", now - 90 * 60_000L),
                ChannelEntity("dm-galaxy", COMMUNITY_PRIMARY_ID, "sp-core", "GALAXY (Gerald Karisha)", "Direct message · Member", "TEXT", true, true, 0, "Testing the LiveKit video grid on my phone next.", now - 3 * hour),
                ChannelEntity("dm-zawadi", COMMUNITY_PRIMARY_ID, "sp-core", "ZAWADI (Zawadi Martine)", "Direct message · Member", "TEXT", true, true, 1, "The hexagon speaker spotlight looks fire!", now - 40 * 60_000L)
            )
        )

        dao.insertMessages(
            listOf(
                MessageEntity(
                    id = "msg-1",
                    communityId = COMMUNITY_PRIMARY_ID,
                    channelId = "ch-general",
                    senderId = "mem-dizaki",
                    senderName = "Ezekiel Enock (DIZAKI)",
                    senderRole = "admin",
                    content = "Quick reminder from Sprint 0: `channel_pins` must be created **after** `messages` in the migration sequence because it references `message_id`. Every community-owned table carries `community_id` for multi-tenant isolation.",
                    clientMessageId = "cli-1",
                    syncState = "SYNCED",
                    isBookmarked = true,
                    reactionsSerialized = "👍:4:true|🔒:2:false",
                    createdAt = now - 3 * hour
                ),
                MessageEntity(
                    id = "msg-2",
                    communityId = COMMUNITY_PRIMARY_ID,
                    channelId = "ch-general",
                    senderId = "mem-mchibula",
                    senderName = "Pili Machibula (MCHIBULA)",
                    senderRole = "moderator",
                    content = "Here is the typed error wrapper we're enforcing across repositories so vendor exceptions never leak into Compose screens:\n```kotlin\nsealed interface NexusResult<out T> {\n    data class Success<T>(val data: T) : NexusResult<T>\n    data class Failure(val error: NexusError) : NexusResult<Nothing>\n}\n```",
                    clientMessageId = "cli-2",
                    syncState = "SYNCED",
                    reactionsSerialized = "🔥:5:true|✅:3:false",
                    createdAt = now - 2 * hour
                ),
                MessageEntity(
                    id = "msg-3",
                    communityId = COMMUNITY_PRIMARY_ID,
                    channelId = "ch-general",
                    senderId = "mem-willykez",
                    senderName = "Elia Mwenda (WILLYKEZ)",
                    senderRole = "owner",
                    content = "Awesome work team! All 5 core members are now synced in NexusLab with our real profiles and photos. We're ready to invite new members anytime via the Admin panel.",
                    clientMessageId = "cli-3",
                    syncState = "SYNCED",
                    reactionsSerialized = "🚀:5:true",
                    createdAt = now - 15 * 60_000L
                ),
                // Thread replies under msg-2
                MessageEntity(
                    id = "msg-2-r1",
                    communityId = COMMUNITY_PRIMARY_ID,
                    channelId = "ch-general",
                    senderId = "mem-zawadi",
                    senderName = "Zawadi Martine (ZAWADI)",
                    senderRole = "member",
                    parentMessageId = "msg-2",
                    content = "Should `Validation` carry an optional field name so text fields can highlight inline?",
                    clientMessageId = "cli-2-r1",
                    syncState = "SYNCED",
                    createdAt = now - 95 * 60_000L
                ),
                MessageEntity(
                    id = "msg-2-r2",
                    communityId = COMMUNITY_PRIMARY_ID,
                    channelId = "ch-general",
                    senderId = "mem-galaxy",
                    senderName = "Gerald Karisha (GALAXY)",
                    senderRole = "member",
                    parentMessageId = "msg-2",
                    content = "Agreed — keeping `Validation(val message: String)` for v0.1 keeps it clean until we wire Supabase Edge Functions.",
                    clientMessageId = "cli-2-r2",
                    syncState = "SYNCED",
                    createdAt = now - 70 * 60_000L
                ),
                // Announcements
                MessageEntity(
                    id = "msg-a1",
                    communityId = COMMUNITY_PRIMARY_ID,
                    channelId = "ch-announce",
                    senderId = "mem-willykez",
                    senderName = "Elia Mwenda (WILLYKEZ)",
                    senderRole = "owner",
                    content = "**NexusLab v0.1.0 Team Locked (5 Founding Members).**\nWILLYKEZ (Elia), DIZAKI (Ezekiel), MCHIBULA (Pili), GALAXY (Gerald), and ZAWADI (Zawadi) are building together. New members can be added anytime via invite code or Admin.",
                    clientMessageId = "cli-a1",
                    syncState = "SYNCED",
                    isBookmarked = true,
                    reactionsSerialized = "🎯:5:true|👏:4:false",
                    createdAt = now - 45 * 60_000L
                ),
                // Compose channel
                MessageEntity(
                    id = "msg-c1",
                    communityId = COMMUNITY_PRIMARY_ID,
                    channelId = "ch-compose",
                    senderId = "mem-zawadi",
                    senderName = "Zawadi Martine (ZAWADI)",
                    senderRole = "member",
                    content = "Updated our `NexusTypography` to bundle **Inter** and **JetBrains Mono** locally in `res/font/`, paired with glowing gradient avatar rings showing all 5 real portraits.",
                    clientMessageId = "cli-c1",
                    syncState = "SYNCED",
                    reactionsSerialized = "🎨:4:true",
                    createdAt = now - 32 * 60_000L
                ),
                // Postgres RLS channel
                MessageEntity(
                    id = "msg-r1",
                    communityId = COMMUNITY_PRIMARY_ID,
                    channelId = "ch-rls",
                    senderId = "mem-dizaki",
                    senderName = "Ezekiel Enock (DIZAKI)",
                    senderRole = "admin",
                    content = "Security helper check for non-recursive RLS:\n```sql\ncreate or replace function private.is_community_member(\n    target_community uuid\n) returns boolean language sql stable security definer\nset search_path = '' as $$\n    select exists (\n        select 1 from public.community_members m\n        where m.community_id = target_community\n          and m.user_id = (select auth.uid())\n          and m.is_active = true\n    );\n$$;\n```",
                    clientMessageId = "cli-r1",
                    syncState = "SYNCED",
                    isBookmarked = true,
                    reactionsSerialized = "🔐:5:true",
                    createdAt = now - 2 * hour
                ),
                // LiveKit channel
                MessageEntity(
                    id = "msg-l1",
                    communityId = COMMUNITY_PRIMARY_ID,
                    channelId = "ch-livekit",
                    senderId = "mem-galaxy",
                    senderName = "Gerald Karisha (GALAXY)",
                    senderRole = "member",
                    content = "Video Meeting spotlight and PiP preview are running smoothly. Once we add `LIVEKIT_URL` in `.env`, the Edge Function will mint real short-lived room tokens.",
                    clientMessageId = "cli-l1",
                    syncState = "SYNCED",
                    reactionsSerialized = "📹:4:true",
                    createdAt = now - 3 * hour
                ),
                // DMs
                MessageEntity(
                    id = "msg-dm1",
                    communityId = COMMUNITY_PRIMARY_ID,
                    channelId = "dm-dizaki",
                    senderId = "mem-dizaki",
                    senderName = "Ezekiel Enock (DIZAKI)",
                    senderRole = "admin",
                    content = "Hey WILLYKEZ, can you review migration `20261218001000_rls_policies.sql` before our Friday stage talk?",
                    clientMessageId = "cli-dm1",
                    syncState = "SYNCED",
                    createdAt = now - 25 * 60_000L
                ),
                MessageEntity(
                    id = "msg-dm2",
                    communityId = COMMUNITY_PRIMARY_ID,
                    channelId = "dm-mchibula",
                    senderId = "mem-mchibula",
                    senderName = "Pili Machibula (MCHIBULA)",
                    senderRole = "moderator",
                    content = "Shared notes and agenda are ready for all 5 of us tonight.",
                    clientMessageId = "cli-dm2",
                    syncState = "SYNCED",
                    createdAt = now - 90 * 60_000L
                ),
                MessageEntity(
                    id = "msg-dm3",
                    communityId = COMMUNITY_PRIMARY_ID,
                    channelId = "dm-galaxy",
                    senderId = "mem-galaxy",
                    senderName = "Gerald Karisha (GALAXY)",
                    senderRole = "member",
                    content = "Testing the LiveKit video grid and screen share toggle on my phone next!",
                    clientMessageId = "cli-dm3",
                    syncState = "SYNCED",
                    createdAt = now - 3 * hour
                ),
                MessageEntity(
                    id = "msg-dm4",
                    communityId = COMMUNITY_PRIMARY_ID,
                    channelId = "dm-zawadi",
                    senderId = "mem-zawadi",
                    senderName = "Zawadi Martine (ZAWADI)",
                    senderRole = "member",
                    content = "The hexagon speaker spotlight and waveform look super sharp with our photos!",
                    clientMessageId = "cli-dm4",
                    syncState = "SYNCED",
                    createdAt = now - 40 * 60_000L
                )
            )
        )

        dao.insertLiveSessions(
            listOf(
                LiveSessionEntity(
                    id = "live-1",
                    communityId = COMMUNITY_PRIMARY_ID,
                    hostId = "mem-willykez",
                    hostName = "Elia Mwenda (WILLYKEZ)",
                    title = "PostgreSQL RLS Deep Dive & Tenant Isolation",
                    description = "Walkthrough with MCHIBULA & ZAWADI on non-recursive SECURITY DEFINER helpers and safe migration ordering.",
                    type = "STAGE",
                    status = "LIVE",
                    scheduledAt = now - 20 * 60_000L,
                    participantCount = 3,
                    speakerCount = 2,
                    participantIdsCsv = "mem-willykez,mem-mchibula,mem-zawadi",
                    notes = "• Keep search_path empty on SECURITY DEFINER functions\n• Revoke default PUBLIC execution\n• Verify cross-tenant INSERT rejection, not just SELECT"
                ),
                LiveSessionEntity(
                    id = "live-2",
                    communityId = COMMUNITY_PRIMARY_ID,
                    hostId = "mem-dizaki",
                    hostName = "Ezekiel Enock (DIZAKI)",
                    title = "CameraX & Foreground Media Services",
                    description = "Voice room with GALAXY covering camera lifecycle binding, mic permissions, and call state recovery.",
                    type = "VOICE",
                    status = "LIVE",
                    scheduledAt = now - 5 * 60_000L,
                    participantCount = 2,
                    speakerCount = 2,
                    participantIdsCsv = "mem-dizaki,mem-galaxy",
                    notes = "• Request RECORD_AUDIO & CAMERA via Compose launcher\n• Keep call state resilient across backgrounding"
                ),
                LiveSessionEntity(
                    id = "live-3",
                    communityId = COMMUNITY_PRIMARY_ID,
                    hostId = "mem-zawadi",
                    hostName = "Zawadi Martine (ZAWADI)",
                    title = "Adaptive Compose Layouts Video Review",
                    description = "Scheduled video meeting reviewing our adaptive Light/Dark glass cards and tablet split-pane layouts.",
                    type = "VIDEO",
                    status = "SCHEDULED",
                    scheduledAt = now + 5 * hour,
                    participantCount = 5,
                    speakerCount = 5,
                    participantIdsCsv = "mem-zawadi,mem-willykez,mem-dizaki,mem-mchibula,mem-galaxy",
                    notes = ""
                ),
                LiveSessionEntity(
                    id = "live-4",
                    communityId = COMMUNITY_PRIMARY_ID,
                    hostId = "mem-mchibula",
                    hostName = "Pili Machibula (MCHIBULA)",
                    title = "Sprint 0 Architecture Retrospective",
                    description = "Team review of modular boundaries, repository contracts, and CI checks.",
                    type = "STAGE",
                    status = "ENDED",
                    scheduledAt = now - 2 * day,
                    participantCount = 5,
                    speakerCount = 5,
                    participantIdsCsv = "mem-mchibula,mem-willykez,mem-dizaki,mem-galaxy,mem-zawadi",
                    notes = "Agreed to keep AI deferred until Milestone M8."
                )
            )
        )

        dao.insertIdeas(
            listOf(
                IdeaEntity(
                    id = "idea-1",
                    communityId = COMMUNITY_PRIMARY_ID,
                    authorName = "Ezekiel Enock (DIZAKI)",
                    title = "Transactional Outbox for Realtime Events",
                    description = "Guarantee message.created and notification.created events are never lost between PostgreSQL commit and realtime broadcast.",
                    status = "APPROVED",
                    voteCount = 5,
                    userVote = 1,
                    commentCount = 2,
                    tags = "backend,realtime,reliability",
                    createdAt = now - 2 * day
                ),
                IdeaEntity(
                    id = "idea-2",
                    communityId = COMMUNITY_PRIMARY_ID,
                    authorName = "Zawadi Martine (ZAWADI)",
                    title = "Markdown Composer with Live Preview Tab",
                    description = "Let members toggle between raw Markdown editing and rendered code-block preview before posting technical answers.",
                    status = "IN_PROGRESS",
                    voteCount = 5,
                    userVote = 1,
                    commentCount = 1,
                    tags = "android,compose,ux",
                    createdAt = now - 3 * day
                ),
                IdeaEntity(
                    id = "idea-3",
                    communityId = COMMUNITY_PRIMARY_ID,
                    authorName = "Pili Machibula (MCHIBULA)",
                    title = "Automated pgTAP Cross-Tenant CI Gate",
                    description = "Run owner/member/non-member assertions on every pull request touching supabase/migrations/.",
                    status = "DISCUSSING",
                    voteCount = 4,
                    userVote = 0,
                    commentCount = 0,
                    tags = "security,ci,postgres",
                    createdAt = now - day
                ),
                IdeaEntity(
                    id = "idea-4",
                    communityId = COMMUNITY_PRIMARY_ID,
                    authorName = "Gerald Karisha (GALAXY)",
                    title = "Isolated Code Runner for Lab Experiments",
                    description = "Dispatch experiment_runs jobs to a sandboxed container runner with strict CPU/memory caps and no outbound internet.",
                    status = "PROPOSED",
                    voteCount = 4,
                    userVote = 0,
                    commentCount = 0,
                    tags = "lab,security,infra",
                    createdAt = now - 8 * hour
                )
            )
        )

        dao.insertIdeaComments(
            listOf(
                IdeaCommentEntity("ic-1", "idea-1", "Elia Mwenda (WILLYKEZ)", "Strong approval — pairs naturally with idempotency_keys on retry.", now - 20 * hour),
                IdeaCommentEntity("ic-2", "idea-1", "Pili Machibula (MCHIBULA)", "Make sure the outbox worker redacts private attachment paths.", now - 12 * hour),
                IdeaCommentEntity("ic-3", "idea-2", "Gerald Karisha (GALAXY)", "Preview toggle inside MessagingScreen works really smoothly.", now - 16 * hour)
            )
        )

        dao.insertArticles(
            listOf(
                ArticleEntity(
                    id = "art-1",
                    communityId = COMMUNITY_PRIMARY_ID,
                    authorName = "Elia Mwenda (WILLYKEZ)",
                    title = "Multi-Tenant Security with PostgreSQL RLS",
                    slug = "multi-tenant-rls",
                    summary = "How NexusLab isolates private communities using tenant-scoped rows, composite foreign keys, and non-recursive helpers.",
                    category = "Security",
                    tags = "postgres,rls,multi-tenant",
                    bodyMarkdown = """
                        ## Why Tenant Isolation Starts Day One
                        Even though our founding team has five members, every community-owned table carries `community_id`. That prevents a painful database redesign as new teams join.

                        ## Non-Recursive Helper Functions
                        Calling `community_members` inside a policy on itself can trigger recursion. Use narrowly scoped `SECURITY DEFINER` helpers with an empty `search_path`.

                        ```sql
                        create or replace function private.has_community_role(
                            target_community uuid,
                            allowed_roles public.community_role[]
                        ) returns boolean language sql stable security definer
                        set search_path = '' as $$
                            select exists (
                                select 1 from public.community_members m
                                where m.community_id = target_community
                                  and m.user_id = (select auth.uid())
                                  and m.is_active = true
                                  and m.role = any(allowed_roles)
                            );
                        $$;
                        ```

                        > Never rely on client UI hiding alone. Every exposed table must enforce explicit USING and WITH CHECK rules.
                    """.trimIndent(),
                    status = "PUBLISHED",
                    versionNumber = 3,
                    versionHistorySerialized = "3|Elia Mwenda (WILLYKEZ)|Added empty search_path hardening note|${now - 4 * hour}|## Non-Recursive Helper Functions\nUse narrowly scoped SECURITY DEFINER helpers with an empty search_path.@@2|Ezekiel Enock (DIZAKI)|Added composite foreign key guidance|${now - 2 * day}|## Composite Foreign Keys\nAlways validate that a message's channel belongs to the same community_id.@@1|Elia Mwenda (WILLYKEZ)|Initial architecture draft|${now - 5 * day}|## Initial Draft\nBaseline RLS policy matrix for owner, member, and non-member checks.",
                    updatedAt = now - 4 * hour
                ),
                ArticleEntity(
                    id = "art-2",
                    communityId = COMMUNITY_PRIMARY_ID,
                    authorName = "Zawadi Martine (ZAWADI)",
                    title = "Offline-First Sync Strategy in Room",
                    slug = "offline-first-room-sync",
                    summary = "Resource-specific conflict resolution: append-only messages, set-based reactions, and optimistic article versions.",
                    category = "Android",
                    tags = "room,offline,sync",
                    bodyMarkdown = """
                        ## One Algorithm Does Not Fit All
                        NexusLab stores UI state locally in Room and queues mutations in `pending_operations` before confirming against the backend.

                        ```kotlin
                        @Insert(onConflict = OnConflictStrategy.REPLACE)
                        suspend fun upsertMessage(item: MessageEntity)
                        ```

                        > Keep attachments in a state machine: LOCAL_PENDING -> UPLOADING -> SERVER_VALIDATING -> AVAILABLE.
                    """.trimIndent(),
                    status = "PUBLISHED",
                    versionNumber = 2,
                    versionHistorySerialized = "2|Zawadi Martine (ZAWADI)|Added attachment state machine callout|${now - day}|## Attachment State Machine\nPreserve local drafts whenever uploads fail.@@1|Zawadi Martine (ZAWADI)|Initial Room conflict matrix|${now - 4 * day}|## Conflict Policies\nAppend-only messages and monotonic read receipts.",
                    updatedAt = now - day
                ),
                ArticleEntity(
                    id = "art-3",
                    communityId = COMMUNITY_PRIMARY_ID,
                    authorName = "Gerald Karisha (GALAXY)",
                    title = "Short-Lived LiveKit Stage Token Flow",
                    slug = "livekit-stage-tokens",
                    summary = "Issuing authorized WebRTC room grants from an Edge Function without storing provider secrets on Android.",
                    category = "Media",
                    tags = "livekit,webrtc,auth",
                    bodyMarkdown = """
                        ## Zero Client Secrets
                        The Android client requests session access via `POST /functions/v1/create-live-token`. After checking community membership and stage role, the backend signs a short-lived token.

                        ```kotlin
                        data class StageGrants(
                            val publishAudio: Boolean,
                            val publishVideo: Boolean,
                            val publishData: Boolean
                        )
                        ```

                        > Never persist LiveKit access tokens in PostgreSQL tables or diagnostic crash logs.
                    """.trimIndent(),
                    status = "PUBLISHED",
                    versionNumber = 1,
                    versionHistorySerialized = "1|Gerald Karisha (GALAXY)|Published initial LiveKit token flow|${now - 3 * day}|## Zero Client Secrets\nAlways mint LiveKit tokens server-side after validating JWT and role.",
                    updatedAt = now - 3 * day
                )
            )
        )

        dao.insertExperiments(
            listOf(
                ExperimentEntity(
                    id = "exp-1",
                    communityId = COMMUNITY_PRIMARY_ID,
                    creatorName = "Elia Mwenda (WILLYKEZ)",
                    title = "Cursor Pagination Watermark",
                    description = "Stable (created_at, id) keyset pagination to avoid skipping records with identical timestamps.",
                    language = "SQL",
                    fileName = "cursor_page.sql",
                    codeContent = """
                        select id, channel_id, content, created_at
                        from public.messages
                        where channel_id = :channel_id
                          and (created_at, id) < (:before_ts, :cursor_id)
                        order by created_at desc, id desc
                        limit 30;
                    """.trimIndent(),
                    runStatus = "VERIFIED",
                    notes = "Paired with partial index idx_messages_channel(channel_id, created_at desc).",
                    updatedAt = now - 6 * hour
                ),
                ExperimentEntity(
                    id = "exp-2",
                    communityId = COMMUNITY_PRIMARY_ID,
                    creatorName = "Gerald Karisha (GALAXY)",
                    title = "Idempotent Message Envelope",
                    description = "Generates deterministic UUID client_message_id before writing to Room pending queue.",
                    language = "Kotlin",
                    fileName = "MessageQueue.kt",
                    codeContent = """
                        suspend fun enqueueMessage(channelId: String, body: String) {
                            val clientId = UUID.randomUUID().toString()
                            val local = MessageEntity(
                                id = clientId,
                                clientMessageId = clientId,
                                channelId = channelId,
                                content = body.trim(),
                                syncState = "PENDING"
                            )
                            dao.upsertMessage(local)
                        }
                    """.trimIndent(),
                    runStatus = "SANDBOX",
                    notes = "Awaiting isolated runner before automated execution.",
                    updatedAt = now - 18 * hour
                ),
                ExperimentEntity(
                    id = "exp-3",
                    communityId = COMMUNITY_PRIMARY_ID,
                    creatorName = "Ezekiel Enock (DIZAKI)",
                    title = "Invitation Hash Verification",
                    description = "Validates cryptographically random invite codes by comparing SHA-256 hashes only.",
                    language = "TypeScript",
                    fileName = "accept_invitation.ts",
                    codeContent = """
                        export async function hashInviteToken(raw: string): Promise<string> {
                          const data = new TextEncoder().encode(raw.trim().toUpperCase());
                          const digest = await crypto.subtle.digest("SHA-256", data);
                          return Array.from(new Uint8Array(digest))
                            .map((b) => b.toString(16).padStart(2, "0"))
                            .join("");
                        }
                    """.trimIndent(),
                    runStatus = "VERIFIED",
                    notes = "Plaintext tokens are never persisted in public.invitations.",
                    updatedAt = now - 2 * day
                )
            )
        )

        dao.insertProjects(
            listOf(
                ProjectEntity(
                    id = "proj-1",
                    communityId = COMMUNITY_PRIMARY_ID,
                    name = "nexuslab-android",
                    description = "Core Kotlin & Compose workspace built by our 5 founding developers with offline Room sync, threads, CameraX video/voice calls, and RBAC.",
                    status = "ACTIVE",
                    repositoryUrl = "github.com/dizmacy-developers/nexuslab-android",
                    milestoneTitle = "M2 · Connect, Calls & Explorer",
                    contributorCount = 5,
                    defaultBranch = "main",
                    primaryLanguage = "Kotlin",
                    starsCount = 18,
                    watchersCount = 5,
                    isStarred = true,
                    license = "Apache-2.0",
                    readmeMarkdown = "# nexuslab-android\n\nPrivate engineering workspace featuring offline-first Room persistence, threaded Connect discussions, real CameraX video meetings & 1:1 calls, Thoughts feed, and GitHub-style project tracking.\n\n## Stack\n- Kotlin · Jetpack Compose · Material 3\n- Room SQLite v3 + Coroutines & Flow\n- CameraX + runtime media permissions\n- GitHub Actions CI & R8 release shrinking",
                    updatedAt = now - 35 * 60_000L
                ),
                ProjectEntity(
                    id = "proj-2",
                    communityId = COMMUNITY_PRIMARY_ID,
                    name = "supabase-backend",
                    description = "13 timestamped SQL migrations, non-recursive RLS helpers, Edge Functions, and pgTAP cross-tenant CI assertions.",
                    status = "PLANNING",
                    repositoryUrl = "github.com/dizmacy-developers/supabase-backend",
                    milestoneTitle = "M1 · Identity & RLS",
                    contributorCount = 3,
                    defaultBranch = "main",
                    primaryLanguage = "SQL",
                    starsCount = 12,
                    watchersCount = 4,
                    isStarred = false,
                    license = "MIT",
                    readmeMarkdown = "# supabase-backend\n\nMulti-tenant PostgreSQL migrations, strict Row Level Security policies, and short-lived LiveKit token Edge Functions.\n\n## Rules\n- `community_id` scoped on every tenant table\n- Empty `search_path` on `SECURITY DEFINER` helpers\n- SHA-256 hashed invite codes only",
                    updatedAt = now - 12 * hour
                )
            )
        )

        dao.insertTasks(
            listOf(
                ProjectTaskEntity("task-1", "proj-1", "Implement NexusCodeBlock with copy button", "Zawadi Martine (ZAWADI)", "DONE", 1, "Add syntax highlighting for Kotlin, SQL, and TypeScript with one-tap clipboard copy.", "ui,compose", now - 2 * day, now - day),
                ProjectTaskEntity("task-2", "proj-1", "Wire real portraits for all 5 members", "Elia Mwenda (WILLYKEZ)", "DONE", 1, "Bundle cropped portraits in res/drawable and resolve by member handle or full name.", "design,branding", now - day, now - 16 * hour),
                ProjectTaskEntity("task-3", "proj-1", "Integrate real CameraX preview & lens flip", "Gerald Karisha (GALAXY)", "IN_PROGRESS", 1, "Bind CameraX PreviewView in VideoMeetingRoomScreen and 1:1 DirectCallScreen with graceful permission fallback.", "media,camera", now - 12 * hour, now - 40 * 60_000L),
                ProjectTaskEntity("task-4", "proj-1", "Document Sprint 0 QA checklist", "Pili Machibula (MCHIBULA)", "REVIEW", 2, "Verify Light/Dark mode contrast, back navigation, and live session conflict handling.", "docs,qa", now - 8 * hour, now - 2 * hour),
                ProjectTaskEntity("task-5", "proj-1", "Add GitHub-style repo explorer & Designs tab", "Zawadi Martine (ZAWADI)", "IN_PROGRESS", 2, "Add Code file tree, Issues filters, Designs frame gallery, and Commit diff log.", "feature,ux", now - 6 * hour, now - hour),
                ProjectTaskEntity("task-6", "proj-2", "Move channel_pins after messages table", "Ezekiel Enock (DIZAKI)", "DONE", 1, "Fixes foreign key creation order in clean migration runs.", "sql,bug", now - 3 * day, now - 2 * day),
                ProjectTaskEntity("task-7", "proj-2", "Write cross-tenant RLS pgTAP suite", "Ezekiel Enock (DIZAKI)", "TODO", 1, "Cover owner, member, and non-member SELECT/INSERT/UPDATE/DELETE assertions.", "security,ci", now - 6 * hour, now - 6 * hour)
            )
        )

        dao.insertEvents(
            listOf(
                EventEntity(
                    id = "ev-1",
                    communityId = COMMUNITY_PRIMARY_ID,
                    title = "PostgreSQL RLS Security Workshop",
                    description = "Hands-on session auditing USING and WITH CHECK policies across private channels.",
                    hostName = "Ezekiel Enock (DIZAKI)",
                    startsAt = now + 4 * hour,
                    durationMinutes = 60,
                    isRegistered = true,
                    registeredCount = 5,
                    linkedSessionId = "live-1"
                ),
                EventEntity(
                    id = "ev-2",
                    communityId = COMMUNITY_PRIMARY_ID,
                    title = "Adaptive Compose UI Clinic",
                    description = "Reviewing our cosmic glass UI and tablet split-pane layouts.",
                    hostName = "Zawadi Martine (ZAWADI)",
                    startsAt = now + 2 * day,
                    durationMinutes = 45,
                    isRegistered = true,
                    registeredCount = 5,
                    linkedSessionId = "live-3"
                ),
                EventEntity(
                    id = "ev-3",
                    communityId = COMMUNITY_PRIMARY_ID,
                    title = "Release v0.2 Gate Review",
                    description = "Reviewing invitation expiry tests, Room migration safety, and CI checks.",
                    hostName = "Elia Mwenda (WILLYKEZ)",
                    startsAt = now + 4 * day,
                    durationMinutes = 60,
                    isRegistered = true,
                    registeredCount = 5,
                    linkedSessionId = null
                )
            )
        )

        dao.insertNotifications(
            listOf(
                NotificationEntity("notif-1", COMMUNITY_PRIMARY_ID, "Live Stage Active", "You are hosting 'PostgreSQL RLS Deep Dive' with MCHIBULA & ZAWADI.", "LIVE", "LIVE", "live-1", false, now - 20 * 60_000L),
                NotificationEntity("notif-2", COMMUNITY_PRIMARY_ID, "Direct Message from DIZAKI", "Can you review migration 010 before our Friday stage talk?", "MESSAGE", "CHANNEL", "dm-dizaki", false, now - 25 * 60_000L),
                NotificationEntity("notif-3", COMMUNITY_PRIMARY_ID, "New Commit · nexuslab-android", "GALAXY pushed R8 minifying & resource shrinking (4.6 MB APK).", "PROJECT", "PROJECT", "proj-1", false, now - 40 * 60_000L),
                NotificationEntity("notif-4", COMMUNITY_PRIMARY_ID, "New Insight by ZAWADI", "Shared notes on semantic NexusColors tokens for Light & Dark modes.", "THOUGHT", "THOUGHT", "th-2", false, now - 3 * hour),
                NotificationEntity("notif-5", COMMUNITY_PRIMARY_ID, "Workshop Reminder", "PostgreSQL RLS Security Workshop starts in 4 hours.", "EVENT", "EVENT", "ev-1", true, now - 5 * hour),
                NotificationEntity("notif-6", COMMUNITY_PRIMARY_ID, "Idea Approved", "'Transactional Outbox for Realtime Events' reached 5 upvotes.", "IDEA", "IDEA", "idea-1", true, now - 6 * hour)
            )
        )

        dao.insertAuditLogs(
            listOf(
                AuditLogEntity("aud-1", COMMUNITY_PRIMARY_ID, "Elia Mwenda (WILLYKEZ)", "WORKSPACE_SEEDED", "members", "Initialized 5 real founding members (WILLYKEZ, DIZAKI, MCHIBULA, GALAXY, ZAWADI).", now - 5 * hour),
                AuditLogEntity("aud-2", COMMUNITY_PRIMARY_ID, "Elia Mwenda (WILLYKEZ)", "INVITATION_CREATED", "invitations", "Issued open member invite (hint NEXUS-2026).", now - 4 * hour),
                AuditLogEntity("aud-3", COMMUNITY_PRIMARY_ID, "Ezekiel Enock (DIZAKI)", "CHANNEL_CREATED", "channels", "Created private security channel #rls-audit.", now - 2 * day)
            )
        )

        dao.upsertPendingOperation(
            PendingOperationEntity(
                id = "op-seed-1",
                communityId = COMMUNITY_PRIMARY_ID,
                operationType = "SYNC_CHECK",
                entityId = COMMUNITY_PRIMARY_ID,
                summary = "Local workspace ready (5 members, 2 repos, 5 insights)",
                status = "QUEUED",
                createdAt = now - 10 * 60_000L
            )
        )

        NexusRichSeedData.seedExtended(dao, COMMUNITY_PRIMARY_ID, now, hour, day)
    }
}
