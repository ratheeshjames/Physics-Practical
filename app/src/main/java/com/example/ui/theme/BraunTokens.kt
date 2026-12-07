package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.RubricSlot
import kotlinx.coroutines.launch

@Immutable
data class BraunPalette(
    val isDark: Boolean,
    val canvas: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val wellEmpty: Color,
    val ink: Color,
    val inkMuted: Color,
    val border: Color,
    val vermilion: Color,
    val vermilionFill: Color,
    val phosphor: Color,
    val phosphorFill: Color,
    val amber: Color,
    val amberFill: Color,
    val absent: Color,
    val absentFill: Color,
    val cobalt: Color,
    val cobaltFill: Color,
    val cyan: Color,
    val cyanFill: Color,
    val violet: Color,
    val violetFill: Color,
    val magenta: Color,
    val magentaFill: Color,
    val keypadSurface: Color,
    val keypadBorder: Color,
    val keypadText: Color,
    val keypadMuted: Color,
    val keypadClearBg: Color,
    val keypadClearBorder: Color,
    val keypadClearText: Color,
    val pressOverlay: Color
)

@Immutable
data class MarkColorSpec(
    val background: Color,
    val border: Color,
    val content: Color,
    val bandLabel: String
)

val BraunLightPalette = BraunPalette(
    isDark = false,
    canvas = Color(0xFFF2F2EE),
    surface = Color(0xFFFFFFFF),
    surfaceElevated = Color(0xFFFAF9F6),
    wellEmpty = Color(0xFFE7E7E2),
    ink = Color(0xFF141414),
    inkMuted = Color(0xFF5C5C58),
    border = Color(0xFFCBCBC4),
    vermilion = Color(0xFFD9381E),
    vermilionFill = Color(0xFFFCEBE8),
    phosphor = Color(0xFF15803D),
    phosphorFill = Color(0xFFE8F5ED),
    amber = Color(0xFFB45309),
    amberFill = Color(0xFFFEF3C7),
    absent = Color(0xFFB91C1C),
    absentFill = Color(0xFFFEE2E2),
    cobalt = Color(0xFF1D4ED8),
    cobaltFill = Color(0xFFDBEAFE),
    cyan = Color(0xFF0E7490),
    cyanFill = Color(0xFFCFFAFE),
    violet = Color(0xFF6D28D9),
    violetFill = Color(0xFFEDE9FE),
    magenta = Color(0xFFBE185D),
    magentaFill = Color(0xFFFCE7F3),
    keypadSurface = Color(0xFF181816),
    keypadBorder = Color(0xFF3E3E39),
    keypadText = Color(0xFFF2F2EE),
    keypadMuted = Color(0xFFA8A8A0),
    keypadClearBg = Color(0xFF3E1915),
    keypadClearBorder = Color(0xFF8C2D23),
    keypadClearText = Color(0xFFFECACA),
    pressOverlay = Color(0x14141414)
)

/**
 * Braun Atelier / Regie matte-charcoal dark laboratory instrument palette (default).
 */
val BraunDarkPalette = BraunPalette(
    isDark = true,
    canvas = Color(0xFF111210),
    surface = Color(0xFF1A1B18),
    surfaceElevated = Color(0xFF222420),
    wellEmpty = Color(0xFF262823),
    ink = Color(0xFFF2F2EE),
    inkMuted = Color(0xFF9C9D94),
    border = Color(0xFF343630),
    vermilion = Color(0xFFFF5636),
    vermilionFill = Color(0xFF381A14),
    phosphor = Color(0xFF22C55E),
    phosphorFill = Color(0xFF122E1E),
    amber = Color(0xFFF59E0B),
    amberFill = Color(0xFF33250B),
    absent = Color(0xFFF87171),
    absentFill = Color(0xFF3A1618),
    cobalt = Color(0xFF60A5FA),
    cobaltFill = Color(0xFF162742),
    cyan = Color(0xFF22D3EE),
    cyanFill = Color(0xFF102D36),
    violet = Color(0xFFA78BFA),
    violetFill = Color(0xFF261C42),
    magenta = Color(0xFFF472B6),
    magentaFill = Color(0xFF3B182E),
    keypadSurface = Color(0xFF0E0F0D),
    keypadBorder = Color(0xFF454840),
    keypadText = Color(0xFFF7F7F2),
    keypadMuted = Color(0xFF9C9D94),
    keypadClearBg = Color(0xFF421717),
    keypadClearBorder = Color(0xFF991B1B),
    keypadClearText = Color(0xFFFECACA),
    pressOverlay = Color(0x1FF2F2EE)
)

val LocalBraunPalette = staticCompositionLocalOf { BraunDarkPalette }

/**
 * Braun / Swiss Laboratory Instrument design tokens.
 * Supports smooth Dark (default) and Light modes with zero Material 3 dependencies.
 */
