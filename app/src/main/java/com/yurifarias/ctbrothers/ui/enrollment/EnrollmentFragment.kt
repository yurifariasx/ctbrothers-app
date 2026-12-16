package com.yurifarias.ctbrothers.ui.enrollment

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.yurifarias.ctbrothers.R
import com.yurifarias.ctbrothers.databinding.FragmentEnrollmentBinding
import com.yurifarias.ctbrothers.domain.model.Enrollment
import com.yurifarias.ctbrothers.ui.plans.billingLabel
import com.yurifarias.ctbrothers.util.formatAsCurrency
import dagger.hilt.android.AndroidEntryPoint
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.launch

/** Tela de matrícula de um aluno: ver a atual, matricular em um plano e encerrar. */
@AndroidEntryPoint
class EnrollmentFragment : Fragment(R.layout.fragment_enrollment) {

    // O binding só existe entre onViewCreated e onDestroyView.
    private var _binding: FragmentEnrollmentBinding? = null
    private val binding get() = _binding!!

    private val viewModel: EnrollmentViewModel by viewModels()

    // Formato brasileiro de data, usado para mostrar na tela.
    private val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

    // Planos que estão no seletor agora, na mesma ordem das opções.
    private var shownPlanIds: List<Long> = emptyList()
    private var shownPlanLabels: List<String> = emptyList()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentEnrollmentBinding.bind(view)

        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }
        binding.enrollButton.setOnClickListener { viewModel.onEnrollClick() }
        binding.endButton.setOnClickListener { confirmEndEnrollment() }

        setupFields()

        // Observa o estado e os eventos só enquanto a tela está visível.
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { viewModel.uiState.collect(::render) }
                launch { viewModel.events.collect(::handleEvent) }
            }
        }
    }

    private fun setupFields() {
        // O toque em uma opção do seletor avisa o ViewModel.
        binding.planInput.setOnItemClickListener { _, _, position, _ ->
            shownPlanIds.getOrNull(position)?.let(viewModel::onPlanSelected)
        }

        // Dias de 1 a 28, para o vencimento existir em todos os meses.
        val dueDays = Enrollment.DUE_DAY_RANGE.map { it.toString() }.toTypedArray()
        binding.dueDayInput.setSimpleItems(dueDays)
        binding.dueDayInput.setOnItemClickListener { _, _, position, _ ->
            viewModel.onDueDayChange(Enrollment.DUE_DAY_RANGE.first + position)
        }

        // O campo de data não é digitável: tocar nele (ou no ícone) abre o calendário.
        binding.startDateInput.setOnClickListener { showStartDatePicker() }
        binding.startDateLayout.setEndIconOnClickListener { showStartDatePicker() }

        // Se a tela girou com o calendário aberto, ele volta sem o listener.
        // Reconectamos para a data escolhida não se perder.
        @Suppress("UNCHECKED_CAST")
        (childFragmentManager.findFragmentByTag(DATE_PICKER_TAG) as? MaterialDatePicker<Long>)
            ?.let(::listenToDatePicker)
    }

    private fun showStartDatePicker() {
        // O calendário do Material trabalha com milissegundos em UTC.
        val selection = viewModel.uiState.value.startDate
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()

        val picker = MaterialDatePicker.Builder.datePicker()
            .setTitleText(R.string.enrollment_start_date)
            .setSelection(selection)
            .build()

        listenToDatePicker(picker)
        picker.show(childFragmentManager, DATE_PICKER_TAG)
    }

    private fun listenToDatePicker(picker: MaterialDatePicker<Long>) {
        picker.addOnPositiveButtonClickListener { millis ->
            val date = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
            viewModel.onStartDateChange(date)
        }
    }

    // Pede confirmação antes de encerrar, porque a ação não tem "desfazer".
    private fun confirmEndEnrollment() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.enrollment_end_title)
            .setMessage(R.string.enrollment_end_message)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.enrollment_end_confirm) { _, _ ->
                viewModel.onEndEnrollmentConfirmed()
            }
            .show()
    }

    // Desenha a tela a partir do estado: a tela não decide nada, só mostra.
    private fun render(state: EnrollmentUiState) {
        binding.toolbar.subtitle = state.studentName
        binding.progress.isVisible = state.isLoading
        binding.content.isVisible = !state.isLoading

        binding.enrollButton.isEnabled = !state.isSaving
        binding.endButton.isEnabled = !state.isSaving

        val open = state.openEnrollment
        binding.currentCard.isVisible = open != null
        binding.newContainer.isVisible = open == null

        if (open != null) renderCurrent(state, open) else renderNewForm(state)
    }

    private fun renderCurrent(state: EnrollmentUiState, open: Enrollment) {
        val plan = state.openPlan
        binding.planNameText.text = plan?.name.orEmpty()
        binding.priceText.text = plan?.let {
            getString(
                R.string.plan_price_and_billing,
                it.priceInCents.formatAsCurrency(),
                it.billingLabel(requireContext()),
            )
        }.orEmpty()
        binding.sinceText.text =
            getString(R.string.enrollment_since, open.startDate.format(dateFormatter))
        binding.dueText.text = getString(R.string.enrollment_due_day, open.dueDay)
    }

    private fun renderNewForm(state: EnrollmentUiState) {
        val hasPlans = state.activePlans.isNotEmpty()
        binding.noPlansText.isVisible = !hasPlans
        binding.enrollFields.isVisible = hasPlans

        // Só recria as opções do seletor se os planos mudaram.
        val labels = state.activePlans.map {
            getString(R.string.enrollment_plan_option, it.name, it.priceInCents.formatAsCurrency())
        }
        if (labels != shownPlanLabels) {
            shownPlanLabels = labels
            shownPlanIds = state.activePlans.map { it.id }
            binding.planInput.setSimpleItems(labels.toTypedArray())
        }

        // O "false" evita filtrar a lista de opções ao trocar o texto.
        val selectedIndex = state.selectedPlanId?.let { shownPlanIds.indexOf(it) } ?: -1
        val selectedLabel = shownPlanLabels.getOrNull(selectedIndex).orEmpty()
        if (binding.planInput.text.toString() != selectedLabel) {
            binding.planInput.setText(selectedLabel, false)
        }

        binding.startDateInput.setTextIfChanged(state.startDate.format(dateFormatter))

        val dueDayText = state.dueDay.toString()
        if (binding.dueDayInput.text.toString() != dueDayText) {
            binding.dueDayInput.setText(dueDayText, false)
        }
    }

    private fun handleEvent(event: EnrollmentEvent) {
        val messageRes = when (event) {
            EnrollmentEvent.Enrolled -> R.string.enrollment_enrolled
            EnrollmentEvent.Ended -> R.string.enrollment_ended
            EnrollmentEvent.PlanNotChosen -> R.string.enrollment_error_choose_plan
            EnrollmentEvent.AlreadyEnrolled -> R.string.enrollment_error_already_enrolled
            EnrollmentEvent.PlanUnavailable -> R.string.enrollment_error_plan_unavailable
            EnrollmentEvent.EndBeforeStart -> R.string.enrollment_error_end_before_start
            EnrollmentEvent.Failed -> R.string.enrollment_error_failed
            EnrollmentEvent.StudentNotFound -> {
                Toast.makeText(requireContext(), R.string.form_student_not_found, Toast.LENGTH_SHORT)
                    .show()
                findNavController().navigateUp()
                return
            }
        }
        Snackbar.make(binding.root, messageRes, Snackbar.LENGTH_LONG).show()
    }

    // Só troca o texto se ele for diferente do que já está no campo.
    private fun TextView.setTextIfChanged(value: String) {
        if (text.toString() != value) setText(value)
    }

    override fun onDestroyView() {
        // As opções do seletor pertencem a esta tela (view): precisam ser refeitas
        // quando a tela for criada de novo.
        shownPlanIds = emptyList()
        shownPlanLabels = emptyList()
        // Libera o binding para não vazar memória.
        _binding = null
        super.onDestroyView()
    }

    private companion object {
        const val DATE_PICKER_TAG = "enrollment_start_date_picker"
    }
}