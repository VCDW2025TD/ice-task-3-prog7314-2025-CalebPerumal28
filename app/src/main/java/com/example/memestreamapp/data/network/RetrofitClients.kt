package com.example.memestreamapp.data.network

import com.example.memestreamapp.BuildConfig
import com.example.memestreamapp.data.model.GifResponse
import com.example.memestreamapp.data.model.MemeDto
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

object RetrofitClients {

    // ----- Moshi
    private val moshi: Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    // ----- OkHttp
    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
    }
    private val http: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(logging)
        .build()

    // ===== Backend =====
    private val backendRetrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.BACKEND_BASE_URL)        // e.g. https://memestream-3tl3.onrender.com/
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .client(http)
        .build()

    val backend: BackendApi = backendRetrofit.create(BackendApi::class.java)

    interface BackendApi {
        @POST("memes")
        suspend fun postMeme(@Body payload: MemeDto): MemeDto

        @GET("memes")
        suspend fun getMemes(@Query("userId") userId: String? = null): List<MemeDto>
    }

    // ===== GIPHY =====
    private val giphyRetrofit: Retrofit = Retrofit.Builder()
        .baseUrl("https://api.giphy.com/")
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .client(http)
        .build()

    val giphy: GiphyApi = giphyRetrofit.create(GiphyApi::class.java)

    interface GiphyApi {
        @GET("v1/gifs/trending")
        suspend fun trending(
            @Query("api_key") apiKey: String,
            @Query("limit") limit: Int = 25
        ): GifResponse
    }
}
