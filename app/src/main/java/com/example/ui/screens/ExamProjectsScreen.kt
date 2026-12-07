package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.domain.DateFormatters
import com.example.domain.ExamProjectSummary
import com.example.ui.components.BraunButton
import com.example.ui.components.BraunButtonStyle
import com.example.ui.components.BraunCloneIcon
import com.example.ui.components.BraunEditIcon
import com.example.ui.components.BraunHairlineDivider
import com.example.ui.components.BraunIconButton
import com.example.ui.components.BraunLabeledTextField
import com.example.ui.components.BraunPlusIcon
import com.example.ui.components.BraunStatusPill
import com.example.ui.components.BraunThemeToggleButton
import com.example.ui.components.BraunTrashIcon
import com.example.ui.components.CloneExamDialog
import com.example.ui.components.EditExamDialog
import com.example.ui.theme.BraunTokens

@Composable
fun ExamProjectsScreen(
    summaries: List<ExamProjectSummary>,
    isDarkMode: Boolean,
    onToggleDarkMode: () -> Unit,
    onCreateExam: (examName: String, institutionName: String, examDate: Long) -> Unit,
    onEditExam: (examId: Long, examName: String, institutionName: String, examDate: Long) -> Unit,
    onOpenExam: (Long) -> Unit,
    onCloneExam: (sourceExamId: Long, newExamName: String, institutionName: String, examDate: Long, includeStudents: Boolean) -> Unit,
    onDeleteExam: (Long) -> Unit
) {
    var showCreateForm by remember { mutableStateOf(false) }
    var examPendingEdit by remember { mutableStateOf<ExamProjectSummary?>(null) }
    var examPendingClone by remember { mutableStateOf<ExamProjectSummary?>(null) }
    var examPendingDelete by remember { mutableStateOf<ExamProjectSummary?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BraunTokens.Canvas)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        // Instrument Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(BraunTokens.Surface)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                BasicText(
                    text = "KERALA STATE DHSE · PLUS TWO · 40 PTS",
                    style = BraunTokens.MonoMicro.copy(color = BraunTokens.Vermilion),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                BasicText(
                    text = "Physics Practical",
                    style = BraunTokens.SansHeadline,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            BraunThemeToggleButton(
                isDarkMode = isDarkMode,
                onToggle = onToggleDarkMode,
                modifier = Modifier.testTag("projects_theme_toggle")
            )

            BraunButton(
                label = if (showCreateForm) "CLOSE" else stringResource(R.string.new_exam_label),
                onClick = { showCreateForm = !showCreateForm },
                style = if (showCreateForm) BraunButtonStyle.SECONDARY else BraunButtonStyle.PRIMARY,
                leadingIcon = if (showCreateForm) null else {
                    { BraunPlusIcon(tint = BraunTokens.Surface) }
                },
                modifier = Modifier.testTag("new_exam_button")
            )
        }
        BraunHairlineDivider()

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.navigationBars),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "create_exam_inline_form") {
                    androidx.compose.animation.AnimatedVisibility(
                        visible = showCreateForm,
                        enter = expandVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(tween(180)),
                        exit = shrinkVertically(tween(180)) + fadeOut(tween(140))
                    ) {
                        CreateExamInlineCard(
                            onCancel = { showCreateForm = false },
                            onCreate = { name, institution, dateMillis ->
                                showCreateForm = false
                                onCreateExam(name, institution, dateMillis)
                            }
                        )
                    }
                }

                // Batch Index Header
                item(key = "batch_count_header") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BasicText(
                            text = "SAVED EXAM BATCHES (${summaries.size})",
                            style = BraunTokens.MonoLabel
                        )
                        BasicText(
                            text = "OFFLINE SQLITE · AUTO-SAVE",
                            style = BraunTokens.MonoMicro
                        )
                    }
                }

                if (summaries.isEmpty() && !showCreateForm) {
                    item(key = "empty_projects_state") {
                        EmptyExamProjectsPanel(
                            onStartNew = { showCreateForm = true }
                        )
                    }
                } else {
                    items(summaries, key = { it.exam.examId }) { summary ->
                        ExamProjectCard(
                            summary = summary,
                            onOpen = { onOpenExam(summary.exam.examId) },
                            onEdit = { examPendingEdit = summary },
                            onClone = { examPendingClone = summary },
                            onDeleteRequest = { examPendingDelete = summary },
                            modifier = Modifier.animateItem()
                        )
                    }
                }
            }
        }
    }

    examPendingEdit?.let { target ->
        EditExamDialog(
            exam = target.exam,
            onDismiss = { examPendingEdit = null },
            onSave = { name, institution, dateMillis ->
                onEditExam(target.exam.examId, name, institution, dateMillis)
                examPendingEdit = null
            }
        )
    }

    examPendingClone?.let { target ->
        CloneExamDialog(
            summary = target,
            onDismiss = { examPendingClone = null },
            onConfirmClone = { name, institution, dateMillis, includeStudents ->
                onCloneExam(target.exam.examId, name, institution, dateMillis, includeStudents)
                examPendingClone = null
            }
        )
    }

    examPendingDelete?.let { target ->
        ConfirmDeleteDialog(
            title = "DELETE EXAM BATCH?",
            message = "Permanently remove \"${target.exam.examName}\" and all ${target.totalStudents} student evaluation records? This cannot be undone.",
            onDismiss = { examPendingDelete = null },
            onConfirm = {
                onDeleteExam(target.exam.examId)
                examPendingDelete = null
            }
        )
    }
}

