package com.example.feature.explore

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.database.EventEntity
import com.example.core.designsystem.NexusEmptyState
import com.example.core.designsystem.NexusGlassCard
import com.example.core.designsystem.NexusGradientAvatar
import com.example.ui.theme.NexusTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
internal fun ExploreEventsTab(
    events: List<EventEntity>,
    searchQuery: String,
    onToggleRsvp: (EventEntity) -> Unit,
    onOpenLiveSession: (String) -> Unit
) {
    val nc = NexusTheme.colors
    val filtered = remember(events, searchQuery) {
        events.filter { ev ->
            searchQuery.isBlank() ||
                ev.title.contains(searchQuery, true) ||
                ev.description.contains(searchQuery, true) ||
                ev.hostName.contains(searchQuery, true)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (filtered.isEmpty()) {
            item {
                NexusEmptyState(
                    icon = Icons.Rounded.CalendarMonth,
                    title = "No upcoming workshops",
                    subtitle = "Scheduled technical sessions and sprints will appear here."
                )
            }
        } else {
            items(filtered, key = { it.id }) { ev ->
                val dayNum = remember(ev.startsAt) { SimpleDateFormat("d", Locale.getDefault()).format(Date(ev.startsAt)) }
                val monthLabel = remember(ev.startsAt) { SimpleDateFormat("MMM", Locale.getDefault()).format(Date(ev.startsAt)).uppercase() }
                val timeLabel = remember(ev.startsAt) { SimpleDateFormat("EEE · HH:mm", Locale.getDefault()).format(Date(ev.startsAt)) }

                NexusGlassCard(contentPadding = 15.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier
                                .width(54.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(nc.pinkMuted)
                                .border(1.dp, nc.accentPink.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                                .padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                monthLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = nc.accentPink,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                dayNum,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    color = MaterialTheme.colorScheme.onBackground,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                ev.title,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(Icons.Rounded.Schedule, contentDescription = null, tint = nc.accentCyan, modifier = Modifier.size(13.dp))
                                Text(
                                    "$timeLabel · ${ev.durationMinutes} min",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = nc.accentCyan
                                )
                            }
                            Text(ev.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            NexusGradientAvatar(name = ev.hostName, size = 24.dp)
                            Text(
                                "${ev.hostName} · ${ev.registeredCount} going",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (ev.linkedSessionId != null) {
                                TextButton(onClick = { onOpenLiveSession(ev.linkedSessionId) }) {
                                    Text("Room", color = nc.accentCyan)
                                }
                            }
                            Button(onClick = { onToggleRsvp(ev) }) {
                                if (ev.isRegistered) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                }
                                Text(if (ev.isRegistered) "Going" else "RSVP")
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(128.dp)) }
    }
}
