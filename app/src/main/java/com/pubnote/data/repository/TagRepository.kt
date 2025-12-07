package com.pubnote.data.repository

import com.pubnote.data.api.PubNoteApi
import com.pubnote.data.model.*
import com.pubnote.util.Result
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TagRepository @Inject constructor(
    private val api: PubNoteApi
) {
    suspend fun getTags(): Result<List<Tag>> {
        return try {
            val response = api.getTags()
            if (response.isSuccessful && response.body() != null) {
                Result.Success(response.body()!!)
            } else {
                Result.Error(Exception("Failed to load tags"))
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun getTag(tagId: Int): Result<Tag> {
        return try {
            val response = api.getTag(tagId)
            if (response.isSuccessful && response.body() != null) {
                Result.Success(response.body()!!)
            } else {
                Result.Error(Exception("Failed to load tag"))
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun createTag(name: String, color: String? = null): Result<Tag> {
        return try {
            val response = api.createTag(TagCreate(name, color))
            if (response.isSuccessful && response.body() != null) {
                Result.Success(response.body()!!)
            } else {
                Result.Error(Exception("Failed to create tag"))
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun deleteTag(tagId: Int): Result<Unit> {
        return try {
            val response = api.deleteTag(tagId)
            if (response.isSuccessful) {
                Result.Success(Unit)
            } else {
                Result.Error(Exception("Failed to delete tag"))
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
}
