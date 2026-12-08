package com.yurifarias.ctbrothers.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/** Operações de banco de dados para a tabela `students`. */
@Dao
interface StudentDao {

    /** Insere um aluno e devolve o id gerado pelo banco. */
    @Insert
    suspend fun insert(student: StudentEntity): Long

    /** Atualiza um aluno existente (localizado pelo id). */
    @Update
    suspend fun update(student: StudentEntity)

    @Query("DELETE FROM students WHERE id = :id")
    suspend fun deleteById(id: Long)

    /** Busca um aluno pelo id, ou null se não existir. */
    @Query("SELECT * FROM students WHERE id = :id")
    suspend fun getById(id: Long): StudentEntity?

    /**
     * Lista todos os alunos em ordem alfabética, sem diferenciar maiúsculas.
     * O Flow emite uma nova lista sempre que a tabela muda.
     */
    @Query("SELECT * FROM students ORDER BY full_name COLLATE NOCASE ASC")
    fun observeAll(): Flow<List<StudentEntity>>

    /** Lista os alunos cujo nome contém o texto buscado, em ordem alfabética. */
    @Query(
        "SELECT * FROM students " +
                "WHERE full_name LIKE '%' || :query || '%' " +
                "ORDER BY full_name COLLATE NOCASE ASC"
    )
    fun search(query: String): Flow<List<StudentEntity>>
}