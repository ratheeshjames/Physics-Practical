package com.example.pdf

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.domain.BatchTelemetry
import com.example.domain.DHSE_MAX_TOTAL
import com.example.domain.DHSE_PASS_THRESHOLD
import com.example.domain.DateFormatters
import com.example.domain.NumberToWords
import com.example.domain.PdfTemplateType
import com.example.domain.StudentRecord
import com.example.domain.TOTAL_RUBRIC_SLOTS
import com.example.data.local.ExamEntity
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import kotlin.math.max
import kotlin.math.min

data class ExportedPdfResult(
    val file: File,
    val uri: Uri,
    val template: PdfTemplateType,
    val studentCount: Int
)

/**
 * Single-page A4 vector PDF renderer for Kerala State DHSE Plus Two Physics Practical (40 Marks).
 * Uses android.graphics.pdf.PdfDocument with dynamic row/font auto-scaling so any batch fits cleanly
 * on strictly one A4 sheet without overflow.
 */
object A4VectorPdfEngine {

    private const val A4_SHORT_PT = 595
    private const val A4_LONG_PT = 842
    private const val MARGIN_X = 28f
    private const val MARGIN_TOP = 26f
    private const val MARGIN_BOTTOM = 24f
    private const val HEADER_HEIGHT = 64f
    private const val FOOTER_HEIGHT = 66f

    private const val SUBJECT_TITLE = "Higher Secondary Physics Practical Examination"

    private data class ColumnSpec(
        val title: String,
        val weight: Float,
        val align: Paint.Align = Paint.Align.CENTER,
        val isMono: Boolean = true
    )

    private data class RankedEntry(
        val rankDisplay: String,
        val record: StudentRecord
    )

