package com.example.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "exams")
data class ExamEntity(
    @PrimaryKey(autoGenerate = true)
    val examId: Long = 0L,
    val examName: String,
    val institutionName: String,
    val examDate: Long,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "students",
    foreignKeys = [
        ForeignKey(
            entity = ExamEntity::class,
            parentColumns = ["examId"],
            childColumns = ["examId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["examId"])]
)
data class StudentEntity(
    @PrimaryKey(autoGenerate = true)
    val studentId: Long = 0L,
    val examId: Long,
    val fullName: String,
    val sortOrder: Int,
    val isAbsent: Boolean = false
)

@Entity(
    tableName = "evaluations",
    foreignKeys = [
        ForeignKey(
            entity = StudentEntity::class,
            parentColumns = ["studentId"],
            childColumns = ["studentId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class EvaluationEntity(
    @PrimaryKey
    val studentId: Long,
    val exp1Formula: Int? = null,
    val exp1Apparatus: Int? = null,
    val exp1Performance: Int? = null,
    val exp1Calculation: Int? = null,
    val exp1Viva: Int? = null,
    val exp2Formula: Int? = null,
    val exp2Apparatus: Int? = null,
    val exp2Performance: Int? = null,
    val exp2Calculation: Int? = null,
    val exp2Viva: Int? = null,
    val recordBook: Int? = null,
    val updatedAt: Long = System.currentTimeMillis()
)

data class StudentWithEvaluation(
    @Embedded val student: StudentEntity,
    @Relation(
        parentColumn = "studentId",
        entityColumn = "studentId"
    )
    val evaluation: EvaluationEntity?
)

data class ExamWithStudents(
    @Embedded val exam: ExamEntity,
    @Relation(
        entity = StudentEntity::class,
        parentColumn = "examId",
        entityColumn = "examId"
    )
    val students: List<StudentWithEvaluation>
)
