package com.yurifarias.ctbrothers.domain.model

/**
 * Plano oferecido pela academia (ex.: "Mensal - todas as modalidades").
 *
 * Um [id] igual a 0 significa que o plano ainda não foi salvo no banco.
 */
data class Plan(
    val id: Long = 0,
    val name: String,
    /** Valor de cada cobrança, em centavos (R$ 150,00 = 15000). */
    val priceInCents: Long,
    /** A cada quantos meses o plano é cobrado: 1 = mensal, 3 = trimestral, 12 = anual. */
    val billingMonths: Int = 1,
    val modalities: Set<Modality>,
    /** Plano desativado não aparece para novas matrículas, mas mantém o histórico. */
    val isActive: Boolean = true,
) {
    init {
        require(priceInCents >= 0) { "O preço não pode ser negativo" }
        require(billingMonths > 0) { "O período de cobrança deve ser de pelo menos 1 mês" }
    }

    /** Preço por mês em centavos (arredondado para baixo), para comparar planos de períodos diferentes. */
    val monthlyPriceInCents: Long
        get() = priceInCents / billingMonths
}