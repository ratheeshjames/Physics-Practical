package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ExamEntity
import com.example.domain.BatchTelemetry
import com.example.domain.DHSE_MAX_TOTAL
import com.example.domain.DashboardFilter
import com.example.domain.DateFormatters
import com.example.domain.PdfTemplateType
import com.example.domain.RubricSection
import com.example.domain.RubricSlot
import com.example.domain.StudentRecord
import com.example.ui.components.BraunBackIcon
import com.example.ui.components.BraunButton
import com.example.ui.components.BraunButtonStyle
import com.example.ui.components.BraunCloseIcon
import com.example.ui.components.BraunCompactViewIcon
import com.example.ui.components.BraunEditIcon
import com.example.ui.components.BraunHairlineDivider
import com.example.ui.components.BraunIconButton
import com.example.ui.components.BraunPdfIcon
import com.example.ui.components.BraunSearchIcon
import com.example.ui.components.BraunThemeToggleButton
import com.example.ui.components.CompactLedStrip
import com.example.ui.components.EditExamDialog
import com.example.ui.components.EditStudentDialog
import com.example.ui.components.PdfExportDialog
import com.example.ui.components.PinnedBenchDock
import com.example.ui.components.SegmentedLedTrack
import com.example.ui.theme.BraunTokens
import com.example.viewmodel.PdfExportUiState
import java.util.Locale

