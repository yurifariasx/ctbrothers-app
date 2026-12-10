package com.yurifarias.ctbrothers.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class PlanTest {

    // Plano fictício; cada teste muda só o preço e o período.
    private fun plan(priceInCents: Long, billingMonths: Int) = Plan(
        name = "Plano de Teste",
        priceInCents = priceInCents,
        billingMonths = billingMonths,
        modalities = setOf(Modality.MMA),
    )

    @Test
    fun `plano mensal tem preco mensal igual ao preco`() {
        assertEquals(15_000L, plan(15_000L, 1).monthlyPriceInCents)
    }

    @Test
    fun `plano trimestral divide o preco por tres`() {
        assertEquals(9_000L, plan(27_000L, 3).monthlyPriceInCents)
    }

    @Test
    fun `plano anual divide o preco por doze`() {
        assertEquals(10_000L, plan(120_000L, 12).monthlyPriceInCents)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `preco negativo e recusado`() {
        plan(-1L, 1)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `periodo de cobranca zero e recusado`() {
        plan(15_000L, 0)
    }
}