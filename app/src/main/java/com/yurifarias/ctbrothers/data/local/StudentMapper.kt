package com.yurifarias.ctbrothers.data.local

import com.yurifarias.ctbrothers.domain.model.Student
import com.yurifarias.ctbrothers.domain.model.StudentStatus

/** Converte a linha do banco no modelo de domínio usado pelo app. */
fun StudentEntity.toDomain(): Student = Student(
    id = id,
    fullName = fullName,
    phone = phone,
    birthDate = birthDate,
    email = email,
    emergencyContactName = emergencyContactName,
    emergencyContactPhone = emergencyContactPhone,
    status = StudentStatus.valueOf(status),
    joinedAt = joinedAt,
    notes = notes,
)

/** Converte o modelo de domínio na linha que será gravada no banco. */
fun Student.toEntity(): StudentEntity = StudentEntity(
    id = id,
    fullName = fullName,
    phone = phone,
    birthDate = birthDate,
    email = email,
    emergencyContactName = emergencyContactName,
    emergencyContactPhone = emergencyContactPhone,
    status = status.name,
    joinedAt = joinedAt,
    notes = notes,
)