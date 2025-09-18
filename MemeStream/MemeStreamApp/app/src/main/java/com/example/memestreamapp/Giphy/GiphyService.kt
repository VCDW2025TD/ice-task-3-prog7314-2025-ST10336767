package com.example.memestreamapp.Giphy

import com.example.memestreamapp.Giphy.GiphyResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface GiphyService {
    @GET("gifs/trending")
    suspend fun getTrendingGifs(
        @Query("api_key") apiKey: String,
        @Query("limit") limit: Int = 25
    ): Response<GiphyResponse>
}