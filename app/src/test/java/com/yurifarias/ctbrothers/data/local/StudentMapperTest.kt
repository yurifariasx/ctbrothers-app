package com.yurifarias.ctbrothers.data.local

import com.yurifarias.ctbrothers.domain.model.Student
import com.yurifarias.ctbrothers.domain.model.StudentStatus
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StudentMapperTest {

    // Aluno fictício com todos os campos preenchidos.
    private val student = Student(
        id = 7,
        fullName = "Aluno de Teste",
        phone = "51999990000",
        birthDate = LocalDate.of(2000, 6, 15),
        email = "aluno@teste.com",
        emergencyContactName = "Contato de Teste",
        emergencyContactPhone = "51988880000",
        status = StudentStatus.FROZEN,
        joinedAt = LocalDate.of(2026, 1, 10),
        notes = "Prefere treinar a noite",
    )

    @Test
    fun `converter para entidade e voltar devolve o mesmo aluno`() {
        val result = student.toEntity().toDomain()

        assertEquals(student, result)
    }

    @Test
    fun `status e guardado como texto na entidade`() {
        val entity = student.toEntity()

        assertEquals("FROZEN", entity.status)
    }

    @Test
    fun `campos opcionais nulos continuam nulos`() {
        val withoutOptionals = student.copy(email = null, notes = null)

        val result = withoutOptionals.toEntity().toDomain()

        assertNull(result.email)
        assertNull(result.notes)
    }
}