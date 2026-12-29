package com.tveasy.app.ui.web

import java.net.URI
import java.util.Locale

object AdBlockEngine {

    val TRUSTED_PORTAL_HOSTS: Set<String> = hashSetOf(
        "sweetfox.st",
        "ppv.st",
        "api.ppv.st",
        "api.ppv.tj",
        "streamer.st",
        "static.ppvservices.st",
        "image.tmdb.org",
        "player.vidqueen.st",
        "player.vidgold.net",
        "embed.vidrift.net",
        "player.vidmario.net",
        "vidbolt.pro",
        "player.cinezo.live",
        "player.vidcine.net",
        "vidora.ac",
        "vidlink.pro",
        "vidup.to",
        "vsembed.ru",
        "youtube.com",
        "youtube-nocookie.com",
        "s.ytimg.com",
        "i.ytimg.com",
        "cdn.jsdelivr.net",
        "cdnjs.cloudflare.com"
    )

    private val BLOCKED_HOST_SUFFIXES = hashSetOf(
        // Observed streamer.st / PPV ad domains
        "wpnxiswpuyrfn.icu",
        "vbcojhroxkoaf.online",
        // Common popup / malvertising / tracker networks
        "popads.net",
        "popcash.net",
        "propellerads.com",
        "propellerclick.com",
        "exoclick.com",
        "exosrv.com",
        "realsrv.com",
        "doubleclick.net",
        "googlesyndication.com",
        "googleadservices.com",
        "googletagservices.com",
        "adsterra.com",
        "effectivegatecpm.com",
        "highperformanceformat.com",
        "hilltopads.net",
        "clickadu.com",
        "juicyads.com",
        "mgid.com",
        "taboola.com",
        "outbrain.com",
        "histats.com",
        "mc.yandex.ru",
        "adnxs.com",
        "pubmatic.com",
        "rtmark.net",
        "acscdn.com",
        "onclickalgo.com",
        "onclickmax.com",
        "al5sm.com",
        "a-ads.com",
        "tsyndicate.com",
        "trafficjunky.com",
        "trafficfactory.biz",
        "adform.net",
        "adroll.com",
        "zedo.com",
        "revcontent.com",
        "bet365.com",
        "1xbet.com",
        "melbet.com",
        "monetag.com",
        "admaven.com",
        "adcash.com",
        "acint.net",
        "adtng.com",
        "bidgear.com",
        "galaksion.com",
        "richpush.co",
        "evadav.com",
        "pushhouse.net",
        "magsrv.com",
        "exdynsrv.com",
        "twinrdengine.com",
        "dolohen.com",
        "clksite.com",
        "pemsrv.com",
        "syndication.exosrv.com",
        "adxcore.com",
        "popmyads.com",
        "popunder.net",
        "clicksor.com",
        "adskeeper.com",
        "bidvertiser.com",
        "adblade.com",
        "betway.com",
        "mostbet.com",
        "pin-up.bet",
        "parimatch.com",
        "bc.game",
        "stake.com",
        "stripchat.com",
        "chaturbate.com",
        "bongacams.com",
        "cam4.com",
        "livejasmin.com",
        "ero-advertising.com",
        "plugrush.com",
        "trafficstars.com",
        "adspyglass.com",
        "onclkds.com",
        "profitableratecpm.com"
    )

    private val BLOCKED_URL_FRAGMENTS = listOf(
        "/popunder",
        "/popup.js",
        "/pagead/",
        "doubleclick.net/pagead",
        "adsystem.com",
        "pushsdk",
        "click.php?key=",
        "zoneid=",
        "/vast.xml",
        "ima3.js",
        "/adserver",
        "/clicktrack",
        "/bannerad",
        "/adscript",
        "aclib.runpop",
        "pop.js?zone"
    )

    fun isTrustedPortalHost(rawHost: String): Boolean {
        var host = rawHost.trim().lowercase(Locale.ROOT).removePrefix("www.")
        while (host.isNotEmpty()) {
            if (TRUSTED_PORTAL_HOSTS.contains(host)) return true
            val dot = host.indexOf('.')
            if (dot < 0 || dot + 1 >= host.length) break
            host = host.substring(dot + 1)
        }
        return false
    }

    fun shouldBlock(url: String): Boolean {
        if (url.isBlank()) return false
        val lower = url.lowercase(Locale.ROOT)
        if (lower.startsWith("intent://") || lower.startsWith("market://") || lower.startsWith("tg://")) {
            return true
        }
        val host = extractHost(lower)
        if (host.isNotEmpty() && isTrustedPortalHost(host)) {
            return false
        }
        if (host.isNotEmpty() && isHostBlocked(host)) {
            return true
        }
        return BLOCKED_URL_FRAGMENTS.any { lower.contains(it) }
    }

    fun isHostBlocked(rawHost: String): Boolean {
        var host = rawHost.trim().lowercase(Locale.ROOT).removePrefix("www.")
        while (host.isNotEmpty()) {
            if (BLOCKED_HOST_SUFFIXES.contains(host)) return true
            val dot = host.indexOf('.')
            if (dot < 0 || dot + 1 >= host.length) break
            host = host.substring(dot + 1)
        }
        return false
    }

    fun isAllowedNavigation(targetUrl: String, currentHost: String?): Boolean {
        val lower = targetUrl.lowercase(Locale.ROOT)
        if (!lower.startsWith("http://") && !lower.startsWith("https://")) return false
        if (shouldBlock(lower)) return false
        val targetHost = extractHost(lower)
        return targetHost.isNotEmpty()
    }

    fun isDohBridgeTarget(rawHost: String): Boolean {
        if (rawHost.isBlank()) return false
        return !isHostBlocked(rawHost)
    }

    fun extractHost(url: String): String {
        return try {
            URI(url).host?.lowercase(Locale.ROOT).orEmpty()
        } catch (_: Exception) {
            url.substringAfter("://", "").substringBefore('/').substringBefore(':').lowercase(Locale.ROOT)
        }
    }
}
