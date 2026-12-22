package com.example.ui

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.webkit.MimeTypeMap
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Tab
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.AeroAccent
import com.example.core.UrlUtils
import com.example.ui.components.AeroAddressBar
import com.example.ui.components.AeroBackgroundScene
import com.example.ui.components.AeroGelVariant
import com.example.ui.components.AeroGlossyOrb
import com.example.ui.components.AeroProgressBar
import com.example.ui.components.AeroWindowCaptionButton
import com.example.ui.components.WindowCaptionKind
import com.example.ui.components.aeroAccentTitleBrush
import com.example.ui.screens.BookmarkEditorDialog
import com.example.ui.screens.CustomizeSheet
import com.example.ui.screens.DownloadsSheet
import com.example.ui.screens.ExtensionsSheet
import com.example.ui.screens.FindInPageBar
import com.example.ui.screens.LibrarySheet
import com.example.ui.screens.LibraryTab
import com.example.ui.screens.NewTabScreen
import com.example.ui.screens.QuickMenuSheet
import com.example.ui.screens.SettingsSheet
import com.example.ui.screens.SitePermissionDialog
import com.example.ui.screens.SslWarningDialog
import com.example.ui.screens.TabsSheet
import com.example.ui.theme.AeroGlassBody
import com.example.ui.theme.AeroGlassBorderInner
import com.example.ui.theme.AeroGlassBorderOuter
import com.example.ui.theme.AeroGlassTextShadow
import com.example.ui.theme.AeroSubtleLightShadow
import com.example.viewmodel.BrowserOverlay
import com.example.viewmodel.BrowserViewModel
import com.example.viewmodel.FileUploadRequest
import kotlinx.coroutines.delay

