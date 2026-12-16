package com.yurifarias.ctbrothers.ui.enrollment

import androidx.lifecycle.SavedStateHandle
import com.yurifarias.ctbrothers.data.repository.EnrollmentRepositoryImpl
import com.yurifarias.ctbrothers.data.repository.FakeEnrollmentDao
import com.yurifarias.ctbrothers.data.repository.FakePlanDao
import com.yurifarias.ctbrothers.data.repository.FakeStudentDao
import com.yurifarias.ctbrothers.data.repository.FakeTransactionRunner
import com.yurifarias.ctbrothers.data.repository.PlanRepositoryImpl
import com.yurifarias.ctbrothers.data.repository.StudentRepositoryImpl
import com.yurifarias.ctbrothers.domain.model.Modality
import com.yurifarias.ctbrothers.domain.model.Plan
import com.yurifarias.ctbrothers.domain.model.Student
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class EnrollmentViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()

    // Repositórios reais com DAOs falsos em memória. O repositório de planos e o
    // de matrículas precisam enxergar o MESMO DAO falso de planos.
    private val planDao = FakePlanDao()
    private val studentRepository = StudentRepositoryImpl(FakeStudentDao())
    private val planRepository = PlanRepositoryImpl(planDao)
    private val enrollmentRepository = EnrollmentRepositoryImpl(
        enrollmentDao = FakeEnrollmentDao(),
        planDao = planDao,
        transactionRunner = FakeTransactionRunner(),
    )

    // Troca a thread principal do Android por uma de teste.
    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private suspend fun addStudent(): Long = studentRepository.addStudent(
        Student(
            fullName = "Aluno de Teste",
            phone = "51999990000",
            birthDate = LocalDate.of(2000, 6, 15),
            emergencyContactName = "Contato de Teste",
            emergencyContactPhone = "51988880000",
            joinedAt = LocalDate.of(2026, 1, 10),
        ),
    )

    private suspend fun addPlan(name: String = "Plano de Teste", isActive: Boolean = true): Long =
        planRepository.addPlan(
            Plan(
                name = name,
                priceInCents = 15_000L,
                modalities = setOf(Modality.MMA),
                isActive = isActive,
            ),
        )

    // Cria o ViewModel já "observado": o estado só é calculado enquanto alguém observa.
    private fun TestScope.createViewModel(studentId: Long): EnrollmentViewModel {
        val viewModel = EnrollmentViewModel(
            studentRepository,
            planRepository,
            enrollmentRepository,
            SavedStateHandle(mapOf(EnrollmentViewModel.STUDENT_ID_KEY to studentId)),
        )
        backgroundScope.launch(dispatcher) { viewModel.uiState.collect {} }
        return viewModel
    }

    @Test
    fun `carrega o nome do aluno e termina o carregamento`() = runTest {
        val viewModel = createViewModel(addStudent())

        val state = viewModel.uiState.value

        assertFalse(state.isLoading)
        assertEquals("Aluno de Teste", state.studentName)
        assertNull(state.openEnrollment)
    }

    @Test
    fun `aluno inexistente avisa que nao foi encontrado`() = runTest {
        val viewModel = createViewModel(studentId = 999)

        assertEquals(EnrollmentEvent.StudentNotFound, viewModel.events.first())
    }

    @Test
    fun `so planos ativos podem ser escolhidos`() = runTest {
        addPlan("Ativo")
        addPlan("Desativado", isActive = false)
        val viewModel = createViewModel(addStudent())

        val names = viewModel.uiState.value.activePlans.map { it.name }

        assertEquals(listOf("Ativo"), names)
    }

    @Test
    fun `matricular sem escolher plano avisa e nao grava`() = runTest {
        val studentId = addStudent()
        val viewModel = createViewModel(studentId)

        viewModel.onEnrollClick()

        assertEquals(EnrollmentEvent.PlanNotChosen, viewModel.events.first())
        assertNull(enrollmentRepository.getOpenEnrollment(studentId))
    }

    @Test
    fun `matricular cria a matricula com plano data e vencimento escolhidos`() = runTest {
        val planId = addPlan("Mensal")
        val viewModel = createViewModel(addStudent())

        viewModel.onPlanSelected(planId)
        viewModel.onStartDateChange(LocalDate.of(2026, 1, 10))
        viewModel.onDueDayChange(15)
        viewModel.onEnrollClick()

        assertEquals(EnrollmentEvent.Enrolled, viewModel.events.first())
        val state = viewModel.uiState.value
        val open = state.openEnrollment
        assertNotNull(open)
        assertEquals(15, open!!.dueDay)
        assertEquals(LocalDate.of(2026, 1, 10), open.startDate)
        assertEquals("Mensal", state.openPlan?.name)
    }

    @Test
    fun `depois de matricular a escolha do plano e limpa`() = runTest {
        val planId = addPlan()
        val viewModel = createViewModel(addStudent())
        viewModel.onPlanSelected(planId)

        viewModel.onEnrollClick()

        assertNull(viewModel.uiState.value.selectedPlanId)
    }

    @Test
    fun `aluno ja matriculado nao pode se matricular de novo`() = runTest {
        val studentId = addStudent()
        val planId = addPlan()
        val viewModel = createViewModel(studentId)
        viewModel.onPlanSelected(planId)
        viewModel.onEnrollClick()
        assertEquals(EnrollmentEvent.Enrolled, viewModel.events.first())

        viewModel.onPlanSelected(planId)
        viewModel.onEnrollClick()

        assertEquals(EnrollmentEvent.AlreadyEnrolled, viewModel.events.first())
        // Continua existindo uma única matrícula.
        assertEquals(1, enrollmentRepository.observeEnrollments(studentId).first().size)
    }

    @Test
    fun `plano desativado antes de matricular e recusado`() = runTest {
        val studentId = addStudent()
        val planId = addPlan()
        val viewModel = createViewModel(studentId)
        viewModel.onPlanSelected(planId)
        // Alguém desativa o plano depois de o usuário escolhê-lo.
        planRepository.updatePlan(planRepository.getPlan(planId)!!.copy(isActive = false))

        viewModel.onEnrollClick()

        assertEquals(EnrollmentEvent.PlanUnavailable, viewModel.events.first())
        assertNull(enrollmentRepository.getOpenEnrollment(studentId))
    }

    @Test
    fun `encerrar define o termino de hoje`() = runTest {
        val studentId = addStudent()
        val planId = addPlan()
        val viewModel = createViewModel(studentId)
        viewModel.onPlanSelected(planId)
        viewModel.onStartDateChange(LocalDate.now().minusDays(10))
        viewModel.onEnrollClick()
        assertEquals(EnrollmentEvent.Enrolled, viewModel.events.first())

        viewModel.onEndEnrollmentConfirmed()

        assertEquals(EnrollmentEvent.Ended, viewModel.events.first())
        assertNull(viewModel.uiState.value.openEnrollment)
        val ended = enrollmentRepository.observeEnrollments(studentId).first().single()
        assertEquals(LocalDate.now(), ended.endDate)
    }

    @Test
    fun `matricula que comeca no futuro nao pode ser encerrada hoje`() = runTest {
        val planId = addPlan()
        val viewModel = createViewModel(addStudent())
        viewModel.onPlanSelected(planId)
        viewModel.onStartDateChange(LocalDate.now().plusDays(5))
        viewModel.onEnrollClick()
        assertEquals(EnrollmentEvent.Enrolled, viewModel.events.first())

        viewModel.onEndEnrollmentConfirmed()

        assertEquals(EnrollmentEvent.EndBeforeStart, viewModel.events.first())
        // A matrícula continua em vigor.
        assertNotNull(viewModel.uiState.value.openEnrollment)
    }

    @Test
    fun `depois de encerrar o aluno pode se matricular de novo`() = runTest {
        val planId = addPlan()
        val viewModel = createViewModel(addStudent())
        viewModel.onPlanSelected(planId)
        viewModel.onStartDateChange(LocalDate.now().minusDays(10))
        viewModel.onEnrollClick()
        assertEquals(EnrollmentEvent.Enrolled, viewModel.events.first())
        viewModel.onEndEnrollmentConfirmed()
        assertEquals(EnrollmentEvent.Ended, viewModel.events.first())

        viewModel.onPlanSelected(planId)
        viewModel.onEnrollClick()

        assertEquals(EnrollmentEvent.Enrolled, viewModel.events.first())
        assertTrue(viewModel.uiState.value.openEnrollment!!.isOpen)
    }
}