    fun generateSinglePagePdf(
        context: Context,
        exam: ExamEntity,
        students: List<StudentRecord>,
        template: PdfTemplateType
    ): ExportedPdfResult {
        val pageWidth = if (template.isLandscape) A4_LONG_PT else A4_SHORT_PT
        val pageHeight = if (template.isLandscape) A4_SHORT_PT else A4_LONG_PT
        val telemetry = BatchTelemetry.compute(students)

        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page = document.startPage(pageInfo)

        try {
            renderTemplateToCanvas(
                canvas = page.canvas,
                pageWidth = pageWidth,
                pageHeight = pageHeight,
                exam = exam,
                students = students,
                template = template,
                telemetry = telemetry
            )
        } finally {
            document.finishPage(page)
        }

        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val sanitizedExam = exam.examName
            .replace(Regex("[^A-Za-z0-9]+"), "_")
            .trim('_')
            .take(28)
            .ifEmpty { "Physics_Practical" }
        val fileName = "DHSE_${sanitizedExam}_${template.code}_${System.currentTimeMillis() % 100000}.pdf"
        val outFile = File(exportDir, fileName)

        FileOutputStream(outFile).use { fos ->
            document.writeTo(fos)
        }
        document.close()

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            outFile
        )
        return ExportedPdfResult(
            file = outFile,
            uri = uri,
            template = template,
            studentCount = students.size
        )
    }

    internal fun renderTemplateToCanvas(
        canvas: Canvas,
        pageWidth: Int,
        pageHeight: Int,
        exam: ExamEntity,
        students: List<StudentRecord>,
        template: PdfTemplateType,
        telemetry: BatchTelemetry = BatchTelemetry.compute(students)
    ) {
        canvas.drawColor(Color.WHITE)

        val contentWidth = pageWidth - (MARGIN_X * 2f)
        val headerBottom = drawHeader(canvas, exam, template, MARGIN_X, MARGIN_TOP, contentWidth)

        val footerTop = pageHeight - MARGIN_BOTTOM - FOOTER_HEIGHT
        val tableTop = headerBottom + 8f
        val tableBottomLimit = footerTop - 8f

        when (template) {
            PdfTemplateType.FULL_RUBRIC -> drawFullRubricTable(
                canvas = canvas,
                students = students,
                left = MARGIN_X,
                top = tableTop,
                width = contentWidth,
                availableHeight = tableBottomLimit - tableTop
            )
            PdfTemplateType.SUMMARY_SUBTOTALS -> drawSummarySubtotalsTable(
                canvas = canvas,
                students = students,
                left = MARGIN_X,
                top = tableTop,
                width = contentWidth,
                availableHeight = tableBottomLimit - tableTop
            )
            PdfTemplateType.STUDENTS_AND_MARKS_ONLY -> drawStudentsAndMarksTable(
                canvas = canvas,
                students = students,
                left = MARGIN_X,
                top = tableTop,
                width = contentWidth,
                availableHeight = tableBottomLimit - tableTop
            )
            PdfTemplateType.RANKED_MERIT_LIST -> drawRankedMeritTable(
                canvas = canvas,
                students = students,
                left = MARGIN_X,
                top = tableTop,
                width = contentWidth,
                availableHeight = tableBottomLimit - tableTop
            )
            PdfTemplateType.PENDING_AUDIT_CHECKLIST -> drawPendingAuditTable(
                canvas = canvas,
                students = students,
                left = MARGIN_X,
                top = tableTop,
                width = contentWidth,
                availableHeight = tableBottomLimit - tableTop
            )
        }

        drawFooter(canvas, telemetry, MARGIN_X, footerTop, contentWidth, FOOTER_HEIGHT)
    }

    fun createViewPdfIntent(uri: Uri): Intent {
        return Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY)
        }
    }

    fun createSharePdfIntent(uri: Uri, examName: String, templateTitle: String): Intent {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "$examName — $templateTitle")
            clipData = ClipData.newRawUri(templateTitle, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return Intent.createChooser(sendIntent, "Share Practical Mark Sheet")
    }

    private fun drawHeader(
        canvas: Canvas,
        exam: ExamEntity,
        template: PdfTemplateType,
        left: Float,
        top: Float,
        width: Float
    ): Float {
        val inkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#141414")
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 12.5f
        }
        val subTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#141414")
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 10.5f
        }
        val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#444440")
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
            textSize = 8.2f
        }
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#141414")
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textSize = 8.5f
            textAlign = Paint.Align.RIGHT
        }
        val rulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#141414")
            strokeWidth = 1.2f
        }
        val hairlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CBCBC4")
            strokeWidth = 0.7f
        }

        // Top instrument rule
        canvas.drawLine(left, top, left + width, top, rulePaint)

        val institutionText = exam.institutionName.ifBlank { "Kerala State DHSE Examination Centre" }.uppercase(Locale.US)
        canvas.drawText(ellipsize(institutionText, inkPaint, width * 0.72f), left, top + 16f, inkPaint)
        canvas.drawText("MAX MARKS: $DHSE_MAX_TOTAL", left + width, top + 15f, badgePaint)

        canvas.drawText(ellipsize(SUBJECT_TITLE, subTitlePaint, width * 0.70f), left, top + 31f, subTitlePaint)
        canvas.drawText(
            "DATE: ${DateFormatters.formatExamDate(exam.examDate)}",
            left + width,
            top + 30f,
            Paint(metaPaint).apply { textAlign = Paint.Align.RIGHT }
        )

        canvas.drawText(
            ellipsize("BATCH: ${exam.examName}", metaPaint, width * 0.62f),
            left,
            top + 46f,
            metaPaint
        )
        canvas.drawText(
            template.title.uppercase(Locale.US),
            left + width,
            top + 46f,
            Paint(metaPaint).apply {
                textAlign = Paint.Align.RIGHT
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                color = Color.parseColor("#D9381E")
            }
        )

        val bottomY = top + HEADER_HEIGHT - 8f
        canvas.drawLine(left, bottomY, left + width, bottomY, hairlinePaint)
        return bottomY
    }

    private fun drawFullRubricTable(
        canvas: Canvas,
        students: List<StudentRecord>,
        left: Float,
        top: Float,
        width: Float,
        availableHeight: Float
    ) {
        // Columns: Sl.No | Student Name | E1(F,A,P,C,V,Sub) | E2(F,A,P,C,V,Sub) | Rec(4) | Total(40)
        val columns = listOf(
            ColumnSpec("Sl", 0.55f, Paint.Align.CENTER, true),
            ColumnSpec("Student Name", 3.15f, Paint.Align.LEFT, false),
            ColumnSpec("F(5)", 0.62f),
            ColumnSpec("A(2)", 0.62f),
            ColumnSpec("P(6)", 0.62f),
            ColumnSpec("C(4)", 0.62f),
            ColumnSpec("V(1)", 0.62f),
            ColumnSpec("Sub", 0.78f),
            ColumnSpec("F(5)", 0.62f),
            ColumnSpec("A(2)", 0.62f),
            ColumnSpec("P(6)", 0.62f),
            ColumnSpec("C(4)", 0.62f),
            ColumnSpec("V(1)", 0.62f),
            ColumnSpec("Sub", 0.78f),
            ColumnSpec("Rec(4)", 0.80f),
            ColumnSpec("Tot(40)", 0.92f)
        )

        val groupHeaderH = 16f
        val subHeaderH = 16f
        val totalHeaderH = groupHeaderH + subHeaderH
        val bodyAvailable = max(24f, availableHeight - totalHeaderH)
        val rowCount = max(1, students.size)
        val rowHeight = min(24f, bodyAvailable / rowCount)
        val bodyFontSize = computeAutoFontSize(rowHeight)

        val colWidths = resolveColumnWidths(columns, width)
        val colLefts = resolveColumnLefts(left, colWidths)

        val headerBg = Paint().apply { color = Color.parseColor("#ECECE6") }
        val groupBg = Paint().apply { color = Color.parseColor("#E2E2DA") }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#888882")
            strokeWidth = 0.6f
            style = Paint.Style.STROKE
        }
        val strongBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#141414")
            strokeWidth = 0.9f
            style = Paint.Style.STROKE
        }
        val headerTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#141414")
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textSize = 7.6f
            textAlign = Paint.Align.CENTER
        }

        // Draw 2-tier grouped header
        canvas.drawRect(left, top, left + width, top + groupHeaderH, groupBg)
        canvas.drawRect(left, top + groupHeaderH, left + width, top + totalHeaderH, headerBg)

        // Merged vertical header cells: Sl.No (0), Student Name (1), Rec (14), Total (15)
        listOf(0 to "Sl.No", 1 to "Student Name", 14 to "Rec(4)", 15 to "Total(40)").forEach { (idx, label) ->
            val cx = colLefts[idx]
            val cw = colWidths[idx]
            canvas.drawRect(cx, top, cx + cw, top + totalHeaderH, borderPaint)
            drawCenteredText(canvas, label, cx, top, cw, totalHeaderH, headerTextPaint, Paint.Align.CENTER)
        }

        // Exp 1 group span (columns 2..7)
        val exp1Left = colLefts[2]
        val exp1Width = (2..7).sumOf { colWidths[it].toDouble() }.toFloat()
        canvas.drawRect(exp1Left, top, exp1Left + exp1Width, top + groupHeaderH, borderPaint)
        drawCenteredText(canvas, "EXPERIMENT 1 (18)", exp1Left, top, exp1Width, groupHeaderH, headerTextPaint, Paint.Align.CENTER)

        // Exp 2 group span (columns 8..13)
        val exp2Left = colLefts[8]
        val exp2Width = (8..13).sumOf { colWidths[it].toDouble() }.toFloat()
        canvas.drawRect(exp2Left, top, exp2Left + exp2Width, top + groupHeaderH, borderPaint)
        drawCenteredText(canvas, "EXPERIMENT 2 (18)", exp2Left, top, exp2Width, groupHeaderH, headerTextPaint, Paint.Align.CENTER)

        // Sub-header columns 2..13
        for (i in 2..13) {
            val cx = colLefts[i]
            val cw = colWidths[i]
            canvas.drawRect(cx, top + groupHeaderH, cx + cw, top + totalHeaderH, borderPaint)
            drawCenteredText(canvas, columns[i].title, cx, top + groupHeaderH, cw, subHeaderH, headerTextPaint, Paint.Align.CENTER)
        }

        val rows: List<List<String>> = if (students.isEmpty()) {
            listOf(listOf("—", "No students recorded in this batch") + List(14) { "—" })
        } else {
            students.map { s ->
                if (s.isAbsent) {
                    listOf(
                        s.formattedRoll, s.fullName,
                        "ABS", "ABS", "ABS", "ABS", "ABS", "ABS",
                        "ABS", "ABS", "ABS", "ABS", "ABS", "ABS",
                        "ABS", "ABS"
                    )
                } else {
                    val e = s.evaluation
                    listOf(
                        s.formattedRoll,
                        s.fullName,
                        formatCell(e.exp1Formula),
                        formatCell(e.exp1Apparatus),
                        formatCell(e.exp1Performance),
                        formatCell(e.exp1Calculation),
                        formatCell(e.exp1Viva),
                        s.exp1Subtotal.toString(),
                        formatCell(e.exp2Formula),
                        formatCell(e.exp2Apparatus),
                        formatCell(e.exp2Performance),
                        formatCell(e.exp2Calculation),
                        formatCell(e.exp2Viva),
                        s.exp2Subtotal.toString(),
                        formatCell(e.recordBook),
                        s.grandTotal.toString()
                    )
                }
            }
        }

        drawTableBodyRows(
            canvas = canvas,
            columns = columns,
            colLefts = colLefts,
            colWidths = colWidths,
            rows = rows,
            absentFlags = students.map { it.isAbsent },
            boldColumnIndices = setOf(7, 13, 15),
            top = top + totalHeaderH,
            rowHeight = rowHeight,
            fontSize = bodyFontSize
        )

        val totalTableHeight = totalHeaderH + (rows.size * rowHeight)
        canvas.drawRect(left, top, left + width, top + totalTableHeight, strongBorder)
    }

    private fun drawSummarySubtotalsTable(
        canvas: Canvas,
        students: List<StudentRecord>,
        left: Float,
        top: Float,
        width: Float,
        availableHeight: Float
    ) {
        val columns = listOf(
            ColumnSpec("Sl.No", 0.70f, Paint.Align.CENTER, true),
            ColumnSpec("Student Name", 3.30f, Paint.Align.LEFT, false),
            ColumnSpec("Exp 1 (18)", 1.15f, Paint.Align.CENTER, true),
            ColumnSpec("Exp 2 (18)", 1.15f, Paint.Align.CENTER, true),
            ColumnSpec("Record (4)", 1.15f, Paint.Align.CENTER, true),
            ColumnSpec("Total (40)", 1.15f, Paint.Align.CENTER, true),
            ColumnSpec("Result", 1.10f, Paint.Align.CENTER, true)
        )
        val rows = if (students.isEmpty()) {
            listOf(listOf("—", "No students recorded in this batch", "—", "—", "—", "—", "—"))
        } else {
            students.map { s ->
                if (s.isAbsent) {
                    listOf(s.formattedRoll, s.fullName, "ABS", "ABS", "ABS", "ABS", "ABS")
                } else {
                    val result = if (s.grandTotal >= DHSE_PASS_THRESHOLD) "PASS" else "FAIL"
                    listOf(
                        s.formattedRoll,
                        s.fullName,
                        s.exp1Subtotal.toString(),
                        s.exp2Subtotal.toString(),
                        s.recordSubtotal.toString(),
                        s.grandTotal.toString(),
                        result
                    )
                }
            }
        }
        drawStandardTable(
            canvas = canvas,
            columns = columns,
            rows = rows,
            absentFlags = students.map { it.isAbsent },
            boldColumnIndices = setOf(5, 6),
            left = left,
            top = top,
            width = width,
            availableHeight = availableHeight
        )
    }

    private fun drawStudentsAndMarksTable(
        canvas: Canvas,
        students: List<StudentRecord>,
        left: Float,
        top: Float,
        width: Float,
        availableHeight: Float
    ) {
        val columns = listOf(
            ColumnSpec("Sl.No", 0.75f, Paint.Align.CENTER, true),
            ColumnSpec("Student Name", 3.80f, Paint.Align.LEFT, false),
            ColumnSpec("Marks Awarded (40)", 1.65f, Paint.Align.CENTER, true),
            ColumnSpec("Marks in Words", 2.80f, Paint.Align.LEFT, false)
        )
        val rows = if (students.isEmpty()) {
            listOf(listOf("—", "No students recorded in this batch", "—", "—"))
        } else {
            students.map { s ->
                if (s.isAbsent) {
                    listOf(s.formattedRoll, s.fullName, "ABS", NumberToWords.convert(null, isAbsent = true))
                } else {
                    listOf(
                        s.formattedRoll,
                        s.fullName,
                        "${s.grandTotal} / $DHSE_MAX_TOTAL",
                        NumberToWords.convert(s.grandTotal, isAbsent = false)
                    )
                }
            }
        }
        drawStandardTable(
            canvas = canvas,
            columns = columns,
            rows = rows,
            absentFlags = students.map { it.isAbsent },
            boldColumnIndices = setOf(2),
            left = left,
            top = top,
            width = width,
            availableHeight = availableHeight
        )
    }

    private fun drawRankedMeritTable(
        canvas: Canvas,
        students: List<StudentRecord>,
        left: Float,
        top: Float,
        width: Float,
        availableHeight: Float
    ) {
        val columns = listOf(
            ColumnSpec("Rank", 0.70f, Paint.Align.CENTER, true),
            ColumnSpec("Sl.No", 0.70f, Paint.Align.CENTER, true),
            ColumnSpec("Student Name", 3.10f, Paint.Align.LEFT, false),
            ColumnSpec("Exp 1", 0.85f, Paint.Align.CENTER, true),
            ColumnSpec("Exp 2", 0.85f, Paint.Align.CENTER, true),
            ColumnSpec("Rec", 0.75f, Paint.Align.CENTER, true),
            ColumnSpec("Total (40)", 1.05f, Paint.Align.CENTER, true),
            ColumnSpec("%", 0.95f, Paint.Align.CENTER, true)
        )

        val ranked = computeCompetitionRanking(students)
        val rows = if (ranked.isEmpty()) {
            listOf(listOf("—", "—", "No students recorded in this batch", "—", "—", "—", "—", "—"))
        } else {
            ranked.map { entry ->
                val s = entry.record
                if (s.isAbsent) {
                    listOf(entry.rankDisplay, s.formattedRoll, s.fullName, "ABS", "ABS", "ABS", "ABS", "—")
                } else {
                    val pct = String.format(Locale.US, "%.1f%%", (s.grandTotal * 100.0) / DHSE_MAX_TOTAL)
                    listOf(
                        entry.rankDisplay,
                        s.formattedRoll,
                        s.fullName,
                        s.exp1Subtotal.toString(),
                        s.exp2Subtotal.toString(),
                        s.recordSubtotal.toString(),
                        s.grandTotal.toString(),
                        pct
                    )
                }
            }
        }
        drawStandardTable(
            canvas = canvas,
            columns = columns,
            rows = rows,
            absentFlags = ranked.map { it.record.isAbsent },
            boldColumnIndices = setOf(0, 6),
            left = left,
            top = top,
            width = width,
            availableHeight = availableHeight
        )
    }

    private fun drawPendingAuditTable(
        canvas: Canvas,
        students: List<StudentRecord>,
        left: Float,
        top: Float,
        width: Float,
        availableHeight: Float
    ) {
        val columns = listOf(
            ColumnSpec("Sl.No", 0.65f, Paint.Align.CENTER, true),
            ColumnSpec("Student Name", 2.55f, Paint.Align.LEFT, false),
            ColumnSpec("Graded", 1.05f, Paint.Align.CENTER, true),
            ColumnSpec("Missing Components", 4.75f, Paint.Align.LEFT, false)
        )
        val rows = if (students.isEmpty()) {
            listOf(listOf("—", "No students recorded in this batch", "—", "—"))
        } else {
            students.map { s ->
                val gradedCell = if (s.isAbsent) "ABS" else "${s.totalGradedCount}/$TOTAL_RUBRIC_SLOTS"
                val missingCell = when {
                    s.isAbsent -> "Marked Absent (Locked)"
                    s.isComplete -> "Complete (All 11 components graded)"
                    else -> s.missingAuditLabels().joinToString(", ")
                }
                listOf(s.formattedRoll, s.fullName, gradedCell, missingCell)
            }
        }
        drawStandardTable(
            canvas = canvas,
            columns = columns,
            rows = rows,
            absentFlags = students.map { it.isAbsent },
            boldColumnIndices = setOf(2),
            left = left,
            top = top,
            width = width,
            availableHeight = availableHeight
        )
    }

    private fun drawStandardTable(
        canvas: Canvas,
        columns: List<ColumnSpec>,
        rows: List<List<String>>,
        absentFlags: List<Boolean>,
        boldColumnIndices: Set<Int>,
        left: Float,
        top: Float,
        width: Float,
        availableHeight: Float
    ) {
        val headerHeight = 22f
        val bodyAvailable = max(24f, availableHeight - headerHeight)
        val rowCount = max(1, rows.size)
        val rowHeight = min(24f, bodyAvailable / rowCount)
        val fontSize = computeAutoFontSize(rowHeight)

        val colWidths = resolveColumnWidths(columns, width)
        val colLefts = resolveColumnLefts(left, colWidths)

        val headerBg = Paint().apply { color = Color.parseColor("#ECECE6") }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#888882")
            strokeWidth = 0.6f
            style = Paint.Style.STROKE
        }
        val strongBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#141414")
            strokeWidth = 0.9f
            style = Paint.Style.STROKE
        }
        val headerTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#141414")
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textSize = min(8.8f, fontSize)
        }

        canvas.drawRect(left, top, left + width, top + headerHeight, headerBg)
        columns.forEachIndexed { idx, col ->
            val cx = colLefts[idx]
            val cw = colWidths[idx]
            canvas.drawRect(cx, top, cx + cw, top + headerHeight, borderPaint)
            drawCenteredText(canvas, col.title, cx, top, cw, headerHeight, headerTextPaint, col.align)
        }

        drawTableBodyRows(
            canvas = canvas,
            columns = columns,
            colLefts = colLefts,
            colWidths = colWidths,
            rows = rows,
            absentFlags = absentFlags,
            boldColumnIndices = boldColumnIndices,
            top = top + headerHeight,
            rowHeight = rowHeight,
            fontSize = fontSize
        )

        val totalTableHeight = headerHeight + (rows.size * rowHeight)
        canvas.drawRect(left, top, left + width, top + totalTableHeight, strongBorder)
    }

    private fun drawTableBodyRows(
        canvas: Canvas,
        columns: List<ColumnSpec>,
        colLefts: FloatArray,
        colWidths: FloatArray,
        rows: List<List<String>>,
        absentFlags: List<Boolean>,
        boldColumnIndices: Set<Int>,
        top: Float,
        rowHeight: Float,
        fontSize: Float
    ) {
        val zebraPaint = Paint().apply { color = Color.parseColor("#F8F8F5") }
        val absentRowBg = Paint().apply { color = Color.parseColor("#FDF2F2") }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#B4B4AC")
            strokeWidth = 0.55f
            style = Paint.Style.STROKE
        }

        val sansNormal = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        val sansBold = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        val monoNormal = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
        val monoBold = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = fontSize
        }

        val totalWidth = colWidths.sum()
        val left = colLefts.first()

        rows.forEachIndexed { rIdx, rowCells ->
            val rowTop = top + (rIdx * rowHeight)
            val isAbsent = absentFlags.getOrNull(rIdx) == true
            if (isAbsent) {
                canvas.drawRect(left, rowTop, left + totalWidth, rowTop + rowHeight, absentRowBg)
            } else if (rIdx % 2 == 1) {
                canvas.drawRect(left, rowTop, left + totalWidth, rowTop + rowHeight, zebraPaint)
            }

            columns.forEachIndexed { cIdx, col ->
                val cx = colLefts[cIdx]
                val cw = colWidths[cIdx]
                val value = rowCells.getOrElse(cIdx) { "" }
                canvas.drawRect(cx, rowTop, cx + cw, rowTop + rowHeight, borderPaint)

                val isBold = cIdx in boldColumnIndices
                textPaint.typeface = when {
                    col.isMono && isBold -> monoBold
                    col.isMono -> monoNormal
                    isBold -> sansBold
                    else -> sansNormal
                }
                textPaint.color = when {
                    isAbsent && (value == "ABS" || value == "Absent") -> Color.parseColor("#B91C1C")
                    value == "FAIL" -> Color.parseColor("#B91C1C")
                    value == "PASS" -> Color.parseColor("#15803D")
                    value == "—" -> Color.parseColor("#8A8A82")
                    else -> Color.parseColor("#141414")
                }

                drawCenteredText(canvas, value, cx, rowTop, cw, rowHeight, textPaint, col.align)
            }
        }
    }

    private fun drawFooter(
        canvas: Canvas,
        telemetry: BatchTelemetry,
        left: Float,
        top: Float,
        width: Float,
        height: Float
    ) {
        val boxBg = Paint().apply { color = Color.parseColor("#F2F2EE") }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#888882")
            strokeWidth = 0.7f
            style = Paint.Style.STROKE
        }
        val metricPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#141414")
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textSize = 8.0f
        }
        val sigLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#141414")
            strokeWidth = 0.8f
        }
        val sigLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#444440")
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            textSize = 8.2f
        }

        // Metrics bar
        val metricsBarHeight = 20f
        canvas.drawRect(left, top, left + width, top + metricsBarHeight, boxBg)
        canvas.drawRect(left, top, left + width, top + metricsBarHeight, borderPaint)

        val avgStr = telemetry.batchAverage?.let { String.format(Locale.US, "%.2f/40", it) } ?: "—"
        val highStr = telemetry.highestScore?.let { "$it/40" } ?: "—"
        val passStr = telemetry.passPercentage?.let { String.format(Locale.US, "%.1f%%", it) } ?: "—"
        val summaryLine =
            "TOTAL: ${telemetry.totalStudents}   |   PRESENT: ${telemetry.presentCount}   |   ABSENT: ${telemetry.absentCount}   |   HIGHEST: $highStr   |   BATCH AVG: $avgStr   |   PASS %: $passStr"

        drawCenteredText(canvas, summaryLine, left, top, width, metricsBarHeight, metricPaint, Paint.Align.CENTER)

        // Dual examiner signature lines
        val sigLineY = top + height - 14f
        val sigWidth = min(190f, width * 0.36f)

        // Internal Examiner (left)
        canvas.drawLine(left, sigLineY, left + sigWidth, sigLineY, sigLinePaint)
        canvas.drawText("Internal Examiner Signature", left, sigLineY + 11f, sigLabelPaint)

        // External Examiner (right)
        val rightSigStart = left + width - sigWidth
        canvas.drawLine(rightSigStart, sigLineY, left + width, sigLineY, sigLinePaint)
        canvas.drawText(
            "External Examiner Signature",
            left + width,
            sigLineY + 11f,
            Paint(sigLabelPaint).apply { textAlign = Paint.Align.RIGHT }
        )
    }

    private fun computeCompetitionRanking(students: List<StudentRecord>): List<RankedEntry> {
        val presentSorted = students
            .filter { !it.isAbsent }
            .sortedWith(compareByDescending<StudentRecord> { it.grandTotal }.thenBy { it.serialNumber })
        val absentSorted = students
            .filter { it.isAbsent }
            .sortedBy { it.serialNumber }

        val result = mutableListOf<RankedEntry>()
        var lastScore: Int? = null
        var currentRank = 0
        presentSorted.forEachIndexed { idx, record ->
            if (lastScore == null || record.grandTotal != lastScore) {
                currentRank = idx + 1
                lastScore = record.grandTotal
            }
            result.add(RankedEntry(rankDisplay = currentRank.toString(), record = record))
        }
        absentSorted.forEach { record ->
            result.add(RankedEntry(rankDisplay = "—", record = record))
        }
        return result
    }

    private fun computeAutoFontSize(rowHeight: Float): Float {
        // Target 7.5pt to 10.5pt across standard batches; gracefully shrink slightly for 50+ rows
        val scaled = rowHeight * 0.48f
        return if (rowHeight >= 14f) {
            scaled.coerceIn(7.5f, 10.5f)
        } else {
            scaled.coerceIn(6.0f, 7.5f)
        }
    }

    private fun formatCell(mark: Int?): String = mark?.toString() ?: "—"

    private fun resolveColumnWidths(columns: List<ColumnSpec>, totalWidth: Float): FloatArray {
        val totalWeight = columns.sumOf { it.weight.toDouble() }.toFloat()
        return FloatArray(columns.size) { i -> (columns[i].weight / totalWeight) * totalWidth }
    }

    private fun resolveColumnLefts(startLeft: Float, widths: FloatArray): FloatArray {
        val lefts = FloatArray(widths.size)
        var cursor = startLeft
        for (i in widths.indices) {
            lefts[i] = cursor
            cursor += widths[i]
        }
        return lefts
    }

    private fun drawCenteredText(
        canvas: Canvas,
        text: String,
        left: Float,
        top: Float,
        width: Float,
        height: Float,
        paint: Paint,
        align: Paint.Align
    ) {
        val pad = 4f
        val maxW = max(4f, width - pad * 2f)
        val clipped = ellipsize(text, paint, maxW)
        val fm = paint.fontMetrics
        val baselineY = top + (height / 2f) - ((fm.ascent + fm.descent) / 2f)

        paint.textAlign = align
        val x = when (align) {
            Paint.Align.LEFT -> left + pad
            Paint.Align.RIGHT -> left + width - pad
            Paint.Align.CENTER -> left + (width / 2f)
        }
        canvas.drawText(clipped, x, baselineY, paint)
    }

    private fun ellipsize(text: String, paint: Paint, maxWidth: Float): String {
        if (paint.measureText(text) <= maxWidth) return text
        val ellipsis = "…"
        val ellipsisWidth = paint.measureText(ellipsis)
        if (ellipsisWidth >= maxWidth) return ""
        var end = text.length
        while (end > 0 && paint.measureText(text, 0, end) + ellipsisWidth > maxWidth) {
            end--
        }
        return if (end > 0) text.substring(0, end) + ellipsis else ellipsis
    }
}
