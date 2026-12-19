package com.example.feature.live

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.data.NexusRepository
import com.example.core.database.LiveSessionEntity
import com.example.core.database.MemberEntity
import com.example.core.designsystem.CosmicCoral
import com.example.core.designsystem.CosmicCyan
import com.example.core.designsystem.CosmicGlassBorder
import com.example.core.designsystem.CosmicPink
import com.example.core.designsystem.CosmicViolet
import com.example.core.designsystem.NexusAvatarStack
import com.example.core.designsystem.NexusBadge
import com.example.core.designsystem.NexusDividerText
import com.example.core.designsystem.NexusGlassActionTile
import com.example.core.designsystem.NexusGlassCard
import com.example.core.designsystem.NexusGradientAvatar
import com.example.core.designsystem.NexusLivePulseBadge
import com.example.core.designsystem.formatScheduleTime
import com.example.ui.theme.NexusAmber
import com.example.ui.theme.NexusAmberMuted
import com.example.ui.theme.NexusTheme

private enum class LiveFilter(val label: String) {
    ALL("All"),
    LIVE("Live Now"),
    VIDEO("Video"),
    AUDIO("Stage & Voice"),
    SCHEDULED("Scheduled")
}

@Composable
fun LiveLobbyScreen(
    sessions: List<LiveSessionEntity>,
    members: List<MemberEntity> = emptyList(),
    currentUserId: String = "",
    memberNames: List<String> = emptyList(),
    onOpenSession: (String) -> Unit,
    onCreateSession: (title: String, description: String, type: String, startNow: Boolean) -> Unit,
    onQuickStartVideo: (String) -> Unit = {},
    onQuickStartStage: (String) -> Unit = {}
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var filter by remember { mutableStateOf(LiveFilter.ALL) }

    val filtered = remember(sessions, filter) {
        sessions.filter { s ->
            when (filter) {
                LiveFilter.ALL -> true
                LiveFilter.LIVE -> s.status == "LIVE"
                LiveFilter.VIDEO -> s.type == "VIDEO"
                LiveFilter.AUDIO -> s.type == "VOICE" || s.type == "STAGE"
                LiveFilter.SCHEDULED -> s.status == "SCHEDULED"
            }
        }
    }
    val active = filtered.filter { it.status == "LIVE" }
    val scheduled = filtered.filter { it.status == "SCHEDULED" }
    val ended = filtered.filter { it.status == "ENDED" }

    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = CosmicViolet,
                contentColor = Color.White,
                modifier = Modifier.testTag("create_live_session_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Start live session")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Live", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
                    Text("NexusTalks stages, voice rooms & HD video meetings", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            // Quick Start Video Meeting / Live Stage cards
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NexusGlassActionTile(
                        icon = Icons.Rounded.Videocam,
                        title = "New Video Call",
                        subtitle = "HD grid + share",
                        gradient = listOf(CosmicCyan, CosmicViolet),
                        onClick = { onQuickStartVideo("Instant Video Meeting") },
                        modifier = Modifier.weight(1f).testTag("live_quick_video_button")
                    )
                    NexusGlassActionTile(
                        icon = Icons.Rounded.GraphicEq,
                        title = "New Live Talk",
                        subtitle = "Hexagon audio stage",
                        gradient = listOf(CosmicViolet, CosmicPink),
                        onClick = { onQuickStartStage("Open NexusTalk Stage") },
                        modifier = Modifier.weight(1f).testTag("live_quick_stage_button")
                    )
                }
            }

            // Atmospheric Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(112.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .border(1.dp, CosmicGlassBorder, RoundedCornerShape(18.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_live_stage),
                        contentDescription = stringResource(R.string.cd_live_stage_bg),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.verticalGradient(listOf(Color(0x550A081D), Color(0xE60A081D))))
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        NexusBadge(
                            label = "LIVE AUDIO & CAMERAX VIDEO",
                            color = NexusAmber,
                            containerColor = NexusAmberMuted
                        )
                        Text(
                            text = "${sessions.count { it.status == "LIVE" }} live now · Each member can join 1 live room at a time",
                            style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFE2E8F0))
                        )
                    }
                }
            }

            // Filter chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LiveFilter.entries.forEach { f ->
                        FilterChip(
                            selected = filter == f,
                            onClick = { filter = f },
                            label = { Text(f.label) }
                        )
                    }
                }
            }

            if (active.isNotEmpty()) {
                item { NexusDividerText("Live Now") }
                items(active, key = { it.id }) { session ->
                    LiveSessionCard(session = session, members = members, currentUserId = currentUserId, onClick = { onOpenSession(session.id) })
                }
            }
            if (scheduled.isNotEmpty()) {
                item { NexusDividerText("Scheduled") }
                items(scheduled, key = { it.id }) { session ->
                    LiveSessionCard(session = session, members = members, currentUserId = currentUserId, onClick = { onOpenSession(session.id) })
                }
            }
            if (ended.isNotEmpty()) {
                item { NexusDividerText("Past Sessions & Notes") }
                items(ended, key = { it.id }) { session ->
                    LiveSessionCard(session = session, members = members, currentUserId = currentUserId, onClick = { onOpenSession(session.id) })
                }
            }

            item { Spacer(Modifier.height(92.dp)) }
        }
    }

    if (showCreateDialog) {
        var title by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var type by remember { mutableStateOf("STAGE") }
        var startNow by remember { mutableStateOf(true) }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Create Live Session") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Session title") },
                        placeholder = { Text("Compose State Architecture Review") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        label = { Text("Agenda / description") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("VOICE", "VIDEO", "STAGE").forEach { t ->
                            FilterChip(selected = type == t, onClick = { type = t }, label = { Text(t) })
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Go live immediately", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = startNow, onCheckedChange = { startNow = it })
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCreateSession(title, desc, type, startNow)
                        showCreateDialog = false
                    },
                    enabled = title.isNotBlank()
                ) { Text(if (startNow) "Start" else "Schedule") }
            },
            dismissButton = { TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun LiveSessionCard(
    session: LiveSessionEntity,
    members: List<MemberEntity>,
    currentUserId: String,
    onClick: () -> Unit
) {
    val nc = NexusTheme.colors
    val isLive = session.status == "LIVE"
    val assignedIds = remember(session.participantIdsCsv) {
        NexusRepository.parseCsv(session.participantIdsCsv).toSet()
    }
    val userIsInRoom = isLive && (currentUserId == session.hostId || currentUserId in assignedIds)
    val stackNames = remember(session.participantIdsCsv, members, session.hostName) {
        if (assignedIds.isNotEmpty() && members.isNotEmpty()) {
            members.filter { it.id in assignedIds && it.id != session.hostId }.map { it.username.ifBlank { it.fullName } }
        } else emptyList()
    }
    val icon = when (session.type) {
        "VIDEO" -> Icons.Rounded.Videocam
        "VOICE" -> Icons.Rounded.RecordVoiceOver
        else -> Icons.Rounded.GraphicEq
    }
    NexusGlassCard(
        onClick = onClick,
        borderColor = if (userIsInRoom) nc.accentMint.copy(alpha = 0.7f) else if (isLive) nc.accentCoral.copy(alpha = 0.55f) else nc.glassBorder
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                if (isLive) NexusLivePulseBadge()
                NexusBadge(label = session.type, color = nc.accentCyan, containerColor = nc.cyanMuted, icon = icon)
                if (userIsInRoom) {
                    NexusBadge(label = "YOU'RE IN", color = nc.accentMint, containerColor = nc.mintMuted)
                }
            }
            Text(
                text = if (isLive) "${session.participantCount} in room" else formatScheduleTime(session.scheduledAt),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(session.title, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(4.dp))
        Text(session.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NexusGradientAvatar(name = session.hostName, size = 28.dp, isSpeaking = isLive)
            Text(
                text = session.hostName.substringBefore(" "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.weight(1f))
            if (stackNames.isNotEmpty()) {
                NexusAvatarStack(
                    names = stackNames,
                    avatarSize = 22.dp,
                    maxVisible = 3
                )
            }
            Text(
                text = when {
                    userIsInRoom -> "Resume"
                    session.type == "VIDEO" -> "Join Video"
                    isLive -> "Enter Stage"
                    else -> "Open"
                },
                style = MaterialTheme.typography.labelLarge.copy(color = if (userIsInRoom) nc.accentMint else nc.accentCyan)
            )
        }
    }
}
