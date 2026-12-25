/*
 * Dager
 * Copyright (C) 2026 Jon Solberg
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package se.jonsolberg.dager

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.app.WallpaperManager
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.webkit.GeolocationPermissions
import android.webkit.JavascriptInterface
import android.webkit.PermissionRequest
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.widget.Toast
import org.json.JSONObject

/** The picture in full screen with its controls, and the way to set it as wallpaper. */
class MainActivity : Activity() {
    private lateinit var web: WebView
    private var files: ValueCallback<Array<Uri>>? = null
    private val waiting = HashMap<Int, (Boolean) -> Unit>()

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        web = WebView(this)
        Picture.prepare(web)
        web.settings.setGeolocationEnabled(true)
        web.addJavascriptInterface(Bridge(), "DagerApp")
        web.webViewClient = object : Picture.Client(this) {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                open(Intent(Intent.ACTION_VIEW, request.url))
                return true
            }
        }
        web.webChromeClient = object : WebChromeClient() {
            override fun onPermissionRequest(r: PermissionRequest) {
                if (PermissionRequest.RESOURCE_AUDIO_CAPTURE !in r.resources) { r.deny(); return }
                withPermission(1, Manifest.permission.RECORD_AUDIO) { ok ->
                    if (ok) r.grant(arrayOf(PermissionRequest.RESOURCE_AUDIO_CAPTURE)) else r.deny()
                }
            }
            override fun onGeolocationPermissionsShowPrompt(origin: String, done: GeolocationPermissions.Callback) =
                withPermission(2, Manifest.permission.ACCESS_COARSE_LOCATION) { ok -> done.invoke(origin, ok, false) }
            override fun onShowFileChooser(v: WebView, done: ValueCallback<Array<Uri>>, p: FileChooserParams): Boolean {
                files?.onReceiveValue(null)
                files = done
                return try {
                    @Suppress("DEPRECATION")
                    startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("audio/*"), 3)
                    true
                } catch (_: ActivityNotFoundException) { files = null; false }
            }
        }
        setContentView(web)
        web.loadUrl(Picture.ADDRESS)
    }

    private fun open(i: Intent): Boolean = try { startActivity(i); true }
        catch (_: ActivityNotFoundException) { false } catch (_: SecurityException) { false }

    private fun withPermission(code: Int, name: String, then: (Boolean) -> Unit) {
        if (checkSelfPermission(name) == PackageManager.PERMISSION_GRANTED) { then(true); return }
        waiting[code] = then
        requestPermissions(arrayOf(name), code)
    }

    override fun onRequestPermissionsResult(code: Int, names: Array<out String>, results: IntArray) {
        waiting.remove(code)?.invoke(results.firstOrNull() == PackageManager.PERMISSION_GRANTED)
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(code: Int, result: Int, data: Intent?) {
        if (code != 3) return
        val uri = if (result == RESULT_OK) data?.data else null
        files?.onReceiveValue(if (uri != null) arrayOf(uri) else null)
        files = null
    }

    override fun onWindowFocusChanged(focus: Boolean) {
        super.onWindowFocusChanged(focus)
        if (!focus) return
        if (Build.VERSION.SDK_INT >= 30) {
            window.setDecorFitsSystemWindows(false)
            window.insetsController?.let {
                it.systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                it.hide(WindowInsets.Type.systemBars())
            }
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_FULLSCREEN or
                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
        }
    }

    override fun onResume() { super.onResume(); web.onResume() }
    override fun onPause() { web.onPause(); super.onPause() }
    override fun onStop() { super.onStop(); if (StillPicture.on(this)) StillPicture.now(this) } // with any new settings
    override fun onDestroy() { web.destroy(); super.onDestroy() }

    private inner class Bridge {
        /** The page's settings, passed on to the wallpaper. */
        @JavascriptInterface fun changed(json: String) {
            val ok = try { JSONObject(json) } catch (_: Exception) { return }
            Picture.settings(this@MainActivity).edit().putString("cfg", ok.toString()).apply()
        }

        @JavascriptInterface fun setWallpaper() = runOnUiThread { chooseWallpaper() }
    }

    /** Android's own live wallpaper, or still pictures for phones that won't have one. */
    private fun chooseWallpaper() {
        val items = mutableListOf<Pair<Int, () -> Unit>>(
            R.string.moving to { setMoving() },
            R.string.still_home to { setStill(lock = false) },
            R.string.still_both to { setStill(lock = true) },
        )
        if (StillPicture.on(this)) items += R.string.still_stop to { StillPicture.stop(this) }
        AlertDialog.Builder(this)
            .setTitle(R.string.set_as)
            .setItems(items.map { getString(it.first) }.toTypedArray()) { _, n -> items[n].second() }
            .show()
    }

    private fun setStill(lock: Boolean) {
        StillPicture.start(this, lock)
        Toast.makeText(this, R.string.still_started, Toast.LENGTH_LONG).show()
    }

    /**
     * Only Android's own screens may set a live wallpaper, and phones differ in which of them they have.
     * Samsung's One UI 8.5, for one, seems to come with the usual one switched off.
     */
    private fun setMoving() {
        val me = ComponentName(this, DagerWallpaper::class.java)
        fun direct() = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT, me)
        val ways = listOf(
            direct().setPackage(PICKER),
            direct().setClassName(PICKER, "$PICKER.LiveWallpaperChange"),
            direct(),
            Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER),
        )
        if (ways.any { open(it) }) { StillPicture.stop(this); return }
        AlertDialog.Builder(this)
            .setTitle(R.string.no_picker)
            .setMessage(R.string.no_picker_text)
            .setPositiveButton(R.string.still_home) { _, _ -> setStill(lock = false) }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private companion object {
        const val PICKER = "com.android.wallpaper.livepicker"
    }
}
