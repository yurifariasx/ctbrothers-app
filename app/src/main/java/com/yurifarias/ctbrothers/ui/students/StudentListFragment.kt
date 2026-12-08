package com.yurifarias.ctbrothers.ui.students

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.yurifarias.ctbrothers.R
import com.yurifarias.ctbrothers.databinding.FragmentStudentListBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

/** Tela com a lista de alunos e a busca por nome. */
@AndroidEntryPoint
class StudentListFragment : Fragment(R.layout.fragment_student_list) {

    // O binding só existe entre onViewCreated e onDestroyView.
    private var _binding: FragmentStudentListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: StudentListViewModel by viewModels()
    private val adapter = StudentAdapter()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentStudentListBinding.bind(view)

        binding.studentsList.adapter = adapter

        // A cada letra digitada, avisa o ViewModel.
        binding.searchInput.doAfterTextChanged { text ->
            viewModel.onQueryChange(text?.toString().orEmpty())
        }

        // Observa o estado só enquanto a tela está visível (STARTED).
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect(::render)
            }
        }
    }

    // Desenha a tela a partir do estado: a tela não decide nada, só mostra.
    private fun render(state: StudentListUiState) {
        adapter.submitList(state.students)

        binding.emptyText.isVisible = !state.isLoading && state.students.isEmpty()
        binding.emptyText.setText(
            if (state.query.isBlank()) R.string.students_empty else R.string.students_empty_search,
        )
    }

    override fun onDestroyView() {
        // Libera o binding para não vazar memória.
        _binding = null
        super.onDestroyView()
    }
}