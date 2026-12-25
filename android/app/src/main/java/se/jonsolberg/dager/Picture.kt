/*
 * Dager
 * Copyright (C) 2026 Jon Solberg
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package se.jonsolberg.dager

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import java.io.ByteArrayInputStream

/** The picture itself: index.html, bundled with the app and served from an https address, so sound and position may be used. */
object Picture {
    private const val HOST = "appassets.androidplatform.net" // reserved for apps' own files; never reached over the network
    const val ADDRESS = "https://$HOST/index.html"

    fun settings(c: Context) = c.getSharedPreferences("dager", Context.MODE_PRIVATE)

    @SuppressLint("SetJavaScriptEnabled")
    fun prepare(web: WebView) = with(web) {
        setBackgroundColor(Color.rgb(11, 18, 32))
        isVerticalScrollBarEnabled = false
        isHorizontalScrollBarEnabled = false
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.allowFileAccess = false
        settings.allowContentAccess = false
        settings.mediaPlaybackRequiresUserGesture = false
        settings.textZoom = 100
    }

    open class Client(private val context: Context) : WebViewClient() {
        override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? {
            val u = request.url
            if (u.host != HOST) return null
            if (u.path == "/index.html") return WebResourceResponse("text/html", "utf-8", context.assets.open("index.html"))
            return WebResourceResponse("text/plain", "utf-8", 404, "Not found", emptyMap(), ByteArrayInputStream(ByteArray(0)))
        }
    }
}
