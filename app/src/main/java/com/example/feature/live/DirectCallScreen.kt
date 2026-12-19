package com.example.feature.live

import android.Manifest
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.VideocamOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.database.MemberEntity
import com.example.core.designsystem.CameraPreviewBox
import com.example.core.designsystem.CosmicBgBottom
import com.example.core.designsystem.CosmicBgMid
import com.example.core.designsystem.CosmicBgTop
import com.example.core.designsystem.CosmicCoral
import com.example.core.designsystem.CosmicCyan
import com.example.core.designsystem.CosmicDockFill
import com.example.core.designsystem.CosmicGlassBorder
import com.example.core.designsystem.CosmicMint
import com.example.core.designsystem.CosmicPink
import com.example.core.designsystem.CosmicViolet
import com.example.core.designsystem.NexusGradientAvatar
import com.example.core.designsystem.hasPermission
import kotlinx.coroutines.delay

@Composable
fun DirectCallScreen(
    peer: MemberEntity,
    currentUser: MemberEntity,
    initialVideo: Boolean,
    onEndCall: (isVideo: Boolean, durationSeconds: Int) -> Unit
) {
    val context = LocalContext.current
    var micGranted by remember { mutableStateOf(hasPermission(context, Manifest.permission.RECORD_AUDIO)) }
    var camGranted by remember { mutableStateOf(hasPermission(context, Manifest.permission.CAMERA)) }

    var isVideo by remember { mutableStateOf(initialVideo) }
    var micEnabled by remember { mutableStateOf(micGranted) }
    var speakerOn by remember { mutableStateOf(initialVideo) }
    var useFrontCamera by remember { mutableStateOf(true) }
    var isConnected by remember { mutableStateOf(false) }
    var elapsedSec by remember { mutableIntStateOf(0) }

    val endAndExit = {
        onEndCall(isVideo, elapsedSec)
    }
    BackHandler { endAndExit() }

    val permsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val newMic = result[Manifest.permission.RECORD_AUDIO] ?: micGranted
        val newCam = result[Manifest.permission.CAMERA] ?: camGranted
        micGranted = newMic
        camGranted = newCam
        if (newMic) micEnabled = true
        if (initialVideo && newCam) isVideo = true
    }

    LaunchedEffect(Unit) {
        val needed = buildList {
            if (!micGranted) add(Manifest.permission.RECORD_AUDIO)
            if (initialVideo && !camGranted) add(Manifest.permission.CAMERA)
        }
        if (needed.isNotEmpty()) {
            permsLauncher.launch(needed.toTypedArray())
        }
        delay(1400)
        isConnected = true
        while (true) {
            delay(1000)
            elapsedSec++
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "call_pulse")
    val pulseRadius by pulseTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    val timerText = if (!isConnected) "Calling…" else "%02d:%02d".format(elapsedSec / 60, elapsedSec % 60)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(CosmicBgTop, CosmicBgMid, CosmicBgBottom)))
    ) {
        // Real CameraX background or ambient calling canvas
        if (isVideo && camGranted) {
            CameraPreviewBox(
                useFrontCamera = useFrontCamera,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xBB0A081E), Color(0x330A081E), Color(0xCC0A081E))
                        )
                    )
            )
        } else {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width * 0.5f, size.height * 0.42f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(CosmicViolet.copy(alpha = 0.42f), Color.Transparent),
                        center = center,
                        radius = size.width * 0.58f * pulseRadius
                    ),
                    center = center,
                    radius = size.width * 0.58f * pulseRadius
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0x550F0B24),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CosmicGlassBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(if (isConnected) CosmicMint else CosmicCyan)
                        )
                        Text(
                            text = if (isVideo) "1:1 Video Call" else "1:1 Voice Call",
                            style = MaterialTheme.typography.labelSmall.copy(color = Color.White, fontWeight = FontWeight.SemiBold)
                        )
                    }
                }
                if (isVideo && camGranted) {
                    IconButton(
                        onClick = { useFrontCamera = !useFrontCamera },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0x550F0B24))
                            .border(1.dp, CosmicGlassBorder, CircleShape)
                            .testTag("direct_call_flip_camera")
                    ) {
                        Icon(Icons.Rounded.Cameraswitch, contentDescription = "Switch camera", tint = Color.White)
                    }
                } else {
                    Spacer(Modifier.size(48.dp))
                }
            }

            // Center Peer Identity
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (!isConnected) {
                        Box(
                            modifier = Modifier
                                .size((138 * pulseRadius).dp)
                                .clip(CircleShape)
                                .border(2.dp, CosmicCyan.copy(alpha = 0.45f), CircleShape)
                        )
                    }
                    NexusGradientAvatar(
                        name = peer.username.ifBlank { peer.fullName },
                        size = 112.dp,
                        isSpeaking = isConnected && !isVideo,
                        ringColors = listOf(CosmicCyan, CosmicViolet, CosmicPink)
                    )
                }
                Text(
                    text = peer.fullName,
                    style = MaterialTheme.typography.headlineSmall.copy(color = Color.White, fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "@${peer.username} · ${peer.role.replaceFirstChar { it.uppercase() }}",
                    style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFCBD5E1))
                )
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0x440A081E),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CosmicGlassBorder)
                ) {
                    Text(
                        text = timerText,
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = if (isConnected) CosmicMint else Color.White,
                            letterSpacing = 0.6.sp
                        ),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
                if (isVideo && !camGranted) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0x88211442),
                        modifier = Modifier.clickable {
                            permsLauncher.launch(arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO))
                        }
                    ) {
                        Text(
                            text = "Tap to allow camera access",
                            style = MaterialTheme.typography.labelSmall.copy(color = CosmicCyan, fontWeight = FontWeight.SemiBold),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            // Bottom Control Dock
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(30.dp))
                        .background(CosmicDockFill)
                        .border(1.dp, CosmicGlassBorder, RoundedCornerShape(30.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CallCircleControl(
                        icon = if (micEnabled) Icons.Rounded.Mic else Icons.Rounded.MicOff,
                        label = if (micEnabled) "Mute" else "Unmute",
                        active = micEnabled,
                        onClick = {
                            if (!micGranted) permsLauncher.launch(arrayOf(Manifest.permission.RECORD_AUDIO))
                            else micEnabled = !micEnabled
                        },
                        testTag = "direct_call_mic_toggle"
                    )
                    CallCircleControl(
                        icon = if (isVideo) Icons.Rounded.Videocam else Icons.Rounded.VideocamOff,
                        label = if (isVideo) "Video" else "Audio",
                        active = isVideo,
                        onClick = {
                            if (!isVideo && !camGranted) {
                                permsLauncher.launch(arrayOf(Manifest.permission.CAMERA))
                            }
                            isVideo = !isVideo
                        },
                        testTag = "direct_call_video_toggle"
                    )
                    CallCircleControl(
                        icon = if (speakerOn) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                        label = "Speaker",
                        active = speakerOn,
                        onClick = { speakerOn = !speakerOn }
                    )
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable(onClick = endAndExit)
                            .testTag("direct_call_end_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(Color(0xFFFB7185), CosmicCoral))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.CallEnd, contentDescription = "End call", tint = Color.White, modifier = Modifier.size(26.dp))
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("End", style = MaterialTheme.typography.labelSmall.copy(color = Color.White, fontSize = 10.sp))
                    }
                }
                Text(
                    text = "Call logs automatically to DM with @${peer.username} · ${currentUser.username}",
                    style = MaterialTheme.typography.labelSmall.copy(color = Color(0xAAFFFFFF), fontSize = 10.sp)
                )
            }
        }
    }
}

@Composable
private fun CallCircleControl(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    testTag: String? = null
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(
                    if (active) Brush.linearGradient(listOf(CosmicViolet, CosmicCyan))
                    else Brush.linearGradient(listOf(Color(0x33FFFFFF), Color(0x1EFFFFFF)))
                )
                .border(1.dp, if (active) Color(0x99FFFFFF) else CosmicGlassBorder, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.height(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall.copy(color = Color(0xDDFFFFFF), fontSize = 10.sp))
    }
}
