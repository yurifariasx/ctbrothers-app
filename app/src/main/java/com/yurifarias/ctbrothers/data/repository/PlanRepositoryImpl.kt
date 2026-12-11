package com.yurifarias.ctbrothers.data.repository

import com.yurifarias.ctbrothers.data.local.PlanDao
import com.yurifarias.ctbrothers.data.local.toDomain
import com.yurifarias.ctbrothers.data.local.toEntity
import com.yurifarias.ctbrothers.domain.model.Plan
import com.yurifarias.ctbrothers.domain.repository.PlanRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Implementação do [PlanRepository] que guarda os dados no Room. */
@Singleton
class PlanRepositoryImpl @Inject constructor(
    private val planDao: PlanDao,
) : PlanRepository {

    override fun observePlans(): Flow<List<Plan>> =
        planDao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeActivePlans(): Flow<List<Plan>> =
        planDao.observeActive().map { list -> list.map { it.toDomain() } }

    override suspend fun getPlan(id: Long): Plan? = planDao.getById(id)?.toDomain()

    override suspend fun addPlan(plan: Plan): Long = planDao.insert(plan.toEntity())

    override suspend fun updatePlan(plan: Plan) = planDao.update(plan.toEntity())
}