@Composable
fun ExamDashboardScreen(
    exam: ExamEntity?,
    allStudents: List<StudentRecord>,
    filteredStudents: List<StudentRecord>,
    telemetry: BatchTelemetry,
    selectedFilter: DashboardFilter,
    searchQuery: String,
    isCompactView: Boolean,
    exportState: PdfExportUiState,
    isDarkMode: Boolean,
    onToggleDarkMode: () -> Unit,
    onToggleCompactView: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onBack: () -> Unit,
    onSelectFilter: (DashboardFilter) -> Unit,
    onAddStudent: (String) -> Unit,
    onEditExam: (examId: Long, examName: String, institutionName: String, examDate: Long) -> Unit,
    onEditStudent: (studentId: Long, fullName: String, isAbsent: Boolean) -> Unit,
    onOpenStudent: (studentId: Long, section: RubricSection) -> Unit,
    onQuickMarkUpdate: (studentId: Long, slot: RubricSlot, mark: Int?) -> Unit,
    onExportPdf: (PdfTemplateType) -> Unit,
    onResetExport: () -> Unit
) {
    BackHandler {
        if (searchQuery.isNotEmpty()) {
            onSearchQueryChange("")
        } else {
            onBack()
        }
    }

    // Keep device screen awake while actively supervising the laboratory floor
    val context = LocalContext.current
    DisposableEffect(context) {
        val window = context.findActivity()?.window
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    var showExportDialog by remember { mutableStateOf(false) }
    var showEditExamDialog by remember { mutableStateOf(false) }
    var studentPendingEdit by remember { mutableStateOf<StudentRecord?>(null) }
    var searchOpen by remember { mutableStateOf(searchQuery.isNotEmpty()) }

    // Single shared pulse animation for the entire dashboard; read strictly in draw phase
    val pulseTransition = rememberInfiniteTransition(label = "dashboardNextPulse")
    val pulseAlphaState = pulseTransition.animateFloat(
        initialValue = 0.40f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dashboardPulseAlpha"
    )
    val pulseAlphaProvider: () -> Float = remember { { pulseAlphaState.value } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BraunTokens.Canvas)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        // Clean Top Instrument Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(BraunTokens.Surface)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            BraunIconButton(
                onClick = onBack,
                contentDescription = stringResource(R.string.cd_back),
                borderColor = Color.Transparent,
                backgroundColor = Color.Transparent,
                modifier = Modifier
                    .size(44.dp)
                    .testTag("dashboard_back_button")
            ) {
                BraunBackIcon()
            }

            val editExamCd = stringResource(R.string.cd_edit_exam)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(BraunTokens.Shape)
                    .semantics { contentDescription = editExamCd }
                    .clickable(enabled = exam != null, role = Role.Button) {
                        showEditExamDialog = true
                    }
                    .padding(horizontal = 4.dp, vertical = 2.dp)
                    .testTag("dashboard_edit_exam_header")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    BasicText(
                        text = exam?.examName ?: "Loading…",
                        style = BraunTokens.SansTitle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (exam != null) {
                        BraunEditIcon(tint = BraunTokens.InkMuted, size = 12.dp)
                    }
                }
                val currentExam = exam
                if (currentExam != null) {
                    val subtitle = buildString {
                        if (currentExam.institutionName.isNotBlank()) {
                            append(currentExam.institutionName)
                            append(" · ")
                        }
                        append(DateFormatters.formatExamDate(currentExam.examDate))
                    }
                    BasicText(
                        text = subtitle,
                        style = BraunTokens.MonoMicro,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Quick Search Toggle
            BraunIconButton(
                onClick = {
                    if (searchOpen) {
                        searchOpen = false
                        onSearchQueryChange("")
                    } else {
                        searchOpen = true
                    }
                },
                contentDescription = "Search students by name",
                borderColor = if (searchOpen || searchQuery.isNotEmpty()) BraunTokens.Vermilion else Color.Transparent,
                backgroundColor = if (searchOpen || searchQuery.isNotEmpty()) BraunTokens.VermilionFill else Color.Transparent,
                modifier = Modifier
                    .size(44.dp)
                    .testTag("dashboard_search_toggle")
            ) {
                BraunSearchIcon(
                    tint = if (searchOpen || searchQuery.isNotEmpty()) BraunTokens.Vermilion else BraunTokens.Ink
                )
            }

            // Compact / Detailed Dashboard Toggle
            BraunIconButton(
                onClick = onToggleCompactView,
                contentDescription = if (isCompactView) "Switch to detailed cards" else "Switch to compact overview",
                borderColor = if (isCompactView) BraunTokens.Cobalt else Color.Transparent,
                backgroundColor = if (isCompactView) BraunTokens.CobaltFill else Color.Transparent,
                modifier = Modifier
                    .size(44.dp)
                    .testTag("dashboard_compact_toggle")
            ) {
                BraunCompactViewIcon(
                    isCompact = isCompactView,
                    tint = if (isCompactView) BraunTokens.Cobalt else BraunTokens.Ink
                )
            }

            // Dark / Light Mode Toggle
            BraunThemeToggleButton(
                isDarkMode = isDarkMode,
                onToggle = onToggleDarkMode,
                modifier = Modifier
                    .size(44.dp)
                    .testTag("dashboard_theme_toggle")
            )

            BraunButton(
                label = "PDF",
                onClick = {
                    onResetExport()
                    showExportDialog = true
                },
                style = BraunButtonStyle.VERMILION,
                minHeight = 42.dp,
                leadingIcon = { BraunPdfIcon(tint = Color.White, size = 14.dp) },
                modifier = Modifier.testTag("export_pdf_button")
            )
        }
        BraunHairlineDivider()

        // Collapsible Live Search Bar
        AnimatedVisibility(
            visible = searchOpen || searchQuery.isNotEmpty(),
            enter = expandVertically(spring(stiffness = Spring.StiffnessMedium)) + fadeIn(tween(150)),
            exit = shrinkVertically(tween(150)) + fadeOut(tween(120))
        ) {
            DashboardSearchBar(
                query = searchQuery,
                matchCount = filteredStudents.size,
                totalCount = allStudents.size,
                onQueryChange = onSearchQueryChange,
                onClose = {
                    searchOpen = false
                    onSearchQueryChange("")
                }
            )
        }

        // Slim Single-Strip LCD Telemetry Bar (no heavy nested boxes)
        SlimTelemetryStrip(telemetry = telemetry)
        BraunHairlineDivider()

        // Clean Floor-Triage Filter Chips
        FloorTriageFilterBar(
            allStudents = allStudents,
            selectedFilter = selectedFilter,
            onSelectFilter = onSelectFilter
        )
        BraunHairlineDivider()

        // Live Student Matrix (Compact At-a-Glance View vs Clean Detailed View)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            if (filteredStudents.isEmpty()) {
                EmptyDashboardListState(
                    hasAnyStudents = allStudents.isNotEmpty(),
                    activeFilter = selectedFilter,
                    searchQuery = searchQuery,
                    onClearSearch = { onSearchQueryChange("") },
                    onResetFilter = { onSelectFilter(DashboardFilter.ALL) }
                )
            } else {
                AnimatedContent(
                    targetState = isCompactView,
                    transitionSpec = { fadeIn(tween(130)) togetherWith fadeOut(tween(90)) },
                    label = "dashboardViewModeAnim"
                ) { compact ->
                    if (compact) {
                        LazyColumn(
                            modifier = Modifier
                                .widthIn(max = 760.dp)
                                .fillMaxSize()
                                .background(BraunTokens.Surface)
                        ) {
                            items(filteredStudents, key = { it.studentId }) { record ->
                                CompactStudentRow(
                                    record = record,
                                    onTap = {
                                        val smartSection = record.nextSlotToEvaluate?.section ?: RubricSection.EXP_1
                                        onOpenStudent(record.studentId, smartSection)
                                    },
                                    modifier = Modifier.animateItem()
                                )
                                BraunHairlineDivider(color = BraunTokens.Border.copy(alpha = 0.65f))
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .widthIn(max = 760.dp)
                                .fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(filteredStudents, key = { it.studentId }) { record ->
                                StudentMatrixRow(
                                    record = record,
                                    pulseAlphaProvider = pulseAlphaProvider,
                                    onRowTap = {
                                        val smartSection = record.nextSlotToEvaluate?.section ?: RubricSection.EXP_1
                                        onOpenStudent(record.studentId, smartSection)
                                    },
                                    onEditStudent = { studentPendingEdit = record },
                                    onSectionTap = { section ->
                                        onOpenStudent(record.studentId, section)
                                    },
                                    onQuickMarkUpdate = { slot, mark ->
                                        onQuickMarkUpdate(record.studentId, slot, mark)
                                    },
                                    modifier = Modifier.animateItem()
                                )
                            }
                        }
                    }
                }
            }
        }

        // Pinned Bottom Quick-Add Bench Dock
        PinnedBenchDock(
            nextRollNumber = allStudents.size + 1,
            onAddStudent = onAddStudent
        )
    }

    val currentExamForEdit = exam
    if (showEditExamDialog && currentExamForEdit != null) {
        EditExamDialog(
            exam = currentExamForEdit,
            onDismiss = { showEditExamDialog = false },
            onSave = { name, institution, dateMillis ->
                onEditExam(currentExamForEdit.examId, name, institution, dateMillis)
                showEditExamDialog = false
            }
        )
    }

    studentPendingEdit?.let { targetStudent ->
        EditStudentDialog(
            record = targetStudent,
            onDismiss = { studentPendingEdit = null },
            onSave = { newName, absent ->
                onEditStudent(targetStudent.studentId, newName, absent)
                studentPendingEdit = null
            }
        )
    }

    if (showExportDialog && exam != null) {
        PdfExportDialog(
            examName = exam.examName,
            telemetry = telemetry,
            exportState = exportState,
            onSelectTemplate = onExportPdf,
            onReviewPending = {
                showExportDialog = false
                onResetExport()
                onSelectFilter(DashboardFilter.PENDING)
            },
            onDismiss = {
                showExportDialog = false
                onResetExport()
            },
            onResetExport = onResetExport
        )
    }
}

