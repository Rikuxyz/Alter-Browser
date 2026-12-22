package com.example.viewmodel

import android.Manifest
import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.AlterBrowserApp
import com.example.core.AeroAccent
import com.example.core.AeroWallpaper
import com.example.core.BrowserConstants
import com.example.core.BubbleMotion
import com.example.core.MotionUtils
import com.example.core.SearchEngine
import com.example.core.UrlUtils
import com.example.data.BookmarkEntity
import com.example.data.SavedTabEntity
import com.example.engine.WebEngineCallbacks
import com.example.engine.WebViewPool
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * Constellation-style central coordinator uniting tabs, Room storage, DataStore settings,
 * customization state, and the lightweight WebViewPool engine layer.
 */
class BrowserViewModel(application: Application) : AndroidViewModel(application), WebEngineCallbacks {

    private val app = application as AlterBrowserApp
    private val repository = app.browserRepository
    private val settingsRepo = app.settingsRepository

    val webViewPool = WebViewPool(application.applicationContext, this)

    private val _uiState = MutableStateFlow(
        BrowserUiState(
            systemReducedMotion = MotionUtils.isSystemReducedMotion(application)
        )
    )
    val uiState: StateFlow<BrowserUiState> = _uiState.asStateFlow()

    init {
        restoreTabs()
        observeSettings()
        observeBookmarksAndHistory()
    }

    private fun restoreTabs() {
        viewModelScope.launch {
            val saved = repository.loadSavedTabs()
            if (saved.isNotEmpty()) {
                val restoredTabs = saved.map {
                    BrowserTab(
                        id = it.tabId,
                        title = it.title.ifBlank { UrlUtils.extractTitleFallback(it.url) },
                        url = it.url,
                        isPrivate = it.isPrivate,
                        isSecure = UrlUtils.isSecureUrl(it.url)
                    )
                }
                val first = restoredTabs.first()
                _uiState.update { state ->
                    state.copy(
                        tabs = restoredTabs,
                        activeTabId = first.id,
                        addressInput = if (UrlUtils.isHomeUrl(first.url)) "" else first.url
                    )
                }
            }
        }
    }

    private fun observeSettings() {
        viewModelScope.launch {
            settingsRepo.settings.collect { settings ->
                webViewPool.updateSettings(settings)
                _uiState.update { it.copy(settings = settings) }
            }
        }
    }

    private fun observeBookmarksAndHistory() {
        viewModelScope.launch {
            repository.bookmarks.collect { items ->
                _uiState.update { it.copy(bookmarks = items) }
            }
        }
        viewModelScope.launch {
            repository.quickDials.collect { items ->
                _uiState.update { it.copy(quickDials = items) }
            }
        }
        viewModelScope.launch {
            repository.history.collect { items ->
                _uiState.update { it.copy(history = items) }
            }
        }
        viewModelScope.launch {
            repository.recentHistory.collect { items ->
                _uiState.update { it.copy(recentHistory = items) }
            }
        }
        viewModelScope.launch {
            repository.downloads.collect { items ->
                _uiState.update { it.copy(downloads = items) }
            }
        }
    }

    private fun persistTabsAsync() {
        val currentTabs = _uiState.value.tabs
        viewModelScope.launch {
            val entities = currentTabs
                .filterNot { it.isPrivate }
                .mapIndexed { index, tab ->
                    SavedTabEntity(
                        tabId = tab.id,
                        title = tab.title,
                        url = tab.url,
                        position = index,
                        isPrivate = false
                    )
                }
            repository.persistTabs(entities)
        }
    }

    fun refreshSystemMotionState() {
        val reduced = MotionUtils.isSystemReducedMotion(app)
        _uiState.update { it.copy(systemReducedMotion = reduced) }
    }

    // Navigation & Omnibox
    fun onAddressInputChanged(input: String) {
        _uiState.update { it.copy(addressInput = input) }
    }

