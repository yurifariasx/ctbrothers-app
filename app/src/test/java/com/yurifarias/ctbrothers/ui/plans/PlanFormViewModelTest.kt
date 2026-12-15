package com.yurifarias.ctbrothers.ui.plans

import androidx.lifecycle.SavedStateHandle
import com.yurifarias.ctbrothers.data.repository.FakePlanDao
import com.yurifarias.ctbrothers.data.repository.PlanRepositoryImpl
import com.yurifarias.ctbrothers.domain.model.Modality
import com.yurifarias.ctbrothers.domain.model.Plan
import com.yurifarias.ctbrothers.domain.validation.PlanFieldError
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PlanFormViewModelTest {

    // Repositório real com DAO falso em memória (sem banco de verdade).
    private val repository = PlanRepositoryImpl(FakePlanDao())

    // Troca a thread principal do Android por uma de teste.
    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // Sem id = plano novo. Com id = edição (o id chega como na navegação).
    private fun createViewModel(planId: Long? = null): PlanFormViewModel {
        val args = if (planId == null) {
            emptyMap()
        } else {
            mapOf(PlanFormViewModel.PLAN_ID_KEY to planId)
        }
        return PlanFormViewModel(repository, SavedStateHandle(args))
    }

    // Preenche o formulário com dados válidos. Os espaços são de propósito,
    // para testar a limpeza feita ao salvar.
    private fun PlanFormViewModel.fillValidForm() {
        onNameChange("  Plano de Teste  ")
        onPriceChange("150,50")
        onBillingMonthsChange(3)
        onModalityChange(Modality.BOXING, true)
        onModalityChange(Modality.MUAY_THAI, true)
    }

    private suspend fun savedPlans() = repository.observePlans().first()

    // Plano fictício já cadastrado, usado nos testes de edição.
    private fun existingPlan() = Plan(
        name = "Plano Existente",
        priceInCents = 27_000L,
        billingMonths = 3,
        modalities = setOf(Modality.JIU_JITSU),
        isActive = true,
    )

    @Test
    fun `plano novo comeca com formulario vazio`() = runTest {
        val state = createViewModel().uiState.value

        assertFalse(state.isEditing)
        assertFalse(state.isLoading)
        assertEquals("", state.input.name)
        assertEquals(1, state.input.billingMonths)
        assertTrue(state.input.isActive)
        assertTrue(state.input.modalities.isEmpty())
    }

    @Test
    fun `edicao carrega os dados do plano`() = runTest {
        val id = repository.addPlan(existingPlan())

        val state = createViewModel(id).uiState.value

        assertTrue(state.isEditing)
        assertFalse(state.isLoading)
        assertEquals("Plano Existente", state.input.name)
        // O valor volta para o campo no formato digitável.
        assertEquals("270,00", state.input.price)
        assertEquals(3, state.input.billingMonths)
        assertEquals(setOf(Modality.JIU_JITSU), state.input.modalities)
    }

    @Test
    fun `edicao de plano inexistente avisa que nao foi encontrado`() = runTest {
        val viewModel = createViewModel(planId = 999)

        assertEquals(PlanFormEvent.PlanNotFound, viewModel.events.first())
    }

    @Test
    fun `marcar e desmarcar modalidade atualiza o conjunto`() = runTest {
        val viewModel = createViewModel()

        viewModel.onModalityChange(Modality.MMA, true)
        viewModel.onModalityChange(Modality.BOXING, true)
        viewModel.onModalityChange(Modality.MMA, false)

        assertEquals(setOf(Modality.BOXING), viewModel.uiState.value.input.modalities)
    }

    @Test
    fun `erros nao aparecem antes de tentar salvar`() = runTest {
        val viewModel = createViewModel()

        viewModel.onNameChange("")

        assertFalse(viewModel.uiState.value.errors.hasErrors)
    }

    @Test
    fun `salvar com campos invalidos mostra os erros e nao grava`() = runTest {
        val viewModel = createViewModel()

        viewModel.onSaveClick()

        val state = viewModel.uiState.value
        assertTrue(state.showErrors)
        assertEquals(PlanFieldError.REQUIRED, state.errors.name)
        assertEquals(PlanFieldError.REQUIRED, state.errors.price)
        assertEquals(PlanFieldError.NO_MODALITY, state.errors.modalities)
        assertTrue(savedPlans().isEmpty())
    }

    @Test
    fun `erro some assim que o campo e corrigido`() = runTest {
        val viewModel = createViewModel()
        viewModel.onSaveClick()

        viewModel.onModalityChange(Modality.MMA, true)

        val errors = viewModel.uiState.value.errors
        assertNull(errors.modalities)
        // Os outros campos continuam com erro.
        assertEquals(PlanFieldError.REQUIRED, errors.name)
    }

    @Test
    fun `salvar plano novo grava os dados limpos e avisa`() = runTest {
        val viewModel = createViewModel()
        viewModel.fillValidForm()

        viewModel.onSaveClick()

        val saved = savedPlans().single()
        assertEquals("Plano de Teste", saved.name)
        assertEquals(15_050L, saved.priceInCents)
        assertEquals(3, saved.billingMonths)
        assertEquals(setOf(Modality.BOXING, Modality.MUAY_THAI), saved.modalities)
        assertTrue(saved.isActive)
        assertEquals(PlanFormEvent.Saved, viewModel.events.first())
    }

    @Test
    fun `editar atualiza o plano sem duplicar`() = runTest {
        val id = repository.addPlan(existingPlan())
        val viewModel = createViewModel(id)

        viewModel.onNameChange("Nome Corrigido")
        viewModel.onPriceChange("300")
        viewModel.onSaveClick()

        // Continua sendo um único plano (atualizou, não duplicou).
        val saved = savedPlans().single()
        assertEquals(id, saved.id)
        assertEquals("Nome Corrigido", saved.name)
        assertEquals(30_000L, saved.priceInCents)
        assertEquals(PlanFormEvent.Saved, viewModel.events.first())
    }

    @Test
    fun `desativar o plano e gravado`() = runTest {
        val id = repository.addPlan(existingPlan())
        val viewModel = createViewModel(id)

        viewModel.onActiveChange(false)
        viewModel.onSaveClick()

        assertFalse(savedPlans().single().isActive)
    }
}