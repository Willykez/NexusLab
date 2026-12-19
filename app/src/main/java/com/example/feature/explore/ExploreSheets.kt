package com.example.feature.explore

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.unit.dp
import com.example.core.database.ArticleEntity
import com.example.core.database.IdeaCommentEntity
import com.example.core.database.IdeaEntity
import com.example.core.database.ProjectEntity
import com.example.core.designsystem.NexusBadge
import com.example.core.designsystem.NexusGlassCard
import com.example.core.designsystem.NexusGradientAvatar
import com.example.core.designsystem.NexusGradientPillButton
import com.example.core.designsystem.NexusRichContent
import com.example.core.designsystem.formatRelativeTime
import com.example.core.model.ArticleRevision
import com.example.ui.theme.NexusTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun EntityCommentsSheet(
    title: String,
    comments: List<IdeaCommentEntity>,
    onDismiss: () -> Unit,
    onPostComment: (String) -> Unit
) {
    val nc = NexusTheme.colors
    var draft by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = nc.sheetContainer
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Comments · $title", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (comments.isEmpty()) {
                    item {
                        Text(
                            "No comments yet. Start the discussion below.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                items(comments, key = { it.id }) { c ->
                    NexusGlassCard(contentPadding = 11.dp, cornerRadius = 13.dp) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                            NexusGradientAvatar(name = c.authorName, size = 28.dp)
                            Column {
                                Text(
                                    "${c.authorName} · ${formatRelativeTime(c.createdAt)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = nc.accentCyan
                                )
                                Text(c.content, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("Write a comment...") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        if (draft.isNotBlank()) {
                            onPostComment(draft)
                            draft = ""
                        }
                    },
                    enabled = draft.isNotBlank()
                ) { Text("Post") }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun IdeaDetailSheet(
    idea: IdeaEntity,
    comments: List<IdeaCommentEntity>,
    onDismiss: () -> Unit,
    onAddComment: (String) -> Unit,
    onConvertToProject: () -> Unit
) {
    val nc = NexusTheme.colors
    var commentDraft by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = nc.sheetContainer
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            NexusBadge(label = idea.status.replace("_", " "), color = nc.accentViolet, containerColor = nc.violetMuted)
            Text(idea.title, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground)
            Text(idea.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            NexusGradientPillButton(
                label = "Convert Idea to Project",
                icon = Icons.Rounded.RocketLaunch,
                onClick = onConvertToProject,
                modifier = Modifier.fillMaxWidth()
            )
            Text("Discussion (${comments.size})", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground)
            comments.forEach { c ->
                NexusGlassCard(contentPadding = 10.dp, cornerRadius = 12.dp) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NexusGradientAvatar(name = c.authorName, size = 26.dp)
                        Column {
                            Text(
                                "${c.authorName} · ${formatRelativeTime(c.createdAt)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = nc.accentCyan
                            )
                            Text(c.content, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = commentDraft,
                    onValueChange = { commentDraft = it },
                    placeholder = { Text("Add technical feedback...") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        if (commentDraft.isNotBlank()) {
                            onAddComment(commentDraft)
                            commentDraft = ""
                        }
                    },
                    enabled = commentDraft.isNotBlank()
                ) { Text("Post") }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ArticleReaderSheet(
    article: ArticleEntity,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onRestore: (String, Int) -> Unit
) {
    val nc = NexusTheme.colors
    val revisions = remember(article.versionHistorySerialized) {
        parseRevisions(article.versionHistorySerialized)
    }
    var showHistory by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = nc.sheetContainer
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .height(520.dp)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NexusBadge(label = "${article.category} · v${article.versionNumber}", color = nc.accentCyan, containerColor = nc.cyanMuted)
                    Row {
                        TextButton(onClick = { showHistory = !showHistory }) {
                            Text(if (showHistory) "Reader" else "History (${revisions.size})")
                        }
                        TextButton(onClick = onEdit) { Text("Edit") }
                    }
                }
                Text(article.title, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground)
                Text("By ${article.authorName}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (!showHistory) {
                item { NexusRichContent(article.bodyMarkdown) }
            } else {
                items(revisions, key = { it.versionNumber }) { rev ->
                    NexusGlassCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Version ${rev.versionNumber}", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground)
                            if (rev.versionNumber != article.versionNumber) {
                                TextButton(onClick = { onRestore(rev.body, rev.versionNumber) }) { Text("Restore") }
                            }
                        }
                        Text("${rev.editorName} · ${formatRelativeTime(rev.createdAt)}", style = MaterialTheme.typography.labelSmall, color = nc.accentViolet)
                        Text(rev.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
internal fun NewIdeaDialog(
    onDismiss: () -> Unit,
    onSubmit: (String, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var tags by remember { mutableStateOf("architecture") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Propose Technical Idea") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(desc, { desc = it }, label = { Text("Description") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(tags, { tags = it }, label = { Text("Tags (comma separated)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = { onSubmit(title, desc, tags) }, enabled = title.isNotBlank()) { Text("Submit") }
        },
        dismissButton = { TextButton(onDismiss) { Text("Cancel") } }
    )
}

@Composable
internal fun ArticleEditorDialog(
    existing: ArticleEntity?,
    onDismiss: () -> Unit,
    onPublish: (String, String, String, String, String) -> Unit
) {
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var summary by remember { mutableStateOf(existing?.summary ?: "") }
    var category by remember { mutableStateOf(existing?.category ?: "Architecture") }
    var body by remember { mutableStateOf(existing?.bodyMarkdown ?: "## Overview\nWrite technical Markdown with `code` blocks.") }
    var revNote by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "Publish Knowledge Article" else "Edit Article (v${existing.versionNumber + 1})") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(category, { category = it }, label = { Text("Category") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(summary, { summary = it }, label = { Text("Summary") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(body, { body = it }, label = { Text("Markdown content") }, minLines = 4, modifier = Modifier.fillMaxWidth())
                if (existing != null) {
                    OutlinedTextField(revNote, { revNote = it }, label = { Text("Revision note") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onPublish(title, summary, category, body, revNote) },
                enabled = title.isNotBlank() && body.isNotBlank()
            ) { Text("Publish") }
        },
        dismissButton = { TextButton(onDismiss) { Text("Cancel") } }
    )
}

@Composable
internal fun NewExperimentDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var lang by remember { mutableStateOf("Kotlin") }
    var file by remember { mutableStateOf("Experiment.kt") }
    var code by remember { mutableStateOf("fun main() {\n    println(\"NexusLab\")\n}") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Lab Experiment") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(desc, { desc = it }, label = { Text("Description") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Kotlin", "SQL", "TypeScript").forEach { l ->
                        FilterChip(selected = lang == l, onClick = { lang = l }, label = { Text(l) })
                    }
                }
                OutlinedTextField(file, { file = it }, label = { Text("File name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(code, { code = it }, label = { Text("Code") }, minLines = 4, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = { onSave(title, desc, lang, file, code) }, enabled = title.isNotBlank() && code.isNotBlank()) { Text("Save") }
        },
        dismissButton = { TextButton(onDismiss) { Text("Cancel") } }
    )
}

@Composable
internal fun AddTaskDialog(
    project: ProjectEntity,
    teamList: List<String>,
    onDismiss: () -> Unit,
    onAdd: (String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var assignee by remember { mutableStateOf(teamList.first()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Task · ${project.name}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("Task title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(assignee, { assignee = it }, label = { Text("Assignee") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    teamList.forEach { memberName ->
                        FilterChip(
                            selected = assignee.equals(memberName, ignoreCase = true),
                            onClick = { assignee = memberName },
                            label = { Text(memberName) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onAdd(title, assignee) }, enabled = title.isNotBlank()) { Text("Add") }
        },
        dismissButton = { TextButton(onDismiss) { Text("Cancel") } }
    )
}

private fun parseRevisions(serialized: String): List<ArticleRevision> {
    if (serialized.isBlank()) return emptyList()
    return serialized.split("@@").mapNotNull { entry ->
        val parts = entry.split("|", limit = 5)
        if (parts.size == 5) {
            ArticleRevision(
                versionNumber = parts[0].toIntOrNull() ?: 1,
                editorName = parts[1],
                summary = parts[2],
                createdAt = parts[3].toLongOrNull() ?: System.currentTimeMillis(),
                body = parts[4]
            )
        } else null
    }
}
