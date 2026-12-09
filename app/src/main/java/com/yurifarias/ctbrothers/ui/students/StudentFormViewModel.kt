package com.yurifarias.ctbrothers.ui.students

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yurifarias.ctbrothers.domain.model.Student
import com.yurifarias.ctbrothers.domain.model.StudentStatus
import com.yurifarias.ctbrothers.domain.repository.StudentRepository
import com.yurifarias.ctbrothers.domain.validation.StudentFormInput
import com.yurifarias.ctbrothers.domain.validation.StudentValidator
import com.yurifarias.ctbrothers.util.onlyDigits
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Cuida do formulário de cadastro e de edição de aluno. */
@HiltViewModel
class StudentFormViewModel @Inject constructor(
    private val repository: StudentRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    // Id do aluno vindo da navegação. 0 significa "aluno novo".
    private val studentId: Long = savedStateHandle.get<Long>(STUDENT_ID_KEY) ?: NEW_STUDENT_ID

    private val _uiState = MutableStateFlow(
        StudentFormUiState(
            isEditing = studentId != NEW_STUDENT_ID,
            isLoading = studentId != NEW_STUDENT_ID,
        ),
    )
    val uiState: StateFlow<StudentFormUiState> = _uiState.asStateFlow()

    // Canal de eventos únicos: cada evento é entregue uma vez só.
    private val _events = Channel<StudentFormEvent>(Channel.BUFFERED)
    val events: Flow<StudentFormEvent> = _events.receiveAsFlow()

    // Aluno como estava no banco. Serve para preservar o id, a data de entrada
    // e as observações quando o cadastro é editado.
    private var original: Student? = null

    init {
        if (studentId != NEW_STUDENT_ID) loadStudent()
    }

    private fun loadStudent() {
        viewModelScope.launch {
            val student = repository.getStudent(studentId)
            if (student == null) {
                _events.send(StudentFormEvent.StudentNotFound)
                return@launch
            }
            original = student
            _uiState.update {
                it.copy(
                    input = student.toFormInput(),
                    status = student.status,
                    isLoading = false,
                )
            }
        }
    }

    fun onFullNameChange(text: String) = updateInput { it.copy(fullName = text) }

    fun onPhoneChange(text: String) = updateInput { it.copy(phone = text) }

    fun onBirthDateChange(date: LocalDate?) = updateInput { it.copy(birthDate = date) }

    fun onEmailChange(text: String) = updateInput { it.copy(email = text) }

    fun onEmergencyContactNameChange(text: String) =
        updateInput { it.copy(emergencyContactName = text) }

    fun onEmergencyContactPhoneChange(text: String) =
        updateInput { it.copy(emergencyContactPhone = text) }

    fun onStatusChange(status: StudentStatus) {
        _uiState.update { it.copy(status = status) }
    }

    /** Valida o formulário e, se estiver tudo certo, grava o aluno. */
    fun onSaveClick() {
        val state = _uiState.value
        // Ignora cliques repetidos durante o carregamento ou a gravação.
        if (state.isLoading || state.isSaving) return

        val errors = StudentValidator.validate(state.input)
        if (errors.hasErrors) {
            _uiState.update { it.copy(errors = errors, showErrors = true) }
            return
        }

        _uiState.update { it.copy(errors = errors, showErrors = true, isSaving = true) }
        viewModelScope.launch {
            try {
                val student = buildStudent(state.input, state.status)
                if (original == null) {
                    repository.addStudent(student)
                } else {
                    repository.updateStudent(student)
                }
                _events.send(StudentFormEvent.Saved)
            } catch (e: CancellationException) {
                // Cancelamento não é erro: precisa continuar subindo.
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(isSaving = false) }
                _events.send(StudentFormEvent.SaveFailed)
            }
        }
    }

    // Aplica a mudança no texto digitado e, se os erros já estão visíveis,
    // recalcula para eles sumirem assim que o campo for corrigido.
    private fun updateInput(transform: (StudentFormInput) -> StudentFormInput) {
        _uiState.update { state ->
            val input = transform(state.input)
            val errors = if (state.showErrors) StudentValidator.validate(input) else state.errors
            state.copy(input = input, errors = errors)
        }
    }

    // Monta o aluno a ser gravado, limpando espaços e deixando só dígitos nos telefones.
    private fun buildStudent(input: StudentFormInput, status: StudentStatus): Student {
        val base = original
        return Student(
            id = base?.id ?: 0,
            fullName = input.fullName.trim(),
            phone = input.phone.onlyDigits(),
            // A validação já garantiu que a data existe.
            birthDate = requireNotNull(input.birthDate),
            email = input.email.trim().ifBlank { null },
            emergencyContactName = input.emergencyContactName.trim(),
            emergencyContactPhone = input.emergencyContactPhone.onlyDigits(),
            status = status,
            joinedAt = base?.joinedAt ?: LocalDate.now(),
            notes = base?.notes,
        )
    }

    private fun Student.toFormInput() = StudentFormInput(
        fullName = fullName,
        phone = phone,
        birthDate = birthDate,
        email = email.orEmpty(),
        emergencyContactName = emergencyContactName,
        emergencyContactPhone = emergencyContactPhone,
    )

    companion object {
        /** Nome do argumento de navegação com o id do aluno (a tela usará o mesmo nome). */
        const val STUDENT_ID_KEY = "studentId"

        private const val NEW_STUDENT_ID = 0L
    }
}