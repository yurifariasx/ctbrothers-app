package com.yurifarias.ctbrothers.ui.plans

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.google.android.material.checkbox.MaterialCheckBox
import com.google.android.material.snackbar.Snackbar
import com.yurifarias.ctbrothers.R
import com.yurifarias.ctbrothers.databinding.FragmentPlanFormBinding
import com.yurifarias.ctbrothers.domain.model.Modality
import com.yurifarias.ctbrothers.domain.validation.PlanFieldError
import com.yurifarias.ctbrothers.domain.validation.PlanFormInput
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

/** Tela de cadastro e de edição de plano. */
@AndroidEntryPoint
class PlanFormFragment : Fragment(R.layout.fragment_plan_form) {

    // O binding só existe entre onViewCreated e onDestroyView.
    private var _binding: FragmentPlanFormBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PlanFormViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentPlanFormBinding.bind(view)

        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }
        binding.saveButton.setOnClickListener { viewModel.onSaveClick() }

        setupFields()

        // Observa o estado e os eventos só enquanto a tela está visível.
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { viewModel.uiState.collect(::render) }
                launch { viewModel.events.collect(::handleEvent) }
            }
        }
    }

    // Cada modalidade com a sua caixa de seleção.
    private fun modalityChecks(): Map<Modality, MaterialCheckBox> = mapOf(
        Modality.MMA to binding.mmaCheck,
        Modality.BOXING to binding.boxingCheck,
        Modality.MUAY_THAI to binding.muayThaiCheck,
        Modality.JIU_JITSU to binding.jiuJitsuCheck,
        Modality.FUNCTIONAL to binding.functionalCheck,
    )

    private fun setupFields() {
        // A cada letra digitada, avisa o ViewModel.
        binding.nameInput.doAfterTextChanged {
            viewModel.onNameChange(it?.toString().orEmpty())
        }
        binding.priceInput.doAfterTextChanged {
            viewModel.onPriceChange(it?.toString().orEmpty())
        }

        // As opções vêm do XML, na mesma ordem de BILLING_MONTHS_OPTIONS.
        binding.billingInput.setOnItemClickListener { _, _, position, _ ->
            viewModel.onBillingMonthsChange(PlanFormInput.BILLING_MONTHS_OPTIONS[position])
        }

        // Usamos o clique (e não o "mudou") para só reagir ao usuário, e não
        // quando a própria tela marca a caixa ao desenhar o estado.
        modalityChecks().forEach { (modality, check) ->
            check.setOnClickListener { viewModel.onModalityChange(modality, check.isChecked) }
        }
        binding.activeSwitch.setOnClickListener {
            viewModel.onActiveChange(binding.activeSwitch.isChecked)
        }
    }

    // Desenha a tela a partir do estado: a tela não decide nada, só mostra.
    private fun render(state: PlanFormUiState) {
        binding.toolbar.setTitle(
            if (state.isEditing) R.string.plan_form_title_edit else R.string.plan_form_title_new,
        )
        binding.progress.isVisible = state.isLoading
        binding.content.isVisible = !state.isLoading
        binding.saveButton.isEnabled = !state.isLoading && !state.isSaving
        binding.activeContainer.isVisible = state.isEditing

        val input = state.input
        binding.nameInput.setTextIfChanged(input.name)
        binding.priceInput.setTextIfChanged(input.price)

        // O "false" evita filtrar a lista de opções ao trocar o texto.
        val billingLabel = billingMonthsLabel(requireContext(), input.billingMonths)
        if (binding.billingInput.text.toString() != billingLabel) {
            binding.billingInput.setText(billingLabel, false)
        }

        modalityChecks().forEach { (modality, check) ->
            val selected = modality in input.modalities
            if (check.isChecked != selected) check.isChecked = selected
        }
        if (binding.activeSwitch.isChecked != input.isActive) {
            binding.activeSwitch.isChecked = input.isActive
        }

        val errors = state.errors
        binding.nameLayout.error = errors.name.message()
        binding.priceLayout.error = errors.price.message()
        binding.modalitiesError.isVisible = errors.modalities != null
        binding.modalitiesError.text = errors.modalities.message()
    }

    private fun handleEvent(event: PlanFormEvent) {
        when (event) {
            PlanFormEvent.Saved -> {
                Toast.makeText(requireContext(), R.string.plan_form_saved, Toast.LENGTH_SHORT).show()
                findNavController().navigateUp()
            }

            PlanFormEvent.SaveFailed ->
                Snackbar.make(binding.root, R.string.form_save_failed, Snackbar.LENGTH_LONG).show()

            PlanFormEvent.PlanNotFound -> {
                Toast.makeText(requireContext(), R.string.plan_form_not_found, Toast.LENGTH_SHORT)
                    .show()
                findNavController().navigateUp()
            }
        }
    }

    // Só troca o texto se ele for diferente do que já está no campo. Sem isso,
    // o cursor pularia para o início a cada letra digitada.
    private fun TextView.setTextIfChanged(value: String) {
        if (text.toString() != value) setText(value)
    }

    // Converte o erro (se houver) na mensagem a mostrar; nulo esconde o erro.
    private fun PlanFieldError?.message(): String? = this?.let { getString(it.messageRes()) }

    override fun onDestroyView() {
        // Libera o binding para não vazar memória.
        _binding = null
        super.onDestroyView()
    }
}