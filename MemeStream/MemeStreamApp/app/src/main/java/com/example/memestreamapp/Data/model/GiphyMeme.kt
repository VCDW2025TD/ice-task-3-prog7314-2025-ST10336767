package com.example.memestreamapp.Data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class GiphyMeme(
    val id: String,
    val title: String?,
    val images: Images
)

@JsonClass(generateAdapter = true)
data class Images(
    @Json(name = "downsized_medium") val downsizedMedium: DownsizedMedium
)

@JsonClass(generateAdapter = true)
data class DownsizedMedium(
    val url: String
)


