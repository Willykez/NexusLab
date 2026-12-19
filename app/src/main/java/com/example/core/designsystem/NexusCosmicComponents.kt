package com.example.core.designsystem

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.NexusTheme
import kotlin.math.abs

// Shared Cosmic Accent Constants (preserved for explicit gradient / dark live stage usage)
val CosmicBgTop = Color(0xFF0A081D)
val CosmicBgMid = Color(0xFF151133)
val CosmicBgBottom = Color(0xFF0C0A1E)
val CosmicViolet = Color(0xFF7C5CFC)
val CosmicCyan = Color(0xFF0EA5E9)
val CosmicPink = Color(0xFFEC4899)
val CosmicMint = Color(0xFF10B981)
val CosmicCoral = Color(0xFFF43F5E)
val CosmicAmber = Color(0xFFF59E0B)
val CosmicGlassSurface = Color(0xB8181336)
val CosmicGlassElevated = Color(0xCC221A48)
val CosmicGlassBorder = Color(0x30FFFFFF)
val CosmicDockFill = Color(0xDF181238)

val CosmicRingPalettes = listOf(
    listOf(Color(0xFF38BDF8), Color(0xFF8B5CF6)),
    listOf(Color(0xFFF59E0B), Color(0xFFEC4899)),
    listOf(Color(0xFF34D399), Color(0xFF06B6D4)),
    listOf(Color(0xFFA78BFA), Color(0xFF6366F1)),
    listOf(Color(0xFFFB7185), Color(0xFFF97316)),
    listOf(Color(0xFFEC4899), Color(0xFF8B5CF6)),
    listOf(Color(0xFF60A5FA), Color(0xFF34D399)),
    listOf(Color(0xFF2DD4BF), Color(0xFF818CF8))
)

/**
 * Adaptive atmospheric backdrop for both dark (cosmic indigo) and light (luminous sky-lavender) themes.
 */
@Composable
fun NexusCosmicBackground(
    modifier: Modifier = Modifier,
    darkTheme: Boolean = NexusTheme.colors.isDark,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = NexusTheme.colors
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(colors.bgTop, colors.bgMid, colors.bgBottom)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (darkTheme) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x387C3AED), Color.Transparent),
                        center = Offset(size.width * 0.85f, size.height * 0.12f),
                        radius = size.width * 0.68f
                    ),
                    center = Offset(size.width * 0.85f, size.height * 0.12f),
                    radius = size.width * 0.68f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x260EA5E9), Color.Transparent),
                        center = Offset(size.width * 0.10f, size.height * 0.45f),
                        radius = size.width * 0.58f
                    ),
                    center = Offset(size.width * 0.10f, size.height * 0.45f),
                    radius = size.width * 0.58f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x22EC4899), Color.Transparent),
                        center = Offset(size.width * 0.82f, size.height * 0.85f),
                        radius = size.width * 0.52f
                    ),
                    center = Offset(size.width * 0.82f, size.height * 0.85f),
                    radius = size.width * 0.52f
                )
            } else {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x247C5CFC), Color.Transparent),
                        center = Offset(size.width * 0.88f, size.height * 0.08f),
                        radius = size.width * 0.72f
                    ),
                    center = Offset(size.width * 0.88f, size.height * 0.08f),
                    radius = size.width * 0.72f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x1F0EA5E9), Color.Transparent),
                        center = Offset(size.width * 0.08f, size.height * 0.42f),
                        radius = size.width * 0.62f
                    ),
                    center = Offset(size.width * 0.08f, size.height * 0.42f),
                    radius = size.width * 0.62f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x16EC4899), Color.Transparent),
                        center = Offset(size.width * 0.82f, size.height * 0.88f),
                        radius = size.width * 0.55f
                    ),
                    center = Offset(size.width * 0.82f, size.height * 0.88f),
                    radius = size.width * 0.55f
                )
            }
        }
        content()
    }
}

@Composable
fun NexusGlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    borderColor: Color? = null,
    containerColor: Color? = null,
    cornerRadius: Dp = 18.dp,
    contentPadding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val nc = NexusTheme.colors
    val fill = containerColor ?: nc.glassSurface
    val stroke = borderColor ?: nc.glassBorder

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(fill)
            .border(BorderStroke(1.dp, stroke), shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun NexusGradientAvatar(
    name: String,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    ringColors: List<Color>? = null,
    isOnline: Boolean = false,
    isSpeaking: Boolean = false
) {
    val nc = NexusTheme.colors
    val palette = ringColors ?: CosmicRingPalettes[abs(name.hashCode()) % CosmicRingPalettes.size]
    val photoRes = remember(name) { resolveMemberAvatarRes(name) }
    val initials = remember(name) {
        name.trim().split(" ").filter { it.isNotBlank() }.take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifBlank { "NL" }
    }

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Surface(
            modifier = Modifier.size(size),
            shape = CircleShape,
            color = if (nc.isDark) Color(0xFF171230) else Color(0xFFF1F5F9),
            border = BorderStroke(
                width = if (isSpeaking) 2.8.dp else 2.dp,
                brush = Brush.linearGradient(palette)
            )
        ) {
            if (photoRes != null) {
                Image(
                    painter = painterResource(id = photoRes),
                    contentDescription = "$name profile photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(if (isSpeaking) 2.dp else 1.5.dp)
                        .clip(CircleShape)
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                colors = if (nc.isDark) {
                                    listOf(palette.first().copy(alpha = 0.40f), Color(0xFF140F2A))
                                } else {
                                    listOf(palette.first().copy(alpha = 0.25f), palette.last().copy(alpha = 0.14f))
                                }
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials,
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = if (nc.isDark) Color.White else MaterialTheme.colorScheme.onBackground,
                            fontSize = (size.value * 0.34f).sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                }
            }
        }
        if (isOnline) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(11.dp)
                    .clip(CircleShape)
                    .background(if (nc.isDark) Color(0xFF110D26) else Color.White)
                    .padding(2.dp)
                    .clip(CircleShape)
                    .background(CosmicMint)
            )
        }
    }
}

@Composable
fun NexusAvatarStack(
    names: List<String>,
    modifier: Modifier = Modifier,
    avatarSize: Dp = 26.dp,
    maxVisible: Int = 4
) {
    val nc = NexusTheme.colors
    val shown = names.take(maxVisible)
    val extra = (names.size - maxVisible).coerceAtLeast(0)
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        shown.forEachIndexed { idx, name ->
            Box(modifier = Modifier.offset(x = (-idx * 8).dp)) {
                NexusGradientAvatar(name = name, size = avatarSize)
            }
        }
        if (extra > 0) {
            Box(
                modifier = Modifier
                    .offset(x = (-shown.size * 8).dp)
                    .size(avatarSize)
                    .clip(CircleShape)
                    .background(if (nc.isDark) Color(0xFF2B2154) else nc.violetMuted)
                    .border(1.5.dp, nc.glassBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "+$extra",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = if (nc.isDark) Color.White else nc.accentViolet,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}

@Composable
fun NexusGlassActionTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    gradient: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val nc = NexusTheme.colors
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(nc.glassSurface)
            .border(1.dp, nc.glassBorder, shape)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(Brush.linearGradient(gradient)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
        }
        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
fun NexusGradientPillButton(
    label: String,
    icon: ImageVector? = null,
    colors: List<Color> = listOf(CosmicViolet, CosmicCyan),
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(colors))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
            Spacer(Modifier.padding(horizontal = 3.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                color = Color.White,
                fontWeight = FontWeight.SemiBold
            ),
            maxLines = 1
        )
    }
}
