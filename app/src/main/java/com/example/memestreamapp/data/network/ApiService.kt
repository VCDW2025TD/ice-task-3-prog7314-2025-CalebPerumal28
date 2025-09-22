package com.example.memestreamapp.data.network

import com.example.memestreamapp.data.model.MemeDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface ApiService {
    @GET("memes")
    suspend fun listMemes(
        @Query("userId") userId: String? = null
    ): List<MemeDto>

    @POST("memes")
    suspend fun postMeme(
        @Body meme: MemeDto
    ): MemeDto
}
