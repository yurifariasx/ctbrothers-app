package com.yurifarias.ctbrothers.data.local

import com.yurifarias.ctbrothers.domain.model.Enrollment
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class EnrollmentMapperTest {

    private val enrollment = Enrollment(
        id = 5,
        studentId = 7,
        planId = 3,
        startDate = LocalDate.of(2026, 1, 10),
        dueDay = 15,
        endDate = LocalDate.of(2026, 6, 30),
    )

    @Test
    fun `converter para entidade e voltar devolve a mesma matricula`() {
        assertEquals(enrollment, enrollment.toEntity().toDomain())
    }

    @Test
    fun `matricula em vigor mantem o termino nulo`() {
        val open = enrollment.copy(endDate = null)

        assertEquals(open, open.toEntity().toDomain())
    }
}