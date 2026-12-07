package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface PracticalDao {

    @Transaction
    @Query("SELECT * FROM exams ORDER BY createdAt DESC")
    fun observeAllExamsWithStudents(): Flow<List<ExamWithStudents>>

    @Query("SELECT * FROM exams WHERE examId = :examId")
    fun observeExam(examId: Long): Flow<ExamEntity?>

    @Query("SELECT * FROM exams WHERE examId = :examId")
    suspend fun getExamById(examId: Long): ExamEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExam(exam: ExamEntity): Long

    @Query("UPDATE exams SET examName = :examName, institutionName = :institutionName, examDate = :examDate WHERE examId = :examId")
    suspend fun updateExamDetails(
        examId: Long,
        examName: String,
        institutionName: String,
        examDate: Long
    )

    @Query("DELETE FROM exams WHERE examId = :examId")
    suspend fun deleteExamById(examId: Long)

    @Transaction
    @Query("SELECT * FROM students WHERE examId = :examId ORDER BY sortOrder ASC, studentId ASC")
    fun observeStudentsWithEvaluations(examId: Long): Flow<List<StudentWithEvaluation>>

    @Query("SELECT * FROM students WHERE examId = :examId ORDER BY sortOrder ASC, studentId ASC")
    suspend fun getStudentsForExam(examId: Long): List<StudentEntity>

    @Query("SELECT COALESCE(MAX(sortOrder), 0) FROM students WHERE examId = :examId")
    suspend fun getMaxSortOrder(examId: Long): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertStudent(student: StudentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvaluation(evaluation: EvaluationEntity)

    @Transaction
    suspend fun insertStudentWithBlankEvaluation(examId: Long, fullName: String): Long {
        val nextOrder = getMaxSortOrder(examId) + 1
        val studentId = insertStudent(
            StudentEntity(
                examId = examId,
                fullName = fullName.trim(),
                sortOrder = nextOrder,
                isAbsent = false
            )
        )
        insertEvaluation(
            EvaluationEntity(
                studentId = studentId,
                updatedAt = System.currentTimeMillis()
            )
        )
        return studentId
    }

    @Transaction
    suspend fun cloneExamWithRoster(
        exam: ExamEntity,
        sourceStudents: List<StudentEntity>
    ): Long {
        val newExamId = insertExam(exam)
        val now = System.currentTimeMillis()
        sourceStudents.forEachIndexed { index, src ->
            val newStudentId = insertStudent(
                StudentEntity(
                    examId = newExamId,
                    fullName = src.fullName.trim(),
                    sortOrder = index + 1,
                    isAbsent = false
                )
            )
            insertEvaluation(
                EvaluationEntity(
                    studentId = newStudentId,
                    updatedAt = now
                )
            )
        }
        return newExamId
    }

    @Query("DELETE FROM students WHERE studentId = :studentId")
    suspend fun deleteStudentById(studentId: Long)

    @Query("UPDATE students SET isAbsent = :isAbsent WHERE studentId = :studentId")
    suspend fun updateStudentAbsent(studentId: Long, isAbsent: Boolean)

    @Query("UPDATE students SET fullName = :fullName WHERE studentId = :studentId")
    suspend fun updateStudentName(studentId: Long, fullName: String)

    // Single-column instantaneous updates for all 11 Kerala DHSE rubric slots
    @Query("UPDATE evaluations SET exp1Formula = :value, updatedAt = :updatedAt WHERE studentId = :studentId")
    suspend fun updateExp1Formula(studentId: Long, value: Int?, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE evaluations SET exp1Apparatus = :value, updatedAt = :updatedAt WHERE studentId = :studentId")
    suspend fun updateExp1Apparatus(studentId: Long, value: Int?, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE evaluations SET exp1Performance = :value, updatedAt = :updatedAt WHERE studentId = :studentId")
    suspend fun updateExp1Performance(studentId: Long, value: Int?, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE evaluations SET exp1Calculation = :value, updatedAt = :updatedAt WHERE studentId = :studentId")
    suspend fun updateExp1Calculation(studentId: Long, value: Int?, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE evaluations SET exp1Viva = :value, updatedAt = :updatedAt WHERE studentId = :studentId")
    suspend fun updateExp1Viva(studentId: Long, value: Int?, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE evaluations SET exp2Formula = :value, updatedAt = :updatedAt WHERE studentId = :studentId")
    suspend fun updateExp2Formula(studentId: Long, value: Int?, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE evaluations SET exp2Apparatus = :value, updatedAt = :updatedAt WHERE studentId = :studentId")
    suspend fun updateExp2Apparatus(studentId: Long, value: Int?, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE evaluations SET exp2Performance = :value, updatedAt = :updatedAt WHERE studentId = :studentId")
    suspend fun updateExp2Performance(studentId: Long, value: Int?, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE evaluations SET exp2Calculation = :value, updatedAt = :updatedAt WHERE studentId = :studentId")
    suspend fun updateExp2Calculation(studentId: Long, value: Int?, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE evaluations SET exp2Viva = :value, updatedAt = :updatedAt WHERE studentId = :studentId")
    suspend fun updateExp2Viva(studentId: Long, value: Int?, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE evaluations SET recordBook = :value, updatedAt = :updatedAt WHERE studentId = :studentId")
    suspend fun updateRecordBook(studentId: Long, value: Int?, updatedAt: Long = System.currentTimeMillis())
}
