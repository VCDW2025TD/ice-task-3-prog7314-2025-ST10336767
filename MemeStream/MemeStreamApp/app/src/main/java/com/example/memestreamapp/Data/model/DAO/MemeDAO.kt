package com.example.memestreamapp.Data.model.DAO

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.memestreamapp.Data.model.MemeEntity

@Dao
interface MemeDAO {
    @Query("SELECT * FROM memes WHERE userId = :userId ORDER BY timestamp DESC")
    suspend fun getUserMemes(userId: String): List<MemeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeme(meme: MemeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMemes(memes: List<MemeEntity>)

    @Delete
    suspend fun deleteMeme(meme: MemeEntity)

    @Query("SELECT * FROM memes WHERE isSynced = 0")
    suspend fun getUnsyncedMemes(): List<MemeEntity>
}