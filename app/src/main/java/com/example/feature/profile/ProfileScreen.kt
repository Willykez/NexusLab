package com.example.feature.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.SettingsBrightness
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.data.ThemeMode
import com.example.core.database.AuditLogEntity
import com.example.core.database.CommunityEntity
import com.example.core.database.InvitationEntity
import com.example.core.database.MemberEntity
import com.example.core.database.MessageEntity
import com.example.core.database.PendingOperationEntity
import com.example.core.designsystem.NexusAvatar
import com.example.core.designsystem.NexusBadge
import com.example.core.designsystem.NexusCard
import com.example.core.designsystem.NexusDividerText
import com.example.core.designsystem.NexusGlassCard
import com.example.core.designsystem.NexusGradientAvatar
import com.example.core.designsystem.NexusRoleBadge
import com.example.core.designsystem.formatRelativeTime
import com.example.core.model.SkillItem
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NexusTheme

@Composable
fun ProfileScreen(
    currentUser: MemberEntity,
    communities: List<CommunityEntity>,
    activeCommunityId: String,
    members: List<MemberEntity>,
    invitations: List<InvitationEntity>,
    bookmarkedMessages: List<MessageEntity>,
    auditLogs: List<AuditLogEntity>,
    pendingOps: List<PendingOperationEntity>,
    themeMode: ThemeMode,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onSelectCommunity: (String) -> Unit,
    onUpdateProfile: (bio: String, timezone: String) -> Unit,
    onAddMember: (fullName: String, username: String, role: String, bio: String) -> Unit = { _, _, _, _ -> },
    onCreateInvitation: (email: String, role: String) -> Unit,
    onRevokeInvitation: (InvitationEntity) -> Unit,
    onFlushSyncQueue: () -> Unit,
    onLockToInviteGate: () -> Unit,
    onCallMember: (MemberEntity, Boolean) -> Unit = { _, _ -> }
) {
    val nc = NexusTheme.colors
    val isAdmin = currentUser.role.lowercase() in setOf("owner", "admin")
    val skills = remember(currentUser.skillsSerialized) { parseSkills(currentUser.skillsSerialized) }

    var showEditDialog by remember { mutableStateOf(false) }
    var showAddMemberDialog by remember { mutableStateOf(false) }
    var showInviteDialog by remember { mutableStateOf(false) }
    var showAdminPanel by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Profile", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
                IconButton(onClick = onLockToInviteGate, modifier = Modifier.testTag("profile_lock_gate_button")) {
                    Icon(Icons.Outlined.Lock, contentDescription = "Test invite gate", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // Current User Card
        item {
            com.example.core.designsystem.NexusGlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    com.example.core.designsystem.NexusGradientAvatar(name = currentUser.fullName, size = 58.dp, isOnline = true)
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(currentUser.fullName, style = MaterialTheme.typography.titleMedium)
                            NexusRoleBadge(currentUser.role)
                        }
                        Text(
                            text = "@${currentUser.username} · ${currentUser.timezone}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { showEditDialog = true }) {
                        Icon(Icons.Outlined.Edit, contentDescription = "Edit profile")
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(currentUser.bio, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        // Community Switcher (multi-community architecture demonstration)
        item {
            NexusDividerText("Active Community")
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                communities.forEach { comm ->
                    FilterChip(
                        selected = comm.id == activeCommunityId,
                        onClick = { onSelectCommunity(comm.id) },
                        label = { Text(comm.name) },
                        leadingIcon = if (comm.id == activeCommunityId) {
                            { Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else null
                    )
                }
            }
        }

        // Appearance & Sync Diagnostics
        item {
            NexusGlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        when (themeMode) {
                            ThemeMode.SYSTEM -> Icons.Outlined.SettingsBrightness
                            ThemeMode.LIGHT -> Icons.Outlined.LightMode
                            ThemeMode.DARK -> Icons.Outlined.DarkMode
                        },
                        contentDescription = null,
                        tint = nc.accentViolet
                    )
                    Column {
                        Text("Appearance", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
                        Text(
                            text = themeMode.subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(nc.subtleFill)
                        .border(1.dp, nc.subtleBorder, RoundedCornerShape(14.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ThemeMode.entries.forEach { mode ->
                        val selected = themeMode == mode
                        val icon = when (mode) {
                            ThemeMode.SYSTEM -> Icons.Outlined.SettingsBrightness
                            ThemeMode.LIGHT -> Icons.Outlined.LightMode
                            ThemeMode.DARK -> Icons.Outlined.DarkMode
                        }
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (selected) {
                                        if (nc.isDark) nc.violetMuted else MaterialTheme.colorScheme.surface
                                    } else Color.Transparent
                                )
                                .border(
                                    width = if (selected) 1.dp else 0.dp,
                                    color = if (selected) nc.accentViolet.copy(alpha = 0.55f) else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { onSelectThemeMode(mode) }
                                .padding(vertical = 10.dp)
                                .testTag("theme_mode_${mode.name.lowercase()}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = mode.label,
                                tint = if (selected) nc.accentViolet else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (selected) nc.accentViolet else MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                maxLines = 1
                            )
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                        Icon(Icons.Outlined.Sync, contentDescription = null, tint = if (pendingOps.isEmpty()) nc.accentMint else nc.accentAmber)
                        Column {
                            Text("Offline Sync Queue (${pendingOps.size})", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Local-first mode active · cloud sync optional",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    OutlinedButton(onClick = onFlushSyncQueue) {
                        Text("Reconcile")
                    }
                }
            }
        }

        // Team Members Directory (real founding members + newly added members)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NexusDividerText("Team Members (${members.size})")
                if (isAdmin) {
                    TextButton(
                        onClick = { showAddMemberDialog = true },
                        modifier = Modifier.testTag("profile_add_member_button")
                    ) {
                        Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Add Member")
                    }
                }
            }
        }
        items(members, key = { "member-${it.id}" }) { member ->
            NexusGlassCard(contentPadding = 13.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    NexusGradientAvatar(
                        name = member.fullName,
                        size = 46.dp,
                        isOnline = member.id == currentUser.id || member.role.lowercase() in setOf("owner", "admin", "moderator")
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = member.fullName,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                            )
                            NexusRoleBadge(member.role)
                        }
                        Text(
                            text = "@${member.username} · ${member.timezone}",
                            style = MaterialTheme.typography.labelSmall.copy(color = nc.accentCyan)
                        )
                        if (member.bio.isNotBlank()) {
                            Text(
                                text = member.bio,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2
                            )
                        }
                    }
                    if (member.id != currentUser.id) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { onCallMember(member, false) },
                                modifier = Modifier.testTag("profile_voice_call_${member.username.lowercase()}")
                            ) {
                                Icon(
                                    Icons.Rounded.Call,
                                    contentDescription = "Voice call ${member.fullName}",
                                    tint = nc.accentMint,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(
                                onClick = { onCallMember(member, true) },
                                modifier = Modifier.testTag("profile_video_call_${member.username.lowercase()}")
                            ) {
                                Icon(
                                    Icons.Rounded.Videocam,
                                    contentDescription = "Video call ${member.fullName}",
                                    tint = nc.accentCyan,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Skills Matrix
        if (skills.isNotEmpty()) {
            item { NexusDividerText("Technical Skills (${skills.size})") }
            item {
                NexusCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        skills.forEach { sk ->
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${sk.name} · ${sk.category}", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium))
                                    NexusBadge(
                                        label = sk.learningStatus.uppercase(),
                                        color = if (sk.learningStatus == "teaching") nc.accentMint else nc.accentCyan,
                                        containerColor = if (sk.learningStatus == "teaching") nc.mintMuted else nc.cyanMuted
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { sk.proficiency / 5f },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(5.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = nc.accentViolet,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Administration Section (RBAC gated)
        if (isAdmin) {
            item {
                NexusCard(
                    onClick = { showAdminPanel = !showAdminPanel },
                    borderColor = nc.accentViolet.copy(alpha = 0.45f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Outlined.AdminPanelSettings, contentDescription = null, tint = nc.accentViolet)
                            Column {
                                Text("Administration & Invitations", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
                                Text("${members.size} members · ${invitations.count { it.status == "PENDING" }} pending invites", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Text(if (showAdminPanel) "Hide" else "Manage", style = MaterialTheme.typography.labelLarge.copy(color = nc.accentViolet))
                    }
                }
            }

            if (showAdminPanel) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { showAddMemberDialog = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_add_member_button")
                        ) {
                            Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Add Member")
                        }
                        OutlinedButton(
                            onClick = { showInviteDialog = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_invite_member_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Issue Invite")
                        }
                    }
                }
                items(invitations, key = { it.id }) { inv ->
                    val statusColor = when (inv.status) {
                        "PENDING" -> nc.accentAmber
                        "ACCEPTED" -> nc.accentMint
                        else -> nc.accentCoral
                    }
                    val statusBg = when (inv.status) {
                        "PENDING" -> nc.amberMuted
                        "ACCEPTED" -> nc.mintMuted
                        else -> nc.coralMuted
                    }
                    NexusCard {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(inv.invitedEmail, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "role=${inv.intendedRole} · code=${inv.tokenHint}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                NexusBadge(label = inv.status, color = statusColor, containerColor = statusBg)
                                if (inv.status == "PENDING") {
                                    TextButton(onClick = { onRevokeInvitation(inv) }) {
                                        Text("Revoke", color = nc.accentCoral)
                                    }
                                }
                            }
                        }
                    }
                }

                item { NexusDividerText("Security Audit Log") }
                items(auditLogs.take(5), key = { it.id }) { log ->
                    NexusCard {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Shield, contentDescription = null, tint = nc.accentCyan, modifier = Modifier.size(16.dp))
                            Text(log.action, style = MaterialTheme.typography.labelMedium, color = nc.accentCyan)
                            Spacer(Modifier.weight(1f))
                            Text(formatRelativeTime(log.createdAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("${log.actorName}: ${log.details}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // Bookmarked Messages
        item { NexusDividerText("Bookmarks (${bookmarkedMessages.size})") }
        if (bookmarkedMessages.isEmpty()) {
            item {
                NexusCard {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Outlined.BookmarkBorder, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Bookmark technical answers in Connect to reference them here.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        } else {
            items(bookmarkedMessages.take(4), key = { "bm-${it.id}" }) { bm ->
                NexusCard {
                    Text("${bm.senderName} · ${formatRelativeTime(bm.createdAt)}", style = MaterialTheme.typography.labelSmall, color = nc.accentViolet)
                    Spacer(Modifier.height(4.dp))
                    Text(bm.content.replace(Regex("```[\\s\\S]*?```"), "[code snippet]"), style = MaterialTheme.typography.bodySmall, maxLines = 3)
                }
            }
        }

        // Invitation Gate preview action
        item {
            OutlinedButton(
                onClick = onLockToInviteGate,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Outlined.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text("Preview Invitation-Only Gate")
            }
        }

        item { Spacer(Modifier.height(92.dp)) }
    }

    if (showEditDialog) {
        var bio by remember { mutableStateOf(currentUser.bio) }
        var timezone by remember { mutableStateOf(currentUser.timezone) }
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Edit Profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(bio, { bio = it }, label = { Text("Bio") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(timezone, { timezone = it }, label = { Text("Timezone") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = { onUpdateProfile(bio, timezone); showEditDialog = false }) { Text("Save") }
            },
            dismissButton = { TextButton({ showEditDialog = false }) { Text("Cancel") } }
        )
    }

    if (showInviteDialog) {
        var email by remember { mutableStateOf("") }
        var role by remember { mutableStateOf("member") }
        AlertDialog(
            onDismissRequest = { showInviteDialog = false },
            title = { Text("Issue Secure Invitation") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Invitee email") },
                        placeholder = { Text("developer@example.org") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("member", "moderator", "admin").forEach { r ->
                            FilterChip(selected = role == r, onClick = { role = r }, label = { Text(r.uppercase()) })
                        }
                    }
                    Text(
                        "Only the SHA-256 hash of the generated token is stored in the database.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(onClick = { onCreateInvitation(email, role); showInviteDialog = false }, enabled = email.contains("@")) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Issue")
                }
            },
            dismissButton = { TextButton({ showInviteDialog = false }) { Text("Cancel") } }
        )
    }

    if (showAddMemberDialog) {
        var fullName by remember { mutableStateOf("") }
        var username by remember { mutableStateOf("") }
        var role by remember { mutableStateOf("member") }
        var bio by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddMemberDialog = false },
            title = { Text("Add New Team Member") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text("Full name") },
                        placeholder = { Text("e.g. Asha Juma") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it.uppercase().replace(" ", "") },
                        label = { Text("Nickname / username") },
                        placeholder = { Text("e.g. ASHA") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("member", "moderator", "admin").forEach { r ->
                            FilterChip(selected = role == r, onClick = { role = r }, label = { Text(r.uppercase()) })
                        }
                    }
                    OutlinedTextField(
                        value = bio,
                        onValueChange = { bio = it },
                        label = { Text("Short bio / focus") },
                        placeholder = { Text("Developer, designer, researcher...") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddMember(
                            fullName.trim(),
                            username.trim().ifBlank { fullName.trim().substringBefore(" ").uppercase() },
                            role,
                            bio.trim().ifBlank { "NexusLab community member." }
                        )
                        showAddMemberDialog = false
                    },
                    enabled = fullName.isNotBlank()
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Add")
                }
            },
            dismissButton = { TextButton({ showAddMemberDialog = false }) { Text("Cancel") } }
        )
    }
}

private fun parseSkills(serialized: String): List<SkillItem> {
    if (serialized.isBlank()) return emptyList()
    return serialized.split(";;").mapNotNull { entry ->
        val parts = entry.split("|")
        if (parts.size == 4) {
            SkillItem(
                name = parts[0],
                category = parts[1],
                proficiency = parts[2].toIntOrNull()?.coerceIn(1, 5) ?: 3,
                learningStatus = parts[3]
            )
        } else null
    }
}
