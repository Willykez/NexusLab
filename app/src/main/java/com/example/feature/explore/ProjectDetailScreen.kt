package com.example.feature.explore

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.database.MemberEntity
import com.example.core.database.ProjectCommitEntity
import com.example.core.database.ProjectDesignEntity
import com.example.core.database.ProjectEntity
import com.example.core.database.ProjectFileEntity
import com.example.core.database.ProjectTaskEntity
import com.example.core.designsystem.CosmicCyan
import com.example.core.designsystem.CosmicMint
import com.example.core.designsystem.CosmicPink
import com.example.core.designsystem.CosmicViolet
import com.example.core.designsystem.NexusBadge
import com.example.core.designsystem.NexusCodeBlock
import com.example.core.designsystem.NexusCosmicBackground
import com.example.core.designsystem.NexusEmptyState
import com.example.core.designsystem.NexusGlassCard
import com.example.core.designsystem.NexusGradientAvatar
import com.example.core.designsystem.NexusGradientPillButton
import com.example.core.designsystem.NexusRichContent
import com.example.core.designsystem.formatRelativeTime
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NexusTheme

private enum class RepoTab(val label: String, val icon: ImageVector) {
    CODE("Code", Icons.Rounded.Code),
    ISSUES("Issues", Icons.Rounded.BugReport),
    DESIGNS("Designs", Icons.Rounded.Palette),
    COMMITS("Commits", Icons.Rounded.History),
    ABOUT("Team", Icons.Rounded.Groups)
}

