package com.example.core

import android.net.Uri
import android.util.Patterns
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

/**
 * URL validation, normalization, and search query resolution utilities.
 */
object UrlUtils {

    private val allowedSchemes = setOf("http", "https", "alter")

    fun resolveInputToUrl(rawInput: String, engine: SearchEngine): String {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) return BrowserConstants.NEW_TAB_URL
        if (trimmed.equals(BrowserConstants.NEW_TAB_URL, ignoreCase = true)) {
            return BrowserConstants.NEW_TAB_URL
        }

        // Check explicit allowed schemes first
        val lower = trimmed.lowercase()
        if (lower.startsWith("http://") || lower.startsWith("https://")) {
            return trimmed
        }

        // Block potentially dangerous inline schemes typed manually
        if (lower.startsWith("javascript:") || lower.startsWith("file:") || lower.startsWith("data:")) {
            return encodeSearch(trimmed, engine)
        }

        // Detect direct domain or localhost/IP without spaces
        val hasSpace = trimmed.contains(' ')
        if (!hasSpace) {
            if (lower == "localhost" || lower.startsWith("localhost:") || lower.startsWith("localhost/")) {
                return "http://$trimmed"
            }
            if (trimmed.contains('.') && Patterns.WEB_URL.matcher("https://$trimmed").matches()) {
                return "https://$trimmed"
            }
        }

        return encodeSearch(trimmed, engine)
    }

    private fun encodeSearch(query: String, engine: SearchEngine): String {
        val encoded = URLEncoder.encode(query, StandardCharsets.UTF_8.name())
        return engine.queryUrlTemplate.format(encoded)
    }

    fun isHomeUrl(url: String): Boolean {
        return url.isBlank() || url.equals(BrowserConstants.NEW_TAB_URL, ignoreCase = true)
    }

    fun isSecureUrl(url: String): Boolean {
        return url.startsWith("https://", ignoreCase = true)
    }

    fun isAllowedWebScheme(url: String): Boolean {
        val scheme = runCatching { Uri.parse(url).scheme?.lowercase() }.getOrNull() ?: return false
        return scheme in allowedSchemes
    }

    fun extractHost(url: String): String {
        if (isHomeUrl(url)) return "alter://home"
        return runCatching {
            val uri = Uri.parse(url)
            val host = uri.host ?: url
            host.removePrefix("www.")
        }.getOrDefault(url)
    }

    fun extractTitleFallback(url: String): String {
        if (isHomeUrl(url)) return "New Tab"
        val host = extractHost(url)
        return host.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
    }

    fun extractInitials(label: String): String {
        val words = label.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        return when {
            words.isEmpty() -> "A"
            words.size == 1 -> words[0].take(2).uppercase()
            else -> "${words[0].first()}${words[1].first()}".uppercase()
        }
    }
}
