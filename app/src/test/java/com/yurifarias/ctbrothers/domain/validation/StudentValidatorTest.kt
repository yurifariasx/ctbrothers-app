package com.yurifarias.ctbrothers.domain.validation

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class StudentValidatorTest {

    // Data fixa, para os testes não dependerem do dia em que rodam.
    private val today = LocalDate.of(2026, 12, 8)

    // Formulário todo válido; cada teste muda só o campo que quer testar.
    private fun validInput() = StudentFormInput(
        fullName = "Aluno de Teste",
        phone = "51999990000",
        birthDate = LocalDate.of(2000, 6, 15),
        email = "aluno@teste.com",
        emergencyContactName = "Contato de Teste",
        emergencyContactPhone = "51988880000",
    )

    private fun validate(input: StudentFormInput) = StudentValidator.validate(input, today)

    @Test
    fun `formulario valido nao tem erros`() {
        assertFalse(validate(validInput()).hasErrors)
    }

    @Test
    fun `nome vazio e obrigatorio`() {
        val errors = validate(validInput().copy(fullName = "   "))

        assertEquals(FieldError.REQUIRED, errors.fullName)
    }

    @Test
    fun `nome muito curto e recusado`() {
        val errors = validate(validInput().copy(fullName = "Jo"))

        assertEquals(FieldError.NAME_TOO_SHORT, errors.fullName)
    }

    @Test
    fun `telefone com mascara e aceito`() {
        val errors = validate(validInput().copy(phone = "(51) 99999-0000"))

        assertNull(errors.phone)
    }

    @Test
    fun `telefone fixo com 10 digitos e aceito`() {
        val errors = validate(validInput().copy(phone = "5133334444"))

        assertNull(errors.phone)
    }

    @Test
    fun `telefone com poucos digitos e recusado`() {
        val errors = validate(validInput().copy(phone = "99999"))

        assertEquals(FieldError.INVALID_PHONE, errors.phone)
    }

    @Test
    fun `telefone vazio e obrigatorio`() {
        val errors = validate(validInput().copy(phone = ""))

        assertEquals(FieldError.REQUIRED, errors.phone)
    }

    @Test
    fun `data de nascimento nao informada e obrigatoria`() {
        val errors = validate(validInput().copy(birthDate = null))

        assertEquals(FieldError.REQUIRED, errors.birthDate)
    }

    @Test
    fun `data de nascimento no futuro e recusada`() {
        val errors = validate(validInput().copy(birthDate = today.plusDays(1)))

        assertEquals(FieldError.FUTURE_DATE, errors.birthDate)
    }

    @Test
    fun `nascer hoje e aceito`() {
        val errors = validate(validInput().copy(birthDate = today))

        assertNull(errors.birthDate)
    }

    @Test
    fun `data de nascimento de mais de 100 anos atras e recusada`() {
        val errors = validate(validInput().copy(birthDate = LocalDate.of(1900, 1, 1)))

        assertEquals(FieldError.TOO_OLD, errors.birthDate)
    }

    @Test
    fun `email vazio e aceito porque e opcional`() {
        val errors = validate(validInput().copy(email = ""))

        assertNull(errors.email)
    }

    @Test
    fun `email sem dominio e recusado`() {
        val errors = validate(validInput().copy(email = "aluno@teste"))

        assertEquals(FieldError.INVALID_EMAIL, errors.email)
    }

    @Test
    fun `contato de emergencia tambem e validado`() {
        val errors = validate(
            validInput().copy(emergencyContactName = "", emergencyContactPhone = "123"),
        )

        assertEquals(FieldError.REQUIRED, errors.emergencyContactName)
        assertEquals(FieldError.INVALID_PHONE, errors.emergencyContactPhone)
    }

    @Test
    fun `varios erros sao reportados de uma vez`() {
        val errors = validate(validInput().copy(fullName = "", phone = "1", email = "x"))

        assertEquals(FieldError.REQUIRED, errors.fullName)
        assertEquals(FieldError.INVALID_PHONE, errors.phone)
        assertEquals(FieldError.INVALID_EMAIL, errors.email)
    }
}