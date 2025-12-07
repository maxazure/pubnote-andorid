package com.pubnote.data.model

import com.google.gson.annotations.SerializedName

data class Tag(
    val id: Int,
    val name: String,
    val color: String? = null,
    @SerializedName("created_at")
    val createdAt: String
)

data class TagCreate(
    val name: String,
    val color: String? = null
)
