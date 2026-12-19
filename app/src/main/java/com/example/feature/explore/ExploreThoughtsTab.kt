package com.example.feature.explore

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.database.ThoughtEntity
import com.example.core.database.ThoughtReplyEntity
import com.example.core.designsystem.NexusBadge
import com.example.core.designsystem.NexusEmptyState
import com.example.core.designsystem.NexusGlassCard
import com.example.core.designsystem.NexusGradientAvatar
import com.example.core.designsystem.formatRelativeTime
import com.example.ui.theme.NexusTheme
import kotlinx.coroutines.flow.Flow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ExploreThoughtsTab(
    thoughts: List<ThoughtEntity>,
    searchQuery: String,
    observeReplies: (String) -> Flow<List<ThoughtReplyEntity>>,
    onToggleLike: (ThoughtEntity) -> Unit,
    onToggleBookmark: (ThoughtEntity) -> Unit,
    onAddReply: (ThoughtEntity, String) -> Unit,
    onCreateThought: () -> Unit
) {
    val nc = NexusTheme.colors
    var categoryFilter by remember { mutableStateOf("All") }
    var activeThought by remember { mutableStateOf<ThoughtEntity?>(null) }

    val filters = listOf("All", "Saved", "Architecture", "Insight", "Lesson", "Design", "Shipping")
    val filtered = remember(thoughts, searchQuery, categoryFilter) {
        thoughts.filter { th ->
            val matchCat = when (categoryFilter) {
                "All" -> true
                "Saved" -> th.isBookmarked
                else -> th.category.equals(categoryFilter, true)
            }
            val matchQuery = searchQuery.isBlank() ||
                th.body.contains(searchQuery, true) ||
                th.authorName.contains(searchQuery, true) ||
                th.authorHandle.contains(searchQuery, true) ||
                th.category.contains(searchQuery, true)
            matchCat && matchQuery
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filters.forEach { f ->
                    FilterChip(
                        selected = categoryFilter == f,
                        onClick = { categoryFilter = f },
                        label = { Text(f) }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NexusEmptyState(
                        icon = Icons.Rounded.AutoAwesome,
                        title = "No thoughts match",
                        subtitle = "Share a short engineering lesson, architecture takeaway, or shipping note."
                    )
                    Button(
                        onClick = onCreateThought,
                        modifier = Modifier.testTag("empty_share_thought_button")
                    ) {
                        Text("Share Thought")
                    }
                }
            }
        } else {
            items(filtered, key = { it.id }) { th ->
                val (catColor, catBg) = when (th.category) {
                    "Architecture" -> nc.accentViolet to nc.violetMuted
                    "Design" -> nc.accentPink to nc.pinkMuted
                    "Lesson" -> nc.accentAmber to nc.amberMuted
                    "Shipping" -> nc.accentMint to nc.mintMuted
                    else -> nc.accentCyan to nc.cyanMuted
                }
                NexusGlassCard(
                    onClick = { activeThought = th },
                    contentPadding = 15.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            NexusGradientAvatar(name = th.authorHandle.ifBlank { th.authorName }, size = 38.dp, isOnline = true)
                            Column {
                                Text(th.authorName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                Text("@${th.authorHandle} · ${formatRelativeTime(th.createdAt)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        NexusBadge(label = th.category, color = catColor, containerColor = catBg)
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = th.body,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onToggleLike(th) }
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = if (th.isLiked) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "Like thought",
                                tint = if (th.isLiked) nc.accentPink else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("${th.likesCount}", style = MaterialTheme.typography.labelSmall)
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { activeThought = th }
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ChatBubbleOutline,
                                contentDescription = "Replies",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("${th.replyCount}", style = MaterialTheme.typography.labelSmall)
                        }
                        Spacer(Modifier.weight(1f))
                        IconButton(onClick = { onToggleBookmark(th) }) {
                            Icon(
                                imageVector = if (th.isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = "Save insight",
                                tint = if (th.isBookmarked) nc.accentAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(128.dp)) }
    }

    val selected = activeThought
    if (selected != null) {
        val replies by remember(selected.id) { observeReplies(selected.id) }
            .collectAsStateWithLifecycle(initialValue = emptyList())
        var draft by remember { mutableStateOf("") }

        ModalBottomSheet(
            onDismissRequest = { activeThought = null },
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
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NexusGradientAvatar(name = selected.authorHandle.ifBlank { selected.authorName }, size = 34.dp)
                    Column {
                        Text(selected.authorName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                        Text("@${selected.authorHandle} · ${selected.category}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Text(selected.body, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(4.dp))
                Text("Replies (${replies.size})", style = MaterialTheme.typography.labelLarge, color = nc.accentCyan)
                if (replies.isEmpty()) {
                    Text("Be the first to share a follow-up.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    replies.forEach { reply ->
                        NexusGlassCard(contentPadding = 10.dp) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                NexusGradientAvatar(name = reply.authorHandle.ifBlank { reply.authorName }, size = 24.dp)
                                Text(reply.authorHandle, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = nc.accentViolet))
                                Spacer(Modifier.weight(1f))
                                Text(formatRelativeTime(reply.createdAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(reply.content, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        placeholder = { Text("Add a reply...") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = {
                        if (draft.isNotBlank()) {
                            onAddReply(selected, draft)
                            draft = ""
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send reply", tint = nc.accentCyan)
                    }
                }
            }
        }
    }
}

@Composable
internal fun NewThoughtDialog(
    onDismiss: () -> Unit,
    onPost: (category: String, body: String) -> Unit
) {
    var category by remember { mutableStateOf("Insight") }
    var body by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Share Thought / Insight") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Insight", "Architecture", "Lesson", "Design", "Shipping").forEach { c ->
                        FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                    }
                }
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    label = { Text("What did you learn or ship?") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onPost(category, body) }, enabled = body.isNotBlank()) { Text("Publish") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
