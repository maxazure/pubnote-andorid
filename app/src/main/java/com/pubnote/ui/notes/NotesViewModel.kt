package com.pubnote.ui.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pubnote.data.model.Note
import com.pubnote.data.model.Notebook
import com.pubnote.data.repository.NoteRepository
import com.pubnote.data.repository.NotebookRepository
import com.pubnote.util.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NotesUiState(
    val notes: List<Note> = emptyList(),
    val notebooks: List<Notebook> = emptyList(),
    val selectedNotebookId: Int? = null,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val currentPage: Int = 1,
    val totalPages: Int = 1,
    val hasMore: Boolean = false
)

@HiltViewModel
class NotesViewModel @Inject constructor(
    private val noteRepository: NoteRepository,
    private val notebookRepository: NotebookRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotesUiState())
    val uiState: StateFlow<NotesUiState> = _uiState.asStateFlow()

    private var isTrash = false
    private var isArchive = false

    init {
        loadNotebooks()
        loadNotes()
    }

    fun setMode(trash: Boolean = false, archive: Boolean = false) {
        isTrash = trash
        isArchive = archive
        loadNotes(refresh = true)
    }

    fun loadNotebooks() {
        viewModelScope.launch {
            when (val result = notebookRepository.getNotebooks()) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(notebooks = result.data)
                }
                is Result.Error -> {
                    // Ignore notebook loading errors
                }
                is Result.Loading -> {}
            }
        }
    }

    fun loadNotes(refresh: Boolean = false) {
        viewModelScope.launch {
            val currentState = _uiState.value
            val page = if (refresh) 1 else currentState.currentPage

            _uiState.value = currentState.copy(
                isLoading = page == 1 && currentState.notes.isEmpty(),
                isRefreshing = refresh,
                errorMessage = null
            )

            val result = noteRepository.getNotes(
                page = page,
                notebookId = currentState.selectedNotebookId,
                isArchived = if (isArchive) true else null,
                isDeleted = if (isTrash) true else null
            )

            when (result) {
                is Result.Success -> {
                    val response = result.data
                    val newNotes = if (refresh || page == 1) {
                        response.items
                    } else {
                        currentState.notes + response.items
                    }

                    _uiState.value = _uiState.value.copy(
                        notes = newNotes,
                        isLoading = false,
                        isRefreshing = false,
                        currentPage = response.page,
                        totalPages = response.pages,
                        hasMore = response.page < response.pages
                    )
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isRefreshing = false,
                        errorMessage = result.exception.message ?: "Failed to load notes"
                    )
                }
                is Result.Loading -> {}
            }
        }
    }

    fun loadMoreNotes() {
        val currentState = _uiState.value
        if (!currentState.hasMore || currentState.isLoading) return

        viewModelScope.launch {
            val nextPage = currentState.currentPage + 1

            val result = noteRepository.getNotes(
                page = nextPage,
                notebookId = currentState.selectedNotebookId,
                isArchived = if (isArchive) true else null,
                isDeleted = if (isTrash) true else null
            )

            when (result) {
                is Result.Success -> {
                    val response = result.data
                    _uiState.value = _uiState.value.copy(
                        notes = currentState.notes + response.items,
                        currentPage = response.page,
                        totalPages = response.pages,
                        hasMore = response.page < response.pages
                    )
                }
                is Result.Error -> {
                    // Ignore pagination errors
                }
                is Result.Loading -> {}
            }
        }
    }

    fun selectNotebook(notebookId: Int?) {
        _uiState.value = _uiState.value.copy(selectedNotebookId = notebookId)
        loadNotes(refresh = true)
    }

    fun deleteNote(noteId: Int) {
        viewModelScope.launch {
            when (noteRepository.deleteNote(noteId)) {
                is Result.Success -> {
                    loadNotes(refresh = true)
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "Failed to delete note"
                    )
                }
                is Result.Loading -> {}
            }
        }
    }

    fun restoreNote(noteId: Int) {
        viewModelScope.launch {
            when (noteRepository.restoreNote(noteId)) {
                is Result.Success -> {
                    loadNotes(refresh = true)
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "Failed to restore note"
                    )
                }
                is Result.Loading -> {}
            }
        }
    }

    fun archiveNote(noteId: Int) {
        viewModelScope.launch {
            when (noteRepository.archiveNote(noteId)) {
                is Result.Success -> {
                    loadNotes(refresh = true)
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "Failed to archive note"
                    )
                }
                is Result.Loading -> {}
            }
        }
    }

    fun unarchiveNote(noteId: Int) {
        viewModelScope.launch {
            when (noteRepository.unarchiveNote(noteId)) {
                is Result.Success -> {
                    loadNotes(refresh = true)
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "Failed to unarchive note"
                    )
                }
                is Result.Loading -> {}
            }
        }
    }

    fun pinNote(noteId: Int) {
        viewModelScope.launch {
            when (noteRepository.pinNote(noteId)) {
                is Result.Success -> {
                    loadNotes(refresh = true)
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "Failed to pin note"
                    )
                }
                is Result.Loading -> {}
            }
        }
    }

    fun unpinNote(noteId: Int) {
        viewModelScope.launch {
            when (noteRepository.unpinNote(noteId)) {
                is Result.Success -> {
                    loadNotes(refresh = true)
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "Failed to unpin note"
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