@Composable
private fun CreateExamInlineCard(
    onCancel: () -> Unit,
    onCreate: (examName: String, institutionName: String, examDate: Long) -> Unit
) {
    var examName by remember { mutableStateOf("") }
    var institutionName by remember { mutableStateOf("") }
    var dateMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    var dateInput by remember { mutableStateOf(DateFormatters.formatIsoDate(dateMillis)) }
    var validationError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(BraunTokens.Shape)
            .background(BraunTokens.Surface)
            .border(1.5.dp, BraunTokens.Vermilion, BraunTokens.Shape)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BasicText(
                text = "CREATE NEW EXAM BATCH",
                style = BraunTokens.MonoLabel.copy(color = BraunTokens.Vermilion)
            )
            BasicText(
                text = "DHSE 40-MARK RUBRIC",
                style = BraunTokens.MonoMicro
            )
        }
        BraunHairlineDivider()

        BraunLabeledTextField(
            label = "Exam Name",
            value = examName,
            onValueChange = {
                examName = it
                validationError = null
            },
            placeholder = "e.g. Plus Two Physics Model Practical - Batch A",
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier.testTag("exam_name_input")
        )

        BraunLabeledTextField(
            label = "Institution / School Name",
            value = institutionName,
            onValueChange = { institutionName = it },
            placeholder = "e.g. Govt. Model Higher Secondary School",
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier.testTag("institution_name_input")
        )

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            BraunLabeledTextField(
                label = "Exam Date (YYYY-MM-DD)",
                value = dateInput,
                onValueChange = {
                    dateInput = it
                    dateMillis = DateFormatters.parseIsoDateOrDefault(it, dateMillis)
                },
                placeholder = "YYYY-MM-DD",
                textStyle = BraunTokens.MonoValue,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                modifier = Modifier.testTag("exam_date_input")
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val dayMs = 86_400_000L
                BraunButton(
                    label = "-1 DAY",
                    onClick = {
                        dateMillis -= dayMs
                        dateInput = DateFormatters.formatIsoDate(dateMillis)
                    },
                    style = BraunButtonStyle.SECONDARY,
                    minHeight = 36.dp
                )
                BraunButton(
                    label = "TODAY",
                    onClick = {
                        dateMillis = System.currentTimeMillis()
                        dateInput = DateFormatters.formatIsoDate(dateMillis)
                    },
                    style = BraunButtonStyle.SECONDARY,
                    minHeight = 36.dp
                )
                BraunButton(
                    label = "+1 DAY",
                    onClick = {
                        dateMillis += dayMs
                        dateInput = DateFormatters.formatIsoDate(dateMillis)
                    },
                    style = BraunButtonStyle.SECONDARY,
                    minHeight = 36.dp
                )
            }
        }

        validationError?.let { err ->
            BasicText(
                text = err,
                style = BraunTokens.MonoMicro.copy(color = BraunTokens.Absent)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BraunButton(
                label = "CANCEL",
                onClick = onCancel,
                style = BraunButtonStyle.SECONDARY,
                modifier = Modifier.weight(1f)
            )
            BraunButton(
                label = "CREATE BATCH",
                onClick = {
                    if (examName.trim().isEmpty()) {
                        validationError = "ENTER AN EXAM BATCH NAME TO CONTINUE."
                    } else {
                        val resolvedDate = DateFormatters.parseIsoDateOrDefault(dateInput, dateMillis)
                        onCreate(examName.trim(), institutionName.trim(), resolvedDate)
                    }
                },
                style = BraunButtonStyle.VERMILION,
                modifier = Modifier
                    .weight(1.4f)
                    .testTag("confirm_create_exam_button")
            )
        }
    }
}

