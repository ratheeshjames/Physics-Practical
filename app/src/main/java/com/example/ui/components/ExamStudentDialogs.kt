package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.local.ExamEntity
import com.example.data.repository.PracticalRepository
import com.example.domain.DateFormatters
import com.example.domain.ExamProjectSummary
import com.example.domain.StudentRecord
import com.example.ui.theme.BraunTokens

private const val ONE_DAY_MS = 86_400_000L

@Composable
fun EditExamDialog(
    exam: ExamEntity,
    onDismiss: () -> Unit,
    onSave: (examName: String, institutionName: String, examDate: Long) -> Unit
) {
    var examName by remember(exam.examId) { mutableStateOf(exam.examName) }
    var institutionName by remember(exam.examId) { mutableStateOf(exam.institutionName) }
    var dateMillis by remember(exam.examId) { mutableLongStateOf(exam.examDate) }
    var dateInput by remember(exam.examId) { mutableStateOf(DateFormatters.formatIsoDate(exam.examDate)) }
    var validationError by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(BraunTokens.Shape)
                .background(BraunTokens.Surface)
                .border(1.5.dp, BraunTokens.Vermilion, BraunTokens.Shape)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .testTag("edit_exam_dialog"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicText(
                    text = "EDIT EXAM DETAILS",
                    style = BraunTokens.MonoValue.copy(color = BraunTokens.Vermilion)
                )
                BraunIconButton(
                    onClick = onDismiss,
                    contentDescription = stringResource(R.string.cd_close_modal),
                    modifier = Modifier.size(38.dp)
                ) {
                    BraunCloseIcon(size = 14.dp)
                }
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
                modifier = Modifier.testTag("edit_exam_name_input")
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
                modifier = Modifier.testTag("edit_exam_institution_input")
            )

            ExamDateEditorBlock(
                dateInput = dateInput,
                onDateInputChange = { next ->
                    dateInput = next
                    dateMillis = DateFormatters.parseIsoDateOrDefault(next, dateMillis)
                },
                onAdjustDate = { newMillis ->
                    dateMillis = newMillis
                    dateInput = DateFormatters.formatIsoDate(newMillis)
                },
                currentDateMillis = dateMillis,
                inputTestTag = "edit_exam_date_input"
            )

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
                    onClick = onDismiss,
                    style = BraunButtonStyle.SECONDARY,
                    modifier = Modifier.weight(1f)
                )
                BraunButton(
                    label = "SAVE CHANGES",
                    onClick = {
                        if (examName.trim().isEmpty()) {
                            validationError = "ENTER AN EXAM BATCH NAME TO SAVE."
                        } else {
                            val resolvedDate = DateFormatters.parseIsoDateOrDefault(dateInput, dateMillis)
                            onSave(examName.trim(), institutionName.trim(), resolvedDate)
                        }
                    },
                    style = BraunButtonStyle.VERMILION,
                    modifier = Modifier
                        .weight(1.35f)
                        .testTag("confirm_edit_exam_button")
                )
            }
        }
    }
}

