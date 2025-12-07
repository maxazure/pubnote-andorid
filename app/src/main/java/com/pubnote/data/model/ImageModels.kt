package com.pubnote.data.model

import com.google.gson.annotations.SerializedName

data class NoteImage(
    val id: Int,
    @SerializedName("note_id")
    val noteId: Int,
    val filename: String,
    @SerializedName("original_filename")
    val originalFilename: String,
    @SerializedName("mime_type")
    val mimeType: String,
    val size: Long,
    @SerializedName("created_at")
    val createdAt: String,
    val url: String
)
