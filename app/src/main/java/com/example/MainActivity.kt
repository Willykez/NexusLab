package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.data.NexusRepository
import com.example.core.data.NexusViewModel
import com.example.core.data.ThemeMode
import com.example.core.database.ChannelEntity
import com.example.core.database.LiveSessionEntity
import com.example.core.database.MemberEntity
import com.example.core.designsystem.CosmicCyan
import com.example.core.designsystem.CosmicViolet
import com.example.core.designsystem.NexusCosmicBackground
import com.example.feature.auth.InviteGateScreen
import com.example.feature.connect.ConnectScreen
import com.example.feature.connect.MessagingScreen
import com.example.feature.explore.CreateGitHubRepoDialog
import com.example.feature.explore.ExploreScreen
import com.example.feature.explore.GitHubConnectionSheet
import com.example.feature.explore.GitHubRepoDetailScreen
import com.example.feature.explore.ProjectDetailScreen
import com.example.feature.home.HomeScreen
import com.example.feature.home.NotificationsSheet
import com.example.feature.live.DirectCallScreen
import com.example.feature.live.LiveLobbyScreen
import com.example.feature.live.LiveStageRoomScreen
import com.example.feature.live.VideoMeetingRoomScreen
import com.example.feature.profile.ProfileScreen
import com.example.ui.theme.NexusLabTheme
import com.example.ui.theme.NexusTheme

private enum class TopDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("home", "Home", Icons.Rounded.Home, Icons.Outlined.Home),
    CONNECT("connect", "Connect", Icons.Rounded.Forum, Icons.Outlined.Forum),
    LIVE("live", "Live", Icons.Rounded.GraphicEq, Icons.Outlined.GraphicEq),
    EXPLORE("explore", "Explore", Icons.Rounded.Explore, Icons.Outlined.Explore),
    PROFILE("profile", "Profile", Icons.Rounded.Person, Icons.Outlined.Person)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: NexusViewModel = viewModel()
            val themeMode by vm.themeMode.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val darkTheme = when (themeMode) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
            }
            NexusLabTheme(darkTheme = darkTheme) {
                NexusLabApp(vm = vm, themeMode = themeMode, darkTheme = darkTheme)
            }
        }
    }
}

