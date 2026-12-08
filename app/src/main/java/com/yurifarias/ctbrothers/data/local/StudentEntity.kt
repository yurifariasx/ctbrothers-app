package com.yurifarias.ctbrothers.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

/**
 * Linha da tabela `students` no banco de dados.
 *
 * Esta classe representa como o aluno é GUARDADO. Quem usa o aluno no resto
 * do app é o modelo de domínio `Student`.
 */
@Entity(tableName = "students")
data class StudentEntity(
    // Com autoGenerate, o Room cria o id sozinho quando o valor é 0.
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "full_name")
    val fullName: String,

    val phone: String,

    @ColumnInfo(name = "birth_date")
    val birthDate: LocalDate,

    val email: String?,

    @ColumnInfo(name = "emergency_contact_name")
    val emergencyContactName: String,

    @ColumnInfo(name = "emergency_contact_phone")
    val emergencyContactPhone: String,

    // Guardado como texto (ex.: "ACTIVE"). Quem converte para o enum é o mapper.
    val status: String,

    @ColumnInfo(name = "joined_at")
    val joinedAt: LocalDate,

    val notes: String?,
)