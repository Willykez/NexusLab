package com.example.feature.explore

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.database.ArticleEntity
import com.example.core.designsystem.NexusBadge
import com.example.core.designsystem.NexusEmptyState
import com.example.core.designsystem.NexusGlassCard
import com.example.core.designsystem.NexusGradientAvatar
import com.example.core.designsystem.formatRelativeTime
import com.example.ui.theme.NexusTheme

@Composable
internal fun ExploreKnowledgeTab(
    articles: List<ArticleEntity>,
    searchQuery: String,
    onOpenArticle: (ArticleEntity) -> Unit,
    onCommentArticle: (ArticleEntity) -> Unit
) {
    val nc = NexusTheme.colors
    var categoryFilter by remember { mutableStateOf("ALL") }
    val categories = remember(articles) {
        listOf("ALL") + articles.map { it.category }.distinct().sorted()
    }

    val filtered = remember(articles, searchQuery, categoryFilter) {
        articles.filter { art ->
            val matchesCat = categoryFilter == "ALL" || art.category.equals(categoryFilter, true)
            val matchesQuery = searchQuery.isBlank() ||
                art.title.contains(searchQuery, true) ||
                art.summary.contains(searchQuery, true) ||
                art.category.contains(searchQuery, true)
            matchesCat && matchesQuery
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.dp, nc.glassBorder, RoundedCornerShape(20.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_knowledge_cover),
                    contentDescription = stringResource(R.string.cd_knowledge_cover),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color(0xE60A081D), Color(0x99161136), Color(0x33161136))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    NexusBadge(
                        label = "VERSIONED KNOWLEDGE BASE",
                        color = Color(0xFF7DD3FC),
                        containerColor = Color(0x400EA5E9),
                        icon = Icons.Rounded.MenuBook
                    )
                    Column {
                        Text(
                            text = "${articles.size} Technical Playbooks",
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "Markdown docs with full revision history & restore",
                            style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFFD5DEF5))
                        )
                    }
                }
            }
        }

        if (categories.size > 2) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = categoryFilter == cat,
                            onClick = { categoryFilter = cat },
                            label = { Text(if (cat == "ALL") "All" else cat) }
                        )
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                NexusEmptyState(
                    icon = Icons.Rounded.MenuBook,
                    title = "No docs found",
                    subtitle = "Try another keyword or publish a new technical guide."
                )
            }
        } else {
            items(filtered, key = { it.id }) { art ->
                val readMinutes = remember(art.bodyMarkdown) {
                    (art.bodyMarkdown.split(Regex("\\s+")).size / 140).coerceAtLeast(1)
                }
                NexusGlassCard(onClick = { onOpenArticle(art) }, contentPadding = 15.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            NexusBadge(label = art.category.uppercase(), color = nc.accentCyan, containerColor = nc.cyanMuted)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(Icons.Outlined.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(12.dp))
                                Text("${readMinutes}m read", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        NexusBadge(label = "v${art.versionNumber}", color = nc.accentMint, containerColor = nc.mintMuted, icon = Icons.Outlined.History)
                    }
                    Spacer(Modifier.height(9.dp))
                    Text(
                        art.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(art.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                            NexusGradientAvatar(name = art.authorName, size = 24.dp)
                            Text(
                                "${art.authorName} · ${formatRelativeTime(art.updatedAt)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(onClick = { onCommentArticle(art) }) {
                            Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Discuss", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(128.dp)) }
    }
}
