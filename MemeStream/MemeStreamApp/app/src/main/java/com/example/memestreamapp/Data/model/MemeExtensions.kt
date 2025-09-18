package com.example.memestreamapp.Data.model


fun Meme.toEntity(): MemeEntity {
    return MemeEntity(
        id = this.id,
        userId = this.userId,
        imageUri = this.imageUrl, // or ApiService.getFullImageUrl(this.imageUrl)
        caption = this.caption,
        lat = this.lat,
        lng = this.lng,
        timestamp = System.currentTimeMillis(), // or parse timestamp
        isSynced = true
    )
}

fun MemeEntity.toMeme(): Meme {
    return Meme(
        id = this.id,
        userId = this.userId,
        imageUrl = this.imageUri, // stored local path or API URL
        caption = this.caption,
        lat = this.lat,
        lng = this.lng,
        timestamp = this.timestamp.toString(),
        version = 0
    )
}