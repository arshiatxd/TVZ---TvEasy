package com.tveasy.app

import com.tveasy.app.network.SmartFallbackDns
import okhttp3.Dns
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.InetAddress
import java.net.UnknownHostException

class SmartFallbackDnsTest {

    @Test
    fun detectsSinkholeAndForceDohHosts() {
        assertTrue(SmartFallbackDns.isSinkholeIp("0.0.0.0"))
        assertTrue(SmartFallbackDns.isSinkholeIp("127.0.0.1"))
        assertTrue(SmartFallbackDns.isSinkholeIp("::1"))
        assertTrue(SmartFallbackDns.isSinkholeIp("195.175.254.2"))
        assertTrue(SmartFallbackDns.isSinkholeIp("10.10.34.34"))
        assertTrue(SmartFallbackDns.isSinkholeIp("10.10.34.35"))
        assertTrue(SmartFallbackDns.isSinkholeIp("10.10.34.36"))
        assertTrue(SmartFallbackDns.isSinkholeIp("10.10.34.99"))
        assertFalse(SmartFallbackDns.isSinkholeIp("104.21.55.12"))

        assertTrue(SmartFallbackDns.shouldForceDoh("sweetfox.st"))
        assertTrue(SmartFallbackDns.shouldForceDoh("www.ppv.st"))
        assertTrue(SmartFallbackDns.shouldForceDoh("api.ppv.st"))
        assertTrue(SmartFallbackDns.shouldForceDoh("streamer.st"))
        assertTrue(SmartFallbackDns.shouldForceDoh("player.vidqueen.st"))
        assertTrue(SmartFallbackDns.shouldForceDoh("vs-hls-pushb-ww.live.cf.md.bbci.co.uk"))
        assertTrue(SmartFallbackDns.shouldForceDoh("vs-hls-pushb-ww-live.akamaized.net"))
        assertTrue(SmartFallbackDns.shouldForceDoh("live.livetvstream.co.uk"))
        assertFalse(SmartFallbackDns.shouldForceDoh("live-cdn.example.org"))
    }

    @Test
    fun fallsBackToDohOnSinkholeOrUnknownHost() {
        val goodIp = InetAddress.getByAddress("live.example.org", byteArrayOf(104, 21, 55, 12))
        val sinkholeIp = InetAddress.getByAddress("blocked.example.org", byteArrayOf(195.toByte(), 175.toByte(), 254.toByte(), 2))

        var dohCalls = 0
        val systemDns = object : Dns {
            override fun lookup(hostname: String): List<InetAddress> = when (hostname) {
                "blocked.example.org" -> listOf(sinkholeIp)
                "missing.example.org" -> throw UnknownHostException(hostname)
                else -> listOf(goodIp)
            }
        }
        val dohDns = object : Dns {
            override fun lookup(hostname: String): List<InetAddress> {
                dohCalls++
                return listOf(goodIp)
            }
        }

        val dns = SmartFallbackDns(systemDns, dohDns)

        // Normal host uses fast system DNS without hitting DoH
        assertEquals(listOf(goodIp), dns.lookup("live.example.org"))
        assertEquals(0, dohCalls)

        // Sinkhole IP falls back to DoH
        assertEquals(listOf(goodIp), dns.lookup("blocked.example.org"))
        assertEquals(1, dohCalls)

        // UnknownHostException falls back to DoH
        assertEquals(listOf(goodIp), dns.lookup("missing.example.org"))
        assertEquals(2, dohCalls)

        // Force-DoH host queries DoH directly first
        assertEquals(listOf(goodIp), dns.lookup("streamer.st"))
        assertEquals(3, dohCalls)

        // Cached host does not re-query DoH
        assertEquals(listOf(goodIp), dns.lookup("streamer.st"))
        assertEquals(3, dohCalls)
    }
}