@Composable
private fun DashboardSearchBar(
    query: String,
    matchCount: Int,
    totalCount: Int,
    onQueryChange: (String) -> Unit,
    onClose: () -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(BraunTokens.SurfaceElevated)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BraunSearchIcon(tint = BraunTokens.Vermilion, size = 16.dp)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 36.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (query.isEmpty()) {
                    BasicText(
                        text = "Search student by name or roll no…",
                        style = BraunTokens.SansBody.copy(color = BraunTokens.InkMuted),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = BraunTokens.SansBody,
                    cursorBrush = SolidColor(BraunTokens.Vermilion),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = {}),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                        .testTag("dashboard_search_input")
                )
            }

            if (query.isNotEmpty()) {
                BasicText(
                    text = "$matchCount/$totalCount",
                    style = BraunTokens.MonoMicro.copy(color = BraunTokens.Vermilion)
                )
            }

            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(BraunTokens.Shape)
                    .clickable(role = Role.Button, onClick = onClose)
                    .testTag("dashboard_search_clear"),
                contentAlignment = Alignment.Center
            ) {
                BraunCloseIcon(tint = BraunTokens.InkMuted, size = 14.dp)
            }
        }
        BraunHairlineDivider()
    }
}

@Composable
private fun SlimTelemetryStrip(telemetry: BatchTelemetry) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(BraunTokens.Surface)
            .padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SlimTelemetryCell(
            label = "DONE",
            value = telemetry.completedCount.toString(),
            accent = BraunTokens.Phosphor,
            modifier = Modifier.weight(1f)
        )
        VerticalHairline()
        SlimTelemetryCell(
            label = "PROG",
            value = telemetry.inProgressCount.toString(),
            accent = BraunTokens.Amber,
            modifier = Modifier.weight(1f)
        )
        VerticalHairline()
        SlimTelemetryCell(
            label = "TODO",
            value = telemetry.notStartedCount.toString(),
            accent = if (telemetry.notStartedCount > 0) BraunTokens.Vermilion else BraunTokens.InkMuted,
            modifier = Modifier.weight(1f)
        )
        VerticalHairline()
        val avgText = telemetry.batchAverage?.let { String.format(Locale.US, "%.1f", it) } ?: "—"
        SlimTelemetryCell(
            label = "AVG /40",
            value = avgText,
            accent = BraunTokens.Cobalt,
            modifier = Modifier.weight(1.15f)
        )
    }
}

