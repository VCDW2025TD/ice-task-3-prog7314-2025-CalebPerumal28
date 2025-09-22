package com.example.memestreamapp.data.model

import com.example.memestreamapp.data.local.MemeEntity

// API → UI
fun MemeDto.toGifObject(): GifObject =
    GifObject(
        id = _id ?: imageUrl,
        title = caption ?: "Untitled",
        images = GifImages(
            fixed_width = GifFixed(url = imageUrl),
            original = GifOriginal(url = imageUrl)
        )
    )

// Room → UI
fun MemeEntity.toGifObject(): GifObject =
    GifObject(
        id = id,
        title = caption ?: "Untitled",
        images = GifImages(
            fixed_width = GifFixed(url = imageUrl),
            original = GifOriginal(url = imageUrl)
        )
    )
fun MemePost.toDto(): MemeDto = MemeDto(
    _id = null,
    userId = userId,
    imageUrl = imageUrl,
    caption = caption,
    lat = lat,
    lng = lng,
    timestamp = null
)



