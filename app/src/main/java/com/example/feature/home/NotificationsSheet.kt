package com.example.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.FolderCopy
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.database.NotificationEntity
import com.example.core.designsystem.NexusEmptyState
import com.example.core.designsystem.formatRelativeTime
import com.example.ui.theme.NexusTheme

private enum class NotifFilter(val label: String) {
    ALL("All"),
    UNREAD("Unread"),
    LIVE("Live"),
    PROJECT("Projects"),
    CALL("Calls"),
    SOCIAL("Social")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsSheet(
    notifications: List<NotificationEntity>,
    onDismiss: () -> Unit,
    onTapNotification: (NotificationEntity) -> Unit,
    onMarkAllRead: () -> Unit,
    onClearRead: () -> Unit
) {
    val nc = NexusTheme.colors
    var filter by remember { mutableStateOf(NotifFilter.ALL) }
    val unreadCount = notifications.count { !it.isRead }
    val hasRead = notifications.any { it.isRead }

    val filtered = remember(notifications, filter) {
        notifications.filter { n ->
            when (filter) {
                NotifFilter.ALL -> true
                NotifFilter.UNREAD -> !n.isRead
                NotifFilter.LIVE -> n.type == "LIVE"
                NotifFilter.PROJECT -> n.type == "PROJECT"
                NotifFilter.CALL -> n.type == "CALL"
                NotifFilter.SOCIAL -> n.type in setOf("MESSAGE", "THOUGHT", "IDEA", "EVENT")
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = nc.glassElevated
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Notifications",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = if (unreadCount == 0) "You're all caught up" else "$unreadCount unread updates",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (unreadCount > 0) {
                        IconButton(onClick = onMarkAllRead) {
                            Icon(Icons.Outlined.DoneAll, contentDescription = "Mark all read", tint = nc.accentCyan)
                        }
                    }
                    if (hasRead) {
                        IconButton(onClick = onClearRead) {
                            Icon(Icons.Outlined.DeleteSweep, contentDescription = "Clear read", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                NotifFilter.entries.forEach { f ->
                    FilterChip(
                        selected = filter == f,
                        onClick = { filter = f },
                        label = {
                            Text(
                                if (f == NotifFilter.UNREAD && unreadCount > 0) "${f.label} ($unreadCount)"
                                else f.label
                            )
                        }
                    )
                }
            }

            if (filtered.isEmpty()) {
                NexusEmptyState(
                    icon = Icons.Outlined.NotificationsOff,
                    title = "No notifications here",
                    subtitle = "Updates from live talks, calls, messages, issues, and thoughts appear here."
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filtered, key = { it.id }) { notif ->
                        val (icon, tint, bg) = when (notif.type) {
                            "LIVE" -> Triple(Icons.Rounded.GraphicEq, nc.accentCoral, nc.coralMuted)
                            "CALL" -> Triple(Icons.Rounded.Call, nc.accentMint, nc.mintMuted)
                            "PROJECT" -> Triple(Icons.Rounded.FolderCopy, nc.accentCyan, nc.cyanMuted)
                            "THOUGHT" -> Triple(Icons.Outlined.AutoAwesome, nc.accentViolet, nc.violetMuted)
                            "IDEA" -> Triple(Icons.Outlined.Lightbulb, nc.accentAmber, nc.amberMuted)
                            "EVENT" -> Triple(Icons.Rounded.CalendarMonth, nc.accentPink, nc.pinkMuted)
                            else -> Triple(Icons.Outlined.Forum, nc.accentCyan, nc.cyanMuted)
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (notif.isRead) nc.subtleFill else nc.glassSurface)
                                .border(
                                    width = 1.dp,
                                    color = if (notif.isRead) nc.subtleBorder else tint.copy(alpha = 0.55f),
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable { onTapNotification(notif) }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(bg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = notif.title,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = if (notif.isRead) FontWeight.Medium else FontWeight.Bold
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = formatRelativeTime(notif.createdAt),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = notif.body,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (!notif.isRead) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(tint)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onDismiss) { Text("Close") }
            }
        }
    }
}
