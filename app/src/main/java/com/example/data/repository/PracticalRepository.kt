package com.example.data.repository

import com.example.data.local.EvaluationEntity
import com.example.data.local.ExamEntity
import com.example.data.local.PracticalDao
import com.example.domain.ExamProjectSummary
import com.example.domain.RubricSlot
import com.example.domain.StudentRecord
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PracticalRepository(
    private val dao: PracticalDao
) {
    fun observeExamSummaries(): Flow<List<ExamProjectSummary>> {
        return dao.observeAllExamsWithStudents().map { exams ->
            exams.map { examWithStudents ->
                val records = examWithStudents.students
                    .sortedWith(compareBy({ it.student.sortOrder }, { it.student.studentId }))
                    .mapIndexed { index, pair ->
                        StudentRecord(
                            student = pair.student,
                            evaluation = pair.evaluation ?: EvaluationEntity(studentId = pair.student.studentId),
                            serialNumber = index + 1
                        )
                    }
                val graded = records.count { it.isComplete }
                val absent = records.count { it.isAbsent }
                ExamProjectSummary(
                    exam = examWithStudents.exam,
                    totalStudents = records.size,
                    fullyGradedCount = graded,
                    absentCount = absent
                )
            }
        }
    }

    fun observeExam(examId: Long): Flow<ExamEntity?> = dao.observeExam(examId)

    fun observeStudentRecords(examId: Long): Flow<List<StudentRecord>> {
        return dao.observeStudentsWithEvaluations(examId).map { list ->
            list.mapIndexed { index, pair ->
                StudentRecord(
                    student = pair.student,
                    evaluation = pair.evaluation ?: EvaluationEntity(studentId = pair.student.studentId),
                    serialNumber = index + 1
                )
            }
        }
    }

    suspend fun createExam(
        examName: String,
        institutionName: String,
        examDate: Long
    ): Long {
        return dao.insertExam(
            ExamEntity(
                examName = examName.trim(),
                institutionName = institutionName.trim(),
                examDate = examDate,
                createdAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun updateExamDetails(
        examId: Long,
        examName: String,
        institutionName: String,
        examDate: Long
    ) {
        val cleanedName = examName.trim()
        require(cleanedName.isNotEmpty()) { "Exam name cannot be empty" }
        dao.updateExamDetails(
            examId = examId,
            examName = cleanedName,
            institutionName = institutionName.trim(),
            examDate = examDate
        )
    }

    suspend fun cloneExam(
        sourceExamId: Long,
        newExamName: String? = null,
        institutionName: String? = null,
        examDate: Long? = null,
        includeStudents: Boolean = false
    ): Long? {
        val source = dao.getExamById(sourceExamId) ?: return null
        val clonedName = newExamName?.trim()?.takeIf { it.isNotEmpty() }
            ?: suggestedNextBatchTitle(source.examName)
        val clonedExam = ExamEntity(
            examName = clonedName,
            institutionName = institutionName?.trim() ?: source.institutionName,
            examDate = examDate ?: source.examDate,
            createdAt = System.currentTimeMillis()
        )
        return if (includeStudents) {
            val sourceStudents = dao.getStudentsForExam(sourceExamId)
            dao.cloneExamWithRoster(clonedExam, sourceStudents)
        } else {
            dao.insertExam(clonedExam)
        }
    }

    suspend fun cloneExamMetadata(sourceExamId: Long, newExamName: String? = null): Long? {
        return cloneExam(
            sourceExamId = sourceExamId,
            newExamName = newExamName,
            includeStudents = false
        )
    }

    suspend fun deleteExam(examId: Long) {
        dao.deleteExamById(examId)
    }

    suspend fun addStudent(examId: Long, fullName: String): Long {
        val cleaned = fullName.trim()
        require(cleaned.isNotEmpty()) { "Student name cannot be empty" }
        return dao.insertStudentWithBlankEvaluation(examId, cleaned)
    }

    suspend fun updateStudentDetails(studentId: Long, fullName: String, isAbsent: Boolean) {
        val cleaned = fullName.trim()
        require(cleaned.isNotEmpty()) { "Student name cannot be empty" }
        dao.updateStudentName(studentId, cleaned)
        dao.updateStudentAbsent(studentId, isAbsent)
    }

    suspend fun deleteStudent(studentId: Long) {
        dao.deleteStudentById(studentId)
    }

    suspend fun setStudentAbsent(studentId: Long, isAbsent: Boolean) {
        dao.updateStudentAbsent(studentId, isAbsent)
    }

    suspend fun updateRubricMark(studentId: Long, slot: RubricSlot, mark: Int?) {
        val clamped = mark?.coerceIn(0, slot.maxMarks)
        val now = System.currentTimeMillis()
        when (slot) {
            RubricSlot.EXP1_FORMULA -> dao.updateExp1Formula(studentId, clamped, now)
            RubricSlot.EXP1_APPARATUS -> dao.updateExp1Apparatus(studentId, clamped, now)
            RubricSlot.EXP1_PERFORMANCE -> dao.updateExp1Performance(studentId, clamped, now)
            RubricSlot.EXP1_CALCULATION -> dao.updateExp1Calculation(studentId, clamped, now)
            RubricSlot.EXP1_VIVA -> dao.updateExp1Viva(studentId, clamped, now)
            RubricSlot.EXP2_FORMULA -> dao.updateExp2Formula(studentId, clamped, now)
            RubricSlot.EXP2_APPARATUS -> dao.updateExp2Apparatus(studentId, clamped, now)
            RubricSlot.EXP2_PERFORMANCE -> dao.updateExp2Performance(studentId, clamped, now)
            RubricSlot.EXP2_CALCULATION -> dao.updateExp2Calculation(studentId, clamped, now)
            RubricSlot.EXP2_VIVA -> dao.updateExp2Viva(studentId, clamped, now)
            RubricSlot.RECORD_BOOK -> dao.updateRecordBook(studentId, clamped, now)
        }
    }

    companion object {
        fun suggestedNextBatchTitle(original: String): String {
            val batchLetterRegex = Regex("^(.*\\bBatch\\s+)([A-Y])$", RegexOption.IGNORE_CASE)
            val letterMatch = batchLetterRegex.find(original.trim())
            if (letterMatch != null) {
                val prefix = letterMatch.groupValues[1]
                val currentChar = letterMatch.groupValues[2].first()
                return "$prefix${currentChar + 1}"
            }
            val batchNumRegex = Regex("^(.*\\bBatch\\s+)(\\d+)$", RegexOption.IGNORE_CASE)
            val numMatch = batchNumRegex.find(original.trim())
            if (numMatch != null) {
                val prefix = numMatch.groupValues[1]
                val nextNum = (numMatch.groupValues[2].toIntOrNull() ?: 1) + 1
                return "$prefix$nextNum"
            }
            return "${original.trim()} (Copy)"
        }
    }
}
