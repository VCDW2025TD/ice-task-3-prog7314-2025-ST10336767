package com.example.memestreamapp

import android.app.Application
import androidx.room.Room
import com.example.memestreamapp.Data.model.DAO.MemeDatabase
import com.example.memestreamapp.api.ApiService
import kotlin.getValue

class MemeApp : Application() {
    val database: MemeDatabase by lazy { MemeDatabase.getDatabase(this) }

    // Initialize ApiService
    val apiService: ApiService by lazy { ApiService.create() }

    override fun onCreate() {
        super.onCreate()
    }
}