object BraunTokens {
    val palette: BraunPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalBraunPalette.current

    // Dynamic Palette Shortcuts
    val Canvas: Color @Composable @ReadOnlyComposable get() = palette.canvas
    val Surface: Color @Composable @ReadOnlyComposable get() = palette.surface
    val SurfaceElevated: Color @Composable @ReadOnlyComposable get() = palette.surfaceElevated
    val WellEmpty: Color @Composable @ReadOnlyComposable get() = palette.wellEmpty
    val Ink: Color @Composable @ReadOnlyComposable get() = palette.ink
    val InkMuted: Color @Composable @ReadOnlyComposable get() = palette.inkMuted
    val Border: Color @Composable @ReadOnlyComposable get() = palette.border
    val Vermilion: Color @Composable @ReadOnlyComposable get() = palette.vermilion
    val VermilionFill: Color @Composable @ReadOnlyComposable get() = palette.vermilionFill
    val Phosphor: Color @Composable @ReadOnlyComposable get() = palette.phosphor
    val PhosphorFill: Color @Composable @ReadOnlyComposable get() = palette.phosphorFill
    val Amber: Color @Composable @ReadOnlyComposable get() = palette.amber
    val AmberFill: Color @Composable @ReadOnlyComposable get() = palette.amberFill
    val Absent: Color @Composable @ReadOnlyComposable get() = palette.absent
    val AbsentFill: Color @Composable @ReadOnlyComposable get() = palette.absentFill
    val Cobalt: Color @Composable @ReadOnlyComposable get() = palette.cobalt
    val CobaltFill: Color @Composable @ReadOnlyComposable get() = palette.cobaltFill
    val Cyan: Color @Composable @ReadOnlyComposable get() = palette.cyan
    val CyanFill: Color @Composable @ReadOnlyComposable get() = palette.cyanFill
    val Violet: Color @Composable @ReadOnlyComposable get() = palette.violet
    val VioletFill: Color @Composable @ReadOnlyComposable get() = palette.violetFill
    val Magenta: Color @Composable @ReadOnlyComposable get() = palette.magenta
    val MagentaFill: Color @Composable @ReadOnlyComposable get() = palette.magentaFill

    val KeypadSurface: Color @Composable @ReadOnlyComposable get() = palette.keypadSurface
    val KeypadBorder: Color @Composable @ReadOnlyComposable get() = palette.keypadBorder
    val KeypadText: Color @Composable @ReadOnlyComposable get() = palette.keypadText
    val KeypadMuted: Color @Composable @ReadOnlyComposable get() = palette.keypadMuted
    val KeypadClearBg: Color @Composable @ReadOnlyComposable get() = palette.keypadClearBg
    val KeypadClearBorder: Color @Composable @ReadOnlyComposable get() = palette.keypadClearBorder
    val KeypadClearText: Color @Composable @ReadOnlyComposable get() = palette.keypadClearText

    // Geometry
    val CornerRadius = 4.dp
    val Shape = RoundedCornerShape(4.dp)
    val HairlineWidth = 1.dp
    val ActiveTabBarHeight = 2.5.dp

    // Typography
    private const val TabularFigures = "tnum"

    val MonoDisplay: TextStyle
        @Composable
        @ReadOnlyComposable
        get() = TextStyle(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            lineHeight = 24.sp,
            color = palette.ink,
            fontFeatureSettings = TabularFigures
        )

    val MonoValue: TextStyle
        @Composable
        @ReadOnlyComposable
        get() = TextStyle(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            lineHeight = 20.sp,
            color = palette.ink,
            fontFeatureSettings = TabularFigures
        )

    val MonoLabel: TextStyle
        @Composable
        @ReadOnlyComposable
        get() = TextStyle(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            letterSpacing = 0.6.sp,
            color = palette.inkMuted,
            fontFeatureSettings = TabularFigures
        )

    val MonoMicro: TextStyle
        @Composable
        @ReadOnlyComposable
        get() = TextStyle(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Medium,
            fontSize = 10.sp,
            lineHeight = 13.sp,
            letterSpacing = 0.5.sp,
            color = palette.inkMuted,
            fontFeatureSettings = TabularFigures
        )

    val MonoButton: TextStyle
        @Composable
        @ReadOnlyComposable
        get() = TextStyle(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.8.sp,
            color = palette.surface,
            fontFeatureSettings = TabularFigures
        )

