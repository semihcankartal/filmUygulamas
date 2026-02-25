package com.example.filmuygulamas.repository

import androidx.lifecycle.LiveData
import com.example.filmuygulamas.dao.WatchlistDao // WatchlistDao import'u
import com.example.filmuygulamas.model.WatchlistItem // WatchlistItem import'u
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class WatchlistRepository(private val watchlistDao: WatchlistDao) {

    val allWatchlistItems: LiveData<List<WatchlistItem>> = watchlistDao.getAllWatchlistItems()

    suspend fun insert(item: WatchlistItem) {
        withContext(Dispatchers.IO) {
            watchlistDao.insert(item)
        }
    }

    suspend fun update(item: WatchlistItem) {
        withContext(Dispatchers.IO) {
            watchlistDao.update(item)
        }
    }

    suspend fun delete(item: WatchlistItem) {
        withContext(Dispatchers.IO) {
            watchlistDao.delete(item)
        }
    }

    suspend fun getWatchlistItemById(movieId: Int): WatchlistItem? {
        return withContext(Dispatchers.IO) {
            watchlistDao.getWatchlistItemById(movieId)
        }
    }
}