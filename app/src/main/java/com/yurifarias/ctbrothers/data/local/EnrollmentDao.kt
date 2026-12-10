package com.yurifarias.ctbrothers.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/** Operações de banco de dados para a tabela `enrollments`. */
@Dao
interface EnrollmentDao {

    /** Insere uma matrícula e devolve o id gerado pelo banco. */
    @Insert
    suspend fun insert(enrollment: EnrollmentEntity): Long

    /** Atualiza uma matrícula existente (localizada pelo id). */
    @Update
    suspend fun update(enrollment: EnrollmentEntity)

    /** Busca uma matrícula pelo id, ou null se não existir. */
    @Query("SELECT * FROM enrollments WHERE id = :id")
    suspend fun getById(id: Long): EnrollmentEntity?

    /** Histórico de matrículas do aluno, da mais recente para a mais antiga. */
    @Query(
        "SELECT * FROM enrollments WHERE student_id = :studentId " +
                "ORDER BY start_date DESC, id DESC",
    )
    fun observeByStudent(studentId: Long): Flow<List<EnrollmentEntity>>

    /** Matrícula em vigor do aluno (sem data de término), ou null se não houver. */
    @Query("SELECT * FROM enrollments WHERE student_id = :studentId AND end_date IS NULL LIMIT 1")
    suspend fun getOpenByStudent(studentId: Long): EnrollmentEntity?
}