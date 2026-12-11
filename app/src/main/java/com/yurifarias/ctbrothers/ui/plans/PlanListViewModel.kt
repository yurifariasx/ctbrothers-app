package com.yurifarias.ctbrothers.ui.plans

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yurifarias.ctbrothers.domain.repository.PlanRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class PlanListViewModel @Inject constructor(
    repository: PlanRepository,
) : ViewModel() {

    /**
     * Estado da tela: todos os planos (ativos primeiro). Fica ativo enquanto a
     * tela observa e por mais 5 segundos, para sobreviver a uma rotação.
     */
    val uiState: StateFlow<PlanListUiState> = repository.observePlans()
        .map { plans -> PlanListUiState(plans = plans, isLoading = false) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = PlanListUiState(),
        )
}