package com.example.memestreamapp.Data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "memes")
data class MemeEntity(
    @PrimaryKey val id: String,        // generate UUID when creating offline
    val userId: String,
    val imageUri: String,              // local Uri path for offline storage
    val caption: String,
    val lat: Double,
    val lng: Double,
    val timestamp: Long,               // store as Long (System.currentTimeMillis())
    val isSynced: Boolean = false      // true if uploaded
)

// Conversion from Meme to MemeEntity
//fun Meme.toEntity(): MemeEntity {
//    return MemeEntity(
//        id = this.id,
//        userId = this.userId,
//        imageUrl = this.imageUrl,
//        caption = this.caption,
//        lat = this.lat,
//        lng = this.lng,
//        timestamp = this.timestamp,
//        isSynced = true
//    )
//}
//
//// Conversion from MemeEntity to Meme
//fun MemeEntity.toMeme(): Meme {
//    return Meme(
//        id = this.id,
//        userId = this.userId,
//        imageUrl = this.imageUrl,
//        caption = this.caption,
//        lat = this.lat,
//        lng = this.lng,
//        timestamp = this.timestamp,
//        version = 0
//    )
//}
