package com.example.data

import com.example.cloud.CloudMediaType
import com.example.cloud.CloudinaryConfig
import com.example.cloud.CloudinaryUploadResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ShikshaRepository(
    private val dao: ShikshaDao
) {
    fun observeUserProfile(): Flow<UserProfile?> =
        dao.observeUserProfile().map { it?.toDomain() }

    fun observeEnrollments(): Flow<List<Enrollment>> =
        dao.observeEnrollments().map { list -> list.map { it.toDomain() } }

    fun observeNotes(): Flow<List<StudyNote>> =
        dao.observeNotes().map { list -> list.map { it.toDomain() } }

    fun observeQuizAttempts(): Flow<List<QuizAttempt>> =
        dao.observeQuizAttempts().map { list -> list.map { it.toDomain() } }

    fun observeCloudMaterials(): Flow<List<CloudMaterial>> =
        dao.observeCloudMaterials().map { list -> list.map { it.toDomain() } }

    fun observeCustomCourses(): Flow<List<Course>> =
        dao.observeCustomCourses().map { list -> list.map { it.toCourse() } }

    fun observeCustomQuizzes(): Flow<List<Quiz>> =
        dao.observeCustomQuizzes().map { list -> list.mapNotNull { it.toQuiz() } }

    suspend fun ensureDefaultProfile() {
        val existing = dao.getUserProfileOnce()
        if (existing == null) {
            dao.upsertUserProfile(
                UserProfileEntity(
                    id = 1,
                    displayName = "Student",
                    targetExam = TARGET_EXAM_OPTIONS.first(),
                    cloudName = CloudinaryConfig.DEFAULT_CLOUD_NAME,
                    uploadPreset = CloudinaryConfig.DEFAULT_UPLOAD_PRESET,
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun updateDisplayName(displayName: String): Result<Unit> = runCatching {
        val cleanName = displayName.trim().ifBlank { "Student" }.take(80)
        val current = dao.getUserProfileOnce()
        dao.upsertUserProfile(
            (current ?: UserProfileEntity()).copy(
                id = 1,
                displayName = cleanName,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun updateTargetExam(targetExam: String): Result<Unit> = runCatching {
        require(targetExam in TARGET_EXAM_OPTIONS) { "Invalid exam goal selected." }
        val current = dao.getUserProfileOnce()
        dao.upsertUserProfile(
            (current ?: UserProfileEntity()).copy(
                id = 1,
                targetExam = targetExam,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun updateCloudinaryConfig(cloudName: String, uploadPreset: String): Result<Unit> = runCatching {
        val cleanCloud = cloudName.trim()
        val cleanPreset = uploadPreset.trim()
        require(cleanCloud.isNotEmpty()) { "Cloud Name cannot be empty." }
        require(cleanPreset.isNotEmpty()) { "Upload Preset cannot be empty." }
        val current = dao.getUserProfileOnce()
        dao.upsertUserProfile(
            (current ?: UserProfileEntity()).copy(
                id = 1,
                cloudName = cleanCloud,
                uploadPreset = cleanPreset,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun enrollInCourse(courseId: String): Result<Unit> = runCatching {
        require(courseId.isNotBlank()) { "Invalid course ID" }
        val existing = dao.getEnrollmentById(courseId)
        if (existing == null) {
            dao.upsertEnrollment(
                EnrollmentEntity(
                    courseId = courseId,
                    completedLessonsCsv = "",
                    bookmarkedLessonsCsv = "",
                    lastLessonId = null,
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun unenrollCourse(courseId: String): Result<Unit> = runCatching {
        dao.deleteEnrollment(courseId)
    }

    suspend fun updateEnrollmentProgress(
        courseId: String,
        completedLessonIds: List<String>,
        bookmarkedLessonIds: List<String>,
        lastLessonId: String?
    ): Result<Unit> = runCatching {
        dao.upsertEnrollment(
            EnrollmentEntity(
                courseId = courseId,
                completedLessonsCsv = completedLessonIds.take(50).toCsvString(),
                bookmarkedLessonsCsv = bookmarkedLessonIds.take(50).toCsvString(),
                lastLessonId = lastLessonId?.takeIf { it.isNotBlank() },
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun createNote(
        title: String,
        subject: String,
        content: String,
        courseId: String? = null
    ): Result<Unit> = runCatching {
        val cleanTitle = title.trim()
        val cleanSubject = subject.trim().ifBlank { "General" }.take(50)
        val cleanContent = content.trim()
        require(cleanTitle.isNotEmpty()) { "Note title cannot be empty." }
        require(cleanContent.isNotEmpty()) { "Note content cannot be empty." }
        val now = System.currentTimeMillis()
        dao.insertNote(
            StudyNoteEntity(
                title = cleanTitle.take(120),
                subject = cleanSubject,
                content = cleanContent.take(2000),
                courseId = courseId?.takeIf { it.isNotBlank() },
                createdAtMillis = now,
                updatedAtMillis = now
            )
        )
    }

    suspend fun updateNote(
        noteId: String,
        title: String,
        subject: String,
        content: String
    ): Result<Unit> = runCatching {
        val numericId = noteId.toLongOrNull() ?: error("Invalid note ID")
        val cleanTitle = title.trim()
        val cleanSubject = subject.trim().ifBlank { "General" }.take(50)
        val cleanContent = content.trim()
        require(cleanTitle.isNotEmpty()) { "Note title cannot be empty." }
        require(cleanContent.isNotEmpty()) { "Note content cannot be empty." }
        dao.updateNote(
            id = numericId,
            title = cleanTitle.take(120),
            subject = cleanSubject,
            content = cleanContent.take(2000),
            updatedAtMillis = System.currentTimeMillis()
        )
    }

    suspend fun deleteNote(noteId: String): Result<Unit> = runCatching {
        val numericId = noteId.toLongOrNull() ?: error("Invalid note ID")
        dao.deleteNote(numericId)
    }

    suspend fun saveQuizAttempt(quiz: Quiz, score: Int): Result<Unit> = runCatching {
        val total = quiz.questions.size.coerceAtLeast(1)
        val boundedScore = score.coerceIn(0, total)
        val accuracy = ((boundedScore * 100) / total).coerceIn(0, 100)
        dao.insertQuizAttempt(
            QuizAttemptEntity(
                quizId = quiz.id,
                quizTitle = quiz.title,
                category = quiz.category,
                score = boundedScore,
                totalQuestions = total,
                accuracyPercent = accuracy,
                createdAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun saveCloudMaterial(
        title: String,
        subject: String,
        courseId: String?,
        mediaType: CloudMediaType,
        uploadResult: CloudinaryUploadResult
    ): Result<Long> = runCatching {
        val cleanTitle = title.trim().ifBlank { "${mediaType.label} ${System.currentTimeMillis() % 1000}" }
        val cleanSubject = subject.trim().ifBlank { "General" }.take(50)
        dao.insertCloudMaterial(
            CloudMaterialEntity(
                title = cleanTitle.take(120),
                subject = cleanSubject,
                courseId = courseId?.takeIf { it.isNotBlank() },
                mediaTypeName = mediaType.name,
                secureUrl = uploadResult.secureUrl,
                publicId = uploadResult.publicId,
                fileFormat = uploadResult.format,
                fileSizeBytes = uploadResult.bytes,
                createdAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteCloudMaterial(materialId: Long): Result<Unit> = runCatching {
        dao.deleteCloudMaterial(materialId)
    }

    suspend fun createCustomCourse(
        title: String,
        subtitle: String,
        category: String,
        instructor: String,
        medium: String,
        coverImageUrl: String?
    ): Result<String> = runCatching {
        val cleanTitle = title.trim()
        require(cleanTitle.isNotEmpty()) { "Batch title is required." }
        val id = "custom_${System.currentTimeMillis()}"
        dao.insertCustomCourse(
            CustomCourseEntity(
                id = id,
                title = cleanTitle.take(120),
                subtitle = subtitle.trim().ifBlank { "Complete exam classes, PDF notes & practice." }.take(240),
                category = category.ifBlank { TARGET_EXAM_OPTIONS.first() },
                instructor = instructor.trim().ifBlank { "Faculty" }.take(60),
                medium = medium.ifBlank { "Hinglish" },
                coverImageUrl = coverImageUrl?.takeIf { it.isNotBlank() },
                createdAtMillis = System.currentTimeMillis()
            )
        )
        // Auto-enroll creator in their new batch
        enrollInCourse(id)
        id
    }

    suspend fun deleteCustomCourse(courseId: String): Result<Unit> = runCatching {
        dao.deleteCustomCourse(courseId)
        dao.deleteEnrollment(courseId)
    }

    suspend fun createCustomQuiz(
        title: String,
        category: String,
        durationMinutes: Int,
        difficulty: String,
        questions: List<QuizQuestion>
    ): Result<String> = runCatching {
        val cleanTitle = title.trim()
        require(cleanTitle.isNotEmpty()) { "Quiz title is required." }
        require(questions.isNotEmpty()) { "Add at least one question." }
        val id = "quiz_${System.currentTimeMillis()}"
        dao.insertCustomQuiz(
            CustomQuizEntity(
                id = id,
                title = cleanTitle.take(120),
                category = category.ifBlank { "General Awareness" },
                durationMinutes = durationMinutes.coerceIn(1, 180),
                difficulty = difficulty.ifBlank { "Medium" },
                questionsJson = questions.toQuestionsJson(),
                createdAtMillis = System.currentTimeMillis()
            )
        )
        id
    }

    suspend fun deleteCustomQuiz(quizId: String): Result<Unit> = runCatching {
        dao.deleteCustomQuiz(quizId)
    }
}
