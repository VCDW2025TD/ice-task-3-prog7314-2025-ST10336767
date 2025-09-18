package com.example.memestreamapp.Giphy

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.memestreamapp.network.RetrofitClient // Correct import
import kotlinx.coroutines.launch

class FeedViewModel : ViewModel() {

    private val _trendingMemes = MutableLiveData<List<String>>()
    val trendingMemes: LiveData<List<String>> = _trendingMemes

    fun fetchTrendingMemes() {
        viewModelScope.launch {
            try {
                // Correct the class name from RetrofitInstance to RetrofitClient
                val response = RetrofitClient.api.getTrendingGifs(
                    apiKey = "rDKW0hPmMUpSNEAIv3EsgGLNvUKs25xj"
                )
                if (response.isSuccessful) {
                    // Check if the response body and data are not null
                    val gifUrls = response.body()?.data?.map { it.images.downsizedMedium.url }

                    // Use the Elvis operator (?:) to provide a default empty list if gifUrls is null
                    _trendingMemes.postValue(gifUrls ?: emptyList())
                }
            } catch (e: Exception) {
                // Handle network errors or other exceptions
            }
        }
    }
}