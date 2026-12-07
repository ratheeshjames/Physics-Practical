package com.example.domain

import androidx.compose.runtime.Immutable
import com.example.data.local.EvaluationEntity
import com.example.data.local.ExamEntity
import com.example.data.local.StudentEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

const val DHSE_MAX_TOTAL = 40
const val DHSE_PASS_THRESHOLD = 12
const val TOTAL_RUBRIC_SLOTS = 11

enum class RubricSection(
    val title: String,
    val tabLabel: String,
    val maxMarks: Int
) {
    EXP_1("Experiment 1", "EXP 1", 18),
    EXP_2("Experiment 2", "EXP 2", 18),
    RECORD("Certified Record Book", "RECORD", 4)
}

enum class RubricSlot(
    val section: RubricSection,
    val title: String,
    val shortCode: String,
    val maxMarks: Int,
    val auditLabel: String
) {
    EXP1_FORMULA(RubricSection.EXP_1, "Formula & Principle", "F", 5, "Exp 1 Formula"),
    EXP1_APPARATUS(RubricSection.EXP_1, "Setting up of apparatus", "A", 2, "Exp 1 Apparatus"),
    EXP1_PERFORMANCE(RubricSection.EXP_1, "Performance & recording observations", "P", 6, "Exp 1 Performance"),
    EXP1_CALCULATION(RubricSection.EXP_1, "Calculation & result in SI unit", "C", 4, "Exp 1 Calculation"),
    EXP1_VIVA(RubricSection.EXP_1, "Viva voce", "V", 1, "Exp 1 Viva"),

    EXP2_FORMULA(RubricSection.EXP_2, "Formula & Principle", "F", 5, "Exp 2 Formula"),
    EXP2_APPARATUS(RubricSection.EXP_2, "Setting up of apparatus", "A", 2, "Exp 2 Apparatus"),
    EXP2_PERFORMANCE(RubricSection.EXP_2, "Performance & recording observations", "P", 6, "Exp 2 Performance"),
    EXP2_CALCULATION(RubricSection.EXP_2, "Calculation & result in SI unit", "C", 4, "Exp 2 Calculation"),
    EXP2_VIVA(RubricSection.EXP_2, "Viva voce", "V", 1, "Exp 2 Viva"),

    RECORD_BOOK(RubricSection.RECORD, "Certified Record Book", "Rec", 4, "Record Book");

    companion object {
        val exp1Slots: List<RubricSlot> = listOf(
            EXP1_FORMULA, EXP1_APPARATUS, EXP1_PERFORMANCE, EXP1_CALCULATION, EXP1_VIVA
        )
        val exp2Slots: List<RubricSlot> = listOf(
            EXP2_FORMULA, EXP2_APPARATUS, EXP2_PERFORMANCE, EXP2_CALCULATION, EXP2_VIVA
        )
        val recordSlots: List<RubricSlot> = listOf(RECORD_BOOK)

        fun forSection(section: RubricSection): List<RubricSlot> = when (section) {
            RubricSection.EXP_1 -> exp1Slots
            RubricSection.EXP_2 -> exp2Slots
            RubricSection.RECORD -> recordSlots
        }
    }
}

enum class DashboardFilter(val label: String) {
    ALL("ALL"),
    PENDING("PENDING"),
    MISSING_EXP_1("MISSING EXP 1"),
    MISSING_EXP_2("MISSING EXP 2"),
    MISSING_VIVA("MISSING VIVA"),
    MISSING_RECORD("MISSING RECORD")
}

enum class PdfTemplateType(
    val code: String,
    val title: String,
    val orientationTag: String,
    val description: String,
    val isLandscape: Boolean
) {
    FULL_RUBRIC(
        code = "FULL_RUBRIC",
        title = "Full Rubric Score Sheet",
        orientationTag = "A4 LANDSCAPE",
        description = "All 11 rubric slots across Exp 1 (18), Exp 2 (18), Record (4), and Grand Total (40).",
        isLandscape = true
    ),
    SUMMARY_SUBTOTALS(
        code = "SUMMARY_SUBTOTALS",
        title = "Summary Subtotals & Result",
        orientationTag = "A4 PORTRAIT",
        description = "Exp 1, Exp 2, Record subtotals, Total (40), and DHSE PASS/FAIL/ABS status (≥12).",
        isLandscape = false
    ),
    STUDENTS_AND_MARKS_ONLY(
        code = "STUDENTS_AND_MARKS_ONLY",
        title = "Official Marks & Words",
        orientationTag = "A4 PORTRAIT",
        description = "Sl.No, Student Name, Marks Awarded (40), and Marks in Words for official register.",
        isLandscape = false
    ),
    RANKED_MERIT_LIST(
        code = "RANKED_MERIT_LIST",
        title = "Ranked Merit List",
        orientationTag = "A4 PORTRAIT",
        description = "Descending competition rank (1, 2, 2, 4), subtotals, Total (40), and Percentage.",
        isLandscape = false
    ),
    PENDING_AUDIT_CHECKLIST(
        code = "PENDING_AUDIT_CHECKLIST",
        title = "Pending Audit Checklist",
        orientationTag = "A4 PORTRAIT",
        description = "Floor supervision checklist showing graded ratio (x/11) and exact missing slots.",
        isLandscape = false
    )
}

