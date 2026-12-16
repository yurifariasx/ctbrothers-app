package com.yurifarias.ctbrothers.ui.enrollment

import com.yurifarias.ctbrothers.domain.model.Enrollment
import com.yurifarias.ctbrothers.domain.model.Plan
import java.time.LocalDate

/** Tudo o que a tela de matrícula precisa para se desenhar. */
data class EnrollmentUiState(
    /** Verdadeiro até o aluno ser carregado do banco. */
    val isLoading: Boolean = true,
    val studentName: String = "",
    /** Matrícula em vigor do aluno, ou nulo se ele não tiver nenhuma. */
    val openEnrollment: Enrollment? = null,
    /** Plano da matrícula em vigor (mesmo que ele tenha sido desativado depois). */
    val openPlan: Plan? = null,
    /** Planos que podem receber novas matrículas. */
    val activePlans: List<Plan> = emptyList(),
    // Campos do formulário de nova matrícula.
    val selectedPlanId: Long? = null,
    val startDate: LocalDate = LocalDate.now(),
    val dueDay: Int = 1,
    /** Verdadeiro enquanto uma matrícula está sendo criada ou encerrada. */
    val isSaving: Boolean = false,
)

/** Coisas que acontecem uma única vez e a tela precisa reagir (avisar, fechar). */
sealed interface EnrollmentEvent {
    /** A matrícula foi criada. */
    data object Enrolled : EnrollmentEvent

    /** A matrícula foi encerrada. */
    data object Ended : EnrollmentEvent

    /** O usuário tentou matricular sem escolher um plano. */
    data object PlanNotChosen : EnrollmentEvent

    /** O aluno já tem uma matrícula em vigor. */
    data object AlreadyEnrolled : EnrollmentEvent

    /** O plano foi desativado ou não existe mais. */
    data object PlanUnavailable : EnrollmentEvent

    /** A matrícula começa depois de hoje, então não pode ser encerrada hoje. */
    data object EndBeforeStart : EnrollmentEvent

    /** Erro inesperado ao gravar. */
    data object Failed : EnrollmentEvent

    /** O id do aluno recebido não existe mais no banco. */
    data object StudentNotFound : EnrollmentEvent
}