@Composable
fun ProjectDetailScreen(
    project: ProjectEntity,
    files: List<ProjectFileEntity>,
    tasks: List<ProjectTaskEntity>,
    designs: List<ProjectDesignEntity>,
    commits: List<ProjectCommitEntity>,
    members: List<MemberEntity>,
    currentUser: MemberEntity,
    onBack: () -> Unit,
    onToggleStar: () -> Unit,
    onCreateFile: (path: String, language: String, content: String, commitMsg: String) -> Unit,
    onCreateTask: (title: String, assignee: String, priority: Int, description: String, labels: String) -> Unit,
    onCycleTaskStatus: (ProjectTaskEntity) -> Unit,
    onDeleteTask: (String) -> Unit,
    onCreateDesign: (title: String, category: String, screenName: String, spec: String, accentHex: Long) -> Unit,
    onToggleDesignLike: (ProjectDesignEntity) -> Unit,
    onCycleDesignStatus: (ProjectDesignEntity) -> Unit,
    onStartStandup: (String) -> Unit,
    onCallMember: (MemberEntity, Boolean) -> Unit
) {
    val nc = NexusTheme.colors
    var activeTab by remember { mutableStateOf(RepoTab.CODE) }
    var viewingFile by remember { mutableStateOf<ProjectFileEntity?>(null) }
    var showNewFileDialog by remember { mutableStateOf(false) }
    var showNewIssueDialog by remember { mutableStateOf(false) }
    var showNewDesignDialog by remember { mutableStateOf(false) }
    var issueFilter by remember { mutableStateOf("ALL") }

    BackHandler {
        if (viewingFile != null) viewingFile = null else onBack()
    }

    val openIssues = tasks.count { it.status != "DONE" && it.status != "CANCELLED" }
    val doneIssues = tasks.count { it.status == "DONE" }
    val progress = if (tasks.isEmpty()) 0f else doneIssues.toFloat() / tasks.size.toFloat()
    val readmeFile = files.firstOrNull { it.name.equals("README.md", true) }

    NexusCosmicBackground(darkTheme = nc.isDark) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            // GitHub-style top repo chrome
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(nc.dockFill)
                    .border(1.dp, nc.glassBorder)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconButton(onClick = {
                    if (viewingFile != null) viewingFile = null else onBack()
                }, modifier = Modifier.testTag("repo_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = project.repositoryUrl.substringBeforeLast('/').ifBlank { "dizmacy-developers" },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                    Text(
                        text = project.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onToggleStar, modifier = Modifier.testTag("repo_star_button")) {
                    Icon(
                        imageVector = if (project.isStarred) Icons.Rounded.Star else Icons.Outlined.StarBorder,
                        contentDescription = if (project.isStarred) "Unstar repository" else "Star repository",
                        tint = if (project.isStarred) nc.accentAmber else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                NexusGradientPillButton(
                    label = "Standup",
                    icon = Icons.Rounded.Videocam,
                    colors = listOf(CosmicCyan, CosmicViolet),
                    onClick = { onStartStandup("${project.name} Standup") }
                )
            }

            // Repo metadata bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NexusBadge(label = project.status, color = if (project.status == "ACTIVE") nc.accentMint else nc.accentAmber, containerColor = if (project.status == "ACTIVE") nc.mintMuted else nc.amberMuted)
                NexusBadge(label = project.defaultBranch, color = nc.accentViolet, containerColor = nc.violetMuted, icon = Icons.Rounded.AccountTree)
                NexusBadge(label = "${project.starsCount} stars", color = nc.accentAmber, containerColor = nc.amberMuted, icon = Icons.Rounded.Star)
                NexusBadge(label = "${project.watchersCount} watching", color = nc.accentCyan, containerColor = nc.cyanMuted, icon = Icons.Rounded.Visibility)
                NexusBadge(label = project.license, color = MaterialTheme.colorScheme.onSurfaceVariant, containerColor = nc.subtleFill)
            }

            // Repo section tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RepoTab.entries.forEach { tab ->
                    val count = when (tab) {
                        RepoTab.CODE -> files.count { !it.isDirectory }
                        RepoTab.ISSUES -> openIssues
                        RepoTab.DESIGNS -> designs.size
                        RepoTab.COMMITS -> commits.size
                        RepoTab.ABOUT -> members.size
                    }
                    FilterChip(
                        selected = activeTab == tab,
                        onClick = {
                            viewingFile = null
                            activeTab = tab
                        },
                        leadingIcon = { Icon(tab.icon, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("${tab.label} ($count)") },
                        modifier = Modifier.testTag("repo_tab_${tab.name.lowercase()}")
                    )
                }
            }

            HorizontalDivider(color = nc.glassBorder, modifier = Modifier.padding(top = 6.dp))

            AnimatedContent(
                targetState = activeTab to viewingFile,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "repo_content",
                modifier = Modifier.weight(1f)
            ) { (tab, fileView) ->
                if (tab == RepoTab.CODE && fileView != null) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = fileView.path,
                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily, color = nc.accentCyan),
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                TextButton(onClick = { viewingFile = null }) { Text("Back to tree") }
                            }
                            Text(
                                text = "${fileView.language} · ${fileView.sizeLabel} · ${fileView.lastCommitMsg}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        item {
                            if (fileView.language.equals("Markdown", true)) {
                                NexusGlassCard(contentPadding = 16.dp) {
                                    NexusRichContent(fileView.content)
                                }
                            } else {
                                NexusCodeBlock(language = fileView.language, code = fileView.content)
                            }
                        }
                    }
                } else {
                    when (tab) {
                        RepoTab.CODE -> RepoCodeTab(
                            project = project,
                            files = files,
                            readmeMarkdown = readmeFile?.content ?: project.readmeMarkdown,
                            onOpenFile = { viewingFile = it },
                            onNewFile = { showNewFileDialog = true }
                        )
                        RepoTab.ISSUES -> RepoIssuesTab(
                            tasks = tasks,
                            progress = progress,
                            doneCount = doneIssues,
                            filter = issueFilter,
                            onChangeFilter = { issueFilter = it },
                            onCycleStatus = onCycleTaskStatus,
                            onDeleteTask = onDeleteTask,
                            onNewIssue = { showNewIssueDialog = true }
                        )
                        RepoTab.DESIGNS -> RepoDesignsTab(
                            designs = designs,
                            onAddDesign = { showNewDesignDialog = true },
                            onToggleLike = onToggleDesignLike,
                            onCycleStatus = onCycleDesignStatus
                        )
                        RepoTab.COMMITS -> RepoCommitsTab(commits = commits)
                        RepoTab.ABOUT -> RepoAboutTab(
                            project = project,
                            members = members,
                            currentUser = currentUser,
                            onCallMember = onCallMember
                        )
                    }
                }
            }
        }
    }

    if (showNewFileDialog) {
        NewRepoFileDialog(
            onDismiss = { showNewFileDialog = false },
            onCommit = { path, lang, content, msg ->
                onCreateFile(path, lang, content, msg)
                showNewFileDialog = false
            }
        )
    }
    if (showNewIssueDialog) {
        NewRepoIssueDialog(
            members = members,
            onDismiss = { showNewIssueDialog = false },
            onAdd = { title, assignee, priority, desc, labels ->
                onCreateTask(title, assignee, priority, desc, labels)
                showNewIssueDialog = false
            }
        )
    }
    if (showNewDesignDialog) {
        NewRepoDesignDialog(
            onDismiss = { showNewDesignDialog = false },
            onAdd = { title, cat, screen, spec, hex ->
                onCreateDesign(title, cat, screen, spec, hex)
                showNewDesignDialog = false
            }
        )
    }
}

