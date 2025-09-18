package com.example.memestreamapp.Data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class MemeListResponse(
    @Json(name = "memes") val memes: List<Meme>
)