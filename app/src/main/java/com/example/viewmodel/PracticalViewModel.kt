package com.example.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.ExamEntity
import com.example.data.repository.PracticalRepository
import com.example.domain.BatchTelemetry
import com.example.domain.DashboardFilter
import com.example.domain.ExamProjectSummary
import com.example.domain.PdfTemplateType
import com.example.domain.RubricSection
import com.example.domain.RubricSlot
import com.example.domain.StudentRecord
import com.example.pdf.A4VectorPdfEngine
import com.example.pdf.ExportedPdfResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface AppScreen {
    data object ExamProjects : AppScreen
    data class ExamDashboard(val examId: Long) : AppScreen
    data class StudentGrader(val examId: Long, val studentId: Long) : AppScreen
}

sealed interface PdfExportUiState {
    data object Idle : PdfExportUiState
    data object Generating : PdfExportUiState
    data class Success(val result: ExportedPdfResult) : PdfExportUiState
    data class Error(val message: String) : PdfExportUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class PracticalViewModel(
    private val repository: PracticalRepository,
    initialDarkMode: Boolean = true,
    private val onDarkModeChanged: (Boolean) -> Unit = {},
    initialCompactDashboard: Boolean = false,
    private val onCompactDashboardChanged: (Boolean) -> Unit = {}
) : ViewModel() {

    private val _isDarkMode = MutableStateFlow(initialDarkMode)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    private val _isCompactDashboard = MutableStateFlow(initialCompactDashboard)
    val isCompactDashboard: StateFlow<Boolean> = _isCompactDashboard.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    fun toggleDarkMode() {
        val next = !_isDarkMode.value
        _isDarkMode.value = next
        onDarkModeChanged(next)
    }

    fun toggleCompactDashboard() {
        val next = !_isCompactDashboard.value
        _isCompactDashboard.value = next
        onCompactDashboardChanged(next)
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    private val _currentScreen = MutableStateFlow<AppScreen>(AppScreen.ExamProjects)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _activeExamId = MutableStateFlow<Long?>(null)

    private val _selectedFilter = MutableStateFlow(DashboardFilter.ALL)
    val selectedFilter: StateFlow<DashboardFilter> = _selectedFilter.asStateFlow()

    private val _selectedSection = MutableStateFlow(RubricSection.EXP_1)
    val selectedSection: StateFlow<RubricSection> = _selectedSection.asStateFlow()

    private val _exportState = MutableStateFlow<PdfExportUiState>(PdfExportUiState.Idle)
    val exportState: StateFlow<PdfExportUiState> = _exportState.asStateFlow()

    val examSummaries: StateFlow<List<ExamProjectSummary>> = repository
        .observeExamSummaries()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val activeExam: StateFlow<ExamEntity?> = _activeExamId
        .flatMapLatest { id ->
            if (id == null) flowOf(null) else repository.observeExam(id)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val activeStudents: StateFlow<List<StudentRecord>> = _activeExamId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else repository.observeStudentRecords(id)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val activeTelemetry: StateFlow<BatchTelemetry> = activeStudents
        .map { BatchTelemetry.compute(it) }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = BatchTelemetry()
        )

    val filteredStudents: StateFlow<List<StudentRecord>> = combine(
        activeStudents,
        _selectedFilter,
        _searchQuery
    ) { students, filter, query ->
        val trimmed = query.trim()
        students.filter { record ->
            val matchesFilter = record.matchesFilter(filter)
            val matchesQuery = trimmed.isEmpty() ||
                record.fullName.contains(trimmed, ignoreCase = true) ||
                record.formattedRoll.contains(trimmed, ignoreCase = true) ||
                record.serialNumber.toString() == trimmed
            matchesFilter && matchesQuery
        }
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun openExamDashboard(examId: Long) {
        _activeExamId.value = examId
        _selectedFilter.value = DashboardFilter.ALL
        _searchQuery.value = ""
        _exportState.value = PdfExportUiState.Idle
        _currentScreen.value = AppScreen.ExamDashboard(examId)
    }

    fun openStudentGrader(examId: Long, studentId: Long, initialSection: RubricSection = RubricSection.EXP_1) {
        _activeExamId.value = examId
        _selectedSection.value = initialSection
        _currentScreen.value = AppScreen.StudentGrader(examId, studentId)
    }

    fun switchGraderStudent(studentId: Long) {
        val current = _currentScreen.value
        if (current is AppScreen.StudentGrader) {
            _currentScreen.value = current.copy(studentId = studentId)
        }
    }

    fun selectSection(section: RubricSection) {
        _selectedSection.value = section
    }

    fun setFilter(filter: DashboardFilter) {
        _selectedFilter.value = filter
    }

    fun navigateBack() {
        when (val screen = _currentScreen.value) {
            is AppScreen.StudentGrader -> {
                _currentScreen.value = AppScreen.ExamDashboard(screen.examId)
            }
            is AppScreen.ExamDashboard -> {
                _exportState.value = PdfExportUiState.Idle
                _currentScreen.value = AppScreen.ExamProjects
            }
            AppScreen.ExamProjects -> Unit
        }
    }

    fun createExam(
        examName: String,
        institutionName: String,
        examDate: Long,
        openImmediately: Boolean = true
    ) {
        val cleanedName = examName.trim()
        val cleanedInstitution = institutionName.trim()
        if (cleanedName.isEmpty()) return
        viewModelScope.launch {
            val newId = repository.createExam(
                examName = cleanedName,
                institutionName = cleanedInstitution,
                examDate = examDate
            )
            if (openImmediately) {
                openExamDashboard(newId)
            }
        }
    }

    fun updateExamDetails(
        examId: Long,
        examName: String,
        institutionName: String,
        examDate: Long
    ) {
        val cleanedName = examName.trim()
        if (cleanedName.isEmpty()) return
        viewModelScope.launch {
            repository.updateExamDetails(
                examId = examId,
                examName = cleanedName,
                institutionName = institutionName.trim(),
                examDate = examDate
            )
        }
    }

    fun cloneExam(
        sourceExamId: Long,
        newExamName: String? = null,
        institutionName: String? = null,
        examDate: Long? = null,
        includeStudents: Boolean = false
    ) {
        viewModelScope.launch {
            repository.cloneExam(
                sourceExamId = sourceExamId,
                newExamName = newExamName,
                institutionName = institutionName,
                examDate = examDate,
                includeStudents = includeStudents
            )
        }
    }

    fun deleteExam(examId: Long) {
        viewModelScope.launch {
            repository.deleteExam(examId)
            if (_activeExamId.value == examId) {
                _activeExamId.value = null
                _currentScreen.value = AppScreen.ExamProjects
            }
        }
    }

    fun addStudent(examId: Long, fullName: String) {
        val cleaned = fullName.trim()
        if (cleaned.isEmpty()) return
        viewModelScope.launch {
            repository.addStudent(examId, cleaned)
        }
    }

    fun updateStudentDetails(studentId: Long, fullName: String, isAbsent: Boolean) {
        val cleaned = fullName.trim()
        if (cleaned.isEmpty()) return
        viewModelScope.launch {
            repository.updateStudentDetails(studentId, cleaned, isAbsent)
        }
    }

    fun deleteStudent(studentId: Long) {
        viewModelScope.launch {
            repository.deleteStudent(studentId)
        }
    }

    fun setStudentAbsent(studentId: Long, isAbsent: Boolean) {
        viewModelScope.launch {
            repository.setStudentAbsent(studentId, isAbsent)
        }
    }

    fun updateMark(studentId: Long, slot: RubricSlot, mark: Int?) {
        viewModelScope.launch {
            repository.updateRubricMark(studentId, slot, mark)
        }
    }

    fun exportPdf(context: Context, template: PdfTemplateType) {
        val exam = activeExam.value ?: return
        val students = activeStudents.value
        _exportState.value = PdfExportUiState.Generating
        viewModelScope.launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    A4VectorPdfEngine.generateSinglePagePdf(
                        context = context.applicationContext,
                        exam = exam,
                        students = students,
                        template = template
                    )
                }
                _exportState.value = PdfExportUiState.Success(result)
            } catch (e: Exception) {
                _exportState.value = PdfExportUiState.Error(
                    e.message ?: "Failed to generate A4 PDF"
                )
            }
        }
    }

    fun resetExportState() {
        _exportState.value = PdfExportUiState.Idle
    }

    class Factory(
        private val repository: PracticalRepository,
        private val initialDarkMode: Boolean = true,
        private val onDarkModeChanged: (Boolean) -> Unit = {},
        private val initialCompactDashboard: Boolean = false,
        private val onCompactDashboardChanged: (Boolean) -> Unit = {}
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PracticalViewModel(
                repository = repository,
                initialDarkMode = initialDarkMode,
                onDarkModeChanged = onDarkModeChanged,
                initialCompactDashboard = initialCompactDashboard,
                onCompactDashboardChanged = onCompactDashboardChanged
            ) as T
        }
    }
}