    fun onAddressFocusChanged(focused: Boolean) {
        _uiState.update { state ->
            val display = if (UrlUtils.isHomeUrl(state.activeTab.url)) "" else state.activeTab.url
            state.copy(isAddressFocused = focused, addressInput = display)
        }
    }

    fun submitAddress(rawInput: String) {
        val state = _uiState.value
        val targetUrl = UrlUtils.resolveInputToUrl(rawInput, state.settings.searchEngine)
        navigateActiveTab(targetUrl)
    }

    fun openExternalUrl(url: String) {
        if (!UrlUtils.isAllowedWebScheme(url)) return
        createNewTab(url = url, isPrivate = false)
    }

    fun navigateActiveTab(url: String) {
        val activeId = _uiState.value.activeTabId
        val isHome = UrlUtils.isHomeUrl(url)
        _uiState.update { state ->
            state.copy(
                tabs = state.tabs.map { tab ->
                    if (tab.id == activeId) {
                        tab.copy(
                            url = url,
                            title = if (isHome) "New Tab" else UrlUtils.extractTitleFallback(url),
                            isLoading = !isHome,
                            progress = if (isHome) 0f else 0.1f,
                            isSecure = UrlUtils.isSecureUrl(url),
                            blockedCount = 0,
                            isReaderActive = false
                        )
                    } else tab
                },
                addressInput = if (isHome) "" else url,
                isAddressFocused = false,
                activeOverlay = BrowserOverlay.NONE,
                isToolbarMinimized = false,
                findState = FindInPageState()
            )
        }
        if (!isHome) {
            val activeTab = _uiState.value.activeTab
            webViewPool.getOrCreate(activeId, activeTab.isPrivate)
            webViewPool.loadUrl(activeId, url)
        }
        persistTabsAsync()
    }

    fun goHome() {
        val activeId = _uiState.value.activeTabId
        webViewPool.stop(activeId)
        navigateActiveTab(BrowserConstants.NEW_TAB_URL)
    }

    fun goBack() {
        val active = _uiState.value.activeTab
        if (UrlUtils.isHomeUrl(active.url)) return
        val navigated = webViewPool.goBack(active.id)
        if (!navigated) {
            goHome()
        }
    }

    fun goForward() {
        val active = _uiState.value.activeTab
        if (!UrlUtils.isHomeUrl(active.url)) {
            webViewPool.goForward(active.id)
        }
    }

    fun reloadOrStop() {
        val active = _uiState.value.activeTab
        if (UrlUtils.isHomeUrl(active.url)) return
        if (active.isLoading) {
            webViewPool.stop(active.id)
            _uiState.update { state ->
                state.copy(
                    tabs = state.tabs.map {
                        if (it.id == active.id) it.copy(isLoading = false, progress = 0f) else it
                    }
                )
            }
        } else {
            webViewPool.reload(active.id)
        }
    }

    // Window Aero Glass title bar actions
    fun toggleMinimizeToolbar() {
        _uiState.update { it.copy(isToolbarMinimized = !it.isToolbarMinimized) }
    }

    fun toggleMaximizeWindow() {
        _uiState.update { it.copy(isWindowMaximized = !it.isWindowMaximized) }
    }

    // Tabs management
    fun createNewTab(url: String = BrowserConstants.NEW_TAB_URL, isPrivate: Boolean = false) {
        val newId = "tab-${UUID.randomUUID().toString().take(8)}"
        val isHome = UrlUtils.isHomeUrl(url)
        val newTab = BrowserTab(
            id = newId,
            title = if (isPrivate && isHome) "Private Tab" else if (isHome) "New Tab" else UrlUtils.extractTitleFallback(url),
            url = url,
            isPrivate = isPrivate,
            isLoading = !isHome,
            progress = if (isHome) 0f else 0.1f,
            isSecure = UrlUtils.isSecureUrl(url)
        )
        _uiState.update { state ->
            state.copy(
                tabs = state.tabs + newTab,
                activeTabId = newId,
                addressInput = if (isHome) "" else url,
                isAddressFocused = false,
                activeOverlay = BrowserOverlay.NONE,
                isToolbarMinimized = false,
                findState = FindInPageState()
            )
        }
        if (!isHome) {
            webViewPool.getOrCreate(newId, isPrivate)
            webViewPool.loadUrl(newId, url)
        }
        persistTabsAsync()
    }

