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
import androidx.compose.material.icons.automirrored.rounded.CallMerge
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.database.ProjectEntity
import com.example.core.designsystem.CosmicCyan
import com.example.core.designsystem.CosmicViolet
import com.example.core.designsystem.NexusBadge
import com.example.core.designsystem.NexusCodeBlock
import com.example.core.designsystem.NexusCosmicBackground
import com.example.core.designsystem.NexusEmptyState
import com.example.core.designsystem.NexusGlassCard
import com.example.core.designsystem.NexusGradientPillButton
import com.example.core.designsystem.NexusRichContent
import com.example.core.designsystem.formatRelativeTime
import com.example.core.github.GitHubFileContent
import com.example.core.github.GitHubIssue
import com.example.core.github.GitHubRepoLiveBundle
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NexusTheme

private enum class GhTab(val label: String, val icon: ImageVector) {
    CODE("Code", Icons.Rounded.Code),
    ISSUES("Issues", Icons.Rounded.BugReport),
    PULLS("PRs", Icons.AutoMirrored.Rounded.CallMerge),
    ACTIONS("Actions", Icons.Rounded.PlayArrow),
    COMMITS("Commits", Icons.Rounded.History)
}

@Composable
fun GitHubRepoDetailScreen(
    project: ProjectEntity,
    liveRepo: GitHubRepoLiveBundle?,
    currentDirPath: String,
    openFile: GitHubFileContent?,
    isBusy: Boolean,
    onBack: () -> Unit,
    onRefresh: (branch: String?) -> Unit,
    onToggleStar: () -> Unit,
    onBrowseDir: (path: String, branch: String) -> Unit,
    onOpenFile: (path: String, branch: String) -> Unit,
    onCloseFile: () -> Unit,
    onCommitFile: (path: String, branch: String, content: String, message: String, sha: String?) -> Unit,
    onCreateIssue: (title: String, body: String, labelsCsv: String) -> Unit,
    onToggleIssueState: (GitHubIssue) -> Unit,
    onRerunWorkflow: (runId: Long) -> Unit,
    onUpdateRepoSettings: (description: String, isPrivate: Boolean) -> Unit,
    onStartStandup: (String) -> Unit
) {
    val nc = NexusTheme.colors
    var activeTab by remember { mutableStateOf(GhTab.CODE) }
    var issueFilter by remember { mutableStateOf("open") }
    var showNewFileDialog by remember { mutableStateOf(false) }
    var showNewIssueDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var isEditingFile by remember { mutableStateOf(false) }

    val activeBranch = liveRepo?.branch ?: project.defaultBranch

    LaunchedEffect(project.id) {
        onRefresh(project.defaultBranch)
    }

    LaunchedEffect(openFile?.path) {
        isEditingFile = false
    }

    BackHandler {
        when {
            openFile != null -> {
                isEditingFile = false
                onCloseFile()
            }
            activeTab == GhTab.CODE && currentDirPath.isNotEmpty() -> {
                val parent = currentDirPath.substringBeforeLast('/', "")
                onBrowseDir(parent, activeBranch)
            }
            else -> onBack()
        }
    }

    NexusCosmicBackground(darkTheme = nc.isDark) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            // Top chrome
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(nc.dockFill)
                    .border(1.dp, nc.glassBorder)
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                IconButton(
                    onClick = {
                        when {
                            openFile != null -> onCloseFile()
                            activeTab == GhTab.CODE && currentDirPath.isNotEmpty() -> {
                                onBrowseDir(currentDirPath.substringBeforeLast('/', ""), activeBranch)
                            }
                            else -> onBack()
                        }
                    },
                    modifier = Modifier.testTag("gh_repo_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = project.githubFullName.substringBefore("/", "GitHub"),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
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
                IconButton(onClick = onToggleStar, modifier = Modifier.testTag("gh_repo_star_button")) {
                    Icon(
                        imageVector = if (project.isStarred) Icons.Rounded.Star else Icons.Outlined.StarBorder,
                        contentDescription = if (project.isStarred) "Unstar" else "Star",
                        tint = if (project.isStarred) nc.accentAmber else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = { onRefresh(activeBranch) }, enabled = !isBusy) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Refresh from GitHub", tint = nc.accentCyan)
                }
                IconButton(onClick = { showSettingsDialog = true }, modifier = Modifier.testTag("gh_repo_settings_button")) {
                    Icon(Icons.Outlined.Settings, contentDescription = "Repository settings")
                }
            }

            if (isBusy) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth().height(2.dp),
                    color = nc.accentCyan,
                    trackColor = nc.subtleFill
                )
            }

            // Repo metadata pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NexusBadge(
                    label = if (project.isPrivate) "PRIVATE" else "PUBLIC",
                    color = if (project.isPrivate) nc.accentAmber else nc.accentMint,
                    containerColor = if (project.isPrivate) nc.amberMuted else nc.mintMuted,
                    icon = if (project.isPrivate) Icons.Rounded.Lock else Icons.Rounded.CheckCircle
                )
                NexusBadge(label = project.primaryLanguage, color = nc.accentCyan, containerColor = nc.cyanMuted)
                NexusBadge(label = "${project.starsCount} stars", color = nc.accentAmber, containerColor = nc.amberMuted, icon = Icons.Rounded.Star)
                NexusBadge(label = "${project.forksCount} forks", color = nc.accentViolet, containerColor = nc.violetMuted, icon = Icons.Rounded.AccountTree)
                NexusGradientPillButton(
                    label = "Standup",
                    icon = Icons.Rounded.Videocam,
                    colors = listOf(CosmicCyan, CosmicViolet),
                    onClick = { onStartStandup("${project.name} Standup") }
                )
            }

            // Tab strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GhTab.entries.forEach { tab ->
                    val count = when (tab) {
                        GhTab.CODE -> liveRepo?.items?.size ?: 0
                        GhTab.ISSUES -> liveRepo?.issues?.count { it.state == "open" } ?: project.openIssuesCount
                        GhTab.PULLS -> liveRepo?.pulls?.count { it.state == "open" } ?: 0
                        GhTab.ACTIONS -> liveRepo?.runs?.size ?: 0
                        GhTab.COMMITS -> liveRepo?.commits?.size ?: 0
                    }
                    FilterChip(
                        selected = activeTab == tab,
                        onClick = {
                            if (openFile != null) onCloseFile()
                            activeTab = tab
                        },
                        leadingIcon = { Icon(tab.icon, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("${tab.label} ($count)") },
                        modifier = Modifier.testTag("gh_tab_${tab.name.lowercase()}")
                    )
                }
            }

            HorizontalDivider(color = nc.glassBorder, modifier = Modifier.padding(top = 6.dp))

            AnimatedContent(
                targetState = activeTab to openFile,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "gh_repo_content",
                modifier = Modifier.weight(1f)
            ) { (tab, fileView) ->
                if (tab == GhTab.CODE && fileView != null) {
                    RemoteFileViewerOrEditor(
                        file = fileView,
                        branch = activeBranch,
                        isEditing = isEditingFile,
                        isBusy = isBusy,
                        onToggleEdit = { isEditingFile = !isEditingFile },
                        onClose = {
                            isEditingFile = false
                            onCloseFile()
                        },
                        onCommit = { newContent, msg ->
                            onCommitFile(fileView.path, activeBranch, newContent, msg, fileView.sha)
                            isEditingFile = false
                        }
                    )
                } else {
                    when (tab) {
                        GhTab.CODE -> GhCodeTab(
                            liveRepo = liveRepo,
                            defaultBranch = project.defaultBranch,
                            fallbackReadme = project.readmeMarkdown,
                            currentDirPath = currentDirPath,
                            onSelectBranch = { branch -> onRefresh(branch) },
                            onOpenDir = { path -> onBrowseDir(path, activeBranch) },
                            onOpenFile = { path -> onOpenFile(path, activeBranch) },
                            onNewFile = { showNewFileDialog = true }
                        )
                        GhTab.ISSUES -> GhIssuesTab(
                            liveRepo = liveRepo,
                            filter = issueFilter,
                            onChangeFilter = { issueFilter = it },
                            onToggleIssueState = onToggleIssueState,
                            onNewIssue = { showNewIssueDialog = true }
                        )
                        GhTab.PULLS -> GhPullsTab(liveRepo = liveRepo)
                        GhTab.ACTIONS -> GhActionsTab(liveRepo = liveRepo, onRerun = onRerunWorkflow)
                        GhTab.COMMITS -> GhCommitsTab(liveRepo = liveRepo, branch = activeBranch)
                    }
                }
            }
        }
    }

    if (showNewFileDialog) {
        GhNewFileDialog(
            currentDir = currentDirPath,
            branch = activeBranch,
            onDismiss = { showNewFileDialog = false },
            onCommit = { path, content, msg ->
                onCommitFile(path, activeBranch, content, msg, null)
                showNewFileDialog = false
            }
        )
    }

    if (showNewIssueDialog) {
        GhNewIssueDialog(
            onDismiss = { showNewIssueDialog = false },
            onCreate = { title, body, labels ->
                onCreateIssue(title, body, labels)
                showNewIssueDialog = false
            }
        )
    }

    if (showSettingsDialog) {
        GhRepoSettingsDialog(
            initialDescription = project.description,
            initialPrivate = project.isPrivate,
            onDismiss = { showSettingsDialog = false },
            onSave = { desc, priv ->
                onUpdateRepoSettings(desc, priv)
                showSettingsDialog = false
            }
        )
    }
}

