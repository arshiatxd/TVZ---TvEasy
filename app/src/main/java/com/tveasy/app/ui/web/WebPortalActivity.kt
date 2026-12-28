package com.tveasy.app.ui.web

import android.annotation.SuppressLint
import android.app.PictureInPictureParams
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.os.Message
import android.os.SystemClock
import android.util.Rational
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.ConsoleMessage
import android.webkit.JavascriptInterface
import android.webkit.RenderProcessGoneDetail
import androidx.appcompat.app.AlertDialog
import android.webkit.CookieManager
import android.webkit.PermissionRequest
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
import com.tveasy.app.data.PrefsManager
import com.tveasy.app.databinding.ActivityWebPortalBinding
import com.tveasy.app.ui.BaseActivity
import com.tveasy.app.ui.player.ExternalPlayerLauncher
import com.tveasy.app.ui.player.PlayerActivity
import com.tveasy.app.util.DeviceUtils
import okhttp3.Request
import okhttp3.Response
import java.io.ByteArrayInputStream
import java.io.FilterInputStream
import java.io.InputStream
import java.util.Locale

class WebPortalActivity : BaseActivity() {

    private lateinit var binding: ActivityWebPortalBinding
    private lateinit var app: TvEasyApp

    private var portalUrls: List<String> = emptyList()
    private var portalLabels: List<String> = emptyList()
    private var currentUrlIndex: Int = 0
    private var initialUrl: String = ""
    private var customReferer: String? = null
    private var wrapInIframe: Boolean = false
    private var portalTitle: String = ""
    private var blockedCount: Int = 0
    private var detectedStream: SniffedStream? = null

    private var cursorModeEnabled: Boolean = false
    private var pipSupported: Boolean = false
    private var customFullscreenView: View? = null
    private var customViewCallback: WebChromeClient.CustomViewCallback? = null

    private val tv get() = DeviceUtils.isTv(this)
    private var rendererGone = false
    private var help: AlertDialog? = null
    private var pageGeneration = 0
    private var autoHandedOffGeneration = -1
    private var pageFailed = false
    private var activeUserAgent: String = ""
    private val streamBridge = TvEasyStreamBridge()
    private val engineVersion by lazy { WebView.getCurrentWebViewPackage()?.versionName ?: "—" }

    private inner class TvEasyStreamBridge {
        @JavascriptInterface
        fun onStreamUrl(url: String?, pageReferer: String?) {
            val candidate = url?.trim().orEmpty()
            if (candidate.isBlank() || candidate.startsWith("blob:", ignoreCase = true)) return
            if (!StreamSniffer.isStreamUrl(candidate)) return
            val ref = pageReferer?.trim()?.takeIf { it.startsWith("http", ignoreCase = true) }
            onStreamDetected(candidate, null, activeUserAgent.ifBlank { app.prefs.customUserAgent }, ref)
        }
    }
    private val checkBlank = Runnable {
        if (!tv || rendererGone || pageFailed || isFinishing || isDestroyed) return@Runnable
        val generation = pageGeneration
        binding.webView.evaluateJavascript(PortalDisplayPolicy.HAS_CONTENT) { content ->
            if (generation == pageGeneration && !rendererGone && !isFinishing && !isDestroyed &&
                PortalDisplayPolicy.needsHelp(content, customFullscreenView != null || detectedStream != null)) {
                showWebHelp()
            }
        }
    }

    private fun showWebHelp() {
        if (isFinishing || isDestroyed || help?.isShowing == true || isInPictureInPictureMode) return
        help = AlertDialog.Builder(this).setTitle(R.string.web_help)
            .setMessage(getString(R.string.web_tv_issue, engineVersion))
            .setPositiveButton(R.string.web_tv_browser) { _, _ -> openExternalBrowser() }
            .setNegativeButton(R.string.web_tv_wait, null)
            .setNeutralButton(R.string.web_tv_retry) { _, _ -> retryPage() }
            .show()
    }

    private fun retryPage() {
        if (rendererGone) {
            recreate()
        } else {
            loadPortalUrl(portalUrls[currentUrlIndex])
        }
    }

    private fun reportLoadFailure(request: WebResourceRequest?, detail: String) {
        val active = if (wrapInIframe) portalUrls[currentUrlIndex] else null
        if (!PortalDisplayPolicy.pageFailed(request?.isForMainFrame == true, request?.url?.toString(), active)) return
        pageFailed = true
        binding.root.removeCallbacks(checkBlank)
        binding.webProgress.visibility = View.GONE
        binding.webErrorText.text = getString(R.string.web_tv_issue, engineVersion) + "\n" + detail
        binding.webErrorBox.visibility = View.VISIBLE
        if (tv) {
            cursorModeEnabled = false
            updateCursorVisibility()
            binding.btnWebErrorRetry.requestFocus()
        }
    }

