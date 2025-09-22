package com.example.memestreamapp.data.model

// Response from Giphy API
data class GifResponse(
    val data: List<GifObject>
)

// Single GIF object
data class GifObject(
    val id: String,
    val title: String?,
    val images: GifImages
)

// Images wrapper
data class GifImages(
    val fixed_width: GifFixed?,   // used in adapter
    val original: GifOriginal     // used in adapter
)

// Fixed width image
data class GifFixed(
    val url: String
)

// Original size image
data class GifOriginal(
    val url: String
)