@Composable
private fun GhCodeTab(
    liveRepo: GitHubRepoLiveBundle?,
    defaultBranch: String,
    fallbackReadme: String,
    currentDirPath: String,
    onSelectBranch: (String) -> Unit,
    onOpenDir: (String) -> Unit,
    onOpenFile: (String) -> Unit,
    onNewFile: () -> Unit
) {
    val nc = NexusTheme.colors
    val activeBranch = liveRepo?.branch ?: defaultBranch
    val branches = liveRepo?.branches.orEmpty()
    val items = liveRepo?.items.orEmpty()
    val readme = liveRepo?.readmeMarkdown?.takeIf { it.isNotBlank() } ?: fallbackReadme

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Branch switcher + New File button
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val displayBranches = if (branches.isEmpty()) listOf(activeBranch) else branches.map { it.name }
                    displayBranches.forEach { b ->
                        FilterChip(
                            selected = b == activeBranch,
                            onClick = { onSelectBranch(b) },
                            leadingIcon = { Icon(Icons.Rounded.AccountTree, contentDescription = null, modifier = Modifier.size(14.dp)) },
                            label = { Text(b, maxLines = 1) }
                        )
                    }
                }
                Spacer(Modifier.width(6.dp))
                OutlinedButton(onClick = onNewFile, modifier = Modifier.testTag("gh_new_file_button")) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("File", style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        // Breadcrumb bar
        if (currentDirPath.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(nc.subtleFill)
                        .border(1.dp, nc.subtleBorder, RoundedCornerShape(12.dp))
                        .clickable { onOpenDir(currentDirPath.substringBeforeLast('/', "")) }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Up directory", modifier = Modifier.size(16.dp), tint = nc.accentCyan)
                    Text(
                        text = "/$currentDirPath",
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily, color = nc.accentCyan),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (liveRepo == null) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = nc.accentCyan)
                }
            }
        } else if (items.isEmpty()) {
            item {
                NexusEmptyState(
                    icon = Icons.Outlined.Folder,
                    title = "Folder is empty",
                    subtitle = "Create a new file to commit directly to $activeBranch."
                )
            }
        } else {
            items(items, key = { it.path }) { item ->
                val isDir = item.type == "dir"
                NexusGlassCard(
                    onClick = { if (isDir) onOpenDir(item.path) else onOpenFile(item.path) },
                    contentPadding = 12.dp,
                    cornerRadius = 14.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (isDir) Icons.Outlined.Folder else Icons.Outlined.Description,
                            contentDescription = null,
                            tint = if (isDir) nc.accentAmber else nc.accentCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = if (isDir) FontWeight.SemiBold else FontWeight.Normal
                            ),
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!isDir) {
                            Text(
                                text = "${item.sizeBytes} B",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        if (currentDirPath.isEmpty() && readme.isNotBlank()) {
            item {
                Spacer(Modifier.height(6.dp))
                NexusGlassCard(contentPadding = 16.dp) {
                    Text(
                        text = "README.md",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            color = nc.accentViolet,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(Modifier.height(8.dp))
                    NexusRichContent(readme)
                }
            }
        }
        item { Spacer(Modifier.height(28.dp)) }
    }
}

@Composable
private fun RemoteFileViewerOrEditor(
    file: GitHubFileContent,
    branch: String,
    isEditing: Boolean,
    isBusy: Boolean,
    onToggleEdit: () -> Unit,
    onClose: () -> Unit,
    onCommit: (content: String, commitMessage: String) -> Unit
) {
    val nc = NexusTheme.colors
    var draft by remember(file.sha, file.content) { mutableStateOf(file.content) }
    var commitMsg by remember(file.sha) { mutableStateOf("Update ${file.name}") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = file.path,
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily, color = nc.accentCyan),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${file.language} · ${file.sizeBytes} bytes · $branch",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (!file.isBinaryOrTooLarge) {
                    IconButton(onClick = onToggleEdit, modifier = Modifier.testTag("gh_file_edit_button")) {
                        Icon(
                            imageVector = if (isEditing) Icons.Rounded.Close else Icons.Outlined.Edit,
                            contentDescription = if (isEditing) "Cancel edit" else "Edit file",
                            tint = nc.accentViolet
                        )
                    }
                }
                TextButton(onClick = onClose) { Text("Tree") }
            }
        }

        if (file.isBinaryOrTooLarge) {
            item {
                NexusEmptyState(
                    icon = Icons.Outlined.Description,
                    title = "Preview unavailable",
                    subtitle = "This file is binary or exceeds the 350 KB inline viewer limit."
                )
            }
        } else if (isEditing) {
            item {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    label = { Text("File contents") },
                    textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                    minLines = 12,
                    modifier = Modifier.fillMaxWidth().testTag("gh_file_editor_input")
                )
            }
            item {
                OutlinedTextField(
                    value = commitMsg,
                    onValueChange = { commitMsg = it },
                    label = { Text("Commit message") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("gh_commit_message_input")
                )
            }
            item {
                Button(
                    onClick = { onCommit(draft, commitMsg) },
                    enabled = !isBusy && commitMsg.isNotBlank(),
                    modifier = Modifier.fillMaxWidth().testTag("gh_commit_changes_button")
                ) {
                    Text("Commit directly to $branch")
                }
            }
        } else {
            item {
                if (file.language.equals("Markdown", true)) {
                    NexusGlassCard(contentPadding = 16.dp) {
                        NexusRichContent(file.content)
                    }
                } else {
                    NexusCodeBlock(language = file.language, code = file.content)
                }
            }
        }
    }
}

