package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.RubricSlot
import com.example.ui.theme.BraunTokens
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun BraunBackIcon(
    modifier: Modifier = Modifier,
    tint: Color = BraunTokens.Ink,
    size: Dp = 18.dp,
    contentDescription: String? = null
) {
    Canvas(
        modifier = modifier
            .size(size)
            .let { mod ->
                if (contentDescription != null) mod.semantics { this.contentDescription = contentDescription } else mod
            }
    ) {
        val stroke = 2.dp.toPx()
        val w = this.size.width
        val h = this.size.height
        val midY = h / 2f
        drawLine(
            color = tint,
            start = Offset(w * 0.85f, midY),
            end = Offset(w * 0.2f, midY),
            strokeWidth = stroke,
            cap = StrokeCap.Square
        )
        val chevron = Path().apply {
            moveTo(w * 0.48f, h * 0.22f)
            lineTo(w * 0.18f, midY)
            lineTo(w * 0.48f, h * 0.78f)
        }
        drawPath(chevron, color = tint, style = Stroke(width = stroke, cap = StrokeCap.Square, join = StrokeJoin.Miter))
    }
}

@Composable
fun BraunPlusIcon(
    modifier: Modifier = Modifier,
    tint: Color = BraunTokens.Surface,
    size: Dp = 16.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = 2.dp.toPx()
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val pad = this.size.width * 0.16f
        drawLine(tint, Offset(pad, cy), Offset(this.size.width - pad, cy), strokeWidth = stroke, cap = StrokeCap.Square)
        drawLine(tint, Offset(cx, pad), Offset(cx, this.size.height - pad), strokeWidth = stroke, cap = StrokeCap.Square)
    }
}

@Composable
fun BraunCloneIcon(
    modifier: Modifier = Modifier,
    tint: Color = BraunTokens.Ink,
    size: Dp = 16.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = 1.6.dp.toPx()
        val w = this.size.width
        val h = this.size.height
        drawRect(
            color = tint,
            topLeft = Offset(w * 0.32f, h * 0.32f),
            size = Size(w * 0.54f, h * 0.54f),
            style = Stroke(width = stroke)
        )
        val backPath = Path().apply {
            moveTo(w * 0.68f, h * 0.32f)
            lineTo(w * 0.68f, h * 0.14f)
            lineTo(w * 0.14f, h * 0.14f)
            lineTo(w * 0.14f, h * 0.68f)
            lineTo(w * 0.32f, h * 0.68f)
        }
        drawPath(backPath, color = tint, style = Stroke(width = stroke, cap = StrokeCap.Square))
    }
}

@Composable
fun BraunEditIcon(
    modifier: Modifier = Modifier,
    tint: Color = BraunTokens.Ink,
    size: Dp = 16.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = 1.6.dp.toPx()
        val w = this.size.width
        val h = this.size.height
        val pencil = Path().apply {
            moveTo(w * 0.66f, h * 0.14f)
            lineTo(w * 0.86f, h * 0.34f)
            lineTo(w * 0.36f, h * 0.84f)
            lineTo(w * 0.14f, h * 0.86f)
            lineTo(w * 0.16f, h * 0.64f)
            close()
        }
        drawPath(
            pencil,
            color = tint,
            style = Stroke(width = stroke, cap = StrokeCap.Square, join = StrokeJoin.Miter)
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.54f, h * 0.26f),
            end = Offset(w * 0.74f, h * 0.46f),
            strokeWidth = stroke * 0.9f
        )
    }
}

@Composable
fun BraunTrashIcon(
    modifier: Modifier = Modifier,
    tint: Color = BraunTokens.InkMuted,
    size: Dp = 16.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = 1.6.dp.toPx()
        val w = this.size.width
        val h = this.size.height
        drawLine(tint, Offset(w * 0.16f, h * 0.26f), Offset(w * 0.84f, h * 0.26f), strokeWidth = stroke)
        drawLine(tint, Offset(w * 0.38f, h * 0.14f), Offset(w * 0.62f, h * 0.14f), strokeWidth = stroke)
        drawRect(
            color = tint,
            topLeft = Offset(w * 0.24f, h * 0.26f),
            size = Size(w * 0.52f, h * 0.60f),
            style = Stroke(width = stroke)
        )
        drawLine(tint, Offset(w * 0.42f, h * 0.42f), Offset(w * 0.42f, h * 0.72f), strokeWidth = stroke * 0.85f)
        drawLine(tint, Offset(w * 0.58f, h * 0.42f), Offset(w * 0.58f, h * 0.72f), strokeWidth = stroke * 0.85f)
    }
}

