package com.yurifarias.ctbrothers.ui.students

import androidx.annotation.StringRes
import com.yurifarias.ctbrothers.R
import com.yurifarias.ctbrothers.domain.validation.FieldError

/** Mensagem em português de cada erro de validação, para exibir no campo. */
@StringRes
fun FieldError.messageRes(): Int = when (this) {
    FieldError.REQUIRED -> R.string.error_required
    FieldError.NAME_TOO_SHORT -> R.string.error_name_too_short
    FieldError.INVALID_PHONE -> R.string.error_invalid_phone
    FieldError.INVALID_EMAIL -> R.string.error_invalid_email
    FieldError.FUTURE_DATE -> R.string.error_future_date
    FieldError.TOO_OLD -> R.string.error_too_old
}