@Composable
private fun ExamProjectCard(
    summary: ExamProjectSummary,
    onOpen: () -> Unit,
    onEdit: () -> Unit,
    onClone: () -> Unit,
    onDeleteRequest: () -> Unit,
    modifier: Modifier = Modifier
) {
    val presentCount = (summary.totalStudents - summary.absentCount).coerceAtLeast(0)
    val allDone = presentCount > 0 && summary.fullyGradedCount == presentCount
    val targetFraction = if (presentCount > 0) {
        (summary.fullyGradedCount.toFloat() / presentCount.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "batchProgress"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(BraunTokens.Shape)
            .background(BraunTokens.Surface)
            .border(
                width = BraunTokens.HairlineWidth,
                color = if (allDone) BraunTokens.Phosphor.copy(alpha = 0.55f) else BraunTokens.Border,
                shape = BraunTokens.Shape
            )
            .clickable(role = Role.Button, onClick = onOpen)
            .padding(14.dp)
            .testTag("exam_card_${summary.exam.examId}"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                BasicText(
                    text = summary.exam.examName,
                    style = BraunTokens.SansTitle,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (summary.exam.institutionName.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    BasicText(
                        text = summary.exam.institutionName,
                        style = BraunTokens.SansCaption,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            BraunStatusPill(
                text = DateFormatters.formatExamDate(summary.exam.examDate).uppercase(),
                textColor = BraunTokens.Cobalt,
                backgroundColor = BraunTokens.CobaltFill,
                borderColor = BraunTokens.Cobalt.copy(alpha = 0.45f)
            )
        }

        // Completion Telemetry Strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                BraunStatusPill(
                    text = "${summary.fullyGradedCount}/${summary.totalStudents} GRADED",
                    textColor = when {
                        allDone -> BraunTokens.Phosphor
                        summary.fullyGradedCount > 0 -> BraunTokens.Amber
                        else -> BraunTokens.InkMuted
                    },
                    backgroundColor = when {
                        allDone -> BraunTokens.PhosphorFill
                        summary.fullyGradedCount > 0 -> BraunTokens.AmberFill
                        else -> BraunTokens.WellEmpty
                    },
                    borderColor = when {
                        allDone -> BraunTokens.Phosphor.copy(alpha = 0.45f)
                        summary.fullyGradedCount > 0 -> BraunTokens.Amber.copy(alpha = 0.45f)
                        else -> BraunTokens.Border
                    }
                )
                if (summary.absentCount > 0) {
                    BraunStatusPill(
                        text = "${summary.absentCount} ABS",
                        textColor = BraunTokens.Absent,
                        backgroundColor = BraunTokens.AbsentFill,
                        borderColor = BraunTokens.Absent.copy(alpha = 0.4f)
                    )
                }
            }

            BasicText(
                text = "${summary.totalStudents} STUDENTS",
                style = BraunTokens.MonoMicro
            )
        }

        // Animated Precision Linear Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(BraunTokens.Shape)
                .background(BraunTokens.WellEmpty)
                .border(BraunTokens.HairlineWidth, BraunTokens.Border, BraunTokens.Shape)
        ) {
            if (animatedFraction > 0.005f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedFraction)
                        .height(6.dp)
                        .background(if (allDone) BraunTokens.Phosphor else BraunTokens.Amber)
                )
            }
        }

        BraunHairlineDivider()

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BraunButton(
                label = "OPEN",
                onClick = onOpen,
                style = BraunButtonStyle.PRIMARY,
                minHeight = 42.dp,
                modifier = Modifier.weight(1f)
            )
            BraunButton(
                label = "CLONE",
                onClick = onClone,
                style = BraunButtonStyle.SECONDARY,
                minHeight = 42.dp,
                leadingIcon = { BraunCloneIcon(tint = BraunTokens.Ink, size = 14.dp) },
                modifier = Modifier.testTag("clone_exam_${summary.exam.examId}")
            )
            BraunIconButton(
                onClick = onEdit,
                contentDescription = stringResource(R.string.cd_edit_exam),
                modifier = Modifier.testTag("edit_exam_${summary.exam.examId}")
            ) {
                BraunEditIcon(tint = BraunTokens.Ink)
            }
            BraunIconButton(
                onClick = onDeleteRequest,
                contentDescription = stringResource(R.string.cd_delete_exam),
                modifier = Modifier.testTag("delete_exam_${summary.exam.examId}")
            ) {
                BraunTrashIcon(tint = BraunTokens.Absent)
            }
        }
    }
}

