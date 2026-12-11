package com.yurifarias.ctbrothers.ui.plans

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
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
    private val adapter = PlanAdapter()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentPlanListBinding.bind(view)

        binding.plansList.adapter = adapter

        // Observa o estado só enquanto a tela está visível (STARTED).
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect(::render)
            }
        }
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
}