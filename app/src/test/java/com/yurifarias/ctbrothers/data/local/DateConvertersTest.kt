package com.yurifarias.ctbrothers.data.local

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DateConvertersTest {

    private val converters = DateConverters()

    @Test
    fun `data vira texto no formato ISO`() {
        val text = converters.localDateToString(LocalDate.of(2000, 6, 15))

        assertEquals("2000-06-15", text)
    }

    @Test
    fun `texto ISO volta para a mesma data`() {
        val date = converters.stringToLocalDate("2026-12-08")

        assertEquals(LocalDate.of(2026, 12, 8), date)
    }

    @Test
    fun `valores nulos continuam nulos`() {
        assertNull(converters.localDateToString(null))
        assertNull(converters.stringToLocalDate(null))
    }
}