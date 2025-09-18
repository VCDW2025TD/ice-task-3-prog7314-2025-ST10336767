package com.example.memestreamapp.ViewModels

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.memestreamapp.Data.model.Meme
import com.example.memestreamapp.api.ApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ProfileViewModel: ViewModel() {
private val _userMemes = MutableLiveData<List<Meme>>()
    val userMemes: LiveData<List<Meme>> = _userMemes

    fun fetchUserMemes(userId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val response = ApiService.create().getMemes(userId)
                if (response.isSuccessful) {
                    _userMemes.postValue(response.body()?.memes ?: emptyList())
                }
            } catch (e: Exception) {
                Log.e("ProfileViewModel", "Error fetching user memes", e)
            }
        }
    }
}