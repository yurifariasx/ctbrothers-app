package com.yurifarias.ctbrothers.domain.model

import java.time.LocalDate
import java.time.Period

/**
 * Aluno da academia.
 *
 * Um [id] igual a 0 significa que o aluno ainda não foi salvo no banco.
 */
data class Student(
    val id: Long = 0,
    val fullName: String,
    val phone: String,
    val birthDate: LocalDate,
    val email: String? = null,
    val emergencyContactName: String,
    val emergencyContactPhone: String,
    val status: StudentStatus = StudentStatus.ACTIVE,
    val joinedAt: LocalDate = LocalDate.now(),
    val notes: String? = null,
) {
    /** Idade em anos completos na data informada (por padrão, hoje). */
    fun ageOn(date: LocalDate = LocalDate.now()): Int =
        Period.between(birthDate, date).years

    /** Indica se o aluno tem menos de 18 anos na data informada (por padrão, hoje). */
    fun isMinorOn(date: LocalDate = LocalDate.now()): Boolean = ageOn(date) < 18
}