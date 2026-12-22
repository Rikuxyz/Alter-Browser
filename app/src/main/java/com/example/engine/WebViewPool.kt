package com.example.engine

import android.Manifest
import android.annotation.SuppressLint
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.net.http.SslError
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.util.Base64
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.DownloadListener
import android.webkit.GeolocationPermissions
import android.webkit.JavascriptInterface
import android.webkit.PermissionRequest
import android.webkit.SslErrorHandler
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.webkit.ScriptHandler
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import com.example.core.BrowserConstants
import com.example.core.TrackerBlocker
import com.example.core.UrlUtils
import com.example.data.BrowserSettings
import java.io.File
import java.io.FileOutputStream

/**
 * Callbacks emitted by the WebView engine layer to BrowserViewModel.
 */
interface WebEngineCallbacks {
    fun onPageStarted(tabId: String, url: String)
    fun onPageFinished(tabId: String, url: String, title: String, canGoBack: Boolean, canGoForward: Boolean)
    fun onProgressChanged(tabId: String, progress: Int)
    fun onTitleReceived(tabId: String, title: String)
    fun onTrackerBlocked(tabId: String)
    fun onSslError(tabId: String, host: String, reason: String)
    fun onFindResult(activeMatchOrdinal: Int, numberOfMatches: Int)
    fun onDownloadRequested(
        url: String,
        fileName: String,
        mimeType: String?,
        sizeBytes: Long,
        contentUri: String?,
        downloadManagerId: Long,
        status: String
    )
    fun onReaderModeToggled(tabId: String, active: Boolean)
    fun onBridgeStatusChanged(status: String)
    fun onBridgeApkSaved(
        fileName: String,
        sourceUrl: String,
        sizeBytes: Long,
        contentUri: String?
    )
    fun onFileUploadRequested(
        acceptTypes: List<String>,
        allowMultiple: Boolean,
        captureEnabled: Boolean
    )
    fun onWebPermissionRequested(
        host: String,
        labels: List<String>,
        androidPermissions: List<String>
    )
    fun onWebPermissionCanceled()
    fun onGeolocationRequested(host: String)
    fun onGeolocationCanceled()
}

/**
 * Lightweight WebView pool keeping active tabs warm, fixing deterministic
 * Desktop Mode switching (sync UA + Client Hints + viewport override + m. host
 * normalization), and managing built-in Bypass Bridge injection.
 */
