package com.example.feature.explore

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.database.IdeaEntity
import com.example.core.designsystem.NexusBadge
import com.example.core.designsystem.NexusEmptyState
import com.example.core.designsystem.NexusGlassCard
import com.example.core.designsystem.NexusGradientAvatar
import com.example.ui.theme.NexusTheme

@Composable
internal fun ExploreIdeasTab(
    ideas: List<IdeaEntity>,
    searchQuery: String,
    onVote: (IdeaEntity, Int) -> Unit,
    onOpenIdea: (IdeaEntity) -> Unit,
    onCreateIdea: () -> Unit
) {
    val nc = NexusTheme.colors
    var statusFilter by remember { mutableStateOf("ALL") }
    val statuses = listOf("ALL", "PROPOSED", "DISCUSSING", "APPROVED", "IN_PROGRESS")

    val filtered = remember(ideas, searchQuery, statusFilter) {
        ideas.filter { idea ->
            val matchesStatus = statusFilter == "ALL" || idea.status == statusFilter
            val matchesQuery = searchQuery.isBlank() ||
                idea.title.contains(searchQuery, true) ||
                idea.description.contains(searchQuery, true) ||
                idea.tags.contains(searchQuery, true)
            matchesStatus && matchesQuery
        }.sortedByDescending { it.voteCount }
    }

    val topIdea = filtered.firstOrNull()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                statuses.forEach { st ->
                    FilterChip(
                        selected = statusFilter == st,
                        onClick = { statusFilter = st },
                        label = { Text(if (st == "ALL") "All" else st.replace("_", " ").lowercase().replaceFirstChar { it.uppercase() }) }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                NexusEmptyState(
                    icon = Icons.Rounded.Lightbulb,
                    title = "No matching ideas",
                    subtitle = "Try clearing your filters or propose a new idea for the team."
                )
            }
        } else {
            if (topIdea != null && searchQuery.isBlank() && statusFilter == "ALL") {
                item {
                    NexusGlassCard(
                        onClick = { onOpenIdea(topIdea) },
                        borderColor = nc.accentAmber.copy(alpha = 0.65f),
                        containerColor = if (nc.isDark) nc.glassElevated else nc.amberMuted.copy(alpha = 0.35f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            NexusBadge(
                                label = "TOP VOTED · ${topIdea.voteCount} VOTES",
                                color = nc.accentAmber,
                                containerColor = nc.amberMuted,
                                icon = Icons.Rounded.AutoAwesome
                            )
                            NexusBadge(
                                label = topIdea.status.replace("_", " "),
                                color = nc.accentViolet,
                                containerColor = nc.violetMuted
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = topIdea.title,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = topIdea.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                NexusGradientAvatar(name = topIdea.authorName, size = 24.dp)
                                Text(
                                    topIdea.authorName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "Tap to review & convert →",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = nc.accentAmber,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                    }
                }
            }

            items(filtered, key = { it.id }) { idea ->
                IdeaRowCard(idea = idea, onVote = { onVote(idea, it) }, onOpen = { onOpenIdea(idea) })
            }
        }

        item { Spacer(Modifier.height(128.dp)) }
    }
}

@Composable
private fun IdeaRowCard(
    idea: IdeaEntity,
    onVote: (Int) -> Unit,
    onOpen: () -> Unit
) {
    val nc = NexusTheme.colors
    val (statusColor, statusBg) = when (idea.status) {
        "APPROVED", "COMPLETED" -> nc.accentMint to nc.mintMuted
        "IN_PROGRESS" -> nc.accentCyan to nc.cyanMuted
        "DISCUSSING" -> nc.accentAmber to nc.amberMuted
        else -> nc.accentViolet to nc.violetMuted
    }
    val tags = remember(idea.tags) {
        idea.tags.split(",").map { it.trim() }.filter { it.isNotBlank() }.take(3)
    }

    NexusGlassCard(onClick = onOpen, contentPadding = 14.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(nc.subtleFill)
                    .border(1.dp, nc.subtleBorder, RoundedCornerShape(14.dp)),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                IconButton(onClick = { onVote(1) }) {
                    Icon(
                        Icons.Rounded.ArrowUpward,
                        contentDescription = "Upvote idea",
                        tint = if (idea.userVote == 1) nc.accentMint else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    "${idea.voteCount}",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                IconButton(onClick = { onVote(-1) }) {
                    Icon(
                        Icons.Rounded.ArrowDownward,
                        contentDescription = "Downvote idea",
                        tint = if (idea.userVote == -1) nc.accentCoral else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                NexusBadge(label = idea.status.replace("_", " "), color = statusColor, containerColor = statusBg)
                Text(
                    idea.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    idea.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                if (tags.isNotEmpty()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        tags.forEach { tag ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(nc.subtleFill)
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    "#$tag",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        NexusGradientAvatar(name = idea.authorName, size = 22.dp)
                        Text(
                            idea.authorName,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Outlined.ChatBubbleOutline,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = nc.accentCyan
                        )
                        Text("${idea.commentCount}", style = MaterialTheme.typography.labelSmall, color = nc.accentCyan)
                    }
                }
            }
        }
    }
}
