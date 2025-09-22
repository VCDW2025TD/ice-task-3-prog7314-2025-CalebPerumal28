package com.example.memestreamapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "memes")
data class MemeEntity(
    @PrimaryKey val id: String,          // server _id or local temp id
    val userId: String,
    val imageUrl: String,
    val caption: String?,
    val lat: Double?,
    val lng: Double?,
    val timestamp: Long,                 // epoch millis
    val pendingUpload: Boolean = false   // true if not yet synced
)
