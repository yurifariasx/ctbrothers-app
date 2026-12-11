package com.yurifarias.ctbrothers.data.repository

import com.yurifarias.ctbrothers.data.local.PlanDao
import com.yurifarias.ctbrothers.data.local.PlanEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** DAO falso que guarda os planos numa lista em memória, só para testes. */
class FakePlanDao : PlanDao {

    private val plans = MutableStateFlow<List<PlanEntity>>(emptyList())
    private var nextId = 1L

    override suspend fun insert(plan: PlanEntity): Long {
        val id = nextId++
        plans.value = plans.value + plan.copy(id = id)
        return id
    }

    override suspend fun update(plan: PlanEntity) {
        plans.value = plans.value.map { if (it.id == plan.id) plan else it }
    }

    override suspend fun getById(id: Long): PlanEntity? =
        plans.value.firstOrNull { it.id == id }

    // Ativos primeiro, depois em ordem alfabética (igual à consulta do banco real).
    override fun observeAll(): Flow<List<PlanEntity>> = plans.map { list ->
        list.sortedWith(
            compareByDescending<PlanEntity> { it.isActive }.thenBy { it.name.lowercase() },
        )
    }

    override fun observeActive(): Flow<List<PlanEntity>> = plans.map { list ->
        list.filter { it.isActive }.sortedBy { it.name.lowercase() }
    }
}