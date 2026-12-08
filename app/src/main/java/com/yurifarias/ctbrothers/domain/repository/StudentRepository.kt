package com.yurifarias.ctbrothers.domain.repository

import com.yurifarias.ctbrothers.domain.model.Student
import kotlinx.coroutines.flow.Flow

/** Contrato de acesso aos dados dos alunos. O resto do app depende só dele. */
interface StudentRepository {

    /** Todos os alunos em ordem alfabética; emite de novo a cada mudança. */
    fun observeStudents(): Flow<List<Student>>

    /** Alunos cujo nome contém [query], em ordem alfabética. */
    fun searchStudents(query: String): Flow<List<Student>>

    /** Busca um aluno pelo id, ou null se não existir. */
    suspend fun getStudent(id: Long): Student?

    /** Salva um novo aluno e devolve o id gerado. */
    suspend fun addStudent(student: Student): Long

    /** Atualiza os dados de um aluno já salvo. */
    suspend fun updateStudent(student: Student)

    /** Remove o aluno com o id informado. */
    suspend fun deleteStudent(id: Long)
}