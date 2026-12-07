package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.example.domain.RubricSection
import com.example.domain.RubricSlot
import com.example.domain.StudentRecord
import com.example.ui.theme.BraunTokens

/**
 * Decluttered 11-block segmented instrument track (zero outer nested boxes).
 * - Ungraded cells stay calm and recessive so graded marks & the pulsing Vermilion
 *   "next to evaluate" slot stand out immediately.
 * - Pulse alpha is read strictly in the draw phase via [pulseAlphaProvider] so idle
 *   and scrolling dashboard rows incur zero continuous recompositions.
 */
@Composable
fun SegmentedLedTrack(
    record: StudentRecord,
    onSectionTap: (RubricSection) -> Unit,
    onQuickMarkUpdate: (slot: RubricSlot, mark: Int?) -> Unit,
    modifier: Modifier = Modifier,
    pulseAlphaProvider: () -> Float = { 1f }
) {
    val nextSlot = record.nextSlotToEvaluate
    val haptic = LocalHapticFeedback.current
    var activeQuickSlot by remember(record.studentId) { mutableStateOf<RubricSlot?>(null) }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top
    ) {
        MinimalSlotGroup(
            section = RubricSection.EXP_1,
            label = "E1",
            slots = RubricSlot.exp1Slots,
            record = record,
            nextSlot = nextSlot,
            activeQuickSlot = activeQuickSlot,
            pulseAlphaProvider = pulseAlphaProvider,
            subtotalText = if (record.isAbsent) "ABS" else "${record.exp1Subtotal}/18",
            onHeaderTap = { onSectionTap(RubricSection.EXP_1) },
            onSlotTap = { slot -> if (!record.isAbsent) activeQuickSlot = slot },
            onPickMark = { slot, mark ->
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onQuickMarkUpdate(slot, mark)
                activeQuickSlot = null
            },
            onDismissPopup = { activeQuickSlot = null },
            onOpenFullGrader = { section ->
                activeQuickSlot = null
                onSectionTap(section)
            },
            modifier = Modifier.weight(5f)
        )
        MinimalSlotGroup(
            section = RubricSection.EXP_2,
            label = "E2",
            slots = RubricSlot.exp2Slots,
            record = record,
            nextSlot = nextSlot,
            activeQuickSlot = activeQuickSlot,
            pulseAlphaProvider = pulseAlphaProvider,
            subtotalText = if (record.isAbsent) "ABS" else "${record.exp2Subtotal}/18",
            onHeaderTap = { onSectionTap(RubricSection.EXP_2) },
            onSlotTap = { slot -> if (!record.isAbsent) activeQuickSlot = slot },
            onPickMark = { slot, mark ->
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onQuickMarkUpdate(slot, mark)
                activeQuickSlot = null
            },
            onDismissPopup = { activeQuickSlot = null },
            onOpenFullGrader = { section ->
                activeQuickSlot = null
                onSectionTap(section)
            },
            modifier = Modifier.weight(5f)
        )
        MinimalSlotGroup(
            section = RubricSection.RECORD,
            label = "REC",
            slots = RubricSlot.recordSlots,
            record = record,
            nextSlot = nextSlot,
            activeQuickSlot = activeQuickSlot,
            pulseAlphaProvider = pulseAlphaProvider,
            subtotalText = if (record.isAbsent) "ABS" else "${record.recordSubtotal}/4",
            onHeaderTap = { onSectionTap(RubricSection.RECORD) },
            onSlotTap = { slot -> if (!record.isAbsent) activeQuickSlot = slot },
            onPickMark = { slot, mark ->
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onQuickMarkUpdate(slot, mark)
                activeQuickSlot = null
            },
            onDismissPopup = { activeQuickSlot = null },
            onOpenFullGrader = { section ->
                activeQuickSlot = null
                onSectionTap(section)
            },
            modifier = Modifier.weight(1.75f)
        )
    }
}

