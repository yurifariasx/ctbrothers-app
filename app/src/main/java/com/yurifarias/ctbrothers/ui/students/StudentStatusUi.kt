package com.yurifarias.ctbrothers.ui.students

import androidx.annotation.StringRes
import com.yurifarias.ctbrothers.R
import com.yurifarias.ctbrothers.domain.model.StudentStatus

/** Texto em português de cada status, para exibir na tela. */
@StringRes
fun StudentStatus.labelRes(): Int = when (this) {
    StudentStatus.ACTIVE -> R.string.student_status_active
    StudentStatus.INACTIVE -> R.string.student_status_inactive
    StudentStatus.FROZEN -> R.string.student_status_frozen
}