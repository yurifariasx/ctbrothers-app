package com.yurifarias.ctbrothers.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/** Operações de banco de dados para a tabela `plans`. Planos não são apagados, só desativados. */
@Dao
interface PlanDao {

    /** Insere um plano e devolve o id gerado pelo banco. */
    @Insert
    suspend fun insert(plan: PlanEntity): Long

    /** Atualiza um plano existente (localizado pelo id). */
    @Update
    suspend fun update(plan: PlanEntity)

    /** Busca um plano pelo id, ou null se não existir. */
    @Query("SELECT * FROM plans WHERE id = :id")
    suspend fun getById(id: Long): PlanEntity?

    /** Todos os planos: os ativos primeiro, depois em ordem alfabética. */
    @Query("SELECT * FROM plans ORDER BY is_active DESC, name COLLATE NOCASE ASC")
    fun observeAll(): Flow<List<PlanEntity>>

    /** Só os planos ativos, que podem receber novas matrículas. */
    @Query("SELECT * FROM plans WHERE is_active = 1 ORDER BY name COLLATE NOCASE ASC")
    fun observeActive(): Flow<List<PlanEntity>>
}