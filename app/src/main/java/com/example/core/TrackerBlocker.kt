package com.example.core

import android.net.Uri
import android.webkit.WebResourceResponse
import java.io.ByteArrayInputStream

/**
 * Lightweight network shield inspired by Servo's Resource Manager pipeline.
 * Filters known advertising, telemetry, and cross-site tracker domains before request dispatch.
 */
object TrackerBlocker {

    private val blockedDomains: Set<String> = hashSetOf(
        "doubleclick.net",
        "googlesyndication.com",
        "googleadservices.com",
        "google-analytics.com",
        "googletagmanager.com",
        "googletagservices.com",
        "adservice.google.com",
        "pagead2.googlesyndication.com",
        "connect.facebook.net",
        "graph.facebook.com",
        "pixel.facebook.com",
        "analytics.tiktok.com",
        "ads-api.twitter.com",
        "analytics.twitter.com",
        "static.ads-twitter.com",
        "bat.bing.com",
        "c.bing.com",
        "scorecardresearch.com",
        "quantserve.com",
        "outbrain.com",
        "taboola.com",
        "criteo.com",
        "criteo.net",
        "pubmatic.com",
        "rubiconproject.com",
        "openx.net",
        "adnxs.com",
        "advertising.com",
        "casalemedia.com",
        "hotjar.com",
        "mixpanel.com",
        "segment.io",
        "amplitude.com",
        "fullstory.com",
        "clarity.ms",
        "newrelic.com",
        "nr-data.net",
        "sentry.io",
        "bugsnag.com",
        "moatads.com",
        "amazon-adsystem.com",
        "popads.net",
        "propellerads.com",
        "exoclick.com",
        "zedo.com",
        "chartbeat.com",
        "omtrdc.net",
        "demdex.net",
        "bluekai.com",
        "mathtag.com",
        "krxd.net",
        "rlcdn.com",
        "adsrvr.org",
        "yieldmo.com",
        "sharethrough.com",
        "3lift.com",
        "indexww.com",
        "media.net",
        "bidswitch.net"
    )

    fun shouldBlock(requestUrl: String, pageHost: String?): Boolean {
        val uri = runCatching { Uri.parse(requestUrl) }.getOrNull() ?: return false
        val host = uri.host?.lowercase() ?: return false

        // Do not block the primary top-level host the user deliberately navigated to
        if (!pageHost.isNullOrBlank() && host.endsWith(pageHost.lowercase())) {
            return false
        }

        // Direct or subdomain suffix match
        var current = host
        while (current.isNotEmpty()) {
            if (current in blockedDomains) return true
            val dotIndex = current.indexOf('.')
            if (dotIndex < 0) break
            current = current.substring(dotIndex + 1)
        }
        return false
    }

    fun emptyBlockedResponse(): WebResourceResponse {
        return WebResourceResponse(
            "text/plain",
            "utf-8",
            204,
            "Blocked by Alter Shield",
            emptyMap(),
            ByteArrayInputStream(ByteArray(0))
        )
    }
}
