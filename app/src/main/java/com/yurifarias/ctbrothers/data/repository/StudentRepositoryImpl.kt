package com.yurifarias.ctbrothers.data.repository

import com.yurifarias.ctbrothers.data.local.StudentDao
import com.yurifarias.ctbrothers.data.local.toDomain
import com.yurifarias.ctbrothers.data.local.toEntity
import com.yurifarias.ctbrothers.domain.model.Student
import com.yurifarias.ctbrothers.domain.repository.StudentRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Implementação do [StudentRepository] que guarda os dados no Room. */
@Singleton
class StudentRepositoryImpl @Inject constructor(
    private val studentDao: StudentDao,
) : StudentRepository {

    override fun observeStudents(): Flow<List<Student>> =
        studentDao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun searchStudents(query: String): Flow<List<Student>> =
        studentDao.search(query).map { list -> list.map { it.toDomain() } }

    override suspend fun getStudent(id: Long): Student? =
        studentDao.getById(id)?.toDomain()

    override suspend fun addStudent(student: Student): Long =
        studentDao.insert(student.toEntity())

    override suspend fun updateStudent(student: Student) =
        studentDao.update(student.toEntity())

    override suspend fun deleteStudent(id: Long) =
        studentDao.deleteById(id)
}