object NumberToWords {
    private val map = arrayOf(
        "Zero", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine", "Ten",
        "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen", "Seventeen", "Eighteen", "Nineteen", "Twenty",
        "Twenty-One", "Twenty-Two", "Twenty-Three", "Twenty-Four", "Twenty-Five", "Twenty-Six", "Twenty-Seven", "Twenty-Eight", "Twenty-Nine", "Thirty",
        "Thirty-One", "Thirty-Two", "Thirty-Three", "Thirty-Four", "Thirty-Five", "Thirty-Six", "Thirty-Seven", "Thirty-Eight", "Thirty-Nine", "Forty"
    )

    fun convert(marks: Int?, isAbsent: Boolean = false): String {
        if (isAbsent || marks == null) return "Absent"
        if (marks in map.indices) return map[marks]
        return marks.toString()
    }
}

@Immutable
data class StudentRecord(
    val student: StudentEntity,
    val evaluation: EvaluationEntity,
    val serialNumber: Int
) {
    val studentId: Long get() = student.studentId
    val fullName: String get() = student.fullName
    val isAbsent: Boolean get() = student.isAbsent
    val formattedRoll: String get() = String.format(Locale.US, "%02d", serialNumber)

    fun markFor(slot: RubricSlot): Int? = when (slot) {
        RubricSlot.EXP1_FORMULA -> evaluation.exp1Formula
        RubricSlot.EXP1_APPARATUS -> evaluation.exp1Apparatus
        RubricSlot.EXP1_PERFORMANCE -> evaluation.exp1Performance
        RubricSlot.EXP1_CALCULATION -> evaluation.exp1Calculation
        RubricSlot.EXP1_VIVA -> evaluation.exp1Viva
        RubricSlot.EXP2_FORMULA -> evaluation.exp2Formula
        RubricSlot.EXP2_APPARATUS -> evaluation.exp2Apparatus
        RubricSlot.EXP2_PERFORMANCE -> evaluation.exp2Performance
        RubricSlot.EXP2_CALCULATION -> evaluation.exp2Calculation
        RubricSlot.EXP2_VIVA -> evaluation.exp2Viva
        RubricSlot.RECORD_BOOK -> evaluation.recordBook
    }

    val exp1Values: List<Int?>
        get() = listOf(
            evaluation.exp1Formula,
            evaluation.exp1Apparatus,
            evaluation.exp1Performance,
            evaluation.exp1Calculation,
            evaluation.exp1Viva
        )

    val exp2Values: List<Int?>
        get() = listOf(
            evaluation.exp2Formula,
            evaluation.exp2Apparatus,
            evaluation.exp2Performance,
            evaluation.exp2Calculation,
            evaluation.exp2Viva
        )

    val recordValues: List<Int?>
        get() = listOf(evaluation.recordBook)

    val exp1Subtotal: Int get() = exp1Values.filterNotNull().sum()
    val exp2Subtotal: Int get() = exp2Values.filterNotNull().sum()
    val recordSubtotal: Int get() = evaluation.recordBook ?: 0
    val grandTotal: Int get() = exp1Subtotal + exp2Subtotal + recordSubtotal

    val exp1GradedCount: Int get() = exp1Values.count { it != null }
    val exp2GradedCount: Int get() = exp2Values.count { it != null }
    val recordGradedCount: Int get() = if (evaluation.recordBook != null) 1 else 0
    val totalGradedCount: Int get() = exp1GradedCount + exp2GradedCount + recordGradedCount

    val exp1MissingCount: Int get() = 5 - exp1GradedCount
    val exp2MissingCount: Int get() = 5 - exp2GradedCount
    val recordMissingCount: Int get() = 1 - recordGradedCount

    val isComplete: Boolean get() = !isAbsent && totalGradedCount == TOTAL_RUBRIC_SLOTS
    val isNotStarted: Boolean get() = !isAbsent && totalGradedCount == 0
    val isInProgress: Boolean get() = !isAbsent && totalGradedCount in 1 until TOTAL_RUBRIC_SLOTS
    val isPending: Boolean get() = !isAbsent && totalGradedCount < TOTAL_RUBRIC_SLOTS
    val isPassing: Boolean get() = !isAbsent && grandTotal >= DHSE_PASS_THRESHOLD

    /**
     * First ungraded rubric slot in evaluation order, revealing exactly what is next to evaluate.
     */
    val nextSlotToEvaluate: RubricSlot?
        get() = if (isAbsent) null else RubricSlot.entries.firstOrNull { markFor(it) == null }

    fun sectionSubtotal(section: RubricSection): Int = when (section) {
        RubricSection.EXP_1 -> exp1Subtotal
        RubricSection.EXP_2 -> exp2Subtotal
        RubricSection.RECORD -> recordSubtotal
    }

    fun sectionGradedCount(section: RubricSection): Int = when (section) {
        RubricSection.EXP_1 -> exp1GradedCount
        RubricSection.EXP_2 -> exp2GradedCount
        RubricSection.RECORD -> recordGradedCount
    }

    fun statusTagText(): String {
        if (isAbsent) return "ABSENT"
        if (isComplete) return "COMPLETED"
        if (isNotStarted) return "NOT STARTED"
        val parts = buildList {
            if (exp1MissingCount > 0) add("EXP 1 ($exp1MissingCount)")
            if (exp2MissingCount > 0) add("EXP 2 ($exp2MissingCount)")
            if (recordMissingCount > 0) add("RECORD")
        }
        return "PENDING: ${parts.joinToString(", ")}"
    }

    fun missingAuditLabels(): List<String> {
        if (isAbsent) return listOf("Absent")
        return RubricSlot.entries.filter { markFor(it) == null }.map { it.auditLabel }
    }

    fun matchesFilter(filter: DashboardFilter): Boolean = when (filter) {
        DashboardFilter.ALL -> true
        DashboardFilter.PENDING -> isPending
        DashboardFilter.MISSING_EXP_1 -> !isAbsent && exp1MissingCount > 0
        DashboardFilter.MISSING_EXP_2 -> !isAbsent && exp2MissingCount > 0
        DashboardFilter.MISSING_VIVA -> !isAbsent && (evaluation.exp1Viva == null || evaluation.exp2Viva == null)
        DashboardFilter.MISSING_RECORD -> !isAbsent && evaluation.recordBook == null
    }
}

