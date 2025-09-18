package com.example.memestreamapp.ViewModels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.memestreamapp.Data.model.DownsizedMedium
import com.example.memestreamapp.Data.model.Images
import com.example.memestreamapp.Data.model.Meme
import com.example.memestreamapp.network.RetrofitClient
import kotlinx.coroutines.launch
import java.util.UUID

class MapViewModel : ViewModel() {
    private val _memes = MutableLiveData<List<Meme>>()
    val memes: LiveData<List<Meme>> get() = _memes

    private val apiService = RetrofitClient.api

    init {
        fetchMemes()
    }

    private fun fetchMemes() {
        viewModelScope.launch {
            try {
                val response = apiService.getTrendingGifs("@string/GIPHYAPIKEY")
                if (response.isSuccessful) {
                    val body = response.body() // GiphyResponse?
                    val memesList = body?.data?.map { giphy ->
                        Meme(
                            id = giphy.id,
                            userId = "giphy_user",
                            imageUrl = giphy.images.downsizedMedium.url,
                            caption = giphy.title ?: "",
                            lat = 0.0,
                            lng = 0.0,
                            timestamp = System.currentTimeMillis().toString(),
                            version = 0
                        )
                    } ?: emptyList()

                    _memes.value = memesList
                } else {
                    _memes.value = emptyList()
                }
            } catch (e: Exception) {
                _memes.value = emptyList()
            }
        }
    }
}