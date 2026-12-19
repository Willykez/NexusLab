package com.example.feature.live

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.FrontHand
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.core.data.NexusRepository
import com.example.core.database.LiveSessionEntity
import com.example.core.database.MemberEntity
import com.example.core.designsystem.NexusBadge
import com.example.core.designsystem.resolveMemberAvatarRes
import com.example.core.model.LiveParticipantUi
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private data class LiveChatLine(
    val id: String,
    val author: String,
    val message: String,
    val accent: Color
)

private data class FloatingEmoji(
    val id: Long,
    val emoji: String,
    val xFraction: Float
)

private val StageBgTop = Color(0xFF0A081E)
private val StageBgMid = Color(0xFF1F1147)
private val StageBgGlow = Color(0xFF3E1C78)
private val StageBgBottom = Color(0xFF120C2B)
private val StageAccentViolet = Color(0xFF8B5CF6)
private val StageAccentCyan = Color(0xFF38BDF8)
private val StageAccentPink = Color(0xFFEC4899)
private val StageLiveCoral = Color(0xFFF43F5E)
private val StageDockFill = Color(0x66271C4E)
private val StageCardFill = Color(0x55221846)
private val StageGlassBorder = Color(0x3DFFFFFF)

private val RingPalettes = listOf(
    listOf(Color(0xFF38BDF8), Color(0xFF8B5CF6)),
    listOf(Color(0xFFF59E0B), Color(0xFFEC4899)),
    listOf(Color(0xFF34D399), Color(0xFF06B6D4)),
    listOf(Color(0xFFA78BFA), Color(0xFF6366F1)),
    listOf(Color(0xFFFB7185), Color(0xFFF97316)),
    listOf(Color(0xFFEC4899), Color(0xFF8B5CF6)),
    listOf(Color(0xFF60A5FA), Color(0xFF34D399)),
    listOf(Color(0xFFFBBF24), Color(0xFFEF4444)),
    listOf(Color(0xFF2DD4BF), Color(0xFF818CF8)),
    listOf(Color(0xFFC084FC), Color(0xFFF43F5E))
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveStageRoomScreen(
    session: LiveSessionEntity,
    currentUser: MemberEntity,
    members: List<MemberEntity> = emptyList(),
    canModerate: Boolean,
    onBack: () -> Unit,
    onSaveNotes: (String) -> Unit,
    onEndSession: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    var micEnabled by remember { mutableStateOf(false) }
    var micPermGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }
    var handRaised by remember { mutableStateOf(false) }
    var showReactionBar by remember { mutableStateOf(false) }
    var showPeopleSheet by remember { mutableStateOf(false) }
    var showNotesDialog by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    var showChatComposer by remember { mutableStateOf(false) }
    var notesDraft by remember(session.id) { mutableStateOf(session.notes) }
    var chatDraft by remember { mutableStateOf("") }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        micPermGranted = granted
        micEnabled = granted
    }

    val participants = remember(session.id, session.participantIdsCsv, members) {
        val list = mutableStateListOf<LiveParticipantUi>()
        val allowedIds = NexusRepository.parseCsv(session.participantIdsCsv).toSet()
        val roomMembers = if (allowedIds.isNotEmpty()) {
            members.filter { it.id in allowedIds || it.id == session.hostId }
        } else {
            members.filter { it.id == session.hostId }.ifEmpty { members.take(1) }
        }
        if (roomMembers.isNotEmpty()) {
            val hostMember = roomMembers.firstOrNull {
                it.id == session.hostId ||
                    it.fullName.equals(session.hostName, ignoreCase = true) ||
                    it.username.equals(session.hostName, ignoreCase = true)
            } ?: roomMembers.first()
            list.add(
                LiveParticipantUi(
                    userId = hostMember.id,
                    name = hostMember.username.ifBlank { shortDisplayName(hostMember.fullName) },
                    role = "host",
                    isMuted = false,
                    isSpeaking = true
                )
            )
            roomMembers.filter { it.id != hostMember.id }.forEachIndexed { idx, m ->
                list.add(
                    LiveParticipantUi(
                        userId = m.id,
                        name = m.username.ifBlank { shortDisplayName(m.fullName) },
                        role = if (m.role.lowercase() in setOf("owner", "admin", "moderator")) "speaker" else if (idx == 0) "speaker" else "listener",
                        isMuted = idx > 0,
                        isSpeaking = false,
                        handRaised = idx == roomMembers.size - 2 && roomMembers.size > 2
                    )
                )
            }
        } else {
            list.add(
                LiveParticipantUi(
                    session.hostId,
                    shortDisplayName(session.hostName),
                    "host",
                    isMuted = false,
                    isSpeaking = true
                )
            )
        }
        list
    }

    var spotlightId by remember(session.id, participants.size) { mutableStateOf(participants.first().userId) }
    val spotlight = participants.firstOrNull { it.userId == spotlightId } ?: participants.first()
    val gridParticipants = remember(participants.toList(), spotlight.userId) {
        participants.filter { it.userId != spotlight.userId }
    }

    val liveChat = remember(session.id) {
        mutableStateListOf(
            LiveChatLine("c1", "ZAWADI", "Great breakdown on the latest module!", Color(0xFF38BDF8)),
            LiveChatLine("c2", "DIZAKI", "👏", Color(0xFFF59E0B))
        )
    }

    val floatingEmojis = remember { mutableStateListOf<FloatingEmoji>() }

    fun emitReaction(emoji: String) {
        val id = System.nanoTime()
        val xFrac = 0.25f + ((id % 50).toFloat() / 100f)
        floatingEmojis.add(FloatingEmoji(id, emoji, xFrac))
        liveChat.add(LiveChatLine("r-$id", currentUser.username.ifBlank { shortDisplayName(currentUser.fullName) }, emoji, StageAccentViolet))
        if (liveChat.size > 20) liveChat.removeAt(0)
    }

    LaunchedEffect(floatingEmojis.size) {
        if (floatingEmojis.isNotEmpty()) {
            delay(1600)
            if (floatingEmojis.isNotEmpty()) floatingEmojis.removeAt(0)
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "stage_wave")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(StageBgTop, StageBgMid, StageBgGlow, StageBgBottom)
                )
            )
    ) {
        // Subtle radial spotlight bloom behind the hexagonal speaker
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0x667C3AED),
                        Color(0x2238BDF8),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.30f),
                    radius = size.width * 0.72f
                ),
                center = Offset(size.width * 0.5f, size.height * 0.30f),
                radius = size.width * 0.72f
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            // Top App Chrome
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0x28FFFFFF))
                        .border(1.dp, StageGlassBorder, CircleShape)
                        .testTag("live_room_back_button")
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    text = "NexusTalks",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.2.sp
                    )
                )
                IconButton(
                    onClick = { showNotesDialog = true },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0x28FFFFFF))
                        .border(1.dp, StageGlassBorder, CircleShape)
                        .testTag("live_room_notes_button")
                ) {
                    Icon(
                        Icons.Outlined.Notifications,
                        contentDescription = "Session notes & alerts",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Room Title, Host & Live Listener Pill
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = session.title,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Box {
                        IconButton(onClick = { showMenu = true }) {
                            Icon(Icons.Rounded.MoreHoriz, contentDescription = "More room options", tint = Color(0xCCFFFFFF))
                        }
                        DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                            DropdownMenuItem(
                                text = { Text("Shared session notes") },
                                leadingIcon = { Icon(Icons.Outlined.Description, contentDescription = null) },
                                onClick = {
                                    showMenu = false
                                    showNotesDialog = true
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Participants (${participants.size})") },
                                leadingIcon = { Icon(Icons.Rounded.Groups, contentDescription = null) },
                                onClick = {
                                    showMenu = false
                                    showPeopleSheet = true
                                }
                            )
                        }
                    }
                }
                Text(
                    text = "NexusLab Core · ${session.type.lowercase().replaceFirstChar { it.uppercase() }}",
                    style = MaterialTheme.typography.bodySmall.copy(color = Color(0xAAB8C1E0))
                )
                Spacer(Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GradientAvatarCircle(
                            name = session.hostName,
                            size = 24.dp,
                            ringColors = listOf(StageAccentPink, StageAccentViolet),
                            showMicBadge = false
                        )
                        Text(
                            text = "Host: ${shortDisplayName(session.hostName)}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color(0xE6FFFFFF),
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0x403A2E63))
                            .border(1.dp, StageGlassBorder, RoundedCornerShape(20.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(StageLiveCoral)
                        )
                        Text(
                            text = "${if (session.status == "LIVE") "Live" else session.status.lowercase().replaceFirstChar { it.uppercase() }} | ${formatCompactCount(participants.size)} listening",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }
                }
            }

            // Main scrollable middle section so it fits every phone height cleanly
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(10.dp))

                // Hero Active Speaker Hexagon + Animated Waveform
                ActiveSpeakerSpotlight(
                    participant = spotlight,
                    wavePhase = wavePhase,
                    isLive = session.status == "LIVE" || micEnabled
                )

                Spacer(Modifier.height(16.dp))

                // Dynamic Speaker Grid (clean 4-column row for 5 members, wraps smoothly if more join)
                val gridCols = if (gridParticipants.size <= 4) gridParticipants.size.coerceAtLeast(1) else 4
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    gridParticipants.chunked(gridCols).forEachIndexed { rowIndex, rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            rowItems.forEachIndexed { colIndex, p ->
                                val paletteIdx = (rowIndex * gridCols + colIndex) % RingPalettes.size
                                SpeakerGridItem(
                                    participant = p,
                                    ringColors = RingPalettes[paletteIdx],
                                    isSelected = p.userId == spotlight.userId,
                                    onClick = { spotlightId = p.userId },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat((gridCols - rowItems.size).coerceAtLeast(0)) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
            }

            // Floating emoji reactions overlay right above the chat sheet
            Box(modifier = Modifier.fillMaxWidth()) {
                // Translucent Frosted Live Feed Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 18.dp, bottomEnd = 18.dp))
                        .background(StageCardFill)
                        .border(1.dp, StageGlassBorder, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 18.dp, bottomEnd = 18.dp))
                        .clickable { showChatComposer = true }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Sheet grab bar
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .width(34.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Color(0x55FFFFFF))
                    )
                    // LIVE pill + Participant / Listener Counters
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(StageLiveCoral)
                                .padding(horizontal = 10.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "LIVE",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.6.sp
                                )
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            StatCounter(value = "${participants.size}", label = "Participants")
                            StatCounter(value = formatCompactCount(participants.size), label = "Listeners")
                        }
                    }

                    // Recent Live Chat Lines
                    liveChat.takeLast(2).forEach { line ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GradientAvatarCircle(
                                name = line.author,
                                size = 20.dp,
                                ringColors = listOf(line.accent, StageAccentViolet),
                                showMicBadge = false
                            )
                            Text(
                                text = "${line.author}: ",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                            Text(
                                text = line.message,
                                style = MaterialTheme.typography.bodySmall.copy(color = Color(0xD9FFFFFF)),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Floating reactions popping above the live sheet
                floatingEmojis.forEach { fe ->
                    Text(
                        text = fe.emoji,
                        fontSize = 24.sp,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .offset(x = (fe.xFraction * 260).dp, y = (-72).dp)
                    )
                }
            }

            // Expandable Quick Reaction Picker
            AnimatedVisibility(
                visible = showReactionBar,
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 6.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xCC211647))
                        .border(1.dp, StageGlassBorder, RoundedCornerShape(24.dp))
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    listOf("😂", "❤️", "👏", "🔥", "🚀", "💯").forEach { emoji ->
                        Text(
                            text = emoji,
                            fontSize = 22.sp,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable {
                                    emitReaction(emoji)
                                    showReactionBar = false
                                }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Glassmorphism Floating Bottom Control Dock
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(StageDockFill)
                    .border(1.dp, StageGlassBorder, RoundedCornerShape(32.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Mic button
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable {
                            if (!micPermGranted) {
                                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            } else {
                                micEnabled = !micEnabled
                            }
                        }
                        .testTag("live_mic_toggle")
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(
                                if (micEnabled) {
                                    Brush.linearGradient(listOf(StageAccentViolet, StageAccentCyan))
                                } else {
                                    Brush.linearGradient(listOf(Color(0xFF9362FA), Color(0xFF6D28D9)))
                                }
                            )
                            .border(1.dp, Color(0x66FFFFFF), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (micEnabled) Icons.Rounded.Mic else Icons.Rounded.MicOff,
                            contentDescription = "Toggle microphone",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Text("Mic", style = MaterialTheme.typography.labelSmall.copy(color = Color.White))
                }

                // Reactions trio pill
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable { showReactionBar = !showReactionBar }
                        .testTag("live_reactions_button")
                ) {
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color(0x33FFFFFF))
                            .border(1.dp, StageGlassBorder, RoundedCornerShape(24.dp))
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("😂❤️👏", fontSize = 15.sp)
                    }
                    Spacer(Modifier.height(2.dp))
                    Text("Reactions", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xCCFFFFFF)))
                }

                // Prominent Red Leave Button
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable {
                            if (canModerate && session.status == "LIVE") onEndSession()
                            onBack()
                        }
                        .testTag("live_leave_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.linearGradient(listOf(Color(0xFFFB7185), StageLiveCoral))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ExitToApp,
                            contentDescription = if (canModerate && session.status == "LIVE") "End session" else "Leave session",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        if (canModerate && session.status == "LIVE") "End" else "Leave",
                        style = MaterialTheme.typography.labelSmall.copy(color = Color.White)
                    )
                }

                // Raise Hand
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable {
                            handRaised = !handRaised
                            if (handRaised) emitReaction("✋")
                        }
                        .testTag("live_raise_hand_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(if (handRaised) Color(0x4DF59E0B) else Color.Transparent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FrontHand,
                            contentDescription = "Raise hand",
                            tint = if (handRaised) Color(0xFFFBBF24) else Color(0xE6FFFFFF),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Text("Raise Hand", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xCCFFFFFF)))
                }

                // People button with badge
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable { showPeopleSheet = true }
                        .testTag("live_people_button")
                ) {
                    Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Groups,
                            contentDescription = "Participants",
                            tint = Color(0xE6FFFFFF),
                            modifier = Modifier.size(26.dp)
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(y = 2.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF4C3E7A))
                                .padding(horizontal = 5.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = formatCompactCount(participants.size),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color.White,
                                    fontSize = 8.sp
                                )
                            )
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Text("People", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xCCFFFFFF)))
                }
            }
        }
    }

    // Live Chat Composer Sheet
    if (showChatComposer) {
        ModalBottomSheet(
            onDismissRequest = { showChatComposer = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Color(0xFF171033)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Live Room Chat", style = MaterialTheme.typography.titleMedium.copy(color = Color.White))
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(liveChat, key = { it.id }) { line ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0x33FFFFFF))
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GradientAvatarCircle(name = line.author, size = 24.dp, ringColors = listOf(line.accent, StageAccentViolet), showMicBadge = false)
                            Text(line.author, style = MaterialTheme.typography.labelMedium.copy(color = Color.White))
                            Text(line.message, style = MaterialTheme.typography.bodySmall.copy(color = Color(0xD9FFFFFF)))
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = chatDraft,
                        onValueChange = { chatDraft = it },
                        placeholder = { Text("Say something to the room...") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = {
                            if (chatDraft.isNotBlank()) {
                                liveChat.add(LiveChatLine("msg-${System.nanoTime()}", currentUser.username.ifBlank { shortDisplayName(currentUser.fullName) }, chatDraft.trim(), StageAccentCyan))
                                chatDraft = ""
                            }
                        }
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send live message", tint = StageAccentCyan)
                    }
                }
            }
        }
    }

    // Participants & Moderation Sheet
    if (showPeopleSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPeopleSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Color(0xFF171033)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(420.dp)
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("In This Room (${participants.size})", style = MaterialTheme.typography.titleMedium.copy(color = Color.White))
                        OutlinedButton(onClick = {
                            showPeopleSheet = false
                            showNotesDialog = true
                        }) {
                            Text("Notes")
                        }
                    }
                    Text(
                        text = "Room live · Encrypted audio channel ready",
                        style = MaterialTheme.typography.labelSmall.copy(color = Color(0xAA94A3B8))
                    )
                }
                items(participants, key = { it.userId }) { p ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0x28FFFFFF))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GradientAvatarCircle(
                            name = p.name,
                            size = 38.dp,
                            ringColors = RingPalettes[abs(p.name.hashCode()) % RingPalettes.size],
                            isMuted = p.isMuted
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(p.name, style = MaterialTheme.typography.titleSmall.copy(color = Color.White))
                            Text(
                                text = if (p.handRaised) "Raised hand · waiting to speak" else p.role.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (p.handRaised) Color(0xFFFBBF24) else Color(0xAAB8C1E0)
                                )
                            )
                        }
                        if (p.handRaised && canModerate) {
                            Button(
                                onClick = {
                                    val idx = participants.indexOfFirst { it.userId == p.userId }
                                    if (idx >= 0) {
                                        participants[idx] = p.copy(role = "speaker", handRaised = false, isMuted = true)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = StageAccentViolet)
                            ) {
                                Text("Approve", style = MaterialTheme.typography.labelSmall)
                            }
                        } else {
                            NexusBadge(
                                label = p.role.uppercase(),
                                color = if (p.role == "host") Color(0xFFFBBF24) else StageAccentCyan,
                                containerColor = Color(0x33FFFFFF)
                            )
                        }
                    }
                }
            }
        }
    }

    // Shared Notes Dialog
    if (showNotesDialog) {
        AlertDialog(
            onDismissRequest = { showNotesDialog = false },
            title = { Text("Shared Session Notes") },
            text = {
                OutlinedTextField(
                    value = notesDraft,
                    onValueChange = { notesDraft = it },
                    minLines = 5,
                    placeholder = { Text("Capture decisions, links, and action items...") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    onSaveNotes(notesDraft)
                    showNotesDialog = false
                }) { Text("Save Notes") }
            },
            dismissButton = {
                OutlinedButton(onClick = { showNotesDialog = false }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun ActiveSpeakerSpotlight(
    participant: LiveParticipantUi,
    wavePhase: Float,
    isLive: Boolean
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(146.dp),
            contentAlignment = Alignment.Center
        ) {
            // Animated audio waveform + double glowing hexagonal frame
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val hexRadius = 56.dp.toPx()

                // Left & right symmetric waveform bars
                val barCount = 15
                val barSpacing = 7.dp.toPx()
                val startOffset = hexRadius + 16.dp.toPx()
                val maxBarHalfHeight = 32.dp.toPx()

                for (i in 0 until barCount) {
                    val distFactor = 1f - (i.toFloat() / barCount) * 0.72f
                    val osc = if (isLive) {
                        (sin(wavePhase + i * 0.55f) * 0.45f + 0.55f).toFloat()
                    } else 0.25f
                    val halfH = (4.dp.toPx() + maxBarHalfHeight * distFactor * osc)
                    val barColor = Brush.verticalGradient(
                        colors = listOf(Color(0xFF38BDF8), Color(0xFF9362FA), Color(0xFFEC4899))
                    )
                    val rightX = cx + startOffset + i * barSpacing
                    val leftX = cx - startOffset - i * barSpacing
                    if (rightX < size.width - 8.dp.toPx()) {
                        drawRoundRect(
                            brush = barColor,
                            topLeft = Offset(rightX - 1.5.dp.toPx(), cy - halfH),
                            size = Size(3.dp.toPx(), halfH * 2f),
                            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
                            alpha = 0.85f * distFactor
                        )
                    }
                    if (leftX > 8.dp.toPx()) {
                        drawRoundRect(
                            brush = barColor,
                            topLeft = Offset(leftX - 1.5.dp.toPx(), cy - halfH),
                            size = Size(3.dp.toPx(), halfH * 2f),
                            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
                            alpha = 0.85f * distFactor
                        )
                    }
                }

                // Outer faint hexagon
                val outerPath = hexagonPath(cx, cy, hexRadius + 9.dp.toPx())
                drawPath(
                    path = outerPath,
                    color = Color(0x55A78BFA),
                    style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
                )

                // Inner crisp glowing hexagon
                val innerPath = hexagonPath(cx, cy, hexRadius)
                drawPath(
                    path = innerPath,
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF38BDF8), Color(0xFFFFFFFF), Color(0xFFA78BFA)),
                        start = Offset(cx - hexRadius, cy - hexRadius),
                        end = Offset(cx + hexRadius, cy + hexRadius)
                    ),
                    style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // Center Avatar inside the hexagon + overlapping mic pill
            Box(contentAlignment = Alignment.Center) {
                GradientAvatarCircle(
                    name = participant.name,
                    size = 86.dp,
                    ringColors = listOf(Color(0xFF38BDF8), Color(0xFF8B5CF6)),
                    showMicBadge = false
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = 2.dp, y = (-2).dp)
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(2.dp, Color(0xFF23134B), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (participant.isMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                        contentDescription = null,
                        tint = if (participant.isMuted) Color(0xFF64748B) else Color(0xFF4C1D95),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(4.dp))
        Text(
            text = shortDisplayName(participant.name),
            style = MaterialTheme.typography.titleMedium.copy(
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )
        )
        Text(
            text = if (participant.isMuted) "MUTED" else "SPEAKING",
            style = MaterialTheme.typography.labelSmall.copy(
                color = if (participant.isMuted) Color(0x99FFFFFF) else Color(0xFFE9D5FF),
                letterSpacing = 1.6.sp,
                fontWeight = FontWeight.SemiBold
            )
        )
    }
}

private fun hexagonPath(cx: Float, cy: Float, radius: Float): Path {
    return Path().apply {
        for (i in 0 until 6) {
            val angleDeg = 60.0 * i
            val angleRad = Math.toRadians(angleDeg)
            val x = (cx + radius * cos(angleRad)).toFloat()
            val y = (cy + radius * sin(angleRad)).toFloat()
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
}

@Composable
private fun SpeakerGridItem(
    participant: LiveParticipantUi,
    ringColors: List<Color>,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        GradientAvatarCircle(
            name = participant.name,
            size = 52.dp,
            ringColors = ringColors,
            showMicBadge = true,
            isMuted = participant.isMuted,
            handRaised = participant.handRaised,
            isHighlighted = isSelected
        )
        Text(
            text = shortDisplayName(participant.name),
            style = MaterialTheme.typography.labelSmall.copy(
                color = Color.White,
                fontSize = 10.5.sp
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun GradientAvatarCircle(
    name: String,
    size: Dp,
    ringColors: List<Color>,
    showMicBadge: Boolean = true,
    isMuted: Boolean = true,
    handRaised: Boolean = false,
    isHighlighted: Boolean = false
) {
    val avatarRes = remember(name) { resolveMemberAvatarRes(name) }
    val initials = remember(name) {
        name.trim().split(" ").filter { it.isNotBlank() }.take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifBlank { "NL" }
    }
    Box(modifier = Modifier.size(size), contentAlignment = Alignment.Center) {
        Surface(
            modifier = Modifier.size(size),
            shape = CircleShape,
            color = Color(0xFF1A1438),
            border = BorderStroke(
                width = if (isHighlighted) 3.dp else 2.2.dp,
                brush = Brush.linearGradient(ringColors)
            )
        ) {
            if (avatarRes != null) {
                Image(
                    painter = painterResource(id = avatarRes),
                    contentDescription = name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(2.dp)
                        .clip(CircleShape)
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    ringColors.first().copy(alpha = 0.42f),
                                    Color(0xFF171133)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials,
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = Color.White,
                            fontSize = (size.value * 0.34f).sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
        if (showMicBadge) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size((size.value * 0.36f).coerceIn(16f, 20f).dp)
                    .clip(CircleShape)
                    .background(if (handRaised) Color(0xFFFBBF24) else Color.White)
                    .border(1.5.dp, Color(0xFF1A1238), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when {
                        handRaised -> Icons.Rounded.FrontHand
                        isMuted -> Icons.Rounded.MicOff
                        else -> Icons.Rounded.Mic
                    },
                    contentDescription = null,
                    tint = if (handRaised) Color(0xFF1A1238) else if (isMuted) Color(0xFF64748B) else Color(0xFF5B21B6),
                    modifier = Modifier.size(10.dp)
                )
            }
        }
    }
}

@Composable
private fun StatCounter(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = Color(0xAAB8C1E0),
                fontSize = 9.5.sp
            )
        )
    }
}

private fun shortDisplayName(fullName: String): String {
    val parts = fullName.trim().split(" ").filter { it.isNotBlank() }
    return if (parts.size >= 2) "${parts[0]} ${parts[1].first()}." else fullName
}

private fun formatCompactCount(count: Int): String = when {
    count >= 1000 -> "${"%.1f".format(count / 1000f)}k"
    else -> count.toString()
}
