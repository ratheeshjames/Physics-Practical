package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.example.domain.RubricSlot
import com.example.ui.theme.BraunTokens
import kotlinx.coroutines.launch

/**
 * Braun tactile rubric selector row with category icon badge, 76.dp x 42.dp score-color-coded well,
 * and an animated Popup 2-row color-coded integer keypad (min 0 -> max) with haptic feedback.
 */
@Composable
fun BraunMarkSelector(
    slot: RubricSlot,
    currentMark: Int?,
    isLockedAbsent: Boolean,
    onMarkSelected: (Int?) -> Unit,
    modifier: Modifier = Modifier
) {
    var popupExpanded by remember(slot) { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current
    val (categoryAccent, categoryFill) = BraunTokens.slotCategoryAccent(slot)
    val scoreColors = if (!isLockedAbsent && currentMark != null) {
        BraunTokens.scoreWellColors(currentMark, slot.maxMarks)
    } else {
        null
    }

    val wellBg by animateColorAsState(
        targetValue = when {
            isLockedAbsent -> BraunTokens.AbsentFill
            scoreColors != null -> scoreColors.background
            else -> BraunTokens.WellEmpty
        },
        animationSpec = tween(200),
        label = "wellBg"
    )
    val wellBorder by animateColorAsState(
        targetValue = when {
            isLockedAbsent -> BraunTokens.Absent.copy(alpha = 0.5f)
            popupExpanded -> BraunTokens.Vermilion
            scoreColors != null -> scoreColors.border
            else -> BraunTokens.Border
        },
        animationSpec = tween(200),
        label = "wellBorder"
    )
    val wellTextColor by animateColorAsState(
        targetValue = when {
            isLockedAbsent -> BraunTokens.Absent
            scoreColors != null -> scoreColors.content
            else -> BraunTokens.InkMuted
        },
        animationSpec = tween(200),
        label = "wellFg"
    )
    val rowBorder by animateColorAsState(
        targetValue = when {
            popupExpanded -> BraunTokens.Vermilion
            scoreColors != null -> scoreColors.border.copy(alpha = 0.5f)
            else -> BraunTokens.Border
        },
        animationSpec = tween(200),
        label = "rowBorder"
    )

    val wellText = when {
        isLockedAbsent -> "ABS"
        currentMark != null -> "$currentMark / ${slot.maxMarks}"
        else -> "—"
    }

    Box(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 68.dp)
                .clip(BraunTokens.Shape)
                .background(BraunTokens.Surface)
                .border(
                    width = if (popupExpanded) 1.5.dp else BraunTokens.HairlineWidth,
                    color = rowBorder,
                    shape = BraunTokens.Shape
                )
                .clickable(
                    enabled = !isLockedAbsent,
                    role = Role.Button
                ) {
                    popupExpanded = true
                }
                .padding(horizontal = 12.dp, vertical = 11.dp)
                .testTag("rubric_row_${slot.name.lowercase()}"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Color-coded laboratory slot icon badge
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(BraunTokens.Shape)
                    .background(if (isLockedAbsent) BraunTokens.WellEmpty else categoryFill)
                    .border(
                        width = BraunTokens.HairlineWidth,
                        color = if (isLockedAbsent) BraunTokens.Border else categoryAccent.copy(alpha = 0.5f),
                        shape = BraunTokens.Shape
                    ),
                contentAlignment = Alignment.Center
            ) {
                BraunRubricSlotIcon(
                    slot = slot,
                    tint = if (isLockedAbsent) BraunTokens.InkMuted else categoryAccent,
                    size = 18.dp
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                BasicText(
                    text = slot.title,
                    style = BraunTokens.SansTitle.copy(
                        color = if (isLockedAbsent) BraunTokens.InkMuted else BraunTokens.Ink
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BasicText(
                        text = "MAX ${slot.maxMarks} PTS · ${slot.shortCode}",
                        style = BraunTokens.MonoMicro
                    )
                    if (scoreColors != null) {
                        BasicText(
                            text = "· ${scoreColors.bandLabel}",
                            style = BraunTokens.MonoMicro.copy(color = scoreColors.content)
                        )
                    }
                }
            }

            // 76.dp x 42.dp score-color-coded recessed readout well
            Box(
                modifier = Modifier
                    .size(width = 76.dp, height = 42.dp)
                    .clip(BraunTokens.Shape)
                    .background(wellBg)
                    .border(
                        width = if (popupExpanded || scoreColors != null) 1.5.dp else BraunTokens.HairlineWidth,
                        color = wellBorder,
                        shape = BraunTokens.Shape
                    )
                    .semantics {
                        contentDescription = "${slot.title}, score $wellText"
                    }
                    .testTag("score_well_${slot.name.lowercase()}"),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = wellText,
                    transitionSpec = {
                        (fadeIn(tween(150)) + scaleIn(initialScale = 0.85f, animationSpec = spring(stiffness = Spring.StiffnessMedium))) togetherWith
                            fadeOut(tween(100))
                    },
                    label = "wellValueAnim"
                ) { display ->
                    BasicText(
                        text = display,
                        style = BraunTokens.MonoValue.copy(color = wellTextColor),
                        maxLines = 1
                    )
                }
            }
        }

        if (popupExpanded && !isLockedAbsent) {
            Popup(
                alignment = Alignment.TopEnd,
                offset = IntOffset(x = 0, y = 136),
                onDismissRequest = { popupExpanded = false },
                properties = PopupProperties(focusable = true)
            ) {
                TactileIntegerKeypad(
                    slot = slot,
                    currentMark = currentMark,
                    onPick = { picked ->
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onMarkSelected(picked)
                        popupExpanded = false
                    },
                    onDismiss = { popupExpanded = false }
                )
            }
        }
    }
}