@Composable
private fun EmptyExamProjectsPanel(onStartNew: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(BraunTokens.Shape)
            .background(BraunTokens.Surface)
            .border(BraunTokens.HairlineWidth, BraunTokens.Border, BraunTokens.Shape)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        BasicText(
            text = "INSTRUMENT READY · NO ACTIVE BATCHES",
            style = BraunTokens.MonoLabel.copy(color = BraunTokens.Vermilion)
        )
        BasicText(
            text = "Create your first Kerala DHSE Plus Two Physics Practical batch to begin roll-call entry, non-linear 11-slot grading (40 Marks), and single-page A4 PDF export.",
            style = BraunTokens.SansBody.copy(color = BraunTokens.InkMuted)
        )
        Spacer(modifier = Modifier.height(4.dp))
        BraunButton(
            label = "CREATE FIRST EXAM BATCH",
            onClick = onStartNew,
            style = BraunButtonStyle.VERMILION,
            leadingIcon = { BraunPlusIcon(tint = androidx.compose.ui.graphics.Color.White) },
            modifier = Modifier.testTag("empty_create_exam_button")
        )
    }
}

@Composable
fun ConfirmDeleteDialog(
    title: String,
    message: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(BraunTokens.Shape)
                .background(BraunTokens.Surface)
                .border(1.5.dp, BraunTokens.Border, BraunTokens.Shape)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BasicText(
                text = title,
                style = BraunTokens.MonoValue.copy(color = BraunTokens.Absent)
            )
            BasicText(
                text = message,
                style = BraunTokens.SansBody
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BraunButton(
                    label = "CANCEL",
                    onClick = onDismiss,
                    style = BraunButtonStyle.SECONDARY,
                    modifier = Modifier.weight(1f)
                )
                BraunButton(
                    label = "DELETE",
                    onClick = onConfirm,
                    style = BraunButtonStyle.DANGER,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("confirm_delete_button")
                )
            }
        }
    }
}
