package com.example.core.designsystem

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CodeBgDark
import com.example.ui.theme.CodeComment
import com.example.ui.theme.CodeKeyword
import com.example.ui.theme.CodeNumber
import com.example.ui.theme.CodeString
import com.example.ui.theme.CodeTextStyle
import com.example.ui.theme.CodeType
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NexusAmber
import com.example.ui.theme.NexusAmberMuted
import com.example.ui.theme.NexusMint
import com.example.ui.theme.NexusMintMuted
import com.example.ui.theme.NexusPrimary
import com.example.ui.theme.NexusPrimaryMuted
import com.example.ui.theme.NexusRose
import com.example.ui.theme.NexusRoseMuted
import com.example.ui.theme.NexusTheme
import kotlinx.coroutines.delay

@Composable
fun NexusCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    borderColor: Color = MaterialTheme.colorScheme.outlineVariant,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = MaterialTheme.shapes.medium
    val baseModifier = modifier
        .fillMaxWidth()
        .clip(shape)
        .background(containerColor)
        .border(BorderStroke(1.dp, borderColor), shape)
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)

    Column(
        modifier = baseModifier.padding(16.dp),
        content = content
    )
}

@Composable
fun NexusAvatar(
    name: String,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    accentColor: Color? = null,
    isOnline: Boolean = false,
    isSpeaking: Boolean = false
) {
    val initials = remember(name) {
        name.trim()
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifBlank { "NL" }
    }
    val photoRes = remember(name) { resolveMemberAvatarRes(name) }
    val palette = listOf(
        Color(0xFF4F5FD5),
        Color(0xFF0EA5E9),
        Color(0xFF10B981),
        Color(0xFF8B5CF6),
        Color(0xFFF59E0B),
        Color(0xFFEC4899)
    )
    val bgColor = accentColor ?: palette[kotlin.math.abs(name.hashCode()) % palette.size]

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        if (isSpeaking) {
            Box(
                modifier = Modifier
                    .size(size)
                    .border(2.5.dp, NexusMint, CircleShape)
            )
        }
        if (photoRes != null) {
            androidx.compose.foundation.Image(
                painter = androidx.compose.ui.res.painterResource(id = photoRes),
                contentDescription = "$name profile photo",
                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                modifier = Modifier
                    .size(if (isSpeaking) size - 6.dp else size)
                    .clip(CircleShape)
                    .border(1.5.dp, bgColor.copy(alpha = 0.75f), CircleShape)
            )
        } else {
            Box(
                modifier = Modifier
                    .size(if (isSpeaking) size - 6.dp else size)
                    .clip(CircleShape)
                    .background(bgColor.copy(alpha = 0.22f))
                    .border(1.dp, bgColor.copy(alpha = 0.65f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initials,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = (size.value * 0.34f).sp,
                        color = bgColor
                    ),
                    maxLines = 1
                )
            }
        }
        if (isOnline) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(11.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(2.dp)
                    .clip(CircleShape)
                    .background(NexusMint)
            )
        }
    }
}

