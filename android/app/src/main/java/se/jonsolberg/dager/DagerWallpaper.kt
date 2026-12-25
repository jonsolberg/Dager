/*
 * Dager
 * Copyright (C) 2026 Jon Solberg
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package se.jonsolberg.dager

import android.app.Presentation
import android.content.SharedPreferences
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.os.Bundle
import android.service.wallpaper.WallpaperService
import android.view.SurfaceHolder
import android.view.WindowManager
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebView

/**
 * The live wallpaper. A WebView can't draw on a wallpaper directly, so it is shown on a private
 * virtual display whose screen is the wallpaper's surface. It stands still whenever it isn't seen.
 */
class DagerWallpaper : WallpaperService() {
    override fun onCreateEngine(): Engine = DagerEngine()

    private inner class DagerEngine : Engine(), SharedPreferences.OnSharedPreferenceChangeListener {
        private var display: VirtualDisplay? = null
        private var window: Presentation? = null
        private var web: WebView? = null
        private var loaded = false
        private var seen = false
        private var width = 0
        private var height = 0

        override fun onCreate(holder: SurfaceHolder) {
            super.onCreate(holder)
            Picture.settings(this@DagerWallpaper).registerOnSharedPreferenceChangeListener(this)
        }

        override fun onSurfaceChanged(holder: SurfaceHolder, format: Int, w: Int, h: Int) {
            super.onSurfaceChanged(holder, format, w, h)
            if (display != null && w == width && h == height) { display?.surface = holder.surface; return }
            width = w; height = h
            show(holder)
        }

        private fun show(holder: SurfaceHolder) {
            takeDown()
            if (width <= 0 || height <= 0 || !holder.surface.isValid) return
            val vd = getSystemService(DisplayManager::class.java).createVirtualDisplay(
                "Dager", width, height, resources.displayMetrics.densityDpi, holder.surface,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_OWN_CONTENT_ONLY) ?: return
            display = vd
            val view = object : Presentation(this@DagerWallpaper, vd.display, android.R.style.Theme_Black_NoTitleBar_Fullscreen) {
                override fun onCreate(state: Bundle?) {
                    super.onCreate(state)
                    val w = WebView(context)
                    Picture.prepare(w)
                    w.webViewClient = object : Picture.Client(this@DagerWallpaper) {
                        override fun onPageFinished(v: WebView, url: String) { loaded = true; settings(); move() }
                        override fun onRenderProcessGone(v: WebView, d: RenderProcessGoneDetail): Boolean {
                            v.post { if (web === v) show(surfaceHolder) }
                            return true
                        }
                    }
                    web = w
                    setContentView(w)
                    w.loadUrl(Picture.ADDRESS + "?wallpaper&fps=24")
                }
            }
            view.window?.addFlags(WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED or WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE)
            window = view
            try { view.show() } catch (_: WindowManager.InvalidDisplayException) { takeDown() }
        }

        private fun takeDown() {
            loaded = false
            window?.dismiss(); window = null
            web?.destroy(); web = null
            display?.release(); display = null
        }

        private fun settings() {
            val json = Picture.settings(this@DagerWallpaper).getString("cfg", null) ?: return
            if (loaded) web?.evaluateJavascript("dager.set($json)", null)
        }

        /** Draws only while someone can see it. */
        private fun move() {
            val w = web ?: return
            if (!loaded) return
            if (seen) { w.onResume(); w.evaluateJavascript("dager.pause(false)", null) }
            else w.evaluateJavascript("dager.pause(true)") { if (!seen && web === w) w.onPause() }
        }

        override fun onVisibilityChanged(visible: Boolean) { seen = visible; move() }
        override fun onSharedPreferenceChanged(p: SharedPreferences, key: String?) = settings()

        override fun onSurfaceDestroyed(holder: SurfaceHolder) { takeDown(); super.onSurfaceDestroyed(holder) }

        override fun onDestroy() {
            Picture.settings(this@DagerWallpaper).unregisterOnSharedPreferenceChangeListener(this)
            takeDown()
            super.onDestroy()
        }
    }
}
