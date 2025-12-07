package com.pubnote.data.repository

import android.content.Context
import android.net.Uri
import com.pubnote.data.api.PubNoteApi
import com.pubnote.data.model.*
import com.pubnote.util.Result
import dagger.hilt.android.qualifiers.ApplicationContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NoteRepository @Inject constructor(
    private val api: PubNoteApi,
    @ApplicationContext private val context: Context
) {
    suspend fun getNotes(
        page: Int = 1,
        pageSize: Int = 20,
        notebookId: Int? = null,
        tagId: Int? = null,
        isArchived: Boolean? = null,
        isPinned: Boolean? = null,
        isDeleted: Boolean? = null
    ): Result<NotesResponse> {
        return try {
            val response = api.getNotes(
                page = page,
                pageSize = pageSize,
                notebookId = notebookId,
                tagId = tagId,
                isArchived = isArchived,
                isPinned = isPinned,
                isDeleted = isDeleted
            )
            if (response.isSuccessful && response.body() != null) {
                Result.Success(response.body()!!)
            } else {
                Result.Error(Exception("Failed to load notes"))
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun getNote(noteId: Int): Result<Note> {
        return try {
            val response = api.getNote(noteId)
            if (response.isSuccessful && response.body() != null) {
                Result.Success(response.body()!!)
            } else {
                Result.Error(Exception("Failed to load note"))
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun createNote(title: String, content: String, notebookId: Int? = null, tagIds: List<Int> = emptyList()): Result<Note> {
        return try {
            val response = api.createNote(NoteCreate(title, content, notebookId, tagIds = tagIds))
            if (response.isSuccessful && response.body() != null) {
                Result.Success(response.body()!!)
            } else {
                Result.Error(Exception("Failed to create note"))
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun updateNote(noteId: Int, title: String? = null, content: String? = null, notebookId: Int? = null, tagIds: List<Int>? = null): Result<Note> {
        return try {
            val response = api.updateNote(noteId, NoteUpdate(title, content, notebookId, tagIds = tagIds))
            if (response.isSuccessful && response.body() != null) {
                Result.Success(response.body()!!)
            } else {
                Result.Error(Exception("Failed to update note"))
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun deleteNote(noteId: Int): Result<Unit> {
        return try {
            val response = api.deleteNote(noteId)
            if (response.isSuccessful) {
                Result.Success(Unit)
            } else {
                Result.Error(Exception("Failed to delete note"))
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun restoreNote(noteId: Int): Result<Note> {
        return try {
            val response = api.restoreNote(noteId)
            if (response.isSuccessful && response.body() != null) {
                Result.Success(response.body()!!)
            } else {
                Result.Error(Exception("Failed to restore note"))
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun archiveNote(noteId: Int): Result<Note> {
        return try {
            val response = api.archiveNote(noteId)
            if (response.isSuccessful && response.body() != null) {
                Result.Success(response.body()!!)
            } else {
                Result.Error(Exception("Failed to archive note"))
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun unarchiveNote(noteId: Int): Result<Note> {
        return try {
            val response = api.unarchiveNote(noteId)
            if (response.isSuccessful && response.body() != null) {
                Result.Success(response.body()!!)
            } else {
                Result.Error(Exception("Failed to unarchive note"))
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun pinNote(noteId: Int): Result<Note> {
        return try {
            val response = api.pinNote(noteId)
            if (response.isSuccessful && response.body() != null) {
                Result.Success(response.body()!!)
            } else {
                Result.Error(Exception("Failed to pin note"))
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun unpinNote(noteId: Int): Result<Note> {
        return try {
            val response = api.unpinNote(noteId)
            if (response.isSuccessful && response.body() != null) {
                Result.Success(response.body()!!)
            } else {
                Result.Error(Exception("Failed to unpin note"))
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun uploadImage(noteId: Int, uri: Uri): Result<NoteImage> {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri)
            val file = File(context.cacheDir, "upload_${System.currentTimeMillis()}.jpg")
            FileOutputStream(file).use { output ->
                inputStream?.copyTo(output)
            }
            inputStream?.close()

            val contentType = context.contentResolver.getType(uri) ?: "image/jpeg"
            val requestBody = file.asRequestBody(contentType.toMediaTypeOrNull())
            val part = MultipartBody.Part.createFormData("file", file.name, requestBody)

            val response = api.uploadImage(noteId, part)
            file.delete()

            if (response.isSuccessful && response.body() != null) {
                Result.Success(response.body()!!)
            } else {
                Result.Error(Exception("Failed to upload image"))
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun getNoteImages(noteId: Int): Result<List<NoteImage>> {
        return try {
            val response = api.getNoteImages(noteId)
            if (response.isSuccessful && response.body() != null) {
                Result.Success(response.body()!!)
            } else {
                Result.Error(Exception("Failed to load images"))
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun deleteImage(imageId: Int): Result<Unit> {
        return try {
            val response = api.deleteImage(imageId)
            if (response.isSuccessful) {
                Result.Success(Unit)
            } else {
                Result.Error(Exception("Failed to delete image"))
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun searchNotes(query: String, notebookId: Int? = null, tagId: Int? = null): Result<SearchResult> {
        return try {
            val response = api.searchNotes(query, notebookId, tagId)
            if (response.isSuccessful && response.body() != null) {
                Result.Success(response.body()!!)
            } else {
                Result.Error(Exception("Search failed"))
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
}
