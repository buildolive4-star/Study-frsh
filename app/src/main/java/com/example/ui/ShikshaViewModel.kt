package com.example.ui

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cloud.CloudMediaType
import com.example.cloud.CloudinaryConfig
import com.example.cloud.CloudinaryService
import com.example.data.CloudMaterial
import com.example.data.Course
import com.example.data.CourseCatalog
import com.example.data.Enrollment
import com.example.data.Quiz
import com.example.data.QuizAttempt
import com.example.data.QuizQuestion
import com.example.data.ShikshaRepository
import com.example.data.StudyNote
import com.example.data.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface UploadStatus {
    data object Idle : UploadStatus
    data class Uploading(val label: String, val progress: Float) : UploadStatus
}

data class ShikshaDashboardData(
    val profile: UserProfile?,
    val enrollments: List<Enrollment>,
    val notes: List<StudyNote>,
    val quizAttempts: List<QuizAttempt>,
    val cloudMaterials: List<CloudMaterial>,
    val customCourses: List<Course>,
    val customQuizzes: List<Quiz>
) {
    val allCourses: List<Course>
        get() = customCourses + CourseCatalog.courses

    val allQuizzes: List<Quiz>
        get() = customQuizzes + CourseCatalog.quizzes

    val enrollmentByCourseId: Map<String, Enrollment>
        get() = enrollments.associateBy { it.courseId }

    val totalCompletedLessons: Int
        get() = enrollments.sumOf { it.completedLessonIds.size }

    val averageQuizPercent: Int
        get() = if (quizAttempts.isEmpty()) 0
        else (quizAttempts.sumOf { it.accuracyPercent } / quizAttempts.size).toInt()

    fun findCourse(courseId: String): Course? = allCourses.find { it.id == courseId }

    fun findQuiz(quizId: String): Quiz? = allQuizzes.find { it.id == quizId }

    fun materialsForCourse(courseId: String): List<CloudMaterial> =
        cloudMaterials.filter { it.courseId == courseId }
}