@Composable
fun CloneExamDialog(
    summary: ExamProjectSummary,
    onDismiss: () -> Unit,
    onConfirmClone: (examName: String, institutionName: String, examDate: Long, includeStudents: Boolean) -> Unit
) {
    val source = summary.exam
    val hasStudents = summary.totalStudents > 0
    var examName by remember(source.examId) {
        mutableStateOf(PracticalRepository.suggestedNextBatchTitle(source.examName))
    }
    var institutionName by remember(source.examId) { mutableStateOf(source.institutionName) }
    var dateMillis by remember(source.examId) { mutableLongStateOf(source.examDate) }
    var dateInput by remember(source.examId) { mutableStateOf(DateFormatters.formatIsoDate(source.examDate)) }
    var includeStudents by remember(source.examId) { mutableStateOf(hasStudents) }
    var validationError by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(BraunTokens.Shape)
                .background(BraunTokens.Surface)
                .border(1.5.dp, BraunTokens.Cobalt, BraunTokens.Shape)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .testTag("clone_exam_dialog"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    BasicText(
                        text = "CLONE EXAM BATCH",
                        style = BraunTokens.MonoValue.copy(color = BraunTokens.Cobalt)
                    )
                    BasicText(
                        text = "FROM: ${source.examName}",
                        style = BraunTokens.MonoMicro
                    )
                }
                BraunIconButton(
                    onClick = onDismiss,
                    contentDescription = stringResource(R.string.cd_close_modal),
                    modifier = Modifier.size(38.dp)
                ) {
                    BraunCloseIcon(size = 14.dp)
                }
            }
            BraunHairlineDivider()

            BraunLabeledTextField(
                label = "New Batch Name",
                value = examName,
                onValueChange = {
                    examName = it
                    validationError = null
                },
                placeholder = "e.g. Plus Two Physics Practical - Batch B",
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.testTag("clone_exam_name_input")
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
                modifier = Modifier.testTag("clone_exam_institution_input")
            )

            ExamDateEditorBlock(
                dateInput = dateInput,
                onDateInputChange = { next ->
                    dateInput = next
                    dateMillis = DateFormatters.parseIsoDateOrDefault(next, dateMillis)
                },
                onAdjustDate = { newMillis ->
                    dateMillis = newMillis
                    dateInput = DateFormatters.formatIsoDate(newMillis)
                },
                currentDateMillis = dateMillis,
                inputTestTag = "clone_exam_date_input"
            )

            // Roster Copy Selector: Metadata Only vs Include Students (Without Marks)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                BasicText(
                    text = "STUDENT ROSTER COPY MODE",
                    style = BraunTokens.MonoLabel
                )
                CloneOptionRow(
                    title = "METADATA ONLY (EMPTY ROSTER)",
                    subtitle = "Copies batch name, institution, and date with 0 students.",
                    selected = !includeStudents,
                    enabled = true,
                    onClick = { includeStudents = false },
                    modifier = Modifier.testTag("clone_mode_metadata_only")
                )
                CloneOptionRow(
                    title = if (hasStudents) {
                        "COPY ${summary.totalStudents} STUDENTS (WITHOUT MARKS)"
                    } else {
                        "COPY STUDENTS (NONE IN SOURCE)"
                    },
                    subtitle = "Copies student names & roll order with blank 0/11 evaluations and resets absent flags.",
                    selected = includeStudents && hasStudents,
                    enabled = hasStudents,
                    onClick = { if (hasStudents) includeStudents = true },
                    modifier = Modifier.testTag("clone_mode_with_students")
                )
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
                    onClick = onDismiss,
                    style = BraunButtonStyle.SECONDARY,
                    modifier = Modifier.weight(1f)
                )
                BraunButton(
                    label = if (includeStudents && hasStudents) "CLONE + ROSTER" else "CLONE BATCH",
                    onClick = {
                        if (examName.trim().isEmpty()) {
                            validationError = "ENTER A BATCH NAME TO CLONE."
                        } else {
                            val resolvedDate = DateFormatters.parseIsoDateOrDefault(dateInput, dateMillis)
                            onConfirmClone(
                                examName.trim(),
                                institutionName.trim(),
                                resolvedDate,
                                includeStudents && hasStudents
                            )
                        }
                    },
                    style = BraunButtonStyle.VERMILION,
                    modifier = Modifier
                        .weight(1.35f)
                        .testTag("confirm_clone_exam_button")
                )
            }
        }
    }
}

@Composable
private fun CloneOptionRow(
    title: String,
    subtitle: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = when {
        !enabled -> BraunTokens.Border.copy(alpha = 0.5f)
        selected -> BraunTokens.Cobalt
        else -> BraunTokens.Border
    }
    val bgColor = when {
        !enabled -> BraunTokens.WellEmpty.copy(alpha = 0.45f)
        selected -> BraunTokens.CobaltFill
        else -> BraunTokens.SurfaceElevated
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clip(BraunTokens.Shape)
            .background(bgColor)
            .border(
                width = if (selected) 1.5.dp else BraunTokens.HairlineWidth,
                color = borderColor,
                shape = BraunTokens.Shape
            )
            .clickable(enabled = enabled, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(16.dp)
                .clip(BraunTokens.Shape)
                .background(if (selected) BraunTokens.Cobalt else BraunTokens.Surface)
                .border(1.5.dp, borderColor, BraunTokens.Shape)
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            BasicText(
                text = title,
                style = BraunTokens.MonoLabel.copy(
                    color = when {
                        !enabled -> BraunTokens.InkMuted.copy(alpha = 0.6f)
                        selected -> BraunTokens.Cobalt
                        else -> BraunTokens.Ink
                    }
                )
            )
            BasicText(
                text = subtitle,
                style = BraunTokens.SansCaption.copy(
                    color = if (enabled) BraunTokens.InkMuted else BraunTokens.InkMuted.copy(alpha = 0.5f)
                )
            )
        }
    }
}

