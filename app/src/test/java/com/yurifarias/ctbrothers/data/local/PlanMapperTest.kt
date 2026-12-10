package com.yurifarias.ctbrothers.data.local

import com.yurifarias.ctbrothers.domain.model.Modality
import com.yurifarias.ctbrothers.domain.model.Plan
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlanMapperTest {

    private val plan = Plan(
        id = 3,
        name = "Trimestral - Luta em Pé",
        priceInCents = 27_000L,
        billingMonths = 3,
        modalities = setOf(Modality.BOXING, Modality.MUAY_THAI),
        isActive = false,
    )

    @Test
    fun `converter para entidade e voltar devolve o mesmo plano`() {
        assertEquals(plan, plan.toEntity().toDomain())
    }

    @Test
    fun `modalidades sao guardadas em ordem fixa`() {
        // A ordem de inserção no conjunto não pode mudar o texto gravado.
        val entity = plan.copy(modalities = setOf(Modality.JIU_JITSU, Modality.MMA)).toEntity()

        assertEquals("MMA,JIU_JITSU", entity.modalities)
    }

    @Test
    fun `texto de modalidades vazio vira conjunto vazio`() {
        val entity = plan.toEntity().copy(modalities = "")

        assertTrue(entity.toDomain().modalities.isEmpty())
    }
}