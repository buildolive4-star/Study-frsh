package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.R
import com.example.cloud.CloudMediaType
import com.example.cloud.CloudinaryConfig
import org.json.JSONArray
import org.json.JSONObject

val TARGET_EXAM_OPTIONS = listOf(
    "SSC & Railway",
    "UPSC / PCS",
    "Banking",
    "NEET / JEE",
    "State Exams"
)

data class UserProfile(
    val displayName: String = "Student",
    val targetExam: String = "SSC & Railway",
    val cloudName: String = CloudinaryConfig.DEFAULT_CLOUD_NAME,
    val uploadPreset: String = CloudinaryConfig.DEFAULT_UPLOAD_PRESET
)

data class Enrollment(
    val courseId: String,
    val completedLessonIds: List<String> = emptyList(),
    val bookmarkedLessonIds: List<String> = emptyList(),
    val lastLessonId: String? = null
)

data class StudyNote(
    val id: String,
    val title: String,
    val subject: String,
    val content: String,
    val courseId: String? = null,
    val updatedAtMillis: Long = 0L
)

data class QuizAttempt(
    val id: String,
    val quizId: String,
    val quizTitle: String,
    val category: String,
    val score: Long,
    val totalQuestions: Long,
    val accuracyPercent: Long,
    val createdAtMillis: Long = 0L
)

data class CloudMaterial(
    val id: Long,
    val title: String,
    val subject: String,
    val courseId: String?,
    val mediaType: CloudMediaType,
    val secureUrl: String,
    val publicId: String,
    val fileFormat: String,
    val fileSizeBytes: Long,
    val createdAtMillis: Long
)

// --- Room Database Entities ---

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val displayName: String = "Student",
    val targetExam: String = "SSC & Railway",
    val cloudName: String = CloudinaryConfig.DEFAULT_CLOUD_NAME,
    val uploadPreset: String = CloudinaryConfig.DEFAULT_UPLOAD_PRESET,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "enrollments")
data class EnrollmentEntity(
    @PrimaryKey val courseId: String,
    val completedLessonsCsv: String = "",
    val bookmarkedLessonsCsv: String = "",
    val lastLessonId: String? = null,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "study_notes")
data class StudyNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val subject: String,
    val content: String,
    val courseId: String? = null,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "quiz_attempts")
data class QuizAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val quizId: String,
    val quizTitle: String,
    val category: String,
    val score: Int,
    val totalQuestions: Int,
    val accuracyPercent: Int,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "cloud_materials")
data class CloudMaterialEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val subject: String,
    val courseId: String? = null,
    val mediaTypeName: String,
    val secureUrl: String,
    val publicId: String,
    val fileFormat: String,
    val fileSizeBytes: Long,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "custom_courses")
data class CustomCourseEntity(
    @PrimaryKey val id: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val instructor: String,
    val medium: String,
    val coverImageUrl: String? = null,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "custom_quizzes")
data class CustomQuizEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: String,
    val durationMinutes: Int,
    val difficulty: String,
    val questionsJson: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)

// --- Mapping Helpers ---

fun String.toIdList(): List<String> =
    if (isBlank()) emptyList() else split(",").map { it.trim() }.filter { it.isNotEmpty() }

fun List<String>.toCsvString(): String =
    distinct().filter { it.isNotBlank() }.joinToString(",")

fun UserProfileEntity.toDomain(): UserProfile = UserProfile(
    displayName = displayName,
    targetExam = targetExam,
    cloudName = cloudName.ifBlank { CloudinaryConfig.DEFAULT_CLOUD_NAME },
    uploadPreset = uploadPreset.ifBlank { CloudinaryConfig.DEFAULT_UPLOAD_PRESET }
)

fun EnrollmentEntity.toDomain(): Enrollment = Enrollment(
    courseId = courseId,
    completedLessonIds = completedLessonsCsv.toIdList(),
    bookmarkedLessonIds = bookmarkedLessonsCsv.toIdList(),
    lastLessonId = lastLessonId
)

