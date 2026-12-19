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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.FolderCopy
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.database.ProjectDesignEntity
import com.example.core.database.ProjectEntity
import com.example.core.database.ProjectTaskEntity
import com.example.core.designsystem.NexusAvatarStack
import com.example.core.designsystem.NexusBadge
import com.example.core.designsystem.NexusEmptyState
import com.example.core.designsystem.NexusGlassCard
import com.example.core.designsystem.NexusGradientPillButton
import com.example.core.designsystem.formatRelativeTime
import com.example.core.github.GitHubConnectionState
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NexusTheme

@Composable
internal fun ExploreProjectsTab(
    projects: List<ProjectEntity>,
    allTasks: List<ProjectTaskEntity>,
    allDesigns: List<ProjectDesignEntity>,
    teamList: List<String>,
    searchQuery: String,
    gitHubState: GitHubConnectionState = GitHubConnectionState(),
    onOpenGitHubSheet: () -> Unit = {},
    onSyncGitHub: () -> Unit = {},
    onCreateGitHubRepo: () -> Unit = {},
    onOpenProject: (ProjectEntity) -> Unit,
    onToggleStar: (ProjectEntity) -> Unit,
    onAddTask: (ProjectEntity) -> Unit,
    onCycleTaskStatus: (ProjectTaskEntity) -> Unit,
    onCommentProject: (ProjectEntity) -> Unit,
    onStartProjectStandup: (String) -> Unit
) {
    val nc = NexusTheme.colors
    var statusFilter by remember { mutableStateOf("ALL") }

    val totalDone = remember(allTasks) { allTasks.count { it.status == "DONE" } }
    val totalProgress = if (allTasks.isEmpty()) 0f else totalDone.toFloat() / allTasks.size.toFloat()

    val filteredProjects = remember(projects, searchQuery, statusFilter) {
        projects.filter { p ->
            val matchStatus = when (statusFilter) {
                "ALL" -> true
                "GITHUB" -> p.isGitHubLinked
                else -> p.status == statusFilter
            }
            val matchQuery = searchQuery.isBlank() ||
                p.name.contains(searchQuery, true) ||
                p.githubFullName.contains(searchQuery, true) ||
                p.description.contains(searchQuery, true) ||
                p.primaryLanguage.contains(searchQuery, true) ||
                p.milestoneTitle.contains(searchQuery, true)
            matchStatus && matchQuery
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // GitHub Token Connection & Sync Card
        item {
            GitHubConnectionBanner(
                state = gitHubState,
                onOpenSheet = onOpenGitHubSheet,
                onSync = onSyncGitHub,
                onNewRepo = onCreateGitHubRepo
            )
        }

        // Portfolio Delivery Card
        item {
            NexusGlassCard(borderColor = nc.accentMint.copy(alpha = 0.45f), contentPadding = 15.dp) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("Repositories & Sprint Delivery", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${projects.size} Repos · ${(totalProgress * 100).toInt()}% Done", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onBackground)
                    }
                    NexusBadge(label = "$totalDone / ${allTasks.size} CLOSED", color = nc.accentMint, containerColor = nc.mintMuted)
                }
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { totalProgress },
                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
                    color = nc.accentMint,
                    trackColor = nc.subtleFill
                )
            }
        }

        // Repository filter chips
        item {
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("ALL", "GITHUB", "ACTIVE", "PLANNING", "COMPLETED").forEach { st ->
                    FilterChip(
                        selected = statusFilter == st,
                        onClick = { statusFilter = st },
                        label = {
                            Text(
                                when (st) {
                                    "ALL" -> "All Repos"
                                    "GITHUB" -> "GitHub (${projects.count { it.isGitHubLinked }})"
                                    else -> st.lowercase().replaceFirstChar { it.uppercase() }
                                }
                            )
                        }
                    )
                }
            }
        }

        if (filteredProjects.isEmpty()) {
            item {
                NexusEmptyState(
                    icon = Icons.Rounded.FolderCopy,
                    title = "No matching repositories",
                    subtitle = "Convert an idea into a project or adjust your search filter."
                )
            }
        } else {
            items(filteredProjects, key = { it.id }) { project ->
                val pTasks = allTasks.filter { it.projectId == project.id }
                val openCount = pTasks.count { it.status != "DONE" && it.status != "CANCELLED" }
                val doneCount = pTasks.count { it.status == "DONE" }
                val designCount = allDesigns.count { it.projectId == project.id }
                val progress = if (pTasks.isEmpty()) 0f else doneCount.toFloat() / pTasks.size.toFloat()

                NexusGlassCard(
                    onClick = { onOpenProject(project) },
                    contentPadding = 15.dp
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (project.isGitHubLinked && project.githubFullName.contains("/")) {
                                    project.githubFullName.substringBefore("/")
                                } else {
                                    project.repositoryUrl.substringBeforeLast('/').ifBlank { "dizmacy-developers" }
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = project.name,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = nc.accentViolet),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = { onToggleStar(project) }) {
                            Icon(
                                imageVector = if (project.isStarred) Icons.Rounded.Star else Icons.Outlined.StarBorder,
                                contentDescription = "Star ${project.name}",
                                tint = if (project.isStarred) nc.accentAmber else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text(project.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(10.dp))

                    // Repo stats row (GitHub style)
                    Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (project.isGitHubLinked) {
                            NexusBadge(
                                label = if (project.isPrivate) "PRIVATE" else "GITHUB",
                                color = if (project.isPrivate) nc.accentAmber else nc.accentMint,
                                containerColor = if (project.isPrivate) nc.amberMuted else nc.mintMuted,
                                icon = if (project.isPrivate) Icons.Rounded.Lock else Icons.Rounded.CloudDone
                            )
                        }
                        NexusBadge(label = project.primaryLanguage, color = nc.accentCyan, containerColor = nc.cyanMuted)
                        NexusBadge(label = project.defaultBranch, color = nc.accentViolet, containerColor = nc.violetMuted, icon = Icons.Rounded.AccountTree)
                        NexusBadge(label = "${project.starsCount}", color = nc.accentAmber, containerColor = nc.amberMuted, icon = Icons.Rounded.Star)
                        NexusBadge(label = "${if (project.isGitHubLinked && pTasks.isEmpty()) project.openIssuesCount else openCount} open", color = nc.accentMint, containerColor = nc.mintMuted, icon = Icons.Rounded.BugReport)
                        if (designCount > 0 || !project.isGitHubLinked) {
                            NexusBadge(label = "$designCount specs", color = nc.accentPink, containerColor = nc.pinkMuted, icon = Icons.Rounded.Palette)
                        }
                    }
                    Spacer(Modifier.height(10.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            NexusAvatarStack(names = teamList.take(project.contributorCount.coerceIn(1, teamList.size)), avatarSize = 24.dp)
                            Text("Updated ${formatRelativeTime(project.updatedAt)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("Explore Repo", style = MaterialTheme.typography.labelSmall.copy(color = nc.accentCyan, fontWeight = FontWeight.SemiBold))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = nc.accentCyan, modifier = Modifier.size(14.dp))
                        }
                    }

                    if (pTasks.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)),
                            color = nc.accentMint,
                            trackColor = nc.subtleFill
                        )
                        Spacer(Modifier.height(8.dp))
                        // Top 2 active tasks quick preview
                        pTasks.filter { it.status != "DONE" }.take(2).forEach { task ->
                            val dotColor = if (task.status == "IN_PROGRESS") nc.accentCyan else nc.accentAmber
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(nc.subtleFill)
                                    .border(1.dp, nc.subtleBorder, RoundedCornerShape(10.dp))
                                    .clickable { onCycleTaskStatus(task) }
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(dotColor))
                                    Text(task.title, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Text(task.status.replace("_", " "), style = MaterialTheme.typography.labelSmall.copy(color = dotColor, fontWeight = FontWeight.SemiBold))
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(onClick = { onAddTask(project) }, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Issue", style = MaterialTheme.typography.labelSmall)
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
