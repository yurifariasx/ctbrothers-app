package com.yurifarias.ctbrothers.ui.plans

import android.content.Context
import androidx.annotation.StringRes
import com.yurifarias.ctbrothers.R
import com.yurifarias.ctbrothers.domain.model.Modality
import com.yurifarias.ctbrothers.domain.model.Plan
import com.yurifarias.ctbrothers.domain.validation.PlanFieldError

/** Nome em português de cada modalidade, para exibir na tela. */
@StringRes
fun Modality.labelRes(): Int = when (this) {
    Modality.MMA -> R.string.modality_mma
    Modality.BOXING -> R.string.modality_boxing
    Modality.MUAY_THAI -> R.string.modality_muay_thai
    Modality.JIU_JITSU -> R.string.modality_jiu_jitsu
    Modality.FUNCTIONAL -> R.string.modality_functional
}

/** Período de cobrança em palavras, a partir do número de meses (1 = Mensal, 3 = Trimestral...). */
fun billingMonthsLabel(context: Context, months: Int): String = when (months) {
    1 -> context.getString(R.string.billing_monthly)
    3 -> context.getString(R.string.billing_quarterly)
    6 -> context.getString(R.string.billing_semiannual)
    12 -> context.getString(R.string.billing_yearly)
    else -> context.getString(R.string.billing_every_n_months, months)
}

/** Período de cobrança do plano em palavras. */
fun Plan.billingLabel(context: Context): String = billingMonthsLabel(context, billingMonths)

/** Modalidades do plano separadas por " · ", sempre na mesma ordem. */
fun Plan.modalitiesLabel(context: Context): String =
    modalities
        .sortedBy { it.ordinal }
        .joinToString(" · ") { context.getString(it.labelRes()) }

/** Mensagem em português de cada erro de validação do plano, para exibir no campo. */
@StringRes
fun PlanFieldError.messageRes(): Int = when (this) {
    PlanFieldError.REQUIRED -> R.string.error_required
    PlanFieldError.NAME_TOO_SHORT -> R.string.error_name_too_short
    PlanFieldError.INVALID_PRICE -> R.string.error_invalid_price
    PlanFieldError.NO_MODALITY -> R.string.error_no_modality
}