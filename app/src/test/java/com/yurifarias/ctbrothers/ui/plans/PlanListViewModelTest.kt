package com.yurifarias.ctbrothers.ui.plans

import com.yurifarias.ctbrothers.data.repository.FakePlanDao
import com.yurifarias.ctbrothers.data.repository.PlanRepositoryImpl
import com.yurifarias.ctbrothers.domain.model.Modality
import com.yurifarias.ctbrothers.domain.model.Plan
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PlanListViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()

    // Repositório real, mas com o DAO falso em memória (sem banco de verdade).
    private val repository = PlanRepositoryImpl(FakePlanDao())

    // No computador não existe a thread principal do Android: usamos uma de teste.
    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun newPlan(name: String, isActive: Boolean = true) = Plan(
        name = name,
        priceInCents = 15_000L,
        modalities = setOf(Modality.MMA),
        isActive = isActive,
    )

    @Test
    fun `estado inicial esta carregando`() = runTest {
        val viewModel = PlanListViewModel(repository)

        assertTrue(viewModel.uiState.value.isLoading)
    }

    @Test
    fun `lista vazia termina o carregamento`() = runTest {
        val viewModel = PlanListViewModel(repository)
        // O estado só é calculado enquanto alguém estiver observando.
        backgroundScope.launch(dispatcher) { viewModel.uiState.collect {} }

        val state = viewModel.uiState.value

        assertFalse(state.isLoading)
        assertTrue(state.plans.isEmpty())
    }

    @Test
    fun `mostra os planos ativos primeiro e depois em ordem alfabetica`() = runTest {
        repository.addPlan(newPlan("Zeta"))
        repository.addPlan(newPlan("alfa", isActive = false))
        repository.addPlan(newPlan("Beta"))
        val viewModel = PlanListViewModel(repository)
        backgroundScope.launch(dispatcher) { viewModel.uiState.collect {} }

        val names = viewModel.uiState.value.plans.map { it.name }

        assertEquals(listOf("Beta", "Zeta", "alfa"), names)
    }

    @Test
    fun `plano novo aparece na lista sem recarregar`() = runTest {
        val viewModel = PlanListViewModel(repository)
        backgroundScope.launch(dispatcher) { viewModel.uiState.collect {} }

        repository.addPlan(newPlan("Novo Plano"))

        assertEquals(listOf("Novo Plano"), viewModel.uiState.value.plans.map { it.name })
    }
}