@Composable
fun NexusBadge(
    label: String,
    modifier: Modifier = Modifier,
    color: Color = NexusTheme.colors.accentViolet,
    containerColor: Color = NexusTheme.colors.violetMuted,
    icon: ImageVector? = null
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(containerColor)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(12.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = color,
                fontWeight = FontWeight.Medium
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun NexusRoleBadge(role: String, modifier: Modifier = Modifier) {
    val nc = NexusTheme.colors
    val (label, color, bg) = when (role.lowercase()) {
        "owner" -> Triple("OWNER", nc.accentAmber, nc.amberMuted)
        "admin" -> Triple("ADMIN", nc.accentViolet, nc.violetMuted)
        "moderator" -> Triple("MOD", nc.accentCyan, nc.cyanMuted)
        else -> Triple("MEMBER", MaterialTheme.colorScheme.onSurfaceVariant, MaterialTheme.colorScheme.surfaceVariant)
    }
    NexusBadge(label = label, color = color, containerColor = bg, modifier = modifier)
}

@Composable
fun NexusSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        if (actionLabel != null && onAction != null) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelLarge.copy(color = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onAction)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
fun NexusLocalStatusPill(
    pendingCount: Int = 0,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val nc = NexusTheme.colors
    val label = if (pendingCount > 0) {
        "Offline · $pendingCount queued"
    } else {
        "Local · Sync ready"
    }
    val tint = if (pendingCount > 0) nc.accentAmber else nc.accentMint
    val bg = if (pendingCount > 0) nc.amberMuted else nc.mintMuted

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .border(1.dp, tint.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
            .then(if (onClick != null) Modifier.minimumInteractiveComponentSize().clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = Icons.Outlined.CloudOff,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(color = tint),
            maxLines = 1
        )
    }
}

@Composable
fun NexusEmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun NexusCodeBlock(
    code: String,
    language: String = "kotlin",
    modifier: Modifier = Modifier,
    title: String? = null
) {
    val context = LocalContext.current
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1800)
            copied = false
        }
    }

    val highlighted = remember(code, language) { highlightCode(code) }
    val copyCd = stringResource(R.string.cd_copy_code)

    val nc = NexusTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(nc.codeBg)
            .border(1.dp, nc.codeBorder, RoundedCornerShape(12.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF101727))
                .padding(start = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Terminal,
                    contentDescription = null,
                    tint = CodeType,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = (title ?: language).uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color(0xFF94A3B8),
                        fontFamily = JetBrainsMonoFontFamily
                    )
                )
            }
            IconButton(
                onClick = {
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                    cm?.setPrimaryClip(ClipData.newPlainText("NexusLab Code", code))
                    copied = true
                },
                modifier = Modifier.semantics { contentDescription = copyCd }
            ) {
                Icon(
                    imageVector = if (copied) Icons.Rounded.Check else Icons.Outlined.ContentCopy,
                    contentDescription = copyCd,
                    tint = if (copied) NexusMint else Color(0xFF94A3B8),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(12.dp)
        ) {
            Text(
                text = highlighted,
                style = CodeTextStyle.copy(color = Color(0xFFE2E8F0))
            )
        }
    }
}

private val codeKeywords = setOf(
    "fun", "val", "var", "class", "interface", "sealed", "data", "object", "return",
    "if", "else", "when", "for", "while", "import", "package", "suspend", "private",
    "create", "table", "select", "from", "where", "exists", "join", "on", "policy",
    "enable", "row", "level", "security", "and", "or", "not", "null", "true", "false",
    "const", "export", "async", "await", "function", "type", "begin", "end", "returns"
)

private val codeTypes = setOf(
    "String", "Int", "Boolean", "Long", "Flow", "StateFlow", "List", "UUID", "NexusResult",
    "NexusError", "uuid", "text", "timestamptz", "jsonb", "boolean", "bigint", "smallint"
)

private fun highlightCode(code: String): AnnotatedString = buildAnnotatedString {
    val lines = code.lines()
    lines.forEachIndexed { lineIndex, line ->
        val trimmed = line.trimStart()
        if (trimmed.startsWith("//") || trimmed.startsWith("--") || trimmed.startsWith("#")) {
            pushStyle(SpanStyle(color = CodeComment))
            append(line)
            pop()
        } else {
            val tokenRegex = Regex("""("[^"]*"|'[^']*'|\b\d+\b|\b[A-Za-z_][A-Za-z0-9_]*\b)""")
            var cursor = 0
            tokenRegex.findAll(line).forEach { match ->
                if (match.range.first > cursor) {
                    append(line.substring(cursor, match.range.first))
                }
                val token = match.value
                val styleColor = when {
                    token.startsWith("\"") || token.startsWith("'") -> CodeString
                    token.all { it.isDigit() } -> CodeNumber
                    token.lowercase() in codeKeywords -> CodeKeyword
                    token in codeTypes -> CodeType
                    else -> null
                }
                if (styleColor != null) {
                    pushStyle(SpanStyle(color = styleColor))
                    append(token)
                    pop()
                } else {
                    append(token)
                }
                cursor = match.range.last + 1
            }
            if (cursor < line.length) {
                append(line.substring(cursor))
            }
        }
        if (lineIndex < lines.lastIndex) append("\n")
    }
}

@Composable
fun NexusLivePulseBadge(
    label: String = "LIVE",
    modifier: Modifier = Modifier
) {
    val nc = NexusTheme.colors
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(nc.coralMuted)
            .border(1.dp, nc.accentCoral.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
            .padding(horizontal = 7.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(nc.accentCoral)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = nc.accentCoral,
                fontWeight = FontWeight.SemiBold
            )
        )
    }
}

@Composable
fun NexusDividerText(
    label: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(MaterialTheme.colorScheme.outlineVariant)
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.width(10.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(MaterialTheme.colorScheme.outlineVariant)
        )
    }
}
