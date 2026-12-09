package com.yurifarias.ctbrothers.domain.validation

import com.yurifarias.ctbrothers.util.onlyDigits
import java.time.LocalDate

/** Regras de validação do formulário de aluno. */
object StudentValidator {

    private const val MIN_NAME_LENGTH = 3
    private const val MAX_AGE_YEARS = 100L

    // Telefone brasileiro: DDD (2 dígitos) + 8 ou 9 dígitos.
    private val PHONE_DIGITS = 10..11

    // Formato simples: algo@algo.algo, sem espaços.
    private val EMAIL_REGEX = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

    /**
     * Valida todos os campos de uma vez. A [today] existe para os testes
     * poderem usar uma data fixa.
     */
    fun validate(
        input: StudentFormInput,
        today: LocalDate = LocalDate.now(),
    ): StudentFormErrors = StudentFormErrors(
        fullName = validateName(input.fullName),
        phone = validatePhone(input.phone),
        birthDate = validateBirthDate(input.birthDate, today),
        email = validateEmail(input.email),
        emergencyContactName = validateName(input.emergencyContactName),
        emergencyContactPhone = validatePhone(input.emergencyContactPhone),
    )

    private fun validateName(name: String): FieldError? = when {
        name.isBlank() -> FieldError.REQUIRED
        name.trim().length < MIN_NAME_LENGTH -> FieldError.NAME_TOO_SHORT
        else -> null
    }

    private fun validatePhone(phone: String): FieldError? = when {
        phone.isBlank() -> FieldError.REQUIRED
        phone.onlyDigits().length !in PHONE_DIGITS -> FieldError.INVALID_PHONE
        else -> null
    }

    private fun validateBirthDate(date: LocalDate?, today: LocalDate): FieldError? = when {
        date == null -> FieldError.REQUIRED
        date.isAfter(today) -> FieldError.FUTURE_DATE
        date.isBefore(today.minusYears(MAX_AGE_YEARS)) -> FieldError.TOO_OLD
        else -> null
    }

    // O e-mail é opcional: vazio é válido.
    private fun validateEmail(email: String): FieldError? = when {
        email.isBlank() -> null
        !EMAIL_REGEX.matches(email.trim()) -> FieldError.INVALID_EMAIL
        else -> null
    }
}