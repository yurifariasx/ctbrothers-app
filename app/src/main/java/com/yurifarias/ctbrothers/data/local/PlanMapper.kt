package com.yurifarias.ctbrothers.data.local

import com.yurifarias.ctbrothers.domain.model.Modality
import com.yurifarias.ctbrothers.domain.model.Plan

private const val MODALITY_SEPARATOR = ","

/** Converte a linha do banco no modelo de domínio. */
fun PlanEntity.toDomain(): Plan = Plan(
    id = id,
    name = name,
    priceInCents = priceInCents,
    billingMonths = billingMonths,
    modalities = modalities
        .split(MODALITY_SEPARATOR)
        .filter { it.isNotBlank() }
        .map { Modality.valueOf(it) }
        .toSet(),
    isActive = isActive,
)

/** Converte o modelo de domínio na linha a gravar. As modalidades saem sempre na mesma ordem. */
fun Plan.toEntity(): PlanEntity = PlanEntity(
    id = id,
    name = name,
    priceInCents = priceInCents,
    billingMonths = billingMonths,
    modalities = modalities
        .sortedBy { it.ordinal }
        .joinToString(MODALITY_SEPARATOR) { it.name },
    isActive = isActive,
)