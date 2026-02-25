package com.example.filmuygulamas.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.filmuygulamas.model.WatchlistItem // WatchlistItem model sınıfı tanımlı olmalı

@Dao
interface WatchlistDao {

    @Query("SELECT * FROM watchlist_items ORDER BY title ASC")
    fun getAllWatchlistItems(): LiveData<List<WatchlistItem>>

    @Query("SELECT * FROM watchlist_items WHERE id = :movieId")
    suspend fun getWatchlistItemById(movieId: Int): WatchlistItem?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: WatchlistItem)

    @Update
    suspend fun update(item: WatchlistItem)

    @Delete
    suspend fun delete(item: WatchlistItem)

    @Query("DELETE FROM watchlist_items WHERE id = :movieId")
    suspend fun deleteById(movieId: Int)
}