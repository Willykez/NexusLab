package com.example.feature.explore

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.FolderCopy
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.database.ArticleEntity
import com.example.core.database.EventEntity
import com.example.core.database.ExperimentEntity
import com.example.core.database.IdeaCommentEntity
import com.example.core.database.IdeaEntity
import com.example.core.database.ProjectDesignEntity
import com.example.core.database.ProjectEntity
import com.example.core.database.ProjectTaskEntity
import com.example.core.database.ThoughtEntity
import com.example.core.database.ThoughtReplyEntity
import com.example.core.designsystem.CosmicCyan
import com.example.core.designsystem.CosmicViolet
import com.example.core.github.GitHubConnectionState
import com.example.ui.theme.NexusTheme
import kotlinx.coroutines.flow.Flow

internal enum class ExploreTab(
    val label: String,
    val icon: ImageVector,
    val fabLabel: String?
) {
    PROJECTS("Repos", Icons.Rounded.FolderCopy, "New Issue"),
    THOUGHTS("Thoughts", Icons.Rounded.AutoAwesome, "Thought"),
    IDEAS("Ideas", Icons.Rounded.Lightbulb, "New Idea"),
    KNOWLEDGE("Docs", Icons.Rounded.MenuBook, "New Doc"),
    LAB("Lab", Icons.Rounded.Science, "Snippet"),
    EVENTS("Events", Icons.Rounded.CalendarMonth, null)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreScreen(
    ideas: List<IdeaEntity>,
    articles: List<ArticleEntity>,
    experiments: List<ExperimentEntity>,
    projects: List<ProjectEntity>,
    allTasks: List<ProjectTaskEntity>,
    allDesigns: List<ProjectDesignEntity> = emptyList(),
    thoughts: List<ThoughtEntity> = emptyList(),
    events: List<EventEntity>,
    memberNames: List<String> = emptyList(),
    initialTabName: String? = null,
    onInitialTabConsumed: () -> Unit = {},
    observeIdeaComments: (String) -> Flow<List<IdeaCommentEntity>>,
    observeThoughtReplies: (String) -> Flow<List<ThoughtReplyEntity>>,
    onVoteIdea: (IdeaEntity, Int) -> Unit,
    onCreateIdea: (String, String, String) -> Unit,
    onAddIdeaComment: (IdeaEntity, String) -> Unit,
    onAddEntityComment: (String, String) -> Unit = { _, _ -> },
    onConvertIdeaToProject: (IdeaEntity) -> Unit,
    onSaveArticle: (ArticleEntity?, String, String, String, String, String) -> Unit,
    onRestoreArticleVersion: (ArticleEntity, String, Int) -> Unit,
    onCreateExperiment: (String, String, String, String, String) -> Unit,
    onOpenProject: (ProjectEntity) -> Unit = {},
    onToggleProjectStar: (ProjectEntity) -> Unit = {},
    onCreateTask: (String, String, String, Int) -> Unit,
    onCycleTaskStatus: (ProjectTaskEntity) -> Unit,
    onCreateThought: (String, String) -> Unit = { _, _ -> },
    onToggleThoughtLike: (ThoughtEntity) -> Unit = {},
    onToggleThoughtBookmark: (ThoughtEntity) -> Unit = {},
    onAddThoughtReply: (ThoughtEntity, String) -> Unit = { _, _ -> },
    onToggleEventRsvp: (EventEntity) -> Unit,
    onOpenLiveSession: (String) -> Unit,
    onStartProjectStandup: (String) -> Unit = {},
    gitHubState: GitHubConnectionState = GitHubConnectionState(),
    onOpenGitHubSheet: () -> Unit = {},
    onSyncGitHub: () -> Unit = {},
    onCreateGitHubRepo: () -> Unit = {}
) {
    val nc = NexusTheme.colors
    val teamList = remember(memberNames) {
        memberNames.ifEmpty { listOf("WILLYKEZ", "DIZAKI", "MCHIBULA", "GALAXY", "ZAWADI") }
    }

    var activeTab by remember { mutableStateOf(ExploreTab.PROJECTS) }
    var searchQuery by remember { mutableStateOf("") }

    androidx.compose.runtime.LaunchedEffect(initialTabName) {
        if (initialTabName != null) {
            ExploreTab.entries.firstOrNull { it.name.equals(initialTabName, true) }?.let {
                activeTab = it
            }
            onInitialTabConsumed()
        }
    }

    var showNewIdeaDialog by remember { mutableStateOf(false) }
    var showNewThoughtDialog by remember { mutableStateOf(false) }
    var selectedIdea by remember { mutableStateOf<IdeaEntity?>(null) }
    var commentTarget by remember { mutableStateOf<Pair<String, String>?>(null) }

    var selectedArticle by remember { mutableStateOf<ArticleEntity?>(null) }
    var editingArticle by remember { mutableStateOf<ArticleEntity?>(null) }
    var showArticleEditor by remember { mutableStateOf(false) }

    var showNewExperimentDialog by remember { mutableStateOf(false) }
    var addTaskProject by remember { mutableStateOf<ProjectEntity?>(null) }

    val tabCounts = remember(ideas.size, articles.size, experiments.size, projects.size, events.size, thoughts.size) {
        mapOf(
            ExploreTab.PROJECTS to projects.size,
            ExploreTab.THOUGHTS to thoughts.size,
            ExploreTab.IDEAS to ideas.size,
            ExploreTab.KNOWLEDGE to articles.size,
            ExploreTab.LAB to experiments.size,
            ExploreTab.EVENTS to events.size
        )
    }

    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButton = {
            val fabText = activeTab.fabLabel
            if (fabText != null && (activeTab != ExploreTab.PROJECTS || projects.isNotEmpty())) {
                ExtendedFloatingActionButton(
                    onClick = {
                        when (activeTab) {
                            ExploreTab.PROJECTS -> addTaskProject = projects.firstOrNull()
                            ExploreTab.THOUGHTS -> showNewThoughtDialog = true
                            ExploreTab.IDEAS -> showNewIdeaDialog = true
                            ExploreTab.KNOWLEDGE -> {
                                editingArticle = null
                                showArticleEditor = true
                            }
                            ExploreTab.LAB -> showNewExperimentDialog = true
                            ExploreTab.EVENTS -> Unit
                        }
                    },
                    icon = { Icon(Icons.Rounded.Add, contentDescription = fabText) },
                    text = { Text(fabText, fontWeight = FontWeight.SemiBold) },
                    containerColor = nc.accentViolet,
                    contentColor = Color.White,
                    modifier = Modifier
                        .padding(bottom = 68.dp)
                        .testTag("explore_fab")
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Persistent Modern Explore Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 14.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Explore Hub",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Ideas, versioned docs, code lab, projects & events",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(nc.violetMuted)
                            .border(1.dp, nc.accentViolet.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "${tabCounts.values.sum()} items",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = nc.accentViolet,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }

                // Universal Search Field
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            "Search ${activeTab.label.lowercase()}...",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Outlined.Search,
                            contentDescription = stringResource(R.string.cd_search),
                            tint = nc.accentViolet
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    Icons.Outlined.Close,
                                    contentDescription = "Clear search",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = nc.glassSurface,
                        unfocusedContainerColor = nc.glassSurface,
                        focusedBorderColor = nc.accentViolet,
                        unfocusedBorderColor = nc.glassBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("explore_search_input")
                )

                // Interactive KPI Tab Switcher Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ExploreTab.entries.forEach { tab ->
                        val selected = activeTab == tab
                        val count = tabCounts[tab] ?: 0
                        val accent = when (tab) {
                            ExploreTab.PROJECTS -> nc.accentMint
                            ExploreTab.THOUGHTS -> nc.accentPink
                            ExploreTab.IDEAS -> nc.accentAmber
                            ExploreTab.KNOWLEDGE -> nc.accentCyan
                            ExploreTab.LAB -> nc.accentViolet
                            ExploreTab.EVENTS -> nc.accentCoral
                        }
                        val muted = when (tab) {
                            ExploreTab.PROJECTS -> nc.mintMuted
                            ExploreTab.THOUGHTS -> nc.pinkMuted
                            ExploreTab.IDEAS -> nc.amberMuted
                            ExploreTab.KNOWLEDGE -> nc.cyanMuted
                            ExploreTab.LAB -> nc.violetMuted
                            ExploreTab.EVENTS -> nc.coralMuted
                        }

                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (selected) {
                                        if (nc.isDark) Brush.linearGradient(listOf(accent.copy(alpha = 0.28f), nc.glassElevated))
                                        else Brush.linearGradient(listOf(muted, muted))
                                    } else {
                                        Brush.linearGradient(listOf(nc.glassSurface, nc.glassSurface))
                                    }
                                )
                                .border(
                                    width = if (selected) 1.4.dp else 1.dp,
                                    color = if (selected) accent.copy(alpha = 0.75f) else nc.glassBorder,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable { activeTab = tab }
                                .padding(horizontal = 12.dp, vertical = 9.dp)
                                .testTag("explore_tab_${tab.name.lowercase()}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) accent.copy(alpha = 0.20f) else nc.subtleFill),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = null,
                                    tint = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                maxLines = 1
                            )
                            Text(
                                text = "$count",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }

            // Tab Content Area with smooth crossfade
            AnimatedContent(
                targetState = activeTab,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "explore_tab_content",
                modifier = Modifier.weight(1f)
            ) { tab ->
                when (tab) {
                    ExploreTab.PROJECTS -> ExploreProjectsTab(
                        projects = projects,
                        allTasks = allTasks,
                        allDesigns = allDesigns,
                        teamList = teamList,
                        searchQuery = searchQuery,
                        gitHubState = gitHubState,
                        onOpenGitHubSheet = onOpenGitHubSheet,
                        onSyncGitHub = onSyncGitHub,
                        onCreateGitHubRepo = onCreateGitHubRepo,
                        onOpenProject = onOpenProject,
                        onToggleStar = onToggleProjectStar,
                        onAddTask = { addTaskProject = it },
                        onCycleTaskStatus = onCycleTaskStatus,
                        onCommentProject = { commentTarget = it.id to it.name },
                        onStartProjectStandup = onStartProjectStandup
                    )
                    ExploreTab.THOUGHTS -> ExploreThoughtsTab(
                        thoughts = thoughts,
                        searchQuery = searchQuery,
                        observeReplies = observeThoughtReplies,
                        onToggleLike = onToggleThoughtLike,
                        onToggleBookmark = onToggleThoughtBookmark,
                        onAddReply = onAddThoughtReply,
                        onCreateThought = { showNewThoughtDialog = true }
                    )
                    ExploreTab.IDEAS -> ExploreIdeasTab(
                        ideas = ideas,
                        searchQuery = searchQuery,
                        onVote = onVoteIdea,
                        onOpenIdea = { selectedIdea = it },
                        onCreateIdea = { showNewIdeaDialog = true }
                    )
                    ExploreTab.KNOWLEDGE -> ExploreKnowledgeTab(
                        articles = articles,
                        searchQuery = searchQuery,
                        onOpenArticle = { selectedArticle = it },
                        onCommentArticle = { commentTarget = it.id to it.title }
                    )
                    ExploreTab.LAB -> ExploreLabTab(
                        experiments = experiments,
                        searchQuery = searchQuery,
                        onCommentExperiment = { commentTarget = it.id to it.title }
                    )
                    ExploreTab.EVENTS -> ExploreEventsTab(
                        events = events,
                        searchQuery = searchQuery,
                        onToggleRsvp = onToggleEventRsvp,
                        onOpenLiveSession = onOpenLiveSession
                    )
                }
            }
        }
    }

    // Shared Comments Sheet
    val cTarget = commentTarget
    if (cTarget != null) {
        val comments by remember(cTarget.first) { observeIdeaComments(cTarget.first) }
            .collectAsStateWithLifecycle(initialValue = emptyList())
        EntityCommentsSheet(
            title = cTarget.second,
            comments = comments,
            onDismiss = { commentTarget = null },
            onPostComment = { onAddEntityComment(cTarget.first, it) }
        )
    }

    // Idea Detail Sheet
    val currentIdea = selectedIdea
    if (currentIdea != null) {
        val comments by remember(currentIdea.id) { observeIdeaComments(currentIdea.id) }
            .collectAsStateWithLifecycle(initialValue = emptyList())
        IdeaDetailSheet(
            idea = currentIdea,
            comments = comments,
            onDismiss = { selectedIdea = null },
            onAddComment = { onAddIdeaComment(currentIdea, it) },
            onConvertToProject = {
                onConvertIdeaToProject(currentIdea)
                selectedIdea = null
                activeTab = ExploreTab.PROJECTS
            }
        )
    }

    // Article Reader + History Sheet
    val currentArticle = selectedArticle
    if (currentArticle != null) {
        ArticleReaderSheet(
            article = currentArticle,
            onDismiss = { selectedArticle = null },
            onEdit = {
                editingArticle = currentArticle
                selectedArticle = null
                showArticleEditor = true
            },
            onRestore = { body, fromVersion ->
                onRestoreArticleVersion(currentArticle, body, fromVersion)
                selectedArticle = null
            }
        )
    }

    if (showNewIdeaDialog) {
        NewIdeaDialog(
            onDismiss = { showNewIdeaDialog = false },
            onSubmit = { t, d, tags ->
                onCreateIdea(t, d, tags)
                showNewIdeaDialog = false
            }
        )
    }

    if (showNewThoughtDialog) {
        NewThoughtDialog(
            onDismiss = { showNewThoughtDialog = false },
            onPost = { cat, body ->
                onCreateThought(cat, body)
                showNewThoughtDialog = false
            }
        )
    }

    if (showArticleEditor) {
        ArticleEditorDialog(
            existing = editingArticle,
            onDismiss = { showArticleEditor = false },
            onPublish = { t, s, c, b, r ->
                onSaveArticle(editingArticle, t, s, c, b, r)
                showArticleEditor = false
            }
        )
    }

    if (showNewExperimentDialog) {
        NewExperimentDialog(
            onDismiss = { showNewExperimentDialog = false },
            onSave = { t, d, l, f, c ->
                onCreateExperiment(t, d, l, f, c)
                showNewExperimentDialog = false
            }
        )
    }

    val taskProj = addTaskProject
    if (taskProj != null) {
        AddTaskDialog(
            project = taskProj,
            teamList = teamList,
            onDismiss = { addTaskProject = null },
            onAdd = { title, assignee ->
                onCreateTask(taskProj.id, title, assignee, 2)
                addTaskProject = null
            }
        )
    }
}
