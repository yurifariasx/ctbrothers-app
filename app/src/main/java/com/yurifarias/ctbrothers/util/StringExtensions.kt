package com.yurifarias.ctbrothers.util

/** Mantém só os dígitos do texto (ex.: "(51) 99999-0000" vira "51999990000"). */
fun String.onlyDigits(): String = filter { it.isDigit() }