    fun selectTab(tabId: String) {
        val target = _uiState.value.tabs.find { it.id == tabId } ?: return
        _uiState.update { state ->
            state.copy(
                activeTabId = target.id,
                addressInput = if (UrlUtils.isHomeUrl(target.url)) "" else target.url,
                isAddressFocused = false,
                activeOverlay = BrowserOverlay.NONE,
                findState = FindInPageState()
            )
        }
    }

    fun closeTab(tabId: String) {
        val currentTabs = _uiState.value.tabs
        webViewPool.destroyTab(tabId)
        if (currentTabs.size <= 1) {
            val replacement = BrowserTab(id = "tab-${UUID.randomUUID().toString().take(8)}")
            _uiState.update { state ->
                state.copy(
                    tabs = listOf(replacement),
                    activeTabId = replacement.id,
                    addressInput = "",
                    isAddressFocused = false,
                    isToolbarMinimized = false,
                    findState = FindInPageState()
                )
            }
            persistTabsAsync()
            return
        }

        val index = currentTabs.indexOfFirst { it.id == tabId }.coerceAtLeast(0)
        val remaining = currentTabs.filterNot { it.id == tabId }
        val nextActiveId = if (_uiState.value.activeTabId == tabId) {
            remaining[index.coerceAtMost(remaining.lastIndex)].id
        } else {
            _uiState.value.activeTabId
        }
        val nextActive = remaining.find { it.id == nextActiveId } ?: remaining.first()

        _uiState.update { state ->
            state.copy(
                tabs = remaining,
                activeTabId = nextActive.id,
                addressInput = if (UrlUtils.isHomeUrl(nextActive.url)) "" else nextActive.url
            )
        }
        persistTabsAsync()
    }

    fun closeActiveTab() {
        closeTab(_uiState.value.activeTabId)
    }

    // Overlays
    fun setOverlay(overlay: BrowserOverlay) {
        _uiState.update { state ->
            state.copy(
                activeOverlay = if (state.activeOverlay == overlay) BrowserOverlay.NONE else overlay,
                isAddressFocused = false
            )
        }
        if (overlay == BrowserOverlay.DOWNLOADS) {
            refreshSystemDownloads()
        }
    }

    fun closeOverlay() {
        _uiState.update { it.copy(activeOverlay = BrowserOverlay.NONE) }
    }

    // Bookmarks & History
    fun toggleCurrentBookmark() {
        val tab = _uiState.value.activeTab
        if (UrlUtils.isHomeUrl(tab.url)) return
        viewModelScope.launch {
            val saved = repository.toggleBookmark(tab.title, tab.url)
            showToast(if (saved) "Bookmark added" else "Bookmark removed")
        }
    }

    fun openAddBookmarkDialog() {
        val tab = _uiState.value.activeTab
        _uiState.update {
            it.copy(
                bookmarkEditor = BookmarkEditorState(
                    initialTitle = if (UrlUtils.isHomeUrl(tab.url)) "" else tab.title,
                    initialUrl = if (UrlUtils.isHomeUrl(tab.url)) "https://" else tab.url,
                    isPinned = true
                ),
                activeOverlay = BrowserOverlay.NONE
            )
        }
    }

    fun dismissBookmarkDialog() {
        _uiState.update { it.copy(bookmarkEditor = null) }
    }