@Composable
fun BrowserScreen(
    viewModel: BrowserViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val activeTab = state.activeTab
    val isHome = UrlUtils.isHomeUrl(activeTab.url)
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current

    val fileUploadLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val uris = extractSelectedUris(result.data)
            viewModel.completeFileUpload(uris)
        } else {
            viewModel.completeFileUpload(null)
        }
    }

    val sitePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val granted = results.values.any { it }
        viewModel.resolveSitePermission(allow = granted)
        if (!granted) {
            viewModel.showToast("Permission denied in Android settings")
        }
    }

    LaunchedEffect(state.pendingFileUpload?.requestId) {
        val req = state.pendingFileUpload ?: return@LaunchedEffect
        viewModel.consumeFileUploadRequest()
        val launched = runCatching {
            val pickerIntent = buildFileChooserIntent(req)
            fileUploadLauncher.launch(Intent.createChooser(pickerIntent, "Select file to upload"))
            true
        }.getOrDefault(false)
        if (!launched) {
            viewModel.completeFileUpload(null)
            viewModel.showToast("No file picker found on this device")
        }
    }

    LaunchedEffect(state.toastMessage) {
        if (state.toastMessage != null) {
            delay(2600L)
            viewModel.consumeToast()
        }
    }

    val shouldInterceptBack = state.sslWarning != null ||
        state.pendingSitePermission != null ||
        state.bookmarkEditor != null ||
        state.activeOverlay != BrowserOverlay.NONE ||
        state.findState.isVisible ||
        state.isAddressFocused ||
        !isHome

    BackHandler(enabled = shouldInterceptBack) {
        when {
            state.sslWarning != null -> viewModel.resolveSslWarning(proceed = false)
            state.pendingSitePermission != null -> viewModel.resolveSitePermission(allow = false)
            state.bookmarkEditor != null -> viewModel.dismissBookmarkDialog()
            state.activeOverlay != BrowserOverlay.NONE -> viewModel.closeOverlay()
            state.findState.isVisible -> viewModel.toggleFindInPage()
            state.isAddressFocused -> focusManager.clearFocus()
            !isHome -> viewModel.goBack()
        }
    }

    val titleBrush = aeroAccentTitleBrush(state.settings.accent, activeTab.isPrivate)
    val outerWindowShape = if (state.isWindowMaximized) RoundedCornerShape(0.dp) else RoundedCornerShape(14.dp)
    val innerWindowShape = if (state.isWindowMaximized) RoundedCornerShape(0.dp) else RoundedCornerShape(13.dp)
    val outerPadding = if (state.isWindowMaximized) 0.dp else 6.dp

    AeroBackgroundScene(
        wallpaper = state.settings.wallpaper,
        bubbleMotion = state.settings.bubbleMotion,
        reducedMotion = state.effectiveReducedMotion,
        isPrivate = activeTab.isPrivate,
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .imePadding()
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = outerPadding, vertical = outerPadding)
                    .then(
                        if (!state.isWindowMaximized) {
                            Modifier
                                .shadow(10.dp, outerWindowShape)
                                .clip(outerWindowShape)
                                .border(1.dp, AeroGlassBorderOuter, outerWindowShape)
                                .padding(1.dp)
                                .clip(innerWindowShape)
                                .border(1.2.dp, AeroGlassBorderInner, innerWindowShape)
                        } else {
                            Modifier
                        }
                    )
                    .background(if (isHome) Color(0x38FFFFFF) else AeroGlassBody)
            ) {
                // Split-gloss Aero Title Bar with explicit minimize, maximize & red close glyphs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .background(titleBrush)
                        .drawWithContent {
                            drawContent()
                            drawLine(
                                color = Color(0xBBFFFFFF),
                                start = Offset(0f, 1.dp.toPx()),
                                end = Offset(size.width, 1.dp.toPx()),
                                strokeWidth = 1.dp.toPx()
                            )
                        }
                        .clickable {
                            if (state.isToolbarMinimized) viewModel.toggleMinimizeToolbar()
                        }
                        .padding(start = 10.dp, end = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (activeTab.isPrivate) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(0x44FFFFFF))
                                .border(1.dp, Color(0xAAFFFFFF), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VisibilityOff,
                                contentDescription = "Private Mode",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.ic_alter_browser_fg_1797950560785),
                            contentDescription = "Alter Browser",
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .border(1.dp, Color(0xCCFFFFFF), CircleShape)
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp)
                    ) {
                        Text(
                            text = if (isHome) {
                                if (activeTab.isPrivate) "Alter Browser — Private" else "Alter Browser"
                            } else {
                                activeTab.title
                            },
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                shadow = AeroGlassTextShadow
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isHome) {
                                if (state.isToolbarMinimized) "Tap bar to show address" else "alter://home"
                            } else {
                                UrlUtils.extractHost(activeTab.url)
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color(0xFFE6F5FF),
                                shadow = AeroSubtleLightShadow
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    AeroWindowCaptionButton(
                        kind = WindowCaptionKind.MINIMIZE,
                        contentDescription = stringResource(R.string.win_minimize),
                        onClick = { viewModel.toggleMinimizeToolbar() },
                        testTag = "browser_minimize_button"
                    )
                    AeroWindowCaptionButton(
                        kind = if (state.isWindowMaximized) WindowCaptionKind.RESTORE else WindowCaptionKind.MAXIMIZE,
                        contentDescription = stringResource(
                            if (state.isWindowMaximized) R.string.win_restore else R.string.win_maximize
                        ),
                        onClick = { viewModel.toggleMaximizeWindow() },
                        testTag = "browser_maximize_button"
                    )
                    AeroWindowCaptionButton(
                        kind = WindowCaptionKind.CLOSE,
                        contentDescription = stringResource(R.string.win_close),
                        onClick = { viewModel.closeActiveTab() },
                        testTag = "browser_close_tab_button"
                    )
                }

                AnimatedVisibility(visible = !state.isToolbarMinimized) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color(0xEEEDF6FF), Color(0xDDE0EFFD))
                                )
                            )
                    ) {
                        AeroAddressBar(
                            tab = activeTab,
                            inputValue = state.addressInput,
                            isFocused = state.isAddressFocused,
                            isBookmarked = state.isCurrentUrlBookmarked,
                            shieldEnabled = state.settings.shieldEnabled,
                            bookmarks = state.bookmarks,
                            history = state.history,
                            onInputChange = viewModel::onAddressInputChanged,
                            onFocusChange = viewModel::onAddressFocusChanged,
                            onSubmit = { query ->
                                focusManager.clearFocus()
                                viewModel.submitAddress(query)
                            },
                            onReloadOrStop = viewModel::reloadOrStop,
                            onToggleBookmark = viewModel::toggleCurrentBookmark
                        )
                        if (activeTab.isLoading && !isHome) {
                            AeroProgressBar(progress = activeTab.progress)
                        }
                    }
                }

                AnimatedVisibility(visible = state.findState.isVisible && !isHome) {
                    FindInPageBar(
                        state = state.findState,
                        onQueryChange = viewModel::updateFindQuery,
                        onNext = viewModel::findNext,
                        onClose = viewModel::toggleFindInPage
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    if (isHome) {
                        NewTabScreen(
                            isPrivate = activeTab.isPrivate,
                            settings = state.settings,
                            quickDials = state.quickDials,
                            recentHistory = state.recentHistory,
                            onNavigate = { target ->
                                focusManager.clearFocus()
                                viewModel.submitAddress(target)
                            },
                            onAddBookmark = viewModel::openAddBookmarkDialog,
                            onOpenBookmarks = { viewModel.setOverlay(BrowserOverlay.BOOKMARKS) },
                            onOpenHistory = { viewModel.setOverlay(BrowserOverlay.HISTORY) },
                            onOpenCustomize = { viewModel.setOverlay(BrowserOverlay.CUSTOMIZE) }
                        )
                    } else {
                        key(activeTab.id) {
                            AndroidView(
                                factory = {
                                    viewModel.webViewPool.getOrCreate(activeTab.id, activeTab.isPrivate)
                                },
                                update = { webView ->
                                    if (webView.url.isNullOrBlank() && !UrlUtils.isHomeUrl(activeTab.url)) {
                                        viewModel.webViewPool.loadUrl(activeTab.id, activeTab.url)
                                    }
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(visible = !state.isToolbarMinimized) {
                AeroBottomToolbar(
                    accent = state.settings.accent,
                    canGoBack = !isHome,
                    canGoForward = !isHome && activeTab.canGoForward,
                    tabCount = state.tabs.size,
                    isPrivate = activeTab.isPrivate,
                    onBack = viewModel::goBack,
                    onForward = viewModel::goForward,
                    onHome = {
                        focusManager.clearFocus()
                        viewModel.goHome()
                    },
                    onTabsClick = {
                        focusManager.clearFocus()
                        viewModel.setOverlay(BrowserOverlay.TABS)
                    },
                    onMenuClick = {
                        focusManager.clearFocus()
                        viewModel.setOverlay(BrowserOverlay.MENU)
                    }
                )
            }
        }

        val showOverlayScrim = state.activeOverlay != BrowserOverlay.NONE ||
            state.sslWarning != null ||
            state.pendingSitePermission != null ||
            state.bookmarkEditor != null

        AnimatedVisibility(
            visible = showOverlayScrim,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x5A063566))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        when {
                            state.sslWarning != null -> viewModel.resolveSslWarning(proceed = false)
                            state.pendingSitePermission != null -> viewModel.resolveSitePermission(allow = false)
                            state.bookmarkEditor != null -> viewModel.dismissBookmarkDialog()
                            else -> viewModel.closeOverlay()
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .widthIn(max = 540.dp)
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .navigationBarsPadding()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { },
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        state.sslWarning != null -> {
                            SslWarningDialog(
                                warning = state.sslWarning!!,
                                accent = state.settings.accent,
                                glassOpacity = state.settings.glassOpacity,
                                onBackToSafety = { viewModel.resolveSslWarning(proceed = false) },
                                onProceedAtRisk = { viewModel.resolveSslWarning(proceed = true) }
                            )
                        }
                        state.pendingSitePermission != null -> {
                            val permReq = state.pendingSitePermission!!
                            SitePermissionDialog(
                                request = permReq,
                                accent = state.settings.accent,
                                glassOpacity = state.settings.glassOpacity,
                                onAllow = {
                                    val missing = permReq.androidPermissions.filter { perm ->
                                        ContextCompat.checkSelfPermission(context, perm) !=
                                            PackageManager.PERMISSION_GRANTED
                                    }
                                    if (missing.isEmpty()) {
                                        viewModel.resolveSitePermission(allow = true)
                                    } else {
                                        sitePermissionLauncher.launch(missing.toTypedArray())
                                    }
                                },
                                onBlock = { viewModel.resolveSitePermission(allow = false) }
                            )
                        }
                        state.bookmarkEditor != null -> {
                            BookmarkEditorDialog(
                                editor = state.bookmarkEditor!!,
                                accent = state.settings.accent,
                                glassOpacity = state.settings.glassOpacity,
                                onSave = viewModel::saveBookmark,
                                onDismiss = viewModel::dismissBookmarkDialog
                            )
                        }
                        state.activeOverlay == BrowserOverlay.TABS -> {
                            TabsSheet(
                                tabs = state.tabs,
                                activeTabId = state.activeTabId,
                                accent = state.settings.accent,
                                glassOpacity = state.settings.glassOpacity,
                                onSelectTab = viewModel::selectTab,
                                onCloseTab = viewModel::closeTab,
                                onNewTab = { isPriv -> viewModel.createNewTab(isPrivate = isPriv) },
                                onDismiss = viewModel::closeOverlay
                            )
                        }
                        state.activeOverlay == BrowserOverlay.BOOKMARKS ||
                            state.activeOverlay == BrowserOverlay.HISTORY -> {
                            LibrarySheet(
                                initialTab = if (state.activeOverlay == BrowserOverlay.HISTORY) {
                                    LibraryTab.HISTORY
                                } else {
                                    LibraryTab.BOOKMARKS
                                },
                                accent = state.settings.accent,
                                glassOpacity = state.settings.glassOpacity,
                                bookmarks = state.bookmarks,
                                history = state.history,
                                onOpenUrl = viewModel::navigateActiveTab,
                                onAddBookmark = viewModel::openAddBookmarkDialog,
                                onDeleteBookmark = viewModel::deleteBookmark,
                                onDeleteHistory = viewModel::deleteHistoryItem,
                                onClearHistory = viewModel::clearHistory,
                                onDismiss = viewModel::closeOverlay
                            )
                        }
                        state.activeOverlay == BrowserOverlay.DOWNLOADS -> {
                            DownloadsSheet(
                                accent = state.settings.accent,
                                glassOpacity = state.settings.glassOpacity,
                                downloads = state.downloads,
                                onDeleteDownload = viewModel::deleteDownload,
                                onClearDownloads = viewModel::clearDownloads,
                                onRefreshDownloads = viewModel::refreshSystemDownloads,
                                onOpenUrl = viewModel::navigateActiveTab,
                                onShowMessage = viewModel::showToast,
                                onDismiss = viewModel::closeOverlay
                            )
                        }
                        state.activeOverlay == BrowserOverlay.EXTENSIONS -> {
                            ExtensionsSheet(
                                settings = state.settings,
                                bridgeStatus = state.bridgeStatus,
                                capturedApkCount = state.capturedApkCount,
                                lastCapturedApkName = state.lastCapturedApkName,
                                onToggleBypassAiBridge = viewModel::setBypassAiBridgeEnabled,
                                onToggleAllSitesMode = viewModel::setBypassAiBridgeAllSites,
                                onReloadActivePage = viewModel::reloadActivePage,
                                onDismiss = viewModel::closeOverlay
                            )
                        }
                        state.activeOverlay == BrowserOverlay.CUSTOMIZE -> {
                            CustomizeSheet(
                                settings = state.settings,
                                bookmarks = state.bookmarks,
                                onWallpaperChange = viewModel::setWallpaper,
                                onAccentChange = viewModel::setAccent,
                                onBubbleMotionChange = viewModel::setBubbleMotion,
                                onGlassOpacityChange = viewModel::setGlassOpacity,
                                onShowHeroBannerChange = viewModel::setShowHeroBanner,
                                onShowStatusPillsChange = viewModel::setShowStatusPills,
                                onShowQuickAccessChange = viewModel::setShowQuickAccess,
                                onShowRecentHistoryChange = viewModel::setShowRecentHistory,
                                onTogglePinBookmark = viewModel::toggleBookmarkPinned,
                                onDeleteBookmark = viewModel::deleteBookmark,
                                onAddShortcut = viewModel::openAddBookmarkDialog,
                                onResetDefaults = viewModel::resetAppearanceDefaults,
                                onDismiss = viewModel::closeOverlay
                            )
                        }
                        state.activeOverlay == BrowserOverlay.SETTINGS -> {
                            SettingsSheet(
                                settings = state.settings,
                                systemReducedMotion = state.systemReducedMotion,
                                onSearchEngineChange = viewModel::setSearchEngine,
                                onShieldToggle = viewModel::setShieldEnabled,
                                onJavaScriptToggle = viewModel::setJavaScriptEnabled,
                                onLoadImagesToggle = viewModel::setLoadImages,
                                onDesktopModeToggle = viewModel::setDesktopMode,
                                onDoNotTrackToggle = viewModel::setDoNotTrack,
                                onReducedMotionToggle = viewModel::setReducedMotion,
                                onTextZoomChange = viewModel::setTextZoom,
                                onOpenCustomize = { viewModel.setOverlay(BrowserOverlay.CUSTOMIZE) },
                                onClearData = viewModel::clearAllBrowsingData,
                                onDismiss = viewModel::closeOverlay
                            )
                        }
                        state.activeOverlay == BrowserOverlay.MENU -> {
                            QuickMenuSheet(
                                accent = state.settings.accent,
                                glassOpacity = state.settings.glassOpacity,
                                isOnWebPage = !isHome,
                                isDesktopMode = state.settings.desktopMode,
                                isReaderActive = activeTab.isReaderActive,
                                shieldEnabled = state.settings.shieldEnabled,
                                blockedOnTab = activeTab.blockedCount,
                                downloadCount = state.downloads.size,
                                onNewTab = { isPriv -> viewModel.createNewTab(isPrivate = isPriv) },
                                onOpenBookmarks = { viewModel.setOverlay(BrowserOverlay.BOOKMARKS) },
                                onOpenHistory = { viewModel.setOverlay(BrowserOverlay.HISTORY) },
                                onOpenDownloads = { viewModel.setOverlay(BrowserOverlay.DOWNLOADS) },
                                onOpenExtensions = { viewModel.setOverlay(BrowserOverlay.EXTENSIONS) },
                                onOpenCustomize = { viewModel.setOverlay(BrowserOverlay.CUSTOMIZE) },
                                onOpenSettings = { viewModel.setOverlay(BrowserOverlay.SETTINGS) },
                                onFindInPage = viewModel::toggleFindInPage,
                                onToggleReader = viewModel::toggleReaderMode,
                                onToggleDesktop = {
                                    viewModel.setDesktopMode(!state.settings.desktopMode)
                                    viewModel.closeOverlay()
                                },
                                onShare = {
                                    shareUrl(context, activeTab.title, activeTab.url)
                                    viewModel.closeOverlay()
                                },
                                onCopyUrl = {
                                    copyToClipboard(context, activeTab.url)
                                    viewModel.showToast(context.getString(R.string.msg_url_copied))
                                    viewModel.closeOverlay()
                                },
                                onDismiss = viewModel::closeOverlay
                            )
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = state.toastMessage != null,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 78.dp, start = 20.dp, end = 20.dp)
        ) {
            state.toastMessage?.let { msg ->
                Row(
                    modifier = Modifier
                        .shadow(6.dp, RoundedCornerShape(24.dp))
                        .clip(RoundedCornerShape(24.dp))
                        .background(titleBrush)
                        .border(1.dp, Color(0xCCFFFFFF), RoundedCornerShape(24.dp))
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Public,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = Color.White,
                            shadow = AeroGlassTextShadow
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun AeroBottomToolbar(
    accent: AeroAccent,
    canGoBack: Boolean,
    canGoForward: Boolean,
    tabCount: Int,
    isPrivate: Boolean,
    onBack: () -> Unit,
    onForward: () -> Unit,
    onHome: () -> Unit,
    onTabsClick: () -> Unit,
    onMenuClick: () -> Unit
) {
    val barBrush = aeroAccentTitleBrush(accent, isPrivate)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(barBrush)
            .drawWithContent {
                drawContent()
                drawLine(
                    color = Color(0xCCFFFFFF),
                    start = Offset(0f, 1.dp.toPx()),
                    end = Offset(size.width, 1.dp.toPx()),
                    strokeWidth = 1.dp.toPx()
                )
            }
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .align(Alignment.Center)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AeroGlossyOrb(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.nav_back),
                onClick = onBack,
                enabled = canGoBack,
                visualSize = 38.dp,
                variant = AeroGelVariant.PEARL,
                testTag = "nav_back_button"
            )
            AeroGlossyOrb(
                icon = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = stringResource(R.string.nav_forward),
                onClick = onForward,
                enabled = canGoForward,
                visualSize = 38.dp,
                variant = AeroGelVariant.PEARL,
                testTag = "nav_forward_button"
            )
            AeroGlossyOrb(
                icon = Icons.Rounded.Home,
                contentDescription = stringResource(R.string.nav_home),
                onClick = onHome,
                visualSize = 46.dp,
                iconSize = 24.dp,
                variant = AeroGelVariant.GREEN,
                testTag = "nav_home_button"
            )
            AeroGlossyOrb(
                icon = Icons.Rounded.Tab,
                contentDescription = "${stringResource(R.string.nav_tabs)} ($tabCount)",
                badgeText = tabCount.coerceAtMost(99).toString(),
                onClick = onTabsClick,
                visualSize = 38.dp,
                variant = if (isPrivate) AeroGelVariant.TEAL else AeroGelVariant.PEARL,
                testTag = "nav_tabs_button"
            )
            AeroGlossyOrb(
                icon = Icons.Rounded.Menu,
                contentDescription = stringResource(R.string.nav_menu),
                onClick = onMenuClick,
                visualSize = 38.dp,
                variant = AeroGelVariant.PEARL,
                testTag = "nav_menu_button"
            )
        }
    }
}

private fun shareUrl(context: Context, title: String, url: String) {
    runCatching {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, url)
        }
        context.startActivity(Intent.createChooser(intent, "Share link"))
    }
}

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText("URL", text))
}

