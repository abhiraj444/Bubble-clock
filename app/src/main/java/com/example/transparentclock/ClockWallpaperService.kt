package com.example.transparentclock

import android.app.Presentation
import android.content.Context
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.service.wallpaper.WallpaperService
import android.view.SurfaceHolder
import android.view.ViewGroup
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient

class ClockWallpaperService : WallpaperService() {

    override fun onCreateEngine(): Engine {
        return ClockEngine()
    }

    private inner class ClockEngine : Engine() {
        private var virtualDisplay: VirtualDisplay? = null
        private var presentation: WebViewPresentation? = null
        private var webView: WebView? = null
        private val handler = Handler(Looper.getMainLooper())

        override fun onSurfaceCreated(holder: SurfaceHolder) {
            super.onSurfaceCreated(holder)
            createVirtualDisplayAndPresentation(holder)
        }

        override fun onSurfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
            super.onSurfaceChanged(holder, format, width, height)

            val density = resources.displayMetrics.densityDpi

            if (virtualDisplay == null) {
                createVirtualDisplayAndPresentation(holder)
            } else {
                virtualDisplay?.resize(width, height, density)
            }
        }

        private fun createVirtualDisplayAndPresentation(holder: SurfaceHolder) {
            val displayManager = getSystemService(Context.DISPLAY_SERVICE) as DisplayManager

            val width = holder.surfaceFrame.width()
            val height = holder.surfaceFrame.height()

            if (width <= 0 || height <= 0) return

            val density = resources.displayMetrics.densityDpi

            virtualDisplay = displayManager.createVirtualDisplay(
                "WallpaperVirtualDisplay",
                width,
                height,
                density,
                holder.surface,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_PRESENTATION
            )

            virtualDisplay?.display?.let { display ->
                // Use application context for WebView to avoid strict mode context exceptions,
                // though Presentation context is usually fine for UI.
                presentation = WebViewPresentation(this@ClockWallpaperService, display)
                presentation?.show()
                webView = presentation?.getWebView()

                applySavedColors()
            }
        }

        override fun onVisibilityChanged(visible: Boolean) {
            if (visible) {
                applySavedColors()
                handler.post { webView?.onResume() }
            } else {
                handler.post { webView?.onPause() }
            }
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder) {
            super.onSurfaceDestroyed(holder)
            presentation?.dismiss()
            presentation = null
            virtualDisplay?.release()
            virtualDisplay = null
            webView = null
        }

        private fun applySavedColors() {
            handler.post {
                val prefs = getSharedPreferences("ClockPrefs", Context.MODE_PRIVATE)
                val bgTop = prefs.getString("bgTop", "#2b4474")
                val bgBot = prefs.getString("bgBot", "#df917c")
                val outerTint = prefs.getString("outerTint", "#ffffff")
                val bondColor = prefs.getString("bondColor", "#4052e0")
                val minuteColor = prefs.getString("minuteColor", "#052345")
                val centerTop = prefs.getString("centerTop", "#253595")
                val centerBot = prefs.getString("centerBot", "#f5a682")

                val js = """
                    if(typeof uniforms !== 'undefined') {
                        uniforms.u_bg_top.value.set('$bgTop');
                        uniforms.u_bg_bot.value.set('$bgBot');
                        uniforms.u_outer_tint.value.set('$outerTint');
                        uniforms.u_bond_color.value.set('$bondColor');
                        uniforms.u_minute_color.value.set('$minuteColor');
                        uniforms.u_center_top.value.set('$centerTop');
                        uniforms.u_center_bot.value.set('$centerBot');
                    }
                """.trimIndent()

                webView?.evaluateJavascript(js, null)
            }
        }
    }

    private class WebViewPresentation(outerContext: Context, display: android.view.Display) :
        Presentation(outerContext, display) {

        private lateinit var webView: WebView

        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)

            webView = WebView(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )

                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.cacheMode = WebSettings.LOAD_NO_CACHE
                settings.mediaPlaybackRequiresUserGesture = false

                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView?, url: String?) {
                        view?.evaluateJavascript(
                            "document.getElementById('ui-header').style.display='none';" +
                            "document.getElementById('ui-panel').style.display='none';" +
                            "document.getElementById('style-panel').style.display='none';",
                            null
                        )
                    }
                }
                loadUrl("file:///android_asset/index.html")
            }

            setContentView(webView)
        }

        fun getWebView(): WebView = webView
    }
}
