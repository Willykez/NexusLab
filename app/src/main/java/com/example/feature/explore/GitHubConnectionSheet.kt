package com.example.feature.explore

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.core.designsystem.CosmicCyan
import com.example.core.designsystem.CosmicMint
import com.example.core.designsystem.CosmicViolet
import com.example.core.designsystem.NexusBadge
import com.example.core.designsystem.NexusGlassCard
import com.example.core.designsystem.formatRelativeTime
import com.example.core.github.GitHubConnectionState
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NexusTheme

@Composable
internal fun GitHubConnectionBanner(
    state: GitHubConnectionState,
    onOpenSheet: () -> Unit,
    onSync: () -> Unit,
    onNewRepo: () -> Unit
) {
    val nc = NexusTheme.colors
    val account = state.account

    NexusGlassCard(
        borderColor = if (state.isConnected) nc.accentViolet.copy(alpha = 0.55f) else nc.accentCyan.copy(alpha = 0.45f),
        contentPadding = 14.dp
    ) {
        if (!state.isConnected || account == null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.linearGradient(listOf(CosmicViolet, CosmicCyan))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VpnKey,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Connect GitHub",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Link an access token to manage real repos, code, issues, PRs & CI runs",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = onOpenSheet,
                    modifier = Modifier.testTag("github_connect_button")
                ) {
                    Text("Connect")
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(nc.violetMuted)
                            .border(1.dp, nc.accentViolet.copy(alpha = 0.5f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.Code,
                            contentDescription = null,
                            tint = nc.accentViolet,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "@${account.login}",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = JetBrainsMonoFontFamily
                                ),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            NexusBadge(
                                label = "CONNECTED",
                                color = nc.accentMint,
                                containerColor = nc.mintMuted,
                                icon = Icons.Rounded.CheckCircle
                            )
                        }
                        val syncText = if (account.lastSyncedAt > 0L) {
                            "Synced ${formatRelativeTime(account.lastSyncedAt)}"
                        } else "Ready to sync"
                        val rateText = if (account.rateLimitRemaining >= 0) {
                            " · ${account.rateLimitRemaining}/${account.rateLimitLimit} API left"
                        } else ""
                        Text(
                            text = "$syncText$rateText",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (state.isSyncing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = nc.accentCyan
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onSync,
                        enabled = !state.isSyncing,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("github_sync_button")
                    ) {
                        Icon(Icons.Rounded.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Sync", style = MaterialTheme.typography.labelSmall)
                    }
                    Button(
                        onClick = onNewRepo,
                        enabled = !state.isSyncing,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("github_new_repo_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("New Repo", style = MaterialTheme.typography.labelSmall)
                    }
                    OutlinedButton(
                        onClick = onOpenSheet,
                        modifier = Modifier.testTag("github_manage_button")
                    ) {
                        Text("Manage", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GitHubConnectionSheet(
    state: GitHubConnectionState,
    onDismiss: () -> Unit,
    onConnect: (String) -> Unit,
    onSync: () -> Unit,
    onOpenNewRepo: () -> Unit,
    onDisconnect: () -> Unit
) {
    val nc = NexusTheme.colors
    var tokenInput by remember { mutableStateOf("") }
    var showToken by remember { mutableStateOf(false) }
    var confirmDisconnect by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = nc.sheetContainer
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Brush.linearGradient(listOf(CosmicViolet, CosmicCyan))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.VpnKey, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                }
                Column {
                    Text(
                        text = if (state.isConnected) "GitHub Account" else "Connect GitHub",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = "Encrypted on-device using Android Keystore",
                        style = MaterialTheme.typography.labelSmall,
                        color = nc.accentMint
                    )
                }
            }

            if (state.isConnected && state.account != null) {
                val acc = state.account
                NexusGlassCard(contentPadding = 14.dp) {
                    Text(
                        text = "${acc.displayName} (@${acc.login})",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    if (acc.bio.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(acc.bio, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        NexusBadge(label = "${acc.publicRepos} public", color = nc.accentCyan, containerColor = nc.cyanMuted)
                        NexusBadge(label = "${acc.privateRepos} private", color = nc.accentViolet, containerColor = nc.violetMuted)
                        acc.scopes.forEach { sc ->
                            NexusBadge(label = sc, color = nc.accentMint, containerColor = nc.mintMuted)
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onSync,
                        enabled = !state.isSyncing,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Sync Now")
                    }
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onOpenNewRepo()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("New Repo")
                    }
                }

                OutlinedButton(
                    onClick = { confirmDisconnect = true },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = nc.accentCoral),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("github_disconnect_button")
                ) {
                    Icon(Icons.Rounded.LinkOff, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Disconnect & Wipe Token")
                }
            }

            // Connect or Replace Token form
            NexusGlassCard(contentPadding = 14.dp) {
                Text(
                    text = if (state.isConnected) "Replace Access Token" else "Personal Access Token",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Recommended scopes: repo, read:org, workflow (or fine-grained Contents, Issues, Pull requests & Actions).",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = tokenInput,
                    onValueChange = { tokenInput = it },
                    label = { Text("GitHub token (ghp_... or github_pat_...)") },
                    singleLine = true,
                    visualTransformation = if (showToken) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showToken = !showToken }) {
                            Icon(
                                imageVector = if (showToken) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                contentDescription = if (showToken) "Hide token" else "Show token"
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("github_token_input")
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.Security, contentDescription = null, tint = CosmicMint, modifier = Modifier.size(15.dp))
                    Text(
                        text = "Never logged, never backed up, sent only to api.github.com over HTTPS.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (!state.errorMessage.isNullOrBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = state.errorMessage,
                        style = MaterialTheme.typography.labelSmall,
                        color = nc.accentCoral
                    )
                }
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { onConnect(tokenInput) },
                    enabled = tokenInput.trim().length >= 8 && !state.isSyncing,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("github_verify_connect_button")
                ) {
                    if (state.isSyncing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Verifying...")
                    } else {
                        Text(if (state.isConnected) "Update Token & Sync" else "Verify & Connect")
                    }
                }
            }
        }
    }

    if (confirmDisconnect) {
        AlertDialog(
            onDismissRequest = { confirmDisconnect = false },
            title = { Text("Disconnect GitHub?") },
            text = {
                Text("This will wipe the encrypted access token from this device and remove cached GitHub repositories.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmDisconnect = false
                        onDisconnect()
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = nc.accentCoral)
                ) {
                    Text("Disconnect")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDisconnect = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun CreateGitHubRepoDialog(
    onDismiss: () -> Unit,
    onCreate: (name: String, description: String, isPrivate: Boolean, autoInit: Boolean) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var isPrivate by remember { mutableStateOf(true) }
    var autoInit by remember { mutableStateOf(true) }

    val validName = remember(name) {
        Regex("^[A-Za-z0-9._-]{1,100}$").matches(name.trim())
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create GitHub Repository") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.replace(" ", "-") },
                    label = { Text("Repository name") },
                    placeholder = { Text("nexuslab-api") },
                    singleLine = true,
                    isError = name.isNotBlank() && !validName,
                    supportingText = if (name.isNotBlank() && !validName) {
                        { Text("Use letters, numbers, '.', '-', or '_' only") }
                    } else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_gh_repo_name_input")
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    placeholder = { Text("Short summary of what this repo builds") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Outlined.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                        Text("Private repository", style = MaterialTheme.typography.bodyMedium)
                    }
                    Switch(checked = isPrivate, onCheckedChange = { isPrivate = it })
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Initialize with README.md", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = autoInit, onCheckedChange = { autoInit = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(name.trim(), description.trim(), isPrivate, autoInit) },
                enabled = validName,
                modifier = Modifier.testTag("confirm_create_gh_repo_button")
            ) {
                Text("Create Repo")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
