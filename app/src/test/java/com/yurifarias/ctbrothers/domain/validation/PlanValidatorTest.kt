package com.yurifarias.ctbrothers.domain.validation

import com.yurifarias.ctbrothers.domain.model.Modality
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class PlanValidatorTest {

    // Formulário todo válido; cada teste muda só o campo que quer testar.
    private fun validInput() = PlanFormInput(
        name = "Plano de Teste",
        price = "150,00",
        billingMonths = 1,
        modalities = setOf(Modality.MMA),
    )

    @Test
    fun `formulario valido nao tem erros`() {
        assertFalse(PlanValidator.validate(validInput()).hasErrors)
    }

    @Test
    fun `nome vazio e obrigatorio`() {
        val errors = PlanValidator.validate(validInput().copy(name = "   "))

        assertEquals(PlanFieldError.REQUIRED, errors.name)
    }

    @Test
    fun `nome muito curto e recusado`() {
        val errors = PlanValidator.validate(validInput().copy(name = "ab"))

        assertEquals(PlanFieldError.NAME_TOO_SHORT, errors.name)
    }

    @Test
    fun `valor vazio e obrigatorio`() {
        val errors = PlanValidator.validate(validInput().copy(price = ""))

        assertEquals(PlanFieldError.REQUIRED, errors.price)
    }

    @Test
    fun `valor com letras e recusado`() {
        val errors = PlanValidator.validate(validInput().copy(price = "abc"))

        assertEquals(PlanFieldError.INVALID_PRICE, errors.price)
    }

    @Test
    fun `valor com tres casas decimais e recusado`() {
        val errors = PlanValidator.validate(validInput().copy(price = "150,555"))

        assertEquals(PlanFieldError.INVALID_PRICE, errors.price)
    }

    @Test
    fun `valor com milhar e virgula e aceito`() {
        val errors = PlanValidator.validate(validInput().copy(price = "1.500,00"))

        assertNull(errors.price)
    }

    @Test
    fun `valor zero e aceito para planos de cortesia`() {
        val errors = PlanValidator.validate(validInput().copy(price = "0"))

        assertNull(errors.price)
    }

    @Test
    fun `sem modalidade e recusado`() {
        val errors = PlanValidator.validate(validInput().copy(modalities = emptySet()))

        assertEquals(PlanFieldError.NO_MODALITY, errors.modalities)
    }

    @Test
    fun `varios erros sao reportados de uma vez`() {
        val errors = PlanValidator.validate(
            PlanFormInput(name = "", price = "x", modalities = emptySet()),
        )

        assertEquals(PlanFieldError.REQUIRED, errors.name)
        assertEquals(PlanFieldError.INVALID_PRICE, errors.price)
        assertEquals(PlanFieldError.NO_MODALITY, errors.modalities)
    }
}