package com.example

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.PracticalDatabase
import com.example.data.repository.PracticalRepository
import com.example.ui.screens.ExamDashboardScreen
import com.example.ui.screens.ExamProjectsScreen
import com.example.ui.screens.StudentGraderScreen
import com.example.ui.theme.BraunInstrumentTheme
import com.example.viewmodel.AppScreen
import com.example.viewmodel.PracticalViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedDarkMode = prefs.getBoolean(KEY_DARK_MODE, true) // Dark Mode enabled by default
        val savedCompactView = prefs.getBoolean(KEY_COMPACT_DASHBOARD, false)

        enableEdgeToEdge(
            statusBarStyle = if (savedDarkMode) {
                SystemBarStyle.dark(Color.TRANSPARENT)
            } else {
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
            },
            navigationBarStyle = if (savedDarkMode) {
                SystemBarStyle.dark(Color.TRANSPARENT)
            } else {
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
            }
        )

        val database = PracticalDatabase.getInstance(applicationContext)
        val repository = PracticalRepository(database.practicalDao())

        setContent {
            val viewModel: PracticalViewModel = viewModel(
                factory = PracticalViewModel.Factory(
                    repository = repository,
                    initialDarkMode = savedDarkMode,
                    onDarkModeChanged = { enabled ->
                        prefs.edit().putBoolean(KEY_DARK_MODE, enabled).apply()
                    },
                    initialCompactDashboard = savedCompactView,
                    onCompactDashboardChanged = { compact ->
                        prefs.edit().putBoolean(KEY_COMPACT_DASHBOARD, compact).apply()
                    }
                )
            )
            val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()

            SideEffect {
                enableEdgeToEdge(
                    statusBarStyle = if (isDarkMode) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    },
                    navigationBarStyle = if (isDarkMode) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    }
                )
            }

            BraunInstrumentTheme(isDark = isDarkMode) {
                PhysicsPracticalApp(
                    viewModel = viewModel,
                    isDarkMode = isDarkMode
                )
            }
        }
    }

    companion object {
        private const val PREFS_NAME = "braun_physics_prefs"
        private const val KEY_DARK_MODE = "dark_mode_enabled"
        private const val KEY_COMPACT_DASHBOARD = "compact_dashboard_enabled"
    }
}

private fun AppScreen.depth(): Int = when (this) {
    AppScreen.ExamProjects -> 0
    is AppScreen.ExamDashboard -> 1
    is AppScreen.StudentGrader -> 2
}

@Composable
private fun PhysicsPracticalApp(
    viewModel: PracticalViewModel,
    isDarkMode: Boolean
) {
    val context = LocalContext.current
    val screen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val summaries by viewModel.examSummaries.collectAsStateWithLifecycle()
    val activeExam by viewModel.activeExam.collectAsStateWithLifecycle()
    val allStudents by viewModel.activeStudents.collectAsStateWithLifecycle()
    val filteredStudents by viewModel.filteredStudents.collectAsStateWithLifecycle()
    val telemetry by viewModel.activeTelemetry.collectAsStateWithLifecycle()
    val selectedFilter by viewModel.selectedFilter.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val isCompactDashboard by viewModel.isCompactDashboard.collectAsStateWithLifecycle()
    val selectedSection by viewModel.selectedSection.collectAsStateWithLifecycle()
    val exportState by viewModel.exportState.collectAsStateWithLifecycle()

    AnimatedContent(
        targetState = screen,
        transitionSpec = {
            val goingForward = targetState.depth() >= initialState.depth()
            val duration = 160
            if (targetState.depth() == initialState.depth()) {
                fadeIn(tween(120)) togetherWith fadeOut(tween(90))
            } else if (goingForward) {
                (slideInHorizontally(tween(duration)) { it / 5 } + fadeIn(tween(duration))) togetherWith
                    (slideOutHorizontally(tween(130)) { -it / 6 } + fadeOut(tween(110)))
            } else {
                (slideInHorizontally(tween(duration)) { -it / 5 } + fadeIn(tween(duration))) togetherWith
                    (slideOutHorizontally(tween(130)) { it / 6 } + fadeOut(tween(110)))
            }
        },
        contentKey = { it::class },
        label = "screenNavTransition"
    ) { current ->
        when (current) {
            AppScreen.ExamProjects -> {
                ExamProjectsScreen(
                    summaries = summaries,
                    isDarkMode = isDarkMode,
                    onToggleDarkMode = viewModel::toggleDarkMode,
                    onCreateExam = { name, institution, date ->
                        viewModel.createExam(name, institution, date, openImmediately = true)
                    },
                    onEditExam = viewModel::updateExamDetails,
                    onOpenExam = { examId ->
                        viewModel.openExamDashboard(examId)
                    },
                    onCloneExam = { examId, name, institution, date, includeStudents ->
                        viewModel.cloneExam(
                            sourceExamId = examId,
                            newExamName = name,
                            institutionName = institution,
                            examDate = date,
                            includeStudents = includeStudents
                        )
                    },
                    onDeleteExam = { examId ->
                        viewModel.deleteExam(examId)
                    }
                )
            }

            is AppScreen.ExamDashboard -> {
                ExamDashboardScreen(
                    exam = activeExam,
                    allStudents = allStudents,
                    filteredStudents = filteredStudents,
                    telemetry = telemetry,
                    selectedFilter = selectedFilter,
                    searchQuery = searchQuery,
                    isCompactView = isCompactDashboard,
                    exportState = exportState,
                    isDarkMode = isDarkMode,
                    onToggleDarkMode = viewModel::toggleDarkMode,
                    onToggleCompactView = viewModel::toggleCompactDashboard,
                    onSearchQueryChange = viewModel::setSearchQuery,
                    onBack = viewModel::navigateBack,
                    onSelectFilter = viewModel::setFilter,
                    onAddStudent = { name -> viewModel.addStudent(current.examId, name) },
                    onEditExam = viewModel::updateExamDetails,
                    onEditStudent = viewModel::updateStudentDetails,
                    onOpenStudent = { studentId, section ->
                        viewModel.openStudentGrader(current.examId, studentId, section)
                    },
                    onQuickMarkUpdate = viewModel::updateMark,
                    onExportPdf = { template ->
                        viewModel.exportPdf(context, template)
                    },
                    onResetExport = viewModel::resetExportState
                )
            }

            is AppScreen.StudentGrader -> {
                StudentGraderScreen(
                    examName = activeExam?.examName ?: "",
                    students = allStudents,
                    activeStudentId = current.studentId,
                    selectedSection = selectedSection,
                    isDarkMode = isDarkMode,
                    onToggleDarkMode = viewModel::toggleDarkMode,
                    onBack = viewModel::navigateBack,
                    onSelectStudent = viewModel::switchGraderStudent,
                    onSelectSection = viewModel::selectSection,
                    onToggleAbsent = viewModel::setStudentAbsent,
                    onEditStudent = viewModel::updateStudentDetails,
                    onUpdateMark = viewModel::updateMark,
                    onDeleteStudent = viewModel::deleteStudent
                )
            }
        }
    }
}
