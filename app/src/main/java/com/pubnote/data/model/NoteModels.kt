package com.pubnote.data.model

import com.google.gson.annotations.SerializedName

data class Note(
    val id: Int,
    val title: String,
    val content: String,
    @SerializedName("notebook_id")
    val notebookId: Int? = null,
    @SerializedName("is_pinned")
    val isPinned: Boolean = false,
    @SerializedName("is_archived")
    val isArchived: Boolean = false,
    @SerializedName("deleted_at")
    val deletedAt: String? = null,
    @SerializedName("created_at")
    val createdAt: String,
    @SerializedName("updated_at")
    val updatedAt: String,
    val tags: List<Tag> = emptyList(),
    val notebook: Notebook? = null
)

data class NoteCreate(
    val title: String,
    val content: String,
    @SerializedName("notebook_id")
    val notebookId: Int? = null,
    @SerializedName("is_pinned")
    val isPinned: Boolean = false,
    @SerializedName("tag_ids")
    val tagIds: List<Int> = emptyList()
)

data class NoteUpdate(
    val title: String? = null,
    val content: String? = null,
    @SerializedName("notebook_id")
    val notebookId: Int? = null,
    @SerializedName("is_pinned")
    val isPinned: Boolean? = null,
    @SerializedName("tag_ids")
    val tagIds: List<Int>? = null
)

data class NotesResponse(
    val items: List<Note>,
    val total: Int,
    val page: Int,
    @SerializedName("page_size")
    val pageSize: Int,
    val pages: Int
)
