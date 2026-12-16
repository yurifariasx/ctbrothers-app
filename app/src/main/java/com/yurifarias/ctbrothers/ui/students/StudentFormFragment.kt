package com.yurifarias.ctbrothers.ui.students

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
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.DateValidatorPointBackward
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.snackbar.Snackbar
import com.yurifarias.ctbrothers.R
import com.yurifarias.ctbrothers.databinding.FragmentStudentFormBinding
import com.yurifarias.ctbrothers.domain.model.StudentStatus
import com.yurifarias.ctbrothers.domain.validation.FieldError
import dagger.hilt.android.AndroidEntryPoint
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.launch
import androidx.navigation.fragment.navArgs

/** Tela de cadastro e de edição de aluno. */
@AndroidEntryPoint
class StudentFormFragment : Fragment(R.layout.fragment_student_form) {

    // O binding só existe entre onViewCreated e onDestroyView.
    private var _binding: FragmentStudentFormBinding? = null
    private val binding get() = _binding!!

    private val viewModel: StudentFormViewModel by viewModels()

    // Argumentos da navegação (o id do aluno). A classe é gerada pelo Safe Args.
    private val args: StudentFormFragmentArgs by navArgs()

    // Formato brasileiro de data, usado para mostrar no campo.
    private val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentStudentFormBinding.bind(view)

        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }
        binding.saveButton.setOnClickListener { viewModel.onSaveClick() }
        binding.manageEnrollmentButton.setOnClickListener {
            findNavController().navigate(
                StudentFormFragmentDirections.actionStudentFormToEnrollment(args.studentId),
            )
        }

        setupTextFields()
        setupBirthDate()
        setupStatusDropdown()

        // Observa o estado e os eventos só enquanto a tela está visível.
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { viewModel.uiState.collect(::render) }
                launch { viewModel.events.collect(::handleEvent) }
            }
        }
    }

    // A cada letra digitada, avisa o ViewModel.
    private fun setupTextFields() {
        binding.fullNameInput.doAfterTextChanged {
            viewModel.onFullNameChange(it?.toString().orEmpty())
        }
        binding.phoneInput.doAfterTextChanged {
            viewModel.onPhoneChange(it?.toString().orEmpty())
        }
        binding.emailInput.doAfterTextChanged {
            viewModel.onEmailChange(it?.toString().orEmpty())
        }
        binding.emergencyNameInput.doAfterTextChanged {
            viewModel.onEmergencyContactNameChange(it?.toString().orEmpty())
        }
        binding.emergencyPhoneInput.doAfterTextChanged {
            viewModel.onEmergencyContactPhoneChange(it?.toString().orEmpty())
        }
    }

    private fun setupBirthDate() {
        // O campo não é digitável: tocar nele (ou no ícone) abre o calendário.
        binding.birthDateInput.setOnClickListener { showDatePicker() }
        binding.birthDateLayout.setEndIconOnClickListener { showDatePicker() }

        // Se a tela girou com o calendário aberto, ele volta sem o listener.
        // Reconectamos para a data escolhida não se perder.
        @Suppress("UNCHECKED_CAST")
        (childFragmentManager.findFragmentByTag(DATE_PICKER_TAG) as? MaterialDatePicker<Long>)
            ?.let(::listenToDatePicker)
    }

    private fun setupStatusDropdown() {
        // As opções vêm do XML, na mesma ordem do enum StudentStatus.
        binding.statusInput.setOnItemClickListener { _, _, position, _ ->
            viewModel.onStatusChange(StudentStatus.entries[position])
        }
    }

    private fun showDatePicker() {
        // O calendário do Material trabalha com milissegundos em UTC.
        val selection = viewModel.uiState.value.input.birthDate
            ?.atStartOfDay(ZoneOffset.UTC)
            ?.toInstant()
            ?.toEpochMilli()

        // Datas futuras ficam bloqueadas no calendário.
        val constraints = CalendarConstraints.Builder()
            .setEnd(MaterialDatePicker.todayInUtcMilliseconds())
            .setValidator(DateValidatorPointBackward.now())
            .build()

        val picker = MaterialDatePicker.Builder.datePicker()
            .setTitleText(R.string.form_birth_date)
            .setSelection(selection)
            .setCalendarConstraints(constraints)
            .build()

        listenToDatePicker(picker)
        picker.show(childFragmentManager, DATE_PICKER_TAG)
    }

    private fun listenToDatePicker(picker: MaterialDatePicker<Long>) {
        picker.addOnPositiveButtonClickListener { millis ->
            val date = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
            viewModel.onBirthDateChange(date)
        }
    }

    // Desenha a tela a partir do estado: a tela não decide nada, só mostra.
    private fun render(state: StudentFormUiState) {
        binding.toolbar.setTitle(
            if (state.isEditing) R.string.form_title_edit else R.string.form_title_new,
        )
        binding.progress.isVisible = state.isLoading
        binding.content.isVisible = !state.isLoading
        binding.saveButton.isEnabled = !state.isLoading && !state.isSaving
        binding.statusLayout.isVisible = state.isEditing
        binding.manageEnrollmentButton.isVisible = state.isEditing

        val input = state.input
        binding.fullNameInput.setTextIfChanged(input.fullName)
        binding.phoneInput.setTextIfChanged(input.phone)
        binding.birthDateInput.setTextIfChanged(input.birthDate?.format(dateFormatter).orEmpty())
        binding.emailInput.setTextIfChanged(input.email)
        binding.emergencyNameInput.setTextIfChanged(input.emergencyContactName)
        binding.emergencyPhoneInput.setTextIfChanged(input.emergencyContactPhone)

        // O "false" evita filtrar a lista de opções ao trocar o texto.
        val statusLabel = getString(state.status.labelRes())
        if (binding.statusInput.text.toString() != statusLabel) {
            binding.statusInput.setText(statusLabel, false)
        }

        val errors = state.errors
        binding.fullNameLayout.error = errors.fullName.message()
        binding.phoneLayout.error = errors.phone.message()
        binding.birthDateLayout.error = errors.birthDate.message()
        binding.emailLayout.error = errors.email.message()
        binding.emergencyNameLayout.error = errors.emergencyContactName.message()
        binding.emergencyPhoneLayout.error = errors.emergencyContactPhone.message()
    }

    private fun handleEvent(event: StudentFormEvent) {
        when (event) {
            StudentFormEvent.Saved -> {
                Toast.makeText(requireContext(), R.string.form_saved, Toast.LENGTH_SHORT).show()
                findNavController().navigateUp()
            }

            StudentFormEvent.SaveFailed ->
                Snackbar.make(binding.root, R.string.form_save_failed, Snackbar.LENGTH_LONG).show()

            StudentFormEvent.StudentNotFound -> {
                Toast.makeText(requireContext(), R.string.form_student_not_found, Toast.LENGTH_SHORT)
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
    private fun FieldError?.message(): String? = this?.let { getString(it.messageRes()) }

    override fun onDestroyView() {
        // Libera o binding para não vazar memória.
        _binding = null
        super.onDestroyView()
    }

    private companion object {
        const val DATE_PICKER_TAG = "birth_date_picker"
    }
}