@Composable
fun BraunCloseIcon(
    modifier: Modifier = Modifier,
    tint: Color = BraunTokens.Ink,
    size: Dp = 16.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = 1.8.dp.toPx()
        val pad = this.size.width * 0.22f
        drawLine(tint, Offset(pad, pad), Offset(this.size.width - pad, this.size.height - pad), strokeWidth = stroke)
        drawLine(tint, Offset(this.size.width - pad, pad), Offset(pad, this.size.height - pad), strokeWidth = stroke)
    }
}

@Composable
fun BraunChevronDownIcon(
    modifier: Modifier = Modifier,
    tint: Color = BraunTokens.Ink,
    size: Dp = 14.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = 1.8.dp.toPx()
        val w = this.size.width
        val h = this.size.height
        val p = Path().apply {
            moveTo(w * 0.18f, h * 0.34f)
            lineTo(w * 0.50f, h * 0.68f)
            lineTo(w * 0.82f, h * 0.34f)
        }
        drawPath(p, color = tint, style = Stroke(width = stroke, cap = StrokeCap.Square, join = StrokeJoin.Miter))
    }
}

@Composable
fun BraunPdfIcon(
    modifier: Modifier = Modifier,
    tint: Color = BraunTokens.Surface,
    size: Dp = 15.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = 1.5.dp.toPx()
        val w = this.size.width
        val h = this.size.height
        val doc = Path().apply {
            moveTo(w * 0.2f, h * 0.1f)
            lineTo(w * 0.62f, h * 0.1f)
            lineTo(w * 0.84f, h * 0.32f)
            lineTo(w * 0.84f, h * 0.9f)
            lineTo(w * 0.2f, h * 0.9f)
            close()
        }
        drawPath(doc, color = tint, style = Stroke(width = stroke))
        drawLine(tint, Offset(w * 0.34f, h * 0.52f), Offset(w * 0.70f, h * 0.52f), strokeWidth = stroke * 0.9f)
        drawLine(tint, Offset(w * 0.34f, h * 0.70f), Offset(w * 0.62f, h * 0.70f), strokeWidth = stroke * 0.9f)
    }
}

@Composable
fun BraunAlertIcon(
    modifier: Modifier = Modifier,
    tint: Color = BraunTokens.Amber,
    size: Dp = 18.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = 1.7.dp.toPx()
        val w = this.size.width
        val h = this.size.height
        val tri = Path().apply {
            moveTo(w * 0.5f, h * 0.12f)
            lineTo(w * 0.9f, h * 0.86f)
            lineTo(w * 0.1f, h * 0.86f)
            close()
        }
        drawPath(tri, color = tint, style = Stroke(width = stroke, join = StrokeJoin.Miter))
        drawLine(tint, Offset(w * 0.5f, h * 0.38f), Offset(w * 0.5f, h * 0.62f), strokeWidth = stroke)
        drawCircle(tint, radius = stroke * 0.6f, center = Offset(w * 0.5f, h * 0.74f))
    }
}

@Composable
fun BraunLockIcon(
    modifier: Modifier = Modifier,
    tint: Color = BraunTokens.Absent,
    size: Dp = 16.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = 1.6.dp.toPx()
        val w = this.size.width
        val h = this.size.height
        drawRect(
            color = tint,
            topLeft = Offset(w * 0.2f, h * 0.46f),
            size = Size(w * 0.6f, h * 0.42f),
            style = Stroke(width = stroke)
        )
        val shackle = Path().apply {
            moveTo(w * 0.32f, h * 0.46f)
            lineTo(w * 0.32f, h * 0.28f)
            lineTo(w * 0.68f, h * 0.28f)
            lineTo(w * 0.68f, h * 0.46f)
        }
        drawPath(shackle, color = tint, style = Stroke(width = stroke))
    }
}

