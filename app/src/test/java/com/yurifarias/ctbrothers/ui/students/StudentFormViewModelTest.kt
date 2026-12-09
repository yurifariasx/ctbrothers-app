package com.yurifarias.ctbrothers.ui.students

import androidx.lifecycle.SavedStateHandle
import com.yurifarias.ctbrothers.data.repository.FakeStudentDao
import com.yurifarias.ctbrothers.data.repository.StudentRepositoryImpl
import com.yurifarias.ctbrothers.domain.model.Student
import com.yurifarias.ctbrothers.domain.model.StudentStatus
import com.yurifarias.ctbrothers.domain.validation.FieldError
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class StudentFormViewModelTest {

    // Repositório real com DAO falso em memória (sem banco de verdade).
    private val repository = StudentRepositoryImpl(FakeStudentDao())

    // Troca a thread principal do Android por uma de teste (veja StudentListViewModelTest).
    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // Sem id = aluno novo. Com id = edição (o id chega como na navegação).
    private fun createViewModel(studentId: Long? = null): StudentFormViewModel {
        val args = if (studentId == null) {
            emptyMap()
        } else {
            mapOf(StudentFormViewModel.STUDENT_ID_KEY to studentId)
        }
        return StudentFormViewModel(repository, SavedStateHandle(args))
    }

    // Preenche o formulário com dados válidos. Os espaços e a máscara são
    // de propósito, para testar a limpeza feita ao salvar.
    private fun StudentFormViewModel.fillValidForm() {
        onFullNameChange("  Aluno de Teste  ")
        onPhoneChange("(51) 99999-0000")
        onBirthDateChange(LocalDate.of(2000, 6, 15))
        onEmailChange("")
        onEmergencyContactNameChange("Contato de Teste")
        onEmergencyContactPhoneChange("(51) 98888-0000")
    }

    private suspend fun savedStudents() = repository.observeStudents().first()

    @Test
    fun `aluno novo comeca com formulario vazio`() = runTest {
        val state = createViewModel().uiState.value

        assertFalse(state.isEditing)
        assertFalse(state.isLoading)
        assertEquals("", state.input.fullName)
        assertEquals(StudentStatus.ACTIVE, state.status)
    }

    @Test
    fun `edicao carrega os dados do aluno`() = runTest {
        val id = repository.addStudent(existingStudent())

        val state = createViewModel(id).uiState.value

        assertTrue(state.isEditing)
        assertFalse(state.isLoading)
        assertEquals("Aluno Existente", state.input.fullName)
        assertEquals("51999991111", state.input.phone)
        assertEquals(StudentStatus.FROZEN, state.status)
    }

    @Test
    fun `edicao de aluno inexistente avisa que nao foi encontrado`() = runTest {
        val viewModel = createViewModel(studentId = 999)

        assertEquals(StudentFormEvent.StudentNotFound, viewModel.events.first())
    }

    @Test
    fun `erros nao aparecem antes de tentar salvar`() = runTest {
        val viewModel = createViewModel()

        viewModel.onFullNameChange("")

        assertFalse(viewModel.uiState.value.errors.hasErrors)
    }

    @Test
    fun `salvar com campos invalidos mostra os erros e nao grava`() = runTest {
        val viewModel = createViewModel()

        viewModel.onSaveClick()

        val state = viewModel.uiState.value
        assertTrue(state.showErrors)
        assertEquals(FieldError.REQUIRED, state.errors.fullName)
        assertEquals(FieldError.REQUIRED, state.errors.birthDate)
        assertTrue(savedStudents().isEmpty())
    }

    @Test
    fun `erro some assim que o campo e corrigido`() = runTest {
        val viewModel = createViewModel()
        viewModel.onSaveClick()

        viewModel.onFullNameChange("Aluno de Teste")

        val errors = viewModel.uiState.value.errors
        assertNull(errors.fullName)
        // Os outros campos continuam com erro.
        assertEquals(FieldError.REQUIRED, errors.phone)
    }

    @Test
    fun `salvar aluno novo grava os dados limpos e avisa`() = runTest {
        val viewModel = createViewModel()
        viewModel.fillValidForm()

        viewModel.onSaveClick()

        val saved = savedStudents().single()
        assertEquals("Aluno de Teste", saved.fullName)
        assertEquals("51999990000", saved.phone)
        assertEquals("51988880000", saved.emergencyContactPhone)
        // E-mail em branco vira nulo no modelo.
        assertNull(saved.email)
        assertEquals(StudentFormEvent.Saved, viewModel.events.first())
    }

    @Test
    fun `editar preserva id data de entrada e observacoes`() = runTest {
        val id = repository.addStudent(existingStudent())
        val viewModel = createViewModel(id)

        viewModel.onFullNameChange("Nome Corrigido")
        viewModel.onSaveClick()

        // Continua sendo um único aluno (atualizou, não duplicou).
        val saved = savedStudents().single()
        assertEquals(id, saved.id)
        assertEquals("Nome Corrigido", saved.fullName)
        assertEquals(LocalDate.of(2025, 3, 5), saved.joinedAt)
        assertEquals("Prefere treinar a noite", saved.notes)
        assertEquals(StudentFormEvent.Saved, viewModel.events.first())
    }

    @Test
    fun `status alterado e gravado`() = runTest {
        val id = repository.addStudent(existingStudent())
        val viewModel = createViewModel(id)

        viewModel.onStatusChange(StudentStatus.INACTIVE)
        viewModel.onSaveClick()

        assertEquals(StudentStatus.INACTIVE, savedStudents().single().status)
    }

    // Aluno fictício já cadastrado, usado nos testes de edição.
    private fun existingStudent() = Student(
        fullName = "Aluno Existente",
        phone = "51999991111",
        birthDate = LocalDate.of(1995, 8, 20),
        email = "existente@teste.com",
        emergencyContactName = "Contato Existente",
        emergencyContactPhone = "51988881111",
        status = StudentStatus.FROZEN,
        joinedAt = LocalDate.of(2025, 3, 5),
        notes = "Prefere treinar a noite",
    )
}