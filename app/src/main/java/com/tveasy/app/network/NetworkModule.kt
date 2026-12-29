package com.tveasy.app.network

import android.annotation.SuppressLint
import android.os.Build
import androidx.media3.datasource.okhttp.OkHttpDataSource
import com.tveasy.app.data.PrefsManager
import okhttp3.ConnectionPool
import okhttp3.Dns
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.dnsoverhttps.DnsOverHttps
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Proxy
import java.net.UnknownHostException
import java.security.SecureRandom
import java.security.cert.X509Certificate
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

class SmartFallbackDns(
    private val systemDns: Dns,
    private val dohDns: Dns?,
    private val nowMs: () -> Long = { System.currentTimeMillis() }
) : Dns {

    private val cache = ConcurrentHashMap<String, Pair<List<InetAddress>, Long>>()

    override fun lookup(hostname: String): List<InetAddress> {
        val cleanHost = hostname.trim().lowercase(Locale.ROOT)
        if (cleanHost.isEmpty()) throw UnknownHostException("Empty hostname")

        val now = nowMs()
        cache[cleanHost]?.let { (addrs, expiresAt) ->
            if (now < expiresAt && addrs.isNotEmpty()) return addrs
        }

        val resolved = if (dohDns != null) {
            if (shouldForceDoh(cleanHost)) {
                resolveWithFallback(primary = dohDns, secondary = systemDns, host = cleanHost, rejectSinkholeFromPrimary = false)
            } else {
                resolveWithFallback(primary = systemDns, secondary = dohDns, host = cleanHost, rejectSinkholeFromPrimary = true)
            }
        } else {
            systemDns.lookup(cleanHost)
        }

        if (resolved.isNotEmpty()) {
            if (cache.size >= MAX_CACHE_ENTRIES) {
                cache.entries.removeIf { now >= it.value.second }
                if (cache.size >= MAX_CACHE_ENTRIES) cache.clear()
            }
            cache[cleanHost] = resolved to (now + CACHE_TTL_MS)
        }
        return resolved
    }

    private fun resolveWithFallback(
        primary: Dns,
        secondary: Dns,
        host: String,
        rejectSinkholeFromPrimary: Boolean
    ): List<InetAddress> {
        var primaryError: UnknownHostException? = null
        val primaryResult = try {
            val addrs = primary.lookup(host)
            if (addrs.isNotEmpty() && (!rejectSinkholeFromPrimary || addrs.none { isSinkholeIp(it.hostAddress) })) {
                return addrs
            }
            addrs
        } catch (e: UnknownHostException) {
            primaryError = e
            emptyList()
        }

        return try {
            val fallback = secondary.lookup(host)
            if (fallback.isNotEmpty()) fallback else primaryResult
        } catch (e: UnknownHostException) {
            if (primaryResult.isNotEmpty()) primaryResult else throw (primaryError ?: e)
        }
    }

    companion object {
        private const val CACHE_TTL_MS = 5L * 60L * 1000L
        private const val MAX_CACHE_ENTRIES = 256

        val FORCE_DOH_SUFFIXES: Set<String> = hashSetOf(
            "sweetfox.st",
            "ppv.st",
            "ppv.tj",
            "streamer.st",
            "ppvservices.st",
            "vidqueen.st",
            "vidgold.net",
            "vidrift.net",
            "cinezo.live",
            "vidcine.net",
            "vidmario.net",
            "vidbolt.pro",
            "vidora.ac",
            "vidlink.pro",
            "vidup.to",
            "vsembed.ru",
            "bbci.co.uk",
            "akamaized.net",
            "cloudfront.net",
            "cdn77.org",
            "livetvstream.co.uk",
            "playstop.me",
            "adabmedia.com",
            "wns.live",
            "persiana.live",
            "mbcpersia.live",
            "edgenextcdn.net",
            "onetv.app"
        )

        val SINKHOLE_IPS: Set<String> = hashSetOf(
            "0.0.0.0",
            "127.0.0.1",
            "::1",
            "0:0:0:0:0:0:0:1",
            "195.175.254.2", // Turk Telekom DNS block sinkhole
            "10.10.34.34",   // Iran TIC/ISP censorship sinkhole
            "10.10.34.35",
            "10.10.34.36"
        )

        fun isSinkholeIp(hostAddress: String?): Boolean {
            if (hostAddress.isNullOrBlank()) return true
            val normalized = hostAddress.trim().lowercase(Locale.ROOT)
            return SINKHOLE_IPS.contains(normalized) || normalized.startsWith("10.10.34.")
        }

        fun shouldForceDoh(hostname: String): Boolean {
            var host = hostname.trim().lowercase(Locale.ROOT).removePrefix("www.")
            while (host.isNotEmpty()) {
                if (FORCE_DOH_SUFFIXES.contains(host)) return true
                val dot = host.indexOf('.')
                if (dot < 0 || dot + 1 >= host.length) break
                host = host.substring(dot + 1)
            }
            return false
        }
    }
}

