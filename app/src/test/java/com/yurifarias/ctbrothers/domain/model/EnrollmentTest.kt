package com.yurifarias.ctbrothers.domain.model

import java.time.LocalDate
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EnrollmentTest {

    private val startDate = LocalDate.of(2026, 1, 10)

    // Matrícula fictícia; cada teste muda só o vencimento e o término.
    private fun enrollment(dueDay: Int = 10, endDate: LocalDate? = null) = Enrollment(
        studentId = 1,
        planId = 1,
        startDate = startDate,
        dueDay = dueDay,
        endDate = endDate,
    )

    @Test
    fun `matricula sem data de termino esta em vigor`() {
        assertTrue(enrollment().isOpen)
    }

    @Test
    fun `matricula com data de termino nao esta em vigor`() {
        assertFalse(enrollment(endDate = LocalDate.of(2026, 6, 30)).isOpen)
    }

    @Test
    fun `termino no mesmo dia do inicio e aceito`() {
        assertFalse(enrollment(endDate = startDate).isOpen)
    }

    @Test
    fun `dias de vencimento 1 e 28 sao aceitos`() {
        enrollment(dueDay = 1)
        enrollment(dueDay = 28)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `dia de vencimento zero e recusado`() {
        enrollment(dueDay = 0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `dia de vencimento 29 e recusado`() {
        enrollment(dueDay = 29)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `termino antes do inicio e recusado`() {
        enrollment(endDate = startDate.minusDays(1))
    }
}