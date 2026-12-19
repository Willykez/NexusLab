package com.example.feature.live

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.PresentToAll
import androidx.compose.material.icons.rounded.StopScreenShare
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.VideocamOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.core.data.NexusRepository
import com.example.core.database.LiveSessionEntity
import com.example.core.database.MemberEntity
import com.example.core.designsystem.CameraPreviewBox
import com.example.core.designsystem.CosmicAmber
import com.example.core.designsystem.CosmicBgBottom
import com.example.core.designsystem.CosmicBgMid
import com.example.core.designsystem.CosmicBgTop
import com.example.core.designsystem.CosmicCoral
import com.example.core.designsystem.CosmicCyan
import com.example.core.designsystem.CosmicDockFill
import com.example.core.designsystem.CosmicGlassBorder
import com.example.core.designsystem.CosmicMint
import com.example.core.designsystem.CosmicPink
import com.example.core.designsystem.CosmicRingPalettes
import com.example.core.designsystem.CosmicViolet
import com.example.core.designsystem.NexusGradientAvatar
import kotlinx.coroutines.delay

private data class VideoTileState(
    val id: String,
    val name: String,
    val role: String,
    val isSpeaking: Boolean = false,
    val isMuted: Boolean = true,
    val isCameraOn: Boolean = true,
    val bgTop: Color,
    val bgBottom: Color
)