@Composable
private fun RepoCodeTab(
    project: ProjectEntity,
    files: List<ProjectFileEntity>,
    readmeMarkdown: String,
    onOpenFile: (ProjectFileEntity) -> Unit,
    onNewFile: () -> Unit
) {
    val nc = NexusTheme.colors
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Files & Folders", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                OutlinedButton(onClick = onNewFile) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Add File", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
        if (files.isEmpty()) {
            item {
                NexusEmptyState(
                    icon = Icons.Rounded.Code,
                    title = "Empty repository",
                    subtitle = "Commit your first file to start tracking code in ${project.name}."
                )
            }
        } else {
            item {
                NexusGlassCard(contentPadding = 6.dp) {
                    files.forEachIndexed { idx, file ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(enabled = !file.isDirectory) { onOpenFile(file) }
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (file.isDirectory) Icons.Outlined.Folder else Icons.Outlined.Description,
                                contentDescription = null,
                                tint = if (file.isDirectory) nc.accentCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = file.path,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = if (file.isDirectory) FontWeight.SemiBold else FontWeight.Normal
                                    ),
                                    color = if (file.isDirectory) MaterialTheme.colorScheme.onBackground else nc.accentViolet,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = file.lastCommitMsg,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = file.sizeLabel.ifBlank { formatRelativeTime(file.updatedAt) },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (idx < files.lastIndex) HorizontalDivider(color = nc.subtleBorder)
                    }
                }
            }
        }
        if (readmeMarkdown.isNotBlank()) {
            item {
                Spacer(Modifier.height(4.dp))
                NexusGlassCard(contentPadding = 16.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Outlined.Description, contentDescription = null, tint = nc.accentCyan, modifier = Modifier.size(16.dp))
                        Text("README.md", style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily, color = nc.accentCyan))
                    }
                    Spacer(Modifier.height(10.dp))
                    NexusRichContent(readmeMarkdown)
                }
            }
        }
        item { Spacer(Modifier.height(48.dp)) }
    }
}

