package com.tveasy.app.ui.web

import android.content.Context
import android.webkit.WebView

object WebViewCompatHelper {

    fun parseMajorVersion(versionName: String?): Int {
        if (versionName.isNullOrBlank()) return -1
        val leading = versionName.trim().takeWhile { it.isDigit() }
        return leading.toIntOrNull() ?: -1
    }

    fun getWebViewMajorVersion(context: Context): Int {
        return try {
            val pkg = WebView.getCurrentWebViewPackage()
            parseMajorVersion(pkg?.versionName)
        } catch (_: Exception) {
            -1
        }
    }

    fun getWebViewVersionString(context: Context): String {
        return try {
            WebView.getCurrentWebViewPackage()?.versionName?.takeIf { it.isNotBlank() } ?: "unknown"
        } catch (_: Exception) {
            "unknown"
        }
    }

    fun isLegacyWebView(context: Context): Boolean {
        val major = getWebViewMajorVersion(context)
        return major in 1..79
    }
}
