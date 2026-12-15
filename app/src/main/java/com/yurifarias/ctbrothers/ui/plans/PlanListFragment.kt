package com.yurifarias.ctbrothers.ui.plans

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.yurifarias.ctbrothers.R
import com.yurifarias.ctbrothers.databinding.FragmentPlanListBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

/** Tela com a lista de planos da academia. */
@AndroidEntryPoint
class PlanListFragment : Fragment(R.layout.fragment_plan_list) {

    // O binding só existe entre onViewCreated e onDestroyView.
    private var _binding: FragmentPlanListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PlanListViewModel by viewModels()

    // Tocar em um plano abre o formulário de edição.
    private val adapter = PlanAdapter { plan -> openForm(plan.id) }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentPlanListBinding.bind(view)

        binding.plansList.adapter = adapter

        // O botão de adicionar abre o formulário vazio (id 0 = plano novo).
        binding.addPlanButton.setOnClickListener { openForm(NEW_PLAN_ID) }

        // Observa o estado só enquanto a tela está visível (STARTED).
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect(::render)
            }
        }
    }

    private fun openForm(planId: Long) {
        findNavController().navigate(PlanListFragmentDirections.actionPlanListToPlanForm(planId))
    }

    // Desenha a tela a partir do estado: a tela não decide nada, só mostra.
    private fun render(state: PlanListUiState) {
        adapter.submitList(state.plans)
        binding.emptyText.isVisible = !state.isLoading && state.plans.isEmpty()
    }

    override fun onDestroyView() {
        // Libera o binding para não vazar memória.
        _binding = null
        super.onDestroyView()
    }

    private companion object {
        const val NEW_PLAN_ID = 0L
    }
}