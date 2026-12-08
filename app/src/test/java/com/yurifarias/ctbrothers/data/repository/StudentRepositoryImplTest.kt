package com.yurifarias.ctbrothers.data.repository

import com.yurifarias.ctbrothers.domain.model.Student
import com.yurifarias.ctbrothers.domain.model.StudentStatus
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StudentRepositoryImplTest {

    // Cada teste usa um repositório novo, com um DAO falso vazio.
    private val repository = StudentRepositoryImpl(FakeStudentDao())

    // Aluno fictício; a data de entrada é fixa para o teste não depender do dia.
    private fun newStudent(fullName: String = "Aluno de Teste") = Student(
        fullName = fullName,
        phone = "51999990000",
        birthDate = LocalDate.of(2000, 6, 15),
        emergencyContactName = "Contato de Teste",
        emergencyContactPhone = "51988880000",
        joinedAt = LocalDate.of(2026, 1, 10),
    )

    @Test
    fun `aluno salvo e devolvido como modelo de dominio`() = runBlocking<Unit> {
        val id = repository.addStudent(newStudent())

        val saved = repository.getStudent(id)

        // O repositório devolve o mesmo aluno, agora com o id gerado.
        assertEquals(newStudent().copy(id = id), saved)
    }

    @Test
    fun `buscar aluno inexistente devolve nulo`() = runBlocking<Unit> {
        assertNull(repository.getStudent(999))
    }

    @Test
    fun `atualizar altera os dados e o status do aluno`() = runBlocking<Unit> {
        val id = repository.addStudent(newStudent())
        val saved = repository.getStudent(id)!!

        repository.updateStudent(saved.copy(status = StudentStatus.FROZEN))

        assertEquals(StudentStatus.FROZEN, repository.getStudent(id)!!.status)
    }

    @Test
    fun `apagar remove o aluno`() = runBlocking<Unit> {
        val id = repository.addStudent(newStudent())

        repository.deleteStudent(id)

        assertNull(repository.getStudent(id))
    }

    @Test
    fun `lista de alunos vem em ordem alfabetica`() = runBlocking<Unit> {
        repository.addStudent(newStudent("carlos"))
        repository.addStudent(newStudent("Ana"))

        val names = repository.observeStudents().first().map { it.fullName }

        assertEquals(listOf("Ana", "carlos"), names)
    }

    @Test
    fun `busca encontra alunos pelo trecho do nome`() = runBlocking<Unit> {
        repository.addStudent(newStudent("Ana Souza"))
        repository.addStudent(newStudent("Carlos Pereira"))

        val result = repository.searchStudents("souza").first().map { it.fullName }

        assertEquals(listOf("Ana Souza"), result)
    }
}