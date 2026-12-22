package com.example.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "bookmarks",
    indices = [Index(value = ["url"], unique = true)]
)
data class BookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val url: String,
    val shortCode: String,
    val accentHex: Long,
    val isPinned: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "history",
    indices = [Index(value = ["visitedAt"])]
)
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val url: String,
    val visitedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_tabs")
data class SavedTabEntity(
    @PrimaryKey val tabId: String,
    val title: String,
    val url: String,
    val position: Int,
    val isPrivate: Boolean = false
)

@Entity(
    tableName = "downloads",
    indices = [Index(value = ["downloadedAt"])]
)
data class DownloadEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fileName: String,
    val sourceUrl: String,
    val mimeType: String? = null,
    val sizeBytes: Long = 0L,
    val contentUri: String? = null,
    val source: String = "BROWSER",
    val downloadedAt: Long = System.currentTimeMillis(),
    val downloadManagerId: Long = -1L,
    val status: String = "COMPLETED",
    val downloadedBytes: Long = 0L
)
