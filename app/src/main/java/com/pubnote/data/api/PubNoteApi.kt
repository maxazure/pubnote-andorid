package com.pubnote.data.api

import com.pubnote.data.model.*
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.*

interface PubNoteApi {

    // Auth
    @FormUrlEncoded
    @POST("auth/login")
    suspend fun login(
        @Field("username") username: String,
        @Field("password") password: String
    ): Response<LoginResponse>

    @GET("auth/me")
    suspend fun getCurrentUser(): Response<User>

    @POST("auth/change-password")
    suspend fun changePassword(
        @Body request: ChangePasswordRequest
    ): Response<Unit>

    // Notes
    @POST("notes")
    suspend fun createNote(
        @Body note: NoteCreate
    ): Response<Note>

    @GET("notes")
    suspend fun getNotes(
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20,
        @Query("sort_by") sortBy: String = "updated_at",
        @Query("sort_order") sortOrder: String = "desc",
        @Query("notebook_id") notebookId: Int? = null,
        @Query("tag_id") tagId: Int? = null,
        @Query("is_archived") isArchived: Boolean? = null,
        @Query("is_pinned") isPinned: Boolean? = null,
        @Query("is_deleted") isDeleted: Boolean? = null
    ): Response<NotesResponse>

    @GET("notes/{note_id}")
    suspend fun getNote(
        @Path("note_id") noteId: Int
    ): Response<Note>

    @PUT("notes/{note_id}")
    suspend fun updateNote(
        @Path("note_id") noteId: Int,
        @Body note: NoteUpdate
    ): Response<Note>

    @PATCH("notes/{note_id}")
    suspend fun patchNote(
        @Path("note_id") noteId: Int,
        @Body note: NoteUpdate
    ): Response<Note>

    @DELETE("notes/{note_id}")
    suspend fun deleteNote(
        @Path("note_id") noteId: Int
    ): Response<Unit>

    @POST("notes/{note_id}/restore")
    suspend fun restoreNote(
        @Path("note_id") noteId: Int
    ): Response<Note>

    @POST("notes/{note_id}/archive")
    suspend fun archiveNote(
        @Path("note_id") noteId: Int
    ): Response<Note>

    @POST("notes/{note_id}/unarchive")
    suspend fun unarchiveNote(
        @Path("note_id") noteId: Int
    ): Response<Note>

    @POST("notes/{note_id}/pin")
    suspend fun pinNote(
        @Path("note_id") noteId: Int
    ): Response<Note>

    @POST("notes/{note_id}/unpin")
    suspend fun unpinNote(
        @Path("note_id") noteId: Int
    ): Response<Note>

    // Images
    @Multipart
    @POST("notes/{note_id}/images")
    suspend fun uploadImage(
        @Path("note_id") noteId: Int,
        @Part file: MultipartBody.Part
    ): Response<NoteImage>

    @GET("notes/{note_id}/images")
    suspend fun getNoteImages(
        @Path("note_id") noteId: Int
    ): Response<List<NoteImage>>

    @DELETE("images/{image_id}")
    suspend fun deleteImage(
        @Path("image_id") imageId: Int
    ): Response<Unit>

    // Notebooks
    @GET("notebooks")
    suspend fun getNotebooks(): Response<List<Notebook>>

    @POST("notebooks")
    suspend fun createNotebook(
        @Body notebook: NotebookCreate
    ): Response<Notebook>

    @GET("notebooks/{notebook_id}")
    suspend fun getNotebook(
        @Path("notebook_id") notebookId: Int
    ): Response<Notebook>

    @PUT("notebooks/{notebook_id}")
    suspend fun updateNotebook(
        @Path("notebook_id") notebookId: Int,
        @Body notebook: NotebookUpdate
    ): Response<Notebook>

    @DELETE("notebooks/{notebook_id}")
    suspend fun deleteNotebook(
        @Path("notebook_id") notebookId: Int
    ): Response<Unit>

    // Tags
    @GET("tags")
    suspend fun getTags(): Response<List<Tag>>

    @POST("tags")
    suspend fun createTag(
        @Body tag: TagCreate
    ): Response<Tag>

    @GET("tags/{tag_id}")
    suspend fun getTag(
        @Path("tag_id") tagId: Int
    ): Response<Tag>

    @DELETE("tags/{tag_id}")
    suspend fun deleteTag(
        @Path("tag_id") tagId: Int
    ): Response<Unit>

    // Search
    @GET("search/notes")
    suspend fun searchNotes(
        @Query("q") query: String,
        @Query("notebook_id") notebookId: Int? = null,
        @Query("tag_id") tagId: Int? = null,
        @Query("is_archived") isArchived: Boolean? = null
    ): Response<SearchResult>

    // Health
    @GET("health")
    suspend fun healthCheck(): Response<Map<String, Any>>
}
