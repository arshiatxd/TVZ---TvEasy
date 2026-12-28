package com.tveasy.app

import com.tveasy.app.data.ChannelAggregator
import com.tveasy.app.data.ChannelPriorityRanker
import com.tveasy.app.model.RawM3uEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChannelPriorityRankerTest {

    @Test
    fun ranksIranAndTurkeyTopChannelsBeforeObscureRegionalChannels() {
        val irEntries = listOf(
            RawM3uEntry(tvgId = "ZanjanTV.ir", name = "Zanjan TV", url = "https://ex/zanjan.m3u8"),
            RawM3uEntry(tvgId = "BoushehrTV.ir", name = "Boushehr TV", url = "https://ex/boushehr.m3u8"),
            RawM3uEntry(tvgId = "IRIB3.ir@SD", name = "IRIB 3", url = "https://ex/tv3.m3u8"),
            RawM3uEntry(tvgId = "Nasim.ir@SD", name = "IRIB Nasim", url = "https://ex/nasim.m3u8"),
            RawM3uEntry(tvgId = "IRIB1.ir@SD", name = "IRIB 1", url = "https://ex/tv1.m3u8")
        )
        val sortedIr = ChannelAggregator.aggregate(irEntries, "IR")
        assertEquals("IRIB 1", sortedIr[0].name)
        assertEquals("IRIB 3", sortedIr[1].name)
        assertEquals("IRIB Nasim", sortedIr[2].name)
        assertTrue(ChannelPriorityRanker.rank("IR", "boushehrtv", "Boushehr TV") == ChannelPriorityRanker.UNRANKED)

        val satEntries = listOf(
            RawM3uEntry(tvgId = "ZedTV.ir", name = "Zed TV", url = "https://ex/zed.m3u8"),
            RawM3uEntry(tvgId = "PersianaSport.fr", name = "Persiana Sport / Fight", url = "https://ex/ps.m3u8"),
            RawM3uEntry(tvgId = "IranInternational.uk", name = "Iran International", url = "https://ex/ii.m3u8"),
            RawM3uEntry(tvgId = "PersianaCinema.fr", name = "Persiana Cinema", url = "https://ex/pc.m3u8")
        )
        val sortedSat = ChannelAggregator.aggregate(satEntries, "IR_SAT")
        assertEquals("Iran International", sortedSat[0].name)
        assertEquals("Persiana Cinema", sortedSat[1].name)
        assertEquals("Persiana Sport / Fight", sortedSat[2].name)
        assertEquals("Zed TV", sortedSat[3].name)

        val trEntries = listOf(
            RawM3uEntry(tvgId = "AksuTV.tr", name = "Aksu TV", url = "https://ex/aksu.m3u8"),
            RawM3uEntry(tvgId = "ShowTV.tr", name = "Show TV", url = "https://ex/show.m3u8"),
            RawM3uEntry(tvgId = "TRT1.tr", name = "TRT 1", url = "https://ex/trt1.m3u8"),
            RawM3uEntry(tvgId = "KanalD.tr", name = "Kanal D", url = "https://ex/kanald.m3u8")
        )
        val sortedTr = ChannelAggregator.aggregate(trEntries, "TR")
        assertEquals("TRT 1", sortedTr[0].name)
        assertEquals("Kanal D", sortedTr[1].name)
        assertEquals("Show TV", sortedTr[2].name)
        assertEquals("Aksu TV", sortedTr[3].name)
    }

    @Test
    fun avoidsShortAliasFalsePositives() {
        assertEquals(ChannelPriorityRanker.UNRANKED, ChannelPriorityRanker.rank("TR", "nowhere", "Nowhere TV"))
        assertEquals(ChannelPriorityRanker.UNRANKED, ChannelPriorityRanker.rank("TR", "atvmusic", "ATV Music"))
    }
}