private data class MeetingChatMsg(
    val id: String,
    val sender: String,
    val body: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoMeetingRoomScreen(
    session: LiveSessionEntity,
    currentUser: MemberEntity,
    members: List<MemberEntity> = emptyList(),
    canModerate: Boolean,
    onBack: () -> Unit,
    onEndSession: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    var micGranted by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED)
    }
    var camGranted by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }
    var micEnabled by remember { mutableStateOf(false) }
    var camEnabled by remember { mutableStateOf(camGranted) }
    var useFrontCamera by remember { mutableStateOf(true) }
    var selfInSpotlight by remember { mutableStateOf(false) }
    var screenSharing by remember { mutableStateOf(false) }
    var showReactionBar by remember { mutableStateOf(false) }
    var showChatSheet by remember { mutableStateOf(false) }
    var chatDraft by remember { mutableStateOf("") }
    var elapsedSec by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            elapsedSec++
        }
    }

    val micLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        micGranted = granted
        micEnabled = granted
    }
    val camLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        camGranted = granted
        camEnabled = granted
    }

    val bgPalette = remember {
        listOf(
            Color(0xFF2F1D6B) to Color(0xFF141131),
            Color(0xFF143554) to Color(0xFF0E1833),
            Color(0xFF3E1946) to Color(0xFF17102E),
            Color(0xFF1A3A3A) to Color(0xFF10192A)
        )
    }

    val tiles = remember(session.id, session.participantIdsCsv, members, currentUser.id) {
        val allowedIds = NexusRepository.parseCsv(session.participantIdsCsv).toSet()
        val remoteMembers = members.filter { m ->
            m.id != currentUser.id && (allowedIds.isEmpty() || m.id in allowedIds)
        }
        if (remoteMembers.isNotEmpty()) {
            remoteMembers.mapIndexed { idx, m ->
                val (top, bottom) = bgPalette[idx % bgPalette.size]
                VideoTileState(
                    id = m.id,
                    name = m.username.ifBlank { m.fullName },
                    role = m.role.replaceFirstChar { it.uppercase() },
                    isSpeaking = idx == 0,
                    isMuted = idx > 1,
                    isCameraOn = idx != 2,
                    bgTop = top,
                    bgBottom = bottom
                )
            }
        } else {
            listOf(
                VideoTileState(
                    "v-host",
                    session.hostName,
                    "Host",
                    isSpeaking = true,
                    isMuted = false,
                    bgTop = Color(0xFF2F1D6B),
                    bgBottom = Color(0xFF141131)
                )
            )
        }
    }

    var spotlightId by remember(session.id, tiles.size) { mutableStateOf(tiles.first().id) }
    val spotlight = tiles.firstOrNull { it.id == spotlightId } ?: tiles.first()
    val others = tiles.filter { it.id != spotlight.id }

    val meetingChat = remember(session.id) {
        mutableStateListOf(
            MeetingChatMsg("m1", "DIZAKI", "Sharing the updated layout diagram next."),
            MeetingChatMsg("m2", "MCHIBULA", "Audio focus stays stable across orientation changes!")
        )
    }
    val poppedReactions = remember { mutableStateListOf<Pair<Long, String>>() }

    LaunchedEffect(poppedReactions.size) {
        if (poppedReactions.isNotEmpty()) {
            delay(1500)
            if (poppedReactions.isNotEmpty()) poppedReactions.removeAt(0)
        }
    }

    val mm = elapsedSec / 60
    val ss = elapsedSec % 60
    val timerText = "%02d:%02d".format(mm, ss)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(CosmicBgTop, CosmicBgMid, CosmicBgBottom)))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x457C3AED), Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 0.25f),
                    radius = size.width * 0.72f
                ),
                center = Offset(size.width * 0.5f, size.height * 0.25f),
                radius = size.width * 0.72f
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0x2BFFFFFF))
                        .border(1.dp, CosmicGlassBorder, CircleShape)
                        .testTag("video_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = Color.White, modifier = Modifier.size(20.dp))
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f).padding(horizontal = 8.dp)) {
                    Text(
                        text = session.title,
                        style = MaterialTheme.typography.titleSmall.copy(color = Color.White, fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(CosmicCoral))
                        Text(
                            text = "HD Meeting · $timerText · ${if (camEnabled && camGranted) "Camera live" else "Audio ready"}",
                            style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFFB8C1E0))
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0x38FFFFFF))
                        .border(1.dp, CosmicGlassBorder, RoundedCornerShape(14.dp))
                        .padding(horizontal = 9.dp, vertical = 5.dp)
                ) {
                    Text("${tiles.size + 1}", style = MaterialTheme.typography.labelSmall.copy(color = Color.White, fontWeight = FontWeight.Bold))
                }
            }

            if (screenSharing) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0x3834D399))
                        .border(1.dp, CosmicMint.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.PresentToAll, contentDescription = null, tint = CosmicMint, modifier = Modifier.size(16.dp))
                        Text("You are presenting your screen (preview)", style = MaterialTheme.typography.labelSmall.copy(color = Color.White))
                    }
                    Text(
                        text = "Stop",
                        style = MaterialTheme.typography.labelSmall.copy(color = CosmicCoral, fontWeight = FontWeight.Bold),
                        modifier = Modifier.clickable { screenSharing = false }
                    )
                }
            }

            // Video Grid Area
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Hero Speaker / Screen Share / Self-Camera Spotlight Tile
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 11f)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Brush.linearGradient(listOf(spotlight.bgTop, spotlight.bgBottom)))
                        .border(
                            width = if (spotlight.isSpeaking || selfInSpotlight) 2.5.dp else 1.2.dp,
                            brush = Brush.linearGradient(listOf(CosmicCyan, CosmicViolet, CosmicPink)),
                            shape = RoundedCornerShape(22.dp)
                        )
                ) {
                    if (selfInSpotlight && camEnabled && camGranted) {
                        CameraPreviewBox(
                            useFrontCamera = useFrontCamera,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            NexusGradientAvatar(
                                name = if (selfInSpotlight) currentUser.username.ifBlank { currentUser.fullName } else spotlight.name,
                                size = 84.dp,
                                isSpeaking = spotlight.isSpeaking
                            )
                            Text(
                                text = when {
                                    screenSharing -> "Presenting Screen"
                                    selfInSpotlight -> "You (${currentUser.username})"
                                    else -> spotlight.name
                                },
                                style = MaterialTheme.typography.titleMedium.copy(color = Color.White, fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = if (selfInSpotlight) "SELF VIEW" else if (spotlight.isSpeaking) "ACTIVE SPEAKER" else spotlight.role.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFFD8B4FE), letterSpacing = 1.4.sp)
                            )
                        }
                    }

                    // Presenter chip
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0x660A081D))
                            .border(1.dp, CosmicGlassBorder, RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = when {
                                screenSharing -> "SCREEN SHARE"
                                selfInSpotlight -> "YOUR CAMERA"
                                else -> "SPOTLIGHT"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(color = CosmicMint, fontWeight = FontWeight.SemiBold)
                        )
                    }

                    // Camera switch button when camera is live
                    if (camEnabled && camGranted) {
                        IconButton(
                            onClick = { useFrontCamera = !useFrontCamera },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                                .clip(CircleShape)
                                .background(Color(0x660A081D))
                                .border(1.dp, CosmicGlassBorder, CircleShape)
                                .testTag("video_flip_camera")
                        ) {
                            Icon(Icons.Rounded.Cameraswitch, contentDescription = "Flip camera", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }

                    // Self-view Picture-in-Picture overlay (Real CameraX!) — tap to swap with spotlight
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(12.dp)
                            .width(90.dp)
                            .height(118.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Brush.verticalGradient(listOf(Color(0xFF281B57), Color(0xFF100C24))))
                            .border(1.5.dp, if (camEnabled && camGranted) CosmicCyan else CosmicGlassBorder, RoundedCornerShape(14.dp))
                            .clickable { selfInSpotlight = !selfInSpotlight },
                        contentAlignment = Alignment.Center
                    ) {
                        if (!selfInSpotlight && camEnabled && camGranted) {
                            CameraPreviewBox(
                                useFrontCamera = useFrontCamera,
                                compact = true,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .background(Color(0x880A081D))
                                    .padding(vertical = 3.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("You · Tap", style = MaterialTheme.typography.labelSmall.copy(color = Color.White, fontSize = 8.5.sp))
                            }
                        } else {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                NexusGradientAvatar(
                                    name = if (selfInSpotlight) spotlight.name else currentUser.username.ifBlank { currentUser.fullName },
                                    size = 38.dp
                                )
                                Text(
                                    if (selfInSpotlight) spotlight.name.substringBefore(" ") else "You",
                                    style = MaterialTheme.typography.labelSmall.copy(color = Color.White),
                                    maxLines = 1
                                )
                                Text(
                                    text = if (camEnabled && camGranted) "SWAP" else "CAM OFF",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (camEnabled && camGranted) CosmicMint else Color(0xFF94A3B8),
                                        fontSize = 8.sp
                                    )
                                )
                            }
                        }
                    }
                }

                // 2-Column Participant Gallery
                others.chunked(2).forEach { rowTiles ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowTiles.forEachIndexed { idx, tile ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1.15f)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(Brush.linearGradient(listOf(tile.bgTop, tile.bgBottom)))
                                    .border(1.dp, CosmicGlassBorder, RoundedCornerShape(18.dp))
                                    .clickable { spotlightId = tile.id }
                                    .padding(10.dp)
                            ) {
                                Column(
                                    modifier = Modifier.align(Alignment.Center),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    NexusGradientAvatar(
                                        name = tile.name,
                                        size = 50.dp,
                                        ringColors = CosmicRingPalettes[(idx + tile.name.length) % CosmicRingPalettes.size]
                                    )
                                    if (!tile.isCameraOn) {
                                        Text(
                                            text = "Camera off",
                                            style = MaterialTheme.typography.labelSmall.copy(color = Color(0xAAFFFFFF), fontSize = 9.sp)
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0x660A081D))
                                        .padding(horizontal = 7.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (tile.isMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                                        contentDescription = null,
                                        tint = if (tile.isMuted) Color(0xFF94A3B8) else CosmicMint,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Text(
                                        text = tile.name.substringBefore(" "),
                                        style = MaterialTheme.typography.labelSmall.copy(color = Color.White, fontSize = 10.sp),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                        if (rowTiles.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }

            // Floating emoji bursts
            if (poppedReactions.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    poppedReactions.forEach { (_, emoji) ->
                        Text(emoji, fontSize = 24.sp, modifier = Modifier.padding(horizontal = 4.dp))
                    }
                }
            }

            AnimatedVisibility(
                visible = showReactionBar,
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xCC211647))
                        .border(1.dp, CosmicGlassBorder, RoundedCornerShape(24.dp))
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    listOf("👍", "👏", "❤️", "😂", "🔥", "✋").forEach { emoji ->
                        Text(
                            text = emoji,
                            fontSize = 20.sp,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable {
                                    poppedReactions.add(System.nanoTime() to emoji)
                                    showReactionBar = false
                                }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Floating Glass Control Dock
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .clip(RoundedCornerShape(30.dp))
                    .background(CosmicDockFill)
                    .border(1.dp, CosmicGlassBorder, RoundedCornerShape(30.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                DockActionIcon(
                    icon = if (micEnabled) Icons.Rounded.Mic else Icons.Rounded.MicOff,
                    label = "Mic",
                    active = micEnabled,
                    activeColors = listOf(CosmicViolet, CosmicCyan),
                    onClick = {
                        if (!micGranted) micLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        else micEnabled = !micEnabled
                    },
                    testTag = "video_mic_toggle"
                )
                DockActionIcon(
                    icon = if (camEnabled) Icons.Rounded.Videocam else Icons.Rounded.VideocamOff,
                    label = "Video",
                    active = camEnabled,
                    activeColors = listOf(CosmicCyan, CosmicMint),
                    onClick = {
                        if (!camGranted) camLauncher.launch(Manifest.permission.CAMERA)
                        else camEnabled = !camEnabled
                    },
                    testTag = "video_cam_toggle"
                )
                DockActionIcon(
                    icon = if (screenSharing) Icons.Rounded.StopScreenShare else Icons.Rounded.PresentToAll,
                    label = "Share",
                    active = screenSharing,
                    activeColors = listOf(CosmicMint, CosmicCyan),
                    onClick = { screenSharing = !screenSharing }
                )
                DockActionIcon(
                    icon = Icons.AutoMirrored.Rounded.Chat,
                    label = "Chat",
                    active = showChatSheet,
                    activeColors = listOf(CosmicViolet, CosmicPink),
                    onClick = { showChatSheet = true },
                    badgeCount = meetingChat.size
                )
                // Reaction toggle
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable { showReactionBar = !showReactionBar }
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color(0x2EFFFFFF)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("👏", fontSize = 18.sp)
                    }
                    Text("React", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xCCFFFFFF), fontSize = 9.5.sp))
                }
                // Red Leave/End
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable {
                            if (canModerate && session.status == "LIVE") onEndSession()
                            onBack()
                        }
                        .testTag("video_leave_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Brush.linearGradient(listOf(Color(0xFFFB7185), CosmicCoral))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ExitToApp, contentDescription = "Leave meeting", tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                    Text(
                        if (canModerate && session.status == "LIVE") "End" else "Leave",
                        style = MaterialTheme.typography.labelSmall.copy(color = Color.White, fontSize = 9.5.sp)
                    )
                }
            }
        }
    }

    if (showChatSheet) {
        ModalBottomSheet(
            onDismissRequest = { showChatSheet = false },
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
                Text("Meeting Chat & Comments", style = MaterialTheme.typography.titleMedium.copy(color = Color.White))
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().height(210.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(meetingChat, key = { it.id }) { msg ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0x28FFFFFF))
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            NexusGradientAvatar(name = msg.sender, size = 28.dp)
                            Column {
                                Text(msg.sender, style = MaterialTheme.typography.labelMedium.copy(color = CosmicCyan))
                                Text(msg.body, style = MaterialTheme.typography.bodySmall.copy(color = Color.White))
                            }
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = chatDraft,
                        onValueChange = { chatDraft = it },
                        placeholder = { Text("Message everyone...") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = {
                        if (chatDraft.isNotBlank()) {
                            meetingChat.add(MeetingChatMsg("m-${System.nanoTime()}", currentUser.username.ifBlank { currentUser.fullName.substringBefore(" ") }, chatDraft.trim()))
                            chatDraft = ""
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send meeting message", tint = CosmicCyan)
                    }
                }
            }
        }
    }
}

@Composable
private fun DockActionIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean,
    activeColors: List<Color>,
    onClick: () -> Unit,
    badgeCount: Int = 0,
    testTag: String? = null
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .clickable(onClick = onClick)
    ) {
        Box(modifier = Modifier.size(44.dp), contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(if (active) Brush.linearGradient(activeColors) else Brush.linearGradient(listOf(Color(0x2EFFFFFF), Color(0x1EFFFFFF))))
                    .border(1.dp, if (active) Color(0x88FFFFFF) else CosmicGlassBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(20.dp))
            }
            if (badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 2.dp, y = (-2).dp)
                        .clip(CircleShape)
                        .background(CosmicAmber)
                        .padding(horizontal = 4.dp, vertical = 1.dp)
                ) {
                    Text("$badgeCount", style = MaterialTheme.typography.labelSmall.copy(color = Color.Black, fontSize = 8.sp, fontWeight = FontWeight.Bold))
                }
            }
        }
        Text(label, style = MaterialTheme.typography.labelSmall.copy(color = Color(0xCCFFFFFF), fontSize = 9.5.sp))
    }
}