@Composable
fun EditStudentDialog(
    record: StudentRecord,
    onDismiss: () -> Unit,
    onSave: (fullName: String, isAbsent: Boolean) -> Unit
) {
    var fullName by remember(record.studentId) { mutableStateOf(record.fullName) }
    var isAbsent by remember(record.studentId) { mutableStateOf(record.isAbsent) }
    var validationError by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(BraunTokens.Shape)
                .background(BraunTokens.Surface)
                .border(1.5.dp, BraunTokens.Vermilion, BraunTokens.Shape)
                .padding(16.dp)
                .testTag("edit_student_dialog"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BraunStatusPill(
                        text = "ROLL #${record.formattedRoll}",
                        textColor = BraunTokens.Vermilion,
                        backgroundColor = BraunTokens.VermilionFill,
                        borderColor = BraunTokens.Vermilion.copy(alpha = 0.45f)
                    )
                    BasicText(
                        text = "EDIT STUDENT",
                        style = BraunTokens.MonoValue
                    )
                }
                BraunIconButton(
                    onClick = onDismiss,
                    contentDescription = stringResource(R.string.cd_close_modal),
                    modifier = Modifier.size(38.dp)
                ) {
                    BraunCloseIcon(size = 14.dp)
                }
            }
            BraunHairlineDivider()

            BraunLabeledTextField(
                label = "Student Full Name",
                value = fullName,
                onValueChange = {
                    fullName = it
                    validationError = null
                },
                placeholder = "Enter student full name",
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        val cleaned = fullName.trim()
                        if (cleaned.isEmpty()) {
                            validationError = "STUDENT NAME CANNOT BE EMPTY."
                        } else {
                            onSave(cleaned, isAbsent)
                        }
                    }
                ),
                modifier = Modifier.testTag("edit_student_name_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    BasicText(
                        text = "ATTENDANCE STATUS",
                        style = BraunTokens.MonoLabel
                    )
                    BasicText(
                        text = if (isAbsent) "Locked as ABS; excluded from batch average" else "Present & eligible for 40-mark grading",
                        style = BraunTokens.SansCaption
                    )
                }
                BraunAbsentToggle(
                    checked = isAbsent,
                    onCheckedChange = { isAbsent = it },
                    modifier = Modifier.testTag("edit_student_absent_toggle")
                )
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
                    onClick = onDismiss,
                    style = BraunButtonStyle.SECONDARY,
                    modifier = Modifier.weight(1f)
                )
                BraunButton(
                    label = "SAVE STUDENT",
                    onClick = {
                        val cleaned = fullName.trim()
                        if (cleaned.isEmpty()) {
                            validationError = "STUDENT NAME CANNOT BE EMPTY."
                        } else {
                            onSave(cleaned, isAbsent)
                        }
                    },
                    style = BraunButtonStyle.VERMILION,
                    modifier = Modifier
                        .weight(1.3f)
                        .testTag("confirm_edit_student_button")
                )
            }
        }
    }
}

@Composable
private fun ExamDateEditorBlock(
    dateInput: String,
    currentDateMillis: Long,
    onDateInputChange: (String) -> Unit,
    onAdjustDate: (Long) -> Unit,
    inputTestTag: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        BraunLabeledTextField(
            label = "Exam Date (YYYY-MM-DD)",
            value = dateInput,
            onValueChange = onDateInputChange,
            placeholder = "YYYY-MM-DD",
            textStyle = BraunTokens.MonoValue,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            modifier = Modifier.testTag(inputTestTag)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            BraunButton(
                label = "-1 DAY",
                onClick = { onAdjustDate(currentDateMillis - ONE_DAY_MS) },
                style = BraunButtonStyle.SECONDARY,
                minHeight = 36.dp
            )
            BraunButton(
                label = "TODAY",
                onClick = { onAdjustDate(System.currentTimeMillis()) },
                style = BraunButtonStyle.SECONDARY,
                minHeight = 36.dp
            )
            BraunButton(
                label = "+1 DAY",
                onClick = { onAdjustDate(currentDateMillis + ONE_DAY_MS) },
                style = BraunButtonStyle.SECONDARY,
                minHeight = 36.dp
            )
        }
    }
}
