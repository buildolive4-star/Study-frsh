package com.example

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.outlined.LibraryBooks
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.cloud.CloudMediaType
import com.example.data.CloudMaterial
import com.example.data.QuizQuestion
import com.example.data.ShikshaDatabase
import com.example.data.ShikshaRepository
import com.example.ui.ShikshaDashboardData
import com.example.ui.ShikshaViewModel
import com.example.ui.UiState
import com.example.ui.UploadStatus
import com.example.ui.screens.CloudMediaViewerScreen
import com.example.ui.screens.CourseDetailScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LessonReaderScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.QuizListScreen
import com.example.ui.screens.QuizPlayerScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.theme.ShikshaPathTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShikshaPathTheme {
                ShikshaAppShell()
            }
        }
    }
}

private enum class MainTab(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME(R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home, "nav_tab_home"),
    LIBRARY(
        R.string.nav_library,
        Icons.AutoMirrored.Filled.LibraryBooks,
        Icons.AutoMirrored.Outlined.LibraryBooks,
        "nav_tab_library"
    ),
    STUDIO(R.string.nav_studio, Icons.Filled.CloudUpload, Icons.Outlined.CloudUpload, "nav_tab_studio"),
    QUIZZES(R.string.nav_quizzes, Icons.Filled.Quiz, Icons.Outlined.Quiz, "nav_tab_quizzes"),
    PROFILE(R.string.nav_profile, Icons.Filled.Person, Icons.Outlined.Person, "nav_tab_profile")
}

