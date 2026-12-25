/*
 * Dager
 * Copyright (C) 2026 Jon Solberg
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package se.jonsolberg.dager

import android.app.Presentation
import android.app.WallpaperManager
import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.graphics.Point
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.Image
import android.media.ImageReader
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.Display
import android.view.WindowManager
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebView
import kotlin.concurrent.thread
import kotlin.math.abs

/**
 * Still pictures: every half hour the scene is drawn out of sight, with the light and weather of the
 * moment, and set as an ordinary wallpaper. For phones whose maker has taken away live wallpapers.
 */
class StillPicture : JobService() {
    private var maker: Maker? = null

    override fun onStartJob(p: JobParameters): Boolean {
        if (!on(this) || maker != null) return false
        maker = Maker(this) { maker = null; jobFinished(p, false) }.also { it.start() }
        return true
    }

    override fun onStopJob(p: JobParameters): Boolean { maker?.takeDown(); maker = null; return false }

    /** Draws one picture and sets it. */
    private class Maker(private val c: Context, private val done: () -> Unit) {
        private val ui = Handler(Looper.getMainLooper())
        private var reader: ImageReader? = null
        private var display: VirtualDisplay? = null
        private var window: Presentation? = null
        private var web: WebView? = null
        private var ready = false
        private var over = false

        fun start() {
            val dm = c.getSystemService(DisplayManager::class.java)
            val size = Point()
            @Suppress("DEPRECATION") dm.getDisplay(Display.DEFAULT_DISPLAY).getRealSize(size)
            val w = minOf(size.x, size.y); val h = maxOf(size.x, size.y)
            val r = ImageReader.newInstance(w, h, PixelFormat.RGBA_8888, 3)
            reader = r
            r.setOnImageAvailableListener({
                val image = it.acquireLatestImage() ?: return@setOnImageAvailableListener
                val picture = if (ready && !over) bitmap(image, w, h) else null
                image.close()
                if (picture != null) { over = true; takeDown(); thread { set(picture); ui.post(done) } }
            }, ui)
            val vd = dm.createVirtualDisplay("Dager still", w, h, c.resources.displayMetrics.densityDpi, r.surface,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_OWN_CONTENT_ONLY)
            display = vd
            val view = object : Presentation(c, vd.display, android.R.style.Theme_Black_NoTitleBar_Fullscreen) {
                override fun onCreate(state: Bundle?) {
                    super.onCreate(state)
                    val v = WebView(context)
                    Picture.prepare(v)
                    v.webViewClient = object : Picture.Client(c) {
                        override fun onPageFinished(v: WebView, url: String) {
                            Picture.settings(c).getString("cfg", null)?.let { v.evaluateJavascript("dager.set($it)", null) }
                            ask()
                        }
                        override fun onRenderProcessGone(v: WebView, d: RenderProcessGoneDetail): Boolean { ui.post { giveUp("the page stopped") }; return true }
                    }
                    web = v
                    setContentView(v)
                    v.loadUrl(Picture.ADDRESS + "?wallpaper&still&fps=10")
                }
            }
            view.window?.addFlags(WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED or WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE)
            window = view
            try { view.show() } catch (e: WindowManager.InvalidDisplayException) { giveUp(e.toString()); return }
            ui.postDelayed({ giveUp("too slow") }, 60_000)
        }

        private fun ask() {
            if (over) return
            web?.evaluateJavascript("dager.ready()") { if (it == "true") ready = true else ui.postDelayed(::ask, 400) }
        }

        private fun bitmap(i: Image, w: Int, h: Int): Bitmap {
            val p = i.planes[0]
            val wide = Bitmap.createBitmap(p.rowStride / p.pixelStride, h, Bitmap.Config.ARGB_8888)
            wide.copyPixelsFromBuffer(p.buffer)
            return if (wide.width == w) wide else Bitmap.createBitmap(wide, 0, 0, w, h)
        }

        private fun set(picture: Bitmap) {
            val s = Picture.settings(c)
            // Setting a wallpaper can make other apps redraw, so a picture that looks the same is left out.
            val small = Bitmap.createScaledBitmap(picture, 18, 36, true)
            val px = IntArray(18 * 36).also { small.getPixels(it, 0, 18, 0, 0, 18, 36) }
            val old = s.getString("look", null)?.split(",")?.mapNotNull { it.toIntOrNull() }
            if (old != null && old.size == px.size && !s.getBoolean("fresh", true)) {
                val d = px.indices.sumOf { n -> (0..16 step 8).sumOf { k -> abs((px[n] shr k and 255) - (old[n] shr k and 255)) } } / (px.size * 3.0)
                if (d < 1.5) { Log.i(TAG, "still picture unchanged (%.2f)".format(d)); return }
            }
            try {
                val which = WallpaperManager.FLAG_SYSTEM or (if (s.getBoolean("lock", false)) WallpaperManager.FLAG_LOCK else 0)
                WallpaperManager.getInstance(c).setBitmap(picture, null, true, which)
                s.edit().putString("look", px.joinToString(",")).putBoolean("fresh", false).apply()
                Log.i(TAG, "still picture set, ${picture.width} x ${picture.height}")
            } catch (e: Exception) { Log.w(TAG, "still picture not set", e) }
        }

        private fun giveUp(why: String) {
            if (over) return
            over = true
            Log.w(TAG, "still picture: $why")
            takeDown(); done()
        }

        fun takeDown() {
            over = true
            window?.dismiss(); window = null
            web?.destroy(); web = null
            display?.release(); display = null
            reader?.close(); reader = null
        }
    }

    companion object {
        private const val TAG = "Dager"
        private const val REGULAR = 1
        private const val ONCE = 2

        fun on(c: Context) = Picture.settings(c).getBoolean("still", false)

        fun start(c: Context, lock: Boolean) {
            Picture.settings(c).edit().putBoolean("still", true).putBoolean("lock", lock).putBoolean("fresh", true).apply()
            c.getSystemService(JobScheduler::class.java).schedule(
                JobInfo.Builder(REGULAR, ComponentName(c, StillPicture::class.java)).setPeriodic(30 * 60_000L).setPersisted(true).build())
            now(c)
        }

        fun now(c: Context) {
            c.getSystemService(JobScheduler::class.java).schedule(
                JobInfo.Builder(ONCE, ComponentName(c, StillPicture::class.java)).setMinimumLatency(0).setOverrideDeadline(0).build())
        }

        fun stop(c: Context) {
            Picture.settings(c).edit().putBoolean("still", false).apply()
            c.getSystemService(JobScheduler::class.java).cancelAll()
        }
    }
}
