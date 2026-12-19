package com.example.feature.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.FolderCopy
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.data.NexusRepository
import com.example.core.database.CommunityEntity
import com.example.core.database.EventEntity
import com.example.core.database.LiveSessionEntity
import com.example.core.database.MemberEntity
import com.example.core.database.MessageEntity
import com.example.core.database.NotificationEntity
import com.example.core.database.ThoughtEntity
import com.example.core.designsystem.CosmicCoral
import com.example.core.designsystem.CosmicCyan
import com.example.core.designsystem.CosmicGlassBorder
import com.example.core.designsystem.CosmicGlassSurface
import com.example.core.designsystem.CosmicMint
import com.example.core.designsystem.CosmicPink
import com.example.core.designsystem.CosmicViolet
import com.example.core.designsystem.NexusAvatarStack
import com.example.core.designsystem.NexusBadge
import com.example.core.designsystem.NexusGlassActionTile
import com.example.core.designsystem.NexusGlassCard
import com.example.core.designsystem.NexusGradientAvatar
import com.example.core.designsystem.NexusGradientPillButton
import com.example.core.designsystem.NexusLivePulseBadge
import com.example.core.designsystem.NexusLocalStatusPill
import com.example.core.designsystem.NexusSectionHeader
import com.example.core.designsystem.formatRelativeTime
import com.example.core.designsystem.formatScheduleTime
import com.example.ui.theme.NexusTheme