@Composable
private fun RepoIssuesTab(
    tasks: List<ProjectTaskEntity>,
    progress: Float,
    doneCount: Int,
    filter: String,
    onChangeFilter: (String) -> Unit,
    onCycleStatus: (ProjectTaskEntity) -> Unit,
    onDeleteTask: (String) -> Unit,
    onNewIssue: () -> Unit
) {
    val nc = NexusTheme.colors
    val visible = tasks.filter { filter == "ALL" || it.status == filter }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            NexusGlassCard(borderColor = nc.accentMint.copy(alpha = 0.4f), contentPadding = 14.dp) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("Milestone Progress", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${(progress * 100).toInt()}% Complete · $doneCount/${tasks.size}", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    }
                    OutlinedButton(onClick = onNewIssue) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Issue", style = MaterialTheme.typography.labelSmall)
                    }
                }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
                    color = nc.accentMint,
                    trackColor = nc.subtleFill
                )
            }
        }
        item {
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("ALL", "TODO", "IN_PROGRESS", "REVIEW", "DONE").forEach { st ->
                    FilterChip(
                        selected = filter == st,
                        onClick = { onChangeFilter(st) },
                        label = { Text(if (st == "ALL") "All" else st.replace("_", " ").lowercase().replaceFirstChar { it.uppercase() }) }
                    )
                }
            }
        }
        if (visible.isEmpty()) {
            item {
                NexusEmptyState(icon = Icons.Rounded.BugReport, title = "No matching issues", subtitle = "Try another filter or open a new issue.")
            }
        } else {
            items(visible, key = { it.id }) { task ->
                val (color, bg) = when (task.status) {
                    "DONE" -> nc.accentMint to nc.mintMuted
                    "IN_PROGRESS" -> nc.accentCyan to nc.cyanMuted
                    "REVIEW" -> nc.accentAmber to nc.amberMuted
                    else -> MaterialTheme.colorScheme.onSurfaceVariant to nc.subtleFill
                }
                val labels = task.labels.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                NexusGlassCard(onClick = { onCycleStatus(task) }, contentPadding = 13.dp) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            NexusBadge(label = task.status.replace("_", " "), color = color, containerColor = bg)
                            NexusBadge(
                                label = when (task.priority) { 1 -> "P1 High"; 3 -> "P3 Low"; else -> "P2 Med" },
                                color = if (task.priority == 1) nc.accentCoral else MaterialTheme.colorScheme.onSurfaceVariant,
                                containerColor = if (task.priority == 1) nc.coralMuted else nc.subtleFill
                            )
                        }
                        IconButton(onClick = { onDeleteTask(task.id) }) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete issue", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                        }
                    }
                    Text(task.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
                    if (task.description.isNotBlank()) {
                        Text(task.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (labels.isNotEmpty()) {
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            labels.take(3).forEach { lbl ->
                                NexusBadge(label = lbl, color = nc.accentViolet, containerColor = nc.violetMuted)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NexusGradientAvatar(name = task.assigneeName, size = 22.dp)
                        Text(task.assigneeName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.weight(1f))
                        Text("Tap card to advance status", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        item { Spacer(Modifier.height(48.dp)) }
    }
}

@Composable
private fun RepoDesignsTab(
    designs: List<ProjectDesignEntity>,
    onAddDesign: () -> Unit,
    onToggleLike: (ProjectDesignEntity) -> Unit,
    onCycleStatus: (ProjectDesignEntity) -> Unit
) {
    val nc = NexusTheme.colors
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Design Specs & Frames", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    Text("Tap status chip to cycle Draft → In Review → Approved", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                OutlinedButton(onClick = onAddDesign) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Spec", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
        if (designs.isEmpty()) {
            item {
                NexusEmptyState(icon = Icons.Rounded.Palette, title = "No design specs yet", subtitle = "Document screens, component states, and color tokens for this project.")
            }
        } else {
            items(designs, key = { it.id }) { design ->
                val accent = Color(design.accentHex)
                val (stColor, stBg) = when (design.status) {
                    "Approved" -> nc.accentMint to nc.mintMuted
                    "In Review" -> nc.accentAmber to nc.amberMuted
                    else -> MaterialTheme.colorScheme.onSurfaceVariant to nc.subtleFill
                }
                NexusGlassCard(contentPadding = 14.dp, borderColor = accent.copy(alpha = 0.45f)) {
                    // Mini visual wireframe preview card
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(92.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Brush.linearGradient(listOf(accent.copy(alpha = if (nc.isDark) 0.28f else 0.16f), nc.glassElevated)))
                            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                            .padding(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxSize()) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                NexusBadge(label = design.category, color = accent, containerColor = accent.copy(alpha = 0.18f))
                                Text(design.screenName, style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily, color = MaterialTheme.colorScheme.onBackground))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(28.dp).clip(RoundedCornerShape(8.dp)).background(accent.copy(alpha = 0.45f)))
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                                    Box(modifier = Modifier.fillMaxWidth(0.65f).height(8.dp).clip(RoundedCornerShape(4.dp)).background(accent.copy(alpha = 0.55f)))
                                    Box(modifier = Modifier.fillMaxWidth(0.42f).height(6.dp).clip(RoundedCornerShape(3.dp)).background(accent.copy(alpha = 0.30f)))
                                }
                                Box(modifier = Modifier.width(46.dp).height(20.dp).clip(RoundedCornerShape(10.dp)).background(accent.copy(alpha = 0.65f)))
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(design.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    Spacer(Modifier.height(4.dp))
                    Text(design.specSummary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            NexusGradientAvatar(name = design.authorName, size = 24.dp)
                            Text(design.authorName.substringBefore(" "), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable { onCycleStatus(design) }
                            ) {
                                NexusBadge(label = design.status, color = stColor, containerColor = stBg)
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onToggleLike(design) }
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = if (design.isLiked) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                                    contentDescription = "Like design",
                                    tint = if (design.isLiked) nc.accentPink else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text("${design.likes}", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(48.dp)) }
    }
}

@Composable
private fun RepoCommitsTab(commits: List<ProjectCommitEntity>) {
    val nc = NexusTheme.colors
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (commits.isEmpty()) {
            item {
                NexusEmptyState(icon = Icons.Rounded.History, title = "No commits yet", subtitle = "Add a file in the Code tab to record your first commit.")
            }
        } else {
            items(commits, key = { it.id }) { cm ->
                NexusGlassCard(contentPadding = 13.dp) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            NexusBadge(label = cm.shortHash, color = nc.accentCyan, containerColor = nc.cyanMuted)
                            NexusBadge(label = cm.branch, color = nc.accentViolet, containerColor = nc.violetMuted)
                        }
                        Text(formatRelativeTime(cm.createdAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(cm.message, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
                    Spacer(Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            NexusGradientAvatar(name = cm.authorName, size = 22.dp)
                            Text(cm.authorName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("+${cm.additions}", style = MaterialTheme.typography.labelSmall.copy(color = nc.accentMint, fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold))
                            Text("-${cm.deletions}", style = MaterialTheme.typography.labelSmall.copy(color = nc.accentCoral, fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(48.dp)) }
    }
}

@Composable
private fun RepoAboutTab(
    project: ProjectEntity,
    members: List<MemberEntity>,
    currentUser: MemberEntity,
    onCallMember: (MemberEntity, Boolean) -> Unit
) {
    val nc = NexusTheme.colors
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            NexusGlassCard(contentPadding = 15.dp) {
                Text("Languages", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth().height(9.dp).clip(RoundedCornerShape(5.dp))) {
                    Box(modifier = Modifier.weight(0.66f).fillMaxSize().background(CosmicViolet))
                    Box(modifier = Modifier.weight(0.20f).fillMaxSize().background(CosmicCyan))
                    Box(modifier = Modifier.weight(0.14f).fillMaxSize().background(CosmicMint))
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("● ${project.primaryLanguage} 66%", style = MaterialTheme.typography.labelSmall, color = nc.accentViolet)
                    Text("● SQL/YAML 20%", style = MaterialTheme.typography.labelSmall, color = nc.accentCyan)
                    Text("● Docs 14%", style = MaterialTheme.typography.labelSmall, color = nc.accentMint)
                }
            }
        }
        item {
            Text("Contributors (${members.size})", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
        }
        items(members, key = { it.id }) { m ->
            NexusGlassCard(contentPadding = 12.dp) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NexusGradientAvatar(name = m.username.ifBlank { m.fullName }, size = 40.dp, isOnline = m.isOnline)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(m.fullName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
                        Text("@${m.username} · ${m.role}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (m.id != currentUser.id) {
                        IconButton(onClick = { onCallMember(m, false) }) {
                            Icon(Icons.Rounded.Call, contentDescription = "Voice call ${m.username}", tint = nc.accentMint, modifier = Modifier.size(19.dp))
                        }
                        IconButton(onClick = { onCallMember(m, true) }) {
                            Icon(Icons.Rounded.Videocam, contentDescription = "Video call ${m.username}", tint = nc.accentCyan, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(48.dp)) }
    }
}

@Composable
private fun NewRepoFileDialog(onDismiss: () -> Unit, onCommit: (String, String, String, String) -> Unit) {
    var path by remember { mutableStateOf("app/src/NewHelper.kt") }
    var lang by remember { mutableStateOf("Kotlin") }
    var code by remember { mutableStateOf("fun greet(name: String) = \"Hello, \$name\"") }
    var commitMsg by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Commit New File") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = path, onValueChange = { path = it }, label = { Text("File path") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Kotlin", "SQL", "TypeScript", "Markdown", "YAML").forEach { l ->
                        FilterChip(selected = lang == l, onClick = { lang = l }, label = { Text(l) })
                    }
                }
                OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("Contents") }, minLines = 3, maxLines = 6, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = commitMsg, onValueChange = { commitMsg = it }, label = { Text("Commit message") }, placeholder = { Text("feat: add helper utility") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = { Button(onClick = { onCommit(path, lang, code, commitMsg) }, enabled = path.isNotBlank() && code.isNotBlank()) { Text("Commit") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun NewRepoIssueDialog(
    members: List<MemberEntity>,
    onDismiss: () -> Unit,
    onAdd: (String, String, Int, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var labels by remember { mutableStateOf("feature") }
    var priority by remember { mutableIntStateOf(2) }
    var assignee by remember { mutableStateOf(members.firstOrNull()?.let { "${it.fullName} (${it.username})" } ?: "Unassigned") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Repository Issue") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Issue title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = labels, onValueChange = { labels = it }, label = { Text("Labels (comma separated)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(1 to "P1 High", 2 to "P2 Med", 3 to "P3 Low").forEach { (p, lbl) ->
                        FilterChip(selected = priority == p, onClick = { priority = p }, label = { Text(lbl) })
                    }
                }
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    members.forEach { m ->
                        val full = "${m.fullName} (${m.username})"
                        FilterChip(selected = assignee == full, onClick = { assignee = full }, label = { Text(m.username) })
                    }
                }
            }
        },
        confirmButton = { Button(onClick = { onAdd(title, assignee, priority, desc, labels) }, enabled = title.isNotBlank()) { Text("Open Issue") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun NewRepoDesignDialog(onDismiss: () -> Unit, onAdd: (String, String, String, String, Long) -> Unit) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Screen") }
    var screenName by remember { mutableStateOf("") }
    var spec by remember { mutableStateOf("") }
    var accentHex by remember { mutableLongStateOf(0xFF8B5CF6) }
    val palette = listOf(0xFF8B5CF6L, 0xFF38BDF8L, 0xFF34D399L, 0xFFEC4899L, 0xFFF59E0BL)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Design Spec") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Design title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = screenName, onValueChange = { screenName = it }, label = { Text("Screen / component name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Screen", "Component", "Tokens", "Flow", "Architecture").forEach { c ->
                        FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                    }
                }
                OutlinedTextField(value = spec, onValueChange = { spec = it }, label = { Text("Spec summary") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Accent:", style = MaterialTheme.typography.labelSmall)
                    palette.forEach { hex ->
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(hex))
                                .border(if (accentHex == hex) 2.5.dp else 0.dp, MaterialTheme.colorScheme.onBackground, CircleShape)
                                .clickable { accentHex = hex }
                        )
                    }
                }
            }
        },
        confirmButton = { Button(onClick = { onAdd(title, category, screenName, spec, accentHex) }, enabled = title.isNotBlank()) { Text("Add Spec") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
