package com.example.filmuygulamas.repository // <-- Bu paket içinde olmalı

import com.example.filmuygulamas.model.CastResponse
import com.example.filmuygulamas.model.MovieDetailResponse
import com.example.filmuygulamas.model.MovieResponse
import com.example.filmuygulamas.model.VideoResponse
import com.example.filmuygulamas.network.ApiClient // <-- ApiClient import'u burada
import retrofit2.Call

class MovieRepository {

    fun getPopularMovies(page: Int): Call<MovieResponse> {
        return ApiClient.movieApiService.getPopularMovies(ApiClient.API_KEY, page = page)
    }

    fun getMovieDetail(movieId: Int): Call<MovieDetailResponse> {
        return ApiClient.movieApiService.getMovieDetail(movieId, ApiClient.API_KEY)
    }
    
    fun getMovieCredits(movieId: Int): Call<CastResponse> {
        return ApiClient.movieApiService.getMovieCredits(movieId, ApiClient.API_KEY)
    }
    
    fun getSimilarMovies(movieId: Int, page: Int = 1): Call<MovieResponse> {
        return ApiClient.movieApiService.getSimilarMovies(movieId, ApiClient.API_KEY, page = page)
    }
    
    fun searchMovies(query: String, page: Int = 1): Call<MovieResponse> {
        return ApiClient.movieApiService.searchMovies(ApiClient.API_KEY, query, page = page)
    }
    
    fun getTopRatedMovies(page: Int = 1): Call<MovieResponse> {
        return ApiClient.movieApiService.getTopRatedMovies(ApiClient.API_KEY, page = page)
    }
    
    fun getUpcomingMovies(page: Int = 1): Call<MovieResponse> {
        return ApiClient.movieApiService.getUpcomingMovies(ApiClient.API_KEY, page = page)
    }
    
    fun getMovieVideos(movieId: Int): Call<VideoResponse> {
        return ApiClient.movieApiService.getMovieVideos(movieId, ApiClient.API_KEY)
    }
}