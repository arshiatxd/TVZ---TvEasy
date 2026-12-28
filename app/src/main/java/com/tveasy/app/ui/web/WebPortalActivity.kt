package com.tveasy.app.ui.web

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.net.http.SslError
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.PermissionRequest
import android.webkit.SslErrorHandler
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.Toast
import com.tveasy.app.R
import com.tveasy.app.TvEasyApp
import com.tveasy.app.databinding.ActivityWebPortalBinding
import com.tveasy.app.ui.BaseActivity
import com.tveasy.app.ui.player.PlayerActivity
import com.tveasy.app.util.DeviceUtils
import java.io.ByteArrayInputStream

class WebPortalActivity : BaseActivity() {

    private lateinit var binding: ActivityWebPortalBinding
    private lateinit var app: TvEasyApp

    private var portalUrls: List<String> = emptyList()
    private var portalLabels: List<String> = emptyList()
    private var currentUrlIndex: Int = 0
    private var initialUrl: String = ""
    private var customReferer: String? = null
    private var portalTitle: String = ""
    private var blockedCount: Int = 0
    private var detectedStream: SniffedStream? = null

    private var cursorModeEnabled: Boolean = false
    private var customFullscreenView: View? = null
    private var customViewCallback: WebChromeClient.CustomViewCallback? = null

    private var lastDpadKeyTime: Long = 0L
    private var dpadRepeatSteps: Int = 0

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWebPortalBinding.inflate(layoutInflater)
        setContentView(binding.root)

        app = application as TvEasyApp
        initialUrl = intent.getStringExtra(EXTRA_URL).orEmpty().ifBlank { app.prefs.sweetfoxUrl }
        customReferer = intent.getStringExtra(EXTRA_REFERER)?.takeIf { it.isNotBlank() }
        portalTitle = intent.getStringExtra(EXTRA_TITLE).orEmpty().ifBlank { initialUrl }

        val altUrls = intent.getStringArrayListExtra(EXTRA_ALT_URLS).orEmpty()
        val altLabels = intent.getStringArrayListExtra(EXTRA_ALT_LABELS).orEmpty()
        portalUrls = listOf(initialUrl) + altUrls
        portalLabels = listOf(portalTitle) + altLabels

        binding.webTitle.text = portalTitle
        cursorModeEnabled = DeviceUtils.isTv(this)
        updateCursorVisibility()
        binding.btnNextServer.visibility = if (portalUrls.size > 1) View.VISIBLE else View.GONE

        bindToolbar()
        configureWebView()

        if (cursorModeEnabled) {
            Toast.makeText(this, R.string.web_tv_hint, Toast.LENGTH_LONG).show()
        }