    private var lastDpadKeyTime: Long = 0L
    private var dpadRepeatSteps: Int = 0

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWebPortalBinding.inflate(layoutInflater)
        setContentView(binding.root)

        app = application as TvEasyApp
        app.releaseUiMemoryForPlayback()
        initialUrl = intent.getStringExtra(EXTRA_URL).orEmpty().ifBlank { app.prefs.sweetfoxUrl }
        customReferer = intent.getStringExtra(EXTRA_REFERER)?.takeIf { it.isNotBlank() }
        wrapInIframe = intent.getBooleanExtra(EXTRA_WRAP_IN_IFRAME, false)
        portalTitle = intent.getStringExtra(EXTRA_TITLE).orEmpty().ifBlank { initialUrl }

        val altUrls = intent.getStringArrayListExtra(EXTRA_ALT_URLS).orEmpty()
        val altLabels = intent.getStringArrayListExtra(EXTRA_ALT_LABELS).orEmpty()
        portalUrls = listOf(initialUrl) + altUrls
        portalLabels = listOf(portalLabelsFallback(portalUrls.firstOrNull().orEmpty(), 0)) +
            altLabels.mapIndexed { idx, lbl -> lbl.ifBlank { "Server ${idx + 2}" } }

        pipSupported = !DeviceUtils.isTv(this) &&
            packageManager.hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE)

        binding.webTitle.text = if (portalUrls.size > 1) "$portalTitle • ${portalLabels.first()}" else portalTitle
        cursorModeEnabled = DeviceUtils.isTv(this)
        updateCursorVisibility()
        binding.btnNextServer.visibility = if (portalUrls.size > 1) View.VISIBLE else View.GONE
        binding.btnWebPip.visibility = if (pipSupported) View.VISIBLE else View.GONE

        bindToolbar()
        configureWebView()

        if (cursorModeEnabled) {
            Toast.makeText(this, R.string.web_tv_hint, Toast.LENGTH_LONG).show()
        }

        loadPortalUrl(initialUrl)
    }

    private fun portalLabelsFallback(url: String, index: Int): String {
        val host = AdBlockEngine.extractHost(url)
        return when {
            host.contains("vidqueen") -> "VidQueen"
            host.contains("streamer.st") -> "Server 1 (JW)"
            else -> "Server ${index + 1}"
        }
    }

    private fun loadPortalUrl(url: String) {
        if (rendererGone) return
        pageGeneration++
        pageFailed = false
        binding.root.removeCallbacks(checkBlank)
        binding.webErrorBox.visibility = View.GONE
        detectedStream = null
        binding.btnPlayDetectedStream.visibility = View.GONE
        binding.btnExternalStream.visibility = View.GONE
        binding.nativeHandoffBanner.visibility = View.GONE
        if (!AdBlockEngine.isAllowedNavigation(url, null)) {
            binding.webErrorBox.visibility = View.VISIBLE
            cursorModeEnabled = false
            updateCursorVisibility()
            binding.btnWebErrorRetry.requestFocus()
            return
        }
        if (tv) {
            cursorModeEnabled = true
            updateCursorVisibility()
            binding.root.postDelayed(checkBlank, 14_000L)
        }
        if (tv) {
            // Use a normal top-level navigation: no synthetic document, forced referrer or iframe.
            binding.webView.loadUrl(url)
        } else if (wrapInIframe) {
            val baseRef = customReferer ?: "https://sweetfox.st/"
            val escaped = escapeHtmlAttr(url)
            val html = """
                <!doctype html>
                <html>
                <head>
                  <meta charset="utf-8">
                  <meta name="viewport" content="width=device-width,initial-scale=1,maximum-scale=1">
                  <style>
                    html,body{margin:0;padding:0;width:100%;height:100%;background:#000;overflow:hidden;}
                    iframe{position:fixed;inset:0;width:100%;height:100%;border:0;background:#000;}
                  </style>
                </head>
                <body>
                  <iframe src="$escaped" allow="autoplay; fullscreen; encrypted-media; picture-in-picture" allowfullscreen referrerpolicy="origin"></iframe>
                </body>
                </html>
            """.trimIndent()
            binding.webView.loadDataWithBaseURL(baseRef, html, "text/html", "utf-8", null)
        } else {
            val headers = HashMap<String, String>()
            customReferer?.let { headers["Referer"] = it }
            if (headers.isNotEmpty()) {
                binding.webView.loadUrl(url, headers)
            } else {
                binding.webView.loadUrl(url)
            }
        }
    }

    private fun escapeHtmlAttr(raw: String): String {
        return raw
            .replace("&", "&amp;")
            .replace("\"", "&quot;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
    }

    private fun bindToolbar() {
        if (tv) {
            binding.btnWebHelp.visibility = View.VISIBLE
            binding.btnWebHelp.setOnClickListener { showWebHelp() }
        }
        binding.btnWebBack.setOnClickListener {
            if (!rendererGone && !wrapInIframe && binding.webView.canGoBack()) binding.webView.goBack() else finish()
        }
        binding.btnWebReload.setOnClickListener {
            binding.webErrorBox.visibility = View.GONE
            retryPage()
        }
        binding.btnNextServer.setOnClickListener {
            if (portalUrls.size <= 1) return@setOnClickListener
            currentUrlIndex = (currentUrlIndex + 1) % portalUrls.size
            detectedStream = null
            binding.btnPlayDetectedStream.visibility = View.GONE
            binding.btnExternalStream.visibility = View.GONE
            binding.nativeHandoffBanner.visibility = View.GONE
            val nextUrl = portalUrls[currentUrlIndex]
            val nextLabel = portalLabels.getOrNull(currentUrlIndex).orEmpty().ifBlank { "Server ${currentUrlIndex + 1}" }
            binding.webTitle.text = "$portalTitle • $nextLabel"
            binding.webErrorBox.visibility = View.GONE
            loadPortalUrl(nextUrl)
        }
        binding.btnToggleCursor.setOnClickListener {
            cursorModeEnabled = !cursorModeEnabled
            updateCursorVisibility()
        }
        binding.btnWebPip.setOnClickListener { enterWebPip() }
        binding.btnOpenExternal.setOnClickListener { openExternalBrowser() }
        binding.btnWebClose.setOnClickListener { finish() }

        binding.btnPlayDetectedStream.setOnClickListener { launchDetectedStreamInNativePlayer() }
        binding.btnBannerPlayNative.setOnClickListener { launchDetectedStreamInNativePlayer() }
        binding.btnBannerExternal.setOnClickListener { openDetectedStreamExternally() }
        binding.btnBannerDismiss.setOnClickListener {
            binding.nativeHandoffBanner.visibility = View.GONE
            if (tv) {
                cursorModeEnabled = true
                updateCursorVisibility()
            }
        }

        binding.btnExternalStream.setOnClickListener { openDetectedStreamExternally() }

        binding.btnWebErrorRetry.setOnClickListener {
            binding.webErrorBox.visibility = View.GONE
            retryPage()
        }
        binding.btnWebErrorBrowser.setOnClickListener { openExternalBrowser() }
    }

    private fun enterWebPip() {
        if (!pipSupported) return
        try {
            val params = PictureInPictureParams.Builder()
                .setAspectRatio(Rational(16, 9))
                .build()
            enterPictureInPictureMode(params)
        } catch (_: Exception) {
            // Device declined PiP
        }
    }

    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: Configuration
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        if (isInPictureInPictureMode) {
            binding.webTopBar.visibility = View.GONE
            binding.webProgress.visibility = View.GONE
            binding.virtualMouse.visibility = View.GONE
        } else {
            if (customFullscreenView == null) {
                binding.webTopBar.visibility = View.VISIBLE
            }
            updateCursorVisibility()
        }
    }

    private fun updateCursorVisibility() {
        binding.virtualMouse.visibility = if (cursorModeEnabled && customFullscreenView == null && !isInPictureInPictureMode) {
            View.VISIBLE
        } else {
            View.GONE
        }
        binding.btnToggleCursor.alpha = if (cursorModeEnabled) 1f else 0.45f
    }

    private fun launchDetectedStreamInNativePlayer() {
        val stream = detectedStream ?: return
        if (!rendererGone) {
            try {
                binding.webView.evaluateJavascript(PAUSE_ALL_VIDEOS_JS, null)
                binding.webView.onPause()
            } catch (_: Exception) {
                // Safe pause before handoff
            }
        }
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

    private fun openDetectedStreamExternally() {
        val stream = detectedStream ?: return
        ExternalPlayerLauncher.open(
            context = this,
            url = stream.url,
            title = portalTitle,
            userAgent = stream.userAgent ?: app.prefs.customUserAgent,
            referer = stream.referer ?: customReferer ?: initialUrl,
            cookie = stream.cookie
        )
    }

    private fun onStreamDetected(
        reqUrl: String,
        request: WebResourceRequest?,
        uaFallback: String,
        explicitReferer: String? = null
    ) {
        val referer = explicitReferer
            ?: request?.requestHeaders?.get("Referer")
            ?: request?.requestHeaders?.get("referer")
            ?: customReferer
            ?: initialUrl
        val ua = request?.requestHeaders?.get("User-Agent") ?: uaFallback
        val cookie = try {
            CookieManager.getInstance().getCookie(reqUrl)
                ?: CookieManager.getInstance().getCookie(initialUrl)
        } catch (_: Exception) {
            null
        }
        val stream = SniffedStream(reqUrl, referer, ua, cookie)
        if (detectedStream?.url != stream.url) {
            detectedStream = stream
            val shouldAutoHandoff = tv &&
                app.prefs.autoNativeMoviePlayer &&
                autoHandedOffGeneration != pageGeneration &&
                !isFinishing && !isDestroyed
            if (shouldAutoHandoff) {
                autoHandedOffGeneration = pageGeneration
            }
            runOnUiThread {
                binding.btnPlayDetectedStream.visibility = View.VISIBLE
                binding.btnExternalStream.visibility = View.VISIBLE
                binding.nativeHandoffBanner.visibility = View.VISIBLE
                binding.webStatus.text = getString(R.string.stream_detected)
                if (shouldAutoHandoff) {
                    Toast.makeText(this, R.string.handoff_to_native_toast, Toast.LENGTH_SHORT).show()
                    launchDetectedStreamInNativePlayer()
                } else if (tv) {
                    cursorModeEnabled = false
                    updateCursorVisibility()
                    binding.btnBannerPlayNative.requestFocus()
                }
            }
        }
    }

    private fun proxyGetViaOkHttp(request: WebResourceRequest, defaultUa: String): WebResourceResponse? {
        val reqHost = AdBlockEngine.extractHost(request.url?.toString().orEmpty())
        val isStreamerHtml = reqHost.contains("streamer.st") && !request.requestHeaders.keys.any { it.equals("Range", true) } &&
            request.url.path?.contains("/embed/") == true
        // TV video, scripts and navigation use Chromium end to end, EXCEPT stripping streamer.st's
        // Chrome 74+ adware HTML script block that crashes Android 8.0 WebView 61.
        if (tv && !isStreamerHtml && (request.isForMainFrame || request.requestHeaders.keys.any { it.equals("Range", true) } ||
                request.url.path?.substringAfterLast('.')?.lowercase() !in setOf("jpg", "jpeg", "webp", "png"))) return null
        if (!app.prefs.webDohProxyEnabled) return null
        if (!app.prefs.dohEnabled && app.prefs.proxyType == PrefsManager.ProxyType.NONE) return null
        if (!request.method.equals("GET", ignoreCase = true)) return null

        val reqUrl = request.url?.toString().orEmpty()
        if (!reqUrl.startsWith("http://", true) && !reqUrl.startsWith("https://", true)) return null

        val host = AdBlockEngine.extractHost(reqUrl)
        if (!AdBlockEngine.isDohBridgeTarget(host)) return null

        return try {
            val reqBuilder = Request.Builder().url(reqUrl)
            var hasUa = false
            var hasReferer = false
            var hasCookie = false

            request.requestHeaders?.forEach { (k, v) ->
                if (k.equals("X-Requested-With", ignoreCase = true) || k.equals("Host", ignoreCase = true)) {
                    return@forEach
                }
                if (k.equals("User-Agent", ignoreCase = true)) hasUa = true
                if (k.equals("Referer", ignoreCase = true)) hasReferer = true
                if (k.equals("Cookie", ignoreCase = true)) hasCookie = true
                if (v.isNotBlank()) reqBuilder.header(k, v)
            }
            if (!hasUa) reqBuilder.header("User-Agent", defaultUa)
            if (!hasReferer && request.isForMainFrame && !customReferer.isNullOrBlank()) {
                reqBuilder.header("Referer", customReferer!!)
            }
            if (!hasCookie) {
                val cookieStr = try {
                    CookieManager.getInstance().getCookie(reqUrl)
                } catch (_: Exception) {
                    null
                }
                if (!cookieStr.isNullOrBlank()) reqBuilder.header("Cookie", cookieStr)
            }

            val resp: Response = app.network.okHttpClientForWebProxy().newCall(reqBuilder.build()).execute()
            val statusCode = resp.code
            if (statusCode < 200 || (statusCode in 300..399 && statusCode != 304)) {
                resp.close()
                return null
            }

            // Persist any Set-Cookie headers back into WebView CookieManager
            val cookieMgr = try { CookieManager.getInstance() } catch (_: Exception) { null }
            resp.headers("Set-Cookie").forEach { c ->
                try {
                    cookieMgr?.setCookie(reqUrl, c)
                } catch (_: Exception) {
                    // Ignore malformed cookies
                }
            }

            val rawContentType = resp.header("Content-Type")
            if (StreamSniffer.isStreamMimeType(rawContentType) || StreamSniffer.isStreamUrl(reqUrl)) {
                onStreamDetected(reqUrl, request, defaultUa)
            }

            val mimeType = rawContentType?.substringBefore(';')?.trim()?.lowercase(Locale.ROOT)
                ?.ifBlank { null } ?: guessMimeType(reqUrl)
            val charset = rawContentType
                ?.split(';')
                ?.firstOrNull { it.trim().startsWith("charset=", ignoreCase = true) }
                ?.substringAfter('=')
                ?.trim()
                ?.ifBlank { null }
                ?: if (mimeType.startsWith("text/") || mimeType.contains("javascript") || mimeType.contains("json") || mimeType.contains("xml")) {
                    "utf-8"
                } else {
                    null
                }

            val headersMap = HashMap<String, String>()
            for (i in 0 until resp.headers.size) {
                val name = resp.headers.name(i)
                val lower = name.lowercase(Locale.ROOT)
                if (lower == "transfer-encoding" || lower == "connection") continue
                headersMap[name] = resp.headers.value(i)
            }

            val reason = resp.message.ifBlank { if (statusCode == 206) "Partial Content" else "OK" }
            if (statusCode == 204 || statusCode == 304) {
                resp.close()
                WebResourceResponse(mimeType, charset, statusCode, reason, headersMap, ByteArrayInputStream(ByteArray(0)))
            } else {
                val body = resp.body
                if (body == null) {
                    resp.close()
                    WebResourceResponse(mimeType, charset, statusCode, reason, headersMap, ByteArrayInputStream(ByteArray(0)))
                } else if (host.contains("streamer.st") && mimeType == "text/html") {
                    val sanitized = PortalHtmlSanitizer.sanitizeStreamerHtml(body.string())
                    resp.close()
                    WebResourceResponse(
                        "text/html",
                        "utf-8",
                        statusCode,
                        reason,
                        headersMap,
                        ByteArrayInputStream(sanitized.toByteArray(Charsets.UTF_8))
                    )
                } else {
                    val closingStream: InputStream = object : FilterInputStream(body.byteStream()) {
                        override fun close() {
                            try {
                                super.close()
                            } finally {
                                resp.close()
                            }
                        }
                    }
                    WebResourceResponse(mimeType, charset, statusCode, reason, headersMap, closingStream)
                }
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun guessMimeType(url: String): String {
        val path = url.substringBefore('?').substringBefore('#').lowercase(Locale.ROOT)
        return when {
            path.endsWith(".js") || path.endsWith(".mjs") -> "application/javascript"
            path.endsWith(".css") -> "text/css"
            path.endsWith(".json") -> "application/json"
            path.endsWith(".m3u8") -> "application/vnd.apple.mpegurl"
            path.endsWith(".mpd") -> "application/dash+xml"
            path.endsWith(".mp4") -> "video/mp4"
            path.endsWith(".ts") -> "video/mp2t"
            path.endsWith(".svg") -> "image/svg+xml"
            path.endsWith(".png") -> "image/png"
            path.endsWith(".jpg") || path.endsWith(".jpeg") -> "image/jpeg"
            path.endsWith(".webp") -> "image/webp"
            path.endsWith(".woff2") -> "font/woff2"
            else -> "text/html"
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun configureWebView() {
        val webView = binding.webView
        val settings = webView.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.allowContentAccess = false
        settings.allowFileAccess = false
        settings.mediaPlaybackRequiresUserGesture = false
        // Support multiple windows + return false in onCreateWindow so popup ads are dropped silently
        // without throwing JS exceptions inside the player's Play button click handler.
        settings.setSupportMultipleWindows(true)
        settings.javaScriptCanOpenWindowsAutomatically = false
        settings.loadWithOverviewMode = true
        settings.useWideViewPort = true
        settings.builtInZoomControls = true
        settings.displayZoomControls = false
        val lowRam = DeviceUtils.isLowRamModeActive(this, app.prefs)
        if (tv || lowRam) {
            webView.setLayerType(View.LAYER_TYPE_HARDWARE, null)
            settings.setNeedInitialFocus(false)
        }
        settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
        settings.cacheMode = WebSettings.LOAD_DEFAULT
        if (!tv || app.prefs.customUserAgent != PrefsManager.DEFAULT_USER_AGENT) {
            settings.userAgentString = app.prefs.customUserAgent
        }
        val pageAgent = settings.userAgentString
        activeUserAgent = pageAgent

        try {
            webView.addJavascriptInterface(streamBridge, "TvEasyBridge")
        } catch (_: Exception) {
            // Ignore duplicate registration
        }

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
                    onStreamDetected(reqUrl, request, pageAgent)
                }

                val proxied = request?.let { proxyGetViaOkHttp(it, pageAgent) }
                if (proxied != null) return proxied

                return super.shouldInterceptRequest(view, request)
            }

            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val targetUrl = request?.url?.toString().orEmpty()
                if (targetUrl.startsWith("about:blank")) return false
                val currentHost = AdBlockEngine.extractHost(view?.url ?: initialUrl)
                if (!AdBlockEngine.isAllowedNavigation(targetUrl, currentHost)) {
                    blockedCount++
                    updateStatusText()
                    return true
                }
                return false
            }

            override fun onRenderProcessGone(view: WebView, detail: RenderProcessGoneDetail): Boolean {
                rendererGone = true
                binding.root.removeCallbacks(checkBlank)
                help?.dismiss()
                if (customFullscreenView != null) exitHtmlFullscreen()
                (view.parent as? ViewGroup)?.removeView(view)
                view.destroy()
                binding.webTopBar.visibility = View.GONE
                binding.webProgress.visibility = View.GONE
                binding.webErrorText.setText(R.string.web_tv_unavailable)
                binding.webErrorBox.visibility = View.VISIBLE
                cursorModeEnabled = false
                updateCursorVisibility()
                binding.btnWebErrorRetry.requestFocus()
                return true
            }

            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                super.onPageStarted(view, url, favicon)
                binding.webErrorBox.visibility = View.GONE
                binding.webProgress.visibility = View.VISIBLE
                if (!tv) view?.evaluateJavascript(ANTI_POPUP_AND_POLYFILL_JS, null)
                if (tv) {
                    pageGeneration++
                    pageFailed = false
                    binding.root.removeCallbacks(checkBlank)
                    binding.root.postDelayed(checkBlank, 14_000L)
                }
                updateStatusText()
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                binding.webProgress.visibility = View.GONE
                if (!tv) view?.evaluateJavascript(ANTI_POPUP_AND_POLYFILL_JS, null)
                view?.evaluateJavascript(buildLegacyOptimizerAndSnifferJs(tv || DeviceUtils.isLowRamModeActive(this@WebPortalActivity, app.prefs)), null)
                view?.title?.takeIf { it.isNotBlank() && portalUrls.size <= 1 && !wrapInIframe }?.let {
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
                reportLoadFailure(request, "WebView: " + error?.errorCode)
            }

            override fun onReceivedHttpError(view: WebView, request: WebResourceRequest, errorResponse: WebResourceResponse) {
                reportLoadFailure(request, "HTTP " + errorResponse.statusCode)
            }
        }

        webView.webChromeClient = object : WebChromeClient() {
            override fun onConsoleMessage(message: ConsoleMessage): Boolean {
                if (tv && message.messageLevel() == ConsoleMessage.MessageLevel.ERROR &&
                    message.message().contains("SyntaxError") && !rendererGone) {
                    binding.webStatus.setText(R.string.web_tv_incompatible)
                }
                return super.onConsoleMessage(message)
            }

            override fun onCreateWindow(
                view: WebView?,
                isDialog: Boolean,
                isUserGesture: Boolean,
                resultMsg: Message?
            ): Boolean {
                // Silently suppress popunders / new tabs without breaking player click handlers
                blockedCount++
                updateStatusText()
                return false
            }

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
        binding.webStatus.text = when {
            detectedStream != null -> getString(R.string.stream_detected)
            WebViewCompatHelper.isLegacyWebView(this) -> getString(
                R.string.legacy_webview_status,
                WebViewCompatHelper.getWebViewMajorVersion(this)
            )
            else -> getString(R.string.blocked_ads_count, blockedCount)
        }
    }

    private fun exitHtmlFullscreen() {
        customFullscreenView?.let { binding.fullscreenVideoContainer.removeView(it) }
        customFullscreenView = null
        customViewCallback?.onCustomViewHidden()
        customViewCallback = null
        binding.fullscreenVideoContainer.visibility = View.GONE
        if (!isInPictureInPictureMode) {
            binding.webTopBar.visibility = View.VISIBLE
        }
        updateCursorVisibility()
    }

    private fun openExternalBrowser() {
        val target = if (rendererGone || wrapInIframe) {
            portalUrls.getOrElse(currentUrlIndex) { initialUrl }
        } else {
            binding.webView.url ?: portalUrls.getOrElse(currentUrlIndex) { initialUrl }
        }
        try {
            val uri = Uri.parse(target)
            if (!AdBlockEngine.isAllowedNavigation(target, null) || uri.host.isNullOrEmpty()) {
                Toast.makeText(this, R.string.invalid_url, Toast.LENGTH_SHORT).show()
                return
            }
            startActivity(Intent(Intent.ACTION_VIEW, uri).addCategory(Intent.CATEGORY_BROWSABLE))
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
        if (rendererGone) return super.dispatchKeyEvent(event)
        if (event.action == KeyEvent.ACTION_DOWN) {
            if (tv && event.keyCode == KeyEvent.KEYCODE_DPAD_CENTER && event.isLongPress && cursorModeEnabled) {
                showWebHelp()
                return true
            }
            if (event.keyCode == KeyEvent.KEYCODE_MENU) {
                cursorModeEnabled = !cursorModeEnabled
                updateCursorVisibility()
                if (!cursorModeEnabled) {
                    binding.btnPlayDetectedStream.takeIf { it.visibility == View.VISIBLE }?.requestFocus()
                        ?: binding.btnNextServer.takeIf { it.visibility == View.VISIBLE }?.requestFocus()
                        ?: binding.btnWebBack.requestFocus()
                }
                return true
            }

            if (event.keyCode == KeyEvent.KEYCODE_BACK) {
                if (customFullscreenView != null) {
                    exitHtmlFullscreen()
                    return true
                }
                if (binding.webView.canGoBack() && !wrapInIframe) {
                    binding.webView.goBack()
                    return true
                }
            }

            if (cursorModeEnabled && customFullscreenView == null && !isInPictureInPictureMode) {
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
        if (!isInPictureInPictureMode) {
            if (!rendererGone) binding.webView.onPause()
        }
    }

    override fun onResume() {
        super.onResume()
        if (!rendererGone) binding.webView.onResume()
        if (tv && detectedStream != null && binding.nativeHandoffBanner.visibility == View.VISIBLE) {
            cursorModeEnabled = false
            updateCursorVisibility()
            binding.btnBannerPlayNative.post { binding.btnBannerPlayNative.requestFocus() }
        }
    }

    override fun onDestroy() {
        binding.root.removeCallbacks(checkBlank)
        help?.dismiss()
        if (rendererGone) {
            super.onDestroy()
            return
        }
        try {
            if (customFullscreenView != null) exitHtmlFullscreen()
            val wv = binding.webView
            wv.stopLoading()
            wv.loadUrl("about:blank")
            wv.clearHistory()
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
        const val EXTRA_WRAP_IN_IFRAME = "wrap_in_iframe"

        private const val PAUSE_ALL_VIDEOS_JS =
            "(function(){try{var v=document.getElementsByTagName('video');for(var i=0;i<v.length;i++){try{v[i].pause();}catch(e){}}}catch(e){}})();"

        private fun buildLegacyOptimizerAndSnifferJs(disableHeavyCss: Boolean): String {
            val cssFlag = if (disableHeavyCss) "true" else "false"
            return """
                (function(){
                  if(window.__tvEasySnifferInstalled){return;}
                  window.__tvEasySnifferInstalled=true;
                  if($cssFlag){
                    try{
                      if(!document.getElementById('tveasy-perf')){
                        var st=document.createElement('style');
                        st.id='tveasy-perf';
                        st.type='text/css';
                        st.appendChild(document.createTextNode('*{animation-duration:0s!important;animation-delay:0s!important;transition-duration:0s!important;transition-delay:0s!important;box-shadow:none!important;backdrop-filter:none!important;-webkit-backdrop-filter:none!important;}'));
                        (document.head||document.documentElement).appendChild(st);
                      }
                    }catch(e){}
                  }
                  var reported=false;
                  function report(u){
                    if(!u||typeof u!=='string'){return;}
                    if(u.indexOf('blob:')===0||u.indexOf('http')!==0){return;}
                    var l=u.toLowerCase();
                    if(l.indexOf('.m3u8')===-1&&l.indexOf('.mpd')===-1&&l.indexOf('.mp4')===-1&&l.indexOf('/hls/')===-1&&l.indexOf('/master.txt')===-1){return;}
                    if(reported){return;}
                    reported=true;
                    try{
                      if(window.TvEasyBridge&&window.TvEasyBridge.onStreamUrl){
                        window.TvEasyBridge.onStreamUrl(u,window.location.href||'');
                      }
                    }catch(e){}
                  }
                  try{
                    if(window.XMLHttpRequest&&window.XMLHttpRequest.prototype&&window.XMLHttpRequest.prototype.open){
                      var origOpen=window.XMLHttpRequest.prototype.open;
                      window.XMLHttpRequest.prototype.open=function(method,url){
                        try{report(String(url));}catch(e){}
                        return origOpen.apply(this,arguments);
                      };
                    }
                  }catch(e){}
                  try{
                    if(typeof window.fetch==='function'){
                      var origFetch=window.fetch;
                      window.fetch=function(input){
                        try{
                          var fUrl=(typeof input==='string')?input:(input&&input.url?input.url:'');
                          report(String(fUrl));
                        }catch(e){}
                        return origFetch.apply(this,arguments);
                      };
                    }
                  }catch(e){}
                  var ticks=0;
                  var timer=window.setInterval(function(){
                    ticks++;
                    if(reported||ticks>40){window.clearInterval(timer);return;}
                    try{
                      var vids=document.getElementsByTagName('video');
                      for(var i=0;i<vids.length;i++){
                        report(vids[i].currentSrc||vids[i].src||'');
                      }
                      var srcs=document.getElementsByTagName('source');
                      for(var j=0;j<srcs.length;j++){
                        report(srcs[j].src||'');
                      }
                    }catch(e){}
                  },1200);
                })();
            """.trimIndent()
        }

        private val ANTI_POPUP_AND_POLYFILL_JS = """
            (function(){
              if(typeof globalThis==='undefined'){try{window.globalThis=window;}catch(e){}}
              if(!Array.prototype.at){Array.prototype.at=function(n){n=Math.trunc(n)||0;if(n<0)n+=this.length;if(n<0||n>=this.length)return undefined;return this[n];};}
              if(!String.prototype.at){String.prototype.at=function(n){n=Math.trunc(n)||0;if(n<0)n+=this.length;if(n<0||n>=this.length)return undefined;return this.charAt(n);};}
              if(!Array.prototype.flat){Array.prototype.flat=function(d){var depth=d===undefined?1:Number(d);return depth>0?this.reduce(function(acc,val){return acc.concat(Array.isArray(val)?val.flat(depth-1):val);},[]):this.slice();};}
              if(!Array.prototype.flatMap){Array.prototype.flatMap=function(cb,thisArg){return this.map(cb,thisArg).flat(1);};}
              if(!Object.hasOwn){Object.hasOwn=function(o,k){return Object.prototype.hasOwnProperty.call(o,k);};}
              if(!Object.fromEntries){Object.fromEntries=function(it){var o={};var arr=Array.from(it);for(var i=0;i<arr.length;i++){o[arr[i][0]]=arr[i][1];}return o;};}
              if(!String.prototype.replaceAll){String.prototype.replaceAll=function(s,r){return this.split(s).join(r);};}
              if(typeof Promise!=='undefined'&&!Promise.prototype.finally){Promise.prototype.finally=function(cb){var P=this.constructor;return this.then(function(v){return P.resolve(cb()).then(function(){return v;});},function(r){return P.resolve(cb()).then(function(){throw r;});});};}
              if(typeof AbortController==='undefined'){try{window.AbortController=function(){this.signal={aborted:false,addEventListener:function(){},removeEventListener:function(){}};this.abort=function(){this.signal.aborted=true;};};}catch(e){}}
              try{
                window.open=function(){return {closed:false,close:function(){},focus:function(){},blur:function(){},postMessage:function(){}};};
              }catch(e){}
            })();
        """.trimIndent()
    }
}