@Composable
fun HomeScreen(
    community: CommunityEntity?,
    memberCount: Int,
    members: List<MemberEntity> = emptyList(),
    memberNames: List<String> = emptyList(),
    channelCount: Int,
    ideaCount: Int,
    projectCount: Int,
    pendingOpsCount: Int,
    unreadNotifications: List<NotificationEntity>,
    liveSessions: List<LiveSessionEntity>,
    upcomingEvents: List<EventEntity>,
    recentMessages: List<MessageEntity>,
    latestThought: ThoughtEntity? = null,
    onOpenLiveSession: (String) -> Unit,
    onStartQuickVideo: (String) -> Unit = {},
    onOpenChannel: (String) -> Unit,
    onNavigateToConnect: () -> Unit,
    onNavigateToExplore: () -> Unit,
    onNavigateToThoughts: () -> Unit = onNavigateToExplore,
    onNavigateToProjects: () -> Unit = onNavigateToExplore,
    onNavigateToLive: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onSyncNow: () -> Unit,
    onOpenNotifications: () -> Unit
) {
    val activeLive = liveSessions.firstOrNull { it.status == "LIVE" }
    val nc = NexusTheme.colors

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top header bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Brush.linearGradient(listOf(CosmicViolet, CosmicCyan))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "N",
                            style = MaterialTheme.typography.titleMedium.copy(color = Color.White, fontWeight = FontWeight.Bold)
                        )
                    }
                    Column {
                        Text(
                            text = community?.name ?: "NexusLab",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = CosmicMint, modifier = Modifier.size(11.dp))
                            Text(
                                text = "Private workspace · ${community?.slug ?: "nexuslab"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = onSyncNow,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(nc.subtleFill)
                            .border(1.dp, nc.subtleBorder, CircleShape)
                            .testTag("home_sync_button")
                    ) {
                        Icon(Icons.Rounded.Sync, contentDescription = stringResource(R.string.cd_sync_workspace), tint = MaterialTheme.colorScheme.onSurface)
                    }
                    Box {
                        IconButton(
                            onClick = onOpenNotifications,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(nc.subtleFill)
                                .border(1.dp, nc.subtleBorder, CircleShape)
                                .testTag("home_notifications_button")
                        ) {
                            Icon(Icons.Outlined.Notifications, contentDescription = stringResource(R.string.cd_notifications), tint = MaterialTheme.colorScheme.onSurface)
                        }
                        if (unreadNotifications.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 6.dp, end = 6.dp)
                                    .clip(CircleShape)
                                    .background(CosmicCoral)
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = unreadNotifications.size.coerceAtMost(9).toString(),
                                    style = MaterialTheme.typography.labelSmall.copy(color = Color.White, fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(174.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .border(1.dp, nc.glassBorder, RoundedCornerShape(22.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_nexus),
                    contentDescription = stringResource(R.string.cd_hero_banner),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color(0xEE0A081D), Color(0xBB161136), Color(0x443E1C78))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    NexusLocalStatusPill(pendingCount = pendingOpsCount, onClick = onNavigateToProfile)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Learn Together.\nBuild Together.",
                            style = MaterialTheme.typography.headlineMedium.copy(color = Color(0xFFF8FAFC), fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Think Beyond — modular engineering hub",
                            style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFB8C1E0))
                        )
                    }
                }
            }
        }

        // Quick Workspace Metrics
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatChip(Modifier.weight(1f), Icons.Rounded.Groups, "$memberCount", "Members", CosmicViolet, onNavigateToProfile)
                StatChip(Modifier.weight(1f), Icons.Outlined.Forum, "$channelCount", "Topics", CosmicCyan, onNavigateToConnect)
                StatChip(Modifier.weight(1f), Icons.Outlined.Lightbulb, "$ideaCount", "Ideas", Color(0xFFFBBF24), onNavigateToExplore)
                StatChip(Modifier.weight(1f), Icons.Rounded.FolderCopy, "$projectCount", "Projects", CosmicMint, onNavigateToExplore)
            }
        }

        // Active Live Stage Spotlight
        if (activeLive != null) {
            item {
                NexusSectionHeader(title = "Happening Live", actionLabel = "All rooms", onAction = onNavigateToLive)
                Spacer(Modifier.height(8.dp))
                NexusGlassCard(
                    onClick = { onOpenLiveSession(activeLive.id) },
                    borderColor = nc.accentCoral.copy(alpha = 0.55f),
                    containerColor = if (nc.isDark) Color(0xCC211442) else Color(0xFFFFFFFF),
                    modifier = Modifier.testTag("home_active_live_card")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            NexusLivePulseBadge()
                            NexusBadge(label = activeLive.type, color = nc.accentCyan, containerColor = nc.cyanMuted, icon = Icons.Rounded.GraphicEq)
                        }
                        Text("${activeLive.participantCount} listening", style = MaterialTheme.typography.labelSmall, color = nc.textSecondary)
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(activeLive.title, style = MaterialTheme.typography.titleMedium.copy(color = nc.textPrimary, fontWeight = FontWeight.Bold))
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = activeLive.description,
                        style = MaterialTheme.typography.bodySmall.copy(color = nc.textSecondary),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val assignedIds = NexusRepository.parseCsv(activeLive.participantIdsCsv).toSet()
                            val stackNames = if (assignedIds.isNotEmpty() && members.isNotEmpty()) {
                                members.filter { it.id in assignedIds }.map { it.username.ifBlank { it.fullName } }
                            } else {
                                listOf(activeLive.hostName)
                            }
                            NexusAvatarStack(names = stackNames, avatarSize = 26.dp, maxVisible = 3)
                            Text("Hosted by ${activeLive.hostName.substringBefore(" ")}", style = MaterialTheme.typography.bodySmall.copy(color = nc.textSecondary))
                        }
                        NexusGradientPillButton(
                            label = "Join",
                            icon = Icons.AutoMirrored.Rounded.ArrowForward,
                            colors = listOf(CosmicViolet, CosmicPink),
                            onClick = { onOpenLiveSession(activeLive.id) }
                        )
                    }
                }
            }
        }

        // Quick Action Glass Grid (2x2)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NexusGlassActionTile(
                        icon = Icons.Rounded.Videocam,
                        title = "Video Meeting",
                        subtitle = "HD grid + share",
                        gradient = listOf(CosmicCyan, CosmicViolet),
                        onClick = { onStartQuickVideo("Team Video Sync") },
                        modifier = Modifier.weight(1f).testTag("home_video_shortcut")
                    )
                    NexusGlassActionTile(
                        icon = Icons.Outlined.Forum,
                        title = "Chats & Topics",
                        subtitle = "Threads & code",
                        gradient = listOf(CosmicViolet, CosmicPink),
                        onClick = onNavigateToConnect,
                        modifier = Modifier.weight(1f).testTag("home_connect_shortcut")
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NexusGlassActionTile(
                        icon = Icons.Rounded.MenuBook,
                        title = "Knowledge",
                        subtitle = "Versioned docs",
                        gradient = listOf(CosmicMint, CosmicCyan),
                        onClick = onNavigateToExplore,
                        modifier = Modifier.weight(1f).testTag("home_knowledge_shortcut")
                    )
                    NexusGlassActionTile(
                        icon = Icons.Rounded.FolderCopy,
                        title = "Projects & Repos",
                        subtitle = "Code, issues & specs",
                        gradient = listOf(Color(0xFFF59E0B), CosmicPink),
                        onClick = onNavigateToProjects,
                        modifier = Modifier.weight(1f).testTag("home_projects_shortcut")
                    )
                }
            }
        }

        // Latest Team Thought / Insight
        if (latestThought != null) {
            item {
                NexusSectionHeader(title = "Latest Insight", actionLabel = "All thoughts", onAction = onNavigateToThoughts)
                Spacer(Modifier.height(6.dp))
                NexusGlassCard(
                    onClick = onNavigateToThoughts,
                    borderColor = nc.accentPink.copy(alpha = 0.4f),
                    contentPadding = 14.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            NexusGradientAvatar(name = latestThought.authorHandle.ifBlank { latestThought.authorName }, size = 32.dp, isOnline = true)
                            Column {
                                Text(latestThought.authorName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
                                Text("@${latestThought.authorHandle} · ${formatRelativeTime(latestThought.createdAt)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        NexusBadge(label = latestThought.category, color = nc.accentPink, containerColor = nc.pinkMuted)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = latestThought.body,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Recent Activity Feed
        item {
            NexusSectionHeader(title = "Recent Technical Activity", actionLabel = "Open Connect", onAction = onNavigateToConnect)
        }
        items(recentMessages.take(3), key = { "home-msg-${it.id}" }) { msg ->
            NexusGlassCard(onClick = { onOpenChannel(msg.channelId) }, contentPadding = 13.dp) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NexusGradientAvatar(name = msg.senderName, size = 38.dp, isOnline = true)
                    Column(modifier = Modifier.weight(1f)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(msg.senderName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
                            Text(formatRelativeTime(msg.createdAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(
                            text = msg.content.replace(Regex("```[\\s\\S]*?```"), "[code snippet]").replace("**", ""),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Upcoming Events
        if (upcomingEvents.isNotEmpty()) {
            item { NexusSectionHeader(title = "Upcoming Workshops", actionLabel = "Explore", onAction = onNavigateToExplore) }
            items(upcomingEvents.take(2), key = { "home-ev-${it.id}" }) { ev ->
                NexusGlassCard(onClick = onNavigateToExplore, contentPadding = 13.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(Brush.linearGradient(listOf(CosmicViolet.copy(alpha = 0.35f), CosmicCyan.copy(alpha = 0.25f)))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = CosmicCyan, modifier = Modifier.size(22.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ev.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${formatScheduleTime(ev.startsAt)} · ${ev.durationMinutes} min", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (ev.isRegistered) {
                            NexusBadge(label = "GOING", color = nc.accentMint, containerColor = nc.mintMuted)
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(92.dp)) }
    }
}

@Composable
private fun StatChip(
    modifier: Modifier,
    icon: ImageVector,
    value: String,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    val nc = NexusTheme.colors
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(nc.glassSurface)
            .border(1.dp, nc.glassBorder, shape)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onBackground)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
    }
}
