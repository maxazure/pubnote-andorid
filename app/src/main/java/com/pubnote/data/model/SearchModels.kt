package com.pubnote.data.model

import com.google.gson.annotations.SerializedName

data class SearchResult(
    val items: List<NoteSearchItem>,
    val total: Int,
    val query: String
)

data class NoteSearchItem(
    val id: Int,
    val title: String,
    val snippet: String,
    @SerializedName("updated_at")
    val updatedAt: String
)
