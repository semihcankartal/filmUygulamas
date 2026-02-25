package com.example.filmuygulamas.viewmodel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.filmuygulamas.model.Movie
import com.example.filmuygulamas.model.MovieResponse
import com.example.filmuygulamas.repository.MovieRepository
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class HomeViewModel : ViewModel() {

    private val movieRepository = MovieRepository()

    // Popüler filmler için LiveData
    private val _popularMovies = MutableLiveData<List<Movie>>()
    val popularMovies: LiveData<List<Movie>> get() = _popularMovies

    // En beğenilen filmler (slider) için LiveData
    private val _topRatedMovies = MutableLiveData<List<Movie>>()
    val topRatedMovies: LiveData<List<Movie>> get() = _topRatedMovies

    // Yakında gelenler için LiveData
    private val _upcomingMovies = MutableLiveData<List<Movie>>()
    val upcomingMovies: LiveData<List<Movie>> get() = _upcomingMovies

    // Tüm filmler ızgarası için LiveData
    private val _allMoviesGrid = MutableLiveData<List<Movie>>()
    val allMoviesGrid: LiveData<List<Movie>> get() = _allMoviesGrid

    // Hata durumları için LiveData
    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> get() = _errorMessage

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading

    init {
        fetchPopularMovies()
        fetchTopRatedMovies()
        fetchUpcomingMovies()
    }

    /**
     * Popüler filmleri TMDb API'sinden çeken fonksiyon.
     */
    private fun fetchPopularMovies() {
        movieRepository.getPopularMovies(page = 1)
            .enqueue(object : Callback<MovieResponse> {
                override fun onResponse(call: Call<MovieResponse>, response: Response<MovieResponse>) {
                    if (response.isSuccessful) {
                        response.body()?.let {
                            _popularMovies.postValue(it.results)
                            Log.d("HomeViewModel", "Popüler Filmler başarıyla çekildi.")
                        }
                    } else {
                        _errorMessage.postValue("Popüler Filmler yüklenemedi: ${response.code()}")
                        Log.e("HomeViewModel", "Popüler Filmler hatası: ${response.code()}")
                    }
                    _isLoading.postValue(false)
                }

                override fun onFailure(call: Call<MovieResponse>, t: Throwable) {
                    _errorMessage.postValue("Ağ hatası: ${t.message}")
                    Log.e("HomeViewModel", "Popüler Filmler ağ hatası: ${t.message}", t)
                    _isLoading.postValue(false)
                }
            })
    }

    /**
     * En beğenilen filmleri TMDb API'sinden çeken fonksiyon.
     */
    private fun fetchTopRatedMovies() {
        movieRepository.getTopRatedMovies(page = 1)
            .enqueue(object : Callback<MovieResponse> {
                override fun onResponse(call: Call<MovieResponse>, response: Response<MovieResponse>) {
                    if (response.isSuccessful) {
                        response.body()?.let {
                            _topRatedMovies.postValue(it.results)
                            Log.d("HomeViewModel", "En Beğenilen Filmler başarıyla çekildi.")
                        }
                    } else {
                        _errorMessage.postValue("En Beğenilen Filmler yüklenemedi: ${response.code()}")
                        Log.e("HomeViewModel", "En Beğenilen Filmler hatası: ${response.code()}")
                    }
                    _isLoading.postValue(false)
                }

                override fun onFailure(call: Call<MovieResponse>, t: Throwable) {
                    _errorMessage.postValue("Ağ hatası: ${t.message}")
                    Log.e("HomeViewModel", "En Beğenilen Filmler ağ hatası: ${t.message}", t)
                    _isLoading.postValue(false)
                }
            })
    }

    /**
     * Yakında gelecek filmleri TMDb API'sinden çeken fonksiyon.
     */
    private fun fetchUpcomingMovies() {
        movieRepository.getUpcomingMovies(page = 1)
            .enqueue(object : Callback<MovieResponse> {
                override fun onResponse(call: Call<MovieResponse>, response: Response<MovieResponse>) {
                    if (response.isSuccessful) {
                        response.body()?.let {
                            _upcomingMovies.postValue(it.results)
                            Log.d("HomeViewModel", "Yakında Gelenler başarıyla çekildi.")
                        }
                    } else {
                        _errorMessage.postValue("Yakında Gelenler yüklenemedi: ${response.code()}")
                        Log.e("HomeViewModel", "Yakında Gelenler hatası: ${response.code()}")
                    }
                    _isLoading.postValue(false)
                }

                override fun onFailure(call: Call<MovieResponse>, t: Throwable) {
                    _errorMessage.postValue("Ağ hatası: ${t.message}")
                    Log.e("HomeViewModel", "Yakında Gelenler ağ hatası: ${t.message}", t)
                    _isLoading.postValue(false)
                }
            })
    }

    /**
     * Tüm filmleri ızgara görünümü için TMDb API'sinden çeken fonksiyon.
     */
    private fun fetchAllMoviesGrid() {
        val allFetchedMovies = mutableListOf<Movie>()
        val numberOfPagesToFetch = 3
        var fetchedPages = 0

        for (page in 1..numberOfPagesToFetch) {
            movieRepository.getUpcomingMovies(page = page)
                .enqueue(object : Callback<MovieResponse> {
                    override fun onResponse(call: Call<MovieResponse>, response: Response<MovieResponse>) {
                        if (response.isSuccessful) {
                            response.body()?.results?.let { movies ->
                                allFetchedMovies.addAll(movies)
                            }
                        }
                        fetchedPages++
                        if (fetchedPages == numberOfPagesToFetch) {
                            _allMoviesGrid.postValue(allFetchedMovies)
                            _isLoading.postValue(false)
                        }
                    }

                    override fun onFailure(call: Call<MovieResponse>, t: Throwable) {
                        fetchedPages++
                        if (fetchedPages == numberOfPagesToFetch) {
                            _allMoviesGrid.postValue(allFetchedMovies)
                            _isLoading.postValue(false)
                        }
                    }
                })
        }
    }
}