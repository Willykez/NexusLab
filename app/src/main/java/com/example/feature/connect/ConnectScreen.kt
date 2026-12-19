package com.example.feature.connect

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.database.ChannelEntity
import com.example.core.database.MemberEntity
import com.example.core.database.SpaceEntity
import com.example.core.designsystem.CosmicCyan
import com.example.core.designsystem.CosmicGlassBorder
import com.example.core.designsystem.CosmicPink
import com.example.core.designsystem.CosmicViolet
import com.example.core.designsystem.NexusBadge
import com.example.core.designsystem.NexusDividerText
import com.example.core.designsystem.NexusGlassActionTile
import com.example.core.designsystem.NexusGlassCard
import com.example.core.designsystem.NexusGradientAvatar
import com.example.core.designsystem.formatRelativeTime
import com.example.ui.theme.NexusTheme

private enum class ConnectMode(val label: String) {
    ALL("All"),
    TOPICS("Topics"),
    CHANNELS("Channels"),
    DMS("Direct")
}

@Composable
fun ConnectScreen(
    spaces: List<SpaceEntity>,
    channels: List<ChannelEntity>,
    members: List<MemberEntity> = emptyList(),
    canCreateChannel: Boolean,
    selectedChannelId: String? = null,
    onSelectChannel: (String) -> Unit,
    onCreateChannel: (spaceId: String, name: String, description: String, type: String, isPrivate: Boolean) -> Unit,
    onStartQuickVideo: (String) -> Unit = {},
    onStartQuickStage: (String) -> Unit = {},
    onCallMember: (MemberEntity, Boolean) -> Unit = { _, _ -> }
) {
    var selectedSpaceId by remember { mutableStateOf<String?>(null) }
    var connectMode by remember { mutableStateOf(ConnectMode.ALL) }
    var showCreateDialog by remember { mutableStateOf(false) }
    val nc = NexusTheme.colors

    val filteredChannels = remember(channels, selectedSpaceId, connectMode) {
        channels.filter { ch ->
            if (ch.isDirectMessage) return@filter false
            if (selectedSpaceId != null && ch.spaceId != selectedSpaceId) return@filter false
            when (connectMode) {
                ConnectMode.TOPICS -> ch.type == "FORUM" || ch.type == "QA" || ch.type == "RESOURCE"
                ConnectMode.CHANNELS -> ch.type == "TEXT" || ch.type == "ANNOUNCEMENT"
                ConnectMode.DMS -> false
                ConnectMode.ALL -> true
            }
        }
    }
    val directMessages = remember(channels, connectMode) {
        if (connectMode == ConnectMode.ALL || connectMode == ConnectMode.DMS) {
            channels.filter { it.isDirectMessage }
        } else emptyList()
    }

    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButton = {
            if (canCreateChannel) {
                FloatingActionButton(
                    onClick = { showCreateDialog = true },
                    containerColor = CosmicViolet,
                    contentColor = Color.White,
                    modifier = Modifier.testTag("create_channel_fab")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Create channel or topic")
                }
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
                    Text("Connect", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
                    Text("Chats, topics, threaded discussions & instant calls", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            // Quick launch Video Call / Live Stage
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    NexusGlassActionTile(
                        icon = Icons.Rounded.Videocam,
                        title = "Video Call",
                        subtitle = "Start HD meeting",
                        gradient = listOf(CosmicCyan, CosmicViolet),
                        onClick = { onStartQuickVideo("Team Video Sync") },
                        modifier = Modifier.weight(1f).testTag("connect_quick_video")
                    )
                    NexusGlassActionTile(
                        icon = Icons.Rounded.GraphicEq,
                        title = "Live Talk",
                        subtitle = "Open audio stage",
                        gradient = listOf(CosmicViolet, CosmicPink),
                        onClick = { onStartQuickStage("Open Tech Stage") },
                        modifier = Modifier.weight(1f).testTag("connect_quick_stage")
                    )
                }
            }

            // Mode filter chips (All / Topics / Channels / Direct)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ConnectMode.entries.forEach { mode ->
                        FilterChip(
                            selected = connectMode == mode,
                            onClick = { connectMode = mode },
                            label = { Text(mode.label) }
                        )
                    }
                }
            }

            // Space selector chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedSpaceId == null,
                        onClick = { selectedSpaceId = null },
                        label = { Text("All Spaces") }
                    )
                    spaces.forEach { space ->
                        FilterChip(
                            selected = selectedSpaceId == space.id,
                            onClick = { selectedSpaceId = space.id },
                            label = { Text(space.name) },
                            leadingIcon = if (space.isPrivate) {
                                { Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(14.dp)) }
                            } else null
                        )
                    }
                }
            }

            if (filteredChannels.isNotEmpty()) {
                item {
                    NexusDividerText(
                        if (connectMode == ConnectMode.TOPICS) "Topics (${filteredChannels.size})"
                        else "Channels & Topics (${filteredChannels.size})"
                    )
                }
                items(filteredChannels, key = { it.id }) { channel ->
                    val isSelected = selectedChannelId == channel.id
                    val (icon, iconGrad) = when (channel.type) {
                        "ANNOUNCEMENT" -> Icons.Outlined.Campaign to listOf(Color(0xFFF59E0B), CosmicPink)
                        "FORUM" -> Icons.Outlined.Forum to listOf(CosmicViolet, CosmicPink)
                        "QA" -> Icons.Outlined.HelpOutline to listOf(CosmicCyan, Color(0xFF34D399))
                        "RESOURCE" -> Icons.Outlined.MenuBook to listOf(Color(0xFF34D399), CosmicCyan)
                        else -> Icons.Rounded.Tag to listOf(CosmicCyan, CosmicViolet)
                    }
                    NexusGlassCard(
                        onClick = { onSelectChannel(channel.id) },
                        borderColor = if (isSelected) nc.accentViolet.copy(alpha = 0.8f) else nc.glassBorder,
                        contentPadding = 13.dp,
                        modifier = Modifier.testTag("channel_item_${channel.name}")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(13.dp))
                                    .background(Brush.linearGradient(iconGrad.map { it.copy(alpha = if (nc.isDark) 0.25f else 0.14f) }))
                                    .border(1.dp, iconGrad.first().copy(alpha = 0.45f), RoundedCornerShape(13.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(icon, contentDescription = null, tint = iconGrad.first(), modifier = Modifier.size(20.dp))
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = "#${channel.name}",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                        if (channel.isPrivate) {
                                            Icon(Icons.Rounded.Lock, contentDescription = "Private", tint = nc.accentAmber, modifier = Modifier.size(12.dp))
                                        }
                                        if (channel.type == "FORUM" || channel.type == "QA") {
                                            NexusBadge(label = channel.type, color = nc.accentCyan, containerColor = nc.cyanMuted)
                                        }
                                    }
                                    Text(
                                        text = formatRelativeTime(channel.lastActivityAt),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = channel.lastMessagePreview.ifBlank { channel.description },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (channel.unreadCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(listOf(CosmicViolet, CosmicPink))),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = channel.unreadCount.toString(),
                                        style = MaterialTheme.typography.labelSmall.copy(color = Color.White, fontWeight = FontWeight.Bold)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (directMessages.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(4.dp))
                    NexusDividerText("Direct Messages (${directMessages.size})")
                }
                items(directMessages, key = { it.id }) { dm ->
                    val peer = remember(members, dm.id, dm.name) {
                        members.firstOrNull {
                            !it.isCurrentUser && (
                                dm.id.equals("dm-${it.username}", ignoreCase = true) ||
                                    dm.name.equals(it.fullName, ignoreCase = true) ||
                                    dm.name.equals(it.username, ignoreCase = true)
                                )
                        }
                    }
                    NexusGlassCard(
                        onClick = { onSelectChannel(dm.id) },
                        contentPadding = 13.dp,
                        modifier = Modifier.testTag("dm_item_${dm.id}")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            NexusGradientAvatar(name = dm.name, size = 44.dp, isOnline = true)
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(dm.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                    Text(formatRelativeTime(dm.lastActivityAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(
                                    text = dm.lastMessagePreview,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (dm.unreadCount > 0) {
                                NexusBadge(label = "${dm.unreadCount}", color = Color.White, containerColor = CosmicViolet)
                            }
                            if (peer != null) {
                                IconButton(
                                    onClick = { onCallMember(peer, false) },
                                    modifier = Modifier.testTag("dm_voice_call_${peer.username.lowercase()}")
                                ) {
                                    Icon(
                                        Icons.Rounded.Call,
                                        contentDescription = "Voice call ${peer.fullName}",
                                        tint = nc.accentMint,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { onCallMember(peer, true) },
                                    modifier = Modifier.testTag("dm_video_call_${peer.username.lowercase()}")
                                ) {
                                    Icon(
                                        Icons.Rounded.Videocam,
                                        contentDescription = "Video call ${peer.fullName}",
                                        tint = nc.accentCyan,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(92.dp)) }
        }
    }

    if (showCreateDialog && spaces.isNotEmpty()) {
        CreateChannelDialog(
            spaces = spaces,
            onDismiss = { showCreateDialog = false },
            onCreate = { spaceId, name, desc, type, isPrivate ->
                onCreateChannel(spaceId, name, desc, type, isPrivate)
                showCreateDialog = false
            }
        )
    }
}

@Composable
private fun CreateChannelDialog(
    spaces: List<SpaceEntity>,
    onDismiss: () -> Unit,
    onCreate: (String, String, String, String, Boolean) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedSpaceId by remember { mutableStateOf(spaces.first().id) }
    var selectedType by remember { mutableStateOf("FORUM") }
    var isPrivate by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Channel or Topic") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Slug name") },
                    placeholder = { Text("kotlin-coroutines") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Topic / description") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("TEXT", "FORUM", "QA", "ANNOUNCEMENT", "RESOURCE").forEach { t ->
                        FilterChip(
                            selected = selectedType == t,
                            onClick = { selectedType = t },
                            label = { Text(t) }
                        )
                    }
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    spaces.forEach { sp ->
                        FilterChip(
                            selected = selectedSpaceId == sp.id,
                            onClick = { selectedSpaceId = sp.id },
                            label = { Text(sp.name) }
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Private channel (invite-only)", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = isPrivate, onCheckedChange = { isPrivate = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(selectedSpaceId, name, description, selectedType, isPrivate) },
                enabled = name.isNotBlank()
            ) { Text("Create") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
