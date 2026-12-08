package com.yurifarias.ctbrothers.data.local

import androidx.room.TypeConverter
import java.time.LocalDate

/**
 * O SQLite não conhece `LocalDate`. Estes conversores ensinam o Room a
 * guardar a data como texto no formato ISO (ex.: "2000-06-15") e a ler de volta.
 *
 * O formato ISO é legível ao inspecionar o banco e ordena corretamente.
 */
class DateConverters {

    @TypeConverter
    fun localDateToString(date: LocalDate?): String? = date?.toString()

    @TypeConverter
    fun stringToLocalDate(value: String?): LocalDate? = value?.let(LocalDate::parse)
}