@Composable
private fun GhIssuesTab(
    liveRepo: GitHubRepoLiveBundle?,
    filter: String,
    onChangeFilter: (String) -> Unit,
    onToggleIssueState: (GitHubIssue) -> Unit,
    onNewIssue: () -> Unit
) {
    val nc = NexusTheme.colors
    val issues = liveRepo?.issues.orEmpty().filter { filter == "all" || it.state == filter }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("open", "closed", "all").forEach { st ->
                        FilterChip(
                            selected = filter == st,
                            onClick = { onChangeFilter(st) },
                            label = { Text(st.replaceFirstChar { it.uppercase() }) }
                        )
                    }
                }
                Button(onClick = onNewIssue, modifier = Modifier.testTag("gh_new_issue_button")) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Issue", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
        if (issues.isEmpty()) {
            item {
                NexusEmptyState(
                    icon = Icons.Rounded.BugReport,
                    title = "No $filter issues",
                    subtitle = "Open a new issue directly on GitHub."
                )
            }
        } else {
            items(issues, key = { it.number }) { issue ->
                val isOpen = issue.state == "open"
                NexusGlassCard(contentPadding = 14.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                            NexusBadge(
                                label = "#${issue.number} ${issue.state.uppercase()}",
                                color = if (isOpen) nc.accentMint else nc.accentViolet,
                                containerColor = if (isOpen) nc.mintMuted else nc.violetMuted
                            )
                            Text(
                                text = issue.authorLogin,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(onClick = { onToggleIssueState(issue) }) {
                            Text(if (isOpen) "Close" else "Reopen")
                        }
                    }
                    Text(issue.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
                    if (issue.body.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(issue.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 3, overflow = TextOverflow.Ellipsis)
                    }
                    if (issue.labels.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                            issue.labels.forEach { lbl ->
                                NexusBadge(label = lbl, color = nc.accentCyan, containerColor = nc.cyanMuted)
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
private fun GhPullsTab(liveRepo: GitHubRepoLiveBundle?) {
    val nc = NexusTheme.colors
    val pulls = liveRepo?.pulls.orEmpty()
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (pulls.isEmpty()) {
            item {
                NexusEmptyState(
                    icon = Icons.AutoMirrored.Rounded.CallMerge,
                    title = "No pull requests",
                    subtitle = "Pull requests for this repository will appear here."
                )
            }
        } else {
            items(pulls, key = { it.number }) { pr ->
                val (label, color, bg) = when {
                    pr.isMerged -> Triple("MERGED", nc.accentViolet, nc.violetMuted)
                    pr.isDraft -> Triple("DRAFT", MaterialTheme.colorScheme.onSurfaceVariant, nc.subtleFill)
                    pr.state == "open" -> Triple("OPEN", nc.accentMint, nc.mintMuted)
                    else -> Triple("CLOSED", nc.accentCoral, nc.coralMuted)
                }
                NexusGlassCard(contentPadding = 14.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NexusBadge(label = "#${pr.number} $label", color = color, containerColor = bg)
                        Text("@${pr.authorLogin}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.weight(1f))
                        Text(formatRelativeTime(pr.updatedAtMillis), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(pr.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${pr.headBranch} → ${pr.baseBranch}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily, color = nc.accentCyan)
                    )
                }
            }
        }
    }
}

@Composable
private fun GhActionsTab(liveRepo: GitHubRepoLiveBundle?, onRerun: (Long) -> Unit) {
    val nc = NexusTheme.colors
    val runs = liveRepo?.runs.orEmpty()
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (runs.isEmpty()) {
            item {
                NexusEmptyState(
                    icon = Icons.Rounded.PlayArrow,
                    title = "No workflow runs",
                    subtitle = "GitHub Actions CI & release runs will appear here once triggered."
                )
            }
        } else {
            items(runs, key = { it.id }) { run ->
                val isSuccess = run.conclusion == "success"
                val isFailure = run.conclusion == "failure" || run.conclusion == "cancelled"
                val (statusLabel, color, bg) = when {
                    run.status != "completed" -> Triple(run.status.uppercase(), nc.accentAmber, nc.amberMuted)
                    isSuccess -> Triple("PASSED", nc.accentMint, nc.mintMuted)
                    isFailure -> Triple(run.conclusion.uppercase(), nc.accentCoral, nc.coralMuted)
                    else -> Triple("DONE", nc.accentCyan, nc.cyanMuted)
                }
                NexusGlassCard(contentPadding = 14.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(
                            imageVector = if (isSuccess) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = color,
                            modifier = Modifier.size(22.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${run.name} #${run.runNumber}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
                            Text(
                                text = "${run.headBranch} · @${run.actorLogin} · ${formatRelativeTime(run.updatedAtMillis)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        NexusBadge(label = statusLabel, color = color, containerColor = bg)
                    }
                    if (run.status == "completed") {
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(onClick = { onRerun(run.id) }) {
                            Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Re-run workflow", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GhCommitsTab(liveRepo: GitHubRepoLiveBundle?, branch: String) {
    val nc = NexusTheme.colors
    val commits = liveRepo?.commits.orEmpty()
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (commits.isEmpty()) {
            item {
                NexusEmptyState(
                    icon = Icons.Rounded.History,
                    title = "No commits found",
                    subtitle = "No recent commits on branch $branch."
                )
            }
        } else {
            items(commits, key = { it.sha }) { c ->
                NexusGlassCard(contentPadding = 13.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(nc.accentCyan))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(c.message, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium), maxLines = 2)
                            Text(
                                text = "@${c.authorName} · ${formatRelativeTime(c.createdAtMillis)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        NexusBadge(label = c.shortHash, color = nc.accentViolet, containerColor = nc.violetMuted)
                    }
                }
            }
        }
    }
}

@Composable
private fun GhNewFileDialog(
    currentDir: String,
    branch: String,
    onDismiss: () -> Unit,
    onCommit: (path: String, content: String, message: String) -> Unit
) {
    var path by remember { mutableStateOf(if (currentDir.isBlank()) "" else "$currentDir/") }
    var content by remember { mutableStateOf("") }
    var commitMsg by remember { mutableStateOf("Add new file") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create File on $branch") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = path,
                    onValueChange = { path = it },
                    label = { Text("Path") },
                    placeholder = { Text("docs/notes.md") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Content") },
                    minLines = 4,
                    textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = commitMsg,
                    onValueChange = { commitMsg = it },
                    label = { Text("Commit message") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onCommit(path.trim(), content, commitMsg.trim()) },
                enabled = path.trim().isNotEmpty() && !path.contains("..")
            ) { Text("Commit") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun GhNewIssueDialog(
    onDismiss: () -> Unit,
    onCreate: (title: String, body: String, labelsCsv: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var labels by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New GitHub Issue") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(body, { body = it }, label = { Text("Description") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(labels, { labels = it }, label = { Text("Labels (comma separated)") }, placeholder = { Text("bug, enhancement") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = { onCreate(title.trim(), body.trim(), labels) }, enabled = title.isNotBlank()) { Text("Open Issue") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun GhRepoSettingsDialog(
    initialDescription: String,
    initialPrivate: Boolean,
    onDismiss: () -> Unit,
    onSave: (description: String, isPrivate: Boolean) -> Unit
) {
    var desc by remember { mutableStateOf(initialDescription) }
    var isPrivate by remember { mutableStateOf(initialPrivate) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Repository Settings") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(desc, { desc = it }, label = { Text("Description") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Private repository", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = isPrivate, onCheckedChange = { isPrivate = it })
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(desc, isPrivate) }) { Text("Save to GitHub") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
