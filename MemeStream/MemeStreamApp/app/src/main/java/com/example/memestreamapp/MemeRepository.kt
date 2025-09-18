package com.example.memestreamapp

import android.content.Context
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.memestreamapp.Data.model.Meme
import com.example.memestreamapp.Data.model.MemeEntity
import com.example.memestreamapp.Data.model.DAO.MemeDAO
import com.example.memestreamapp.api.ApiService
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

class MemeRepository(
    private val apiService: ApiService,
    private val memeDao: MemeDAO,
    private val context: Context
) {

    suspend fun getUserMemes(userId: String): List<MemeEntity> {
        return try {
            val response = apiService.getMemes(userId)
            if (response.isSuccessful) {
                val memes = response.body()?.memes?.map { meme ->
                    MemeEntity(
                        id = meme.id,
                        userId = meme.userId,
                        imageUri = ApiService.getFullImageUrl(meme.imageUrl),
                        caption = meme.caption,
                        lat = meme.lat,
                        lng = meme.lng,
                        timestamp = System.currentTimeMillis(),
                        isSynced = true
                    )
                } ?: emptyList()
                // Save to Room
                memeDao.insertMemes(memes)
                memes
            } else {
                memeDao.getUserMemes(userId)
            }
        } catch (e: Exception) {
            // Offline fallback
            memeDao.getUserMemes(userId)
        }
    }

    suspend fun uploadMeme(meme: MemeEntity): Boolean {
        return try {
            val file = File(meme.imageUri)
            if (!file.exists()) return false

            val requestFile = file.asRequestBody("image/png".toMediaTypeOrNull())
            val imagePart = MultipartBody.Part.createFormData("image", file.name, requestFile)

            val userIdBody = meme.userId.toRequestBody("text/plain".toMediaTypeOrNull())
            val captionBody = meme.caption.toRequestBody("text/plain".toMediaTypeOrNull())
            val latBody = meme.lat.toString().toRequestBody("text/plain".toMediaTypeOrNull())
            val lngBody = meme.lng.toString().toRequestBody("text/plain".toMediaTypeOrNull())
            val timestampBody = meme.timestamp.toString().toRequestBody("text/plain".toMediaTypeOrNull())

            val response = apiService.postMeme(
                imagePart,
                userIdBody,
                captionBody,
                latBody,
                lngBody,
                timestampBody
            )

            if (response.isSuccessful) {
                // Mark as synced
                val syncedMeme = meme.copy(isSynced = true)
                memeDao.insertMeme(syncedMeme)
                true
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }

    suspend fun syncUnsynced() {
        val unsynced = memeDao.getUnsyncedMemes()
        unsynced.forEach { meme ->
            uploadMeme(meme)
        }
    }

    fun scheduleMemeSync(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED) // only run when internet is available
            .build()

        val syncRequest = OneTimeWorkRequestBuilder<MemeSyncWorker>()
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(context).enqueue(syncRequest)
    }
}
