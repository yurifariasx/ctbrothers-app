package com.yurifarias.ctbrothers.domain.model

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StudentTest {

    // Cria um aluno com dados fictícios, mudando só a data de nascimento.
    // Assim cada teste mostra apenas o que importa para ele.
    private fun studentBornOn(birthDate: LocalDate) = Student(
        fullName = "Aluno de Teste",
        phone = "51999990000",
        birthDate = birthDate,
        emergencyContactName = "Contato de Teste",
        emergencyContactPhone = "51988880000",
    )

    @Test
    fun `idade e calculada em anos completos`() {
        val student = studentBornOn(LocalDate.of(2000, 6, 15))

        // Já fez aniversário em 2026, então tem 26 anos.
        assertEquals(26, student.ageOn(LocalDate.of(2026, 12, 8)))
    }

    @Test
    fun `idade nao aumenta antes do aniversario`() {
        val student = studentBornOn(LocalDate.of(2000, 12, 20))

        // O aniversário é daqui a 12 dias, então ainda tem 25 anos.
        assertEquals(25, student.ageOn(LocalDate.of(2026, 12, 8)))
    }

    @Test
    fun `aluno com menos de 18 anos e menor de idade`() {
        val student = studentBornOn(LocalDate.of(2010, 1, 1))

        assertTrue(student.isMinorOn(LocalDate.of(2026, 12, 8)))
    }

    @Test
    fun `aluno que faz 18 anos hoje nao e menor de idade`() {
        val student = studentBornOn(LocalDate.of(2008, 12, 8))

        // Caso de borda: no dia do 18º aniversário já é maior de idade.
        assertFalse(student.isMinorOn(LocalDate.of(2026, 12, 8)))
    }
}