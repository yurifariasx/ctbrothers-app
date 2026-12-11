package com.yurifarias.ctbrothers.domain.repository

/** Motivos pelos quais uma operação de matrícula pode ser recusada. */
sealed class EnrollmentException(message: String) : Exception(message)

/** O aluno já tem uma matrícula em vigor; é preciso encerrá-la antes de criar outra. */
class OpenEnrollmentAlreadyExistsException(val studentId: Long) :
    EnrollmentException("O aluno $studentId já tem uma matrícula em vigor")

/** O plano informado não existe. */
class PlanNotFoundException(val planId: Long) :
    EnrollmentException("Plano $planId não encontrado")

/** O plano está desativado e não aceita novas matrículas. */
class InactivePlanException(val planId: Long) :
    EnrollmentException("O plano $planId está desativado")

/** A matrícula informada não existe. */
class EnrollmentNotFoundException(val enrollmentId: Long) :
    EnrollmentException("Matrícula $enrollmentId não encontrada")