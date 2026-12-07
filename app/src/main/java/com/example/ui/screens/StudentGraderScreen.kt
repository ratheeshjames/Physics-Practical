package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.example.R
import com.example.domain.DHSE_MAX_TOTAL
import com.example.domain.RubricSection
import com.example.domain.RubricSlot
import com.example.domain.StudentRecord
import com.example.domain.TOTAL_RUBRIC_SLOTS
import com.example.ui.components.BraunAbsentToggle
import com.example.ui.components.BraunBackIcon
import com.example.ui.components.BraunButton
import com.example.ui.components.BraunButtonStyle
import com.example.ui.components.BraunChevronDownIcon
import com.example.ui.components.BraunEditIcon
import com.example.ui.components.BraunHairlineDivider
import com.example.ui.components.BraunIconButton
import com.example.ui.components.BraunLockIcon
import com.example.ui.components.BraunMarkSelector
import com.example.ui.components.BraunStatusPill
import com.example.ui.components.BraunThemeToggleButton
import com.example.ui.components.EditStudentDialog
import com.example.ui.theme.BraunTokens
import kotlinx.coroutines.launch

@Composable
fun StudentGraderScreen(
    examName: String,
    students: List<StudentRecord>,
    activeStudentId: Long,
    selectedSection: RubricSection,
    isDarkMode: Boolean,
    onToggleDarkMode: () -> Unit,
    onBack: () -> Unit,
    onSelectStudent: (Long) -> Unit,
    onSelectSection: (RubricSection) -> Unit,
    onToggleAbsent: (studentId: Long, isAbsent: Boolean) -> Unit,
    onEditStudent: (studentId: Long, fullName: String, isAbsent: Boolean) -> Unit,
    onUpdateMark: (studentId: Long, slot: RubricSlot, mark: Int?) -> Unit,
    onDeleteStudent: (studentId: Long) -> Unit
) {
    BackHandler(onBack = onBack)

    val currentIndex = students.indexOfFirst { it.studentId == activeStudentId }.coerceAtLeast(0)
    val record = students.getOrNull(currentIndex)
    var studentDropdownOpen by remember { mutableStateOf(false) }
    var showEditStudentDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BraunTokens.Canvas)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        // Top Bar: Back + Exam Context + Dark Mode Toggle + Score-Coded Grand Total
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(BraunTokens.Surface)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BraunIconButton(
                onClick = onBack,
                contentDescription = stringResource(R.string.cd_back),
                modifier = Modifier.testTag("grader_back_button")
            ) {
                BraunBackIcon()
            }

            Column(modifier = Modifier.weight(1f)) {
                BasicText(
                    text = "NON-LINEAR STUDENT GRADER",
                    style = BraunTokens.MonoMicro.copy(color = BraunTokens.Vermilion),
                    maxLines = 1
                )
                BasicText(
                    text = examName,
                    style = BraunTokens.SansCaption.copy(color = BraunTokens.Ink),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            BraunThemeToggleButton(
                isDarkMode = isDarkMode,
                onToggle = onToggleDarkMode,
                modifier = Modifier.testTag("grader_theme_toggle")
            )

            if (record != null) {
                val totalColors = if (!record.isAbsent && record.totalGradedCount > 0) {
                    BraunTokens.scoreWellColors(record.grandTotal, DHSE_MAX_TOTAL)
                } else {
                    null
                }
                val totalBg by animateColorAsState(
                    targetValue = when {
                        record.isAbsent -> BraunTokens.AbsentFill
                        totalColors != null -> totalColors.background
                        else -> BraunTokens.WellEmpty
                    },
                    animationSpec = tween(200),
                    label = "graderTotalBg"
                )
                val totalFg by animateColorAsState(
                    targetValue = when {
                        record.isAbsent -> BraunTokens.Absent
                        totalColors != null -> totalColors.content
                        else -> BraunTokens.Ink
                    },
                    animationSpec = tween(200),
                    label = "graderTotalFg"
                )
                val totalBorder by animateColorAsState(
                    targetValue = when {
                        record.isAbsent -> BraunTokens.Absent
                        totalColors != null -> totalColors.border
                        else -> BraunTokens.Border
                    },
                    animationSpec = tween(200),
                    label = "graderTotalBorder"
                )
                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 78.dp, minHeight = 46.dp)
                        .clip(BraunTokens.Shape)
                        .background(totalBg)
                        .border(BraunTokens.HairlineWidth, totalBorder, BraunTokens.Shape)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedContent(
                        targetState = if (record.isAbsent) "ABS" else "${record.grandTotal}/$DHSE_MAX_TOTAL",
                        transitionSpec = { fadeIn(tween(160)) togetherWith fadeOut(tween(110)) },
                        label = "graderTotalAnim"
                    ) { scoreLabel ->
                        BasicText(
                            text = scoreLabel,
                            style = BraunTokens.MonoValue.copy(color = totalFg)
                        )
                    }
                }
            }
        }
        BraunHairlineDivider()

        if (record == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                BasicText(
                    text = "STUDENT RECORD NOT FOUND",
                    style = BraunTokens.MonoValue.copy(color = BraunTokens.InkMuted)
                )
            }
            return
        }

        // Student Switcher Strip: [ ◄ PREV ]  [ Selector Dropdown ]  [ NEXT ► ]
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(BraunTokens.Surface)
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BraunButton(
                    label = "◄ PREV",
                    onClick = {
                        if (currentIndex > 0) {
                            onSelectStudent(students[currentIndex - 1].studentId)
                        }
                    },
                    enabled = currentIndex > 0,
                    style = BraunButtonStyle.SECONDARY,
                    minHeight = 48.dp,
                    modifier = Modifier.testTag("grader_prev_button")
                )

                // Clickable Student Selector Dropdown Trigger
                val dropdownBorder by animateColorAsState(
                    targetValue = if (studentDropdownOpen) BraunTokens.Vermilion else BraunTokens.Border,
                    animationSpec = tween(160),
                    label = "switcherBorder"
                )
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(BraunTokens.Shape)
                        .background(BraunTokens.Canvas)
                        .border(
                            width = if (studentDropdownOpen) 1.5.dp else BraunTokens.HairlineWidth,
                            color = dropdownBorder,
                            shape = BraunTokens.Shape
                        )
                        .clickable(role = Role.DropdownList) { studentDropdownOpen = true }
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                        .testTag("student_switcher_dropdown"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val rollBg = when {
                        record.isAbsent -> BraunTokens.Absent
                        record.isComplete -> BraunTokens.Phosphor
                        record.isInProgress -> BraunTokens.Amber
                        else -> BraunTokens.Ink
                    }
                    Box(
                        modifier = Modifier
                            .clip(BraunTokens.Shape)
                            .background(rollBg)
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                    ) {
                        BasicText(
                            text = record.formattedRoll,
                            style = BraunTokens.MonoLabel.copy(
                                color = if (record.isNotStarted) BraunTokens.Surface else Color.White
                            )
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        BasicText(
                            text = record.fullName,
                            style = BraunTokens.SansTitle,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        BasicText(
                            text = if (record.isAbsent) "ABSENT" else "${record.totalGradedCount}/$TOTAL_RUBRIC_SLOTS GRADED",
                            style = BraunTokens.MonoMicro.copy(
                                color = when {
                                    record.isAbsent -> BraunTokens.Absent
                                    record.isComplete -> BraunTokens.Phosphor
                                    record.isInProgress -> BraunTokens.Amber
                                    else -> BraunTokens.InkMuted
                                }
                            )
                        )
                    }

                    BraunChevronDownIcon(tint = BraunTokens.Ink)
                }

                BraunButton(
                    label = "NEXT ►",
                    onClick = {
                        if (currentIndex < students.lastIndex) {
                            onSelectStudent(students[currentIndex + 1].studentId)
                        }
                    },
                    enabled = currentIndex < students.lastIndex,
                    style = BraunButtonStyle.SECONDARY,
                    minHeight = 48.dp,
                    modifier = Modifier.testTag("grader_next_button")
                )
            }

            if (studentDropdownOpen) {
                Popup(
                    alignment = Alignment.TopCenter,
                    offset = IntOffset(0, 148),
                    onDismissRequest = { studentDropdownOpen = false },
                    properties = PopupProperties(focusable = true)
                ) {
                    StudentSwitcherMenu(
                        students = students,
                        activeStudentId = record.studentId,
                        onPick = { pickedId ->
                            studentDropdownOpen = false
                            onSelectStudent(pickedId)
                        }
                    )
                }
            }
        }
        BraunHairlineDivider()

        // Status + Absent Toggle Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(BraunTokens.Canvas)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            BraunStatusPill(
                text = record.statusTagText(),
                textColor = when {
                    record.isAbsent -> BraunTokens.Absent
                    record.isComplete -> BraunTokens.Phosphor
                    record.isInProgress -> BraunTokens.Amber
                    else -> BraunTokens.InkMuted
                },
                backgroundColor = when {
                    record.isAbsent -> BraunTokens.AbsentFill
                    record.isComplete -> BraunTokens.PhosphorFill
                    record.isInProgress -> BraunTokens.AmberFill
                    else -> BraunTokens.WellEmpty
                },
                borderColor = BraunTokens.Border,
                modifier = Modifier.weight(1f, fill = false)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BraunIconButton(
                    onClick = { showEditStudentDialog = true },
                    contentDescription = stringResource(R.string.cd_edit_student),
                    modifier = Modifier.testTag("grader_edit_student_button")
                ) {
                    BraunEditIcon(tint = BraunTokens.Ink)
                }
                BraunAbsentToggle(
                    checked = record.isAbsent,
                    onCheckedChange = { checked -> onToggleAbsent(record.studentId, checked) },
                    modifier = Modifier.testTag("grader_absent_toggle")
                )
            }
        }
        BraunHairlineDivider()

        // Hairline Section Tabs: EXP 1 (xx/18) | EXP 2 (xx/18) | RECORD (x/4)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(BraunTokens.Surface)
        ) {
            RubricSection.entries.forEachIndexed { idx, section ->
                val isSelected = selectedSection == section
                val subScore = record.sectionSubtotal(section)
                val tabLabel = if (record.isAbsent) {
                    "${section.tabLabel} (ABS)"
                } else {
                    "${section.tabLabel} ($subScore/${section.maxMarks})"
                }
                val sectionComplete = !record.isAbsent &&
                    record.sectionGradedCount(section) == RubricSlot.forSection(section).size

                val tabTextColor by animateColorAsState(
                    targetValue = when {
                        isSelected -> BraunTokens.Ink
                        sectionComplete -> BraunTokens.Phosphor
                        else -> BraunTokens.InkMuted
                    },
                    animationSpec = tween(180),
                    label = "tabText_$idx"
                )
                val barColor by animateColorAsState(
                    targetValue = if (isSelected) BraunTokens.Vermilion else Color.Transparent,
                    animationSpec = tween(180),
                    label = "tabBar_$idx"
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .clickable(role = Role.Tab) { onSelectSection(section) }
                        .testTag("section_tab_${section.name.lowercase()}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 13.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        BasicText(
                            text = tabLabel,
                            style = BraunTokens.MonoLabel.copy(color = tabTextColor),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(BraunTokens.ActiveTabBarHeight)
                            .background(barColor)
                    )
                }
                if (idx < RubricSection.entries.lastIndex) {
                    Box(
                        modifier = Modifier
                            .width(BraunTokens.HairlineWidth)
                            .height(48.dp)
                            .background(BraunTokens.Border)
                    )
                }
            }
        }
        BraunHairlineDivider()

        // Animated Section Content & Rubric Slots
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AnimatedVisibility(
                    visible = record.isAbsent,
                    enter = expandVertically(spring(stiffness = Spring.StiffnessMedium)) + fadeIn(tween(180)),
                    exit = shrinkVertically(tween(150)) + fadeOut(tween(120))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(BraunTokens.Shape)
                            .background(BraunTokens.AbsentFill)
                            .border(BraunTokens.HairlineWidth, BraunTokens.Absent, BraunTokens.Shape)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        BraunLockIcon(tint = BraunTokens.Absent)
                        BasicText(
                            text = "STUDENT MARKED ABSENT — RUBRIC SLOTS ARE LOCKED AND EXCLUDED FROM BATCH AVERAGE.",
                            style = BraunTokens.MonoMicro.copy(color = BraunTokens.Absent)
                        )
                    }
                }

                AnimatedContent(
                    targetState = selectedSection,
                    transitionSpec = {
                        val forward = targetState.ordinal >= initialState.ordinal
                        if (forward) {
                            (slideInHorizontally(tween(140)) { it / 6 } + fadeIn(tween(130))) togetherWith
                                (slideOutHorizontally(tween(110)) { -it / 7 } + fadeOut(tween(100)))
                        } else {
                            (slideInHorizontally(tween(140)) { -it / 6 } + fadeIn(tween(130))) togetherWith
                                (slideOutHorizontally(tween(110)) { it / 7 } + fadeOut(tween(100)))
                        }
                    },
                    label = "rubricSectionTransition"
                ) { activeSec ->
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        val slots = RubricSlot.forSection(activeSec)
                        slots.forEach { slot ->
                            BraunMarkSelector(
                                slot = slot,
                                currentMark = record.markFor(slot),
                                isLockedAbsent = record.isAbsent,
                                onMarkSelected = { mark ->
                                    onUpdateMark(record.studentId, slot, mark)
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Section & Grand Total Readout Strip + Quick Section Advance
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(BraunTokens.Shape)
                        .background(BraunTokens.Surface)
                        .border(BraunTokens.HairlineWidth, BraunTokens.Border, BraunTokens.Shape)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val secSubtotal = record.sectionSubtotal(selectedSection)
                    val secColors = if (!record.isAbsent && record.sectionGradedCount(selectedSection) > 0) {
                        BraunTokens.scoreWellColors(secSubtotal, selectedSection.maxMarks)
                    } else null
                    val grandColors = if (!record.isAbsent && record.totalGradedCount > 0) {
                        BraunTokens.scoreWellColors(record.grandTotal, DHSE_MAX_TOTAL)
                    } else null

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            BasicText(
                                text = "${selectedSection.title.uppercase()} SUBTOTAL",
                                style = BraunTokens.MonoMicro
                            )
                            BasicText(
                                text = if (record.isAbsent) "ABS" else "$secSubtotal / ${selectedSection.maxMarks}",
                                style = BraunTokens.MonoDisplay.copy(
                                    color = when {
                                        record.isAbsent -> BraunTokens.Absent
                                        secColors != null -> secColors.content
                                        else -> BraunTokens.Ink
                                    }
                                )
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            BasicText(
                                text = "GRAND TOTAL (40)",
                                style = BraunTokens.MonoMicro
                            )
                            BasicText(
                                text = if (record.isAbsent) "ABS" else "${record.grandTotal} / $DHSE_MAX_TOTAL",
                                style = BraunTokens.MonoDisplay.copy(
                                    color = when {
                                        record.isAbsent -> BraunTokens.Absent
                                        grandColors != null -> grandColors.content
                                        else -> BraunTokens.Ink
                                    }
                                )
                            )
                        }
                    }

                    BraunHairlineDivider()

                    val nextSection = when (selectedSection) {
                        RubricSection.EXP_1 -> RubricSection.EXP_2
                        RubricSection.EXP_2 -> RubricSection.RECORD
                        RubricSection.RECORD -> RubricSection.EXP_1
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BraunButton(
                            label = "JUMP TO ${nextSection.tabLabel} ►",
                            onClick = { onSelectSection(nextSection) },
                            style = BraunButtonStyle.SECONDARY,
                            modifier = Modifier.weight(1f)
                        )
                        BraunButton(
                            label = "REMOVE",
                            onClick = { showDeleteConfirm = true },
                            style = BraunButtonStyle.DANGER,
                            modifier = Modifier.testTag("grader_delete_student_button")
                        )
                    }
                }
            }
        }

        // Pinned Bottom Return-to-Dashboard Action Dock (always within thumb reach)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(BraunTokens.Surface)
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            BraunHairlineDivider()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BraunButton(
                    label = "DASHBOARD",
                    onClick = onBack,
                    style = BraunButtonStyle.VERMILION,
                    minHeight = 48.dp,
                    leadingIcon = { BraunBackIcon(tint = Color.White, size = 15.dp) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("grader_bottom_return_dashboard")
                )
                if (currentIndex < students.lastIndex) {
                    BraunButton(
                        label = "NEXT STUDENT ►",
                        onClick = { onSelectStudent(students[currentIndex + 1].studentId) },
                        style = BraunButtonStyle.PRIMARY,
                        minHeight = 48.dp,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("grader_bottom_next_student")
                    )
                }
            }
        }
    }

    if (showEditStudentDialog && record != null) {
        EditStudentDialog(
            record = record,
            onDismiss = { showEditStudentDialog = false },
            onSave = { newName, absent ->
                onEditStudent(record.studentId, newName, absent)
                showEditStudentDialog = false
            }
        )
    }

    if (showDeleteConfirm && record != null) {
        ConfirmDeleteDialog(
            title = "REMOVE STUDENT #${record.formattedRoll}?",
            message = "Delete ${record.fullName} and all graded marks from this exam batch?",
            onDismiss = { showDeleteConfirm = false },
            onConfirm = {
                showDeleteConfirm = false
                onDeleteStudent(record.studentId)
                onBack()
            }
        )
    }
}

