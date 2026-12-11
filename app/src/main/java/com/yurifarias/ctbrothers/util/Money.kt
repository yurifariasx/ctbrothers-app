package com.yurifarias.ctbrothers.util

import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

private val BRAZIL = Locale.forLanguageTag("pt-BR")

// Só pontos, com 1 ou 2 casas no final: é decimal ("150.50"), não milhar ("1.500").
private val DECIMAL_DOT = Regex("^\\d+\\.\\d{1,2}$")

/** Formata um valor em centavos como moeda brasileira (15000 vira "R$ 150,00"). */
fun Long.formatAsCurrency(): String =
    NumberFormat.getCurrencyInstance(BRAZIL).format(BigDecimal.valueOf(this, 2))

/** Formata um valor em centavos para um campo de texto, sem o símbolo (15000 vira "150,00"). */
fun Long.formatAsInput(): String =
    BigDecimal.valueOf(this, 2).toPlainString().replace('.', ',')

/**
 * Interpreta o texto digitado como um valor em reais e devolve em centavos.
 *
 * Aceita "150", "150,5", "150,50", "1.500,00", "R$ 150,00" e "150.50".
 * Devolve nulo se o texto não for um valor válido: vazio, letras, negativo
 * ou com mais de 2 casas decimais.
 */
fun String.toCentsOrNull(): Long? {
    val text = replace("R$", "").filterNot { it.isWhitespace() }
    if (text.isEmpty()) return null

    val normalized = when {
        // Com vírgula, ela é o separador decimal e os pontos são de milhar.
        ',' in text -> text.replace(".", "").replace(',', '.')
        DECIMAL_DOT.matches(text) -> text
        else -> text.replace(".", "")
    }
    // Barra sinais, letras e notação científica (ex.: "1e3").
    if (!normalized.all { it.isDigit() || it == '.' }) return null

    return try {
        val amount = BigDecimal(normalized)
        if (amount.scale() > 2) null else amount.movePointRight(2).longValueExact()
    } catch (e: NumberFormatException) {
        null
    } catch (e: ArithmeticException) {
        // Valor grande demais para caber em um Long.
        null
    }
}