    fun saveBookmark(title: String, url: String, isPinned: Boolean) {
        val normalized = UrlUtils.resolveInputToUrl(url, _uiState.value.settings.searchEngine)
        if (UrlUtils.isHomeUrl(normalized)) return
        viewModelScope.launch {
            repository.saveBookmark(title, normalized, isPinned)
            _uiState.update { it.copy(bookmarkEditor = null) }
            showToast("Bookmark saved")
        }
    }

    fun toggleBookmarkPinned(bookmark: BookmarkEntity) {
        viewModelScope.launch {
            repository.setBookmarkPinned(bookmark, !bookmark.isPinned)
        }
    }

    fun deleteBookmark(id: Long) {
        viewModelScope.launch {
            repository.deleteBookmark(id)
        }
    }

    fun deleteHistoryItem(id: Long) {
        viewModelScope.launch {
            repository.deleteHistoryItem(id)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearAllHistory()
            showToast("Browsing history cleared")
        }
    }

    fun deleteDownload(id: Long) {
        viewModelScope.launch {
            repository.deleteDownload(id)
        }
    }

    fun clearDownloads() {
        viewModelScope.launch {
            repository.clearAllDownloads()
            showToast("Downloads list cleared")
        }
    }

    fun refreshSystemDownloads() {
        viewModelScope.launch {
            val active = repository.getActiveSystemDownloads()
            if (active.isEmpty()) return@launch
            val dm = app.getSystemService(android.content.Context.DOWNLOAD_SERVICE)
                as? android.app.DownloadManager ?: return@launch
            for (item in active) {
                runCatching {
                    val query = android.app.DownloadManager.Query().setFilterById(item.downloadManagerId)
                    dm.query(query)?.use { cursor ->
                        if (cursor.moveToFirst()) {
                            val statusCol = cursor.getColumnIndex(android.app.DownloadManager.COLUMN_STATUS)
                            val soFarCol = cursor.getColumnIndex(android.app.DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)
                            val totalCol = cursor.getColumnIndex(android.app.DownloadManager.COLUMN_TOTAL_SIZE_BYTES)
                            val dmStatus = if (statusCol >= 0) cursor.getInt(statusCol) else -1
                            val soFar = if (soFarCol >= 0) cursor.getLong(soFarCol).coerceAtLeast(0L) else 0L
                            val total = if (totalCol >= 0) cursor.getLong(totalCol).coerceAtLeast(0L) else item.sizeBytes
                            val mappedStatus = when (dmStatus) {
                                android.app.DownloadManager.STATUS_SUCCESSFUL -> "COMPLETED"
                                android.app.DownloadManager.STATUS_FAILED -> "FAILED"
                                android.app.DownloadManager.STATUS_PENDING,
                                android.app.DownloadManager.STATUS_PAUSED -> "PENDING"
                                else -> "DOWNLOADING"
                            }
                            val uriStr = if (mappedStatus == "COMPLETED") {
                                dm.getUriForDownloadedFile(item.downloadManagerId)?.toString()
                            } else {
                                null
                            }
                            repository.updateDownloadState(
                                id = item.id,
                                status = mappedStatus,
                                sizeBytes = if (total > 0L) total else soFar.coerceAtLeast(item.sizeBytes),
                                downloadedBytes = if (mappedStatus == "COMPLETED" && total > 0L) total else soFar,
                                contentUri = uriStr
                            )
                        }
                    }
                }
            }
        }
    }

    // Find in page
    fun toggleFindInPage() {
        _uiState.update { state ->
            val nextVisible = !state.findState.isVisible
            if (!nextVisible) {
                webViewPool.clearFind(state.activeTabId)
            }
            state.copy(
                findState = FindInPageState(isVisible = nextVisible),
                activeOverlay = BrowserOverlay.NONE
            )
        }
    }

    fun updateFindQuery(query: String) {
        _uiState.update { it.copy(findState = it.findState.copy(query = query)) }
        webViewPool.findInPage(_uiState.value.activeTabId, query)
    }

    fun findNext(forward: Boolean) {
        webViewPool.findNext(_uiState.value.activeTabId, forward)
    }

