package com.example.filmuygulamas.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.filmuygulamas.dao.WatchlistDao // WatchlistDao import'u
import com.example.filmuygulamas.model.WatchlistItem // WatchlistItem import'u

@Database(entities = [WatchlistItem::class], version = 3, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun watchlistDao(): WatchlistDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "film_database" // Veritabanı adı
                )
                .fallbackToDestructiveMigration() // Schema değiştiğinde eski verileri siler
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}