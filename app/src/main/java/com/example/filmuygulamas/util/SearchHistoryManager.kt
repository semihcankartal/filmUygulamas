package com.example.filmuygulamas.util

import android.content.Context
import android.content.SharedPreferences

class SearchHistoryManager(context: Context) {

    private val prefs: SharedPreferences = 
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREFS_NAME = "search_history"
        private const val KEY_SEARCH_HISTORY = "history"
        private const val MAX_HISTORY_SIZE = 10
        private const val DELIMITER = "||"
    }

    fun addSearchQuery(query: String) {
        if (query.isBlank()) return

        val history = getSearchHistory().toMutableList()
        
        // Eğer aynı sorgu varsa önce çıkar
        history.remove(query)
        
        // Başa ekle
        history.add(0, query)
        
        // Maksimum boyutu aşarsa sondakileri sil
        if (history.size > MAX_HISTORY_SIZE) {
            history.subList(MAX_HISTORY_SIZE, history.size).clear()
        }
        
        saveSearchHistory(history)
    }

    fun getSearchHistory(): List<String> {
        val historyString = prefs.getString(KEY_SEARCH_HISTORY, "") ?: ""
        return if (historyString.isEmpty()) {
            emptyList()
        } else {
            historyString.split(DELIMITER).filter { it.isNotBlank() }
        }
    }

    fun removeSearchQuery(query: String) {
        val history = getSearchHistory().toMutableList()
        history.remove(query)
        saveSearchHistory(history)
    }

    fun clearSearchHistory() {
        prefs.edit().remove(KEY_SEARCH_HISTORY).apply()
    }

    private fun saveSearchHistory(history: List<String>) {
        val historyString = history.joinToString(DELIMITER)
        prefs.edit().putString(KEY_SEARCH_HISTORY, historyString).apply()
    }
}

