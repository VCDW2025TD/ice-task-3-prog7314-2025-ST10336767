package com.example.memestreamapp.Data.model

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Multipart
import retrofit2.http.Part

data class MemePost(
    val userId: String,
    val imageUrl: String,   // you send Base64
    val caption: String,
    val lat: Double,
    val lng: Double,
    val timestamp: Long
)