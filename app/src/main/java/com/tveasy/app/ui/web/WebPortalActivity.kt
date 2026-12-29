package com.tveasy.app.ui.web

import android.annotation.SuppressLint
import android.app.Dialog
import android.app.PictureInPictureParams
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.media.AudioManager
import android.net.Uri
import android.net.http.SslError
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Message
import android.os.SystemClock
import android.util.Rational
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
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
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import com.tveasy.app.R
import com.tveasy.app.TvEasyApp
import com.tveasy.app.data.MovieDownloadManager
import com.tveasy.app.data.PrefsManager
import com.tveasy.app.databinding.ActivityWebPortalBinding
import com.tveasy.app.ui.BaseActivity
import com.tveasy.app.ui.player.AudioRouteFixer
import com.tveasy.app.ui.player.ExternalPlayerLauncher
import com.tveasy.app.ui.player.PlayerActivity
import com.tveasy.app.util.DeviceUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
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
    private var autoHandedOffForCurrentUrl: Boolean = false
    private var autoDownloadMode: Boolean = false
    private var seriesTitle: String = ""
    private var seriesTmdbId: Int = 0
    private var seriesSeasonNumber: Int = 1
    private var seriesEpisodeNumber: Int = 1
    private data class SfSeasonRef(val seasonNumber: Int, val episodeCount: Int)
    private var seriesSeasons: List<SfSeasonRef> = emptyList()
    private var webViewMajorVersion: Int = 0

    private var lastSysBarsLeft = 0
    private var lastSysBarsTop = 0
    private var lastSysBarsRight = 0
    private var lastSysBarsBottom = 0
    private var topBarBaseLeft = 0
    private var topBarBaseTop = 0
    private var topBarBaseRight = 0
    private var topBarBaseBottom = 0

    private var cursorModeEnabled: Boolean = false
    private var pipSupported: Boolean = false
    private var isVodPortal: Boolean = false
    private var isImmersiveFullscreen: Boolean = false
    private var isWebMuted: Boolean = false
    private var didMuteSystemStream: Boolean = false
    private var isWebPaused: Boolean = false
    private var customFullscreenView: View? = null
    private var customViewCallback: WebChromeClient.CustomViewCallback? = null

    private val hudHandler = Handler(Looper.getMainLooper())
    private val hideHudRunnable = Runnable {
        if (!isWebPaused) binding.webMediaHud.visibility = View.GONE
    }
    private val topBarAutoHideRunnable = Runnable {
        if (isImmersiveFullscreen && customFullscreenView == null && !isInPictureInPictureMode) {
            binding.webTopBar.animate().alpha(0f).translationY(-binding.webTopBar.height.toFloat())
                .setDuration(200L)
                .withEndAction { binding.webTopBar.visibility = View.GONE }
                .start()
        }
    }
    private val autoFullscreenRunnable = Runnable {
        if (!isFinishing && !isDestroyed && !isInPictureInPictureMode && customFullscreenView == null && !isImmersiveFullscreen) {
            setPortalFullscreen(true)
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
        initialUrl = intent.getStringExtra(EXTRA_URL).orEmpty().ifBlank { app.prefs.sweetfoxUrl }
        customReferer = intent.getStringExtra(EXTRA_REFERER)?.takeIf { it.isNotBlank() }
        wrapInIframe = intent.getBooleanExtra(EXTRA_WRAP_IN_IFRAME, false)
        isVodPortal = intent.getBooleanExtra(EXTRA_IS_VOD, false)
        autoDownloadMode = intent.getBooleanExtra(EXTRA_AUTO_DOWNLOAD, false)
        portalTitle = intent.getStringExtra(EXTRA_TITLE).orEmpty().ifBlank { initialUrl }

        WindowCompat.setDecorFitsSystemWindows(window, false)
        val isNight = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = !isNight
            isAppearanceLightNavigationBars = !isNight
        }
        topBarBaseLeft = binding.webTopBar.paddingLeft
        topBarBaseTop = binding.webTopBar.paddingTop
        topBarBaseRight = binding.webTopBar.paddingRight
        topBarBaseBottom = binding.webTopBar.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            lastSysBarsLeft = bars.left
            lastSysBarsTop = bars.top
            lastSysBarsRight = bars.right
            lastSysBarsBottom = bars.bottom
            applySafeInsets()
            insets
        }
        ViewCompat.requestApplyInsets(binding.root)

        val altUrls = intent.getStringArrayListExtra(EXTRA_ALT_URLS).orEmpty()
        val altLabels = intent.getStringArrayListExtra(EXTRA_ALT_LABELS).orEmpty()
        portalUrls = listOf(initialUrl) + altUrls
        portalLabels = listOf(portalLabelsFallback(portalUrls.firstOrNull().orEmpty(), 0)) +
            altLabels.mapIndexed { idx, lbl -> lbl.ifBlank { "Server ${idx + 2}" } }

        pipSupported = !DeviceUtils.isTv(this) &&
            packageManager.hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE)
        webViewMajorVersion = AudioRouteFixer.detectWebViewMajorVersion(this)

        binding.webTitle.text = if (portalUrls.size > 1) "$portalTitle • ${portalLabels.first()}" else portalTitle
        binding.webHudTitle.text = binding.webTitle.text
        binding.btnWebRew10.visibility = if (isVodPortal) View.VISIBLE else View.GONE
        binding.btnWebFwd10.visibility = if (isVodPortal) View.VISIBLE else View.GONE
        binding.btnWebServers.text = "${currentUrlIndex + 1}/${portalUrls.size}"
        cursorModeEnabled = DeviceUtils.isTv(this)
        updateCursorVisibility()
        binding.btnNextServer.visibility = if (portalUrls.size > 1) View.VISIBLE else View.GONE
        binding.btnWebPip.visibility = if (pipSupported) View.VISIBLE else View.GONE
        initWebSeriesSwitcher()

        bindToolbar()
        configureWebView()

        if (webViewMajorVersion in 1..79) {
            binding.webStatus.text = getString(R.string.legacy_webview_notice, webViewMajorVersion)
        } else if (cursorModeEnabled) {
            Toast.makeText(this, R.string.web_tv_controls_hint, Toast.LENGTH_LONG).show()
        }

        loadPortalUrl(initialUrl)
        if (DeviceUtils.isTv(this) && wrapInIframe) {
            hudHandler.postDelayed(autoFullscreenRunnable, 3_500L)
        }
    }

    private fun initWebSeriesSwitcher() {
        seriesTitle = intent.getStringExtra(EXTRA_SERIES_TITLE).orEmpty()
        seriesTmdbId = intent.getIntExtra(EXTRA_SERIES_TMDB_ID, 0)
        seriesSeasonNumber = intent.getIntExtra(EXTRA_SERIES_SEASON, 1)
        seriesEpisodeNumber = intent.getIntExtra(EXTRA_SERIES_EPISODE, 1)
        val raw = intent.getStringExtra(EXTRA_SERIES_SEASONS_JSON).orEmpty()
        seriesSeasons = if (raw.isBlank() || seriesTmdbId <= 0) emptyList() else try {
            val arr = org.json.JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val obj = arr.optJSONObject(i) ?: return@mapNotNull null
                SfSeasonRef(obj.optInt("seasonNumber", i + 1), obj.optInt("episodeCount", 12).coerceAtLeast(1))
            }
        } catch (_: Exception) { emptyList() }
        updateWebSeriesUi()
    }

    private fun updateWebSeriesUi() {
        val show = seriesSeasons.isNotEmpty() && seriesTmdbId > 0
        binding.btnWebPrevEp.visibility = if (show) View.VISIBLE else View.GONE
        binding.btnWebEpisode.visibility = if (show) View.VISIBLE else View.GONE
        binding.btnWebNextEp.visibility = if (show) View.VISIBLE else View.GONE
        if (show) binding.btnWebEpisode.text = "S${seriesSeasonNumber} E${seriesEpisodeNumber} ▾"
    }

    private fun stepWebSeriesEpisode(delta: Int) {
        if (seriesSeasons.isEmpty() || seriesTmdbId <= 0) return
        val sIdx = seriesSeasons.indexOfFirst { it.seasonNumber == seriesSeasonNumber }.coerceAtLeast(0)
        val cur = seriesSeasons[sIdx]
        var ns = sIdx
        var ne = seriesEpisodeNumber + delta
        if (ne < 1) {
            if (ns > 0) { ns -= 1; ne = seriesSeasons[ns].episodeCount } else return
        } else if (ne > cur.episodeCount) {
            if (ns < seriesSeasons.lastIndex) { ns += 1; ne = 1 } else return
        }
        switchToWebEpisode(seriesSeasons[ns].seasonNumber, ne)
    }

    private fun showWebSeriesPicker() {
        if (seriesSeasons.isEmpty() || seriesTmdbId <= 0) return
        val sLabels = seriesSeasons.map { "${getString(R.string.season_number, it.seasonNumber)} (${it.episodeCount})" }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle("$seriesTitle — ${getString(R.string.select_season)}")
            .setItems(sLabels) { d, sIdx ->
                d.dismiss()
                val s = seriesSeasons[sIdx]
                val count = s.episodeCount.coerceIn(1, 200)
                val eLabels = Array(count) { i -> getString(R.string.episode_number, i + 1) }
                AlertDialog.Builder(this)
                    .setTitle("$seriesTitle — S${s.seasonNumber}")
                    .setItems(eLabels) { d2, epIdx ->
                        d2.dismiss()
                        switchToWebEpisode(s.seasonNumber, epIdx + 1)
                    }
                    .setNegativeButton(R.string.cancel, null)
                    .show()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun switchToWebEpisode(seasonNumber: Int, episodeNumber: Int) {
        val legacyWv = webViewMajorVersion in 1..79
        val servers = com.tveasy.app.data.SweetFoxEmbedBuilder.buildServers("tv", seriesTmdbId, seasonNumber, episodeNumber, forLegacyWebView = legacyWv)
        if (servers.isEmpty()) return
        seriesSeasonNumber = seasonNumber
        seriesEpisodeNumber = episodeNumber
        portalTitle = "$seriesTitle (S${seasonNumber} E${episodeNumber})"
        portalUrls = servers.map { it.url }
        portalLabels = servers.map { it.label }
        currentUrlIndex = 0
        autoHandedOffForCurrentUrl = false
        updateWebSeriesUi()
        binding.webTitle.text = "$portalTitle • ${portalLabels.first()}"
        binding.webHudTitle.text = binding.webTitle.text
        binding.btnWebServers.text = "1/${portalUrls.size}"
        binding.btnNextServer.visibility = if (portalUrls.size > 1) View.VISIBLE else View.GONE
        binding.webErrorBox.visibility = View.GONE
        loadPortalUrl(portalUrls.first())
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
        if (wrapInIframe) {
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
                    iframe{position:fixed;top:0;left:0;right:0;bottom:0;width:100%;height:100%;border:0;background:#000;}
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
        binding.btnWebBack.setOnClickListener {
            finish()
        }
        binding.btnWebReload.setOnClickListener {
            binding.webErrorBox.visibility = View.GONE
            autoHandedOffForCurrentUrl = false
            loadPortalUrl(portalUrls.getOrElse(currentUrlIndex) { initialUrl })
        }
        binding.btnNextServer.setOnClickListener {
            if (portalUrls.size <= 1) return@setOnClickListener
            switchToPortalServer((currentUrlIndex + 1) % portalUrls.size)
        }
        binding.btnWebPrevEp.setOnClickListener { stepWebSeriesEpisode(-1) }
        binding.btnWebEpisode.setOnClickListener { showWebSeriesPicker() }
        binding.btnWebNextEp.setOnClickListener { stepWebSeriesEpisode(1) }
        binding.btnWebFullscreen.setOnClickListener { setPortalFullscreen(!isImmersiveFullscreen) }
        binding.btnToggleCursor.setOnClickListener {
            cursorModeEnabled = !cursorModeEnabled
            updateCursorVisibility()
        }
        binding.btnWebPip.setOnClickListener { enterWebPip() }
        binding.btnOpenExternal.setOnClickListener { openExternalBrowser() }
        binding.btnWebClose.setOnClickListener { finish() }

        binding.btnWebRew10.setOnClickListener { dispatchWebMediaCommand("seek:-10"); resetHudTimer() }
        binding.btnWebFwd10.setOnClickListener { dispatchWebMediaCommand("seek:10"); resetHudTimer() }
        binding.btnWebPlayPause.setOnClickListener { dispatchWebMediaCommand("togglePlay"); resetHudTimer() }
        binding.btnWebMute.setOnClickListener { dispatchWebMediaCommand("toggleMute"); resetHudTimer() }
        binding.btnWebServers.setOnClickListener { showPortalServersDialog() }
        binding.btnWebHudNative.setOnClickListener { launchDetectedStreamNative() }
        binding.btnWebHudDownload.setOnClickListener {
            detectedStream?.let { startDownloadForStream(it) }
        }
        binding.btnWebHudExternal.setOnClickListener {
            val stream = detectedStream ?: return@setOnClickListener
            ExternalPlayerLauncher.open(
                context = this,
                url = stream.url,
                title = portalTitle,
                userAgent = stream.userAgent ?: app.prefs.customUserAgent,
                referer = stream.referer ?: customReferer ?: initialUrl,
                cookie = stream.cookie
            )
        }
        binding.btnWebHudCursor.setOnClickListener {
            cursorModeEnabled = !cursorModeEnabled
            if (cursorModeEnabled) hideMediaHud()
            updateCursorVisibility()
        }
        binding.btnWebHudFullscreen.setOnClickListener { setPortalFullscreen(!isImmersiveFullscreen) }

        binding.btnPlayDetectedStream.setOnClickListener { launchDetectedStreamNative() }

        binding.btnExternalStream.setOnClickListener {
            val stream = detectedStream ?: return@setOnClickListener
            ExternalPlayerLauncher.open(
                context = this,
                url = stream.url,
                title = portalTitle,
                userAgent = stream.userAgent ?: app.prefs.customUserAgent,
                referer = stream.referer ?: customReferer ?: initialUrl,
                cookie = stream.cookie
            )
        }

        binding.btnDownloadStream.setOnClickListener {
            val stream = detectedStream ?: return@setOnClickListener
            startDownloadForStream(stream)
        }

        binding.btnWebErrorRetry.setOnClickListener {
            binding.webErrorBox.visibility = View.GONE
            loadPortalUrl(portalUrls.getOrElse(currentUrlIndex) { initialUrl })
        }
        binding.btnWebErrorBrowser.setOnClickListener { openExternalBrowser() }
    }

    private fun switchToPortalServer(index: Int) {
        if (index !in portalUrls.indices) return
        currentUrlIndex = index
        detectedStream = null
        autoHandedOffForCurrentUrl = false
        binding.btnPlayDetectedStream.visibility = View.GONE
        binding.btnExternalStream.visibility = View.GONE
        binding.btnDownloadStream.visibility = View.GONE
        binding.btnWebHudNative.visibility = View.GONE
        binding.btnWebHudDownload.visibility = View.GONE
        binding.btnWebHudExternal.visibility = View.GONE
        val nextUrl = portalUrls[currentUrlIndex]
        val nextLabel = portalLabels.getOrNull(currentUrlIndex).orEmpty().ifBlank { "Server ${currentUrlIndex + 1}" }
        val fullTitle = "$portalTitle • $nextLabel"
        binding.webTitle.text = fullTitle
        binding.webHudTitle.text = fullTitle
        binding.btnWebServers.text = "${currentUrlIndex + 1}/${portalUrls.size}"
        binding.webErrorBox.visibility = View.GONE
        loadPortalUrl(nextUrl)
    }

    private fun showPortalServersDialog() {
        val labels = portalLabels.mapIndexed { idx, lbl ->
            val mark = if (idx == currentUrlIndex) " ✓" else ""
            "${idx + 1}. $lbl$mark"
        }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle("$portalTitle — ${getString(R.string.btn_servers)}")
            .setItems(labels) { dialog, which ->
                dialog.dismiss()
                switchToPortalServer(which)
                resetHudTimer()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun launchDetectedStreamNative() {
        val stream = detectedStream ?: return
        startActivity(
            Intent(this, PlayerActivity::class.java).apply {
                putExtra(PlayerActivity.EXTRA_DIRECT_URL, stream.url)
                putExtra(PlayerActivity.EXTRA_DIRECT_TITLE, portalTitle)
                putExtra(PlayerActivity.EXTRA_REFERER, stream.referer ?: customReferer ?: initialUrl)
                putExtra(PlayerActivity.EXTRA_USER_AGENT, stream.userAgent)
                putExtra(PlayerActivity.EXTRA_COOKIE, stream.cookie)
                putExtra(PlayerActivity.EXTRA_IS_VOD, isVodPortal)
            }
        )
    }

    private fun setPortalFullscreen(enabled: Boolean) {
        hudHandler.removeCallbacks(autoFullscreenRunnable)
        isImmersiveFullscreen = enabled
        val iconRes = if (enabled) R.drawable.ic_fullscreen_exit else R.drawable.ic_fullscreen
        val descRes = if (enabled) R.string.btn_exit_fullscreen else R.string.btn_fullscreen
        binding.btnWebFullscreen.setImageResource(iconRes)
        binding.btnWebFullscreen.contentDescription = getString(descRes)
        binding.btnWebHudFullscreen.setImageResource(iconRes)
        binding.btnWebHudFullscreen.contentDescription = getString(descRes)

        val ctrl = WindowInsetsControllerCompat(window, window.decorView)
        hudHandler.removeCallbacks(topBarAutoHideRunnable)
        if (enabled) {
            binding.webTopBar.animate().cancel()
            binding.webTopBar.alpha = 1f
            binding.webTopBar.translationY = 0f
            binding.webTopBar.visibility = View.GONE
            ctrl.hide(WindowInsetsCompat.Type.systemBars())
            ctrl.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            if (DeviceUtils.isTv(this)) {
                cursorModeEnabled = false
            }
            binding.virtualMouse.visibility = View.GONE
            binding.webView.evaluateJavascript(FORCE_FULLSCREEN_VIDEO_JS, null)
        } else {
            binding.webTopBar.animate().cancel()
            binding.webTopBar.alpha = 1f
            binding.webTopBar.translationY = 0f
            if (customFullscreenView == null && !isInPictureInPictureMode) {
                binding.webTopBar.visibility = View.VISIBLE
            }
            ctrl.show(WindowInsetsCompat.Type.systemBars())
            binding.webView.evaluateJavascript(EXIT_FULLSCREEN_VIDEO_JS, null)
            updateCursorVisibility()
        }
        applySafeInsets()
    }

    private fun revealFullscreenTopBarTemporarily() {
        if (!isImmersiveFullscreen || customFullscreenView != null || isInPictureInPictureMode) return
        hudHandler.removeCallbacks(topBarAutoHideRunnable)
        binding.webTopBar.animate().cancel()
        binding.webTopBar.visibility = View.VISIBLE
        binding.webTopBar.animate().alpha(1f).translationY(0f).setDuration(180L).start()
        hudHandler.postDelayed(topBarAutoHideRunnable, 2500L)
    }

    override fun dispatchTouchEvent(ev: MotionEvent?): Boolean {
        if (ev?.action == MotionEvent.ACTION_DOWN && isImmersiveFullscreen && customFullscreenView == null) {
            revealFullscreenTopBarTemporarily()
        }
        return super.dispatchTouchEvent(ev)
    }

    private fun showMediaHud(focusControls: Boolean) {
        if (isInPictureInPictureMode || customFullscreenView != null) return
        binding.webMediaHud.visibility = View.VISIBLE
        if (focusControls) {
            cursorModeEnabled = false
            updateCursorVisibility()
            binding.btnWebPlayPause.post { binding.btnWebPlayPause.requestFocus() }
        }
        resetHudTimer()
    }

    private fun hideMediaHud() {
        hudHandler.removeCallbacks(hideHudRunnable)
        binding.webMediaHud.visibility = View.GONE
    }

    private fun resetHudTimer() {
        hudHandler.removeCallbacks(hideHudRunnable)
        if (!isWebPaused) hudHandler.postDelayed(hideHudRunnable, 5_000L)
    }

    private fun dispatchWebMediaCommand(cmd: String) {
        when {
            cmd == "togglePlay" -> {
                isWebPaused = !isWebPaused
                binding.btnWebPlayPause.setImageResource(if (isWebPaused) R.drawable.ic_play else R.drawable.ic_pause)
                val js = """
                    (function(){
                      var handled = false;
                      function scan(doc){
                        if(!doc) return;
                        var vids = doc.querySelectorAll('video');
                        for(var i=0;i<vids.length;i++){
                          handled = true;
                          if(vids[i].paused){ vids[i].play && vids[i].play().catch(function(){}); }
                          else { vids[i].pause && vids[i].pause(); }
                        }
                        var ifs = doc.querySelectorAll('iframe');
                        for(var j=0;j<ifs.length;j++){
                          try { if(ifs[j].contentDocument) scan(ifs[j].contentDocument); } catch(e){}
                        }
                      }
                      try { scan(document); } catch(e){}
                      return handled ? 'handled' : 'miss';
                    })();
                """.trimIndent()
                binding.webView.evaluateJavascript(js) { res ->
                    if (res == null || res.contains("miss")) {
                        dispatchSyntheticCenterClick()
                    }
                }
            }
            cmd.startsWith("seek:") -> {
                val delta = cmd.substringAfter(':').toIntOrNull() ?: 0
                val keyName = if (delta < 0) "ArrowLeft" else "ArrowRight"
                val keyCode = if (delta < 0) 37 else 39
                val js = """
                    (function(){
                      var d = $delta;
                      var handled = false;
                      function scan(doc){
                        if(!doc) return;
                        var vids = doc.querySelectorAll('video');
                        for(var i=0;i<vids.length;i++){
                          handled = true;
                          var v = vids[i];
                          var next = Math.max(0, (v.currentTime || 0) + d);
                          if(v.duration && isFinite(v.duration)) next = Math.min(v.duration, next);
                          try { v.currentTime = next; } catch(e){}
                        }
                        var ifs = doc.querySelectorAll('iframe');
                        for(var j=0;j<ifs.length;j++){
                          try { if(ifs[j].contentDocument) scan(ifs[j].contentDocument); } catch(e){}
                        }
                      }
                      try { scan(document); } catch(e){}
                      if(!handled){
                        try {
                          document.dispatchEvent(new KeyboardEvent('keydown', { key: '$keyName', code: '$keyName', keyCode: $keyCode, bubbles: true }));
                        } catch(e){}
                      }
                    })();
                """.trimIndent()
                binding.webView.evaluateJavascript(js, null)
            }
            cmd == "toggleMute" -> {
                isWebMuted = !isWebMuted
                binding.btnWebMute.setImageResource(if (isWebMuted) R.drawable.ic_volume_off else R.drawable.ic_volume_up)
                val mutedLiteral = if (isWebMuted) "true" else "false"
                val js = """
                    (function(){
                      function scan(doc){
                        if(!doc) return;
                        var vids = doc.querySelectorAll('video');
                        for(var i=0;i<vids.length;i++){ try { vids[i].muted = $mutedLiteral; } catch(e){} }
                        var ifs = doc.querySelectorAll('iframe');
                        for(var j=0;j<ifs.length;j++){
                          try { if(ifs[j].contentDocument) scan(ifs[j].contentDocument); } catch(e){}
                        }
                      }
                      try { scan(document); } catch(e){}
                    })();
                """.trimIndent()
                binding.webView.evaluateJavascript(js, null)
                try {
                    val am = getSystemService(Context.AUDIO_SERVICE) as AudioManager
                    if (isWebMuted) {
                        val alreadyMuted = try {
                            am.isStreamMute(AudioManager.STREAM_MUSIC)
                        } catch (_: Exception) {
                            false
                        }
                        if (!alreadyMuted) {
                            am.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_MUTE, 0)
                            didMuteSystemStream = true
                        }
                    } else if (didMuteSystemStream) {
                        am.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_UNMUTE, 0)
                        didMuteSystemStream = false
                    }
                } catch (_: Exception) {
                }
            }
        }
    }

    private fun dispatchSyntheticCenterClick() {
        val w = binding.webView.width.takeIf { it > 0 } ?: return
        val h = binding.webView.height.takeIf { it > 0 } ?: return
        val x = w / 2f
        val y = h / 2f
        val downTime = SystemClock.uptimeMillis()
        val down = MotionEvent.obtain(downTime, downTime, MotionEvent.ACTION_DOWN, x, y, 0)
        val up = MotionEvent.obtain(downTime, downTime + 40L, MotionEvent.ACTION_UP, x, y, 0)
        binding.webView.dispatchTouchEvent(down)
        binding.webView.dispatchTouchEvent(up)
        down.recycle()
        up.recycle()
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
            if (customFullscreenView == null && !isImmersiveFullscreen) {
                binding.webTopBar.visibility = View.VISIBLE
            }
            updateCursorVisibility()
        }
        applySafeInsets()
    }

    private fun applySafeInsets() {
        if (customFullscreenView == null && !isImmersiveFullscreen && !isInPictureInPictureMode) {
            binding.webTopBar.setPadding(
                topBarBaseLeft + lastSysBarsLeft,
                topBarBaseTop + lastSysBarsTop,
                topBarBaseRight + lastSysBarsRight,
                topBarBaseBottom
            )
            binding.webContainer.setPadding(lastSysBarsLeft, 0, lastSysBarsRight, lastSysBarsBottom)
        } else {
            binding.webTopBar.setPadding(topBarBaseLeft, topBarBaseTop, topBarBaseRight, topBarBaseBottom)
            binding.webContainer.setPadding(0, 0, 0, 0)
        }
    }

    private fun startDownloadForStream(stream: SniffedStream) {
        val options = arrayOf(
            getString(R.string.download_via_builtin),
            getString(R.string.download_via_manager),
            getString(R.string.download_copy_link)
        )
        AlertDialog.Builder(this, R.style.ThemeOverlay_TvEasy_GlassDialog)
            .setTitle(R.string.btn_download_video)
            .setItems(options) { dialog, which ->
                dialog.dismiss()
                when (which) {
                    0 -> startBuiltInDownload(stream)
                    1 -> openInExternalDownloadManager(stream)
                    2 -> {
                        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText(portalTitle, stream.url))
                        Toast.makeText(this, R.string.link_copied, Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun openInExternalDownloadManager(stream: SniffedStream) {
        try {
            val viewIntent = Intent(Intent.ACTION_VIEW, Uri.parse(stream.url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(Intent.createChooser(viewIntent, getString(R.string.download_via_manager)))
        } catch (_: Exception) {
            Toast.makeText(this, R.string.web_no_browser, Toast.LENGTH_SHORT).show()
        }
    }

    private fun startBuiltInDownload(stream: SniffedStream) {
        val referer = stream.referer ?: customReferer ?: initialUrl
        val ua = stream.userAgent ?: app.prefs.customUserAgent
        if (StreamSniffer.isHlsUrl(stream.url)) {
            startHlsDownloadDialog(stream, ua, referer)
        } else {
            val res = MovieDownloadManager.enqueueDirectDownload(
                context = this,
                url = stream.url,
                title = portalTitle,
                userAgent = ua,
                referer = referer,
                cookie = stream.cookie
            )
            res.onSuccess { fileName ->
                Toast.makeText(this, getString(R.string.download_started, fileName), Toast.LENGTH_LONG).show()
            }.onFailure {
                Toast.makeText(this, R.string.download_failed, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun startHlsDownloadDialog(stream: SniffedStream, userAgent: String, referer: String) {
        val view = LayoutInflater.from(this).inflate(R.layout.dialog_update_progress_glass, null, false)
        val titleView = view.findViewById<TextView>(R.id.updateProgressTitle)
        val statusText = view.findViewById<TextView>(R.id.updateProgressStatus)
        val progressBar = view.findViewById<ProgressBar>(R.id.updateProgressBar)
        val btnCancel = view.findViewById<Button>(R.id.btnCancelDownload)

        titleView.text = getString(R.string.download_hls_title)
        statusText.text = getString(R.string.download_hls_progress, 0, 0, 0.0)
        progressBar.max = 100
        progressBar.progress = 0
        progressBar.isIndeterminate = true

        var job: Job? = null
        val dialog = AlertDialog.Builder(this, R.style.ThemeOverlay_TvEasy_GlassDialog)
            .setView(view)
            .setCancelable(false)
            .create()
        applyGlassDialogWindow(dialog)

        btnCancel.setOnClickListener {
            job?.cancel()
            dialog.dismiss()
        }
        dialog.show()

        job = lifecycleScope.launch {
            val res = MovieDownloadManager.downloadHlsStream(
                context = this@WebPortalActivity,
                network = app.network,
                streamUrl = stream.url,
                title = portalTitle,
                userAgent = userAgent,
                referer = referer,
                cookie = stream.cookie
            ) { done, total, bytes ->
                val pct = if (total > 0) ((done * 100) / total).coerceIn(0, 100) else 0
                val mb = bytes / (1024.0 * 1024.0)
                runOnUiThread {
                    if (dialog.isShowing) {
                        progressBar.isIndeterminate = total <= 0
                        progressBar.progress = pct
                        statusText.text = getString(R.string.download_hls_progress, done, total, mb)
                    }
                }
            }
            withContext(Dispatchers.Main) {
                if (dialog.isShowing) dialog.dismiss()
                if (isFinishing || isDestroyed) return@withContext
                res.onSuccess { movie ->
                    AlertDialog.Builder(this@WebPortalActivity, R.style.ThemeOverlay_TvEasy_GlassDialog)
                        .setTitle(R.string.downloads_title)
                        .setMessage(getString(R.string.download_complete, movie.name))
                        .setPositiveButton(R.string.play_offline) { _, _ ->
                            startActivity(
                                Intent(this@WebPortalActivity, PlayerActivity::class.java).apply {
                                    putExtra(PlayerActivity.EXTRA_DIRECT_URL, movie.uriString)
                                    putExtra(PlayerActivity.EXTRA_DIRECT_TITLE, movie.name)
                                }
                            )
                        }
                        .setNegativeButton(R.string.done, null)
                        .show()
                }.onFailure {
                    Toast.makeText(this@WebPortalActivity, R.string.download_failed, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun applyGlassDialogWindow(dialog: Dialog) {
        val window = dialog.window ?: return
        window.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        val marginPx = (20 * resources.displayMetrics.density).toInt()
        window.decorView.setPadding(marginPx, marginPx, marginPx, marginPx)
        window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
            val attrs = window.attributes
            attrs.blurBehindRadius = 32
            window.attributes = attrs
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

    private fun onStreamDetected(reqUrl: String, request: WebResourceRequest?, uaFallback: String) {
        val referer = request?.requestHeaders?.get("Referer")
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
            runOnUiThread {
                binding.btnPlayDetectedStream.visibility = View.VISIBLE
                binding.btnExternalStream.visibility = View.VISIBLE
                binding.btnDownloadStream.visibility = View.VISIBLE
                binding.btnWebHudNative.visibility = View.VISIBLE
                binding.btnWebHudExternal.visibility = View.VISIBLE
                binding.btnWebHudDownload.visibility = View.VISIBLE
                binding.webStatus.text = getString(
                    if (autoDownloadMode) R.string.download_ready_hint else R.string.stream_detected
                )

                if (autoDownloadMode) {
                    autoDownloadMode = false
                    Toast.makeText(this, R.string.download_ready_hint, Toast.LENGTH_SHORT).show()
                    startDownloadForStream(stream)
                    return@runOnUiThread
                }

                if (app.prefs.tvAutoHandoffStream && !autoHandedOffForCurrentUrl && !isFinishing) {
                    autoHandedOffForCurrentUrl = true
                    binding.webView.onPause()
                    Toast.makeText(this, R.string.auto_handoff_native, Toast.LENGTH_SHORT).show()
                    launchDetectedStreamNative()
                }
            }
        }
    }

    private fun proxyGetViaOkHttp(request: WebResourceRequest, defaultUa: String): WebResourceResponse? {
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
                if (lower == "content-encoding" ||
                    lower == "content-length" ||
                    lower == "transfer-encoding" ||
                    lower == "connection" ||
                    lower == "x-frame-options" ||
                    lower == "content-security-policy-report-only"
                ) {
                    continue
                }
                headersMap[name] = resp.headers.value(i)
            }

            val reason = resp.message.ifBlank { if (statusCode == 206) "Partial Content" else "OK" }
            if (statusCode == 204 || statusCode == 304) {
                resp.close()
                WebResourceResponse(mimeType, charset, statusCode, reason, headersMap, ByteArrayInputStream(ByteArray(0)))
            } else if (host.contains("streamer.st") && mimeType == "text/html") {
                val rawHtml = resp.body?.string().orEmpty()
                resp.close()
                val cleanedHtml = stripStreamerAdScripts(rawHtml)
                WebResourceResponse(mimeType, "utf-8", statusCode, reason, headersMap, ByteArrayInputStream(cleanedHtml.toByteArray(Charsets.UTF_8)))
            } else {
                val body = resp.body
                if (body == null) {
                    resp.close()
                    WebResourceResponse(mimeType, charset, statusCode, reason, headersMap, ByteArrayInputStream(ByteArray(0)))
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

    private fun stripStreamerAdScripts(rawHtml: String): String {
        if (rawHtml.isBlank()) return rawHtml
        return Regex("""<script\b[^>]*>[\s\S]*?</script>""", RegexOption.IGNORE_CASE).replace(rawHtml) { match ->
            val block = match.value
            if (block.contains("wpnxiswpuyrfn") || block.contains("aclib.runPop") || block.contains("this.#Dt") || block.contains("ZpQw9XkLmN8c3vR3")) {
                ""
            } else {
                block
            }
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
        settings.allowContentAccess = true
        settings.allowFileAccess = true
        settings.mediaPlaybackRequiresUserGesture = false
        // Support multiple windows + return false in onCreateWindow so popup ads are dropped silently
        // without throwing JS exceptions inside the player's Play button click handler.
        settings.setSupportMultipleWindows(true)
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

        webView.setDownloadListener { url, userAgent, contentDisposition, mimeType, _ ->
            val cookie = try {
                CookieManager.getInstance().getCookie(url)
                    ?: CookieManager.getInstance().getCookie(initialUrl)
            } catch (_: Exception) {
                null
            }
            val res = MovieDownloadManager.enqueueDirectDownload(
                context = this,
                url = url,
                title = portalTitle,
                userAgent = userAgent.ifBlank { app.prefs.customUserAgent },
                referer = webView.url ?: customReferer ?: initialUrl,
                cookie = cookie,
                mimeType = mimeType,
                contentDisposition = contentDisposition
            )
            res.onSuccess { fileName ->
                Toast.makeText(this, getString(R.string.download_started, fileName), Toast.LENGTH_LONG).show()
            }.onFailure {
                Toast.makeText(this, R.string.download_failed, Toast.LENGTH_LONG).show()
            }
        }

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
                    onStreamDetected(reqUrl, request, app.prefs.customUserAgent)
                }

                val proxied = request?.let { proxyGetViaOkHttp(it, app.prefs.customUserAgent) }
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

            @SuppressLint("WebViewClientOnReceivedSslError")
            override fun onReceivedSslError(view: WebView?, handler: SslErrorHandler?, error: SslError?) {
                val errUrl = error?.url.orEmpty()
                // Android 8.0/8.1 (API 26-28) lacks Let's Encrypt ISRG Root X2 / YE2 / YR2 CAs used by streaming CDNs & embeds.
                if (Build.VERSION.SDK_INT <= 28 &&
                    error?.primaryError == SslError.SSL_UNTRUSTED &&
                    !AdBlockEngine.shouldBlock(errUrl)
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
                view?.evaluateJavascript(ANTI_POPUP_AND_POLYFILL_JS, null)
                updateStatusText()
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                binding.webProgress.visibility = View.GONE
                view?.evaluateJavascript(ANTI_POPUP_AND_POLYFILL_JS, null)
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
                if (request?.isForMainFrame == true && !wrapInIframe) {
                    binding.webProgress.visibility = View.GONE
                    binding.webErrorBox.visibility = View.VISIBLE
                }
            }
        }

        webView.webChromeClient = object : WebChromeClient() {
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
                applySafeInsets()
            }

            override fun onHideCustomView() {
                exitHtmlFullscreen()
            }
        }
    }

    private fun updateStatusText() {
        binding.webStatus.text = when {
            detectedStream != null -> getString(R.string.stream_detected)
            webViewMajorVersion in 1..79 -> getString(R.string.legacy_webview_notice, webViewMajorVersion)
            else -> getString(R.string.blocked_ads_count, blockedCount)
        }
    }

    private fun exitHtmlFullscreen() {
        customFullscreenView?.let { binding.fullscreenVideoContainer.removeView(it) }
        customFullscreenView = null
        customViewCallback?.onCustomViewHidden()
        customViewCallback = null
        binding.fullscreenVideoContainer.visibility = View.GONE
        if (!isInPictureInPictureMode && !isImmersiveFullscreen) {
            binding.webTopBar.visibility = View.VISIBLE
        }
        applySafeInsets()
        updateCursorVisibility()
    }

    private fun openExternalBrowser() {
        val target = if (wrapInIframe) {
            portalUrls.getOrElse(currentUrlIndex) { initialUrl }
        } else {
            binding.webView.url ?: portalUrls.getOrElse(currentUrlIndex) { initialUrl }
        }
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
            val hudVisible = binding.webMediaHud.visibility == View.VISIBLE
            if (hudVisible) resetHudTimer()

            when (event.keyCode) {
                KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE, KeyEvent.KEYCODE_SPACE -> {
                    dispatchWebMediaCommand("togglePlay")
                    return true
                }
                KeyEvent.KEYCODE_MEDIA_REWIND -> {
                    if (isVodPortal) dispatchWebMediaCommand("seek:-10")
                    return true
                }
                KeyEvent.KEYCODE_MEDIA_FAST_FORWARD -> {
                    if (isVodPortal) dispatchWebMediaCommand("seek:10")
                    return true
                }
                KeyEvent.KEYCODE_MENU -> {
                    if (isImmersiveFullscreen) revealFullscreenTopBarTemporarily()
                    if (hudVisible) hideMediaHud() else showMediaHud(focusControls = true)
                    return true
                }
                KeyEvent.KEYCODE_BACK -> {
                    if (hudVisible && isImmersiveFullscreen) {
                        hideMediaHud()
                        return true
                    }
                    if (customFullscreenView != null) {
                        exitHtmlFullscreen()
                        return true
                    }
                    if (isImmersiveFullscreen) {
                        setPortalFullscreen(false)
                        return true
                    }
                    if (binding.webView.canGoBack() && !wrapInIframe) {
                        binding.webView.goBack()
                        return true
                    }
                }
            }

            if (isImmersiveFullscreen && !cursorModeEnabled && !hudVisible && customFullscreenView == null && !isInPictureInPictureMode) {
                when (event.keyCode) {
                    KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER,
                    KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_DPAD_DOWN -> {
                        showMediaHud(focusControls = true)
                        return true
                    }
                    KeyEvent.KEYCODE_DPAD_LEFT -> {
                        if (isVodPortal) dispatchWebMediaCommand("seek:-10") else showMediaHud(focusControls = true)
                        return true
                    }
                    KeyEvent.KEYCODE_DPAD_RIGHT -> {
                        if (isVodPortal) dispatchWebMediaCommand("seek:10") else showMediaHud(focusControls = true)
                        return true
                    }
                }
            }

            if (cursorModeEnabled && !hudVisible && customFullscreenView == null && !isInPictureInPictureMode) {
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
            binding.webView.onPause()
        }
    }

    override fun onResume() {
        super.onResume()
        binding.webView.onResume()
    }

    override fun onDestroy() {
        hudHandler.removeCallbacks(hideHudRunnable)
        hudHandler.removeCallbacks(autoFullscreenRunnable)
        if (didMuteSystemStream) {
            try {
                val am = getSystemService(Context.AUDIO_SERVICE) as AudioManager
                am.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_UNMUTE, 0)
            } catch (_: Exception) {
            }
            didMuteSystemStream = false
        }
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
        const val EXTRA_WRAP_IN_IFRAME = "wrap_in_iframe"
        const val EXTRA_AUTO_DOWNLOAD = "auto_download"
        const val EXTRA_IS_VOD = "is_vod"
        const val EXTRA_SERIES_TITLE = "series_title"
        const val EXTRA_SERIES_SEASONS_JSON = "series_seasons_json"
        const val EXTRA_SERIES_TMDB_ID = "series_tmdb_id"
        const val EXTRA_SERIES_SEASON = "series_season"
        const val EXTRA_SERIES_EPISODE = "series_episode"

        private val FORCE_FULLSCREEN_VIDEO_JS = """
            (function(){
              try {
                var css = 'html,body{margin:0!important;padding:0!important;width:100vw!important;height:100vh!important;overflow:hidden!important;background:#000!important;} iframe,video{position:fixed!important;top:0!important;left:0!important;right:0!important;bottom:0!important;width:100vw!important;height:100vh!important;max-width:none!important;max-height:none!important;z-index:2147483647!important;background:#000!important;}';
                var st = document.getElementById('__tveasy_fs');
                if(!st){ st = document.createElement('style'); st.id = '__tveasy_fs'; st.textContent = css; (document.head || document.documentElement).appendChild(st); }
              } catch(e){}
            })();
        """.trimIndent()

        private val EXIT_FULLSCREEN_VIDEO_JS =
            "(function(){try{var el=document.getElementById('__tveasy_fs');if(el&&el.parentNode)el.parentNode.removeChild(el);}catch(e){}})();"

        private val ANTI_POPUP_AND_POLYFILL_JS = """
            (function(){
              if(!Array.prototype.at){Array.prototype.at=function(n){n=Math.trunc(n)||0;if(n<0)n+=this.length;if(n<0||n>=this.length)return undefined;return this[n];};}
              if(!String.prototype.at){String.prototype.at=function(n){n=Math.trunc(n)||0;if(n<0)n+=this.length;if(n<0||n>=this.length)return undefined;return this.charAt(n);};}
              if(!Object.hasOwn){Object.hasOwn=function(o,k){return Object.prototype.hasOwnProperty.call(o,k);};}
              if(!String.prototype.replaceAll){String.prototype.replaceAll=function(s,r){return this.split(s).join(r);};}
              try{
                window.open=function(){return {closed:false,close:function(){},focus:function(){},blur:function(){},postMessage:function(){}};};
                if(!document.getElementById('__tveasy_adcss')){
                  var st=document.createElement('style');
                  st.id='__tveasy_adcss';
                  st.textContent='[id*="ad-"],[class*="ad-banner"],[class*="popunder"],[class*="adblock-overlay"],.adsbygoogle,ins.adsbygoogle,iframe[src*="doubleclick"],iframe[src*="exoclick"],iframe[src*="adsterra"],iframe[src*="popads"]{display:none!important;pointer-events:none!important;width:0!important;height:0!important;}';
                  (document.head||document.documentElement).appendChild(st);
                }
                if(!window.__tveasyAdTrapInstalled){
                  window.__tveasyAdTrapInstalled=true;
                  document.addEventListener('click',function(e){
                    var el=e.target;
                    while(el&&el!==document.body){
                      if(el.tagName==='A'&&el.target==='_blank'){
                        var href=(el.href||'').toLowerCase();
                        if(/pop|click|bet|1xbet|melbet|track|zone|redirect|ads|adult|cam/.test(href)){
                          e.preventDefault();e.stopPropagation();return false;
                        }
                      }
                      el=el.parentElement;
                    }
                  },true);
                  var cleanTraps=function(){
                    try{
                      var nodes=document.querySelectorAll('div,a,section');
                      for(var i=0;i<nodes.length;i++){
                        var n=nodes[i];
                        var cs=window.getComputedStyle(n);
                        var z=parseInt(cs.zIndex,10)||0;
                        if((cs.position==='fixed'||cs.position==='absolute')&&z>=999){
                          var r=n.getBoundingClientRect();
                          var op=parseFloat(cs.opacity);
                          var isOverlay=r.width>=window.innerWidth*0.65&&r.height>=window.innerHeight*0.65;
                          var hasVideo=n.querySelector('video,iframe');
                          if(isOverlay&&!hasVideo&&(op<=0.08||cs.backgroundColor==='rgba(0, 0, 0, 0)'||cs.cursor==='pointer')){
                            n.parentNode&&n.parentNode.removeChild(n);
                          }
                        }
                      }
                    }catch(err){}
                  };
                  setTimeout(cleanTraps,800);
                  setTimeout(cleanTraps,2500);
                  setInterval(cleanTraps,4000);
                }
              }catch(e){}
            })();
        """.trimIndent()
    }
}
