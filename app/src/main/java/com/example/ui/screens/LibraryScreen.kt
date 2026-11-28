package com.example.ui.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.cloud.CloudMediaType
import com.example.data.CloudMaterial
import com.example.data.StudyNote
import com.example.ui.ShikshaDashboardData

@Composable
fun LibraryScreen(
    dashboardData: ShikshaDashboardData,
    onOpenCourse: (String) -> Unit,
    onOpenLesson: (courseId: String, lessonId: String) -> Unit,
    onOpenMaterial: (CloudMaterial) -> Unit,
    onDeleteMaterial: (Long) -> Unit,
    onCreateNote: (title: String, subject: String, content: String, courseId: String?) -> Unit,
    onUpdateNote: (noteId: String, title: String, subject: String, content: String) -> Unit,
    onDeleteNote: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var cloudFilter by rememberSaveable { mutableStateOf("ALL") }
    var showCreateNoteDialog by remember { mutableStateOf(false) }
    var editingNote by remember { mutableStateOf<StudyNote?>(null) }

    val tabs = listOf(
        stringResource(R.string.library_tab_batches),
        stringResource(R.string.library_tab_cloud),
        stringResource(R.string.library_tab_notes),
        stringResource(R.string.library_tab_bookmarks)
    )

    val enrolledCourses = remember(dashboardData.enrollments, dashboardData.allCourses) {
        dashboardData.enrollments.mapNotNull { enroll ->
            dashboardData.findCourse(enroll.courseId)?.let { course -> course to enroll }
        }
    }

    val savedLessons = remember(dashboardData.enrollments, dashboardData.allCourses) {
        dashboardData.enrollments.flatMap { enroll ->
            val course = dashboardData.findCourse(enroll.courseId) ?: return@flatMap emptyList()
            enroll.bookmarkedLessonIds.mapNotNull { lessonId ->
                course.lessons.find { it.id == lessonId }?.let { lesson -> course to lesson }
            }
        }
    }

    val filteredCloudMaterials = remember(dashboardData.cloudMaterials, cloudFilter) {
        if (cloudFilter == "ALL") dashboardData.cloudMaterials
        else dashboardData.cloudMaterials.filter { it.mediaType.name == cloudFilter }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = stringResource(R.string.library_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )

            SingleChoiceSegmentedButtonRow(
                modifier = Modifier.fillMaxWidth()
            ) {
                tabs.forEachIndexed { index, title ->
                    SegmentedButton(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = tabs.size),
                        modifier = Modifier.testTag("library_tab_$index")
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            when (selectedTab) {
                0 -> {
                    if (enrolledCourses.isEmpty()) {
                        LibraryEmptyState(
                            icon = Icons.Filled.School,
                            title = stringResource(R.string.library_empty_batches_title),
                            description = stringResource(R.string.library_empty_batches_desc)
                        )
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            contentPadding = PaddingValues(bottom = 84.dp)
                        ) {
                            items(enrolledCourses, key = { it.first.id }) { (course, enrollment) ->
                                CourseBatchCard(
                                    course = course,
                                    enrollment = enrollment,
                                    onOpen = { onOpenCourse(course.id) },
                                    onEnroll = { onOpenCourse(course.id) }
                                )
                            }
                        }
                    }
                }

                1 -> {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = cloudFilter == "ALL",
                                onClick = { cloudFilter = "ALL" },
                                label = { Text("All (${dashboardData.cloudMaterials.size})") }
                            )
                        }
                        items(CloudMediaType.entries) { type ->
                            FilterChip(
                                selected = cloudFilter == type.name,
                                onClick = { cloudFilter = type.name },
                                label = { Text(type.label) }
                            )
                        }
                    }

                    if (filteredCloudMaterials.isEmpty()) {
                        LibraryEmptyState(
                            icon = Icons.Filled.CloudQueue,
                            title = stringResource(R.string.library_empty_cloud_title),
                            description = stringResource(R.string.library_empty_cloud_desc)
                        )
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 84.dp)
                        ) {
                            items(filteredCloudMaterials, key = { it.id }) { material ->
                                val linkedTitle = material.courseId?.let { dashboardData.findCourse(it)?.title }
                                CloudMaterialCard(
                                    material = material,
                                    courseTitle = linkedTitle,
                                    onOpen = { onOpenMaterial(material) },
                                    onDelete = { onDeleteMaterial(material.id) }
                                )
                            }
                        }
                    }
                }

                2 -> {
                    if (dashboardData.notes.isEmpty()) {
                        LibraryEmptyState(
                            icon = Icons.Filled.EditNote,
                            title = stringResource(R.string.library_empty_notes_title),
                            description = stringResource(R.string.library_empty_notes_desc)
                        )
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 84.dp)
                        ) {
                            items(dashboardData.notes, key = { it.id }) { note ->
                                StudyNoteCard(
                                    note = note,
                                    onEdit = { editingNote = note },
                                    onDelete = { onDeleteNote(note.id) }
                                )
                            }
                        }
                    }
                }

                else -> {
                    if (savedLessons.isEmpty()) {
                        LibraryEmptyState(
                            icon = Icons.Filled.Bookmark,
                            title = stringResource(R.string.library_empty_bookmarks_title),
                            description = stringResource(R.string.library_empty_bookmarks_desc)
                        )
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 84.dp)
                        ) {
                            items(
                                savedLessons,
                                key = { "${it.first.id}_${it.second.id}" }
                            ) { (course, lesson) ->
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surface
                                    ),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onOpenLesson(course.id, lesson.id) }
                                        .testTag("saved_lesson_${lesson.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(28.dp)
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = lesson.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = "${course.title} • ${lesson.durationMinutes} min",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (selectedTab == 2) {
            ExtendedFloatingActionButton(
                onClick = { showCreateNoteDialog = true },
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text(stringResource(R.string.library_add_note_fab)) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
                    .testTag("library_add_note_fab")
            )
        }
    }

    if (showCreateNoteDialog) {
        NoteEditorDialog(
            existingNote = null,
            onDismiss = { showCreateNoteDialog = false },
            onSave = { title, subject, content ->
                onCreateNote(title, subject, content, null)
                showCreateNoteDialog = false
            }
        )
    }

    editingNote?.let { note ->
        NoteEditorDialog(
            existingNote = note,
            onDismiss = { editingNote = null },
            onSave = { title, subject, content ->
                onUpdateNote(note.id, title, subject, content)
                editingNote = null
            }
        )
    }
}

@Composable
private fun StudyNoteCard(
    note: StudyNote,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("study_note_card_${note.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = note.subject,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Row {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.testTag("edit_note_${note.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = "Edit note",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_note_${note.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = stringResource(R.string.action_delete),
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Text(
                text = note.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = note.content,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun LibraryEmptyState(
    icon: ImageVector,
    title: String,
    description: String
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(44.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
