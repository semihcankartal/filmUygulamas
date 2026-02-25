package com.example.filmuygulamas.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class CastResponse(
    val id: Int,
    val cast: List<CastMember>
)

@JsonClass(generateAdapter = true)
data class CastMember(
    val adult: Boolean,
    val gender: Int?,
    val id: Int,
    @Json(name = "known_for_department") val knownForDepartment: String,
    val name: String,
    @Json(name = "original_name") val originalName: String,
    val popularity: Double,
    @Json(name = "profile_path") val profilePath: String?, // Oyuncunun fotoğrafı
    @Json(name = "cast_id") val castId: Int,
    val character: String, // Oynadığı karakterin adı
    @Json(name = "credit_id") val creditId: String,
    val order: Int
)