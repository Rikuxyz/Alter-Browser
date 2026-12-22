package com.example.viewmodel

import com.example.core.BrowserConstants
import com.example.core.BubbleMotion
import com.example.data.BookmarkEntity
import com.example.data.BrowserSettings
import com.example.data.DownloadEntity
import com.example.data.HistoryEntity

data class BrowserTab(
    val id: String,
    val title: String = "New Tab",
    val url: String = BrowserConstants.NEW_TAB_URL,
    val isPrivate: Boolean = false,
    val isLoading: Boolean = false,
    val progress: Float = 0f,
    val canGoBack: Boolean = false,
    val canGoForward: Boolean = false,
    val blockedCount: Int = 0,
    val isReaderActive: Boolean = false,
    val isSecure: Boolean = false
)

enum class BrowserOverlay {
    NONE,
    TABS,
    BOOKMARKS,
    HISTORY,
    DOWNLOADS,
    EXTENSIONS,
    SETTINGS,
    CUSTOMIZE,
    MENU
}

data class SslWarningState(
    val tabId: String,
    val host: String,
    val reason: String
)

data class FindInPageState(
    val isVisible: Boolean = false,
    val query: String = "",
    val activeMatch: Int = 0,
    val totalMatches: Int = 0
)

data class BookmarkEditorState(
    val initialTitle: String,
    val initialUrl: String,
    val isPinned: Boolean = true
)

data class FileUploadRequest(
    val requestId: Long = System.currentTimeMillis(),
    val acceptTypes: List<String> = emptyList(),
    val allowMultiple: Boolean = false,
    val captureEnabled: Boolean = false
)

enum class SitePermissionKind {
    MEDIA,
    LOCATION
}

data class SitePermissionRequest(
    val host: String,
    val kind: SitePermissionKind,
    val labels: List<String>,
    val androidPermissions: List<String>
)

data class BrowserUiState(
    val tabs: List<BrowserTab> = listOf(BrowserTab(id = "tab-initial")),
    val activeTabId: String = "tab-initial",
    val addressInput: String = "",
    val isAddressFocused: Boolean = false,
    val isToolbarMinimized: Boolean = false,
    val isWindowMaximized: Boolean = false,
    val activeOverlay: BrowserOverlay = BrowserOverlay.NONE,
    val settings: BrowserSettings = BrowserSettings(),
    val bookmarks: List<BookmarkEntity> = emptyList(),
    val quickDials: List<BookmarkEntity> = emptyList(),
    val history: List<HistoryEntity> = emptyList(),
    val recentHistory: List<HistoryEntity> = emptyList(),
    val downloads: List<DownloadEntity> = emptyList(),
    val sslWarning: SslWarningState? = null,
    val pendingFileUpload: FileUploadRequest? = null,
    val pendingSitePermission: SitePermissionRequest? = null,
    val findState: FindInPageState = FindInPageState(),
    val bookmarkEditor: BookmarkEditorState? = null,
    val systemReducedMotion: Boolean = false,
    val toastMessage: String? = null,
    val bridgeStatus: String = "Ready",
    val capturedApkCount: Int = 0,
    val lastCapturedApkName: String? = null
) {
    val activeTab: BrowserTab
        get() = tabs.find { it.id == activeTabId } ?: tabs.first()

    val isCurrentUrlBookmarked: Boolean
        get() {
            val currentUrl = activeTab.url
            return bookmarks.any { it.url.equals(currentUrl, ignoreCase = true) }
        }

    val effectiveReducedMotion: Boolean
        get() = systemReducedMotion || settings.reducedMotion || settings.bubbleMotion == BubbleMotion.STATIC
}
