package com.pubnote.data.model

import com.google.gson.annotations.SerializedName

data class Notebook(
    val id: Int,
    val name: String,
    val description: String? = null,
    @SerializedName("created_at")
    val createdAt: String,
    @SerializedName("updated_at")
    val updatedAt: String,
    @SerializedName("notes_count")
    val notesCount: Int = 0
)

data class NotebookCreate(
    val name: String,
    val description: String? = null
)

data class NotebookUpdate(
    val name: String? = null,
    val description: String? = null
)
