package com.yurifarias.ctbrothers.ui.students

import com.yurifarias.ctbrothers.domain.model.StudentStatus
import com.yurifarias.ctbrothers.domain.validation.StudentFormErrors
import com.yurifarias.ctbrothers.domain.validation.StudentFormInput

/** Tudo o que a tela do formulário precisa para se desenhar. */
data class StudentFormUiState(
    /** Verdadeiro quando está editando um aluno existente. */
    val isEditing: Boolean = false,
    /** Verdadeiro enquanto o aluno a ser editado é carregado do banco. */
    val isLoading: Boolean = false,
    /** Verdadeiro enquanto o aluno está sendo gravado. */
    val isSaving: Boolean = false,
    /** O que o usuário digitou até agora. */
    val input: StudentFormInput = StudentFormInput(
        fullName = "",
        phone = "",
        birthDate = null,
        email = "",
        emergencyContactName = "",
        emergencyContactPhone = "",
    ),
    val status: StudentStatus = StudentStatus.ACTIVE,
    /** Erro de cada campo. Só é preenchido depois da primeira tentativa de salvar. */
    val errors: StudentFormErrors = StudentFormErrors(),
    /** Vira verdadeiro na primeira tentativa de salvar; a partir daí os erros acompanham a digitação. */
    val showErrors: Boolean = false,
)

/** Coisas que acontecem uma única vez e a tela precisa reagir (fechar, avisar). */
sealed interface StudentFormEvent {
    /** O aluno foi gravado: a tela pode fechar. */
    data object Saved : StudentFormEvent

    /** Houve um erro ao gravar no banco. */
    data object SaveFailed : StudentFormEvent

    /** O id recebido não existe mais no banco. */
    data object StudentNotFound : StudentFormEvent
}