package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.cloud.CloudMediaType
import com.example.cloud.CloudinaryConfig
import com.example.data.CloudMaterial
import com.example.data.Course
import com.example.data.QuizQuestion
import com.example.data.TARGET_EXAM_OPTIONS
import com.example.data.formatFileSize
import com.example.ui.ShikshaDashboardData
import com.example.ui.UploadStatus
import com.example.ui.theme.HeroNavyEnd
import com.example.ui.theme.HeroNavyStart

@Composable
fun StudioScreen(
    dashboardData: ShikshaDashboardData,
    uploadStatus: UploadStatus,
    onUploadMaterial: (uri: Uri, title: String, subject: String, courseId: String?, mediaType: CloudMediaType) -> Unit,
    onOpenMaterial: (CloudMaterial) -> Unit,
    onDeleteMaterial: (Long) -> Unit,
    onCreateBatch: (title: String, subtitle: String, category: String, instructor: String, medium: String, coverUri: Uri?) -> Unit,
    onCreateQuiz: (title: String, category: String, durationMinutes: Int, difficulty: String, questions: List<QuizQuestion>) -> Unit,
    modifier: Modifier = Modifier
) {
    val cloudName = dashboardData.profile?.cloudName ?: CloudinaryConfig.DEFAULT_CLOUD_NAME
    val preset = dashboardData.profile?.uploadPreset ?: CloudinaryConfig.DEFAULT_UPLOAD_PRESET

    var pendingUploadUri by remember { mutableStateOf<Uri?>(null) }
    var pendingUploadType by remember { mutableStateOf<CloudMediaType?>(null) }
    var showCreateBatchDialog by remember { mutableStateOf(false) }
    var showCreateQuizDialog by remember { mutableStateOf(false) }

    // Zero-permission Android Photo Picker for Videos
    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pendingUploadUri = uri
            pendingUploadType = CloudMediaType.VIDEO
        }
    }

    // Zero-permission Android Photo Picker for Images
    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pendingUploadUri = uri
            pendingUploadType = CloudMediaType.IMAGE
        }
    }

    // Zero-permission SAF Document Picker for PDFs
    val pdfPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            pendingUploadUri = uri
            pendingUploadType = CloudMediaType.PDF
        }
    }

    val isUploading = uploadStatus is UploadStatus.Uploading

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.studio_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(R.string.studio_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Cloudinary Connection Banner
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    shadowElevation = 3.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .background(Brush.horizontalGradient(listOf(HeroNavyStart, HeroNavyEnd)))
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CloudDone,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Cloudinary Connected",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                            Text(
                                text = "Cloud: $cloudName • Preset: $preset (Unsigned)",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFFEF3C7)
                            )
                            Text(
                                text = "Video, PDF E-Notes & Image delivery active",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }

            // Live Upload Progress Banner
            if (uploadStatus is UploadStatus.Uploading) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = uploadStatus.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "${(uploadStatus.progress * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            LinearProgressIndicator(
                                progress = { uploadStatus.progress },
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                        }
                    }
                }
            }

            // Upload Study Materials Row (3 Tactile Cards)
            item {
                Text(
                    text = stringResource(R.string.studio_upload_section),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    UploadTypeTile(
                        icon = Icons.Filled.VideoLibrary,
                        title = "Video Class",
                        subtitle = "MP4 Lecture",
                        enabled = !isUploading,
                        onClick = {
                            videoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("studio_upload_video_button")
                    )
                    UploadTypeTile(
                        icon = Icons.Filled.PictureAsPdf,
                        title = "PDF E-Note",
                        subtitle = "Study Sheet",
                        enabled = !isUploading,
                        onClick = { pdfPicker.launch(arrayOf("application/pdf")) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("studio_upload_pdf_button")
                    )
                    UploadTypeTile(
                        icon = Icons.Filled.AddPhotoAlternate,
                        title = "Note Image",
                        subtitle = "Diagram/Page",
                        enabled = !isUploading,
                        onClick = {
                            imagePicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("studio_upload_image_button")
                    )
                }
            }

            // Educator Creation Shortcuts (Create Batch + Create Quiz)
            item {
                Text(
                    text = stringResource(R.string.studio_create_section),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CreatorActionCard(
                        icon = Icons.Filled.School,
                        title = "New Batch",
                        subtitle = "Create exam course with Cloudinary banner",
                        onClick = { showCreateBatchDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("studio_create_batch_button")
                    )
                    CreatorActionCard(
                        icon = Icons.Filled.Quiz,
                        title = "New Quiz",
                        subtitle = "Build custom MCQ practice test",
                        onClick = { showCreateQuizDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("studio_create_quiz_button")
                    )
                }
            }

            // Recent Cloudinary Uploads List
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.studio_recent_uploads),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${dashboardData.cloudMaterials.size} Files",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (dashboardData.cloudMaterials.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CloudUpload,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(40.dp)
                            )
                            Text(
                                text = stringResource(R.string.studio_empty_uploads),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(dashboardData.cloudMaterials, key = { it.id }) { material ->
                    val linkedCourse = material.courseId?.let { dashboardData.findCourse(it)?.title }
                    CloudMaterialCard(
                        material = material,
                        courseTitle = linkedCourse,
                        onOpen = { onOpenMaterial(material) },
                        onDelete = { onDeleteMaterial(material.id) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    // Metadata Dialog after picking a file
    val uriToUpload = pendingUploadUri
    val typeToUpload = pendingUploadType
    if (uriToUpload != null && typeToUpload != null) {
        UploadMetadataDialog(
            mediaType = typeToUpload,
            courses = dashboardData.allCourses,
            defaultCourseId = null,
            onDismiss = {
                pendingUploadUri = null
                pendingUploadType = null
            },
            onConfirm = { title, subject, courseId ->
                onUploadMaterial(uriToUpload, title, subject, courseId, typeToUpload)
                pendingUploadUri = null
                pendingUploadType = null
            }
        )
    }

    if (showCreateBatchDialog) {
        CreateBatchDialog(
            onDismiss = { showCreateBatchDialog = false },
            onCreate = { title, subtitle, category, instructor, medium, coverUri ->
                onCreateBatch(title, subtitle, category, instructor, medium, coverUri)
                showCreateBatchDialog = false
            }
        )
    }

    if (showCreateQuizDialog) {
        CreateQuizDialog(
            onDismiss = { showCreateQuizDialog = false },
            onCreate = { title, category, duration, difficulty, questions ->
                onCreateQuiz(title, category, duration, difficulty, questions)
                showCreateQuizDialog = false
            }
        )
    }
}

@Composable
private fun UploadTypeTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier.clickable(enabled = enabled, onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun CreatorActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2
            )
        }
    }
}

@Composable
fun CloudMaterialCard(
    material: CloudMaterial,
    courseTitle: String?,
    onOpen: () -> Unit,
    onDelete: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val icon = when (material.mediaType) {
        CloudMediaType.VIDEO -> Icons.Filled.PlayCircle
        CloudMediaType.PDF -> Icons.Filled.PictureAsPdf
        CloudMediaType.IMAGE -> Icons.Filled.Image
    }
    val tint = when (material.mediaType) {
        CloudMediaType.VIDEO -> MaterialTheme.colorScheme.primary
        CloudMediaType.PDF -> MaterialTheme.colorScheme.error
        CloudMediaType.IMAGE -> MaterialTheme.colorScheme.tertiary
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .testTag("cloud_material_${material.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = material.mediaType.label,
                    tint = tint,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = material.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val metaParts = listOfNotNull(
                    material.mediaType.label,
                    material.subject,
                    formatFileSize(material.fileSizeBytes)
                ).joinToString(" • ")
                Text(
                    text = metaParts,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!courseTitle.isNullOrBlank()) {
                    Text(
                        text = "Batch: $courseTitle",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (onDelete != null) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_material_${material.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = stringResource(R.string.action_delete),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UploadMetadataDialog(
    mediaType: CloudMediaType,
    courses: List<Course>,
    defaultCourseId: String?,
    onDismiss: () -> Unit,
    onConfirm: (title: String, subject: String, courseId: String?) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("General Studies") }
    var selectedCourseId by remember { mutableStateOf(defaultCourseId) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Upload ${mediaType.label} to Cloudinary") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 120) title = it },
                    label = { Text("Title (e.g., Polity Lecture 1 / Maths PDF)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("upload_title_input")
                )
                OutlinedTextField(
                    value = subject,
                    onValueChange = { if (it.length <= 50) subject = it },
                    label = { Text("Subject Tag") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("upload_subject_input")
                )

                Text(
                    text = "Attach to Batch (Optional)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = selectedCourseId == null,
                        onClick = { selectedCourseId = null },
                        label = { Text("General Library") }
                    )
                    courses.take(6).forEach { course ->
                        FilterChip(
                            selected = selectedCourseId == course.id,
                            onClick = { selectedCourseId = course.id },
                            label = {
                                Text(
                                    text = course.title.take(20),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanTitle = title.trim().ifBlank { "${mediaType.label} Upload" }
                    onConfirm(cleanTitle, subject.trim().ifBlank { "General" }, selectedCourseId)
                },
                modifier = Modifier.testTag("upload_confirm_button")
            ) {
                Text("Upload Now")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CreateBatchDialog(
    onDismiss: () -> Unit,
    onCreate: (title: String, subtitle: String, category: String, instructor: String, medium: String, coverUri: Uri?) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var subtitle by remember { mutableStateOf("") }
    var instructor by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(TARGET_EXAM_OPTIONS.first()) }
    var selectedMedium by remember { mutableStateOf("Hinglish") }
    var coverUri by remember { mutableStateOf<Uri?>(null) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val coverPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) coverUri = uri
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create New Exam Batch") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 100) title = it },
                    label = { Text("Batch Name (e.g., SSC GD Target 2026)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { if (it.length <= 200) subtitle = it },
                    label = { Text("Short Description") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = instructor,
                    onValueChange = { if (it.length <= 60) instructor = it },
                    label = { Text("Teacher / Faculty Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Exam Category", style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    TARGET_EXAM_OPTIONS.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) }
                        )
                    }
                }

                Text("Medium", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Hinglish", "Hindi", "English").forEach { med ->
                        FilterChip(
                            selected = selectedMedium == med,
                            onClick = { selectedMedium = med },
                            label = { Text(med) }
                        )
                    }
                }

                OutlinedButton(
                    onClick = {
                        coverPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (coverUri != null) "Cover Selected (Uploads to Cloudinary)"
                        else "Pick Batch Cover Image (Optional)"
                    )
                }

                if (errorText != null) {
                    Text(
                        text = errorText ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.trim().isEmpty()) {
                        errorText = "Please enter a batch name."
                    } else {
                        onCreate(
                            title.trim(),
                            subtitle.trim(),
                            selectedCategory,
                            instructor.trim().ifBlank { "Faculty Team" },
                            selectedMedium,
                            coverUri
                        )
                    }
                }
            ) {
                Text("Create Batch")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}

@Composable
private fun CreateQuizDialog(
    onDismiss: () -> Unit,
    onCreate: (title: String, category: String, durationMinutes: Int, difficulty: String, questions: List<QuizQuestion>) -> Unit
) {
    var quizTitle by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("General Awareness") }
    val questions = remember { mutableStateListOf<QuizQuestion>() }

    var qText by remember { mutableStateOf("") }
    var optA by remember { mutableStateOf("") }
    var optB by remember { mutableStateOf("") }
    var optC by remember { mutableStateOf("") }
    var optD by remember { mutableStateOf("") }
    var correctIdx by remember { mutableIntStateOf(0) }
    var explanation by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Practice Quiz") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = quizTitle,
                    onValueChange = { quizTitle = it },
                    label = { Text("Quiz Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category (e.g., History, Maths)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Added Questions: ${questions.size}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )

                OutlinedTextField(
                    value = qText,
                    onValueChange = { qText = it },
                    label = { Text("Question ${questions.size + 1}") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(value = optA, onValueChange = { optA = it }, label = { Text("Option A") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = optB, onValueChange = { optB = it }, label = { Text("Option B") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = optC, onValueChange = { optC = it }, label = { Text("Option C") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = optD, onValueChange = { optD = it }, label = { Text("Option D") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                Text("Correct Answer", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("A", "B", "C", "D").forEachIndexed { idx, label ->
                        FilterChip(
                            selected = correctIdx == idx,
                            onClick = { correctIdx = idx },
                            label = { Text(label) }
                        )
                    }
                }

                OutlinedTextField(
                    value = explanation,
                    onValueChange = { explanation = it },
                    label = { Text("Explanation (Optional)") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedButton(
                    onClick = {
                        if (qText.isBlank() || optA.isBlank() || optB.isBlank() || optC.isBlank() || optD.isBlank()) {
                            errorMsg = "Fill question and all 4 options before adding."
                        } else {
                            questions.add(
                                QuizQuestion(
                                    id = "cq_${questions.size + 1}",
                                    question = qText.trim(),
                                    options = listOf(optA.trim(), optB.trim(), optC.trim(), optD.trim()),
                                    correctIndex = correctIdx,
                                    explanation = explanation.trim().ifBlank { "Correct answer is Option ${'A' + correctIdx}." }
                                )
                            )
                            qText = ""; optA = ""; optB = ""; optC = ""; optD = ""; explanation = ""; correctIdx = 0; errorMsg = null
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add Question to Quiz")
                }

                if (errorMsg != null) {
                    Text(
                        text = errorMsg ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val allQs = questions.toMutableList()
                    if (qText.isNotBlank() && optA.isNotBlank() && optB.isNotBlank() && optC.isNotBlank() && optD.isNotBlank()) {
                        allQs.add(
                            QuizQuestion(
                                id = "cq_${allQs.size + 1}",
                                question = qText.trim(),
                                options = listOf(optA.trim(), optB.trim(), optC.trim(), optD.trim()),
                                correctIndex = correctIdx,
                                explanation = explanation.trim().ifBlank { "Correct answer is Option ${'A' + correctIdx}." }
                            )
                        )
                    }
                    if (quizTitle.isBlank() || allQs.isEmpty()) {
                        errorMsg = "Enter a quiz title and at least 1 complete question."
                    } else {
                        onCreate(
                            quizTitle.trim(),
                            category.trim().ifBlank { "General Awareness" },
                            (allQs.size * 2).coerceAtLeast(3),
                            "Custom",
                            allQs
                        )
                    }
                }
            ) {
                Text("Save Quiz")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}
