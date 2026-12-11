package com.yurifarias.ctbrothers.ui.plans

import com.yurifarias.ctbrothers.domain.model.Plan

/** Tudo o que a tela de lista de planos precisa para se desenhar. */
data class PlanListUiState(
    val plans: List<Plan> = emptyList(),
    /** Verdadeiro até a primeira lista chegar do banco. */
    val isLoading: Boolean = true,
)