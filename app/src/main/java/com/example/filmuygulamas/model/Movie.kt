package com.example.filmuygulamas.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class Movie(
    val adult: Boolean,
    @Json(name = "backdrop_path") val backdropPath: String?,
    val id: Int,
    val title: String,
    @Json(name = "original_language") val originalLanguage: String,
    @Json(name = "original_title") val originalTitle: String,
    val overview: String,
    val popularity: Double,
    @Json(name = "poster_path") val posterPath: String?,
    @Json(name = "release_date") val releaseDate: String?,
    val video: Boolean,
    @Json(name = "vote_average") val voteAverage: Double?,
    @Json(name = "vote_count") val voteCount: Int,
    @Json(name = "media_type") val mediaType: String? = "movie",
    @Transient
    val isWatched: Boolean = false // Uygulama içi durum, API'den gelmez
)

