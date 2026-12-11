package com.yurifarias.ctbrothers.data.repository

import com.yurifarias.ctbrothers.data.local.EnrollmentDao
import com.yurifarias.ctbrothers.data.local.PlanDao
import com.yurifarias.ctbrothers.data.local.TransactionRunner
import com.yurifarias.ctbrothers.data.local.toDomain
import com.yurifarias.ctbrothers.data.local.toEntity
import com.yurifarias.ctbrothers.domain.model.Enrollment
import com.yurifarias.ctbrothers.domain.repository.EnrollmentNotFoundException
import com.yurifarias.ctbrothers.domain.repository.EnrollmentRepository
import com.yurifarias.ctbrothers.domain.repository.InactivePlanException
import com.yurifarias.ctbrothers.domain.repository.OpenEnrollmentAlreadyExistsException
import com.yurifarias.ctbrothers.domain.repository.PlanNotFoundException
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Implementação do [EnrollmentRepository] que guarda os dados no Room. */
@Singleton
class EnrollmentRepositoryImpl @Inject constructor(
    private val enrollmentDao: EnrollmentDao,
    private val planDao: PlanDao,
    private val transactionRunner: TransactionRunner,
) : EnrollmentRepository {

    override fun observeEnrollments(studentId: Long): Flow<List<Enrollment>> =
        enrollmentDao.observeByStudent(studentId).map { list -> list.map { it.toDomain() } }

    override suspend fun getOpenEnrollment(studentId: Long): Enrollment? =
        enrollmentDao.getOpenByStudent(studentId)?.toDomain()

    override suspend fun enroll(
        studentId: Long,
        planId: Long,
        startDate: LocalDate,
        dueDay: Int,
    ): Long {
        // Montar o objeto já valida o dia de vencimento, antes de abrir a transação.
        val enrollment = Enrollment(
            studentId = studentId,
            planId = planId,
            startDate = startDate,
            dueDay = dueDay,
        )

        // Conferir e gravar acontecem na mesma transação. Assim, duas chamadas
        // quase simultâneas não conseguem criar duas matrículas em vigor.
        return transactionRunner.inTransaction {
            val plan = planDao.getById(planId) ?: throw PlanNotFoundException(planId)
            if (!plan.isActive) throw InactivePlanException(planId)
            if (enrollmentDao.getOpenByStudent(studentId) != null) {
                throw OpenEnrollmentAlreadyExistsException(studentId)
            }
            enrollmentDao.insert(enrollment.toEntity())
        }
    }

    override suspend fun endEnrollment(enrollmentId: Long, endDate: LocalDate) {
        transactionRunner.inTransaction {
            val current = enrollmentDao.getById(enrollmentId)
                ?: throw EnrollmentNotFoundException(enrollmentId)

            // O copy passa pela validação de Enrollment: o término não pode ser antes do início.
            val ended = current.toDomain().copy(endDate = endDate)
            enrollmentDao.update(ended.toEntity())
        }
    }
}