class WebViewPool(
    private val appContext: Context,
    private val callbacks: WebEngineCallbacks
) {
    private val webViews = mutableMapOf<String, WebView>()
    private val defaultUserAgents = mutableMapOf<String, String>()
    private val currentPageUrls = mutableMapOf<String, String>()
    private val currentPageHosts = mutableMapOf<String, String>()
    private val pendingSslHandlers = mutableMapOf<String, SslErrorHandler>()
    private val attachedBridgeTabs = mutableSetOf<String>()
    private val documentStartHandlers = mutableMapOf<String, ScriptHandler>()
    private val mainHandler = Handler(Looper.getMainLooper())

    private var pendingFileChooserCallback: ValueCallback<Array<Uri>>? = null
    private var pendingWebPermissionRequest: PermissionRequest? = null
    private var pendingGeolocationOrigin: String? = null
    private var pendingGeolocationCallback: GeolocationPermissions.Callback? = null

    @Volatile
    private var latestSettings: BrowserSettings = BrowserSettings()

    private val chromeVersionRegex = Regex("""Chrome/([0-9.]+)""")

    fun updateSettings(settings: BrowserSettings) {
        latestSettings = settings
        webViews.forEach { (tabId, webView) ->
            applySettings(tabId, webView, settings)
        }
    }

    /**
     * Synchronously switches Desktop / Mobile mode on the UI thread BEFORE reloading
     * so DataStore emission lag can never leave the WebView using the old User-Agent.
     */
    fun applyDesktopModeNow(enabled: Boolean, activeTabId: String, currentUrl: String) {
        val updated = latestSettings.copy(desktopMode = enabled)
        latestSettings = updated
        webViews.forEach { (tabId, webView) ->
            applySettings(tabId, webView, updated)
        }

        if (UrlUtils.isHomeUrl(currentUrl)) return
        val webView = webViews[activeTabId] ?: return
        val targetUrl = if (enabled) normalizeUrlForDesktop(currentUrl) else currentUrl

        // Clear cached mobile/desktop response mismatch before loading new variant
        webView.stopLoading()
        webView.clearCache(false)
        currentPageUrls[activeTabId] = targetUrl
        currentPageHosts[activeTabId] = UrlUtils.extractHost(targetUrl)

        val headers = buildRequestHeaders(updated, bustCache = true)
        webView.loadUrl(targetUrl, headers)
    }

    private fun buildDesktopUserAgent(defaultUa: String): String {
        val chromeMatch = chromeVersionRegex.find(defaultUa)?.groupValues?.getOrNull(1)
        return if (!chromeMatch.isNullOrBlank()) {
            "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/$chromeMatch Safari/537.36"
        } else {
            BrowserConstants.DESKTOP_USER_AGENT
        }
    }

    private fun normalizeUrlForDesktop(url: String): String {
        return runCatching {
            val uri = Uri.parse(url)
            val host = uri.host ?: return url
            val lower = host.lowercase()
            val desktopHost = when {
                lower == "m.youtube.com" -> "www.youtube.com"
                lower == "m.facebook.com" -> "www.facebook.com"
                lower == "mobile.twitter.com" -> "x.com"
                lower.endsWith(".m.wikipedia.org") -> lower.replace(".m.wikipedia.org", ".wikipedia.org")
                lower.startsWith("m.") && lower.count { it == '.' } >= 2 -> host.substring(2)
                else -> host
            }
            if (desktopHost != host) {
                uri.buildUpon().authority(desktopHost).build().toString()
            } else {
                url
            }
        }.getOrDefault(url)
    }

    private fun buildRequestHeaders(settings: BrowserSettings, bustCache: Boolean = false): Map<String, String> {
        val headers = mutableMapOf<String, String>()
        if (settings.doNotTrack) {
            headers["DNT"] = "1"
        }
        if (settings.desktopMode) {
            headers["Sec-CH-UA-Mobile"] = "?0"
            headers["Sec-CH-UA-Platform"] = "\"Linux\""
        } else {
            headers["Sec-CH-UA-Mobile"] = "?1"
        }
        if (bustCache) {
            headers["Cache-Control"] = "no-cache"
            headers["Pragma"] = "no-cache"
        }
        return headers
    }

    private fun applyDesktopViewportOverride(webView: WebView, enabled: Boolean) {
        if (enabled) {
            webView.evaluateJavascript(DESKTOP_VIEWPORT_JS, null)
        } else {
            webView.evaluateJavascript(RESET_MOBILE_VIEWPORT_JS, null)
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    fun getOrCreate(tabId: String, isPrivate: Boolean): WebView {
        webViews[tabId]?.let { existing ->
            (existing.parent as? ViewGroup)?.removeView(existing)
            return existing
        }

        val webView = WebView(appContext).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(android.graphics.Color.WHITE)

            // Capture unmodified mobile User-Agent once per tab
            val originalUa = settings.userAgentString
            defaultUserAgents[tabId] = originalUa

            settings.apply {
                javaScriptEnabled = latestSettings.javaScriptEnabled
                domStorageEnabled = !isPrivate
                databaseEnabled = false
                allowFileAccess = false
                allowContentAccess = true
                setSupportZoom(true)
                builtInZoomControls = true
                displayZoomControls = false
                useWideViewPort = true
                loadWithOverviewMode = true
                mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                cacheMode = if (isPrivate) WebSettings.LOAD_NO_CACHE else WebSettings.LOAD_DEFAULT
                textZoom = latestSettings.textZoom
                loadsImagesAutomatically = latestSettings.loadImages
                blockNetworkImage = !latestSettings.loadImages
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    safeBrowsingEnabled = true
                }
                userAgentString = if (latestSettings.desktopMode) {
                    buildDesktopUserAgent(originalUa)
                } else {
                    originalUa
                }
            }

            if (latestSettings.desktopMode) {
                setInitialScale(0)
            }

            if (isPrivate) {
                CookieManager.getInstance().setAcceptThirdPartyCookies(this, false)
            } else {
                CookieManager.getInstance().setAcceptThirdPartyCookies(this, !latestSettings.shieldEnabled)
            }

            syncBridgeInterface(tabId, this, latestSettings)

            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    callbacks.onProgressChanged(tabId, newProgress)
                    if (view != null && latestSettings.desktopMode && newProgress in 40..99) {
                        applyDesktopViewportOverride(view, true)
                    }
                }

                override fun onReceivedTitle(view: WebView?, title: String?) {
                    val safeTitle = title?.trim().orEmpty()
                    if (safeTitle.isNotEmpty() && !safeTitle.startsWith("about:")) {
                        callbacks.onTitleReceived(tabId, safeTitle)
                    }
                }

                override fun onShowFileChooser(
                    webView: WebView?,
                    filePathCallback: ValueCallback<Array<Uri>>?,
                    fileChooserParams: FileChooserParams?
                ): Boolean {
                    if (filePathCallback == null) return false
                    pendingFileChooserCallback?.onReceiveValue(null)
                    pendingFileChooserCallback = filePathCallback
                    val accepts = fileChooserParams?.acceptTypes
                        ?.flatMap { it.split(',') }
                        ?.map { it.trim() }
                        ?.filter { it.isNotEmpty() }
                        ?: emptyList()
                    val allowMultiple = fileChooserParams?.mode == FileChooserParams.MODE_OPEN_MULTIPLE
                    val captureEnabled = fileChooserParams?.isCaptureEnabled ?: false
                    mainHandler.post {
                        callbacks.onFileUploadRequested(
                            acceptTypes = accepts,
                            allowMultiple = allowMultiple,
                            captureEnabled = captureEnabled
                        )
                    }
                    return true
                }

                override fun onPermissionRequest(request: PermissionRequest?) {
                    if (request == null) return
                    val resources = request.resources ?: emptyArray()
                    val labels = mutableListOf<String>()
                    val androidPerms = mutableListOf<String>()
                    resources.forEach { res ->
                        when (res) {
                            PermissionRequest.RESOURCE_VIDEO_CAPTURE -> {
                                labels.add("Camera")
                                androidPerms.add(Manifest.permission.CAMERA)
                            }
                            PermissionRequest.RESOURCE_AUDIO_CAPTURE -> {
                                labels.add("Microphone")
                                androidPerms.add(Manifest.permission.RECORD_AUDIO)
                            }
                            PermissionRequest.RESOURCE_PROTECTED_MEDIA_ID -> {
                                labels.add("Protected Media")
                            }
                        }
                    }
                    if (labels.isEmpty()) {
                        request.deny()
                        return
                    }
                    pendingWebPermissionRequest?.deny()
                    pendingWebPermissionRequest = request
                    val host = request.origin?.host?.takeIf { it.isNotBlank() }
                        ?: currentPageHosts[tabId]
                        ?: "this site"
                    mainHandler.post {
                        callbacks.onWebPermissionRequested(
                            host = host,
                            labels = labels.distinct(),
                            androidPermissions = androidPerms.distinct()
                        )
                    }
                }

                override fun onPermissionRequestCanceled(request: PermissionRequest?) {
                    if (pendingWebPermissionRequest == request) {
                        pendingWebPermissionRequest = null
                        mainHandler.post { callbacks.onWebPermissionCanceled() }
                    }
                }

                override fun onGeolocationPermissionsShowPrompt(
                    origin: String?,
                    callback: GeolocationPermissions.Callback?
                ) {
                    if (origin == null || callback == null) return
                    pendingGeolocationCallback?.invoke(pendingGeolocationOrigin ?: origin, false, false)
                    pendingGeolocationOrigin = origin
                    pendingGeolocationCallback = callback
                    val host = runCatching { Uri.parse(origin).host }.getOrNull()
                        ?.takeIf { it.isNotBlank() }
                        ?: origin
                    mainHandler.post {
                        callbacks.onGeolocationRequested(host)
                    }
                }

                override fun onGeolocationPermissionsHidePrompt() {
                    pendingGeolocationCallback = null
                    pendingGeolocationOrigin = null
                    mainHandler.post { callbacks.onGeolocationCanceled() }
                }
            }

            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?
                ): Boolean {
                    val uri = request?.url ?: return false
                    val scheme = uri.scheme?.lowercase() ?: return false
                    if (scheme == "http" || scheme == "https") {
                        // Prevent redirecting back to m. subdomain while Desktop Mode is on
                        if (latestSettings.desktopMode && request.isForMainFrame) {
                            val raw = uri.toString()
                            val normalized = normalizeUrlForDesktop(raw)
                            if (normalized != raw && view != null) {
                                view.loadUrl(normalized, buildRequestHeaders(latestSettings))
                                return true
                            }
                        }
                        return false
                    }
                    if (scheme == "mailto" || scheme == "tel" || scheme == "sms" || scheme == "geo") {
                        runCatching {
                            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            appContext.startActivity(intent)
                        }
                    }
                    return true
                }

                override fun shouldInterceptRequest(
                    view: WebView?,
                    request: WebResourceRequest?
                ): WebResourceResponse? {
                    if (!latestSettings.shieldEnabled) return null
                    val requestUrl = request?.url?.toString() ?: return null
                    if (request.isForMainFrame) return null

                    val pageHost = currentPageHosts[tabId]
                    if (TrackerBlocker.shouldBlock(requestUrl, pageHost)) {
                        mainHandler.post { callbacks.onTrackerBlocked(tabId) }
                        return TrackerBlocker.emptyBlockedResponse()
                    }
                    return null
                }

                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                    val safeUrl = url.orEmpty()
                    if (safeUrl.isNotEmpty() && !safeUrl.startsWith("about:")) {
                        currentPageUrls[tabId] = safeUrl
                        currentPageHosts[tabId] = UrlUtils.extractHost(safeUrl)
                        callbacks.onPageStarted(tabId, safeUrl)
                        if (view != null) {
                            maybeInjectBypassBridge(tabId, view, safeUrl)
                            if (latestSettings.desktopMode) {
                                applyDesktopViewportOverride(view, true)
                            }
                        }
                    }
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    val safeUrl = url.orEmpty()
                    if (safeUrl.isEmpty() || safeUrl == "about:blank") return
                    currentPageUrls[tabId] = safeUrl
                    val safeTitle = view?.title?.trim().orEmpty()
                        .ifEmpty { UrlUtils.extractTitleFallback(safeUrl) }
                    callbacks.onPageFinished(
                        tabId = tabId,
                        url = safeUrl,
                        title = safeTitle,
                        canGoBack = view?.canGoBack() ?: false,
                        canGoForward = view?.canGoForward() ?: false
                    )
                    if (view != null) {
                        maybeInjectBypassBridge(tabId, view, safeUrl)
                        if (latestSettings.desktopMode) {
                            applyDesktopViewportOverride(view, true)
                        }
                    }
                }

                override fun onReceivedSslError(
                    view: WebView?,
                    handler: SslErrorHandler?,
                    error: SslError?
                ) {
                    if (handler == null) return
                    val host = error?.url?.let { UrlUtils.extractHost(it) } ?: "this site"
                    val reason = when (error?.primaryError) {
                        SslError.SSL_EXPIRED -> "The security certificate has expired."
                        SslError.SSL_IDMISMATCH -> "The certificate hostname does not match."
                        SslError.SSL_UNTRUSTED -> "The certificate authority is not trusted."
                        SslError.SSL_NOTYETVALID -> "The certificate is not valid yet."
                        else -> "The encrypted connection could not be verified."
                    }
                    pendingSslHandlers[tabId]?.cancel()
                    pendingSslHandlers[tabId] = handler
                    callbacks.onSslError(tabId, host, reason)
                }
            }

            setFindListener { activeMatchOrdinal, numberOfMatches, isDoneCounting ->
                if (isDoneCounting) {
                    callbacks.onFindResult(
                        if (numberOfMatches > 0) activeMatchOrdinal + 1 else 0,
                        numberOfMatches
                    )
                }
            }

            setDownloadListener(DownloadListener { url, userAgent, contentDisposition, mimeType, contentLength ->
                val guessedName = android.webkit.URLUtil.guessFileName(url, contentDisposition, mimeType)
                    .ifBlank { "download" }
                val safeMime = mimeType?.trim()?.ifBlank { null }
                val safeSize = contentLength.coerceAtLeast(0L)
                val (enqueued, dmId) = enqueueSystemDownload(url, guessedName, safeMime, userAgent)
                if (!enqueued) {
                    runCatching {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        appContext.startActivity(intent)
                    }
                }
                callbacks.onDownloadRequested(
                    url = url,
                    fileName = guessedName,
                    mimeType = safeMime,
                    sizeBytes = safeSize,
                    contentUri = null,
                    downloadManagerId = dmId,
                    status = if (enqueued) "DOWNLOADING" else "COMPLETED"
                )
            })
        }

        webViews[tabId] = webView
        return webView
    }

    @SuppressLint("JavascriptInterface")
    private fun syncBridgeInterface(tabId: String, webView: WebView, settings: BrowserSettings) {
        val enabled = settings.bypassAiBridgeEnabled && settings.javaScriptEnabled
        if (enabled && tabId !in attachedBridgeTabs) {
            webView.addJavascriptInterface(
                BypassBridgeNativeInterface(tabId),
                BypassAiBridgeScript.JS_BRIDGE_OBJECT
            )
            attachedBridgeTabs.add(tabId)
        } else if (!enabled && tabId in attachedBridgeTabs) {
            webView.removeJavascriptInterface(BypassAiBridgeScript.JS_BRIDGE_OBJECT)
            attachedBridgeTabs.remove(tabId)
        }

        // Register or refresh true document_start script across main frame and iframes
        runCatching {
            documentStartHandlers.remove(tabId)?.remove()
            if (enabled && WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) {
                val origins = BypassAiBridgeScript.allowedOrigins(settings.bypassAiBridgeAllSites)
                documentStartHandlers[tabId] = WebViewCompat.addDocumentStartJavaScript(
                    webView,
                    BypassAiBridgeScript.INJECT_JS,
                    origins
                )
            }
        }
    }

    private fun maybeInjectBypassBridge(tabId: String, webView: WebView, url: String) {
        if (!latestSettings.bypassAiBridgeEnabled || !latestSettings.javaScriptEnabled) return
        if (!BypassAiBridgeScript.shouldInjectForUrl(url, latestSettings.bypassAiBridgeAllSites)) return
        webView.evaluateJavascript(BypassAiBridgeScript.INJECT_JS, null)
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun applySettings(tabId: String, webView: WebView, settings: BrowserSettings) {
        val defaultUa = defaultUserAgents[tabId] ?: webView.settings.userAgentString
        webView.settings.apply {
            javaScriptEnabled = settings.javaScriptEnabled
            loadsImagesAutomatically = settings.loadImages
            blockNetworkImage = !settings.loadImages
            textZoom = settings.textZoom
            useWideViewPort = true
            loadWithOverviewMode = true
            setSupportZoom(true)
            userAgentString = if (settings.desktopMode) {
                buildDesktopUserAgent(defaultUa)
            } else {
                defaultUa
            }
        }
        if (!settings.desktopMode) {
            webView.setInitialScale(0)
        }
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, !settings.shieldEnabled)
        syncBridgeInterface(tabId, webView, settings)
    }

    fun loadUrl(tabId: String, url: String) {
        if (UrlUtils.isHomeUrl(url)) return
        val webView = webViews[tabId] ?: return
        val targetUrl = if (latestSettings.desktopMode) normalizeUrlForDesktop(url) else url
        currentPageUrls[tabId] = targetUrl
        currentPageHosts[tabId] = UrlUtils.extractHost(targetUrl)
        webView.loadUrl(targetUrl, buildRequestHeaders(latestSettings))
    }

    fun reload(tabId: String) {
        val webView = webViews[tabId] ?: return
        val url = webView.url ?: currentPageUrls[tabId]
        if (!url.isNullOrBlank() && latestSettings.desktopMode) {
            val normalized = normalizeUrlForDesktop(url)
            if (normalized != url) {
                webView.loadUrl(normalized, buildRequestHeaders(latestSettings, bustCache = true))
                return
            }
        }
        webView.reload()
    }

    fun stop(tabId: String) {
        webViews[tabId]?.stopLoading()
    }

    fun goBack(tabId: String): Boolean {
        val webView = webViews[tabId] ?: return false
        if (webView.canGoBack()) {
            webView.goBack()
            return true
        }
        return false
    }

    fun goForward(tabId: String): Boolean {
        val webView = webViews[tabId] ?: return false
        if (webView.canGoForward()) {
            webView.goForward()
            return true
        }
        return false
    }

    fun resolveSslError(tabId: String, proceed: Boolean) {
        val handler = pendingSslHandlers.remove(tabId) ?: return
        if (proceed) handler.proceed() else handler.cancel()
    }

    fun completeFileUpload(uris: Array<Uri>?) {
        val cb = pendingFileChooserCallback
        pendingFileChooserCallback = null
        runCatching { cb?.onReceiveValue(uris) }
    }

    fun resolveWebPermission(granted: Boolean) {
        val req = pendingWebPermissionRequest
        pendingWebPermissionRequest = null
        if (req == null) return
        runCatching {
            if (granted) {
                req.grant(req.resources)
            } else {
                req.deny()
            }
        }
    }

    fun resolveGeolocation(granted: Boolean) {
        val cb = pendingGeolocationCallback
        val origin = pendingGeolocationOrigin
        pendingGeolocationCallback = null
        pendingGeolocationOrigin = null
        if (cb != null && origin != null) {
            runCatching { cb.invoke(origin, granted, false) }
        }
    }

    fun findInPage(tabId: String, query: String) {
        val webView = webViews[tabId] ?: return
        if (query.isBlank()) {
            webView.clearMatches()
            callbacks.onFindResult(0, 0)
        } else {
            webView.findAllAsync(query)
        }
    }

    fun findNext(tabId: String, forward: Boolean) {
        webViews[tabId]?.findNext(forward)
    }

    fun clearFind(tabId: String) {
        webViews[tabId]?.clearMatches()
    }

    fun toggleReaderMode(tabId: String) {
        val webView = webViews[tabId] ?: return
        webView.evaluateJavascript(ReadabilityScript.TOGGLE_CLEAN_STYLE_JS) { result ->
            val isOn = result?.contains("on") == true
            callbacks.onReaderModeToggled(tabId, isOn)
        }
    }

    fun clearAllCachesAndCookies() {
        webViews.values.forEach { view ->
            view.clearCache(true)
            view.clearFormData()
            view.clearHistory()
        }
        CookieManager.getInstance().removeAllCookies(null)
        CookieManager.getInstance().flush()
    }

    fun destroyTab(tabId: String) {
        pendingSslHandlers.remove(tabId)?.cancel()
        documentStartHandlers.remove(tabId)?.remove()
        currentPageUrls.remove(tabId)
        currentPageHosts.remove(tabId)
        defaultUserAgents.remove(tabId)
        attachedBridgeTabs.remove(tabId)
        webViews.remove(tabId)?.let { webView ->
            (webView.parent as? ViewGroup)?.removeView(webView)
            webView.stopLoading()
            webView.destroy()
        }
    }

    fun destroyAll() {
        webViews.keys.toList().forEach { destroyTab(it) }
    }

    /**
     * Scoped native bridge exposed strictly when Bypass Bridge is enabled.
     * Validates host scope, APK magic header (PK\x03\x04), filename, and saves via
     * zero-permission MediaStore.Downloads (API 29+).
     */
    private inner class BypassBridgeNativeInterface(private val tabId: String) {

        @JavascriptInterface
        fun onStatusChanged(statusText: String?) {
            val clean = statusText?.trim()?.take(80).orEmpty()
            if (clean.isNotEmpty()) {
                mainHandler.post { callbacks.onBridgeStatusChanged(clean) }
            }
        }

        @JavascriptInterface
        fun saveApk(base64Data: String?, requestedName: String?): Boolean {
            if (!latestSettings.bypassAiBridgeEnabled) return false
            val pageUrl = currentPageUrls[tabId].orEmpty()
            if (!BypassAiBridgeScript.shouldInjectForUrl(pageUrl, latestSettings.bypassAiBridgeAllSites)) {
                return false
            }
            if (base64Data.isNullOrBlank()) return false
            if (base64Data.length > 110_000_000) return false

            return runCatching {
                val bytes = Base64.decode(base64Data, Base64.DEFAULT)
                if (bytes.size < 64) return false
                val isZip = bytes[0] == 0x50.toByte() &&
                    bytes[1] == 0x4B.toByte() &&
                    bytes[2] == 0x03.toByte() &&
                    bytes[3] == 0x04.toByte()
                if (!isZip) return false

                var cleanName = (requestedName ?: "app-release.apk")
                    .replace(Regex("[^a-zA-Z0-9._-]"), "_")
                    .take(64)
                if (!cleanName.lowercase().endsWith(".apk")) {
                    cleanName = "$cleanName.apk"
                }

                val savedResult = writeApkToDownloads(cleanName, bytes)
                if (savedResult.first) {
                    val sizeBytes = bytes.size.toLong()
                    val contentUri = savedResult.second
                    mainHandler.post {
                        callbacks.onBridgeApkSaved(
                            fileName = cleanName,
                            sourceUrl = pageUrl,
                            sizeBytes = sizeBytes,
                            contentUri = contentUri
                        )
                    }
                }
                savedResult.first
            }.getOrDefault(false)
        }
    }

    private fun enqueueSystemDownload(
        url: String,
        fileName: String,
        mimeType: String?,
        userAgent: String?
    ): Pair<Boolean, Long> {
        val scheme = runCatching { Uri.parse(url).scheme?.lowercase() }.getOrNull()
        if (scheme != "http" && scheme != "https") return false to -1L
        return runCatching {
            val dm = appContext.getSystemService(Context.DOWNLOAD_SERVICE) as? android.app.DownloadManager
                ?: return false to -1L
            val request = android.app.DownloadManager.Request(Uri.parse(url)).apply {
                setTitle(fileName)
                setDescription("Alter Browser download")
                if (!mimeType.isNullOrBlank()) setMimeType(mimeType)
                val cookies = CookieManager.getInstance().getCookie(url)
                if (!cookies.isNullOrBlank()) addRequestHeader("Cookie", cookies)
                if (!userAgent.isNullOrBlank()) addRequestHeader("User-Agent", userAgent)
                setNotificationVisibility(
                    android.app.DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED
                )
                setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
            }
            val dmId = dm.enqueue(request)
            true to dmId
        }.getOrDefault(false to -1L)
    }

    private fun writeApkToDownloads(fileName: String, bytes: ByteArray): Pair<Boolean, String?> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, "application/vnd.android.package-archive")
                put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val resolver = appContext.contentResolver
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                ?: return false to null
            resolver.openOutputStream(uri)?.use { out ->
                out.write(bytes)
            } ?: return false to null
            values.clear()
            values.put(MediaStore.Downloads.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            true to uri.toString()
        } else {
            val dir = appContext.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                ?: return false to null
            if (!dir.exists()) dir.mkdirs()
            val outFile = File(dir, fileName)
            FileOutputStream(outFile).use { it.write(bytes) }
            val uriStr = runCatching {
                androidx.core.content.FileProvider.getUriForFile(
                    appContext,
                    "${appContext.packageName}.fileprovider",
                    outFile
                ).toString()
            }.getOrNull()
            true to uriStr
        }
    }

    companion object {
        // Forces desktop viewport width & prevents JS frameworks from overriding it back to mobile width
        private val DESKTOP_VIEWPORT_JS = """
            (function() {
              try {
                var TARGET = 'width=1280, initial-scale=0.35, minimum-scale=0.2, maximum-scale=5.0, user-scalable=yes';
                function enforce() {
                  var head = document.head || document.getElementsByTagName('head')[0];
                  if (!head) return;
                  var metas = document.querySelectorAll('meta[name="viewport"]');
                  if (metas.length === 0) {
                    var m = document.createElement('meta');
                    m.name = 'viewport';
                    m.content = TARGET;
                    head.appendChild(m);
                  } else {
                    for (var i = 0; i < metas.length; i++) {
                      if (metas[i].content !== TARGET) {
                        if (!metas[i].dataset.alterOrigVp) metas[i].dataset.alterOrigVp = metas[i].content || '';
                        metas[i].content = TARGET;
                      }
                    }
                  }
                }
                enforce();
                if (!window.__alterDesktopVpObserver && document.head) {
                  window.__alterDesktopVpObserver = new MutationObserver(enforce);
                  window.__alterDesktopVpObserver.observe(document.head, { childList: true, subtree: true, attributes: true, attributeFilter: ['content'] });
                }
              } catch (_) {}
            })();
        """.trimIndent()

        private val RESET_MOBILE_VIEWPORT_JS = """
            (function() {
              try {
                if (window.__alterDesktopVpObserver) {
                  window.__alterDesktopVpObserver.disconnect();
                  window.__alterDesktopVpObserver = null;
                }
                var metas = document.querySelectorAll('meta[name="viewport"]');
                for (var i = 0; i < metas.length; i++) {
                  if (metas[i].dataset.alterOrigVp !== undefined) {
                    metas[i].content = metas[i].dataset.alterOrigVp || 'width=device-width, initial-scale=1.0';
                  }
                }
              } catch (_) {}
            })();
        """.trimIndent()
    }
}