fun StudyNoteEntity.toDomain(): StudyNote = StudyNote(
    id = id.toString(),
    title = title,
    subject = subject,
    content = content,
    courseId = courseId,
    updatedAtMillis = updatedAtMillis
)

fun QuizAttemptEntity.toDomain(): QuizAttempt = QuizAttempt(
    id = id.toString(),
    quizId = quizId,
    quizTitle = quizTitle,
    category = category,
    score = score.toLong(),
    totalQuestions = totalQuestions.toLong(),
    accuracyPercent = accuracyPercent.toLong(),
    createdAtMillis = createdAtMillis
)

fun CloudMaterialEntity.toDomain(): CloudMaterial = CloudMaterial(
    id = id,
    title = title,
    subject = subject,
    courseId = courseId,
    mediaType = CloudMediaType.entries.firstOrNull { it.name == mediaTypeName } ?: CloudMediaType.PDF,
    secureUrl = secureUrl,
    publicId = publicId,
    fileFormat = fileFormat,
    fileSizeBytes = fileSizeBytes,
    createdAtMillis = createdAtMillis
)

fun CustomCourseEntity.toCourse(): Course = Course(
    id = id,
    title = title,
    subtitle = subtitle,
    category = category,
    instructor = instructor,
    medium = medium,
    bannerRes = if (category == "NEET / JEE" || category == "Banking") {
        R.drawable.img_course_science
    } else {
        R.drawable.img_course_govt
    },
    bannerUrl = coverImageUrl,
    highlightTag = "Custom Batch",
    isCustom = true,
    lessons = listOf(
        Lesson(
            id = "${id}_welcome",
            title = "Batch Orientation & Study Plan",
            subjectTag = category,
            durationMinutes = 10,
            summary = subtitle.ifBlank { "Welcome to $title! Upload video lectures, PDF e-notes, and study images into this batch using Cloudinary Studio." },
            keyPoints = listOf(
                "Instructor: $instructor ($medium medium).",
                "Tap 'Add Video / PDF' in this batch or open the Studio tab to upload real study files directly to Cloudinary.",
                "All uploaded videos stream smoothly inside the app, and PDFs open in the built-in E-Note reader."
            ),
            quickRevisionFact = "Tip: Mark classes completed and save personal revision notes as you study each topic."
        )
    )
)

fun List<QuizQuestion>.toQuestionsJson(): String {
    val array = JSONArray()
    forEach { q ->
        val obj = JSONObject().apply {
            put("id", q.id)
            put("question", q.question)
            put("options", JSONArray(q.options))
            put("correctIndex", q.correctIndex)
            put("explanation", q.explanation)
        }
        array.put(obj)
    }
    return array.toString()
}

fun CustomQuizEntity.toQuiz(): Quiz? {
    return try {
        val array = JSONArray(questionsJson)
        val questions = buildList {
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val optsJson = obj.getJSONArray("options")
                val opts = List(optsJson.length()) { idx -> optsJson.getString(idx) }
                add(
                    QuizQuestion(
                        id = obj.optString("id", "q_$i"),
                        question = obj.getString("question"),
                        options = opts,
                        correctIndex = obj.optInt("correctIndex", 0).coerceIn(0, (opts.size - 1).coerceAtLeast(0)),
                        explanation = obj.optString("explanation", "")
                    )
                )
            }
        }
        if (questions.isEmpty()) null else Quiz(
            id = id,
            title = title,
            category = category,
            durationMinutes = durationMinutes,
            difficulty = difficulty,
            questions = questions,
            isCustom = true
        )
    } catch (_: Exception) {
        null
    }
}

fun formatFileSize(bytes: Long): String {
    if (bytes <= 0L) return "File"
    val kb = bytes / 1024.0
    val mb = kb / 1024.0
    return when {
        mb >= 1.0 -> String.format("%.1f MB", mb)
        kb >= 1.0 -> String.format("%.0f KB", kb)
        else -> "$bytes B"
    }
}
