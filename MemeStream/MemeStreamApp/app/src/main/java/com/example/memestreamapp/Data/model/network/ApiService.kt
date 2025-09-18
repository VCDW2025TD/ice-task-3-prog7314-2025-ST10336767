package com.example.memestreamapp.api

import com.example.memestreamapp.Data.model.Meme
import com.example.memestreamapp.Data.model.MemeListResponse
import com.example.memestreamapp.Data.model.MemePost
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Query

interface ApiService {
    // 🔹 Giphy trending endpoint
    @GET("v1/gifs/trending")
    suspend fun getTrendingGifs(
        @Query("api_key") apiKey: String
    ): Response<GiphyResponse>

    // 🔹 Post a meme to your backend
    @Multipart
    @POST("/memes")
    suspend fun postMeme(
        @Part image: MultipartBody.Part,
        @Part("userId") userId: RequestBody,
        @Part("caption") caption: RequestBody,
        @Part("lat") lat: RequestBody,
        @Part("lng") lng: RequestBody,
        @Part("timestamp") timestamp: RequestBody
    ): Response<Meme>

    // 🔹 Fetch memes from your backend (for map display)
        @GET("memes")
        suspend fun getMemes(@Query("userId") userId: String
    ): Response<MemeListResponse>


    companion object {
        private const val BASE_URL = "http://10.0.2.2:5000/" // change if backend not local

        fun create(): ApiService {
            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(MoshiConverterFactory.create())
                .build()
                .create(ApiService::class.java)
        }

        // ✅ Helper to fix /uploads/... relative paths
        fun getFullImageUrl(path: String): String {
            return if (path.startsWith("http")) path
            else BASE_URL + path.removePrefix("/")
        }
    }
}

// =====================
// Giphy response models
// =====================
@JsonClass(generateAdapter = true)
data class GiphyResponse(
    val data: List<GiphyMeme>,
    val pagination: Pagination
)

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

@JsonClass(generateAdapter = true)
data class Pagination(
    val total_count: Int,
    val count: Int,
    val offset: Int
)