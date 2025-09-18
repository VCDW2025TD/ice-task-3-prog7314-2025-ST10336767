package com.example.memestreamapp.Giphy

// GiphyResponse.kt
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class GiphyResponse(
    val data: List<GifData>
)

@JsonClass(generateAdapter = true)
data class GifData(
    val id: String,
    val images: Images,
    val title: String?
)

@JsonClass(generateAdapter = true)
data class Images(
    @Json(name = "fixed_height") val fixedHeight: FixedHeight
)

@JsonClass(generateAdapter = true)
data class FixedHeight(
    val url: String
)