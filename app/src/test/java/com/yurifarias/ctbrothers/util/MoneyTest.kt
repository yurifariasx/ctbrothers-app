package com.yurifarias.ctbrothers.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MoneyTest {

    // O Java usa um espaço "especial" entre o R$ e o valor. Trocamos por um
    // espaço comum para o teste não depender dessa diferença.
    private fun String.normalizeSpaces() = replace('\u00A0', ' ').replace('\u202F', ' ')

    @Test
    fun `formata centavos como moeda brasileira`() {
        assertEquals("R$ 150,00", 15_000L.formatAsCurrency().normalizeSpaces())
    }

    @Test
    fun `formata valores menores que um real`() {
        assertEquals("R$ 0,99", 99L.formatAsCurrency().normalizeSpaces())
    }

    @Test
    fun `formata zero`() {
        assertEquals("R$ 0,00", 0L.formatAsCurrency().normalizeSpaces())
    }

    @Test
    fun `formata milhares com ponto`() {
        assertEquals("R$ 1.234,56", 123_456L.formatAsCurrency().normalizeSpaces())
    }

    @Test
    fun `formata para campo de texto sem simbolo`() {
        assertEquals("150,00", 15_000L.formatAsInput())
        assertEquals("0,05", 5L.formatAsInput())
    }

    @Test
    fun `numero inteiro e interpretado como reais`() {
        assertEquals(15_000L, "150".toCentsOrNull())
    }

    @Test
    fun `virgula e separador decimal`() {
        assertEquals(15_050L, "150,5".toCentsOrNull())
        assertEquals(15_050L, "150,50".toCentsOrNull())
    }

    @Test
    fun `ponto de milhar com virgula decimal`() {
        assertEquals(150_000L, "1.500,00".toCentsOrNull())
    }

    @Test
    fun `ponto com duas casas e decimal`() {
        assertEquals(15_050L, "150.50".toCentsOrNull())
    }

    @Test
    fun `ponto com tres casas e milhar`() {
        assertEquals(150_000L, "1.500".toCentsOrNull())
    }

    @Test
    fun `simbolo e espacos sao ignorados`() {
        assertEquals(15_000L, "R$ 150,00".toCentsOrNull())
    }

    @Test
    fun `zero e aceito`() {
        assertEquals(0L, "0".toCentsOrNull())
    }

    @Test
    fun `texto vazio devolve nulo`() {
        assertNull("".toCentsOrNull())
        assertNull("   ".toCentsOrNull())
    }

    @Test
    fun `letras devolvem nulo`() {
        assertNull("abc".toCentsOrNull())
        assertNull("1e3".toCentsOrNull())
    }

    @Test
    fun `valor negativo devolve nulo`() {
        assertNull("-10".toCentsOrNull())
    }

    @Test
    fun `mais de duas casas decimais devolve nulo`() {
        assertNull("150,555".toCentsOrNull())
    }

    @Test
    fun `valor grande demais devolve nulo`() {
        assertNull("99999999999999999999".toCentsOrNull())
    }

    @Test
    fun `valor formatado para o campo volta ao mesmo valor`() {
        assertEquals(12_345L, 12_345L.formatAsInput().toCentsOrNull())
    }
}