@Composable
fun BraunThemeModeIcon(
    isDark: Boolean,
    modifier: Modifier = Modifier,
    tint: Color = BraunTokens.Ink,
    size: Dp = 18.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = 1.6.dp.toPx()
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f

        if (isDark) {
            // Crisp Swiss Sun icon (tap to switch to Light mode)
            val r = w * 0.21f
            drawCircle(tint, radius = r, center = Offset(cx, cy), style = Stroke(width = stroke))
            val inner = w * 0.33f
            val outer = w * 0.45f
            for (i in 0 until 8) {
                val angle = (i * 45.0) * PI / 180.0
                val sx = cx + (cos(angle) * inner).toFloat()
                val sy = cy + (sin(angle) * inner).toFloat()
                val ex = cx + (cos(angle) * outer).toFloat()
                val ey = cy + (sin(angle) * outer).toFloat()
                drawLine(tint, Offset(sx, sy), Offset(ex, ey), strokeWidth = stroke, cap = StrokeCap.Square)
            }
        } else {
            // Crisp geometric Crescent Moon (tap to switch to Dark mode)
            val crescent = Path().apply {
                moveTo(w * 0.64f, h * 0.18f)
                cubicTo(w * 0.36f, h * 0.22f, w * 0.36f, h * 0.78f, w * 0.64f, h * 0.82f)
                cubicTo(w * 0.24f, h * 0.86f, w * 0.14f, h * 0.48f, w * 0.30f, h * 0.26f)
                cubicTo(w * 0.38f, h * 0.16f, w * 0.52f, h * 0.14f, w * 0.64f, h * 0.18f)
                close()
            }
            drawPath(crescent, color = tint, style = Stroke(width = stroke, join = StrokeJoin.Round))
        }
    }
}

@Composable
fun BraunSearchIcon(
    modifier: Modifier = Modifier,
    tint: Color = BraunTokens.Ink,
    size: Dp = 17.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = 1.7.dp.toPx()
        val w = this.size.width
        val h = this.size.height
        val radius = w * 0.28f
        val cx = w * 0.43f
        val cy = h * 0.43f
        drawCircle(tint, radius = radius, center = Offset(cx, cy), style = Stroke(width = stroke))
        drawLine(
            tint,
            start = Offset(cx + radius * 0.72f, cy + radius * 0.72f),
            end = Offset(w * 0.86f, h * 0.86f),
            strokeWidth = stroke,
            cap = StrokeCap.Square
        )
    }
}

@Composable
fun BraunCompactViewIcon(
    isCompact: Boolean,
    modifier: Modifier = Modifier,
    tint: Color = BraunTokens.Ink,
    size: Dp = 17.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = 1.6.dp.toPx()
        val w = this.size.width
        val h = this.size.height
        if (isCompact) {
            // Currently compact -> icon shows expanded card view
            drawRect(tint, Offset(w * 0.14f, h * 0.16f), Size(w * 0.72f, h * 0.28f), style = Stroke(width = stroke))
            drawRect(tint, Offset(w * 0.14f, h * 0.56f), Size(w * 0.72f, h * 0.28f), style = Stroke(width = stroke))
        } else {
            // Currently detailed -> icon shows dense compact list rows
            drawLine(tint, Offset(w * 0.14f, h * 0.22f), Offset(w * 0.86f, h * 0.22f), strokeWidth = stroke, cap = StrokeCap.Square)
            drawLine(tint, Offset(w * 0.14f, h * 0.50f), Offset(w * 0.86f, h * 0.50f), strokeWidth = stroke, cap = StrokeCap.Square)
            drawLine(tint, Offset(w * 0.14f, h * 0.78f), Offset(w * 0.86f, h * 0.78f), strokeWidth = stroke, cap = StrokeCap.Square)
        }
    }
}

/**
 * Distinct Swiss laboratory icon for each of the 6 DHSE rubric component types:
 * - Formula (F): Mathematical Sigma (Σ)
 * - Apparatus (A): Optical prism / tripod bench setup
 * - Performance (P): Precision dial gauge / lab stopwatch
 * - Calculation (C): Arithmetic grid (+ − × =)
 * - Viva (V): Acoustic microphone / voice waveform
 * - Record Book (Rec): Bound lab journal with spine
 */