        loadPortalUrl(initialUrl)
    }

    private fun loadPortalUrl(url: String) {
        val headers = HashMap<String, String>()
        customReferer?.let { headers["Referer"] = it }
        if (headers.isNotEmpty()) {
            binding.webView.loadUrl(url, headers)
        } else {
            binding.webView.loadUrl(url)
        }
    }

    private fun bindToolbar() {
        binding.btnWebBack.setOnClickListener {
            if (binding.webView.canGoBack()) binding.webView.goBack() else finish()
        }
        binding.btnWebReload.setOnClickListener {
            binding.webErrorBox.visibility = View.GONE
            binding.webView.reload()
        }
        binding.btnNextServer.setOnClickListener {
            if (portalUrls.size <= 1) return@setOnClickListener
            currentUrlIndex = (currentUrlIndex + 1) % portalUrls.size
            detectedStream = null
            binding.btnPlayDetectedStream.visibility = View.GONE
            val nextUrl = portalUrls[currentUrlIndex]
            val nextLabel = portalLabels.getOrNull(currentUrlIndex).orEmpty().ifBlank { "Server ${currentUrlIndex + 1}" }
            binding.webTitle.text = "$portalTitle • $nextLabel"
            loadPortalUrl(nextUrl)
        }
        binding.btnToggleCursor.setOnClickListener {
            cursorModeEnabled = !cursorModeEnabled
            updateCursorVisibility()
        }
        binding.btnOpenExternal.setOnClickListener { openExternalBrowser() }
        binding.btnWebClose.setOnClickListener { finish() }

        binding.btnPlayDetectedStream.setOnClickListener {
            val stream = detectedStream ?: return@setOnClickListener
            startActivity(
                Intent(this, PlayerActivity::class.java).apply {
                    putExtra(PlayerActivity.EXTRA_DIRECT_URL, stream.url)
                    putExtra(PlayerActivity.EXTRA_DIRECT_TITLE, portalTitle)
                    putExtra(PlayerActivity.EXTRA_REFERER, stream.referer ?: customReferer ?: initialUrl)
                    putExtra(PlayerActivity.EXTRA_USER_AGENT, stream.userAgent)
                    putExtra(PlayerActivity.EXTRA_COOKIE, stream.cookie)
                }
            )
        }

        binding.btnWebErrorRetry.setOnClickListener {
            binding.webErrorBox.visibility = View.GONE
            loadPortalUrl(binding.webView.url ?: portalUrls.getOrElse(currentUrlIndex) { initialUrl })
        }
        binding.btnWebErrorBrowser.setOnClickListener { openExternalBrowser() }
    }

    private fun updateCursorVisibility() {
        binding.virtualMouse.visibility = if (cursorModeEnabled && customFullscreenView == null) {
            View.VISIBLE
        } else {
            View.GONE
        }
        binding.btnToggleCursor.alpha = if (cursorModeEnabled) 1f else 0.45f
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun configureWebView() {
        val webView = binding.webView
        val settings = webView.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.allowContentAccess = true
        settings.allowFileAccess = true
        settings.mediaPlaybackRequiresUserGesture = false
        settings.setSupportMultipleWindows(false) // Block popup tabs/windows
        settings.javaScriptCanOpenWindowsAutomatically = false
        settings.loadWithOverviewMode = true
        settings.useWideViewPort = true
        settings.builtInZoomControls = true
        settings.displayZoomControls = false
        settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
        settings.cacheMode = WebSettings.LOAD_DEFAULT
        settings.userAgentString = app.prefs.customUserAgent

        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true)

        webView.webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(view: WebView?, request: WebResourceRequest?): WebResourceResponse? {
                val reqUrl = request?.url?.toString().orEmpty()
                if (reqUrl.isBlank()) return super.shouldInterceptRequest(view, request)

                if (AdBlockEngine.shouldBlock(reqUrl)) {
                    blockedCount++
                    runOnUiThread { updateStatusText() }
                    return WebResourceResponse(
                        "text/plain",
                        "utf-8",
                        403,
                        "Blocked",
                        emptyMap(),
                        ByteArrayInputStream(ByteArray(0))
                    )
                }

                if (StreamSniffer.isStreamUrl(reqUrl)) {
                    val referer = request?.requestHeaders?.get("Referer")
                        ?: request?.requestHeaders?.get("referer")
                        ?: customReferer
                        ?: initialUrl
                    val ua = request?.requestHeaders?.get("User-Agent") ?: settings.userAgentString
                    val cookie = try {
                        CookieManager.getInstance().getCookie(reqUrl)
                            ?: CookieManager.getInstance().getCookie(initialUrl)
                    } catch (_: Exception) {
                        null
                    }
                    val stream = SniffedStream(reqUrl, referer, ua, cookie)
                    if (detectedStream?.url != stream.url) {
                        detectedStream = stream
                        runOnUiThread {
                            binding.btnPlayDetectedStream.visibility = View.VISIBLE
                            binding.webStatus.text = getString(R.string.stream_detected)
                        }
                    }
                }
                return super.shouldInterceptRequest(view, request)
            }

            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val targetUrl = request?.url?.toString().orEmpty()
                val currentHost = AdBlockEngine.extractHost(view?.url ?: initialUrl)
                if (!AdBlockEngine.isAllowedNavigation(targetUrl, currentHost)) {
                    blockedCount++
                    updateStatusText()
                    return true
                }
                return false
            }

            @SuppressLint("WebViewClientOnReceivedSslError")
            override fun onReceivedSslError(view: WebView?, handler: SslErrorHandler?, error: SslError?) {
                val host = AdBlockEngine.extractHost(error?.url.orEmpty())
                // Android 8.0/8.1 (API 26-28) lacks Let's Encrypt YE2/YR2 root CAs used by sweetfox.st/ppv.st/streamer.st.
                if (Build.VERSION.SDK_INT <= 28 &&
                    error?.primaryError == SslError.SSL_UNTRUSTED &&
                    AdBlockEngine.isTrustedPortalHost(host)
                ) {
                    handler?.proceed()
                } else {
                    handler?.cancel()
                }
            }

            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                super.onPageStarted(view, url, favicon)
                binding.webErrorBox.visibility = View.GONE
                binding.webProgress.visibility = View.VISIBLE
                // Inject lightweight ES2022 polyfills for older Android 8.0 WebViews
                view?.evaluateJavascript(LEGACY_POLYFILL_JS, null)
                updateStatusText()
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                binding.webProgress.visibility = View.GONE
                view?.title?.takeIf { it.isNotBlank() && portalUrls.size <= 1 }?.let {
                    binding.webTitle.text = it
                }
                updateStatusText()
            }

            override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: WebResourceError?
            ) {
                super.onReceivedError(view, request, error)
                if (request?.isForMainFrame == true) {
                    binding.webProgress.visibility = View.GONE
                    binding.webErrorBox.visibility = View.VISIBLE
                }
            }
        }

        webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                binding.webProgress.progress = newProgress
                if (newProgress >= 100) binding.webProgress.visibility = View.GONE
            }

            override fun onPermissionRequest(request: PermissionRequest?) {
                if (request == null) return
                val allowed = request.resources.filter {
                    it == PermissionRequest.RESOURCE_PROTECTED_MEDIA_ID
                }.toTypedArray()
                if (allowed.isNotEmpty()) {
                    request.grant(allowed)
                } else {
                    request.deny()
                }
            }

            override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                if (view == null) return
                customFullscreenView = view
                customViewCallback = callback
                binding.fullscreenVideoContainer.addView(
                    view,
                    FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                )
                binding.fullscreenVideoContainer.visibility = View.VISIBLE
                binding.webTopBar.visibility = View.GONE
                binding.virtualMouse.visibility = View.GONE
            }

            override fun onHideCustomView() {
                exitHtmlFullscreen()
            }
        }
    }

    private fun updateStatusText() {
        binding.webStatus.text = if (detectedStream != null) {
            getString(R.string.stream_detected)
        } else {
            getString(R.string.blocked_ads_count, blockedCount)
        }
    }

    private fun exitHtmlFullscreen() {
        customFullscreenView?.let { binding.fullscreenVideoContainer.removeView(it) }
        customFullscreenView = null
        customViewCallback?.onCustomViewHidden()
        customViewCallback = null
        binding.fullscreenVideoContainer.visibility = View.GONE
        binding.webTopBar.visibility = View.VISIBLE
        updateCursorVisibility()
    }

    private fun openExternalBrowser() {
        val target = binding.webView.url ?: portalUrls.getOrElse(currentUrlIndex) { initialUrl }
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(target)))
        } catch (_: Exception) {
            Toast.makeText(this, R.string.web_no_browser, Toast.LENGTH_SHORT).show()
        }
    }

    private fun dispatchSyntheticClickAtCursor() {
        val x = binding.virtualMouse.cursorX
        val y = binding.virtualMouse.cursorY
        val downTime = SystemClock.uptimeMillis()
        val down = MotionEvent.obtain(downTime, downTime, MotionEvent.ACTION_DOWN, x, y, 0)
        val up = MotionEvent.obtain(downTime, downTime + 40L, MotionEvent.ACTION_UP, x, y, 0)
        binding.webView.dispatchTouchEvent(down)
        binding.webView.dispatchTouchEvent(up)
        down.recycle()
        up.recycle()
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN) {
            if (event.keyCode == KeyEvent.KEYCODE_MENU) {
                cursorModeEnabled = !cursorModeEnabled
                updateCursorVisibility()
                if (!cursorModeEnabled) {
                    binding.btnPlayDetectedStream.takeIf { it.visibility == View.VISIBLE }?.requestFocus()
                        ?: binding.btnWebBack.requestFocus()
                }
                return true
            }

            if (event.keyCode == KeyEvent.KEYCODE_BACK) {
                if (customFullscreenView != null) {
                    exitHtmlFullscreen()
                    return true
                }
                if (binding.webView.canGoBack()) {
                    binding.webView.goBack()
                    return true
                }
            }

            if (cursorModeEnabled && customFullscreenView == null) {
                val now = SystemClock.uptimeMillis()
                dpadRepeatSteps = if (now - lastDpadKeyTime < 180L) (dpadRepeatSteps + 1).coerceAtMost(8) else 0
                lastDpadKeyTime = now
                val step = 18f + dpadRepeatSteps * 6f

                when (event.keyCode) {
                    KeyEvent.KEYCODE_DPAD_LEFT -> {
                        binding.virtualMouse.moveBy(-step, 0f); return true
                    }
                    KeyEvent.KEYCODE_DPAD_RIGHT -> {
                        binding.virtualMouse.moveBy(step, 0f); return true
                    }
                    KeyEvent.KEYCODE_DPAD_UP -> {
                        val scroll = binding.virtualMouse.moveBy(0f, -step)
                        if (scroll != 0) binding.webView.scrollBy(0, scroll)
                        return true
                    }
                    KeyEvent.KEYCODE_DPAD_DOWN -> {
                        val scroll = binding.virtualMouse.moveBy(0f, step)
                        if (scroll != 0) binding.webView.scrollBy(0, scroll)
                        return true
                    }
                    KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER -> {
                        dispatchSyntheticClickAtCursor()
                        return true
                    }
                }
            }
        }
        return super.dispatchKeyEvent(event)
    }

    override fun onPause() {
        super.onPause()
        binding.webView.onPause()
    }

    override fun onResume() {
        super.onResume()
        binding.webView.onResume()
    }

    override fun onDestroy() {
        try {
            if (customFullscreenView != null) exitHtmlFullscreen()
            val wv = binding.webView
            wv.stopLoading()
            wv.loadUrl("about:blank")
            wv.clearHistory()
            wv.clearCache(true)
            wv.removeAllViews()
            (wv.parent as? ViewGroup)?.removeView(wv)
            wv.destroy()
        } catch (_: Exception) {
            // Safe teardown
        }
        super.onDestroy()
    }

    companion object {
        const val EXTRA_URL = "portal_url"
        const val EXTRA_TITLE = "portal_title"
        const val EXTRA_REFERER = "portal_referer"
        const val EXTRA_ALT_URLS = "portal_alt_urls"
        const val EXTRA_ALT_LABELS = "portal_alt_labels"

        private val LEGACY_POLYFILL_JS = """
            (function(){
              if(!Array.prototype.at){Array.prototype.at=function(n){n=Math.trunc(n)||0;if(n<0)n+=this.length;if(n<0||n>=this.length)return undefined;return this[n];};}
              if(!String.prototype.at){String.prototype.at=function(n){n=Math.trunc(n)||0;if(n<0)n+=this.length;if(n<0||n>=this.length)return undefined;return this.charAt(n);};}
              if(!Object.hasOwn){Object.hasOwn=function(o,k){return Object.prototype.hasOwnProperty.call(o,k);};}
              if(!String.prototype.replaceAll){String.prototype.replaceAll=function(s,r){return this.split(s).join(r);};}
            })();
        """.trimIndent()
    }
}
