package com.tveasy.app

import com.tveasy.app.ui.player.TvAudioPolicy
import com.tveasy.app.ui.web.AdBlockEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.Assert.assertTrue
import java.nio.ByteBuffer
import java.nio.ByteOrder

class TvCompatibilityTest {
    @Test fun stereoPassThroughHasExplicitIdentityCoefficients() {
        org.junit.Assert.assertArrayEquals(floatArrayOf(1f, 0f, 0f, 1f), TvAudioPolicy.stereoMatrix(2), 0f)
    }

    @Test fun onlyFailedMainPageOrActiveEmbedTriggersRecovery() {
        val url = "https://player.example/embed/12#player=other"
        val policy = com.tveasy.app.ui.web.PortalDisplayPolicy
        assertTrue(policy.pageFailed(true, null, url))
        assertTrue(policy.pageFailed(false, "https://player.example/embed/12", url))
        assertFalse(policy.pageFailed(false, "https://player.example/embed/1", url))
        assertFalse(policy.pageFailed(false, "https://player.example/ad.js", url))
        assertFalse(policy.pageFailed(false, null, null))
    }

    @Test fun tvRejectsBlankAndBootOnlyPagesButNotCrossOriginFrames() {
        val policy = com.tveasy.app.ui.web.PortalDisplayPolicy
        assertTrue(policy.needsHelp("false", false))
        assertFalse(policy.needsHelp("true", false))
        assertFalse(policy.needsHelp("false", true))
        assertFalse(policy.needsHelp(null, false))
    }

    @Test fun platformAacComesFirstEvenWhenOreoLabelsAllAudioAsSoftware() {
        val codecs = listOf("OMX.vendor.aac", "OMX.google.aac.decoder", "c2.android.aac.decoder", "OMX.vendor.backup")
        assertEquals(listOf(codecs[1], codecs[2], codecs[0], codecs[3]), codecs.sortedBy {
            TvAudioPolicy.decoderRank(it, softwareOnly = true)
        })
    }

    @Test fun arbitraryPagesDoNotEnterThePortalBridge() {
        assertFalse(AdBlockEngine.isDohBridgeTarget("streamer.st.unrelated.example"))
    }

    @Test fun centreDialogueReachesBothSpeakersWithoutClipping() {
        val surround = TvAudioPolicy.stereoMatrix(6)
        assertTrue(surround[4] > 0f && surround[4] == surround[5])
        for (count in 1..8) {
            val matrix = TvAudioPolicy.stereoMatrix(count)
            assertEquals(count * 2, matrix.size)
            for (side in 0..1) {
                val gain = (0 until count).sumOf { matrix[2 * it + side].toDouble() }
                assertTrue(gain in 0.99..1.0001)
            }
        }
    }

    @Test fun pcmCheckRespectsTheActiveRangeAndDoesNotConsumeSamples() {
        val pcm = ByteBuffer.allocate(10).order(ByteOrder.nativeOrder())
        pcm.putShort(0, 1234).putShort(8, 1234)
        pcm.position(2).limit(8)
        assertFalse(TvAudioPolicy.hasSignal(pcm))
        pcm.putShort(6, -700)
        assertTrue(TvAudioPolicy.hasSignal(pcm))
        assertEquals(2, pcm.position())
        assertEquals(8, pcm.limit())
    }
}
