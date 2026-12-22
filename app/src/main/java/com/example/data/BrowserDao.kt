package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BrowserDao {

    // Bookmarks
    @Query("SELECT * FROM bookmarks ORDER BY isPinned DESC, createdAt ASC")
    fun observeBookmarks(): Flow<List<BookmarkEntity>>

    @Query("SELECT * FROM bookmarks WHERE isPinned = 1 ORDER BY createdAt ASC LIMIT 8")
    fun observeQuickDials(): Flow<List<BookmarkEntity>>

    @Query("SELECT * FROM bookmarks WHERE url = :url LIMIT 1")
    suspend fun getBookmarkByUrl(url: String): BookmarkEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity): Long

    @Update
    suspend fun updateBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE id = :id")
    suspend fun deleteBookmarkById(id: Long)

    @Query("DELETE FROM bookmarks WHERE url = :url")
    suspend fun deleteBookmarkByUrl(url: String)

    // History
    @Query("SELECT * FROM history ORDER BY visitedAt DESC LIMIT 300")
    fun observeHistory(): Flow<List<HistoryEntity>>

    @Query("SELECT * FROM history ORDER BY visitedAt DESC LIMIT 6")
    fun observeRecentHistory(): Flow<List<HistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(entry: HistoryEntity)

    @Delete
    suspend fun deleteHistoryItem(entry: HistoryEntity)

    @Query("DELETE FROM history WHERE id = :id")
    suspend fun deleteHistoryById(id: Long)

    @Query("DELETE FROM history")
    suspend fun clearHistory()

    @Query("DELETE FROM history WHERE id NOT IN (SELECT id FROM history ORDER BY visitedAt DESC LIMIT :keepCount)")
    suspend fun trimHistory(keepCount: Int)

    // Tabs persistence (non-private tabs only)
    @Query("SELECT * FROM saved_tabs ORDER BY position ASC")
    suspend fun getSavedTabs(): List<SavedTabEntity>

    @Query("DELETE FROM saved_tabs")
    suspend fun clearSavedTabs()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedTabs(tabs: List<SavedTabEntity>)

    // Downloads
    @Query("SELECT * FROM downloads ORDER BY downloadedAt DESC LIMIT 200")
    fun observeDownloads(): Flow<List<DownloadEntity>>

    @Query("SELECT * FROM downloads WHERE downloadManagerId >= 0 AND status IN ('DOWNLOADING', 'PENDING')")
    suspend fun getActiveSystemDownloads(): List<DownloadEntity>

    @Query(
        "UPDATE downloads SET status = :status, sizeBytes = :sizeBytes, " +
            "downloadedBytes = :downloadedBytes, contentUri = COALESCE(:contentUri, contentUri) " +
            "WHERE id = :id"
    )
    suspend fun updateDownloadState(
        id: Long,
        status: String,
        sizeBytes: Long,
        downloadedBytes: Long,
        contentUri: String?
    )

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDownload(entry: DownloadEntity): Long

    @Query("DELETE FROM downloads WHERE id = :id")
    suspend fun deleteDownloadById(id: Long)

    @Query("DELETE FROM downloads")
    suspend fun clearDownloads()
}
