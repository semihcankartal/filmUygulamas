package com.example.filmuygulamas.model

import com.squareup.moshi.Json // Moshi'nin @Json anotasyonu için
import com.squareup.moshi.JsonClass // KSP için @JsonClass

@JsonClass(generateAdapter = true) // Moshi'nin kod üreticisinin bu sınıf için adaptör oluşturmasını sağlar
data class MovieResponse(
    val page: Int,
    val results: List<Movie>,
    @Json(name = "total_pages") val totalPages: Int, // JSON alan adlarını Kotlin'e eşle
    @Json(name = "total_results") val totalResults: Int
)