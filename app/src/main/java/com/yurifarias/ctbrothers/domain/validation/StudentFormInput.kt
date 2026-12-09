package com.yurifarias.ctbrothers.domain.validation

import java.time.LocalDate

/** Dados digitados no formulário, ainda sem validar (por isso tudo é texto). */
data class StudentFormInput(
    val fullName: String,
    val phone: String,
    // Nulo enquanto o usuário não escolheu a data.
    val birthDate: LocalDate?,
    val email: String,
    val emergencyContactName: String,
    val emergencyContactPhone: String,
)

/** Motivos pelos quais um campo pode ser recusado. */
enum class FieldError {
    /** Campo obrigatório vazio. */
    REQUIRED,

    /** Nome com menos letras que o mínimo. */
    NAME_TOO_SHORT,

    /** Telefone sem 10 ou 11 dígitos. */
    INVALID_PHONE,

    /** E-mail fora do formato nome@dominio.com. */
    INVALID_EMAIL,

    /** Data de nascimento no futuro. */
    FUTURE_DATE,

    /** Data de nascimento de mais de 100 anos atrás. */
    TOO_OLD,
}

/** Erro de cada campo; nulo significa que o campo está válido. */
data class StudentFormErrors(
    val fullName: FieldError? = null,
    val phone: FieldError? = null,
    val birthDate: FieldError? = null,
    val email: FieldError? = null,
    val emergencyContactName: FieldError? = null,
    val emergencyContactPhone: FieldError? = null,
) {
    /** Verdadeiro se pelo menos um campo tem erro. */
    val hasErrors: Boolean
        get() = listOf(
            fullName,
            phone,
            birthDate,
            email,
            emergencyContactName,
            emergencyContactPhone,
        ).any { it != null }
}