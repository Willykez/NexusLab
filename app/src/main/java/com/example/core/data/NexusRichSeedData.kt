package com.example.core.data

import com.example.core.database.NexusDao
import com.example.core.database.ProjectCommitEntity
import com.example.core.database.ProjectDesignEntity
import com.example.core.database.ProjectFileEntity
import com.example.core.database.ThoughtEntity
import com.example.core.database.ThoughtReplyEntity

internal object NexusRichSeedData {

    suspend fun seedExtended(dao: NexusDao, communityId: String, now: Long, hour: Long, day: Long) {
        // GitHub-style repository files for proj-1 (NexusLab Android)
        dao.insertProjectFiles(
            listOf(
                // Directories
                ProjectFileEntity("pf-1-d1", "proj-1", "app/src", "src", true, "", "", "4 modules", "feat(explore): modularize Explore Hub tabs", now - 2 * hour),
                ProjectFileEntity("pf-1-d2", "proj-1", "app/src/core", "core", true, "", "", "data · db · ui", "feat(db): bump Room schema to v3", now - 3 * hour),
                ProjectFileEntity("pf-1-d3", "proj-1", "app/src/feature", "feature", true, "", "", "5 features", "feat(live): add real CameraX preview", now - 1 * hour),
                ProjectFileEntity("pf-1-d4", "proj-1", ".github/workflows", "workflows", true, "", "", "2 files", "ci: add release workflow with optional signing", now - 5 * hour),

                // Root files
                ProjectFileEntity(
                    id = "pf-1-readme",
                    projectId = "proj-1",
                    path = "README.md",
                    name = "README.md",
                    isDirectory = false,
                    language = "Markdown",
                    sizeLabel = "2.4 KB",
                    lastCommitMsg = "docs: update architecture overview",
                    updatedAt = now - 2 * hour,
                    content = """
                        # NexusLab Android

                        Private engineering workspace built in Kotlin & Jetpack Compose by the 5 founding builders (`WILLYKEZ`, `DIZAKI`, `MCHIBULA`, `GALAXY`, `ZAWADI`).

                        ## Highlights
                        - Offline-first Room persistence with clean Repository boundaries
                        - Threaded Connect discussions, Markdown & syntax-highlighted code
                        - Live audio stages & HD video meetings with real CameraX self-view
                        - 1:1 Voice & Video calls with call history logging
                        - GitHub-style project explorer with Files, Issues, Designs & Commits

                        > Built for both Light & Dark system themes with zero hardcoded colors.
                    """.trimIndent()
                ),
                ProjectFileEntity(
                    id = "pf-1-ci",
                    projectId = "proj-1",
                    path = ".github/workflows/release.yml",
                    name = "release.yml",
                    isDirectory = false,
                    language = "YAML",
                    sizeLabel = "4.1 KB",
                    lastCommitMsg = "ci: skip signing if GitHub secrets absent",
                    updatedAt = now - 5 * hour,
                    content = """
                        name: Release
                        on:
                          push:
                          workflow_dispatch:

                        jobs:
                          release:
                            runs-on: ubuntu-latest
                            steps:
                              - uses: actions/checkout@v4
                              - uses: actions/setup-java@v4
                                with:
                                  distribution: temurin
                                  java-version: '21'
                              - run: ./gradlew :app:assembleRelease --stacktrace
                    """.trimIndent()
                ),
                ProjectFileEntity(
                    id = "pf-1-gradle",
                    projectId = "proj-1",
                    path = "app/build.gradle.kts",
                    name = "build.gradle.kts",
                    isDirectory = false,
                    language = "Kotlin",
                    sizeLabel = "5.3 KB",
                    lastCommitMsg = "build: enable R8 minify & resource shrinking",
                    updatedAt = now - 6 * hour,
                    content = """
                        buildTypes {
                            release {
                                isCrunchPngs = true
                                isMinifyEnabled = true
                                isShrinkResources = true
                                proguardFiles(
                                    getDefaultProguardFile("proguard-android-optimize.txt"),
                                    "proguard-rules.pro"
                                )
                            }
                        }
                    """.trimIndent()
                ),
                ProjectFileEntity(
                    id = "pf-1-repo",
                    projectId = "proj-1",
                    path = "app/src/core/NexusRepository.kt",
                    name = "NexusRepository.kt",
                    isDirectory = false,
                    language = "Kotlin",
                    sizeLabel = "14.2 KB",
                    lastCommitMsg = "fix(live): prevent member joining two live rooms",
                    updatedAt = now - 45 * 60_000L,
                    content = """
                        suspend fun startOrValidateLiveSession(
                            communityId: String,
                            host: MemberEntity,
                            title: String,
                            type: String
                        ): NexusResult<LiveSessionEntity> {
                            val active = dao.getActiveLiveSessions(communityId)
                            val busy = active.firstOrNull { session ->
                                host.id in session.participantIdsCsv.split(",")
                            }
                            if (busy != null) {
                                return NexusResult.Failure(
                                    NexusError.Conflict
                                )
                            }
                            return createLiveSession(communityId, host, title, "", type, true)
                        }
                    """.trimIndent()
                ),
                ProjectFileEntity(
                    id = "pf-1-cam",
                    projectId = "proj-1",
                    path = "app/src/feature/CameraPreviewBox.kt",
                    name = "CameraPreviewBox.kt",
                    isDirectory = false,
                    language = "Kotlin",
                    sizeLabel = "3.8 KB",
                    lastCommitMsg = "feat(media): bind CameraX PreviewView to lifecycle",
                    updatedAt = now - 30 * 60_000L,
                    content = """
                        val selector = if (useFrontCamera) {
                            CameraSelector.DEFAULT_FRONT_CAMERA
                        } else {
                            CameraSelector.DEFAULT_BACK_CAMERA
                        }
                        val preview = Preview.Builder().build().also {
                            it.surfaceProvider = previewView.surfaceProvider
                        }
                        cameraProvider.unbindAll()
                        cameraProvider.bindToLifecycle(lifecycleOwner, selector, preview)
                    """.trimIndent()
                ),
                ProjectFileEntity(
                    id = "pf-1-theme",
                    projectId = "proj-1",
                    path = "app/src/core/Theme.kt",
                    name = "Theme.kt",
                    isDirectory = false,
                    language = "Kotlin",
                    sizeLabel = "4.6 KB",
                    lastCommitMsg = "feat(theme): follow system light/dark mode by default",
                    updatedAt = now - 9 * hour,
                    content = """
                        @Immutable
                        data class NexusColors(
                            val isDark: Boolean,
                            val glassSurface: Color,
                            val glassBorder: Color,
                            val textPrimary: Color,
                            val textSecondary: Color,
                            val accentViolet: Color,
                            val accentCyan: Color
                        )
                    """.trimIndent()
                ),

                // Files for proj-2 (Supabase Migration Suite)
                ProjectFileEntity("pf-2-d1", "proj-2", "supabase/migrations", "migrations", true, "", "", "13 SQL files", "fix(rls): order channel_pins after messages", now - day),
                ProjectFileEntity("pf-2-d2", "proj-2", "supabase/functions", "functions", true, "", "", "3 Edge funcs", "feat(live): add create-live-token edge fn", now - 2 * day),
                ProjectFileEntity(
                    id = "pf-2-readme",
                    projectId = "proj-2",
                    path = "README.md",
                    name = "README.md",
                    isDirectory = false,
                    language = "Markdown",
                    sizeLabel = "1.8 KB",
                    lastCommitMsg = "docs: add pgTAP verification guide",
                    updatedAt = now - day,
                    content = """
                        # Supabase Backend & RLS Suite

                        Multi-tenant PostgreSQL schema protecting every NexusLab community with strict Row Level Security and non-recursive helper functions.

                        ## Core Rules
                        - Every tenant table carries `community_id`
                        - Composite foreign keys guarantee cross-tenant integrity
                        - `SECURITY DEFINER` helpers declare `set search_path = ''`
                        - Plaintext invitation tokens are never stored
                    """.trimIndent()
                ),
                ProjectFileEntity(
                    id = "pf-2-rls",
                    projectId = "proj-2",
                    path = "supabase/migrations/20261218001000_rls_policies.sql",
                    name = "20261218001000_rls_policies.sql",
                    isDirectory = false,
                    language = "SQL",
                    sizeLabel = "6.2 KB",
                    lastCommitMsg = "feat(rls): add private.is_community_member helper",
                    updatedAt = now - 16 * hour,
                    content = """
                        create or replace function private.is_community_member(
                            target_community uuid
                        ) returns boolean language sql stable security definer
                        set search_path = '' as $$
                            select exists (
                                select 1 from public.community_members m
                                where m.community_id = target_community
                                  and m.user_id = (select auth.uid())
                                  and m.is_active = true
                            );
                        $$;

                        alter table public.messages enable row level security;
                        create policy "members_read_messages" on public.messages
                            for select using (private.is_community_member(community_id));
                    """.trimIndent()
                ),
                ProjectFileEntity(
                    id = "pf-2-fn",
                    projectId = "proj-2",
                    path = "supabase/functions/create-live-token.ts",
                    name = "create-live-token.ts",
                    isDirectory = false,
                    language = "TypeScript",
                    sizeLabel = "2.9 KB",
                    lastCommitMsg = "feat(live): mint short-lived WebRTC room tokens",
                    updatedAt = now - 2 * day,
                    content = """
                        export async function mintLiveToken(userId: string, roomId: string) {
                          const ttlSeconds = 900;
                          return {
                            room: roomId,
                            identity: userId,
                            expiresIn: ttlSeconds,
                            grants: { roomJoin: true, canPublish: true }
                          };
                        }
                    """.trimIndent()
                )
            )
        )

        // Commit history
        dao.insertProjectCommits(
            listOf(
                ProjectCommitEntity("cm-1", "proj-1", "a8f31c2", "Elia Mwenda (WILLYKEZ)", "feat(live): add real CameraX preview & front/back flip", "main", 214, 38, now - 35 * 60_000L),
                ProjectCommitEntity("cm-2", "proj-1", "91d4e70", "Zawadi Martine (ZAWADI)", "feat(design): add adaptive light & dark cosmic tokens", "main", 189, 64, now - 3 * hour),
                ProjectCommitEntity("cm-3", "proj-1", "7c2b0a9", "Gerald Karisha (GALAXY)", "ci: optimize release APK with R8 minify & shrink", "main", 118, 12, now - 6 * hour),
                ProjectCommitEntity("cm-4", "proj-1", "5e901df", "Pili Machibula (MCHIBULA)", "fix(live): enforce single active live room per member", "main", 92, 24, now - 10 * hour),
                ProjectCommitEntity("cm-5", "proj-1", "3a114bc", "Ezekiel Enock (DIZAKI)", "feat(explore): add Thoughts feed & GitHub repo views", "main", 342, 41, now - day),
                ProjectCommitEntity("cm-6", "proj-2", "f04b912", "Ezekiel Enock (DIZAKI)", "fix(rls): order channel_pins migration after messages", "main", 54, 19, now - 12 * hour),
                ProjectCommitEntity("cm-7", "proj-2", "c81e5aa", "Elia Mwenda (WILLYKEZ)", "feat(auth): verify invite codes strictly via SHA-256", "main", 128, 7, now - 2 * day),
                ProjectCommitEntity("cm-8", "proj-2", "b20f34e", "Pili Machibula (MCHIBULA)", "test(rls): add cross-tenant INSERT rejection assertions", "main", 163, 4, now - 3 * day)
            )
        )

        // Project Designs gallery
        dao.insertProjectDesigns(
            listOf(
                ProjectDesignEntity(
                    id = "des-1",
                    projectId = "proj-1",
                    title = "Hexagon Speaker Spotlight",
                    category = "Screen",
                    screenName = "LiveStageRoomScreen",
                    status = "Approved",
                    authorName = "Zawadi Martine (ZAWADI)",
                    specSummary = "Pulsing radial bloom behind active speaker with live waveform, non-overlapping participant grid, and floating control dock.",
                    accentHex = 0xFF8B5CF6,
                    likes = 5,
                    isLiked = true,
                    updatedAt = now - 2 * hour
                ),
                ProjectDesignEntity(
                    id = "des-2",
                    projectId = "proj-1",
                    title = "Adaptive Glass Surface Tokens",
                    category = "Tokens",
                    screenName = "NexusTheme",
                    status = "Approved",
                    authorName = "Zawadi Martine (ZAWADI)",
                    specSummary = "Dual-mode semantic palette: sky-lavender diffused cards in Light Mode, deep cosmic obsidian glass in Dark Mode.",
                    accentHex = 0xFF38BDF8,
                    likes = 5,
                    isLiked = true,
                    updatedAt = now - 5 * hour
                ),
                ProjectDesignEntity(
                    id = "des-3",
                    projectId = "proj-1",
                    title = "1:1 Video & Voice Call HUD",
                    category = "Flow",
                    screenName = "DirectCallScreen",
                    status = "In Review",
                    authorName = "Elia Mwenda (WILLYKEZ)",
                    specSummary = "Full-bleed CameraX preview, draggable-style PiP card, live call timer, audio-to-video upgrade button, and DM call log entry.",
                    accentHex = 0xFF34D399,
                    likes = 4,
                    isLiked = false,
                    updatedAt = now - 8 * hour
                ),
                ProjectDesignEntity(
                    id = "des-4",
                    projectId = "proj-1",
                    title = "Repo Explorer Navigation Sheet",
                    category = "Component",
                    screenName = "ProjectDetailScreen",
                    status = "Draft",
                    authorName = "Gerald Karisha (GALAXY)",
                    specSummary = "5-tab repo layout (Code, Issues, Designs, Commits, About) with path breadcrumbs and inline syntax-highlighted file viewer.",
                    accentHex = 0xFFEC4899,
                    likes = 3,
                    isLiked = false,
                    updatedAt = now - day
                ),
                ProjectDesignEntity(
                    id = "des-5",
                    projectId = "proj-2",
                    title = "Tenant Isolation Policy Matrix",
                    category = "Architecture",
                    screenName = "rls_policies.sql",
                    status = "Approved",
                    authorName = "Ezekiel Enock (DIZAKI)",
                    specSummary = "Visual matrix mapping Owner, Admin, Moderator, Member, and Non-Member permissions across every public table.",
                    accentHex = 0xFFF59E0B,
                    likes = 4,
                    isLiked = true,
                    updatedAt = now - day
                )
            )
        )

        // Thoughts & Insights Feed
        dao.insertThoughts(
            listOf(
                ThoughtEntity(
                    id = "th-1",
                    communityId = communityId,
                    authorId = "mem-willykez",
                    authorName = "Elia Mwenda",
                    authorHandle = "WILLYKEZ",
                    category = "Architecture",
                    body = "Enforcing one active live session per member at the repository layer prevents impossible states before UI even renders. Good domain invariants beat defensive UI flags every time.",
                    likesCount = 5,
                    isLiked = true,
                    isBookmarked = true,
                    replyCount = 2,
                    createdAt = now - 55 * 60_000L
                ),
                ThoughtEntity(
                    id = "th-2",
                    communityId = communityId,
                    authorId = "mem-zawadi",
                    authorName = "Zawadi Martine",
                    authorHandle = "ZAWADI",
                    category = "Design",
                    body = "Switching from hardcoded dark hex colors to semantic NexusColors tokens cut contrast bugs to zero when toggling between Light and Dark system settings.",
                    likesCount = 5,
                    isLiked = true,
                    isBookmarked = false,
                    replyCount = 1,
                    createdAt = now - 3 * hour
                ),
                ThoughtEntity(
                    id = "th-3",
                    communityId = communityId,
                    authorId = "mem-dizaki",
                    authorName = "Ezekiel Enock",
                    authorHandle = "DIZAKI",
                    category = "Lesson",
                    body = "Always test cross-tenant INSERT rejections in pgTAP — not just SELECTs. A permissive WITH CHECK clause can quietly let a user write into another workspace.",
                    likesCount = 4,
                    isLiked = false,
                    isBookmarked = true,
                    replyCount = 1,
                    createdAt = now - 7 * hour
                ),
                ThoughtEntity(
                    id = "th-4",
                    communityId = communityId,
                    authorId = "mem-galaxy",
                    authorName = "Gerald Karisha",
                    authorHandle = "GALAXY",
                    category = "Shipping",
                    body = "R8 full mode + resource shrinking + PNG crunching dropped our NexusLab release APK down to 4.6 MB — and our GitHub release workflow builds cleanly even before signing secrets are added.",
                    likesCount = 5,
                    isLiked = false,
                    isBookmarked = false,
                    replyCount = 0,
                    createdAt = now - 14 * hour
                ),
                ThoughtEntity(
                    id = "th-5",
                    communityId = communityId,
                    authorId = "mem-mchibula",
                    authorName = "Pili Machibula",
                    authorHandle = "MCHIBULA",
                    category = "Insight",
                    body = "Documenting decisions right inside project commits and design specs keeps our 5-person team aligned way faster than burying conclusions inside long chat histories.",
                    likesCount = 4,
                    isLiked = true,
                    isBookmarked = false,
                    replyCount = 0,
                    createdAt = now - day
                )
            )
        )

        dao.insertThoughtReplies(
            listOf(
                ThoughtReplyEntity("tr-1", "th-1", "Ezekiel Enock", "DIZAKI", "100% — same rule applies to Postgres unique partial indexes.", now - 40 * 60_000L),
                ThoughtReplyEntity("tr-2", "th-1", "Pili Machibula", "MCHIBULA", "Added a clean conflict prompt when switching live rooms too.", now - 28 * 60_000L),
                ThoughtReplyEntity("tr-3", "th-2", "Elia Mwenda", "WILLYKEZ", "Day mode looks super crisp on bright outdoor screens.", now - 2 * hour),
                ThoughtReplyEntity("tr-4", "th-3", "Gerald Karisha", "GALAXY", "Adding that straight into our CI checklist!", now - 5 * hour)
            )
        )
    }
}
