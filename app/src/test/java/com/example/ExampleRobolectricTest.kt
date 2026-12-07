package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.core.content.FileProvider
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.EvaluationEntity
import com.example.data.local.ExamEntity
import com.example.data.local.PracticalDatabase
import com.example.data.local.StudentEntity
import com.example.data.repository.PracticalRepository
import com.example.domain.BatchTelemetry
import com.example.domain.DashboardFilter
import com.example.domain.NumberToWords
import com.example.domain.PdfTemplateType
import com.example.domain.RubricSlot
import com.example.domain.StudentRecord
import com.example.pdf.A4VectorPdfEngine
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Physics Practical", appName)
    }

    @Test
    fun `number to words converts 0 to 40 and absent`() {
        assertEquals("Zero", NumberToWords.convert(0))
        assertEquals("Twelve", NumberToWords.convert(12))
        assertEquals("Thirty-Five", NumberToWords.convert(35))
        assertEquals("Forty", NumberToWords.convert(40))
        assertEquals("Absent", NumberToWords.convert(20, isAbsent = true))
        assertEquals("Absent", NumberToWords.convert(null, isAbsent = false))
    }

    @Test
    fun `batch telemetry excludes absent students from average and tracks filters`() {
        val completeStudent = StudentRecord(
            student = StudentEntity(studentId = 1, examId = 1, fullName = "Aarav Nair", sortOrder = 1),
            evaluation = EvaluationEntity(
                studentId = 1,
                exp1Formula = 5, exp1Apparatus = 2, exp1Performance = 6, exp1Calculation = 4, exp1Viva = 1,
                exp2Formula = 5, exp2Apparatus = 2, exp2Performance = 5, exp2Calculation = 3, exp2Viva = 1,
                recordBook = 4
            ),
            serialNumber = 1
        )
        val partialStudent = StudentRecord(
            student = StudentEntity(studentId = 2, examId = 1, fullName = "Meera Menon", sortOrder = 2),
            evaluation = EvaluationEntity(
                studentId = 2,
                exp1Formula = 4, exp1Apparatus = 2, exp1Performance = 5, exp1Calculation = 3, exp1Viva = 1
            ),
            serialNumber = 2
        )
        val absentStudent = StudentRecord(
            student = StudentEntity(studentId = 3, examId = 1, fullName = "Rohan Das", sortOrder = 3, isAbsent = true),
            evaluation = EvaluationEntity(studentId = 3),
            serialNumber = 3
        )

        val records = listOf(completeStudent, partialStudent, absentStudent)
        val telemetry = BatchTelemetry.compute(records)

        assertEquals(38, completeStudent.grandTotal)
        assertTrue(completeStudent.isComplete)
        assertEquals("COMPLETED", completeStudent.statusTagText())
        assertEquals("PENDING: EXP 2 (5), RECORD", partialStudent.statusTagText())
        assertTrue(partialStudent.matchesFilter(DashboardFilter.MISSING_EXP_2))
        assertTrue(partialStudent.matchesFilter(DashboardFilter.MISSING_RECORD))
        assertFalse(absentStudent.matchesFilter(DashboardFilter.PENDING))

        assertEquals(3, telemetry.totalStudents)
        assertEquals(2, telemetry.presentCount)
        assertEquals(1, telemetry.absentCount)
        assertEquals(1, telemetry.completedCount)
        assertEquals(1, telemetry.inProgressCount)
        assertEquals(0, telemetry.notStartedCount)
        assertEquals((38 + 15) / 2.0, telemetry.batchAverage ?: 0.0, 0.01)
    }

    @Test
    fun `room database transactions, instant slot updates, clone, and cascade delete work`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, PracticalDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = PracticalRepository(db.practicalDao())
            val examId = repo.createExam(
                examName = "Plus Two Physics Model Practical - Batch A",
                institutionName = "GHSS Ernakulam",
                examDate = 1_700_000_000_000L
            )
            val studentId = repo.addStudent(examId, "Ananya Krishnan")
            repo.updateRubricMark(studentId, RubricSlot.EXP1_FORMULA, 5)
            repo.updateRubricMark(studentId, RubricSlot.RECORD_BOOK, 4)

            val records = repo.observeStudentRecords(examId).first()
            assertEquals(1, records.size)
            assertEquals("01", records.first().formattedRoll)
            assertEquals(5, records.first().evaluation.exp1Formula)
            assertEquals(4, records.first().evaluation.recordBook)
            assertEquals(9, records.first().grandTotal)
            assertEquals(2, records.first().totalGradedCount)

            // Clone exam duplicates metadata with empty student roster
            val clonedId = repo.cloneExamMetadata(examId)
            assertNotNull(clonedId)
            val clonedExam = repo.observeExam(clonedId!!).first()
            assertEquals("Plus Two Physics Model Practical - Batch B", clonedExam?.examName)
            assertTrue(repo.observeStudentRecords(clonedId).first().isEmpty())

            // Cascade delete exam removes students & evaluations
            repo.deleteExam(examId)
            assertTrue(repo.observeStudentRecords(examId).first().isEmpty())
        } finally {
            db.close()
        }
    }

    @Test
    fun `edit exam details, edit student details, and clone with students without marks`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, PracticalDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = PracticalRepository(db.practicalDao())
            val examId = repo.createExam(
                examName = "Physics Practical - Batch A",
                institutionName = "GHSS Kochi",
                examDate = 1_700_000_000_000L
            )
            val s1 = repo.addStudent(examId, "Arjun Nair")
            val s2 = repo.addStudent(examId, "Diya Menon")
            repo.updateRubricMark(s1, RubricSlot.EXP1_FORMULA, 5)
            repo.updateRubricMark(s1, RubricSlot.RECORD_BOOK, 4)
            repo.setStudentAbsent(s2, true)

            // Edit exam details (name, institution, date)
            val updatedDate = 1_710_000_000_000L
            repo.updateExamDetails(
                examId = examId,
                examName = "Plus Two Physics Practical - Batch A (Revised)",
                institutionName = "Model HSS Ernakulam",
                examDate = updatedDate
            )
            val updatedExam = repo.observeExam(examId).first()
            assertEquals("Plus Two Physics Practical - Batch A (Revised)", updatedExam?.examName)
            assertEquals("Model HSS Ernakulam", updatedExam?.institutionName)
            assertEquals(updatedDate, updatedExam?.examDate)

            // Edit student details (rename + attendance)
            repo.updateStudentDetails(s1, "Arjun K Nair", isAbsent = false)
            val updatedRecords = repo.observeStudentRecords(examId).first()
            assertEquals("Arjun K Nair", updatedRecords[0].fullName)
            assertEquals(9, updatedRecords[0].grandTotal)

            // Clone with students data WITHOUT mark evaluations
            val clonedWithRosterId = repo.cloneExam(
                sourceExamId = examId,
                newExamName = "Plus Two Physics Practical - Batch B",
                institutionName = "Model HSS Ernakulam",
                examDate = updatedDate + 86_400_000L,
                includeStudents = true
            )
            assertNotNull(clonedWithRosterId)
            val clonedExam = repo.observeExam(clonedWithRosterId!!).first()
            assertEquals("Plus Two Physics Practical - Batch B", clonedExam?.examName)
            assertEquals(updatedDate + 86_400_000L, clonedExam?.examDate)

            val clonedStudents = repo.observeStudentRecords(clonedWithRosterId).first()
            assertEquals(2, clonedStudents.size)
            assertEquals("Arjun K Nair", clonedStudents[0].fullName)
            assertEquals("01", clonedStudents[0].formattedRoll)
            assertEquals(0, clonedStudents[0].totalGradedCount)
            assertEquals(0, clonedStudents[0].grandTotal)
            assertFalse(clonedStudents[0].isAbsent)

            assertEquals("Diya Menon", clonedStudents[1].fullName)
            assertEquals("02", clonedStudents[1].formattedRoll)
            assertEquals(0, clonedStudents[1].totalGradedCount)
            assertFalse(clonedStudents[1].isAbsent)
        } finally {
            db.close()
        }
    }

    @Test
    fun `pdf engine renders all 5 A4 templates across large batch and resolves FileProvider URI`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val exam = ExamEntity(
            examId = 1,
            examName = "Plus Two Physics Model Practical - Batch A",
            institutionName = "GHSS Ernakulam",
            examDate = System.currentTimeMillis()
        )
        val students = (1..42).map { idx ->
            StudentRecord(
                student = StudentEntity(
                    studentId = idx.toLong(),
                    examId = 1,
                    fullName = "Student Candidate $idx",
                    sortOrder = idx,
                    isAbsent = idx == 42
                ),
                evaluation = EvaluationEntity(
                    studentId = idx.toLong(),
                    exp1Formula = 5, exp1Apparatus = 2, exp1Performance = (idx % 7), exp1Calculation = 4, exp1Viva = 1,
                    exp2Formula = 4, exp2Apparatus = 2, exp2Performance = 5, exp2Calculation = 3, exp2Viva = 1,
                    recordBook = 4
                ),
                serialNumber = idx
            )
        }

        PdfTemplateType.entries.forEach { template ->
            val width = if (template.isLandscape) 842 else 595
            val height = if (template.isLandscape) 595 else 842
            val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            A4VectorPdfEngine.renderTemplateToCanvas(canvas, width, height, exam, students, template)
            bmp.recycle()
        }

        // Verify FileProvider configuration matches exports cache path
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val dummyPdf = File(exportDir, "test_sheet.pdf").apply { writeText("%PDF-1.4") }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", dummyPdf)
        assertTrue(uri.toString().contains("pdf_exports"))
    }
}
