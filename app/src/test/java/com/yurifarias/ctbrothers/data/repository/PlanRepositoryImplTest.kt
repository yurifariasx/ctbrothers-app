package com.yurifarias.ctbrothers.data.repository

import com.yurifarias.ctbrothers.domain.model.Modality
import com.yurifarias.ctbrothers.domain.model.Plan
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class PlanRepositoryImplTest {

    // Cada teste usa um repositório novo, com um DAO falso vazio.
    private val repository = PlanRepositoryImpl(FakePlanDao())

    private fun newPlan(name: String = "Plano de Teste", isActive: Boolean = true) = Plan(
        name = name,
        priceInCents = 15_000L,
        modalities = setOf(Modality.MMA, Modality.BOXING),
        isActive = isActive,
    )

    @Test
    fun `plano salvo e devolvido como modelo de dominio`() = runBlocking<Unit> {
        val id = repository.addPlan(newPlan())

        assertEquals(newPlan().copy(id = id), repository.getPlan(id))
    }

    @Test
    fun `buscar plano inexistente devolve nulo`() = runBlocking<Unit> {
        assertNull(repository.getPlan(999))
    }

    @Test
    fun `plano pode ser desativado`() = runBlocking<Unit> {
        val id = repository.addPlan(newPlan())
        val saved = repository.getPlan(id)!!

        repository.updatePlan(saved.copy(isActive = false))

        assertFalse(repository.getPlan(id)!!.isActive)
    }

    @Test
    fun `lista completa mostra ativos primeiro`() = runBlocking<Unit> {
        repository.addPlan(newPlan("Zeta"))
        repository.addPlan(newPlan("alfa", isActive = false))
        repository.addPlan(newPlan("Beta"))

        val names = repository.observePlans().first().map { it.name }

        assertEquals(listOf("Beta", "Zeta", "alfa"), names)
    }

    @Test
    fun `lista de ativos ignora planos desativados`() = runBlocking<Unit> {
        repository.addPlan(newPlan("Ativo"))
        repository.addPlan(newPlan("Desativado", isActive = false))

        val names = repository.observeActivePlans().first().map { it.name }

        assertEquals(listOf("Ativo"), names)
    }
}