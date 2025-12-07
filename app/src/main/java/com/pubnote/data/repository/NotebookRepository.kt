package com.pubnote.data.repository

import com.pubnote.data.api.PubNoteApi
import com.pubnote.data.model.*
import com.pubnote.util.Result
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotebookRepository @Inject constructor(
    private val api: PubNoteApi
) {
    suspend fun getNotebooks(): Result<List<Notebook>> {
        return try {
            val response = api.getNotebooks()
            if (response.isSuccessful && response.body() != null) {
                Result.Success(response.body()!!)
            } else {
                Result.Error(Exception("Failed to load notebooks"))
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun getNotebook(notebookId: Int): Result<Notebook> {
        return try {
            val response = api.getNotebook(notebookId)
            if (response.isSuccessful && response.body() != null) {
                Result.Success(response.body()!!)
            } else {
                Result.Error(Exception("Failed to load notebook"))
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun createNotebook(name: String, description: String? = null): Result<Notebook> {
        return try {
            val response = api.createNotebook(NotebookCreate(name, description))
            if (response.isSuccessful && response.body() != null) {
                Result.Success(response.body()!!)
            } else {
                Result.Error(Exception("Failed to create notebook"))
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun updateNotebook(notebookId: Int, name: String? = null, description: String? = null): Result<Notebook> {
        return try {
            val response = api.updateNotebook(notebookId, NotebookUpdate(name, description))
            if (response.isSuccessful && response.body() != null) {
                Result.Success(response.body()!!)
            } else {
                Result.Error(Exception("Failed to update notebook"))
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun deleteNotebook(notebookId: Int): Result<Unit> {
        return try {
            val response = api.deleteNotebook(notebookId)
            if (response.isSuccessful) {
                Result.Success(Unit)
            } else {
                Result.Error(Exception("Failed to delete notebook"))
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
}
