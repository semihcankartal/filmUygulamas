package com.example.filmuygulamas.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class MovieDetailResponse(
    val adult: Boolean,
    @Json(name ="backdrop_path") val backdropPath: String?,
    val budget: Long,
    val genres: List<Genre>,
    val homepage: String?,
    val id: Int,
    @Json(name ="imdb_id") val imdbId: String?,
    @Json(name ="original_language") val originalLanguage: String,
    @Json(name ="original_title") val originalTitle: String,
    val overview: String?,
    val popularity: Double,
    @Json(name ="poster_path") val posterPath: String?,
    @Json(name ="release_date") val releaseDate: String,
    val revenue: Long,
    val runtime: Int?,
    val status: String,
    val tagline: String?,
    val title: String,
    val video: Boolean,
    @Json(name ="vote_average") val voteAverage: Double,
    @Json(name ="vote_count") val voteCount: Int
)