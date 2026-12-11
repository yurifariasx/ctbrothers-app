package com.yurifarias.ctbrothers.domain.repository

import com.yurifarias.ctbrothers.domain.model.Plan
import kotlinx.coroutines.flow.Flow

/** Contrato de acesso aos planos da academia. Planos não são apagados, só desativados. */
interface PlanRepository {

    /** Todos os planos: os ativos primeiro, depois em ordem alfabética. */
    fun observePlans(): Flow<List<Plan>>

    /** Só os planos ativos, que podem receber novas matrículas. */
    fun observeActivePlans(): Flow<List<Plan>>

    /** Busca um plano pelo id, ou null se não existir. */
    suspend fun getPlan(id: Long): Plan?

    /** Salva um novo plano e devolve o id gerado. */
    suspend fun addPlan(plan: Plan): Long

    /** Atualiza um plano já salvo (inclusive para ativá-lo ou desativá-lo). */
    suspend fun updatePlan(plan: Plan)
}