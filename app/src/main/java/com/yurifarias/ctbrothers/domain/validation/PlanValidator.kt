package com.yurifarias.ctbrothers.domain.validation

import com.yurifarias.ctbrothers.util.toCentsOrNull

/** Regras de validação do formulário de plano. */
object PlanValidator {

    private const val MIN_NAME_LENGTH = 3

    /** Valida todos os campos de uma vez, para o usuário ver todos os erros juntos. */
    fun validate(input: PlanFormInput): PlanFormErrors = PlanFormErrors(
        name = validateName(input.name),
        price = validatePrice(input.price),
        modalities = if (input.modalities.isEmpty()) PlanFieldError.NO_MODALITY else null,
    )

    private fun validateName(name: String): PlanFieldError? = when {
        name.isBlank() -> PlanFieldError.REQUIRED
        name.trim().length < MIN_NAME_LENGTH -> PlanFieldError.NAME_TOO_SHORT
        else -> null
    }

    private fun validatePrice(price: String): PlanFieldError? = when {
        price.isBlank() -> PlanFieldError.REQUIRED
        price.toCentsOrNull() == null -> PlanFieldError.INVALID_PRICE
        else -> null
    }
}