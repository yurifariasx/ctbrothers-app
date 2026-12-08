package com.yurifarias.ctbrothers.ui.students

import com.yurifarias.ctbrothers.data.repository.FakeStudentDao
import com.yurifarias.ctbrothers.data.repository.StudentRepositoryImpl
import com.yurifarias.ctbrothers.domain.model.Student
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class StudentListViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()

    // Repositório real, mas com o DAO falso em memória (sem banco de verdade).
    private val repository = StudentRepositoryImpl(FakeStudentDao())

    // No computador não existe a thread principal do Android (Dispatchers.Main).
    // Trocamos por um dispatcher de teste antes de cada teste e devolvemos depois.
    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun newStudent(fullName: String) = Student(
        fullName = fullName,
        phone = "51999990000",
        birthDate = LocalDate.of(2000, 6, 15),
        emergencyContactName = "Contato de Teste",
        emergencyContactPhone = "51988880000",
        joinedAt = LocalDate.of(2026, 1, 10),
    )

    @Test
    fun `estado inicial esta carregando`() = runTest {
        val viewModel = StudentListViewModel(repository)

        assertTrue(viewModel.uiState.value.isLoading)
    }

    @Test
    fun `mostra os alunos em ordem alfabetica`() = runTest {
        repository.addStudent(newStudent("carlos"))
        repository.addStudent(newStudent("Ana"))
        val viewModel = StudentListViewModel(repository)
        // O estado só é calculado enquanto alguém estiver observando.
        backgroundScope.launch(dispatcher) { viewModel.uiState.collect {} }

        val state = viewModel.uiState.value

        assertFalse(state.isLoading)
        assertEquals(listOf("Ana", "carlos"), state.students.map { it.fullName })
    }

    @Test
    fun `busca filtra os alunos pelo nome`() = runTest {
        repository.addStudent(newStudent("Ana Souza"))
        repository.addStudent(newStudent("Carlos Pereira"))
        val viewModel = StudentListViewModel(repository)
        backgroundScope.launch(dispatcher) { viewModel.uiState.collect {} }

        viewModel.onQueryChange("souza")

        val state = viewModel.uiState.value
        assertEquals("souza", state.query)
        assertEquals(listOf("Ana Souza"), state.students.map { it.fullName })
    }

    @Test
    fun `limpar a busca mostra todos os alunos de novo`() = runTest {
        repository.addStudent(newStudent("Ana Souza"))
        repository.addStudent(newStudent("Carlos Pereira"))
        val viewModel = StudentListViewModel(repository)
        backgroundScope.launch(dispatcher) { viewModel.uiState.collect {} }

        viewModel.onQueryChange("souza")
        viewModel.onQueryChange("")

        assertEquals(2, viewModel.uiState.value.students.size)
    }
}