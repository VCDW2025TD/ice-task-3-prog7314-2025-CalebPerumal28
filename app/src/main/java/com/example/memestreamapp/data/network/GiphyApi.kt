// app/src/main/java/com/example/memestreamapp/data/network/GiphyApi.kt
package com.example.memestreamapp.data.network

import com.example.memestreamapp.data.model.GifResponse   // <-- change to GifResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface GiphyApi {
    @GET("v1/gifs/trending")
    suspend fun trending(
        @Query("api_key") apiKey: String,
        @Query("limit")   limit: Int = 25,
        @Query("rating")  rating: String = "pg-13"
    ): GifResponse                                          // <-- change to GifResponse
}
