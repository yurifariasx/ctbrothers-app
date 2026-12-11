package com.yurifarias.ctbrothers.ui.plans

import android.content.Context
import androidx.annotation.StringRes
import com.yurifarias.ctbrothers.R
import com.yurifarias.ctbrothers.domain.model.Modality
import com.yurifarias.ctbrothers.domain.model.Plan

/** Nome em português de cada modalidade, para exibir na tela. */
@StringRes
fun Modality.labelRes(): Int = when (this) {
    Modality.MMA -> R.string.modality_mma
    Modality.BOXING -> R.string.modality_boxing
    Modality.MUAY_THAI -> R.string.modality_muay_thai
    Modality.JIU_JITSU -> R.string.modality_jiu_jitsu
    Modality.FUNCTIONAL -> R.string.modality_functional
}

/** Período de cobrança em palavras (1 = Mensal, 3 = Trimestral...). */
fun Plan.billingLabel(context: Context): String = when (billingMonths) {
    1 -> context.getString(R.string.billing_monthly)
    3 -> context.getString(R.string.billing_quarterly)
    6 -> context.getString(R.string.billing_semiannual)
    12 -> context.getString(R.string.billing_yearly)
    else -> context.getString(R.string.billing_every_n_months, billingMonths)
}

/** Modalidades do plano separadas por " · ", sempre na mesma ordem. */
fun Plan.modalitiesLabel(context: Context): String =
    modalities
        .sortedBy { it.ordinal }
        .joinToString(" · ") { context.getString(it.labelRes()) }