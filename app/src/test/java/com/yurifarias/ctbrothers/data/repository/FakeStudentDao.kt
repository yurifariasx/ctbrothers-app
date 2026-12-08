package com.yurifarias.ctbrothers.data.repository

import com.yurifarias.ctbrothers.data.local.StudentDao
import com.yurifarias.ctbrothers.data.local.StudentEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** DAO falso que guarda os alunos numa lista em memória, só para testes. */
class FakeStudentDao : StudentDao {

    private val students = MutableStateFlow<List<StudentEntity>>(emptyList())
    private var nextId = 1L

    override suspend fun insert(student: StudentEntity): Long {
        val id = nextId++
        students.value = students.value + student.copy(id = id)
        return id
    }

    override suspend fun update(student: StudentEntity) {
        students.value = students.value.map { if (it.id == student.id) student else it }
    }

    override suspend fun deleteById(id: Long) {
        students.value = students.value.filterNot { it.id == id }
    }

    override suspend fun getById(id: Long): StudentEntity? =
        students.value.firstOrNull { it.id == id }

    override fun observeAll(): Flow<List<StudentEntity>> =
        students.map { list -> list.sortedBy { it.fullName.lowercase() } }

    override fun search(query: String): Flow<List<StudentEntity>> =
        observeAll().map { list -> list.filter { it.fullName.contains(query, ignoreCase = true) } }
}