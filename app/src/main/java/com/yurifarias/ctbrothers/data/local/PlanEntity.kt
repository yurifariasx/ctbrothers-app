package com.yurifarias.ctbrothers.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/** Linha da tabela `plans` no banco de dados. */
@Entity(tableName = "plans")
data class PlanEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val name: String,

    @ColumnInfo(name = "price_in_cents")
    val priceInCents: Long,

    @ColumnInfo(name = "billing_months")
    val billingMonths: Int,

    // Modalidades guardadas como texto separado por vírgula (ex.: "MMA,BOXING").
    // Quem converte de e para o conjunto de modalidades é o mapper.
    val modalities: String,

    @ColumnInfo(name = "is_active")
    val isActive: Boolean,
)