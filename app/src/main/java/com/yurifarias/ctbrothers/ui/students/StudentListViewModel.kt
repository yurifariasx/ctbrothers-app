package com.yurifarias.ctbrothers.ui.students

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yurifarias.ctbrothers.domain.repository.StudentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class StudentListViewModel @Inject constructor(
    private val repository: StudentRepository,
) : ViewModel() {

    // Texto atual da busca. Cada mudança troca a consulta ao banco.
    private val query = MutableStateFlow("")

    /**
     * Estado da tela. Fica ativo enquanto a tela observa e por mais 5 segundos
     * depois disso, para sobreviver a uma rotação sem consultar o banco de novo.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<StudentListUiState> = query
        .flatMapLatest { text ->
            val students = if (text.isBlank()) {
                repository.observeStudents()
            } else {
                repository.searchStudents(text.trim())
            }
            students.map { list ->
                StudentListUiState(students = list, query = text, isLoading = false)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = StudentListUiState(),
        )

    /** Chamado pela tela a cada mudança no campo de busca. */
    fun onQueryChange(text: String) {
        query.value = text
    }
}