@Composable
private fun NexusLabApp(
    vm: NexusViewModel,
    themeMode: ThemeMode,
    darkTheme: Boolean
) {
    val isUnlocked by vm.isUnlocked.collectAsStateWithLifecycle()
    val toast by vm.toastMessage.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(toast) {
        val msg = toast
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            vm.consumeToast()
        }
    }

    if (!isUnlocked) {
        InviteGateScreen(
            onVerifyCode = { code, onError -> vm.attemptInviteUnlock(code, onError) }
        )
        return
    }

    val communities by vm.communities.collectAsStateWithLifecycle()
    val activeCommunityId by vm.activeCommunityId.collectAsStateWithLifecycle()
    val members by vm.members.collectAsStateWithLifecycle()
    val invitations by vm.invitations.collectAsStateWithLifecycle()
    val spaces by vm.spaces.collectAsStateWithLifecycle()
    val channels by vm.channels.collectAsStateWithLifecycle()
    val allMessages by vm.allMessages.collectAsStateWithLifecycle()
    val bookmarkedMessages by vm.bookmarkedMessages.collectAsStateWithLifecycle()
    val liveSessions by vm.liveSessions.collectAsStateWithLifecycle()
    val ideas by vm.ideas.collectAsStateWithLifecycle()
    val articles by vm.articles.collectAsStateWithLifecycle()
    val experiments by vm.experiments.collectAsStateWithLifecycle()
    val projects by vm.projects.collectAsStateWithLifecycle()
    val allTasks by vm.allTasks.collectAsStateWithLifecycle()
    val allDesigns by vm.allDesigns.collectAsStateWithLifecycle()
    val thoughts by vm.thoughts.collectAsStateWithLifecycle()
    val events by vm.events.collectAsStateWithLifecycle()
    val notifications by vm.notifications.collectAsStateWithLifecycle()
    val auditLogs by vm.auditLogs.collectAsStateWithLifecycle()
    val pendingOps by vm.pendingOperations.collectAsStateWithLifecycle()
    val gitHubState by vm.gitHubState.collectAsStateWithLifecycle()
    val gitHubLiveRepo by vm.gitHubLiveRepo.collectAsStateWithLifecycle()
    val gitHubDirPath by vm.gitHubDirPath.collectAsStateWithLifecycle()
    val gitHubBusy by vm.gitHubBusy.collectAsStateWithLifecycle()
    val gitHubOpenFile by vm.gitHubOpenFile.collectAsStateWithLifecycle()

    val currentUser = remember(members, activeCommunityId) { vm.currentUser }
    val activeCommunity = remember(communities, activeCommunityId) {
        communities.firstOrNull { it.id == activeCommunityId } ?: communities.firstOrNull()
    }
    val canCreateChannel = currentUser.role.lowercase() in setOf("owner", "admin", "moderator")
    val canModerateLive = currentUser.role.lowercase() in setOf("owner", "admin", "moderator")

    var currentTab by remember { mutableStateOf(TopDestination.HOME) }
    var openChannelId by remember { mutableStateOf<String?>(null) }
    var openLiveSessionId by remember { mutableStateOf<String?>(null) }
    var openProjectId by remember { mutableStateOf<String?>(null) }
    var activeCall by remember { mutableStateOf<Pair<MemberEntity, Boolean>?>(null) }
    var showNotifications by remember { mutableStateOf(false) }
    var showGitHubSheet by remember { mutableStateOf(false) }
    var showCreateGitHubRepo by remember { mutableStateOf(false) }
    var exploreInitialTab by remember { mutableStateOf<String?>(null) }
    var pendingSwitchSession by remember { mutableStateOf<LiveSessionEntity?>(null) }

    val findPeerForChannel: (ChannelEntity) -> MemberEntity? = { ch ->
        if (!ch.isDirectMessage) null
        else members.firstOrNull {
            !it.isCurrentUser && (
                ch.id.equals("dm-${it.username}", ignoreCase = true) ||
                    ch.name.equals(it.fullName, ignoreCase = true) ||
                    ch.name.equals(it.username, ignoreCase = true)
                )
        }
    }

    val handleOpenLiveSession: (String) -> Unit = { sessionId ->
        val target = liveSessions.firstOrNull { it.id == sessionId }
        if (target != null && target.status == "LIVE") {
            val conflicting = liveSessions.firstOrNull {
                it.status == "LIVE" && it.id != target.id &&
                    NexusRepository.parseCsv(it.participantIdsCsv).contains(currentUser.id)
            }
            if (conflicting != null) {
                pendingSwitchSession = target
            } else {
                vm.joinOrSwitchLiveSession(target) { joinedId -> openLiveSessionId = joinedId }
            }
        } else {
            openLiveSessionId = sessionId
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 720.dp
        val activeChannel = channels.firstOrNull { it.id == openChannelId }
        val activeLiveSession = liveSessions.firstOrNull { it.id == openLiveSessionId }
        val openProject = projects.firstOrNull { it.id == openProjectId }
        val callState = activeCall

        // 1:1 Voice / Video Call overlay (highest priority)
        if (callState != null) {
            val (peer, isVideo) = callState
            DirectCallScreen(
                peer = peer,
                currentUser = currentUser,
                initialVideo = isVideo,
                onEndCall = { finalVideo, durationSec ->
                    vm.logDirectCall(peer, finalVideo, durationSec)
                    activeCall = null
                }
            )
            return@BoxWithConstraints
        }

        // Live Room / Video Meeting overlay
        if (activeLiveSession != null) {
            if (activeLiveSession.type == "VIDEO") {
                VideoMeetingRoomScreen(
                    session = activeLiveSession,
                    currentUser = currentUser,
                    members = members,
                    canModerate = canModerateLive,
                    onBack = { openLiveSessionId = null },
                    onEndSession = {
                        vm.endLiveSession(activeLiveSession)
                        openLiveSessionId = null
                    }
                )
            } else {
                LiveStageRoomScreen(
                    session = activeLiveSession,
                    currentUser = currentUser,
                    members = members,
                    canModerate = canModerateLive,
                    onBack = { openLiveSessionId = null },
                    onSaveNotes = { vm.updateLiveNotes(activeLiveSession, it) },
                    onEndSession = {
                        vm.endLiveSession(activeLiveSession)
                        openLiveSessionId = null
                    }
                )
            }
            return@BoxWithConstraints
        }

        // Repository Detail overlay (live GitHub control vs local project workspace)
        if (openProject != null) {
            if (openProject.isGitHubLinked && gitHubState.isConnected) {
                GitHubRepoDetailScreen(
                    project = openProject,
                    liveRepo = gitHubLiveRepo?.takeIf { it.fullName == openProject.githubFullName },
                    currentDirPath = gitHubDirPath,
                    openFile = gitHubOpenFile,
                    isBusy = gitHubBusy,
                    onBack = {
                        vm.clearGitHubLiveRepo()
                        openProjectId = null
                    },
                    onRefresh = { branch -> vm.loadGitHubRepo(openProject, branch) },
                    onToggleStar = { vm.toggleProjectStar(openProject) },
                    onBrowseDir = { path, branch -> vm.browseGitHubDir(openProject, path, branch) },
                    onOpenFile = { path, branch -> vm.openGitHubFile(openProject, path, branch) },
                    onCloseFile = { vm.closeGitHubFile() },
                    onCommitFile = { path, branch, content, msg, sha ->
                        vm.commitGitHubFile(openProject, path, branch, content, msg, sha)
                    },
                    onCreateIssue = { title, body, labels -> vm.createGitHubIssue(openProject, title, body, labels) },
                    onToggleIssueState = { issue -> vm.toggleGitHubIssueState(openProject, issue) },
                    onRerunWorkflow = { runId -> vm.rerunGitHubWorkflow(openProject, runId) },
                    onUpdateRepoSettings = { desc, priv -> vm.updateGitHubRepo(openProject, desc, priv) },
                    onStartStandup = { title ->
                        vm.startQuickLiveSession(title, "VIDEO") { id ->
                            vm.clearGitHubLiveRepo()
                            openProjectId = null
                            openLiveSessionId = id
                        }
                    }
                )
            } else {
                val projFiles by remember(openProject.id) { vm.observeProjectFiles(openProject.id) }
                    .collectAsStateWithLifecycle(initialValue = emptyList())
                val projCommits by remember(openProject.id) { vm.observeProjectCommits(openProject.id) }
                    .collectAsStateWithLifecycle(initialValue = emptyList())
                val projDesigns by remember(openProject.id) { vm.observeProjectDesigns(openProject.id) }
                    .collectAsStateWithLifecycle(initialValue = emptyList())
                val projTasks = remember(allTasks, openProject.id) {
                    allTasks.filter { it.projectId == openProject.id }
                }
                ProjectDetailScreen(
                    project = openProject,
                    files = projFiles,
                    tasks = projTasks,
                    designs = projDesigns,
                    commits = projCommits,
                    members = members,
                    currentUser = currentUser,
                    onBack = { openProjectId = null },
                    onToggleStar = { vm.toggleProjectStar(openProject) },
                    onCreateFile = { path, lang, content, msg ->
                        vm.createProjectFile(openProject.id, path, lang, content, msg)
                    },
                    onCreateTask = { title, assignee, priority, desc, labels ->
                        vm.createTask(openProject.id, title, assignee, priority, desc, labels)
                    },
                    onCycleTaskStatus = { vm.cycleTaskStatus(it) },
                    onDeleteTask = { vm.deleteTask(it) },
                    onCreateDesign = { title, category, screenName, spec, accentHex ->
                        vm.createProjectDesign(openProject.id, title, category, screenName, spec, accentHex)
                    },
                    onToggleDesignLike = { vm.toggleDesignLike(it) },
                    onCycleDesignStatus = { vm.cycleDesignStatus(it) },
                    onStartStandup = { title ->
                        vm.startQuickLiveSession(title, "VIDEO") { id ->
                            openProjectId = null
                            openLiveSessionId = id
                        }
                    },
                    onCallMember = { member, isVideo ->
                        openProjectId = null
                        activeCall = member to isVideo
                    }
                )
            }
            return@BoxWithConstraints
        }

        if (!isExpanded && activeChannel != null) {
            val msgs by remember(activeChannel.id) { vm.observeChannelMessages(activeChannel.id) }
                .collectAsStateWithLifecycle(initialValue = emptyList())
            val dmPeer = remember(activeChannel, members) { findPeerForChannel(activeChannel) }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                MessagingScreen(
                    channel = activeChannel,
                    messages = msgs,
                    allMessages = allMessages,
                    showBackButton = true,
                    onBack = { openChannelId = null },
                    onSendMessage = { content, parentId -> vm.sendMessage(activeChannel.id, content, parentId) },
                    onToggleReaction = { msg, emoji -> vm.toggleReaction(msg, emoji) },
                    onToggleBookmark = { msg -> vm.toggleBookmark(msg) },
                    observeThreadReplies = { vm.observeThreadReplies(it) },
                    onStartVideoCall = { title -> vm.startQuickLiveSession(title, "VIDEO") { openLiveSessionId = it } },
                    onStartVoiceStage = { title -> vm.startQuickLiveSession(title, "STAGE") { openLiveSessionId = it } },
                    onStartDirectCall = if (dmPeer != null) { isVideo -> activeCall = dmPeer to isVideo } else null
                )
            }
            return@BoxWithConstraints
        }

        val contentBlock: @Composable (Modifier) -> Unit = { mod ->
            Box(modifier = mod) {
                when (currentTab) {
                    TopDestination.HOME -> HomeScreen(
                        community = activeCommunity,
                        memberCount = members.size,
                        members = members,
                        memberNames = members.map { it.username.ifBlank { it.fullName } },
                        channelCount = channels.count { !it.isDirectMessage },
                        ideaCount = ideas.size,
                        projectCount = projects.size,
                        pendingOpsCount = pendingOps.size,
                        unreadNotifications = notifications.filter { !it.isRead },
                        liveSessions = liveSessions,
                        upcomingEvents = events,
                        recentMessages = allMessages.filter { it.parentMessageId == null },
                        latestThought = thoughts.firstOrNull(),
                        onOpenLiveSession = handleOpenLiveSession,
                        onStartQuickVideo = { title -> vm.startQuickLiveSession(title, "VIDEO") { openLiveSessionId = it } },
                        onOpenChannel = {
                            vm.clearChannelUnread(it)
                            openChannelId = it
                            currentTab = TopDestination.CONNECT
                        },
                        onNavigateToConnect = { currentTab = TopDestination.CONNECT },
                        onNavigateToExplore = { currentTab = TopDestination.EXPLORE },
                        onNavigateToThoughts = {
                            exploreInitialTab = "THOUGHTS"
                            currentTab = TopDestination.EXPLORE
                        },
                        onNavigateToProjects = {
                            exploreInitialTab = "PROJECTS"
                            currentTab = TopDestination.EXPLORE
                        },
                        onNavigateToLive = { currentTab = TopDestination.LIVE },
                        onNavigateToProfile = { currentTab = TopDestination.PROFILE },
                        onSyncNow = { vm.flushLocalQueue() },
                        onOpenNotifications = { showNotifications = true }
                    )
                    TopDestination.CONNECT -> {
                        if (isExpanded) {
                            val paneChannel = activeChannel ?: channels.firstOrNull()
                            val panePeer = remember(paneChannel, members) { paneChannel?.let(findPeerForChannel) }
                            Row(modifier = Modifier.fillMaxSize()) {
                                Box(modifier = Modifier.width(320.dp).fillMaxHeight()) {
                                    ConnectScreen(
                                        spaces = spaces,
                                        channels = channels,
                                        members = members,
                                        canCreateChannel = canCreateChannel,
                                        selectedChannelId = paneChannel?.id,
                                        onSelectChannel = {
                                            vm.clearChannelUnread(it)
                                            openChannelId = it
                                        },
                                        onCreateChannel = { sp, n, d, t, priv -> vm.createChannel(sp, n, d, t, priv) },
                                        onStartQuickVideo = { title -> vm.startQuickLiveSession(title, "VIDEO") { openLiveSessionId = it } },
                                        onStartQuickStage = { title -> vm.startQuickLiveSession(title, "STAGE") { openLiveSessionId = it } },
                                        onCallMember = { member, isVideo -> activeCall = member to isVideo }
                                    )
                                }
                                VerticalDivider(color = NexusTheme.colors.glassBorder)
                                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                                    if (paneChannel != null) {
                                        val msgs by remember(paneChannel.id) { vm.observeChannelMessages(paneChannel.id) }
                                            .collectAsStateWithLifecycle(initialValue = emptyList())
                                        MessagingScreen(
                                            channel = paneChannel,
                                            messages = msgs,
                                            allMessages = allMessages,
                                            showBackButton = false,
                                            onBack = {},
                                            onSendMessage = { content, parentId -> vm.sendMessage(paneChannel.id, content, parentId) },
                                            onToggleReaction = { msg, emoji -> vm.toggleReaction(msg, emoji) },
                                            onToggleBookmark = { msg -> vm.toggleBookmark(msg) },
                                            observeThreadReplies = { vm.observeThreadReplies(it) },
                                            onStartVideoCall = { title -> vm.startQuickLiveSession(title, "VIDEO") { openLiveSessionId = it } },
                                            onStartVoiceStage = { title -> vm.startQuickLiveSession(title, "STAGE") { openLiveSessionId = it } },
                                            onStartDirectCall = if (panePeer != null) { isVideo -> activeCall = panePeer to isVideo } else null
                                        )
                                    }
                                }
                            }
                        } else {
                            ConnectScreen(
                                spaces = spaces,
                                channels = channels,
                                members = members,
                                canCreateChannel = canCreateChannel,
                                onSelectChannel = {
                                    vm.clearChannelUnread(it)
                                    openChannelId = it
                                },
                                onCreateChannel = { sp, n, d, t, priv -> vm.createChannel(sp, n, d, t, priv) },
                                onStartQuickVideo = { title -> vm.startQuickLiveSession(title, "VIDEO") { openLiveSessionId = it } },
                                onStartQuickStage = { title -> vm.startQuickLiveSession(title, "STAGE") { openLiveSessionId = it } },
                                onCallMember = { member, isVideo -> activeCall = member to isVideo }
                            )
                        }
                    }
                    TopDestination.LIVE -> LiveLobbyScreen(
                        sessions = liveSessions,
                        members = members,
                        currentUserId = currentUser.id,
                        memberNames = members.map { it.username.ifBlank { it.fullName } },
                        onOpenSession = handleOpenLiveSession,
                        onCreateSession = { title, desc, type, now -> vm.createLiveSession(title, desc, type, now) },
                        onQuickStartVideo = { title -> vm.startQuickLiveSession(title, "VIDEO") { openLiveSessionId = it } },
                        onQuickStartStage = { title -> vm.startQuickLiveSession(title, "STAGE") { openLiveSessionId = it } }
                    )
                    TopDestination.EXPLORE -> ExploreScreen(
                        ideas = ideas,
                        articles = articles,
                        experiments = experiments,
                        projects = projects,
                        allTasks = allTasks,
                        allDesigns = allDesigns,
                        thoughts = thoughts,
                        events = events,
                        memberNames = members.map { it.username.ifBlank { it.fullName } },
                        initialTabName = exploreInitialTab,
                        onInitialTabConsumed = { exploreInitialTab = null },
                        observeIdeaComments = { vm.observeIdeaComments(it) },
                        observeThoughtReplies = { vm.observeThoughtReplies(it) },
                        onVoteIdea = { idea, dir -> vm.voteIdea(idea, dir) },
                        onCreateIdea = { t, d, tags -> vm.createIdea(t, d, tags) },
                        onAddIdeaComment = { idea, text -> vm.addIdeaComment(idea, text) },
                        onAddEntityComment = { id, text -> vm.addEntityComment(id, text) },
                        onConvertIdeaToProject = { vm.convertIdeaToProject(it) },
                        onSaveArticle = { ex, t, s, c, b, r -> vm.saveArticle(ex, t, s, c, b, r) },
                        onRestoreArticleVersion = { art, body, from -> vm.restoreArticleVersion(art, body, from) },
                        onCreateExperiment = { t, d, l, f, c -> vm.createExperiment(t, d, l, f, c) },
                        onOpenProject = { openProjectId = it.id },
                        onToggleProjectStar = { vm.toggleProjectStar(it) },
                        onCreateTask = { pid, t, a, p -> vm.createTask(pid, t, a, p) },
                        onCycleTaskStatus = { vm.cycleTaskStatus(it) },
                        onCreateThought = { cat, body -> vm.createThought(cat, body) },
                        onToggleThoughtLike = { vm.toggleThoughtLike(it) },
                        onToggleThoughtBookmark = { vm.toggleThoughtBookmark(it) },
                        onAddThoughtReply = { th, text -> vm.addThoughtReply(th, text) },
                        onToggleEventRsvp = { vm.toggleEventRegistration(it) },
                        onOpenLiveSession = handleOpenLiveSession,
                        onStartProjectStandup = { title -> vm.startQuickLiveSession(title, "VIDEO") { openLiveSessionId = it } },
                        gitHubState = gitHubState,
                        onOpenGitHubSheet = { showGitHubSheet = true },
                        onSyncGitHub = { vm.syncGitHubRepos() },
                        onCreateGitHubRepo = { showCreateGitHubRepo = true }
                    )
                    TopDestination.PROFILE -> ProfileScreen(
                        currentUser = currentUser,
                        communities = communities,
                        activeCommunityId = activeCommunityId,
                        members = members,
                        invitations = invitations,
                        bookmarkedMessages = bookmarkedMessages,
                        auditLogs = auditLogs,
                        pendingOps = pendingOps,
                        themeMode = themeMode,
                        onSelectThemeMode = { vm.setThemeMode(it) },
                        onSelectCommunity = { vm.selectCommunity(it) },
                        onUpdateProfile = { bio, tz -> vm.updateProfile(bio, tz) },
                        onAddMember = { fullName, username, role, bio -> vm.addMember(fullName, username, role, bio) },
                        onCreateInvitation = { email, role -> vm.createInvitation(email, role) },
                        onRevokeInvitation = { vm.revokeInvitation(it) },
                        onFlushSyncQueue = { vm.flushLocalQueue() },
                        onLockToInviteGate = { vm.lockToInviteGate() },
                        onCallMember = { member, isVideo -> activeCall = member to isVideo }
                    )
                }
            }
        }

        NexusCosmicBackground(darkTheme = darkTheme) {
            if (isExpanded) {
                Scaffold(
                    containerColor = Color.Transparent,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    contentWindowInsets = WindowInsets.safeDrawing
                ) { padding ->
                    Row(modifier = Modifier.fillMaxSize().padding(padding)) {
                        NavigationRail(containerColor = NexusTheme.colors.dockFill) {
                            TopDestination.entries.forEach { dest ->
                                val selected = currentTab == dest
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { currentTab = dest },
                                    icon = { Icon(if (selected) dest.selectedIcon else dest.unselectedIcon, contentDescription = dest.label) },
                                    label = { Text(dest.label) },
                                    modifier = Modifier.testTag("nav_${dest.route}")
                                )
                            }
                        }
                        VerticalDivider(color = NexusTheme.colors.glassBorder)
                        contentBlock(Modifier.weight(1f).fillMaxHeight())
                    }
                }
            } else {
                Scaffold(
                    containerColor = Color.Transparent,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    contentWindowInsets = WindowInsets.safeDrawing
                ) { padding ->
                    Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                        contentBlock(Modifier.fillMaxSize())
                        // Glassmorphic Floating Bottom Navigation Dock
                        NexusFloatingBottomDock(
                            currentTab = currentTab,
                            darkTheme = darkTheme,
                            onSelectTab = { currentTab = it },
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .windowInsetsPadding(WindowInsets.navigationBars)
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }

        if (showNotifications) {
            NotificationsSheet(
                notifications = notifications,
                onDismiss = { showNotifications = false },
                onTapNotification = { notif ->
                    vm.markNotificationRead(notif.id)
                    showNotifications = false
                    when (notif.targetType.uppercase()) {
                        "LIVE" -> {
                            val id = notif.targetId.ifBlank {
                                liveSessions.firstOrNull { it.status == "LIVE" }?.id.orEmpty()
                            }
                            if (id.isNotBlank()) handleOpenLiveSession(id) else currentTab = TopDestination.LIVE
                        }
                        "CHANNEL", "CALL", "MESSAGE" -> {
                            if (notif.targetId.isNotBlank() && channels.any { it.id == notif.targetId }) {
                                vm.clearChannelUnread(notif.targetId)
                                openChannelId = notif.targetId
                            }
                            currentTab = TopDestination.CONNECT
                        }
                        "PROJECT" -> {
                            if (notif.targetId.isNotBlank() && projects.any { it.id == notif.targetId }) {
                                openProjectId = notif.targetId
                            } else {
                                exploreInitialTab = "PROJECTS"
                                currentTab = TopDestination.EXPLORE
                            }
                        }
                        "THOUGHT" -> {
                            exploreInitialTab = "THOUGHTS"
                            currentTab = TopDestination.EXPLORE
                        }
                        "IDEA" -> {
                            exploreInitialTab = "IDEAS"
                            currentTab = TopDestination.EXPLORE
                        }
                        "EVENT" -> {
                            exploreInitialTab = "EVENTS"
                            currentTab = TopDestination.EXPLORE
                        }
                        else -> currentTab = TopDestination.HOME
                    }
                },
                onMarkAllRead = { vm.markAllNotificationsRead() },
                onClearRead = { vm.clearReadNotifications() }
            )
        }

        val switchTarget = pendingSwitchSession
        if (switchTarget != null) {
            val currentRoom = liveSessions.firstOrNull {
                it.status == "LIVE" && it.id != switchTarget.id &&
                    NexusRepository.parseCsv(it.participantIdsCsv).contains(currentUser.id)
            }
            AlertDialog(
                onDismissRequest = { pendingSwitchSession = null },
                title = { Text("Switch live room?") },
                text = {
                    Text(
                        "You can only be active in one live room at a time. Joining \"${switchTarget.title}\" will move you out of \"${currentRoom?.title ?: "your current room"}\"."
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            pendingSwitchSession = null
                            vm.joinOrSwitchLiveSession(switchTarget) { id -> openLiveSessionId = id }
                        },
                        modifier = Modifier.testTag("confirm_switch_live_room_button")
                    ) { Text("Switch Room") }
                },
                dismissButton = {
                    TextButton(onClick = { pendingSwitchSession = null }) { Text("Stay") }
                }
            )
        }

        if (showGitHubSheet) {
            GitHubConnectionSheet(
                state = gitHubState,
                onDismiss = { showGitHubSheet = false },
                onConnect = { token -> vm.connectGitHub(token) { showGitHubSheet = false } },
                onSync = { vm.syncGitHubRepos() },
                onOpenNewRepo = { showCreateGitHubRepo = true },
                onDisconnect = { vm.disconnectGitHub() }
            )
        }

        if (showCreateGitHubRepo) {
            CreateGitHubRepoDialog(
                onDismiss = { showCreateGitHubRepo = false },
                onCreate = { name, desc, isPriv, autoInit ->
                    showCreateGitHubRepo = false
                    vm.createGitHubRepo(name, desc, isPriv, autoInit) { created ->
                        openProjectId = created.id
                    }
                }
            )
        }
    }
}

@Composable
private fun NexusFloatingBottomDock(
    currentTab: TopDestination,
    darkTheme: Boolean,
    onSelectTab: (TopDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val nc = NexusTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(30.dp))
            .background(nc.dockFill)
            .border(1.dp, nc.glassBorder, RoundedCornerShape(30.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        TopDestination.entries.forEach { dest ->
            val selected = currentTab == dest
            val activeTint = if (darkTheme) Color.White else nc.accentViolet
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(22.dp))
                    .then(
                        if (selected) {
                            Modifier.background(
                                if (darkTheme) {
                                    Brush.linearGradient(listOf(CosmicViolet.copy(alpha = 0.40f), CosmicCyan.copy(alpha = 0.25f)))
                                } else {
                                    Brush.linearGradient(listOf(nc.violetMuted, nc.cyanMuted))
                                }
                            )
                        } else Modifier
                    )
                    .clickable { onSelectTab(dest) }
                    .padding(vertical = 6.dp)
                    .testTag("nav_${dest.route}")
            ) {
                Icon(
                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                    contentDescription = dest.label,
                    tint = if (selected) activeTint else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = dest.label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.5.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (selected) activeTint else MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    maxLines = 1
                )
            }
        }
    }
}
