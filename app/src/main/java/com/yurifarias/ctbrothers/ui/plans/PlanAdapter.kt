package com.yurifarias.ctbrothers.ui.plans

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.color.MaterialColors
import com.yurifarias.ctbrothers.R
import com.yurifarias.ctbrothers.databinding.ItemPlanBinding
import com.yurifarias.ctbrothers.domain.model.Plan
import com.yurifarias.ctbrothers.util.formatAsCurrency
import androidx.appcompat.R as AppCompatR
import com.google.android.material.R as MaterialR

/**
 * Desenha a lista de planos. O ListAdapter só atualiza os itens que mudaram.
 * [onPlanClick] é chamado quando o usuário toca em um plano.
 */
class PlanAdapter(
    private val onPlanClick: (Plan) -> Unit,
) : ListAdapter<Plan, PlanAdapter.PlanViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PlanViewHolder {
        val binding = ItemPlanBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PlanViewHolder(binding, onPlanClick)
    }

    override fun onBindViewHolder(holder: PlanViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class PlanViewHolder(
        private val binding: ItemPlanBinding,
        private val onPlanClick: (Plan) -> Unit,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(plan: Plan) {
            val context = binding.root.context

            binding.nameText.text = plan.name
            binding.priceText.text = context.getString(
                R.string.plan_price_and_billing,
                plan.priceInCents.formatAsCurrency(),
                plan.billingLabel(context),
            )
            binding.modalitiesText.text = plan.modalitiesLabel(context)
            binding.statusText.setText(
                if (plan.isActive) R.string.plan_status_active else R.string.plan_status_inactive,
            )
            binding.root.setOnClickListener { onPlanClick(plan) }

            // Ativo em verde (cor da marca); desativado em cinza discreto.
            val colorAttr = if (plan.isActive) {
                AppCompatR.attr.colorPrimary
            } else {
                MaterialR.attr.colorOnSurfaceVariant
            }
            binding.statusText.setTextColor(MaterialColors.getColor(binding.statusText, colorAttr))
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<Plan>() {
        // Mesmo plano = mesmo id.
        override fun areItemsTheSame(oldItem: Plan, newItem: Plan) = oldItem.id == newItem.id

        // Conteúdo igual = todos os campos iguais (data class).
        override fun areContentsTheSame(oldItem: Plan, newItem: Plan) = oldItem == newItem
    }
}