package com.example.filmuygulamas.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class VideoResponse(
    val id: Int,
    val results: List<Video>
)

@JsonClass(generateAdapter = true)
data class Video(
    val id: String,
    @Json(name = "iso_639_1") val iso6391: String,
    @Json(name = "iso_3166_1") val iso31661: String,
    val key: String, // YouTube video ID
    val name: String,
    val site: String, // "YouTube"
    val size: Int,
    val type: String, // "Trailer", "Teaser", "Clip", etc.
    val official: Boolean,
    @Json(name = "published_at") val publishedAt: String
)