@Composable
private fun StudentSwitcherMenu(
    students: List<StudentRecord>,
    activeStudentId: Long,
    onPick: (Long) -> Unit
) {
    val menuScale = remember { Animatable(0.94f) }
    val menuAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            menuScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow * 2f))
        }
        launch {
            menuAlpha.animateTo(1f, tween(110))
        }
    }

    Column(
        modifier = Modifier
            .graphicsLayer {
                scaleX = menuScale.value
                scaleY = menuScale.value
                alpha = menuAlpha.value
            }
            .fillMaxWidth(0.92f)
            .heightIn(max = 360.dp)
            .clip(BraunTokens.Shape)
            .background(BraunTokens.Surface)
            .border(1.5.dp, BraunTokens.Vermilion, BraunTokens.Shape)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(BraunTokens.Canvas)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            BasicText(
                text = "JUMP TO STUDENT (${students.size})",
                style = BraunTokens.MonoLabel
            )
            BasicText(
                text = "PROGRESS",
                style = BraunTokens.MonoLabel
            )
        }
        BraunHairlineDivider()
        LazyColumn(modifier = Modifier.fillMaxWidth()) {
            items(students, key = { it.studentId }) { item ->
                val isCurrent = item.studentId == activeStudentId
                val badgeText = if (item.isAbsent) "ABS" else "${item.totalGradedCount}/$TOTAL_RUBRIC_SLOTS"
                val badgeColor = when {
                    item.isAbsent -> BraunTokens.Absent
                    item.isComplete -> BraunTokens.Phosphor
                    item.isInProgress -> BraunTokens.Amber
                    else -> BraunTokens.InkMuted
                }
                val badgeBg = when {
                    item.isAbsent -> BraunTokens.AbsentFill
                    item.isComplete -> BraunTokens.PhosphorFill
                    item.isInProgress -> BraunTokens.AmberFill
                    else -> BraunTokens.WellEmpty
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .background(if (isCurrent) BraunTokens.VermilionFill else BraunTokens.Surface)
                        .clickable(role = Role.Button) { onPick(item.studentId) }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BasicText(
                        text = item.formattedRoll,
                        style = BraunTokens.MonoValue.copy(
                            color = if (isCurrent) BraunTokens.Vermilion else BraunTokens.Ink
                        )
                    )
                    BasicText(
                        text = item.fullName,
                        style = BraunTokens.SansBody.copy(
                            color = if (item.isAbsent) BraunTokens.InkMuted else BraunTokens.Ink
                        ),
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    BraunStatusPill(
                        text = badgeText,
                        textColor = badgeColor,
                        backgroundColor = badgeBg,
                        borderColor = badgeColor.copy(alpha = 0.4f)
                    )
                }
                BraunHairlineDivider()
            }
        }
    }
}