@Composable
private fun MinimalSlotGroup(
    section: RubricSection,
    label: String,
    slots: List<RubricSlot>,
    record: StudentRecord,
    nextSlot: RubricSlot?,
    activeQuickSlot: RubricSlot?,
    pulseAlphaProvider: () -> Float,
    subtotalText: String,
    onHeaderTap: () -> Unit,
    onSlotTap: (RubricSlot) -> Unit,
    onPickMark: (RubricSlot, Int?) -> Unit,
    onDismissPopup: () -> Unit,
    onOpenFullGrader: (RubricSection) -> Unit,
    modifier: Modifier = Modifier
) {
    val isAbsent = record.isAbsent
    val allGraded = !isAbsent && slots.all { record.markFor(it) != null }
    val containsNext = !isAbsent && nextSlot?.section == section

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // Ultra-clean borderless section label strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(BraunTokens.Shape)
                .clickable(role = Role.Button, onClick = onHeaderTap)
                .padding(horizontal = 2.dp, vertical = 1.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BasicText(
                text = label,
                style = BraunTokens.MonoMicro.copy(
                    color = when {
                        allGraded -> BraunTokens.Phosphor
                        containsNext -> BraunTokens.Vermilion
                        else -> BraunTokens.InkMuted
                    }
                ),
                maxLines = 1
            )
            BasicText(
                text = subtotalText,
                style = BraunTokens.MonoMicro.copy(
                    color = when {
                        isAbsent -> BraunTokens.Absent
                        allGraded -> BraunTokens.Phosphor
                        else -> BraunTokens.InkMuted
                    }
                ),
                maxLines = 1
            )
        }

        // Individual clickable rubric icon cells
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            slots.forEach { slot ->
                val mark = record.markFor(slot)
                val isNext = !isAbsent && slot == nextSlot
                val isPopupOpen = !isAbsent && activeQuickSlot == slot

                Box(modifier = Modifier.weight(1f)) {
                    SlotIconLedCell(
                        slot = slot,
                        mark = mark,
                        isAbsent = isAbsent,
                        isNext = isNext,
                        isSelectedPopup = isPopupOpen,
                        pulseAlphaProvider = pulseAlphaProvider,
                        onClick = { onSlotTap(slot) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dashboard_slot_${record.studentId}_${slot.name.lowercase()}")
                    )

                    if (isPopupOpen) {
                        Popup(
                            alignment = Alignment.TopCenter,
                            offset = IntOffset(x = 0, y = 104),
                            onDismissRequest = onDismissPopup,
                            properties = PopupProperties(focusable = true)
                        ) {
                            TactileIntegerKeypad(
                                slot = slot,
                                currentMark = mark,
                                headerContext = "${record.formattedRoll} · ${record.fullName}",
                                onPick = { picked -> onPickMark(slot, picked) },
                                onDismiss = onDismissPopup,
                                onOpenFullGrader = { onOpenFullGrader(slot.section) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SlotIconLedCell(
    slot: RubricSlot,
    mark: Int?,
    isAbsent: Boolean,
    isNext: Boolean,
    isSelectedPopup: Boolean,
    pulseAlphaProvider: () -> Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scoreColors = mark?.let { BraunTokens.scoreWellColors(it, slot.maxMarks) }
    val vermilion = BraunTokens.Vermilion

    val cellBg = when {
        isAbsent -> BraunTokens.WellEmpty.copy(alpha = 0.4f)
        scoreColors != null -> scoreColors.background
        isSelectedPopup || isNext -> BraunTokens.VermilionFill
        else -> BraunTokens.WellEmpty
    }
    val staticBorderColor = when {
        isAbsent -> Color.Transparent
        isSelectedPopup -> vermilion
        isNext -> Color.Transparent // Drawn dynamically in drawWithContent for zero recompositions
        scoreColors != null -> scoreColors.border.copy(alpha = 0.65f)
        else -> Color.Transparent
    }
    val iconTint = when {
        isAbsent -> BraunTokens.InkMuted.copy(alpha = 0.35f)
        scoreColors != null -> scoreColors.content
        isSelectedPopup || isNext -> vermilion
        else -> BraunTokens.InkMuted.copy(alpha = 0.60f)
    }

    Column(
        modifier = modifier
            .height(38.dp)
            .clip(BraunTokens.Shape)
            .background(cellBg)
            .then(
                when {
                    !isAbsent && isNext && !isSelectedPopup -> Modifier.drawWithContent {
                        drawContent()
                        val strokePx = 1.5.dp.toPx()
                        val half = strokePx / 2f
                        val radius = BraunTokens.CornerRadius.toPx()
                        drawRoundRect(
                            color = vermilion.copy(alpha = pulseAlphaProvider()),
                            topLeft = Offset(half, half),
                            size = Size(size.width - strokePx, size.height - strokePx),
                            cornerRadius = CornerRadius(radius, radius),
                            style = Stroke(width = strokePx)
                        )
                    }
                    staticBorderColor != Color.Transparent -> Modifier.border(
                        width = if (isSelectedPopup) 1.5.dp else 0.75.dp,
                        color = staticBorderColor,
                        shape = BraunTokens.Shape
                    )
                    else -> Modifier
                }
            )
            .semantics {
                contentDescription = "Quick grade ${slot.auditLabel}, current ${mark?.toString() ?: "ungraded"}"
            }
            .clickable(enabled = !isAbsent, role = Role.Button, onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 1.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        BraunRubricSlotIcon(
            slot = slot,
            tint = iconTint,
            size = 13.dp
        )
        BasicText(
            text = when {
                isAbsent -> "×"
                mark != null -> mark.toString()
                else -> slot.shortCode.take(1)
            },
            style = BraunTokens.MonoMicro.copy(
                fontSize = 9.5.sp,
                lineHeight = 11.sp,
                color = when {
                    isAbsent -> BraunTokens.Absent.copy(alpha = 0.55f)
                    scoreColors != null -> scoreColors.content
                    isSelectedPopup || isNext -> vermilion
                    else -> BraunTokens.InkMuted.copy(alpha = 0.65f)
                }
            ),
            maxLines = 1
        )
    }
}

/**
 * Ultra-dense 11-segment LED strip for Compact Dashboard View (5 + 5 + 1 micro blocks).
 */
@Composable
fun CompactLedStrip(
    record: StudentRecord,
    modifier: Modifier = Modifier
) {
    val nextSlot = record.nextSlotToEvaluate

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CompactLedGroup(RubricSlot.exp1Slots, record, nextSlot, Modifier.weight(5f))
        Spacer(modifier = Modifier.width(6.dp))
        CompactLedGroup(RubricSlot.exp2Slots, record, nextSlot, Modifier.weight(5f))
        Spacer(modifier = Modifier.width(6.dp))
        CompactLedGroup(RubricSlot.recordSlots, record, nextSlot, Modifier.weight(1.3f))
    }
}

@Composable
private fun CompactLedGroup(
    slots: List<RubricSlot>,
    record: StudentRecord,
    nextSlot: RubricSlot?,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        slots.forEach { slot ->
            val mark = record.markFor(slot)
            val isNext = !record.isAbsent && slot == nextSlot
            val scoreColors = mark?.let { BraunTokens.scoreWellColors(it, slot.maxMarks) }
            val fill = when {
                record.isAbsent -> BraunTokens.Absent.copy(alpha = 0.25f)
                scoreColors != null -> scoreColors.border
                isNext -> BraunTokens.Vermilion
                else -> BraunTokens.WellEmpty
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(6.dp)
                    .clip(BraunTokens.Shape)
                    .background(fill)
            )
        }
    }
}
