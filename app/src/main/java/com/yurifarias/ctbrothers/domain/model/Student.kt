package com.yurifarias.ctbrothers.domain.model

import java.time.LocalDate
import java.time.Period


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

    fun ageOn(date: LocalDate = LocalDate.now()): Int =
        Period.between(birthDate, date).years


    fun isMinorOn(date: LocalDate = LocalDate.now()): Boolean = ageOn(date) < 18
}