@Composable
fun BraunRubricSlotIcon(
    slot: RubricSlot,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 14.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = (this.size.width * 0.125f).coerceAtLeast(1.2.dp.toPx())
        val w = this.size.width
        val h = this.size.height

        when (slot) {
            RubricSlot.EXP1_FORMULA, RubricSlot.EXP2_FORMULA -> {
                // Sigma (Σ) — Formula & Principle
                val sigma = Path().apply {
                    moveTo(w * 0.80f, h * 0.24f)
                    lineTo(w * 0.80f, h * 0.14f)
                    lineTo(w * 0.22f, h * 0.14f)
                    lineTo(w * 0.56f, h * 0.50f)
                    lineTo(w * 0.22f, h * 0.86f)
                    lineTo(w * 0.80f, h * 0.86f)
                    lineTo(w * 0.80f, h * 0.76f)
                }
                drawPath(sigma, color = tint, style = Stroke(width = stroke, cap = StrokeCap.Square, join = StrokeJoin.Miter))
            }

            RubricSlot.EXP1_APPARATUS, RubricSlot.EXP2_APPARATUS -> {
                // Optical Prism / Tripod Apparatus setup
                val prism = Path().apply {
                    moveTo(w * 0.50f, h * 0.14f)
                    lineTo(w * 0.84f, h * 0.78f)
                    lineTo(w * 0.16f, h * 0.78f)
                    close()
                }
                drawPath(prism, color = tint, style = Stroke(width = stroke, join = StrokeJoin.Miter))
                drawLine(tint, Offset(w * 0.08f, h * 0.52f), Offset(w * 0.34f, h * 0.44f), strokeWidth = stroke * 0.9f)
                drawLine(tint, Offset(w * 0.66f, h * 0.44f), Offset(w * 0.92f, h * 0.58f), strokeWidth = stroke * 0.9f)
            }

            RubricSlot.EXP1_PERFORMANCE, RubricSlot.EXP2_PERFORMANCE -> {
                // Precision Lab Gauge / Stopwatch
                drawCircle(
                    color = tint,
                    radius = w * 0.36f,
                    center = Offset(w * 0.50f, h * 0.56f),
                    style = Stroke(width = stroke)
                )
                drawLine(tint, Offset(w * 0.38f, h * 0.12f), Offset(w * 0.62f, h * 0.12f), strokeWidth = stroke)
                drawLine(tint, Offset(w * 0.50f, h * 0.56f), Offset(w * 0.68f, h * 0.38f), strokeWidth = stroke, cap = StrokeCap.Square)
                drawCircle(tint, radius = stroke * 0.65f, center = Offset(w * 0.50f, h * 0.56f))
            }

            RubricSlot.EXP1_CALCULATION, RubricSlot.EXP2_CALCULATION -> {
                // Calculator / SI Result Unit frame
                drawRect(
                    color = tint,
                    topLeft = Offset(w * 0.16f, h * 0.12f),
                    size = Size(w * 0.68f, h * 0.76f),
                    style = Stroke(width = stroke)
                )
                drawLine(tint, Offset(w * 0.28f, h * 0.32f), Offset(w * 0.72f, h * 0.32f), strokeWidth = stroke)
                // 4 keypad dots
                val r = stroke * 0.65f
                drawCircle(tint, radius = r, center = Offset(w * 0.36f, h * 0.54f))
                drawCircle(tint, radius = r, center = Offset(w * 0.64f, h * 0.54f))
                drawCircle(tint, radius = r, center = Offset(w * 0.36f, h * 0.72f))
                drawCircle(tint, radius = r, center = Offset(w * 0.64f, h * 0.72f))
            }

            RubricSlot.EXP1_VIVA, RubricSlot.EXP2_VIVA -> {
                // Viva Voce — Voice Waveform / Mic bars
                drawLine(tint, Offset(w * 0.16f, h * 0.38f), Offset(w * 0.16f, h * 0.62f), strokeWidth = stroke, cap = StrokeCap.Square)
                drawLine(tint, Offset(w * 0.38f, h * 0.22f), Offset(w * 0.38f, h * 0.78f), strokeWidth = stroke, cap = StrokeCap.Square)
                drawLine(tint, Offset(w * 0.62f, h * 0.14f), Offset(w * 0.62f, h * 0.86f), strokeWidth = stroke, cap = StrokeCap.Square)
                drawLine(tint, Offset(w * 0.84f, h * 0.34f), Offset(w * 0.84f, h * 0.66f), strokeWidth = stroke, cap = StrokeCap.Square)
            }

            RubricSlot.RECORD_BOOK -> {
                // Certified Lab Record Book with spine & ruled lines
                drawRect(
                    color = tint,
                    topLeft = Offset(w * 0.18f, h * 0.12f),
                    size = Size(w * 0.66f, h * 0.76f),
                    style = Stroke(width = stroke)
                )
                drawLine(tint, Offset(w * 0.34f, h * 0.12f), Offset(w * 0.34f, h * 0.88f), strokeWidth = stroke * 0.9f)
                drawLine(tint, Offset(w * 0.46f, h * 0.36f), Offset(w * 0.72f, h * 0.36f), strokeWidth = stroke * 0.85f)
                drawLine(tint, Offset(w * 0.46f, h * 0.56f), Offset(w * 0.72f, h * 0.56f), strokeWidth = stroke * 0.85f)
            }
        }
    }
}
