package com.pubnote.ui.editor

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pubnote.data.model.Note
import com.pubnote.data.model.NoteImage
import com.pubnote.data.model.Notebook
import com.pubnote.data.model.Tag
import com.pubnote.data.repository.NoteRepository
import com.pubnote.data.repository.NotebookRepository
import com.pubnote.data.repository.TagRepository
import com.pubnote.util.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NoteEditorUiState(
    val noteId: Int? = null,
    val title: String = "",
    val content: String = "",
    val notebookId: Int? = null,
    val selectedTagIds: List<Int> = emptyList(),
    val isPinned: Boolean = false,
    val images: List<NoteImage> = emptyList(),
    val notebooks: List<Notebook> = emptyList(),
    val tags: List<Tag> = emptyList(),
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isUploading: Boolean = false,
    val errorMessage: String? = null,
    val isSaved: Boolean = false,
    val hasChanges: Boolean = false
)

@HiltViewModel
class NoteEditorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val noteRepository: NoteRepository,
    private val notebookRepository: NotebookRepository,
    private val tagRepository: TagRepository
) : ViewModel() {

    private val noteId: Int? = savedStateHandle.get<Int>("noteId")?.takeIf { it != -1 }

    private val _uiState = MutableStateFlow(NoteEditorUiState(noteId = noteId))
    val uiState: StateFlow<NoteEditorUiState> = _uiState.asStateFlow()

    private var originalTitle = ""
    private var originalContent = ""

    init {
        loadNotebooks()
        loadTags()
        if (noteId != null) {
            loadNote(noteId)
        }
    }

    private fun loadNote(noteId: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            when (val result = noteRepository.getNote(noteId)) {
                is Result.Success -> {
                    val note = result.data
                    originalTitle = note.title
                    originalContent = note.content
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        title = note.title,
                        content = note.content,
                        notebookId = note.notebookId,
                        selectedTagIds = note.tags.map { it.id },
                        isPinned = note.isPinned
                    )
                    loadImages(noteId)
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Failed to load note"
                    )
                }
                is Result.Loading -> {}
            }
        }
    }

    private fun loadImages(noteId: Int) {
        viewModelScope.launch {
            when (val result = noteRepository.getNoteImages(noteId)) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(images = result.data)
                }
                is Result.Error -> {
                    // Ignore image loading errors
                }
                is Result.Loading -> {}
            }
        }
    }

    private fun loadNotebooks() {
        viewModelScope.launch {
            when (val result = notebookRepository.getNotebooks()) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(notebooks = result.data)
                }
                is Result.Error -> {}
                is Result.Loading -> {}
            }
        }
    }

    private fun loadTags() {
        viewModelScope.launch {
            when (val result = tagRepository.getTags()) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(tags = result.data)
                }
                is Result.Error -> {}
                is Result.Loading -> {}
            }
        }
    }

    fun updateTitle(title: String) {
        _uiState.value = _uiState.value.copy(
            title = title,
            hasChanges = title != originalTitle || _uiState.value.content != originalContent
        )
    }

    fun updateContent(content: String) {
        _uiState.value = _uiState.value.copy(
            content = content,
            hasChanges = _uiState.value.title != originalTitle || content != originalContent
        )
    }

    fun selectNotebook(notebookId: Int?) {
        _uiState.value = _uiState.value.copy(notebookId = notebookId, hasChanges = true)
    }

    fun toggleTag(tagId: Int) {
        val currentTags = _uiState.value.selectedTagIds.toMutableList()
        if (currentTags.contains(tagId)) {
            currentTags.remove(tagId)
        } else {
            currentTags.add(tagId)
        }
        _uiState.value = _uiState.value.copy(selectedTagIds = currentTags, hasChanges = true)
    }

    fun togglePin() {
        _uiState.value = _uiState.value.copy(
            isPinned = !_uiState.value.isPinned,
            hasChanges = true
        )
    }

    fun saveNote() {
        val currentState = _uiState.value
        if (currentState.title.isBlank() && currentState.content.isBlank()) {
            _uiState.value = currentState.copy(errorMessage = "Note cannot be empty")
            return
        }

        viewModelScope.launch {
            _uiState.value = currentState.copy(isSaving = true, errorMessage = null)

            val result = if (currentState.noteId == null) {
                // Create new note
                noteRepository.createNote(
                    title = currentState.title.ifBlank { "Untitled" },
                    content = currentState.content,
                    notebookId = currentState.notebookId,
                    tagIds = currentState.selectedTagIds
                )
            } else {
                // Update existing note
                noteRepository.updateNote(
                    noteId = currentState.noteId,
                    title = currentState.title.ifBlank { "Untitled" },
                    content = currentState.content,
                    notebookId = currentState.notebookId,
                    tagIds = currentState.selectedTagIds
                )
            }

            when (result) {
                is Result.Success -> {
                    val savedNote = result.data
                    originalTitle = savedNote.title
                    originalContent = savedNote.content
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        isSaved = true,
                        hasChanges = false,
                        noteId = savedNote.id
                    )

                    // Handle pin state separately if needed
                    if (currentState.isPinned != savedNote.isPinned) {
                        if (currentState.isPinned) {
                            noteRepository.pinNote(savedNote.id)
                        } else {
                            noteRepository.unpinNote(savedNote.id)
                        }
                    }
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        errorMessage = "Failed to save note"
                    )
                }
                is Result.Loading -> {}
            }
        }
    }

    fun uploadImage(uri: Uri) {
        val noteId = _uiState.value.noteId
        if (noteId == null) {
            // Need to save note first
            viewModelScope.launch {
                val currentState = _uiState.value
                _uiState.value = currentState.copy(isSaving = true)

                val createResult = noteRepository.createNote(
                    title = currentState.title.ifBlank { "Untitled" },
                    content = currentState.content,
                    notebookId = currentState.notebookId,
                    tagIds = currentState.selectedTagIds
                )

                when (createResult) {
                    is Result.Success -> {
                        val savedNote = createResult.data
                        _uiState.value = _uiState.value.copy(
                            isSaving = false,
                            noteId = savedNote.id
                        )
                        doUploadImage(savedNote.id, uri)
                    }
                    is Result.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isSaving = false,
                            errorMessage = "Failed to save note before uploading image"
                        )
                    }
                    is Result.Loading -> {}
                }
            }
        } else {
            doUploadImage(noteId, uri)
        }
    }

    private fun doUploadImage(noteId: Int, uri: Uri) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isUploading = true)

            when (val result = noteRepository.uploadImage(noteId, uri)) {
                is Result.Success -> {
                    val image = result.data
                    // Insert image markdown into content
                    val imageMarkdown = "![${image.originalFilename}](/api/images/${image.id})"
                    val newContent = if (_uiState.value.content.isBlank()) {
                        imageMarkdown
                    } else {
                        "${_uiState.value.content}\n\n$imageMarkdown"
                    }

                    _uiState.value = _uiState.value.copy(
                        isUploading = false,
                        content = newContent,
                        images = _uiState.value.images + image,
                        hasChanges = true
                    )
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isUploading = false,
                        errorMessage = "Failed to upload image"
                    )
                }
                is Result.Loading -> {}
            }
        }
    }

    fun deleteImage(imageId: Int) {
        viewModelScope.launch {
            when (noteRepository.deleteImage(imageId)) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(
                        images = _uiState.value.images.filter { it.id != imageId }
                    )
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "Failed to delete image"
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
