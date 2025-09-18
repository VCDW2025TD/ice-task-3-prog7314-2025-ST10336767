package com.example.memestreamapp

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class MemeSyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val repository = MemeRepository(
            (applicationContext as MemeApp).apiService,
            (applicationContext as MemeApp).database.memeDao(),
            applicationContext
        )

        return try {
            repository.syncUnsynced()
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}