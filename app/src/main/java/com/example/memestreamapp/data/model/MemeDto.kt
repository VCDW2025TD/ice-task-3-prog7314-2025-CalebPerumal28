package com.example.memestreamapp.data.model

// Mirrors your Node/Express /memes response
data class MemeDto(
    val _id: String?,
    val userId: String,
    val imageUrl: String,
    val caption: String?,
    val lat: Double?,
    val lng: Double?,
    // server sends ISO string; you can make this Long? if you change server
    val timestamp: String? = null  // ISO-8601 from Mongo/Mongoose
)
