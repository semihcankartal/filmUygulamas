package com.example.filmuygulamas.viewmodel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.filmuygulamas.model.Movie // Movie model sınıfı
import com.example.filmuygulamas.model.WatchlistItem // WatchlistItem model sınıfı
import com.example.filmuygulamas.repository.WatchlistRepository // WatchlistRepository import'u
import kotlinx.coroutines.launch

class WatchlistViewModel(private val repository: WatchlistRepository) : ViewModel() {

    // Tüm izleme listesi öğelerini repository'den LiveData olarak alıyoruz
    val allWatchlistItems: LiveData<List<WatchlistItem>> = repository.allWatchlistItems

    // WatchlistItem'ı Movie'ye dönüştürmek için yardımcı metot
    // Bu, HomeFragment veya WatchlistFragment'ta Movie listesi göstermek için kullanılabilir
    fun WatchlistItem.toMovie(): Movie {
        return Movie(
            adult = false, // Varsayılan değer
            backdropPath = null, // Varsayılan değer veya null
            id = this.id,
            title = this.title,
            originalLanguage = "en", // Varsayılan değer
            originalTitle = this.title,
            overview = "", // Varsayılan değer
            posterPath = this.posterPath,
            mediaType = "movie", // Varsayılan değer
            popularity = 0.0, // Varsayılan değer
            releaseDate = this.releaseDate,
            video = false, // Varsayılan değer
            voteAverage = this.voteAverage,
            voteCount = 0, // Varsayılan değer
            isWatched = this.isWatched // <-- isWatched özelliği
        )
    }

    // Watchlist'e film ekle/çıkar fonksiyonu
    // MovieDetailFragment'tan çağrılırken, filmin diğer detaylarını da alması daha iyi olur.
    // Şimdilik basitçe ID ile işlem yapıyor.
    fun toggleWatchlist(movieId: Int, title: String? = null, posterPath: String? = null, releaseDate: String? = null, voteAverage: Double? = null, genres: String? = null) {
        viewModelScope.launch {
            val existingItem = repository.getWatchlistItemById(movieId)
            if (existingItem != null) {
                repository.delete(existingItem)
                Log.d("WatchlistViewModel", "Film listeden çıkarıldı: $movieId")
            } else {
                val itemTitle = title ?: "Bilinmeyen Film"
                val itemReleaseDate = releaseDate ?: ""
                val itemVoteAverage = voteAverage ?: 0.0

                val newItem = WatchlistItem(
                    id = movieId,
                    title = itemTitle,
                    posterPath = posterPath,
                    releaseDate = itemReleaseDate,
                    voteAverage = itemVoteAverage,
                    genres = genres
                )
                repository.insert(newItem)
                Log.d("WatchlistViewModel", "Film listeye eklendi: $movieId")
            }
        }
    }

    // Filmi izlendi olarak işaretle/işaretini kaldır fonksiyonu
    fun toggleWatched(movieId: Int) {
        viewModelScope.launch {
            val existingItem = repository.getWatchlistItemById(movieId)
            if (existingItem != null) {
                val updatedItem = existingItem.copy(isWatched = !existingItem.isWatched)
                repository.update(updatedItem)
                Log.d("WatchlistViewModel", "Film izlendi durumu güncellendi: $movieId -> ${updatedItem.isWatched}")
            } else {
                Log.w("WatchlistViewModel", "İzlendi durumu güncellenecek film bulunamadı: $movieId")
            }
        }
    }

    // ViewModelFactory: WatchlistViewModel'i bağımlılıklarıyla (repository) birlikte oluşturmak için
    class Factory(private val repository: WatchlistRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(WatchlistViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return WatchlistViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}