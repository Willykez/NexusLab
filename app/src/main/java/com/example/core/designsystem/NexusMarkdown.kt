package com.example.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NexusTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatRelativeTime(timestampMs: Long): String {
    val diff = (System.currentTimeMillis() - timestampMs).coerceAtLeast(0L)
    val mins = diff / 60_000L
    return when {
        mins < 1 -> "just now"
        mins < 60 -> "${mins}m ago"
        mins < 1440 -> "${mins / 60}h ago"
        else -> "${mins / 1440}d ago"
    }
}

fun formatScheduleTime(timestampMs: Long): String {
    val fmt = SimpleDateFormat("EEE, MMM d · HH:mm", Locale.getDefault())
    return fmt.format(Date(timestampMs))
}

fun formatClockTime(timestampMs: Long): String {
    val fmt = SimpleDateFormat("HH:mm", Locale.getDefault())
    return fmt.format(Date(timestampMs))
}

@Composable
fun NexusRichContent(
    text: String,
    modifier: Modifier = Modifier
) {
    val blocks = parseMarkdownBlocks(text)
    val nc = NexusTheme.colors
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        blocks.forEach { block ->
            when (block) {
                is MdBlock.Heading -> Text(
                    text = block.text,
                    style = MaterialTheme.typography.titleMedium.copy(color = MaterialTheme.colorScheme.onBackground),
                    modifier = Modifier.padding(top = 4.dp)
                )
                is MdBlock.Code -> NexusCodeBlock(code = block.code, language = block.language)
                is MdBlock.Callout -> Text(
                    text = formatInlineMarkdown(block.text, nc.accentViolet, nc.accentCyan),
                    style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (nc.isDark) 0.45f else 0.72f))
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                )
                is MdBlock.Paragraph -> Text(
                    text = formatInlineMarkdown(block.text, nc.accentViolet, nc.accentCyan),
                    style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface)
                )
            }
        }
    }
}

private sealed interface MdBlock {
    data class Heading(val text: String) : MdBlock
    data class Code(val language: String, val code: String) : MdBlock
    data class Callout(val text: String) : MdBlock
    data class Paragraph(val text: String) : MdBlock
}

private fun parseMarkdownBlocks(input: String): List<MdBlock> {
    val blocks = mutableListOf<MdBlock>()
    val lines = input.lines()
    var i = 0
    while (i < lines.size) {
        val line = lines[i]
        val trimmed = line.trim()
        when {
            trimmed.startsWith("```") -> {
                val lang = trimmed.removePrefix("```").trim().ifBlank { "text" }
                val codeLines = mutableListOf<String>()
                i++
                while (i < lines.size && !lines[i].trim().startsWith("```")) {
                    codeLines.add(lines[i])
                    i++
                }
                blocks.add(MdBlock.Code(lang, codeLines.joinToString("\n")))
            }
            trimmed.startsWith("## ") -> blocks.add(MdBlock.Heading(trimmed.removePrefix("## ").trim()))
            trimmed.startsWith("# ") -> blocks.add(MdBlock.Heading(trimmed.removePrefix("# ").trim()))
            trimmed.startsWith("> ") -> blocks.add(MdBlock.Callout(trimmed.removePrefix("> ").trim()))
            trimmed.isNotEmpty() -> {
                val paraLines = mutableListOf(line)
                while (i + 1 < lines.size) {
                    val next = lines[i + 1].trim()
                    if (next.isEmpty() || next.startsWith("```") || next.startsWith("#") || next.startsWith("> ")) break
                    paraLines.add(lines[++i])
                }
                blocks.add(MdBlock.Paragraph(paraLines.joinToString("\n")))
            }
        }
        i++
    }
    return blocks
}

private fun formatInlineMarkdown(
    text: String,
    boldColor: androidx.compose.ui.graphics.Color,
    codeColor: androidx.compose.ui.graphics.Color
): AnnotatedString = buildAnnotatedString {
    var i = 0
    while (i < text.length) {
        when {
            text.startsWith("**", i) -> {
                val end = text.indexOf("**", i + 2)
                if (end != -1) {
                    pushStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = boldColor))
                    append(text.substring(i + 2, end))
                    pop()
                    i = end + 2
                } else {
                    append(text[i++])
                }
            }
            text[i] == '`' -> {
                val end = text.indexOf('`', i + 1)
                if (end != -1) {
                    pushStyle(
                        SpanStyle(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 12.sp,
                            color = codeColor
                        )
                    )
                    append(text.substring(i + 1, end))
                    pop()
                    i = end + 1
                } else {
                    append(text[i++])
                }
            }
            else -> append(text[i++])
        }
    }
}