    val SansHeadline: TextStyle
        @Composable
        @ReadOnlyComposable
        get() = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            lineHeight = 23.sp,
            color = palette.ink
        )

    val SansTitle: TextStyle
        @Composable
        @ReadOnlyComposable
        get() = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            lineHeight = 20.sp,
            color = palette.ink
        )

    val SansBody: TextStyle
        @Composable
        @ReadOnlyComposable
        get() = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = 19.sp,
            color = palette.ink
        )

    val SansCaption: TextStyle
        @Composable
        @ReadOnlyComposable
        get() = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            color = palette.inkMuted
        )

    /**
     * Perceptually distinct color scale from minimum (0) to maximum (maxMarks)
     * for tactile keypad keys (dark popover surface).
     */
    fun keypadMarkColors(mark: Int, maxMarks: Int, isSelected: Boolean): MarkColorSpec {
        val ratio = if (maxMarks <= 0) 0f else mark.toFloat() / maxMarks.toFloat()
        return when {
            mark <= 0 -> MarkColorSpec(
                background = if (isSelected) Color(0xFFDC2626) else Color(0xFF4C1518),
                border = Color(0xFFEF4444),
                content = if (isSelected) Color(0xFFFFFFFF) else Color(0xFFFCA5A5),
                bandLabel = "MIN"
            )
            mark >= maxMarks -> MarkColorSpec(
                background = if (isSelected) Color(0xFF16A34A) else Color(0xFF123B22),
                border = Color(0xFF22C55E),
                content = if (isSelected) Color(0xFFFFFFFF) else Color(0xFF86EFAC),
                bandLabel = "MAX"
            )
            ratio < 0.34f -> MarkColorSpec(
                background = if (isSelected) Color(0xFFEA580C) else Color(0xFF472010),
                border = Color(0xFFF97316),
                content = if (isSelected) Color(0xFFFFFFFF) else Color(0xFFFDBA74),
                bandLabel = "LOW"
            )
            ratio < 0.58f -> MarkColorSpec(
                background = if (isSelected) Color(0xFFD97706) else Color(0xFF422D0D),
                border = Color(0xFFF59E0B),
                content = if (isSelected) Color(0xFF141414) else Color(0xFFFCD34D),
                bandLabel = "MID"
            )
            ratio < 0.78f -> MarkColorSpec(
                background = if (isSelected) Color(0xFF0284C7) else Color(0xFF0E2F44),
                border = Color(0xFF38BDF8),
                content = if (isSelected) Color(0xFFFFFFFF) else Color(0xFF7DD3FC),
                bandLabel = "GOOD"
            )
            else -> MarkColorSpec(
                background = if (isSelected) Color(0xFF0D9488) else Color(0xFF0F3834),
                border = Color(0xFF2DD4BF),
                content = if (isSelected) Color(0xFFFFFFFF) else Color(0xFF5EEAD4),
                bandLabel = "HIGH"
            )
        }
    }

    /**
     * Theme-aware score well & pill color coding from minimum (0) to maximum (maxMarks).
     */
    @Composable
    @ReadOnlyComposable
    fun scoreWellColors(mark: Int, maxMarks: Int): MarkColorSpec {
        val dark = palette.isDark
        val ratio = if (maxMarks <= 0) 0f else mark.toFloat() / maxMarks.toFloat()
        return when {
            mark <= 0 -> MarkColorSpec(
                background = if (dark) Color(0xFF3B1518) else Color(0xFFFEE2E2),
                border = if (dark) Color(0xFFF87171) else Color(0xFFDC2626),
                content = if (dark) Color(0xFFFCA5A5) else Color(0xFFB91C1C),
                bandLabel = "ZERO"
            )
            mark >= maxMarks -> MarkColorSpec(
                background = if (dark) Color(0xFF123320) else Color(0xFFE6F6EC),
                border = if (dark) Color(0xFF22C55E) else Color(0xFF15803D),
                content = if (dark) Color(0xFF4ADE80) else Color(0xFF15803D),
                bandLabel = "MAX"
            )
            ratio < 0.34f -> MarkColorSpec(
                background = if (dark) Color(0xFF3B1E10) else Color(0xFFFFEDD5),
                border = if (dark) Color(0xFFFB923C) else Color(0xFFEA580C),
                content = if (dark) Color(0xFFFDBA74) else Color(0xFFC2410C),
                bandLabel = "LOW"
            )
            ratio < 0.58f -> MarkColorSpec(
                background = if (dark) Color(0xFF36260B) else Color(0xFFFEF3C7),
                border = if (dark) Color(0xFFF59E0B) else Color(0xFFD97706),
                content = if (dark) Color(0xFFFCD34D) else Color(0xFFB45309),
                bandLabel = "MID"
            )
            ratio < 0.78f -> MarkColorSpec(
                background = if (dark) Color(0xFF11293E) else Color(0xFFE0F2FE),
                border = if (dark) Color(0xFF38BDF8) else Color(0xFF0284C7),
                content = if (dark) Color(0xFF7DD3FC) else Color(0xFF0369A1),
                bandLabel = "GOOD"
            )
            else -> MarkColorSpec(
                background = if (dark) Color(0xFF103330) else Color(0xFFCCFBF1),
                border = if (dark) Color(0xFF2DD4BF) else Color(0xFF0D9488),
                content = if (dark) Color(0xFF5EEAD4) else Color(0xFF0F766E),
                bandLabel = "HIGH"
            )
        }
    }

    /**
     * Distinct category accent color per rubric slot type (Formula, Apparatus, Performance, Calculation, Viva, Record)
     * for instant visual scanning across Dashboard LED blocks and Grader rows.
     */
    @Composable
    @ReadOnlyComposable
    fun slotCategoryAccent(slot: RubricSlot): Pair<Color, Color> {
        return when (slot) {
            RubricSlot.EXP1_FORMULA, RubricSlot.EXP2_FORMULA -> palette.cobalt to palette.cobaltFill
            RubricSlot.EXP1_APPARATUS, RubricSlot.EXP2_APPARATUS -> palette.cyan to palette.cyanFill
            RubricSlot.EXP1_PERFORMANCE, RubricSlot.EXP2_PERFORMANCE -> palette.amber to palette.amberFill
            RubricSlot.EXP1_CALCULATION, RubricSlot.EXP2_CALCULATION -> palette.violet to palette.violetFill
            RubricSlot.EXP1_VIVA, RubricSlot.EXP2_VIVA -> palette.magenta to palette.magentaFill
            RubricSlot.RECORD_BOOK -> palette.phosphor to palette.phosphorFill
        }
    }
}