class ShikshaViewModel(
    private val repository: ShikshaRepository,
    val cloudinaryService: CloudinaryService = CloudinaryService()
) : ViewModel() {

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _uploadStatus = MutableStateFlow<UploadStatus>(UploadStatus.Idle)
    val uploadStatus: StateFlow<UploadStatus> = _uploadStatus.asStateFlow()

    private val baseFlow = combine(
        repository.observeUserProfile(),
        repository.observeEnrollments(),
        repository.observeNotes(),
        repository.observeQuizAttempts()
    ) { profile, enrollments, notes, attempts ->
        BaseData(profile, enrollments, notes, attempts)
    }

    private val cloudFlow = combine(
        repository.observeCloudMaterials(),
        repository.observeCustomCourses(),
        repository.observeCustomQuizzes()
    ) { materials, customCourses, customQuizzes ->
        CloudStudioData(materials, customCourses, customQuizzes)
    }

    val dashboardState: StateFlow<UiState<ShikshaDashboardData>> = combine(
        baseFlow,
        cloudFlow
    ) { base, studio ->
        UiState.Success(
            ShikshaDashboardData(
                profile = base.profile,
                enrollments = base.enrollments,
                notes = base.notes,
                quizAttempts = base.attempts,
                cloudMaterials = studio.materials,
                customCourses = studio.customCourses,
                customQuizzes = studio.customQuizzes
            )
        ) as UiState<ShikshaDashboardData>
    }
        .catch { error ->
            emit(UiState.Error(error.localizedMessage ?: "Unable to load study data."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    init {
        viewModelScope.launch {
            repository.ensureDefaultProfile()
        }
    }

    private fun currentCloudConfig(): Pair<String, String> {
        val profile = (dashboardState.value as? UiState.Success)?.data?.profile
        val cloudName = profile?.cloudName?.ifBlank { CloudinaryConfig.DEFAULT_CLOUD_NAME }
            ?: CloudinaryConfig.DEFAULT_CLOUD_NAME
        val preset = profile?.uploadPreset?.ifBlank { CloudinaryConfig.DEFAULT_UPLOAD_PRESET }
            ?: CloudinaryConfig.DEFAULT_UPLOAD_PRESET
        return cloudName to preset
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun updateDisplayName(name: String) {
        viewModelScope.launch {
            repository.updateDisplayName(name)
                .onSuccess { _snackbarMessage.value = "Name updated" }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "Could not update name" }
        }
    }

    fun updateTargetExam(targetExam: String) {
        viewModelScope.launch {
            repository.updateTargetExam(targetExam)
                .onSuccess { _snackbarMessage.value = "Exam goal updated to $targetExam" }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "Failed to update goal" }
        }
    }

    fun updateCloudinaryConfig(cloudName: String, uploadPreset: String) {
        viewModelScope.launch {
            repository.updateCloudinaryConfig(cloudName, uploadPreset)
                .onSuccess { _snackbarMessage.value = "Cloudinary config saved ($cloudName)" }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "Invalid Cloudinary settings" }
        }
    }

    fun enrollInCourse(courseId: String) {
        viewModelScope.launch {
            repository.enrollInCourse(courseId)
                .onSuccess {
                    val title = (dashboardState.value as? UiState.Success)?.data?.findCourse(courseId)?.title ?: "Batch"
                    _snackbarMessage.value = "Enrolled in $title"
                }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "Enrollment failed" }
        }
    }

    fun unenrollFromCourse(courseId: String) {
        viewModelScope.launch {
            repository.unenrollCourse(courseId)
                .onSuccess { _snackbarMessage.value = "Removed from My Library" }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "Could not leave batch" }
        }
    }

    fun toggleLessonCompleted(courseId: String, lessonId: String) {
        val current = (dashboardState.value as? UiState.Success)?.data?.enrollmentByCourseId?.get(courseId)
        val completed = current?.completedLessonIds?.toMutableList() ?: mutableListOf()
        val nowCompleted = if (lessonId in completed) {
            completed.remove(lessonId)
            false
        } else {
            completed.add(lessonId)
            true
        }
        val bookmarked = current?.bookmarkedLessonIds ?: emptyList()

        viewModelScope.launch {
            repository.updateEnrollmentProgress(
                courseId = courseId,
                completedLessonIds = completed,
                bookmarkedLessonIds = bookmarked,
                lastLessonId = lessonId
            ).onSuccess {
                _snackbarMessage.value = if (nowCompleted) "Class marked completed!" else "Marked as incomplete"
            }.onFailure {
                _snackbarMessage.value = it.localizedMessage ?: "Could not save progress"
            }
        }
    }

    fun toggleLessonBookmarked(courseId: String, lessonId: String) {
        val current = (dashboardState.value as? UiState.Success)?.data?.enrollmentByCourseId?.get(courseId)
        val bookmarked = current?.bookmarkedLessonIds?.toMutableList() ?: mutableListOf()
        val nowSaved = if (lessonId in bookmarked) {
            bookmarked.remove(lessonId)
            false
        } else {
            bookmarked.add(lessonId)
            true
        }
        val completed = current?.completedLessonIds ?: emptyList()

        viewModelScope.launch {
            repository.updateEnrollmentProgress(
                courseId = courseId,
                completedLessonIds = completed,
                bookmarkedLessonIds = bookmarked,
                lastLessonId = current?.lastLessonId ?: lessonId
            ).onSuccess {
                _snackbarMessage.value = if (nowSaved) "Saved to Bookmarks" else "Removed from Bookmarks"
            }.onFailure {
                _snackbarMessage.value = it.localizedMessage ?: "Could not update bookmark"
            }
        }
    }

    fun createNote(title: String, subject: String, content: String, courseId: String? = null) {
        viewModelScope.launch {
            repository.createNote(title, subject, content, courseId)
                .onSuccess { _snackbarMessage.value = "Revision note saved" }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "Could not save note" }
        }
    }

    fun updateNote(noteId: String, title: String, subject: String, content: String) {
        viewModelScope.launch {
            repository.updateNote(noteId, title, subject, content)
                .onSuccess { _snackbarMessage.value = "Revision note updated" }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "Could not update note" }
        }
    }

    fun deleteNote(noteId: String) {
        viewModelScope.launch {
            repository.deleteNote(noteId)
                .onSuccess { _snackbarMessage.value = "Note deleted" }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "Could not delete note" }
        }
    }

    fun saveQuizAttempt(quiz: Quiz, score: Int) {
        viewModelScope.launch {
            repository.saveQuizAttempt(quiz, score)
                .onSuccess { _snackbarMessage.value = "Quiz score saved!" }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "Could not save quiz score" }
        }
    }

    fun uploadCloudMaterial(
        context: Context,
        uri: Uri,
        title: String,
        subject: String,
        courseId: String?,
        mediaType: CloudMediaType
    ) {
        val (cloudName, preset) = currentCloudConfig()
        viewModelScope.launch {
            _uploadStatus.value = UploadStatus.Uploading("Uploading ${mediaType.label}...", 0.05f)
            val uploadResult = cloudinaryService.uploadUri(
                context = context,
                uri = uri,
                mediaType = mediaType,
                cloudName = cloudName,
                uploadPreset = preset,
                onProgress = { progress ->
                    _uploadStatus.value = UploadStatus.Uploading("Uploading ${mediaType.label}...", progress)
                }
            )
            uploadResult
                .onSuccess { res ->
                    repository.saveCloudMaterial(
                        title = title,
                        subject = subject,
                        courseId = courseId,
                        mediaType = mediaType,
                        uploadResult = res
                    ).onSuccess {
                        _snackbarMessage.value = "${mediaType.label} uploaded to Cloudinary!"
                    }.onFailure { err ->
                        _snackbarMessage.value = err.localizedMessage ?: "Saved failed"
                    }
                }
                .onFailure { err ->
                    _snackbarMessage.value = err.localizedMessage ?: "Cloudinary upload failed"
                }
            _uploadStatus.value = UploadStatus.Idle
        }
    }

    fun deleteCloudMaterial(materialId: Long) {
        viewModelScope.launch {
            repository.deleteCloudMaterial(materialId)
                .onSuccess { _snackbarMessage.value = "Removed from library" }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "Delete failed" }
        }
    }

    fun createCustomCourse(
        context: Context,
        title: String,
        subtitle: String,
        category: String,
        instructor: String,
        medium: String,
        coverImageUri: Uri?
    ) {
        val (cloudName, preset) = currentCloudConfig()
        viewModelScope.launch {
            var uploadedCoverUrl: String? = null
            if (coverImageUri != null) {
                _uploadStatus.value = UploadStatus.Uploading("Uploading batch banner...", 0.1f)
                val coverResult = cloudinaryService.uploadUri(
                    context = context,
                    uri = coverImageUri,
                    mediaType = CloudMediaType.IMAGE,
                    cloudName = cloudName,
                    uploadPreset = preset,
                    onProgress = { p ->
                        _uploadStatus.value = UploadStatus.Uploading("Uploading batch banner...", p)
                    }
                )
                coverResult
                    .onSuccess { uploadedCoverUrl = it.secureUrl }
                    .onFailure { err ->
                        _snackbarMessage.value = "Cover upload failed: ${err.localizedMessage ?: "using default"}"
                    }
                _uploadStatus.value = UploadStatus.Idle
            }

            repository.createCustomCourse(
                title = title,
                subtitle = subtitle,
                category = category,
                instructor = instructor,
                medium = medium,
                coverImageUrl = uploadedCoverUrl
            ).onSuccess {
                _snackbarMessage.value = "Batch '$title' created!"
            }.onFailure {
                _snackbarMessage.value = it.localizedMessage ?: "Could not create batch"
            }
        }
    }

    fun deleteCustomCourse(courseId: String) {
        viewModelScope.launch {
            repository.deleteCustomCourse(courseId)
                .onSuccess { _snackbarMessage.value = "Custom batch deleted" }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "Delete failed" }
        }
    }

    fun createCustomQuiz(
        title: String,
        category: String,
        durationMinutes: Int,
        difficulty: String,
        questions: List<QuizQuestion>
    ) {
        viewModelScope.launch {
            repository.createCustomQuiz(title, category, durationMinutes, difficulty, questions)
                .onSuccess { _snackbarMessage.value = "Quiz '$title' created!" }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "Could not create quiz" }
        }
    }

    fun deleteCustomQuiz(quizId: String) {
        viewModelScope.launch {
            repository.deleteCustomQuiz(quizId)
                .onSuccess { _snackbarMessage.value = "Quiz deleted" }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "Delete failed" }
        }
    }

    private data class BaseData(
        val profile: UserProfile?,
        val enrollments: List<Enrollment>,
        val notes: List<StudyNote>,
        val attempts: List<QuizAttempt>
    )

    private data class CloudStudioData(
        val materials: List<CloudMaterial>,
        val customCourses: List<Course>,
        val customQuizzes: List<Quiz>
    )

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
