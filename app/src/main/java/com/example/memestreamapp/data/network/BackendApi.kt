package com.example.memestreamapp.data.network

import com.example.memestreamapp.data.model.MemeDto
import retrofit2.http.GET
import retrofit2.http.Query

interface BackendApi {
    @GET("memes")
    suspend fun listMemes(@Query("userId") userId: String? = null): List<MemeDto>
}
