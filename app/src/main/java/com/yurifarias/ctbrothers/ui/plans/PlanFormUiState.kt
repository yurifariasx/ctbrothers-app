package com.yurifarias.ctbrothers.ui.plans

import com.yurifarias.ctbrothers.domain.validation.PlanFormErrors
import com.yurifarias.ctbrothers.domain.validation.PlanFormInput

/** Tudo o que a tela do formulário de plano precisa para se desenhar. */
data class PlanFormUiState(
    /** Verdadeiro quando está editando um plano existente. */
    val isEditing: Boolean = false,
    /** Verdadeiro enquanto o plano a ser editado é carregado do banco. */
    val isLoading: Boolean = false,
    /** Verdadeiro enquanto o plano está sendo gravado. */
    val isSaving: Boolean = false,
    /** O que o usuário digitou até agora. */
    val input: PlanFormInput = PlanFormInput(),
    /** Erro de cada campo. Só é preenchido depois da primeira tentativa de salvar. */
    val errors: PlanFormErrors = PlanFormErrors(),
    /** Vira verdadeiro na primeira tentativa de salvar; a partir daí os erros acompanham a digitação. */
    val showErrors: Boolean = false,
)

/** Coisas que acontecem uma única vez e a tela precisa reagir (fechar, avisar). */
sealed interface PlanFormEvent {
    /** O plano foi gravado: a tela pode fechar. */
    data object Saved : PlanFormEvent

    /** Houve um erro ao gravar no banco. */
    data object SaveFailed : PlanFormEvent

    /** O id recebido não existe mais no banco. */
    data object PlanNotFound : PlanFormEvent
}