package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.BraunTokens

/**
 * Pinned bottom bench entry dock.
 * Submitting via keyboard Done or [ ADD ] appends the student immediately
 * and keeps focus locked on the text field for rapid consecutive roll-call entry.
 */
@Composable
fun PinnedBenchDock(
    nextRollNumber: Int,
    onAddStudent: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var nameInput by remember { mutableStateOf("") }
    var isFocused by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }

    val submit: () -> Unit = {
        val cleaned = nameInput.trim()
        if (cleaned.isNotEmpty()) {
            onAddStudent(cleaned)
            nameInput = ""
            focusRequester.requestFocus()
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(BraunTokens.Surface)
            .imePadding()
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        BraunHairlineDivider(color = BraunTokens.Border)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .defaultMinSize(minWidth = 36.dp, minHeight = 46.dp)
                    .clip(BraunTokens.Shape)
                    .background(BraunTokens.WellEmpty)
                    .border(BraunTokens.HairlineWidth, BraunTokens.Border, BraunTokens.Shape)
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                BasicText(
                    text = String.format(java.util.Locale.US, "%02d", nextRollNumber),
                    style = BraunTokens.MonoValue.copy(color = BraunTokens.InkMuted)
                )
            }

            val inputBorderColor by androidx.compose.animation.animateColorAsState(
                targetValue = if (isFocused) BraunTokens.Vermilion else BraunTokens.Border,
                animationSpec = androidx.compose.animation.core.tween(160),
                label = "dockFocusBorder"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 46.dp)
                    .clip(BraunTokens.Shape)
                    .background(BraunTokens.Canvas)
                    .border(
                        width = if (isFocused) 1.5.dp else BraunTokens.HairlineWidth,
                        color = inputBorderColor,
                        shape = BraunTokens.Shape
                    )
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (nameInput.isEmpty()) {
                    BasicText(
                        text = stringResource(R.string.add_student_placeholder),
                        style = BraunTokens.SansBody.copy(color = BraunTokens.InkMuted),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    singleLine = true,
                    textStyle = BraunTokens.SansBody,
                    cursorBrush = SolidColor(BraunTokens.Vermilion),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { submit() }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                        .onFocusChanged { isFocused = it.isFocused }
                        .testTag("quick_add_student_input")
                )
            }

            BraunButton(
                label = stringResource(R.string.add_button_label),
                onClick = submit,
                enabled = nameInput.trim().isNotEmpty(),
                style = BraunButtonStyle.PRIMARY,
                minHeight = 46.dp,
                modifier = Modifier.testTag("quick_add_student_button")
            )
        }
    }
}
