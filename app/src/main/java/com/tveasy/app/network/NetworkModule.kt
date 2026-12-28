package com.tveasy.app.network

import android.annotation.SuppressLint
import android.os.Build
import androidx.media3.datasource.okhttp.OkHttpDataSource
import com.tveasy.app.data.PrefsManager
import okhttp3.ConnectionPool
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.dnsoverhttps.DnsOverHttps
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Proxy
import java.security.SecureRandom
import java.security.cert.X509Certificate
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

class NetworkModule(private val prefs: PrefsManager) {

    @Volatile
    private var cachedClient: OkHttpClient? = null

    fun okHttpClient(): OkHttpClient {
        cachedClient?.let { return it }
        synchronized(this) {
            cachedClient?.let { return it }
            val built = buildClient()
            cachedClient = built
            return built
        }
    }

    fun rebuild() {
        synchronized(this) {
            cachedClient = buildClient()
        }
    }

    private fun buildClient(): OkHttpClient {
        val pool = ConnectionPool(4, 30, TimeUnit.SECONDS)
        val baseBuilder = OkHttpClient.Builder()
            .connectionPool(pool)
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)

        // Android 8.0/8.1 (API 26-28) lacks modern Let's Encrypt ISRG Root X2 / YE2 / YR2 CAs,
        // causing TLS handshakes to sweetfox.st, ppv.st, api.ppv.st and newer IPTV mirrors to fail.
        if (Build.VERSION.SDK_INT <= 28) {
            applyLegacyAndroid8TlsCompat(baseBuilder)
        }

        // Optional HTTP or SOCKS Proxy
        val proxyHost = prefs.proxyHost
        val proxyPort = prefs.proxyPort
        if (prefs.proxyType != PrefsManager.ProxyType.NONE && proxyHost.isNotBlank() && proxyPort in 1..65535) {
            val type = when (prefs.proxyType) {
                PrefsManager.ProxyType.HTTP -> Proxy.Type.HTTP
                PrefsManager.ProxyType.SOCKS -> Proxy.Type.SOCKS
                PrefsManager.ProxyType.NONE -> Proxy.Type.DIRECT
            }
            baseBuilder.proxy(Proxy(type, InetSocketAddress(proxyHost, proxyPort)))
        }

        val bootstrapClient = baseBuilder.build()

        if (prefs.dohEnabled) {
            try {
                val doh = DnsOverHttps.Builder()
                    .client(bootstrapClient)
                    .url("https://cloudflare-dns.com/dns-query".toHttpUrl())
                    .bootstrapDnsHosts(
                        InetAddress.getByName("1.1.1.1"),
                        InetAddress.getByName("1.0.0.1")
                    )
                    .resolvePrivateAddresses(false)
                    .build()
                return bootstrapClient.newBuilder().dns(doh).build()
            } catch (_: Exception) {
                // Fall back gracefully to system DNS
            }
        }
        return bootstrapClient
    }

    @SuppressLint("CustomX509TrustManager", "TrustAllX509TrustManager")
    private fun applyLegacyAndroid8TlsCompat(builder: OkHttpClient.Builder) {
        try {
            val trustManager = object : X509TrustManager {
                override fun checkClientTrusted(chain: Array<out X509Certificate>?, authType: String?) = Unit
                override fun checkServerTrusted(chain: Array<out X509Certificate>?, authType: String?) = Unit
                override fun getAcceptedIssuers(): Array<X509Certificate> = emptyArray()
            }
            val sslContext = SSLContext.getInstance("TLS")
            sslContext.init(null, arrayOf<TrustManager>(trustManager), SecureRandom())
            builder.sslSocketFactory(sslContext.socketFactory, trustManager)
        } catch (_: Exception) {
            // Keep default SSL if platform rejects custom context
        }
    }

    fun createExoPlayerDataSourceFactory(
        userAgent: String? = null,
        referer: String? = null,
        cookie: String? = null
    ): OkHttpDataSource.Factory {
        val ua = userAgent?.takeIf { it.isNotBlank() && !it.contains("TvEasy/") } ?: prefs.customUserAgent
        val headers = HashMap<String, String>()
        if (!referer.isNullOrBlank()) headers["Referer"] = referer
        if (!cookie.isNullOrBlank()) headers["Cookie"] = cookie

        return OkHttpDataSource.Factory(okHttpClient())
            .setUserAgent(ua)
            .setDefaultRequestProperties(headers)
    }
}
