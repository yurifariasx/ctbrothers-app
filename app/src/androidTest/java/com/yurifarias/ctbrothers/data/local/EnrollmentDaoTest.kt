package com.yurifarias.ctbrothers.data.local

import android.content.Context
import android.database.sqlite.SQLiteConstraintException
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class EnrollmentDaoTest {

    private lateinit var database: AppDatabase
    private lateinit var enrollmentDao: EnrollmentDao
    private lateinit var studentDao: StudentDao
    private lateinit var planDao: PlanDao

    @Before
    fun createDatabase() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        enrollmentDao = database.enrollmentDao()
        studentDao = database.studentDao()
        planDao = database.planDao()
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    // Executa o bloco e devolve o erro lançado (ou falha o teste se nada for lançado).
    private suspend fun captureError(block: suspend () -> Unit): Throwable {
        try {
            block()
        } catch (e: Throwable) {
            return e
        }
        throw AssertionError("Era esperado um erro, mas nada foi lançado")
    }

    // Uma matrícula precisa de aluno e plano reais (chaves estrangeiras).
    private suspend fun insertStudent(): Long = studentDao.insert(
        StudentEntity(
            fullName = "Aluno de Teste",
            phone = "51999990000",
            birthDate = LocalDate.of(2000, 6, 15),
            email = null,
            emergencyContactName = "Contato de Teste",
            emergencyContactPhone = "51988880000",
            status = "ACTIVE",
            joinedAt = LocalDate.of(2026, 1, 10),
            notes = null,
        ),
    )

    private suspend fun insertPlan(): Long = planDao.insert(
        PlanEntity(
            name = "Plano de Teste",
            priceInCents = 15_000L,
            billingMonths = 1,
            modalities = "MMA",
            isActive = true,
        ),
    )

    private fun newEnrollment(
        studentId: Long,
        planId: Long,
        startDate: LocalDate = LocalDate.of(2026, 1, 10),
        endDate: LocalDate? = null,
    ) = EnrollmentEntity(
        studentId = studentId,
        planId = planId,
        startDate = startDate,
        dueDay = 10,
        endDate = endDate,
    )

    @Test
    fun inserirMatriculaPermiteBuscarPorId() = runBlocking<Unit> {
        val studentId = insertStudent()
        val planId = insertPlan()

        val id = enrollmentDao.insert(newEnrollment(studentId, planId))

        val saved = enrollmentDao.getById(id)
        assertNotNull(saved)
        assertEquals(studentId, saved!!.studentId)
        assertEquals(planId, saved.planId)
        assertEquals(LocalDate.of(2026, 1, 10), saved.startDate)
        assertNull(saved.endDate)
    }

    @Test
    fun bancoRecusaMatriculaDeAlunoInexistente() = runBlocking<Unit> {
        val planId = insertPlan()

        val error = captureError { enrollmentDao.insert(newEnrollment(studentId = 999, planId = planId)) }

        assertTrue(error is SQLiteConstraintException)
    }

    @Test
    fun bancoRecusaMatriculaEmPlanoInexistente() = runBlocking<Unit> {
        val studentId = insertStudent()

        val error = captureError { enrollmentDao.insert(newEnrollment(studentId, planId = 999)) }

        assertTrue(error is SQLiteConstraintException)
    }

    @Test
    fun apagarAlunoApagaAsMatriculasDele() = runBlocking<Unit> {
        val studentId = insertStudent()
        val planId = insertPlan()
        val enrollmentId = enrollmentDao.insert(newEnrollment(studentId, planId))

        studentDao.deleteById(studentId)

        assertNull(enrollmentDao.getById(enrollmentId))
        // O plano não é afetado: só as matrículas do aluno somem.
        assertNotNull(planDao.getById(planId))
    }

    @Test
    fun bancoRecusaApagarPlanoComMatriculas() = runBlocking<Unit> {
        val studentId = insertStudent()
        val planId = insertPlan()
        val enrollmentId = enrollmentDao.insert(newEnrollment(studentId, planId))

        // O DAO não tem "apagar plano" de propósito; usamos SQL direto para
        // provar que o próprio banco protege os dados.
        val error = captureError {
            database.openHelper.writableDatabase.execSQL("DELETE FROM plans WHERE id = $planId")
        }

        assertTrue(error is SQLiteConstraintException)
        assertNotNull(planDao.getById(planId))
        assertNotNull(enrollmentDao.getById(enrollmentId))
    }

    @Test
    fun matriculaEmVigorEAQueNaoTemDataDeTermino() = runBlocking<Unit> {
        val studentId = insertStudent()
        val planId = insertPlan()
        enrollmentDao.insert(
            newEnrollment(studentId, planId, LocalDate.of(2026, 1, 10), LocalDate.of(2026, 3, 1)),
        )
        val openId = enrollmentDao.insert(newEnrollment(studentId, planId, LocalDate.of(2026, 3, 2)))

        val open = enrollmentDao.getOpenByStudent(studentId)

        assertEquals(openId, open!!.id)
    }

    @Test
    fun alunoSemMatriculaEmVigorDevolveNulo() = runBlocking<Unit> {
        val studentId = insertStudent()
        val planId = insertPlan()
        enrollmentDao.insert(
            newEnrollment(studentId, planId, LocalDate.of(2026, 1, 10), LocalDate.of(2026, 3, 1)),
        )

        assertNull(enrollmentDao.getOpenByStudent(studentId))
    }

    @Test
    fun historicoVemDaMatriculaMaisRecenteParaAMaisAntiga() = runBlocking<Unit> {
        val studentId = insertStudent()
        val planId = insertPlan()
        val first = enrollmentDao.insert(
            newEnrollment(studentId, planId, LocalDate.of(2026, 1, 10), LocalDate.of(2026, 3, 1)),
        )
        val second = enrollmentDao.insert(newEnrollment(studentId, planId, LocalDate.of(2026, 3, 2)))

        val ids = enrollmentDao.observeByStudent(studentId).first().map { it.id }

        assertEquals(listOf(second, first), ids)
    }
}