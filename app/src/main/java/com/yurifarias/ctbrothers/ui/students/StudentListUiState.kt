package com.yurifarias.ctbrothers.ui.students

import com.yurifarias.ctbrothers.domain.model.Student

/** Tudo o que a tela de lista precisa para se desenhar. */
data class StudentListUiState(
    val students: List<Student> = emptyList(),
    /** Texto digitado na busca. */
    val query: String = "",
    /** Verdadeiro até a primeira lista chegar do banco. */
    val isLoading: Boolean = true,
)