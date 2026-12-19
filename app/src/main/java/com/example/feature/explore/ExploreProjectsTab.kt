package com.example.feature.explore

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.FolderCopy
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.database.ProjectEntity
import com.example.core.database.ProjectTaskEntity
import com.example.core.designsystem.NexusAvatarStack
import com.example.core.designsystem.NexusBadge
import com.example.core.designsystem.NexusEmptyState
import com.example.core.designsystem.NexusGlassCard
import com.example.core.designsystem.NexusGradientPillButton
import com.example.ui.theme.NexusTheme

@Composable
internal fun ExploreProjectsTab(
    projects: List<ProjectEntity>,
    allTasks: List<ProjectTaskEntity>,
    teamList: List<String>,
    searchQuery: String,
    onAddTask: (ProjectEntity) -> Unit,
    onCycleTaskStatus: (ProjectTaskEntity) -> Unit,
    onCommentProject: (ProjectEntity) -> Unit,
    onStartProjectStandup: (String) -> Unit
) {
    val nc = NexusTheme.colors
    var taskStatusFilter by remember { mutableStateOf("ALL") }

    val totalDone = remember(allTasks) { allTasks.count { it.status == "DONE" } }
    val totalProgress = if (allTasks.isEmpty()) 0f else totalDone.toFloat() / allTasks.size.toFloat()

    val filteredProjects = remember(projects, searchQuery) {
        projects.filter { p ->
            searchQuery.isBlank() ||
                p.name.contains(searchQuery, true) ||
                p.description.contains(searchQuery, true) ||
                p.milestoneTitle.contains(searchQuery, true)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Portfolio Summary Card
        item {
            NexusGlassCard(
                borderColor = nc.accentMint.copy(alpha = 0.45f),
                contentPadding = 15.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Sprint Delivery",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${(totalProgress * 100).toInt()}% Complete",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    NexusBadge(
                        label = "$totalDone / ${allTasks.size} DONE",
                        color = nc.accentMint,
                        containerColor = nc.mintMuted
                    )
                }
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { totalProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = nc.accentMint,
                    trackColor = nc.subtleFill
                )
            }
        }

        // Task Status Filter Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("ALL", "TODO", "IN_PROGRESS", "REVIEW", "DONE").forEach { st ->
                    FilterChip(
                        selected = taskStatusFilter == st,
                        onClick = { taskStatusFilter = st },
                        label = {
                            Text(if (st == "ALL") "All" else st.replace("_", " ").lowercase().replaceFirstChar { it.uppercase() })
                        }
                    )
                }
            }
        }

        if (filteredProjects.isEmpty()) {
            item {
                NexusEmptyState(
                    icon = Icons.Rounded.FolderCopy,
                    title = "No matching projects",
                    subtitle = "Convert an idea into a project or adjust your search filter."
                )
            }
        } else {
            items(filteredProjects, key = { it.id }) { project ->
                val pTasks = allTasks.filter { it.projectId == project.id }
                val visibleTasks = pTasks.filter { taskStatusFilter == "ALL" || it.status == taskStatusFilter }
                val doneCount = pTasks.count { it.status == "DONE" }
                val progress = if (pTasks.isEmpty()) 0f else doneCount.toFloat() / pTasks.size.toFloat()

                NexusGlassCard(contentPadding = 15.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NexusBadge(
                            label = project.status,
                            color = if (project.status == "ACTIVE") nc.accentMint else nc.accentAmber,
                            containerColor = if (project.status == "ACTIVE") nc.mintMuted else nc.amberMuted
                        )
                        Text(
                            project.milestoneTitle,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                            color = nc.accentCyan
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        project.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(project.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NexusAvatarStack(
                            names = teamList.take(project.contributorCount.coerceIn(1, teamList.size)),
                            avatarSize = 26.dp
                        )
                        Text(
                            "${(progress * 100).toInt()}% ($doneCount/${pTasks.size})",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = nc.accentMint
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = nc.accentMint,
                        trackColor = nc.subtleFill
                    )

                    Spacer(Modifier.height(12.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        visibleTasks.forEach { task ->
                            val (taskColor, taskBg) = when (task.status) {
                                "DONE" -> nc.accentMint to nc.mintMuted
                                "IN_PROGRESS" -> nc.accentCyan to nc.cyanMuted
                                "REVIEW" -> nc.accentAmber to nc.amberMuted
                                else -> MaterialTheme.colorScheme.onSurfaceVariant to nc.subtleFill
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(nc.subtleFill)
                                    .border(1.dp, nc.subtleBorder, RoundedCornerShape(12.dp))
                                    .clickable { onCycleTaskStatus(task) }
                                    .padding(horizontal = 11.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(taskColor)
                                    )
                                    Column {
                                        Text(
                                            task.title,
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                        Text(
                                            task.assigneeName,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                NexusBadge(
                                    label = task.status.replace("_", " "),
                                    color = taskColor,
                                    containerColor = taskBg
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(onClick = { onAddTask(project) }, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Task", style = MaterialTheme.typography.labelSmall)
                        }
                        OutlinedButton(onClick = { onCommentProject(project) }, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Notes", style = MaterialTheme.typography.labelSmall)
                        }
                        NexusGradientPillButton(
                            label = "Standup",
                            icon = Icons.Rounded.Videocam,
                            onClick = { onStartProjectStandup("${project.name} Standup") }
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(128.dp)) }
    }
}