@Composable
private fun VerticalHairline() {
    Box(
        modifier = Modifier
            .width(BraunTokens.HairlineWidth)
            .height(24.dp)
            .background(BraunTokens.Border)
    )
}

@Composable
private fun SlimTelemetryCell(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BasicText(
            text = label,
            style = BraunTokens.MonoMicro.copy(color = BraunTokens.InkMuted),
            maxLines = 1
        )
        AnimatedContent(
            targetState = value,
            transitionSpec = {
                (slideInVertically(tween(120)) { -it / 2 } + fadeIn(tween(120))) togetherWith
                    (slideOutVertically(tween(90)) { it / 2 } + fadeOut(tween(80)))
            },
            label = "slimTele_$label"
        ) { animatedVal ->
            BasicText(
                text = animatedVal,
                style = BraunTokens.MonoValue.copy(color = accent),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun FloorTriageFilterBar(
    allStudents: List<StudentRecord>,
    selectedFilter: DashboardFilter,
    onSelectFilter: (DashboardFilter) -> Unit
) {
    val filterCounts = remember(allStudents) {
        DashboardFilter.entries.associateWith { filter ->
            allStudents.count { it.matchesFilter(filter) }
        }
    }

    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .background(BraunTokens.Canvas),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        items(DashboardFilter.entries, key = { it.name }) { filter ->
            val count = filterCounts[filter] ?: 0
            val isSelected = selectedFilter == filter

            val accentColor = when (filter) {
                DashboardFilter.ALL -> BraunTokens.Vermilion
                DashboardFilter.PENDING -> BraunTokens.Amber
                DashboardFilter.MISSING_EXP_1 -> BraunTokens.Cobalt
                DashboardFilter.MISSING_EXP_2 -> BraunTokens.Cyan
                DashboardFilter.MISSING_VIVA -> BraunTokens.Magenta
                DashboardFilter.MISSING_RECORD -> BraunTokens.Phosphor
            }
            val shortLabel = when (filter) {
                DashboardFilter.ALL -> "ALL"
                DashboardFilter.PENDING -> "PENDING"
                DashboardFilter.MISSING_EXP_1 -> "EXP 1"
                DashboardFilter.MISSING_EXP_2 -> "EXP 2"
                DashboardFilter.MISSING_VIVA -> "VIVA"
                DashboardFilter.MISSING_RECORD -> "RECORD"
            }

            val bgColor by animateColorAsState(
                targetValue = if (isSelected) BraunTokens.Ink else BraunTokens.Surface,
                animationSpec = tween(160),
                label = "chipBg_${filter.name}"
            )

            Row(
                modifier = Modifier
                    .defaultMinSize(minHeight = 34.dp)
                    .clip(BraunTokens.Shape)
                    .background(bgColor)
                    .then(
                        if (!isSelected) {
                            Modifier.border(BraunTokens.HairlineWidth, BraunTokens.Border, BraunTokens.Shape)
                        } else {
                            Modifier
                        }
                    )
                    .clickable(role = Role.Tab) { onSelectFilter(filter) }
                    .padding(horizontal = 10.dp, vertical = 7.dp)
                    .testTag("filter_tab_${filter.name.lowercase()}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(BraunTokens.Shape)
                        .background(accentColor)
                )
                BasicText(
                    text = shortLabel,
                    style = BraunTokens.MonoMicro.copy(
                        color = if (isSelected) BraunTokens.Surface else BraunTokens.Ink
                    ),
                    maxLines = 1
                )
                BasicText(
                    text = count.toString(),
                    style = BraunTokens.MonoMicro.copy(
                        color = if (isSelected) accentColor else BraunTokens.InkMuted
                    ),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun StudentMatrixRow(
    record: StudentRecord,
    pulseAlphaProvider: () -> Float,
    onRowTap: () -> Unit,
    onEditStudent: () -> Unit,
    onSectionTap: (RubricSection) -> Unit,
    onQuickMarkUpdate: (slot: RubricSlot, mark: Int?) -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = when {
        record.isAbsent -> BraunTokens.Absent.copy(alpha = 0.45f)
        record.isComplete -> BraunTokens.Phosphor.copy(alpha = 0.55f)
        else -> BraunTokens.Border
    }

    val totalColors = if (!record.isAbsent && record.totalGradedCount > 0) {
        BraunTokens.scoreWellColors(record.grandTotal, DHSE_MAX_TOTAL)
    } else {
        null
    }

    val nextSlot = record.nextSlotToEvaluate
    val conciseStatus = when {
        record.isAbsent -> "Absent · Locked"
        record.isComplete -> "Completed · 11/11"
        nextSlot != null -> "Next: ${nextSlot.section.tabLabel} ${nextSlot.title}"
        else -> "Not started"
    }
    val statusColor = when {
        record.isAbsent -> BraunTokens.Absent
        record.isComplete -> BraunTokens.Phosphor
        nextSlot != null -> BraunTokens.InkMuted
        else -> BraunTokens.InkMuted
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(BraunTokens.Shape)
            .background(BraunTokens.Surface)
            .border(BraunTokens.HairlineWidth, borderColor, BraunTokens.Shape)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("student_row_${record.studentId}"),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        // Clean Single-Line Header: Roll + Name/Next-Subtitle + Score Readout (zero noisy pills/trash)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClick = onRowTap),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val badgeBg = when {
                record.isAbsent -> BraunTokens.Absent
                record.isComplete -> BraunTokens.Phosphor
                record.isInProgress -> BraunTokens.Amber
                else -> BraunTokens.WellEmpty
            }
            val badgeFg = when {
                record.isNotStarted -> BraunTokens.InkMuted
                else -> Color.White
            }
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(BraunTokens.Shape)
                    .background(badgeBg),
                contentAlignment = Alignment.Center
            ) {
                BasicText(
                    text = record.formattedRoll,
                    style = BraunTokens.MonoLabel.copy(color = badgeFg)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                BasicText(
                    text = record.fullName,
                    style = BraunTokens.SansTitle.copy(
                        color = if (record.isAbsent) BraunTokens.InkMuted else BraunTokens.Ink
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                BasicText(
                    text = conciseStatus,
                    style = BraunTokens.SansCaption.copy(color = statusColor),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Subtle borderless edit trigger for quick student rename/attendance update
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(BraunTokens.Shape)
                    .semantics { contentDescription = "Edit ${record.fullName}" }
                    .clickable(role = Role.Button, onClick = onEditStudent)
                    .testTag("dashboard_edit_student_${record.studentId}"),
                contentAlignment = Alignment.Center
            ) {
                BraunEditIcon(tint = BraunTokens.InkMuted, size = 14.dp)
            }

            // Clean Right-Aligned Score Readout
            val scoreFg = when {
                record.isAbsent -> BraunTokens.Absent
                totalColors != null -> totalColors.content
                else -> BraunTokens.InkMuted
            }
            val scoreBg = when {
                record.isAbsent -> BraunTokens.AbsentFill
                totalColors != null -> totalColors.background
                else -> BraunTokens.WellEmpty
            }
            Box(
                modifier = Modifier
                    .defaultMinSize(minWidth = 64.dp, minHeight = 30.dp)
                    .clip(BraunTokens.Shape)
                    .background(scoreBg)
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = if (record.isAbsent) "ABS" else "${record.grandTotal}/$DHSE_MAX_TOTAL",
                    transitionSpec = { fadeIn(tween(110)) togetherWith fadeOut(tween(80)) },
                    label = "studentTotalAnim"
                ) { labelText ->
                    BasicText(
                        text = labelText,
                        style = BraunTokens.MonoValue.copy(color = scoreFg),
                        maxLines = 1
                    )
                }
            }
        }

        // Clean Borderless 11-Block Icon Track with Inline Quick-Grade Popups
        SegmentedLedTrack(
            record = record,
            onSectionTap = onSectionTap,
            onQuickMarkUpdate = onQuickMarkUpdate,
            pulseAlphaProvider = pulseAlphaProvider
        )
    }
}

/**
 * High-density Compact Ledger Row — fits 10+ students on screen for instant batch scanning.
 */
@Composable
private fun CompactStudentRow(
    record: StudentRecord,
    onTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalColors = if (!record.isAbsent && record.totalGradedCount > 0) {
        BraunTokens.scoreWellColors(record.grandTotal, DHSE_MAX_TOTAL)
    } else {
        null
    }
    val rollColor = when {
        record.isAbsent -> BraunTokens.Absent
        record.isComplete -> BraunTokens.Phosphor
        record.isInProgress -> BraunTokens.Amber
        else -> BraunTokens.InkMuted
    }
    val scoreFg = when {
        record.isAbsent -> BraunTokens.Absent
        totalColors != null -> totalColors.content
        else -> BraunTokens.InkMuted
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 52.dp)
            .clickable(role = Role.Button, onClick = onTap)
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag("compact_student_row_${record.studentId}"),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BasicText(
                text = record.formattedRoll,
                style = BraunTokens.MonoLabel.copy(color = rollColor),
                modifier = Modifier.width(22.dp)
            )
            BasicText(
                text = record.fullName,
                style = BraunTokens.SansBody.copy(
                    color = if (record.isAbsent) BraunTokens.InkMuted else BraunTokens.Ink
                ),
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!record.isAbsent) {
                BasicText(
                    text = "${record.exp1Subtotal}·${record.exp2Subtotal}·${record.recordSubtotal}",
                    style = BraunTokens.MonoMicro.copy(color = BraunTokens.InkMuted),
                    maxLines = 1
                )
            }
            BasicText(
                text = if (record.isAbsent) "ABS" else "${record.grandTotal}/40",
                style = BraunTokens.MonoValue.copy(color = scoreFg),
                maxLines = 1
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CompactLedStrip(
                record = record,
                modifier = Modifier.weight(1f)
            )
            val nextSlot = record.nextSlotToEvaluate
            val nextLabel = when {
                record.isAbsent -> "ABS"
                record.isComplete -> "11/11"
                nextSlot != null -> "${nextSlot.section.tabLabel} ${nextSlot.shortCode}"
                else -> "0/11"
            }
            BasicText(
                text = nextLabel,
                style = BraunTokens.MonoMicro.copy(
                    color = when {
                        record.isAbsent -> BraunTokens.Absent
                        record.isComplete -> BraunTokens.Phosphor
                        else -> BraunTokens.Vermilion
                    }
                ),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun EmptyDashboardListState(
    hasAnyStudents: Boolean,
    activeFilter: DashboardFilter,
    searchQuery: String,
    onClearSearch: () -> Unit,
    onResetFilter: () -> Unit
) {
    Column(
        modifier = Modifier
            .widthIn(max = 560.dp)
            .fillMaxWidth()
            .padding(20.dp)
            .clip(BraunTokens.Shape)
            .background(BraunTokens.Surface)
            .border(BraunTokens.HairlineWidth, BraunTokens.Border, BraunTokens.Shape)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        val title = when {
            !hasAnyStudents -> "ROSTER EMPTY · READY FOR BENCH ENTRY"
            searchQuery.isNotBlank() -> "NO STUDENTS MATCH \"$searchQuery\""
            else -> "NO MATCHES FOR ${activeFilter.label}"
        }
        val body = when {
            !hasAnyStudents -> "Type student names into the pinned bench dock below and press Done or ADD. Roll numbers 01, 02, 03… are assigned automatically."
            searchQuery.isNotBlank() -> "Try a different student name or roll number, or clear the active search query."
            else -> "All students in this batch have satisfied the ${activeFilter.label} criterion."
        }

        BasicText(
            text = title,
            style = BraunTokens.MonoLabel.copy(color = BraunTokens.Vermilion)
        )
        BasicText(
            text = body,
            style = BraunTokens.SansBody.copy(color = BraunTokens.InkMuted)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (searchQuery.isNotBlank()) {
                BraunButton(
                    label = "CLEAR SEARCH",
                    onClick = onClearSearch,
                    style = BraunButtonStyle.SECONDARY
                )
            }
            if (hasAnyStudents && activeFilter != DashboardFilter.ALL) {
                BraunButton(
                    label = "SHOW ALL",
                    onClick = onResetFilter,
                    style = BraunButtonStyle.SECONDARY
                )
            }
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