    // Reader mode
    fun toggleReaderMode() {
        val active = _uiState.value.activeTab
        if (UrlUtils.isHomeUrl(active.url)) return
        webViewPool.toggleReaderMode(active.id)
        closeOverlay()
    }

    // Settings
    fun setSearchEngine(engine: SearchEngine) {
        viewModelScope.launch { settingsRepo.setSearchEngine(engine) }
    }

    fun setShieldEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setShieldEnabled(enabled) }
    }

    fun setJavaScriptEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setJavaScriptEnabled(enabled) }
    }

    fun setLoadImages(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setLoadImages(enabled) }
    }

    fun setDesktopMode(enabled: Boolean) {
        val active = _uiState.value.activeTab
        _uiState.update {
            it.copy(settings = it.settings.copy(desktopMode = enabled))
        }
        webViewPool.applyDesktopModeNow(enabled, active.id, active.url)
        viewModelScope.launch {
            settingsRepo.setDesktopMode(enabled)
        }
        showToast(if (enabled) "Desktop Mode enabled" else "Mobile Mode enabled")
    }

    fun setDoNotTrack(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setDoNotTrack(enabled) }
    }

    fun setReducedMotion(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setReducedMotion(enabled) }
    }

    fun setTextZoom(zoom: Int) {
        viewModelScope.launch { settingsRepo.setTextZoom(zoom) }
    }

    // Customize Aero Theme & Layout
    fun setWallpaper(wallpaper: AeroWallpaper) {
        viewModelScope.launch { settingsRepo.setWallpaper(wallpaper) }
    }

    fun setAccent(accent: AeroAccent) {
        viewModelScope.launch { settingsRepo.setAccent(accent) }
    }

    fun setBubbleMotion(motion: BubbleMotion) {
        viewModelScope.launch { settingsRepo.setBubbleMotion(motion) }
    }

    fun setGlassOpacity(opacity: Float) {
        viewModelScope.launch { settingsRepo.setGlassOpacity(opacity) }
    }

    fun setShowHeroBanner(show: Boolean) {
        viewModelScope.launch { settingsRepo.setShowHeroBanner(show) }
    }

    fun setShowStatusPills(show: Boolean) {
        viewModelScope.launch { settingsRepo.setShowStatusPills(show) }
    }

    fun setShowQuickAccess(show: Boolean) {
        viewModelScope.launch { settingsRepo.setShowQuickAccess(show) }
    }

    fun setShowRecentHistory(show: Boolean) {
        viewModelScope.launch { settingsRepo.setShowRecentHistory(show) }
    }

    fun setBypassAiBridgeEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepo.setBypassAiBridgeEnabled(enabled)
            _uiState.update {
                it.copy(bridgeStatus = if (enabled) "Ready — reload page to activate" else "Disabled")
            }
            showToast(if (enabled) "Bypass Bridge enabled" else "Bypass Bridge disabled")
        }
    }

    fun setBypassAiBridgeAllSites(allSites: Boolean) {
        viewModelScope.launch {
            settingsRepo.setBypassAiBridgeAllSites(allSites)
            showToast(
                if (allSites) "Bypass Bridge set to all websites"
                else "Bypass Bridge scoped to aistudio.google.com & ai.studio"
            )
        }
    }

    fun reloadActivePage() {
        val active = _uiState.value.activeTab
        if (!UrlUtils.isHomeUrl(active.url)) {
            webViewPool.reload(active.id)
        }
        closeOverlay()
    }

    fun resetAppearanceDefaults() {
        viewModelScope.launch {
            settingsRepo.resetAppearanceDefaults()
            showToast("Aero appearance reset to default")
        }
    }

    fun clearAllBrowsingData() {
        webViewPool.clearAllCachesAndCookies()
        viewModelScope.launch {
            repository.clearAllHistory()
            settingsRepo.resetBlockedCounter()
            showToast("Cache, cookies, and history cleared")
        }
    }

    // SSL Warning resolution
    fun resolveSslWarning(proceed: Boolean) {
        val warning = _uiState.value.sslWarning ?: return
        webViewPool.resolveSslError(warning.tabId, proceed)
        _uiState.update { it.copy(sslWarning = null) }
    }

    // File upload & site permissions
    fun consumeFileUploadRequest() {
        _uiState.update { it.copy(pendingFileUpload = null) }
    }

    fun completeFileUpload(uris: Array<Uri>?) {
        _uiState.update { it.copy(pendingFileUpload = null) }
        webViewPool.completeFileUpload(uris)
    }

    fun resolveSitePermission(allow: Boolean) {
        val pending = _uiState.value.pendingSitePermission ?: return
        _uiState.update { it.copy(pendingSitePermission = null) }
        when (pending.kind) {
            SitePermissionKind.MEDIA -> webViewPool.resolveWebPermission(allow)
            SitePermissionKind.LOCATION -> webViewPool.resolveGeolocation(allow)
        }
    }

    // Toast feedback
    fun showToast(message: String) {
        _uiState.update { it.copy(toastMessage = message) }
    }

    fun consumeToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    // WebEngineCallbacks
    override fun onPageStarted(tabId: String, url: String) {
        _uiState.update { state ->
            val isActive = tabId == state.activeTabId
            state.copy(
                tabs = state.tabs.map { tab ->
                    if (tab.id == tabId) {
                        tab.copy(
                            url = url,
                            isLoading = true,
                            progress = 0.12f,
                            isSecure = UrlUtils.isSecureUrl(url),
                            isReaderActive = false
                        )
                    } else tab
                },
                addressInput = if (isActive && !state.isAddressFocused) url else state.addressInput
            )
        }
    }

    override fun onPageFinished(
        tabId: String,
        url: String,
        title: String,
        canGoBack: Boolean,
        canGoForward: Boolean
    ) {
        val tab = _uiState.value.tabs.find { it.id == tabId }
        _uiState.update { state ->
            val isActive = tabId == state.activeTabId
            state.copy(
                tabs = state.tabs.map {
                    if (it.id == tabId) {
                        it.copy(
                            url = url,
                            title = title,
                            isLoading = false,
                            progress = 1f,
                            canGoBack = canGoBack,
                            canGoForward = canGoForward,
                            isSecure = UrlUtils.isSecureUrl(url)
                        )
                    } else it
                },
                addressInput = if (isActive && !state.isAddressFocused) url else state.addressInput
            )
        }
        if (tab?.isPrivate == false) {
            viewModelScope.launch { repository.recordVisit(title, url) }
        }
        persistTabsAsync()
    }

    override fun onProgressChanged(tabId: String, progress: Int) {
        val fraction = (progress / 100f).coerceIn(0f, 1f)
        _uiState.update { state ->
            state.copy(
                tabs = state.tabs.map {
                    if (it.id == tabId) {
                        it.copy(progress = fraction, isLoading = progress < 100)
                    } else it
                }
            )
        }
    }

    override fun onTitleReceived(tabId: String, title: String) {
        _uiState.update { state ->
            state.copy(
                tabs = state.tabs.map {
                    if (it.id == tabId) it.copy(title = title) else it
                }
            )
        }
    }

    override fun onTrackerBlocked(tabId: String) {
        _uiState.update { state ->
            state.copy(
                tabs = state.tabs.map {
                    if (it.id == tabId) it.copy(blockedCount = it.blockedCount + 1) else it
                }
            )
        }
        viewModelScope.launch {
            settingsRepo.incrementTotalBlocked(1)
        }
    }

    override fun onSslError(tabId: String, host: String, reason: String) {
        _uiState.update {
            it.copy(sslWarning = SslWarningState(tabId = tabId, host = host, reason = reason))
        }
    }

    override fun onFindResult(activeMatchOrdinal: Int, numberOfMatches: Int) {
        _uiState.update {
            it.copy(
                findState = it.findState.copy(
                    activeMatch = activeMatchOrdinal,
                    totalMatches = numberOfMatches
                )
            )
        }
    }

    override fun onDownloadRequested(
        url: String,
        fileName: String,
        mimeType: String?,
        sizeBytes: Long,
        contentUri: String?,
        downloadManagerId: Long,
        status: String
    ) {
        viewModelScope.launch {
            repository.recordDownload(
                fileName = fileName,
                sourceUrl = url,
                mimeType = mimeType,
                sizeBytes = sizeBytes,
                contentUri = contentUri,
                source = "BROWSER",
                downloadManagerId = downloadManagerId,
                status = status,
                downloadedBytes = if (status == "COMPLETED") sizeBytes else 0L
            )
        }
        showToast("Downloading: $fileName")
    }

    override fun onReaderModeToggled(tabId: String, active: Boolean) {
        _uiState.update { state ->
            state.copy(
                tabs = state.tabs.map {
                    if (it.id == tabId) it.copy(isReaderActive = active) else it
                }
            )
        }
        showToast(if (active) "Reader Mode enabled" else "Reader Mode disabled")
    }

    override fun onBridgeStatusChanged(status: String) {
        _uiState.update { it.copy(bridgeStatus = status) }
    }

    override fun onBridgeApkSaved(
        fileName: String,
        sourceUrl: String,
        sizeBytes: Long,
        contentUri: String?
    ) {
        viewModelScope.launch {
            repository.recordDownload(
                fileName = fileName,
                sourceUrl = sourceUrl,
                mimeType = "application/vnd.android.package-archive",
                sizeBytes = sizeBytes,
                contentUri = contentUri,
                source = "BYPASS_BRIDGE"
            )
        }
        _uiState.update {
            it.copy(
                capturedApkCount = it.capturedApkCount + 1,
                lastCapturedApkName = fileName,
                bridgeStatus = "Saved: $fileName"
            )
        }
        showToast("APK saved to Downloads: $fileName")
    }

    override fun onFileUploadRequested(
        acceptTypes: List<String>,
        allowMultiple: Boolean,
        captureEnabled: Boolean
    ) {
        _uiState.update {
            it.copy(
                pendingFileUpload = FileUploadRequest(
                    requestId = System.nanoTime(),
                    acceptTypes = acceptTypes,
                    allowMultiple = allowMultiple,
                    captureEnabled = captureEnabled
                )
            )
        }
    }

    override fun onWebPermissionRequested(
        host: String,
        labels: List<String>,
        androidPermissions: List<String>
    ) {
        _uiState.update {
            it.copy(
                pendingSitePermission = SitePermissionRequest(
                    host = host,
                    kind = SitePermissionKind.MEDIA,
                    labels = labels,
                    androidPermissions = androidPermissions
                )
            )
        }
    }

    override fun onWebPermissionCanceled() {
        _uiState.update { state ->
            if (state.pendingSitePermission?.kind == SitePermissionKind.MEDIA) {
                state.copy(pendingSitePermission = null)
            } else state
        }
    }

    override fun onGeolocationRequested(host: String) {
        _uiState.update {
            it.copy(
                pendingSitePermission = SitePermissionRequest(
                    host = host,
                    kind = SitePermissionKind.LOCATION,
                    labels = listOf("Location"),
                    androidPermissions = listOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            )
        }
    }

    override fun onGeolocationCanceled() {
        _uiState.update { state ->
            if (state.pendingSitePermission?.kind == SitePermissionKind.LOCATION) {
                state.copy(pendingSitePermission = null)
            } else state
        }
    }

    override fun onCleared() {
        super.onCleared()
        webViewPool.completeFileUpload(null)
        webViewPool.resolveWebPermission(false)
        webViewPool.resolveGeolocation(false)
        webViewPool.destroyAll()
    }
}
