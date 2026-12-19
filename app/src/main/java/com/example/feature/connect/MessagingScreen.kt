package com.example.feature.connect

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.AddReaction
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.FormatQuote
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.data.NexusRepository
import com.example.core.database.ChannelEntity
import com.example.core.database.MessageEntity
import com.example.core.designsystem.CosmicCyan
import com.example.core.designsystem.CosmicDockFill
import com.example.core.designsystem.CosmicGlassBorder
import com.example.core.designsystem.CosmicGlassSurface
import com.example.core.designsystem.CosmicMint
import com.example.core.designsystem.CosmicPink
import com.example.core.designsystem.CosmicViolet
import com.example.core.designsystem.NexusCosmicBackground
import com.example.core.designsystem.NexusEmptyState
import com.example.core.designsystem.NexusGlassCard
import com.example.core.designsystem.NexusGradientAvatar
import com.example.core.designsystem.NexusRichContent
import com.example.core.designsystem.NexusRoleBadge
import com.example.core.designsystem.formatClockTime
import com.example.ui.theme.NexusTheme
import kotlinx.coroutines.flow.Flow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessagingScreen(
    channel: ChannelEntity,
    messages: List<MessageEntity>,
    allMessages: List<MessageEntity>,
    showBackButton: Boolean = true,
    onBack: () -> Unit,
    onSendMessage: (String, String?) -> Unit,
    onToggleReaction: (MessageEntity, String) -> Unit,
    onToggleBookmark: (MessageEntity) -> Unit,
    observeThreadReplies: (String) -> Flow<List<MessageEntity>>,
    onStartVideoCall: (String) -> Unit = {},
    onStartVoiceStage: (String) -> Unit = {},
    onStartDirectCall: ((Boolean) -> Unit)? = null
) {
    if (showBackButton) {
        BackHandler { onBack() }
    }

    var composerText by remember { mutableStateOf("") }
    var showPreview by remember { mutableStateOf(false) }
    var activeThreadParent by remember { mutableStateOf<MessageEntity?>(null) }
    val listState = rememberLazyListState()
    val nc = NexusTheme.colors

    val replyCounts = remember(allMessages) {
        allMessages.mapNotNull { it.parentMessageId }.groupingBy { it }.eachCount()
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    NexusCosmicBackground(darkTheme = nc.isDark) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
        ) {
            // Glassmorphic Header with Video/Voice call actions
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(nc.dockFill)
                    .border(1.dp, nc.glassBorder)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (showBackButton) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("messaging_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                    }
                }
                if (channel.isDirectMessage) {
                    NexusGradientAvatar(name = channel.name, size = 34.dp, isOnline = true)
                } else {
                    Icon(
                        imageVector = if (channel.isPrivate) Icons.Rounded.Lock else Icons.Rounded.Tag,
                        contentDescription = null,
                        tint = if (channel.isPrivate) nc.accentAmber else nc.accentCyan,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(channel.name, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                    Text(
                        text = channel.description,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
                IconButton(
                    onClick = {
                        if (channel.isDirectMessage && onStartDirectCall != null) {
                            onStartDirectCall(false)
                        } else {
                            onStartVoiceStage("${channel.name} Voice Room")
                        }
                    },
                    modifier = Modifier.testTag("messaging_voice_call_button")
                ) {
                    Icon(
                        imageVector = if (channel.isDirectMessage) Icons.Rounded.Call else Icons.Rounded.GraphicEq,
                        contentDescription = if (channel.isDirectMessage) "Voice call ${channel.name}" else "Start voice talk",
                        tint = if (channel.isDirectMessage) nc.accentMint else CosmicViolet
                    )
                }
                IconButton(
                    onClick = {
                        if (channel.isDirectMessage && onStartDirectCall != null) {
                            onStartDirectCall(true)
                        } else {
                            onStartVideoCall("${channel.name} Video Call")
                        }
                    },
                    modifier = Modifier.testTag("messaging_video_call_button")
                ) {
                    Icon(Icons.Rounded.Videocam, contentDescription = "Start video call", tint = CosmicCyan)
                }
            }

            // Messages timeline
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (messages.isEmpty()) {
                    item {
                        NexusEmptyState(
                            icon = Icons.Rounded.Tag,
                            title = "Start the conversation",
                            subtitle = "Share Markdown notes, Kotlin/SQL snippets, or threaded technical questions."
                        )
                    }
                }
                items(messages, key = { it.id }) { msg ->
                    MessageItemCard(
                        message = msg,
                        replyCount = replyCounts[msg.id] ?: 0,
                        onReact = { emoji -> onToggleReaction(msg, emoji) },
                        onBookmark = { onToggleBookmark(msg) },
                        onOpenThread = { activeThreadParent = msg }
                    )
                }
            }

            // Preview pane
            AnimatedVisibility(visible = showPreview && composerText.isNotBlank()) {
                Surface(
                    color = nc.glassElevated,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                        .border(1.dp, nc.accentViolet.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("PREVIEW", style = MaterialTheme.typography.labelSmall, color = nc.accentCyan)
                        Spacer(Modifier.height(4.dp))
                        NexusRichContent(composerText)
                    }
                }
            }

            // Glass Composer
            Surface(
                color = nc.dockFill,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, nc.glassBorder)
                    .then(if (showBackButton) Modifier.windowInsetsPadding(WindowInsets.navigationBars) else Modifier)
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = composerText,
                            onValueChange = { composerText = it },
                            placeholder = { Text("Message #${channel.name} · supports `code`") },
                            maxLines = 4,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("message_composer_input")
                        )
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(
                                    if (composerText.isNotBlank()) Brush.linearGradient(listOf(CosmicViolet, CosmicCyan))
                                    else Brush.linearGradient(listOf(nc.subtleFill, nc.subtleFill))
                                )
                                .clickable(enabled = composerText.isNotBlank()) {
                                    onSendMessage(composerText, null)
                                    composerText = ""
                                    showPreview = false
                                }
                                .testTag("message_send_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.Send,
                                contentDescription = stringResource(R.string.cd_send_message),
                                tint = if (composerText.isNotBlank()) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                composerText = if (composerText.isBlank()) {
                                    "```kotlin\nval state = uiState.collectAsStateWithLifecycle()\n```"
                                } else "$composerText\n```kotlin\n// code here\n```"
                            }
                        ) {
                            Icon(Icons.Outlined.Code, contentDescription = "Insert code block", modifier = Modifier.size(18.dp))
                        }
                        IconButton(
                            onClick = {
                                composerText = if (composerText.isBlank()) "> Key takeaway" else "$composerText\n> Key takeaway"
                            }
                        ) {
                            Icon(Icons.Outlined.FormatQuote, contentDescription = "Insert callout", modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = { showPreview = !showPreview }) {
                            Icon(
                                Icons.Outlined.Visibility,
                                contentDescription = "Toggle Markdown preview",
                                tint = if (showPreview) CosmicCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        Text(
                            text = "Saved locally · ready to sync",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    // Threaded Comments / Replies Sheet
    val threadParent = activeThreadParent
    if (threadParent != null) {
        val replies by remember(threadParent.id) { observeThreadReplies(threadParent.id) }
            .collectAsStateWithLifecycle(initialValue = emptyList())
        var replyDraft by remember { mutableStateOf("") }

        ModalBottomSheet(
            onDismissRequest = { activeThreadParent = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = nc.sheetContainer
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Topic Thread & Comments", style = MaterialTheme.typography.headlineSmall)
                MessageItemCard(
                    message = threadParent,
                    replyCount = replies.size,
                    onReact = { onToggleReaction(threadParent, it) },
                    onBookmark = { onToggleBookmark(threadParent) },
                    onOpenThread = {},
                    showThreadButton = false
                )
                Text(
                    text = "${replies.size} ${if (replies.size == 1) "comment" else "comments"}",
                    style = MaterialTheme.typography.labelMedium,
                    color = nc.accentCyan
                )
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().height(230.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(replies, key = { it.id }) { reply ->
                        NexusGlassCard(contentPadding = 12.dp, cornerRadius = 14.dp) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                NexusGradientAvatar(name = reply.senderName, size = 32.dp)
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(reply.senderName, style = MaterialTheme.typography.titleSmall)
                                        Text(formatClockTime(reply.createdAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    NexusRichContent(reply.content)
                                }
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = replyDraft,
                        onValueChange = { replyDraft = it },
                        placeholder = { Text("Add a comment to this thread...") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = {
                            if (replyDraft.isNotBlank()) {
                                onSendMessage(replyDraft, threadParent.id)
                                replyDraft = ""
                            }
                        },
                        enabled = replyDraft.isNotBlank()
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send reply", tint = CosmicViolet)
                    }
                }
            }
        }
    }
}

@Composable
private fun MessageItemCard(
    message: MessageEntity,
    replyCount: Int,
    onReact: (String) -> Unit,
    onBookmark: () -> Unit,
    onOpenThread: () -> Unit,
    showThreadButton: Boolean = true
) {
    val reactions = remember(message.reactionsSerialized) {
        NexusRepository.parseReactions(message.reactionsSerialized)
    }
    val nc = NexusTheme.colors
    var showReactionPicker by remember { mutableStateOf(false) }

    NexusGlassCard(contentPadding = 13.dp, cornerRadius = 16.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            NexusGradientAvatar(name = message.senderName, size = 36.dp, isOnline = true)
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(message.senderName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
                    NexusRoleBadge(message.senderRole)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(formatClockTime(message.createdAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Icon(
                        imageVector = if (message.syncState == "SYNCED") Icons.Rounded.CheckCircle else Icons.Rounded.Schedule,
                        contentDescription = message.syncState,
                        tint = if (message.syncState == "SYNCED") nc.accentMint else nc.accentAmber,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = if (message.syncState == "SYNCED") "Synced" else "Queued",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(onClick = onBookmark) {
                Icon(
                    imageVector = if (message.isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = stringResource(R.string.cd_bookmark),
                    tint = if (message.isBookmarked) nc.accentAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        NexusRichContent(message.content)
        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            reactions.forEach { (emoji, pair) ->
                val (count, mine) = pair
                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (mine) nc.violetMuted else nc.subtleFill)
                        .border(1.dp, if (mine) nc.accentViolet else nc.subtleBorder, RoundedCornerShape(16.dp))
                        .clickable { onReact(emoji) }
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(emoji, style = MaterialTheme.typography.bodySmall)
                    Text("$count", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
                }
            }
            IconButton(onClick = { showReactionPicker = !showReactionPicker }) {
                Icon(Icons.Outlined.AddReaction, contentDescription = "Add reaction", modifier = Modifier.size(17.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (showThreadButton) {
                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(16.dp))
                        .background(nc.violetMuted)
                        .border(1.dp, nc.accentViolet.copy(alpha = 0.40f), RoundedCornerShape(16.dp))
                        .clickable(onClick = onOpenThread)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Reply, contentDescription = null, tint = nc.accentCyan, modifier = Modifier.size(14.dp))
                    Text(
                        text = if (replyCount > 0) "$replyCount comments" else "Comment",
                        style = MaterialTheme.typography.labelSmall.copy(color = nc.accentCyan)
                    )
                }
            }
        }

        AnimatedVisibility(visible = showReactionPicker) {
            Row(
                modifier = Modifier
                    .padding(top = 4.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(nc.glassElevated)
                    .border(1.dp, nc.glassBorder, RoundedCornerShape(20.dp))
                    .padding(horizontal = 8.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("👍", "🔥", "❤️", "👏", "🚀", "💯").forEach { emoji ->
                    Text(
                        text = emoji,
                        fontSize = 18.sp,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable {
                                onReact(emoji)
                                showReactionPicker = false
                            }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}