class NetworkModule(private val prefs: PrefsManager) {

    @Volatile
    private var cachedClient: OkHttpClient? = null

    @Volatile
    private var cachedWebProxyClient: OkHttpClient? = null

    fun okHttpClient(): OkHttpClient {
        cachedClient?.let { return it }
        synchronized(this) {
            cachedClient?.let { return it }
            val built = buildClient()
            cachedClient = built
            return built
        }
    }

    fun okHttpClientForWebProxy(): OkHttpClient {
        cachedWebProxyClient?.let { return it }
        synchronized(this) {
            cachedWebProxyClient?.let { return it }
            val base = okHttpClient()
            val built = base.newBuilder()
                .connectTimeout(12, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .writeTimeout(12, TimeUnit.SECONDS)
                .build()
            cachedWebProxyClient = built
            return built
        }
    }

    fun rebuild() {
        synchronized(this) {
            cachedClient = buildClient()
            cachedWebProxyClient = null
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
                val providers = mutableListOf<Dns>()
                runCatching {
                    providers.add(
                        DnsOverHttps.Builder()
                            .client(bootstrapClient)
                            .url("https://cloudflare-dns.com/dns-query".toHttpUrl())
                            .bootstrapDnsHosts(
                                InetAddress.getByName("1.1.1.1"),
                                InetAddress.getByName("1.0.0.1")
                            )
                            .resolvePrivateAddresses(false)
                            .build()
                    )
                }
                runCatching {
                    providers.add(
                        DnsOverHttps.Builder()
                            .client(bootstrapClient)
                            .url("https://dns.google/dns-query".toHttpUrl())
                            .bootstrapDnsHosts(
                                InetAddress.getByName("8.8.8.8"),
                                InetAddress.getByName("8.8.4.4")
                            )
                            .resolvePrivateAddresses(false)
                            .build()
                    )
                }
                runCatching {
                    providers.add(
                        DnsOverHttps.Builder()
                            .client(bootstrapClient)
                            .url("https://dns.quad9.net/dns-query".toHttpUrl())
                            .bootstrapDnsHosts(
                                InetAddress.getByName("9.9.9.9"),
                                InetAddress.getByName("149.112.112.112")
                            )
                            .resolvePrivateAddresses(false)
                            .build()
                    )
                }
                if (providers.isNotEmpty()) {
                    val chainedDoh = object : Dns {
                        override fun lookup(hostname: String): List<InetAddress> {
                            var lastErr: UnknownHostException? = null
                            for (provider in providers) {
                                try {
                                    val res = provider.lookup(hostname)
                                    if (res.isNotEmpty() && res.none { SmartFallbackDns.isSinkholeIp(it.hostAddress) }) {
                                        return res
                                    }
                                } catch (e: UnknownHostException) {
                                    lastErr = e
                                } catch (_: Exception) {
                                    // Try next DoH provider if current one is unreachable/filtered
                                }
                            }
                            throw (lastErr ?: UnknownHostException("All DoH providers failed for $hostname"))
                        }
                    }
                    return bootstrapClient.newBuilder()
                        .dns(SmartFallbackDns(Dns.SYSTEM, chainedDoh))
                        .build()
                }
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
        if (!referer.isNullOrBlank()) {
            headers["Referer"] = referer
            try {
                val uri = java.net.URI(referer)
                if (!uri.scheme.isNullOrBlank() && !uri.host.isNullOrBlank()) {
                    val portPart = if (uri.port > 0 && uri.port != 80 && uri.port != 443) ":${uri.port}" else ""
                    headers["Origin"] = "${uri.scheme}://${uri.host}$portPart"
                }
            } catch (_: Exception) {
                // Leave Origin unset if referer is malformed
            }
        }
        if (!cookie.isNullOrBlank()) headers["Cookie"] = cookie

        return OkHttpDataSource.Factory(okHttpClient())
            .setUserAgent(ua)
            .setDefaultRequestProperties(headers)
    }
}
