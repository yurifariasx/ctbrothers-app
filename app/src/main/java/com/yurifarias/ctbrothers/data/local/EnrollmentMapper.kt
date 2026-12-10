package com.yurifarias.ctbrothers.data.local

import com.yurifarias.ctbrothers.domain.model.Enrollment

/** Converte a linha do banco no modelo de domínio. */
fun EnrollmentEntity.toDomain(): Enrollment = Enrollment(
    id = id,
    studentId = studentId,
    planId = planId,
    startDate = startDate,
    dueDay = dueDay,
    endDate = endDate,
)

/** Converte o modelo de domínio na linha a gravar. */
fun Enrollment.toEntity(): EnrollmentEntity = EnrollmentEntity(
    id = id,
    studentId = studentId,
    planId = planId,
    startDate = startDate,
    dueDay = dueDay,
    endDate = endDate,
)