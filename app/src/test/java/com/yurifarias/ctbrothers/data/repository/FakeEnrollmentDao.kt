package com.yurifarias.ctbrothers.data.repository

import com.yurifarias.ctbrothers.data.local.EnrollmentDao
import com.yurifarias.ctbrothers.data.local.EnrollmentEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** DAO falso que guarda as matrículas numa lista em memória, só para testes. */
class FakeEnrollmentDao : EnrollmentDao {

    private val enrollments = MutableStateFlow<List<EnrollmentEntity>>(emptyList())
    private var nextId = 1L

    override suspend fun insert(enrollment: EnrollmentEntity): Long {
        val id = nextId++
        enrollments.value = enrollments.value + enrollment.copy(id = id)
        return id
    }

    override suspend fun update(enrollment: EnrollmentEntity) {
        enrollments.value = enrollments.value.map { if (it.id == enrollment.id) enrollment else it }
    }

    override suspend fun getById(id: Long): EnrollmentEntity? =
        enrollments.value.firstOrNull { it.id == id }

    // Da mais recente para a mais antiga (igual à consulta do banco real).
    override fun observeByStudent(studentId: Long): Flow<List<EnrollmentEntity>> =
        enrollments.map { list ->
            list.filter { it.studentId == studentId }
                .sortedWith(
                    compareByDescending<EnrollmentEntity> { it.startDate }.thenByDescending { it.id },
                )
        }

    override suspend fun getOpenByStudent(studentId: Long): EnrollmentEntity? =
        enrollments.value.firstOrNull { it.studentId == studentId && it.endDate == null }
}