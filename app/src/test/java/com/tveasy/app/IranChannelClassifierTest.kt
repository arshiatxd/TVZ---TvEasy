package com.tveasy.app

import com.tveasy.app.data.IranChannelClassifier
import com.tveasy.app.model.RawM3uEntry
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IranChannelClassifierTest {

    @Test
    fun classifiesNationalIranChannelsCorrectly() {
        assertTrue(IranChannelClassifier.isNationalIranChannel(RawM3uEntry(tvgId = "IRIB3.ir@SD", name = "IRIB TV3", url = "https://ncdn.telewebion.ir/tv3/live/playlist.m3u8")))
        assertTrue(IranChannelClassifier.isNationalIranChannel(RawM3uEntry(tvgId = "iFilmPersian.ir", name = "iFilm Persian", url = "https://example.com/ifilm.m3u8")))
        assertTrue(IranChannelClassifier.isNationalIranChannel(RawM3uEntry(tvgId = "Nasim.ir", name = "Nasim", url = "https://example.com/nasim.m3u8")))
        assertTrue(IranChannelClassifier.isNationalIranChannel(RawM3uEntry(tvgId = "AbadanTV.ir", name = "Abadan TV", url = "https://ncdn.telewebion.ir/abadan/live/playlist.m3u8")))
        assertTrue(IranChannelClassifier.isNationalIranChannel(RawM3uEntry(tvgId = "Custom.ir", name = "Channel X", url = "https://ncdn.telewebion.ir/x/live/playlist.m3u8")))
    }

    @Test
    fun classifiesSatelliteIranChannelsCorrectly() {
        assertFalse(IranChannelClassifier.isNationalIranChannel(RawM3uEntry(tvgId = "PersianaCinema.fr", name = "Persiana Cinema", url = "https://cinehls.persiana.live/hls/stream.m3u8")))
        assertFalse(IranChannelClassifier.isNationalIranChannel(RawM3uEntry(tvgId = "PersianaSport.fr", name = "Persiana Sport / Fight", url = "https://fighthls.persiana.live/hls/stream.m3u8")))
        assertFalse(IranChannelClassifier.isNationalIranChannel(RawM3uEntry(tvgId = "IranInternational.uk", name = "Iran International", url = "https://hlspackager.akamaized.net/live/DB/IRAN_INTERNATIONAL/HLS/IRAN_INTERNATIONAL.m3u8")))
        assertFalse(IranChannelClassifier.isNationalIranChannel(RawM3uEntry(tvgId = "BBCPersian.uk", name = "BBC Persian", url = "https://example.com/bbc.m3u8")))
        assertFalse(IranChannelClassifier.isNationalIranChannel(RawM3uEntry(tvgId = "4UTV.tr", name = "4U TV", url = "https://hls.4utv.live/hls/stream.m3u8")))
        assertFalse(IranChannelClassifier.isNationalIranChannel(RawM3uEntry(tvgId = "AvangTV.us", name = "Avang TV", url = "https://hls.avang.live/hls/stream.m3u8")))
        assertFalse(IranChannelClassifier.isNationalIranChannel(RawM3uEntry(tvgId = "AfraSeries.ir", name = "Afra Series", url = "https://afrashls.wns.live/hls/stream.m3u8")))
    }
}
