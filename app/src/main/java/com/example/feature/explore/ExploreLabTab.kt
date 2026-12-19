package com.example.feature.explore

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Science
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.database.ExperimentEntity
import com.example.core.designsystem.NexusBadge
import com.example.core.designsystem.NexusCodeBlock
import com.example.core.designsystem.NexusEmptyState
import com.example.core.designsystem.NexusGlassCard
import com.example.core.designsystem.NexusGradientAvatar
import com.example.ui.theme.NexusTheme

@Composable
internal fun ExploreLabTab(
    experiments: List<ExperimentEntity>,
    searchQuery: String,
    onCommentExperiment: (ExperimentEntity) -> Unit
) {
    val nc = NexusTheme.colors
    var languageFilter by remember { mutableStateOf("ALL") }
    val languages = remember(experiments) {
        listOf("ALL") + experiments.map { it.language }.distinct().sorted()
    }

    val filtered = remember(experiments, searchQuery, languageFilter) {
        experiments.filter { exp ->
            val matchesLang = languageFilter == "ALL" || exp.language.equals(languageFilter, true)
            val matchesQuery = searchQuery.isBlank() ||
                exp.title.contains(searchQuery, true) ||
                exp.description.contains(searchQuery, true) ||
                exp.language.contains(searchQuery, true) ||
                exp.fileName.contains(searchQuery, true)
            matchesLang && matchesQuery
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (languages.size > 2) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    languages.forEach { lang ->
                        FilterChip(
                            selected = languageFilter == lang,
                            onClick = { languageFilter = lang },
                            label = { Text(if (lang == "ALL") "All" else lang) }
                        )
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                NexusEmptyState(
                    icon = Icons.Rounded.Science,
                    title = "No lab snippets found",
                    subtitle = "Save a Kotlin, SQL, or TypeScript experiment to share with the team."
                )
            }
        } else {
            items(filtered, key = { it.id }) { exp ->
                val isVerified = exp.runStatus == "VERIFIED"
                NexusGlassCard(contentPadding = 15.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NexusBadge(
                            label = exp.language.uppercase(),
                            color = nc.accentViolet,
                            containerColor = nc.violetMuted,
                            icon = Icons.Rounded.Code
                        )
                        NexusBadge(
                            label = exp.runStatus,
                            color = if (isVerified) nc.accentMint else nc.accentAmber,
                            containerColor = if (isVerified) nc.mintMuted else nc.amberMuted
                        )
                    }
                    Spacer(Modifier.height(9.dp))
                    Text(
                        exp.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(exp.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(10.dp))
                    NexusCodeBlock(code = exp.codeContent, language = exp.language, title = exp.fileName)
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            NexusGradientAvatar(name = exp.creatorName, size = 24.dp)
                            Text(
                                exp.creatorName,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(onClick = { onCommentExperiment(exp) }) {
                            Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Comments", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(128.dp)) }
    }
}