@Composable
fun ShikshaAppShell() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val viewModel: ShikshaViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val db = ShikshaDatabase.getInstance(app)
                ShikshaViewModel(
                    repository = ShikshaRepository(db.shikshaDao())
                )
            }
        }
    )

    val dashboardState by viewModel.dashboardState.collectAsStateWithLifecycle()
    val uploadStatus by viewModel.uploadStatus.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearSnackbar()
    }

    var selectedTab by rememberSaveable { mutableStateOf(MainTab.HOME) }
    var activeCourseId by rememberSaveable { mutableStateOf<String?>(null) }
    var activeLessonId by rememberSaveable { mutableStateOf<String?>(null) }
    var activeQuizId by rememberSaveable { mutableStateOf<String?>(null) }
    var activeMaterialId by rememberSaveable { mutableStateOf<Long?>(null) }

    val dashboardData = (dashboardState as? UiState.Success)?.data

    // Priority 1: Cloud Media Viewer (Video / PDF / Image)
    if (activeMaterialId != null && dashboardData != null) {
        val material = dashboardData.cloudMaterials.find { it.id == activeMaterialId }
        if (material != null) {
            CloudMediaViewerScreen(
                material = material,
                cloudinaryService = viewModel.cloudinaryService,
                onBack = { activeMaterialId = null },
                onShowToast = { msg ->
                    scope.launch { snackbarHostState.showSnackbar(msg) }
                }
            )
            return
        } else {
            activeMaterialId = null
        }
    }

    // Priority 2: Quiz Player
    if (activeQuizId != null && dashboardData != null) {
        val quiz = dashboardData.findQuiz(activeQuizId!!)
        if (quiz != null) {
            QuizPlayerScreen(
                quiz = quiz,
                onBack = { activeQuizId = null },
                onSubmitScore = { completedQuiz, score ->
                    viewModel.saveQuizAttempt(completedQuiz, score)
                }
            )
            return
        } else {
            activeQuizId = null
        }
    }

    // Priority 3: Lesson Reader
    if (activeCourseId != null && activeLessonId != null && dashboardData != null) {
        val course = dashboardData.findCourse(activeCourseId!!)
        val lesson = course?.lessons?.find { it.id == activeLessonId }
        if (course != null && lesson != null) {
            val enrollment = dashboardData.enrollmentByCourseId[course.id]
            LessonReaderScreen(
                course = course,
                lesson = lesson,
                isCompleted = enrollment?.completedLessonIds?.contains(lesson.id) == true,
                isBookmarked = enrollment?.bookmarkedLessonIds?.contains(lesson.id) == true,
                onBack = { activeLessonId = null },
                onToggleComplete = { viewModel.toggleLessonCompleted(course.id, lesson.id) },
                onToggleBookmark = { viewModel.toggleLessonBookmarked(course.id, lesson.id) },
                onCreateNote = { title, subject, content, cId ->
                    viewModel.createNote(title, subject, content, cId)
                }
            )
            return
        } else {
            activeLessonId = null
        }
    }

    // Priority 4: Course Detail
    if (activeCourseId != null && dashboardData != null) {
        val course = dashboardData.findCourse(activeCourseId!!)
        if (course != null) {
            val enrollment = dashboardData.enrollmentByCourseId[course.id]
            CourseDetailScreen(
                course = course,
                allCourses = dashboardData.allCourses,
                enrollment = enrollment,
                courseMaterials = dashboardData.materialsForCourse(course.id),
                onBack = { activeCourseId = null },
                onEnroll = { viewModel.enrollInCourse(course.id) },
                onUnenroll = { viewModel.unenrollFromCourse(course.id) },
                onDeleteCustomBatch = if (course.isCustom) {
                    {
                        viewModel.deleteCustomCourse(course.id)
                        activeCourseId = null
                    }
                } else null,
                onOpenLesson = { lessonId -> activeLessonId = lessonId },
                onToggleBookmark = { lessonId -> viewModel.toggleLessonBookmarked(course.id, lessonId) },
                onOpenMaterial = { mat -> activeMaterialId = mat.id },
                onDeleteMaterial = { matId -> viewModel.deleteCloudMaterial(matId) },
                onUploadMaterial = { uri, title, subject, cId, mediaType ->
                    viewModel.uploadCloudMaterial(context, uri, title, subject, cId, mediaType)
                }
            )
            return
        } else {
            activeCourseId = null
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 640.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar {
                        MainTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { selectedTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes), maxLines = 1) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(modifier = Modifier.height(16.dp))
                        MainTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { selectedTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                ) {
                    when (val state = dashboardState) {
                        is UiState.Loading -> {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(36.dp),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Loading your study library...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        is UiState.Error -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = state.message,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.error,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        is UiState.Success -> {
                            ShikshaTabContent(
                                selectedTab = selectedTab,
                                dashboardData = state.data,
                                uploadStatus = uploadStatus,
                                onOpenCourse = { courseId -> activeCourseId = courseId },
                                onOpenLesson = { courseId, lessonId ->
                                    activeCourseId = courseId
                                    activeLessonId = lessonId
                                },
                                onEnrollCourse = { courseId -> viewModel.enrollInCourse(courseId) },
                                onOpenDailyQuiz = {
                                    selectedTab = MainTab.QUIZZES
                                    state.data.allQuizzes.firstOrNull()?.let { activeQuizId = it.id }
                                },
                                onStartQuiz = { quizId -> activeQuizId = quizId },
                                onOpenMaterial = { mat -> activeMaterialId = mat.id },
                                onDeleteMaterial = { matId -> viewModel.deleteCloudMaterial(matId) },
                                onUploadMaterial = { uri, title, subject, courseId, mediaType ->
                                    viewModel.uploadCloudMaterial(context, uri, title, subject, courseId, mediaType)
                                },
                                onCreateBatch = { title, subtitle, cat, inst, med, coverUri ->
                                    viewModel.createCustomCourse(context, title, subtitle, cat, inst, med, coverUri)
                                },
                                onCreateQuiz = { title, cat, dur, diff, qs ->
                                    viewModel.createCustomQuiz(title, cat, dur, diff, qs)
                                },
                                onCreateNote = { t, s, c, cId -> viewModel.createNote(t, s, c, cId) },
                                onUpdateNote = { id, t, s, c -> viewModel.updateNote(id, t, s, c) },
                                onDeleteNote = { id -> viewModel.deleteNote(id) },
                                onUpdateName = { name -> viewModel.updateDisplayName(name) },
                                onSelectTargetExam = { exam -> viewModel.updateTargetExam(exam) },
                                onUpdateCloudinaryConfig = { cloud, preset ->
                                    viewModel.updateCloudinaryConfig(cloud, preset)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShikshaTabContent(
    selectedTab: MainTab,
    dashboardData: ShikshaDashboardData,
    uploadStatus: UploadStatus,
    onOpenCourse: (String) -> Unit,
    onOpenLesson: (String, String) -> Unit,
    onEnrollCourse: (String) -> Unit,
    onOpenDailyQuiz: () -> Unit,
    onStartQuiz: (String) -> Unit,
    onOpenMaterial: (CloudMaterial) -> Unit,
    onDeleteMaterial: (Long) -> Unit,
    onUploadMaterial: (Uri, String, String, String?, CloudMediaType) -> Unit,
    onCreateBatch: (String, String, String, String, String, Uri?) -> Unit,
    onCreateQuiz: (String, String, Int, String, List<QuizQuestion>) -> Unit,
    onCreateNote: (String, String, String, String?) -> Unit,
    onUpdateNote: (String, String, String, String) -> Unit,
    onDeleteNote: (String) -> Unit,
    onUpdateName: (String) -> Unit,
    onSelectTargetExam: (String) -> Unit,
    onUpdateCloudinaryConfig: (String, String) -> Unit
) {
    when (selectedTab) {
        MainTab.HOME -> HomeScreen(
            dashboardData = dashboardData,
            fallbackUserName = "Student",
            onOpenCourse = onOpenCourse,
            onEnrollCourse = onEnrollCourse,
            onOpenDailyQuiz = onOpenDailyQuiz
        )

        MainTab.LIBRARY -> LibraryScreen(
            dashboardData = dashboardData,
            onOpenCourse = onOpenCourse,
            onOpenLesson = onOpenLesson,
            onOpenMaterial = onOpenMaterial,
            onDeleteMaterial = onDeleteMaterial,
            onCreateNote = onCreateNote,
            onUpdateNote = onUpdateNote,
            onDeleteNote = onDeleteNote
        )

        MainTab.STUDIO -> StudioScreen(
            dashboardData = dashboardData,
            uploadStatus = uploadStatus,
            onUploadMaterial = onUploadMaterial,
            onOpenMaterial = onOpenMaterial,
            onDeleteMaterial = onDeleteMaterial,
            onCreateBatch = onCreateBatch,
            onCreateQuiz = onCreateQuiz
        )

        MainTab.QUIZZES -> QuizListScreen(
            quizzes = dashboardData.allQuizzes,
            recentAttempts = dashboardData.quizAttempts,
            onStartQuiz = onStartQuiz
        )

        MainTab.PROFILE -> ProfileScreen(
            dashboardData = dashboardData,
            onUpdateName = onUpdateName,
            onSelectTargetExam = onSelectTargetExam,
            onUpdateCloudinaryConfig = onUpdateCloudinaryConfig
        )
    }
}