@Immutable
data class BatchTelemetry(
    val totalStudents: Int = 0,
    val presentCount: Int = 0,
    val absentCount: Int = 0,
    val completedCount: Int = 0,
    val inProgressCount: Int = 0,
    val notStartedCount: Int = 0,
    val batchAverage: Double? = null,
    val highestScore: Int? = null,
    val passCount: Int = 0,
    val passPercentage: Double? = null
) {
    val pendingPresentCount: Int get() = inProgressCount + notStartedCount
    val hasPendingPresentStudents: Boolean get() = pendingPresentCount > 0

    companion object {
        fun compute(records: List<StudentRecord>): BatchTelemetry {
            val present = records.filter { !it.isAbsent }
            val absent = records.size - present.size
            val completed = present.count { it.isComplete }
            val inProgress = present.count { it.isInProgress }
            val notStarted = present.count { it.isNotStarted }

            val scoredPresent = present.filter { it.totalGradedCount > 0 }
            val average = if (present.isNotEmpty()) {
                present.map { it.grandTotal }.average()
            } else {
                null
            }
            val highest = if (scoredPresent.isNotEmpty()) {
                scoredPresent.maxOf { it.grandTotal }
            } else if (present.isNotEmpty()) {
                0
            } else {
                null
            }
            val passCount = present.count { it.grandTotal >= DHSE_PASS_THRESHOLD }
            val passPct = if (present.isNotEmpty()) {
                (passCount * 100.0) / present.size
            } else {
                null
            }

            return BatchTelemetry(
                totalStudents = records.size,
                presentCount = present.size,
                absentCount = absent,
                completedCount = completed,
                inProgressCount = inProgress,
                notStartedCount = notStarted,
                batchAverage = average,
                highestScore = highest,
                passCount = passCount,
                passPercentage = passPct
            )
        }
    }
}

@Immutable
data class ExamProjectSummary(
    val exam: ExamEntity,
    val totalStudents: Int,
    val fullyGradedCount: Int,
    val absentCount: Int
)

object DateFormatters {
    fun formatExamDate(epochMillis: Long): String {
        val formatter = SimpleDateFormat("dd MMM yyyy", Locale.US)
        return formatter.format(Date(epochMillis))
    }

    fun formatIsoDate(epochMillis: Long): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return formatter.format(Date(epochMillis))
    }

    fun parseIsoDateOrDefault(input: String, fallbackMillis: Long = System.currentTimeMillis()): Long {
        val trimmed = input.trim()
        val formats = listOf("yyyy-MM-dd", "dd/MM/yyyy", "dd-MM-yyyy", "dd MMM yyyy")
        for (pattern in formats) {
            try {
                val sdf = SimpleDateFormat(pattern, Locale.US)
                sdf.isLenient = false
                val parsed = sdf.parse(trimmed)
                if (parsed != null) return parsed.time
            } catch (_: Exception) {
            }
        }
        return fallbackMillis
    }
}