private class BraunPressIndication(
    private val overlayColor: Color
) : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode {
        return BraunPressNode(interactionSource, overlayColor)
    }

    override fun equals(other: Any?): Boolean {
        return other is BraunPressIndication && other.overlayColor == overlayColor
    }

    override fun hashCode(): Int = overlayColor.hashCode()

    private class BraunPressNode(
        private val interactionSource: InteractionSource,
        private val overlayColor: Color
    ) : Modifier.Node(), DrawModifierNode {
        private var isPressed = false

        override fun onAttach() {
            coroutineScope.launch {
                interactionSource.interactions.collect { interaction ->
                    val next = when (interaction) {
                        is PressInteraction.Press -> true
                        is PressInteraction.Release, is PressInteraction.Cancel -> false
                        else -> isPressed
                    }
                    if (next != isPressed) {
                        isPressed = next
                        invalidateDraw()
                    }
                }
            }
        }

        override fun ContentDrawScope.draw() {
            drawContent()
            if (isPressed) {
                drawRect(color = overlayColor)
            }
        }
    }
}

@Composable
fun BraunInstrumentTheme(
    isDark: Boolean = true,
    content: @Composable () -> Unit
) {
    val target = if (isDark) BraunDarkPalette else BraunLightPalette
    val animSpec = tween<Color>(durationMillis = 220)

    val canvas by animateColorAsState(target.canvas, animSpec, label = "canvas")
    val surface by animateColorAsState(target.surface, animSpec, label = "surface")
    val surfaceElevated by animateColorAsState(target.surfaceElevated, animSpec, label = "surfaceElevated")
    val wellEmpty by animateColorAsState(target.wellEmpty, animSpec, label = "wellEmpty")
    val ink by animateColorAsState(target.ink, animSpec, label = "ink")
    val inkMuted by animateColorAsState(target.inkMuted, animSpec, label = "inkMuted")
    val border by animateColorAsState(target.border, animSpec, label = "border")
    val vermilion by animateColorAsState(target.vermilion, animSpec, label = "vermilion")
    val vermilionFill by animateColorAsState(target.vermilionFill, animSpec, label = "vermilionFill")
    val phosphor by animateColorAsState(target.phosphor, animSpec, label = "phosphor")
    val phosphorFill by animateColorAsState(target.phosphorFill, animSpec, label = "phosphorFill")
    val amber by animateColorAsState(target.amber, animSpec, label = "amber")
    val amberFill by animateColorAsState(target.amberFill, animSpec, label = "amberFill")
    val absent by animateColorAsState(target.absent, animSpec, label = "absent")
    val absentFill by animateColorAsState(target.absentFill, animSpec, label = "absentFill")

    val animatedPalette = target.copy(
        canvas = canvas,
        surface = surface,
        surfaceElevated = surfaceElevated,
        wellEmpty = wellEmpty,
        ink = ink,
        inkMuted = inkMuted,
        border = border,
        vermilion = vermilion,
        vermilionFill = vermilionFill,
        phosphor = phosphor,
        phosphorFill = phosphorFill,
        amber = amber,
        amberFill = amberFill,
        absent = absent,
        absentFill = absentFill
    )

    val indication = androidx.compose.runtime.remember(animatedPalette.pressOverlay) {
        BraunPressIndication(animatedPalette.pressOverlay)
    }
    CompositionLocalProvider(
        LocalBraunPalette provides animatedPalette,
        LocalIndication provides indication
    ) {
        content()
    }
}
