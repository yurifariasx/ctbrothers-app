package com.yurifarias.ctbrothers.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate

/**
 * Linha da tabela `enrollments`.
 *
 * As chaves estrangeiras fazem o próprio banco proteger os dados:
 * - apagar um aluno apaga as matrículas dele (CASCADE);
 * - não é possível apagar um plano que tenha matrículas (RESTRICT).
 */
@Entity(
    tableName = "enrollments",
    foreignKeys = [
        ForeignKey(
            entity = StudentEntity::class,
            parentColumns = ["id"],
            childColumns = ["student_id"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = PlanEntity::class,
            parentColumns = ["id"],
            childColumns = ["plan_id"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    // Índices nas colunas de chave estrangeira deixam as buscas e as exclusões rápidas.
    indices = [Index("student_id"), Index("plan_id")],
)
data class EnrollmentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "student_id")
    val studentId: Long,

    @ColumnInfo(name = "plan_id")
    val planId: Long,

    @ColumnInfo(name = "start_date")
    val startDate: LocalDate,

    @ColumnInfo(name = "due_day")
    val dueDay: Int,

    @ColumnInfo(name = "end_date")
    val endDate: LocalDate?,
)