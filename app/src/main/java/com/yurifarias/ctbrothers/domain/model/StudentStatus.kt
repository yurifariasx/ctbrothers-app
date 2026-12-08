package com.yurifarias.ctbrothers.domain.model

/** Situação da matrícula do aluno na academia. */
enum class StudentStatus {
    /** Está treinando e com a matrícula em dia. */
    ACTIVE,

    /** Não frequenta mais a academia. */
    INACTIVE,

    /** Matrícula temporariamente suspensa (lesão, viagem etc.). */
    FROZEN,
}