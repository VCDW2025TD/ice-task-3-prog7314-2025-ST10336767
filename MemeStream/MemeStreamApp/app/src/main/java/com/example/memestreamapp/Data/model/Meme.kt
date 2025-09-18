package com.example.memestreamapp.Data.model

// In your data/Meme.kt file
import com.example.memestreamapp.api.ApiService
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class Meme(
    @Json(name = "_id") val id: String,
    @Json(name = "userId") val userId: String,
    @Json(name = "imageUrl") val imageUrl: String,
    @Json(name = "caption") val caption: String,
    @Json(name = "lat") val lat: Double,
    @Json(name = "lng") val lng: Double,
    @Json(name = "timestamp") val timestamp: String,
    @Json(name = "__v") val version: Int
){
    val fullImageUrl: String
        get() = ApiService.getFullImageUrl(imageUrl)
}
