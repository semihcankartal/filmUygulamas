package com.example.filmuygulamas.network

import com.example.filmuygulamas.service.MovieApiService
import com.squareup.moshi.Moshi
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {

    private const val BASE_URL = "https://api.themoviedb.org/3/"
    const val API_KEY = "8fcb7690509a78ded1fea4f92ebb52b1"

    // KotlinJsonAdapterFactory KALDIRILDI - reflection kullanıyordu ve çok yavaştı
    // @JsonClass(generateAdapter = true) olan model'ler otomatik olarak KSP ile derleniyor
    private val moshi = Moshi.Builder()
        .build()

    // Logging interceptor tamamen kaldırıldı - emülatörde ciddi yavaşlığa neden oluyordu
    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
    }

    val movieApiService: MovieApiService by lazy {
        retrofit.create(MovieApiService::class.java)
    }
}
