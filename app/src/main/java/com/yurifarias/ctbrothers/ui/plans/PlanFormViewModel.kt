package com.yurifarias.ctbrothers.ui.plans

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yurifarias.ctbrothers.domain.model.Modality
import com.yurifarias.ctbrothers.domain.model.Plan
import com.yurifarias.ctbrothers.domain.repository.PlanRepository
import com.yurifarias.ctbrothers.domain.validation.PlanFormInput
import com.yurifarias.ctbrothers.domain.validation.PlanValidator
import com.yurifarias.ctbrothers.util.formatAsInput
import com.yurifarias.ctbrothers.util.toCentsOrNull
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Cuida do formulário de cadastro e de edição de plano. */
@HiltViewModel
class PlanFormViewModel @Inject constructor(
    private val repository: PlanRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    // Id do plano vindo da navegação. 0 significa "plano novo".
    private val planId: Long = savedStateHandle.get<Long>(PLAN_ID_KEY) ?: NEW_PLAN_ID
    private val isEditing = planId != NEW_PLAN_ID

    private val _uiState = MutableStateFlow(
        PlanFormUiState(isEditing = isEditing, isLoading = isEditing),
    )
    val uiState: StateFlow<PlanFormUiState> = _uiState.asStateFlow()

    // Canal de eventos únicos: cada evento é entregue uma vez só.
    private val _events = Channel<PlanFormEvent>(Channel.BUFFERED)
    val events: Flow<PlanFormEvent> = _events.receiveAsFlow()

    init {
        if (isEditing) loadPlan()
    }

    private fun loadPlan() {
        viewModelScope.launch {
            val plan = repository.getPlan(planId)
            if (plan == null) {
                _events.send(PlanFormEvent.PlanNotFound)
                return@launch
            }
            _uiState.update {
                it.copy(
                    input = PlanFormInput(
                        name = plan.name,
                        price = plan.priceInCents.formatAsInput(),
                        billingMonths = plan.billingMonths,
                        modalities = plan.modalities,
                        isActive = plan.isActive,
                    ),
                    isLoading = false,
                )
            }
        }
    }

    fun onNameChange(text: String) = updateInput { it.copy(name = text) }

    fun onPriceChange(text: String) = updateInput { it.copy(price = text) }

    fun onBillingMonthsChange(months: Int) = updateInput { it.copy(billingMonths = months) }

    fun onActiveChange(isActive: Boolean) = updateInput { it.copy(isActive = isActive) }

    /** Marca ([selected] verdadeiro) ou desmarca uma modalidade do plano. */
    fun onModalityChange(modality: Modality, selected: Boolean) = updateInput {
        it.copy(modalities = if (selected) it.modalities + modality else it.modalities - modality)
    }

    /** Valida o formulário e, se estiver tudo certo, grava o plano. */
    fun onSaveClick() {
        val state = _uiState.value
        // Ignora cliques repetidos durante o carregamento ou a gravação.
        if (state.isLoading || state.isSaving) return

        val errors = PlanValidator.validate(state.input)
        if (errors.hasErrors) {
            _uiState.update { it.copy(errors = errors, showErrors = true) }
            return
        }

        _uiState.update { it.copy(errors = errors, showErrors = true, isSaving = true) }
        viewModelScope.launch {
            try {
                val plan = buildPlan(state.input)
                if (isEditing) repository.updatePlan(plan) else repository.addPlan(plan)
                _events.send(PlanFormEvent.Saved)
            } catch (e: CancellationException) {
                // Cancelamento não é erro: precisa continuar subindo.
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(isSaving = false) }
                _events.send(PlanFormEvent.SaveFailed)
            }
        }
    }

    // Aplica a mudança no que foi digitado e, se os erros já estão visíveis,
    // recalcula para eles sumirem assim que o campo for corrigido.
    private fun updateInput(transform: (PlanFormInput) -> PlanFormInput) {
        _uiState.update { state ->
            val input = transform(state.input)
            val errors = if (state.showErrors) PlanValidator.validate(input) else state.errors
            state.copy(input = input, errors = errors)
        }
    }

    // Monta o plano a gravar, limpando espaços e convertendo o valor para centavos.
    private fun buildPlan(input: PlanFormInput) = Plan(
        id = planId,
        name = input.name.trim(),
        // A validação já garantiu que o valor é válido.
        priceInCents = requireNotNull(input.price.toCentsOrNull()),
        billingMonths = input.billingMonths,
        modalities = input.modalities,
        isActive = input.isActive,
    )

    companion object {
        /** Nome do argumento de navegação com o id do plano (a tela usará o mesmo nome). */
        const val PLAN_ID_KEY = "planId"

        private const val NEW_PLAN_ID = 0L
    }
}