package com.yurifarias.ctbrothers.data.repository

import com.yurifarias.ctbrothers.data.local.PlanEntity
import com.yurifarias.ctbrothers.domain.repository.EnrollmentNotFoundException
import com.yurifarias.ctbrothers.domain.repository.InactivePlanException
import com.yurifarias.ctbrothers.domain.repository.OpenEnrollmentAlreadyExistsException
import com.yurifarias.ctbrothers.domain.repository.PlanNotFoundException
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EnrollmentRepositoryImplTest {

    // O repositório e o teste precisam enxergar o MESMO DAO falso de planos.
    private val planDao = FakePlanDao()
    private val transactionRunner = FakeTransactionRunner()
    private val repository = EnrollmentRepositoryImpl(
        enrollmentDao = FakeEnrollmentDao(),
        planDao = planDao,
        transactionRunner = transactionRunner,
    )

    private val startDate = LocalDate.of(2026, 1, 10)

    // Cria um plano no DAO falso e devolve o id dele.
    private suspend fun addPlan(isActive: Boolean = true): Long = planDao.insert(
        PlanEntity(
            name = "Plano de Teste",
            priceInCents = 15_000L,
            billingMonths = 1,
            modalities = "MMA",
            isActive = isActive,
        ),
    )

    // Executa o bloco e devolve o erro lançado (ou falha o teste se nada for lançado).
    private suspend fun captureError(block: suspend () -> Unit): Throwable {
        try {
            block()
        } catch (e: Throwable) {
            return e
        }
        throw AssertionError("Era esperado um erro, mas nada foi lançado")
    }

    @Test
    fun `matricular cria uma matricula em vigor`() = runBlocking<Unit> {
        val planId = addPlan()

        val id = repository.enroll(studentId = 1, planId = planId, startDate = startDate, dueDay = 10)

        val open = repository.getOpenEnrollment(1)
        assertEquals(id, open!!.id)
        assertEquals(planId, open.planId)
        assertEquals(startDate, open.startDate)
        assertEquals(10, open.dueDay)
        assertTrue(open.isOpen)
    }

    @Test
    fun `matricular roda dentro de uma transacao`() = runBlocking<Unit> {
        val planId = addPlan()

        repository.enroll(1, planId, startDate, 10)

        assertEquals(1, transactionRunner.runCount)
    }

    @Test
    fun `aluno com matricula em vigor nao pode ser matriculado de novo`() = runBlocking<Unit> {
        val planId = addPlan()
        repository.enroll(1, planId, startDate, 10)

        val error = captureError { repository.enroll(1, planId, startDate.plusDays(5), 15) }

        assertTrue(error is OpenEnrollmentAlreadyExistsException)
        // Continua existindo uma única matrícula.
        assertEquals(1, repository.observeEnrollments(1).first().size)
    }

    @Test
    fun `depois de encerrar a matricula o aluno pode se matricular de novo`() = runBlocking<Unit> {
        val planId = addPlan()
        val firstId = repository.enroll(1, planId, startDate, 10)
        repository.endEnrollment(firstId, LocalDate.of(2026, 3, 1))

        val secondId = repository.enroll(1, planId, LocalDate.of(2026, 3, 2), 10)

        assertEquals(secondId, repository.getOpenEnrollment(1)!!.id)
    }

    @Test
    fun `alunos diferentes tem matriculas independentes`() = runBlocking<Unit> {
        val planId = addPlan()

        repository.enroll(1, planId, startDate, 10)
        repository.enroll(2, planId, startDate, 20)

        assertEquals(10, repository.getOpenEnrollment(1)!!.dueDay)
        assertEquals(20, repository.getOpenEnrollment(2)!!.dueDay)
    }

    @Test
    fun `plano desativado recusa novas matriculas`() = runBlocking<Unit> {
        val planId = addPlan(isActive = false)

        val error = captureError { repository.enroll(1, planId, startDate, 10) }

        assertTrue(error is InactivePlanException)
        assertNull(repository.getOpenEnrollment(1))
    }

    @Test
    fun `plano inexistente e recusado`() = runBlocking<Unit> {
        val error = captureError { repository.enroll(1, planId = 999, startDate = startDate, dueDay = 10) }

        assertTrue(error is PlanNotFoundException)
    }

    @Test
    fun `dia de vencimento invalido e recusado`() = runBlocking<Unit> {
        val planId = addPlan()

        val error = captureError { repository.enroll(1, planId, startDate, dueDay = 30) }

        assertTrue(error is IllegalArgumentException)
        assertNull(repository.getOpenEnrollment(1))
    }

    @Test
    fun `encerrar define a data de termino`() = runBlocking<Unit> {
        val planId = addPlan()
        val id = repository.enroll(1, planId, startDate, 10)

        repository.endEnrollment(id, LocalDate.of(2026, 6, 30))

        assertNull(repository.getOpenEnrollment(1))
        val ended = repository.observeEnrollments(1).first().single()
        assertEquals(LocalDate.of(2026, 6, 30), ended.endDate)
    }

    @Test
    fun `encerrar antes do inicio e recusado e mantem a matricula em vigor`() = runBlocking<Unit> {
        val planId = addPlan()
        val id = repository.enroll(1, planId, startDate, 10)

        val error = captureError { repository.endEnrollment(id, startDate.minusDays(1)) }

        assertTrue(error is IllegalArgumentException)
        assertNotNull(repository.getOpenEnrollment(1))
    }

    @Test
    fun `encerrar matricula inexistente e recusado`() = runBlocking<Unit> {
        val error = captureError { repository.endEnrollment(999, LocalDate.of(2026, 6, 30)) }

        assertTrue(error is EnrollmentNotFoundException)
    }

    @Test
    fun `historico vem da matricula mais recente para a mais antiga`() = runBlocking<Unit> {
        val planId = addPlan()
        val first = repository.enroll(1, planId, startDate, 10)
        repository.endEnrollment(first, LocalDate.of(2026, 3, 1))
        val second = repository.enroll(1, planId, LocalDate.of(2026, 3, 2), 10)

        val ids = repository.observeEnrollments(1).first().map { it.id }

        assertEquals(listOf(second, first), ids)
    }
}