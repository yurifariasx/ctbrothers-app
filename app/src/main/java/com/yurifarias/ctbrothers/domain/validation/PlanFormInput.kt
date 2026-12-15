package com.yurifarias.ctbrothers.domain.validation

import com.yurifarias.ctbrothers.domain.model.Modality

/** Dados digitados no formulário de plano, ainda sem validar. */
data class PlanFormInput(
    val name: String = "",
    /** Valor em reais como o usuário digitou (ex.: "150,00"). */
    val price: String = "",
    val billingMonths: Int = 1,
    val modalities: Set<Modality> = emptySet(),
    val isActive: Boolean = true,
) {
    companion object {
        /** Períodos de cobrança oferecidos: mensal, trimestral, semestral e anual. */
        val BILLING_MONTHS_OPTIONS = listOf(1, 3, 6, 12)
    }
}

/** Motivos pelos quais um campo do plano pode ser recusado. */
enum class PlanFieldError {
    /** Campo obrigatório vazio. */
    REQUIRED,

    /** Nome com menos letras que o mínimo. */
    NAME_TOO_SHORT,

    /** Valor que não é um dinheiro válido. */
    INVALID_PRICE,

    /** Nenhuma modalidade escolhida. */
    NO_MODALITY,
}

/** Erro de cada campo; nulo significa que o campo está válido. */
data class PlanFormErrors(
    val name: PlanFieldError? = null,
    val price: PlanFieldError? = null,
    val modalities: PlanFieldError? = null,
) {
    /** Verdadeiro se pelo menos um campo tem erro. */
    val hasErrors: Boolean
        get() = listOf(name, price, modalities).any { it != null }
}