private fun buildFileChooserIntent(request: FileUploadRequest): Intent {
    val resolvedMimes = request.acceptTypes
        .mapNotNull { raw ->
            when {
                raw == "*/*" -> "*/*"
                raw.contains("/") -> raw
                raw.startsWith(".") -> {
                    val ext = raw.removePrefix(".").lowercase()
                    MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext)
                }
                else -> null
            }
        }
        .distinct()

    val primaryType = when {
        resolvedMimes.isEmpty() || resolvedMimes.contains("*/*") -> "*/*"
        resolvedMimes.size == 1 -> resolvedMimes.first()
        else -> "*/*"
    }

    return Intent(Intent.ACTION_GET_CONTENT).apply {
        addCategory(Intent.CATEGORY_OPENABLE)
        type = primaryType
        if (request.allowMultiple) {
            putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
        }
        if (resolvedMimes.size > 1 && !resolvedMimes.contains("*/*")) {
            putExtra(Intent.EXTRA_MIME_TYPES, resolvedMimes.toTypedArray())
        }
    }
}

private fun extractSelectedUris(data: Intent?): Array<Uri>? {
    if (data == null) return null
    val clip = data.clipData
    if (clip != null && clip.itemCount > 0) {
        val list = ArrayList<Uri>(clip.itemCount)
        for (i in 0 until clip.itemCount) {
            clip.getItemAt(i)?.uri?.let { list.add(it) }
        }
        if (list.isNotEmpty()) return list.toTypedArray()
    }
    val single = data.data
    return if (single != null) arrayOf(single) else null
}
