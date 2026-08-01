package com.example.data.history

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "history")
data class HistoryItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val originalImagePath: String,
    val enhancedImagePath: String,
    val thumbnailPath: String,
    val timestamp: Long = System.currentTimeMillis(),
    val originalResolution: String,
    val enhancedResolution: String,
    val fileSizeFormatted: String,
    val presetUsed: String = "Auto"
)
