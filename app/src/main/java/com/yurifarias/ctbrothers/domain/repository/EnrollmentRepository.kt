package com.yurifarias.ctbrothers.domain.repository

import com.yurifarias.ctbrothers.domain.model.Enrollment
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

/** Contrato de acesso às matrículas dos alunos. */
interface EnrollmentRepository {

    /** Histórico de matrículas do aluno, da mais recente para a mais antiga. */
    fun observeEnrollments(studentId: Long): Flow<List<Enrollment>>

    /** Matrícula em vigor do aluno, ou null se ele não tiver nenhuma. */
    suspend fun getOpenEnrollment(studentId: Long): Enrollment?

    /**
     * Matricula o aluno em um plano e devolve o id da matrícula.
     *
     * @throws PlanNotFoundException se o plano não existir.
     * @throws InactivePlanException se o plano estiver desativado.
     * @throws OpenEnrollmentAlreadyExistsException se o aluno já tiver matrícula em vigor.
     * @throws IllegalArgumentException se o dia de vencimento não estiver entre 1 e 28.
     */
    suspend fun enroll(studentId: Long, planId: Long, startDate: LocalDate, dueDay: Int): Long

    /**
     * Encerra a matrícula na data informada.
     *
     * @throws EnrollmentNotFoundException se a matrícula não existir.
     * @throws IllegalArgumentException se a data for anterior ao início da matrícula.
     */
    suspend fun endEnrollment(enrollmentId: Long, endDate: LocalDate)
}