@Composable
fun TactileIntegerKeypad(
    slot: RubricSlot,
    currentMark: Int?,
    onPick: (Int?) -> Unit,
    onDismiss: () -> Unit,
    headerContext: String? = null,
    onOpenFullGrader: (() -> Unit)? = null
) {
    val values = (slot.maxMarks downTo 0).toList()
    val rows = values.chunked(4)

    val popScale = remember { Animatable(0.90f) }
    val popAlpha = remember { Animatable(0f) }

    LaunchedEffect(slot) {
        launch {
            popScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow * 2f
                )
            )
        }
        launch {
            popAlpha.animateTo(1f, animationSpec = tween(105))
        }
    }

    val (categoryAccent, _) = BraunTokens.slotCategoryAccent(slot)

    Column(
        modifier = Modifier
            .graphicsLayer {
                scaleX = popScale.value
                scaleY = popScale.value
                alpha = popAlpha.value
            }
            .clip(BraunTokens.Shape)
            .background(BraunTokens.KeypadSurface)
            .border(1.5.dp, BraunTokens.KeypadBorder, BraunTokens.Shape)
            .padding(12.dp)
            .testTag("tactile_keypad_${slot.name.lowercase()}"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (!headerContext.isNullOrBlank()) {
            Row(
                modifier = Modifier.width(208.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                BraunRubricSlotIcon(slot = slot, tint = categoryAccent, size = 13.dp)
                BasicText(
                    text = headerContext,
                    style = BraunTokens.MonoMicro.copy(color = BraunTokens.KeypadText),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Row(
            modifier = Modifier.width(208.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BasicText(
                text = "${slot.section.tabLabel} · ${slot.shortCode} (0–${slot.maxMarks})",
                style = BraunTokens.MonoMicro.copy(color = categoryAccent),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .clip(BraunTokens.Shape)
                    .clickable(role = Role.Button, onClick = onDismiss)
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                BasicText(
                    text = "ESC",
                    style = BraunTokens.MonoMicro.copy(color = BraunTokens.KeypadMuted)
                )
            }
        }

        // Visual color spectrum strip (MAX Green -> Teal -> Blue -> Amber -> Orange -> MIN Red)
        Row(
            modifier = Modifier
                .width(208.dp)
                .height(3.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            values.forEach { value ->
                val spec = BraunTokens.keypadMarkColors(value, slot.maxMarks, isSelected = false)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(3.dp)
                        .background(spec.border)
                )
            }
        }

        rows.forEach { rowValues ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                rowValues.forEach { value ->
                    val isSelected = currentMark == value
                    val colorSpec = BraunTokens.keypadMarkColors(
                        mark = value,
                        maxMarks = slot.maxMarks,
                        isSelected = isSelected
                    )
                    val interactionSource = remember { MutableInteractionSource() }
                    val isPressed by interactionSource.collectIsPressedAsState()
                    val keyScale by animateFloatAsState(
                        targetValue = if (isPressed) 0.90f else 1f,
                        animationSpec = spring(stiffness = Spring.StiffnessHigh),
                        label = "keyScale_$value"
                    )

                    Column(
                        modifier = Modifier
                            .scale(keyScale)
                            .size(46.dp)
                            .clip(BraunTokens.Shape)
                            .background(colorSpec.background)
                            .border(
                                width = if (isSelected) 2.dp else BraunTokens.HairlineWidth,
                                color = if (isSelected) BraunTokens.KeypadText else colorSpec.border,
                                shape = BraunTokens.Shape
                            )
                            .clickable(
                                role = Role.Button,
                                interactionSource = interactionSource,
                                indication = androidx.compose.foundation.LocalIndication.current
                            ) { onPick(value) }
                            .testTag("keypad_btn_${slot.name.lowercase()}_$value"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        BasicText(
                            text = value.toString(),
                            style = BraunTokens.MonoDisplay.copy(
                                fontSize = 18.sp,
                                lineHeight = 20.sp,
                                color = colorSpec.content
                            )
                        )
                        if (value == 0 || value == slot.maxMarks) {
                            BasicText(
                                text = if (value == 0) "MIN" else "MAX",
                                style = BraunTokens.MonoMicro.copy(
                                    fontSize = 8.sp,
                                    lineHeight = 9.sp,
                                    color = colorSpec.content.copy(alpha = 0.85f)
                                )
                            )
                        }
                    }
                }
            }
        }

        if (currentMark != null) {
            Box(
                modifier = Modifier
                    .width(208.dp)
                    .height(38.dp)
                    .clip(BraunTokens.Shape)
                    .background(BraunTokens.KeypadClearBg)
                    .border(BraunTokens.HairlineWidth, BraunTokens.KeypadClearBorder, BraunTokens.Shape)
                    .clickable(role = Role.Button) { onPick(null) }
                    .testTag("keypad_clear_${slot.name.lowercase()}"),
                contentAlignment = Alignment.Center
            ) {
                BasicText(
                    text = "CLEAR SCORE",
                    style = BraunTokens.MonoLabel.copy(color = BraunTokens.KeypadClearText)
                )
            }
        }

        if (onOpenFullGrader != null) {
            Box(
                modifier = Modifier
                    .width(208.dp)
                    .height(34.dp)
                    .clip(BraunTokens.Shape)
                    .background(BraunTokens.KeypadSurface)
                    .border(BraunTokens.HairlineWidth, BraunTokens.KeypadBorder, BraunTokens.Shape)
                    .clickable(role = Role.Button, onClick = onOpenFullGrader)
                    .testTag("keypad_open_full_grader"),
                contentAlignment = Alignment.Center
            ) {
                BasicText(
                    text = "OPEN FULL STUDENT VIEW ►",
                    style = BraunTokens.MonoMicro.copy(color = BraunTokens.KeypadMuted)
                )
            }
        }
    }
}
