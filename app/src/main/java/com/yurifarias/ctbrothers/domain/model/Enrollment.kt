package com.yurifarias.ctbrothers.domain.model

import java.time.LocalDate

/**
 * Matrícula: liga um aluno a um plano.
 *
 * Um [id] igual a 0 significa que a matrícula ainda não foi salva no banco.
 */
data class Enrollment(
    val id: Long = 0,
    val studentId: Long,
    val planId: Long,
    val startDate: LocalDate,
    /** Dia do mês em que a mensalidade vence (de 1 a 28, para existir em todos os meses). */
    val dueDay: Int,
    /** Último dia da matrícula; nulo enquanto ela está em vigor. */
    val endDate: LocalDate? = null,
) {
    init {
        require(dueDay in DUE_DAY_RANGE) { "O dia de vencimento deve estar entre 1 e 28" }
        require(endDate == null || !endDate.isBefore(startDate)) {
            "O término não pode ser antes do início"
        }
    }

    /** Verdadeiro enquanto a matrícula está em vigor (sem data de término). */
    val isOpen: Boolean
        get() = endDate == null

    companion object {
        val DUE_DAY_RANGE = 1..28
    }
}