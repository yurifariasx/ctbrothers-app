package com.yurifarias.ctbrothers.ui.enrollment

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yurifarias.ctbrothers.domain.model.Enrollment
import com.yurifarias.ctbrothers.domain.model.Student
import com.yurifarias.ctbrothers.domain.repository.EnrollmentRepository
import com.yurifarias.ctbrothers.domain.repository.InactivePlanException
import com.yurifarias.ctbrothers.domain.repository.OpenEnrollmentAlreadyExistsException
import com.yurifarias.ctbrothers.domain.repository.PlanNotFoundException
import com.yurifarias.ctbrothers.domain.repository.PlanRepository
import com.yurifarias.ctbrothers.domain.repository.StudentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Cuida da matrícula de um aluno: ver a atual, matricular em um plano e encerrar. */
@HiltViewModel
class EnrollmentViewModel @Inject constructor(
    studentRepository: StudentRepository,
    planRepository: PlanRepository,
    private val enrollmentRepository: EnrollmentRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    // Id do aluno vindo da navegação.
    private val studentId: Long = savedStateHandle.get<Long>(STUDENT_ID_KEY) ?: 0L

    // O que o usuário preencheu no formulário de nova matrícula.
    private data class EnrollmentForm(
        val selectedPlanId: Long?,
        val startDate: LocalDate,
        val dueDay: Int,
    )

    private val student = MutableStateFlow<Student?>(null)
    private val form = MutableStateFlow(initialForm())
    private val isSaving = MutableStateFlow(false)

    // Canal de eventos únicos: cada evento é entregue uma vez só.
    private val _events = Channel<EnrollmentEvent>(Channel.BUFFERED)
    val events: Flow<EnrollmentEvent> = _events.receiveAsFlow()

    /**
     * Junta as cinco fontes em um estado só. Se uma matrícula for criada ou
     * encerrada, a tela se atualiza sozinha, sem recarregar nada.
     */
    val uiState: StateFlow<EnrollmentUiState> = combine(
        enrollmentRepository.observeEnrollments(studentId),
        planRepository.observePlans(),
        student,
        form,
        isSaving,
    ) { enrollments, plans, loadedStudent, formState, saving ->
        val open = enrollments.firstOrNull { it.isOpen }
        EnrollmentUiState(
            isLoading = loadedStudent == null,
            studentName = loadedStudent?.fullName.orEmpty(),
            openEnrollment = open,
            openPlan = open?.let { enrollment -> plans.firstOrNull { it.id == enrollment.planId } },
            activePlans = plans.filter { it.isActive },
            selectedPlanId = formState.selectedPlanId,
            startDate = formState.startDate,
            dueDay = formState.dueDay,
            isSaving = saving,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = EnrollmentUiState(),
    )

    init {
        viewModelScope.launch {
            val loaded = studentRepository.getStudent(studentId)
            if (loaded == null) {
                _events.send(EnrollmentEvent.StudentNotFound)
            } else {
                student.value = loaded
            }
        }
    }

    fun onPlanSelected(planId: Long) = form.update { it.copy(selectedPlanId = planId) }

    fun onStartDateChange(date: LocalDate) = form.update { it.copy(startDate = date) }

    fun onDueDayChange(day: Int) = form.update { it.copy(dueDay = day) }

    /** Matricula o aluno no plano escolhido. As regras ficam no repositório. */
    fun onEnrollClick() {
        // Ignora cliques repetidos enquanto uma operação está em andamento.
        if (isSaving.value) return

        val current = form.value
        val planId = current.selectedPlanId
        if (planId == null) {
            viewModelScope.launch { _events.send(EnrollmentEvent.PlanNotChosen) }
            return
        }

        isSaving.value = true
        viewModelScope.launch {
            try {
                enrollmentRepository.enroll(studentId, planId, current.startDate, current.dueDay)
                // Limpa a escolha do plano para a próxima matrícula.
                form.update { it.copy(selectedPlanId = null) }
                _events.send(EnrollmentEvent.Enrolled)
            } catch (e: CancellationException) {
                // Cancelamento não é erro: precisa continuar subindo.
                throw e
            } catch (e: OpenEnrollmentAlreadyExistsException) {
                _events.send(EnrollmentEvent.AlreadyEnrolled)
            } catch (e: InactivePlanException) {
                _events.send(EnrollmentEvent.PlanUnavailable)
            } catch (e: PlanNotFoundException) {
                _events.send(EnrollmentEvent.PlanUnavailable)
            } catch (e: Exception) {
                _events.send(EnrollmentEvent.Failed)
            } finally {
                isSaving.value = false
            }
        }
    }

    /** Encerra hoje a matrícula em vigor do aluno (a tela já pediu a confirmação). */
    fun onEndEnrollmentConfirmed() {
        if (isSaving.value) return

        isSaving.value = true
        viewModelScope.launch {
            try {
                // Busca a matrícula na hora, em vez de confiar no que a tela mostra.
                val open = enrollmentRepository.getOpenEnrollment(studentId)
                if (open != null) {
                    enrollmentRepository.endEnrollment(open.id, LocalDate.now())
                }
                _events.send(EnrollmentEvent.Ended)
            } catch (e: CancellationException) {
                throw e
            } catch (e: IllegalArgumentException) {
                // O repositório recusa um término anterior ao início da matrícula.
                _events.send(EnrollmentEvent.EndBeforeStart)
            } catch (e: Exception) {
                _events.send(EnrollmentEvent.Failed)
            } finally {
                isSaving.value = false
            }
        }
    }

    // Começa com a data de hoje e o vencimento no mesmo dia do mês (no máximo 28).
    private fun initialForm(): EnrollmentForm {
        val today = LocalDate.now()
        return EnrollmentForm(
            selectedPlanId = null,
            startDate = today,
            dueDay = minOf(today.dayOfMonth, Enrollment.DUE_DAY_RANGE.last),
        )
    }

    companion object {
        /** Nome do argumento de navegação com o id do aluno (a tela usará o mesmo nome). */
        const val STUDENT_ID_KEY = "studentId"
    }
}