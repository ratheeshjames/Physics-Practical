package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.BraunTokens

enum class BraunButtonStyle {
    PRIMARY,
    VERMILION,
    SECONDARY,
    DANGER,
    GHOST
}

@Composable
fun BraunButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: BraunButtonStyle = BraunButtonStyle.PRIMARY,
    enabled: Boolean = true,
    minHeight: Dp = 44.dp,
    leadingIcon: (@Composable () -> Unit)? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.97f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "btnScale"
    )

    val targetBg = when {
        !enabled -> BraunTokens.WellEmpty
        style == BraunButtonStyle.PRIMARY -> BraunTokens.Ink
        style == BraunButtonStyle.VERMILION -> BraunTokens.Vermilion
        style == BraunButtonStyle.SECONDARY -> BraunTokens.Surface
        style == BraunButtonStyle.DANGER -> BraunTokens.AbsentFill
        else -> Color.Transparent
    }
    val targetBorder = when {
        !enabled -> BraunTokens.Border
        style == BraunButtonStyle.PRIMARY -> BraunTokens.Ink
        style == BraunButtonStyle.VERMILION -> BraunTokens.Vermilion
        style == BraunButtonStyle.SECONDARY -> BraunTokens.Border
        style == BraunButtonStyle.DANGER -> BraunTokens.Absent
        else -> Color.Transparent
    }
    val targetContent = when {
        !enabled -> BraunTokens.InkMuted
        style == BraunButtonStyle.PRIMARY -> BraunTokens.Surface
        style == BraunButtonStyle.VERMILION -> Color.White
        style == BraunButtonStyle.SECONDARY -> BraunTokens.Ink
        style == BraunButtonStyle.DANGER -> BraunTokens.Absent
        else -> BraunTokens.Ink
    }

    val bgColor by animateColorAsState(targetBg, tween(160), label = "btnBg")
    val borderColor by animateColorAsState(targetBorder, tween(160), label = "btnBorder")
    val contentColor by animateColorAsState(targetContent, tween(160), label = "btnFg")

    Row(
        modifier = modifier
            .scale(scale)
            .defaultMinSize(minWidth = 48.dp, minHeight = minHeight)
            .clip(BraunTokens.Shape)
            .background(bgColor)
            .border(BraunTokens.HairlineWidth, borderColor, BraunTokens.Shape)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = interactionSource,
                indication = androidx.compose.foundation.LocalIndication.current,
                onClick = onClick
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leadingIcon != null) {
            leadingIcon()
            Spacer(modifier = Modifier.width(6.dp))
        }
        BasicText(
            text = label,
            style = BraunTokens.MonoButton.copy(color = contentColor),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun BraunIconButton(
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    borderColor: Color = BraunTokens.Border,
    backgroundColor: Color = BraunTokens.Surface,
    content: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "iconBtnScale"
    )

    Box(
        modifier = modifier
            .scale(scale)
            .size(48.dp)
            .clip(BraunTokens.Shape)
            .background(backgroundColor)
            .border(BraunTokens.HairlineWidth, borderColor, BraunTokens.Shape)
            .semantics { this.contentDescription = contentDescription }
            .clickable(
                role = Role.Button,
                interactionSource = interactionSource,
                indication = androidx.compose.foundation.LocalIndication.current,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
fun BraunThemeToggleButton(
    isDarkMode: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rotation by animateFloatAsState(
        targetValue = if (isDarkMode) 0f else 180f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "themeIconRotate"
    )

    BraunIconButton(
        onClick = onToggle,
        contentDescription = if (isDarkMode) "Switch to Light Mode" else "Switch to Dark Mode",
        backgroundColor = BraunTokens.SurfaceElevated,
        borderColor = BraunTokens.Border,
        modifier = modifier
    ) {
        BraunThemeModeIcon(
            isDark = isDarkMode,
            tint = if (isDarkMode) BraunTokens.Amber else BraunTokens.Cobalt,
            modifier = Modifier.rotate(rotation)
        )
    }
}

@Composable
fun BraunHairlineDivider(
    modifier: Modifier = Modifier,
    color: Color = BraunTokens.Border
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(BraunTokens.HairlineWidth)
            .background(color)
    )
}

@Composable
fun BraunStatusPill(
    text: String,
    textColor: Color,
    backgroundColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier
) {
    val animBg by animateColorAsState(backgroundColor, tween(180), label = "pillBg")
    val animBorder by animateColorAsState(borderColor, tween(180), label = "pillBorder")
    val animText by animateColorAsState(textColor, tween(180), label = "pillText")

    Box(
        modifier = modifier
            .clip(BraunTokens.Shape)
            .background(animBg)
            .border(BraunTokens.HairlineWidth, animBorder, BraunTokens.Shape)
            .padding(horizontal = 6.dp, vertical = 3.dp)
    ) {
        BasicText(
            text = text,
            style = BraunTokens.MonoMicro.copy(color = animText),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun BraunLabeledTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    textStyle: TextStyle = BraunTokens.SansBody,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    var isFocused by remember { mutableStateOf(false) }
    val borderColor by animateColorAsState(
        targetValue = if (isFocused) BraunTokens.Vermilion else BraunTokens.Border,
        animationSpec = tween(160),
        label = "fieldBorder"
    )

    Column(modifier = modifier.fillMaxWidth()) {
        BasicText(
            text = label.uppercase(),
            style = BraunTokens.MonoLabel
        )
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 46.dp)
                .clip(BraunTokens.Shape)
                .background(BraunTokens.SurfaceElevated)
                .border(
                    width = if (isFocused) 1.5.dp else BraunTokens.HairlineWidth,
                    color = borderColor,
                    shape = BraunTokens.Shape
                )
                .padding(horizontal = 12.dp, vertical = 11.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            if (value.isEmpty()) {
                BasicText(
                    text = placeholder,
                    style = textStyle.copy(color = BraunTokens.InkMuted.copy(alpha = 0.7f)),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = singleLine,
                textStyle = textStyle,
                cursorBrush = SolidColor(BraunTokens.Vermilion),
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions,
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { isFocused = it.isFocused }
            )
        }
    }
}

@Composable
fun BraunAbsentToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val bg by animateColorAsState(
        targetValue = if (checked) BraunTokens.AbsentFill else BraunTokens.Surface,
        animationSpec = tween(180),
        label = "absentBg"
    )
    val border by animateColorAsState(
        targetValue = if (checked) BraunTokens.Absent else BraunTokens.Border,
        animationSpec = tween(180),
        label = "absentBorder"
    )
    val fg by animateColorAsState(
        targetValue = if (checked) BraunTokens.Absent else BraunTokens.Ink,
        animationSpec = tween(180),
        label = "absentFg"
    )
    val trackBg by animateColorAsState(
        targetValue = if (checked) BraunTokens.Absent else BraunTokens.WellEmpty,
        animationSpec = tween(180),
        label = "absentTrack"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 12.dp else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "absentThumb"
    )

    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(BraunTokens.Shape)
            .background(bg)
            .border(BraunTokens.HairlineWidth, border, BraunTokens.Shape)
            .clickable(role = Role.Switch) { onCheckedChange(!checked) }
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(width = 28.dp, height = 16.dp)
                .clip(BraunTokens.Shape)
                .background(trackBg)
                .border(BraunTokens.HairlineWidth, border, BraunTokens.Shape)
                .padding(2.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .size(10.dp)
                    .clip(BraunTokens.Shape)
                    .background(if (checked) Color.White else BraunTokens.InkMuted)
            )
        }
        BasicText(
            text = "ABSENT",
            style = BraunTokens.MonoLabel.copy(color = fg)
        )
    }
}
