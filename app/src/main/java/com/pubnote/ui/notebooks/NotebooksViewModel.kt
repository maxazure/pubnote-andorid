package com.pubnote.ui.notebooks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pubnote.data.model.Notebook
import com.pubnote.data.repository.NotebookRepository
import com.pubnote.util.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NotebooksUiState(
    val notebooks: List<Notebook> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isCreating: Boolean = false,
    val isDeleting: Boolean = false
)

@HiltViewModel
class NotebooksViewModel @Inject constructor(
    private val notebookRepository: NotebookRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotebooksUiState())
    val uiState: StateFlow<NotebooksUiState> = _uiState.asStateFlow()

    init {
        loadNotebooks()
    }

    fun loadNotebooks() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            when (val result = notebookRepository.getNotebooks()) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        notebooks = result.data
                    )
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Failed to load notebooks"
                    )
                }
                is Result.Loading -> {}
            }
        }
    }

    fun createNotebook(name: String, description: String?) {
        if (name.isBlank()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Notebook name cannot be empty")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isCreating = true, errorMessage = null)

            when (val result = notebookRepository.createNotebook(name, description)) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(isCreating = false)
                    loadNotebooks()
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isCreating = false,
                        errorMessage = "Failed to create notebook"
                    )
                }
                is Result.Loading -> {}
            }
        }
    }

    fun updateNotebook(notebookId: Int, name: String?, description: String?) {
        viewModelScope.launch {
            when (val result = notebookRepository.updateNotebook(notebookId, name, description)) {
                is Result.Success -> {
                    loadNotebooks()
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "Failed to update notebook"
                    )
                }
                is Result.Loading -> {}
            }
        }
    }

    fun deleteNotebook(notebookId: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isDeleting = true, errorMessage = null)

            when (val result = notebookRepository.deleteNotebook(notebookId)) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(isDeleting = false)
                    loadNotebooks()
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isDeleting = false,
                        errorMessage = "Failed to delete notebook. It may contain notes."
                    )
                }
                is Result.Loading -> {}
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}
