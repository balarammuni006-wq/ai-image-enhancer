package com.example.data.history

import kotlinx.coroutines.flow.Flow

class HistoryRepository(private val historyDao: HistoryDao) {
    val allHistory: Flow<List<HistoryItem>> = historyDao.getAllHistory()

    fun getRecentHistory(limit: Int = 5): Flow<List<HistoryItem>> = historyDao.getRecentHistory(limit)

    suspend fun addHistory(item: HistoryItem): Long = historyDao.insertHistory(item)

    suspend fun deleteHistory(id: Long) = historyDao.deleteHistoryById(id)

    suspend fun clearHistory() = historyDao.clearAllHistory()
}
