package com.example.data

import com.example.core.BrowserConstants
import com.example.core.UrlUtils
import kotlinx.coroutines.flow.Flow

class BrowserRepository(private val dao: BrowserDao) {

    val bookmarks: Flow<List<BookmarkEntity>> = dao.observeBookmarks()
    val quickDials: Flow<List<BookmarkEntity>> = dao.observeQuickDials()
    val history: Flow<List<HistoryEntity>> = dao.observeHistory()
    val recentHistory: Flow<List<HistoryEntity>> = dao.observeRecentHistory()
    val downloads: Flow<List<DownloadEntity>> = dao.observeDownloads()

    suspend fun toggleBookmark(title: String, url: String): Boolean {
        if (UrlUtils.isHomeUrl(url)) return false
        val existing = dao.getBookmarkByUrl(url)
        return if (existing != null) {
            dao.deleteBookmarkById(existing.id)
            false
        } else {
            val cleanTitle = title.ifBlank { UrlUtils.extractTitleFallback(url) }
            val palette = listOf(0xFF0E7490, 0xFF1E88E5, 0xFF2E9938, 0xFF0B62B8, 0xFF1976D2, 0xFF00838F)
            val color = palette[(cleanTitle.hashCode().and(0x7fffffff)) % palette.size]
            dao.insertBookmark(
                BookmarkEntity(
                    title = cleanTitle.take(40),
                    url = url,
                    shortCode = UrlUtils.extractInitials(cleanTitle),
                    accentHex = color,
                    isPinned = false
                )
            )
            true
        }
    }

    suspend fun saveBookmark(title: String, url: String, isPinned: Boolean) {
        val cleanTitle = title.trim().ifBlank { UrlUtils.extractTitleFallback(url) }
        val cleanUrl = url.trim()
        val existing = dao.getBookmarkByUrl(cleanUrl)
        if (existing != null) {
            dao.updateBookmark(
                existing.copy(
                    title = cleanTitle.take(40),
                    shortCode = UrlUtils.extractInitials(cleanTitle),
                    isPinned = isPinned
                )
            )
        } else {
            val palette = listOf(0xFF0E7490, 0xFF1E88E5, 0xFF2E9938, 0xFF0B62B8, 0xFF00838F)
            val color = palette[(cleanTitle.hashCode().and(0x7fffffff)) % palette.size]
            dao.insertBookmark(
                BookmarkEntity(
                    title = cleanTitle.take(40),
                    url = cleanUrl,
                    shortCode = UrlUtils.extractInitials(cleanTitle),
                    accentHex = color,
                    isPinned = isPinned
                )
            )
        }
    }

    suspend fun deleteBookmark(id: Long) = dao.deleteBookmarkById(id)

    suspend fun setBookmarkPinned(bookmark: BookmarkEntity, isPinned: Boolean) {
        dao.updateBookmark(bookmark.copy(isPinned = isPinned))
    }

    suspend fun recordVisit(title: String, url: String) {
        if (UrlUtils.isHomeUrl(url)) return
        dao.insertHistory(
            HistoryEntity(
                title = title.ifBlank { UrlUtils.extractTitleFallback(url) }.take(80),
                url = url,
                visitedAt = System.currentTimeMillis()
            )
        )
        dao.trimHistory(BrowserConstants.MAX_HISTORY_ITEMS)
    }

    suspend fun deleteHistoryItem(id: Long) = dao.deleteHistoryById(id)

    suspend fun clearAllHistory() = dao.clearHistory()

    suspend fun loadSavedTabs(): List<SavedTabEntity> = dao.getSavedTabs()

    suspend fun persistTabs(tabs: List<SavedTabEntity>) {
        dao.clearSavedTabs()
        val publicTabs = tabs.filterNot { it.isPrivate }
        if (publicTabs.isNotEmpty()) {
            dao.insertSavedTabs(publicTabs)
        }
    }

    suspend fun recordDownload(
        fileName: String,
        sourceUrl: String,
        mimeType: String? = null,
        sizeBytes: Long = 0L,
        contentUri: String? = null,
        source: String = "BROWSER",
        downloadManagerId: Long = -1L,
        status: String = "COMPLETED",
        downloadedBytes: Long = sizeBytes
    ): Long {
        val cleanName = fileName.trim().ifBlank { "download" }.take(120)
        return dao.insertDownload(
            DownloadEntity(
                fileName = cleanName,
                sourceUrl = sourceUrl.trim(),
                mimeType = mimeType?.trim()?.ifBlank { null },
                sizeBytes = sizeBytes.coerceAtLeast(0L),
                contentUri = contentUri?.trim()?.ifBlank { null },
                source = source,
                downloadedAt = System.currentTimeMillis(),
                downloadManagerId = downloadManagerId,
                status = status,
                downloadedBytes = downloadedBytes.coerceAtLeast(0L)
            )
        )
    }

    suspend fun getActiveSystemDownloads(): List<DownloadEntity> = dao.getActiveSystemDownloads()

    suspend fun updateDownloadState(
        id: Long,
        status: String,
        sizeBytes: Long,
        downloadedBytes: Long,
        contentUri: String?
    ) = dao.updateDownloadState(id, status, sizeBytes, downloadedBytes, contentUri)

    suspend fun deleteDownload(id: Long) = dao.deleteDownloadById(id)

    suspend fun clearAllDownloads() = dao.clearDownloads()
}
