package com.tveasy.app.ui.player

import java.nio.ByteBuffer

internal object TvAudioPolicy {
    // Before API 29 Media3 classifies *every* audio decoder as software-only.
    // Rank Android codecs by name first, retaining the vendor fallbacks in stable order.
    fun decoderRank(name: String, softwareOnly: Boolean): Int = when {
        name.startsWith("OMX.google.", true) || name.startsWith("c2.android.", true) -> 0
        softwareOnly -> 1
        else -> 2
    }

    // Input-major L/R pairs in Android channel-mask order. Give centre dialogue
    // equal weight on both speakers and leave headroom for the surrounds.
    fun stereoMatrix(channels: Int): FloatArray = when (channels) {
        1 -> floatArrayOf(1f, 1f)
        2 -> floatArrayOf(1f, 0f, 0f, 1f)
        3 -> floatArrayOf(.58f, 0f, 0f, .58f, .42f, .42f)
        4 -> floatArrayOf(.6f, 0f, 0f, .6f, .4f, 0f, 0f, .4f)
        5 -> floatArrayOf(.4f, 0f, 0f, .4f, .32f, .32f, .28f, 0f, 0f, .28f)
        6 -> floatArrayOf(.4f, 0f, 0f, .4f, .3f, .3f, .05f, .05f, .25f, 0f, 0f, .25f)
        7 -> floatArrayOf(.36f, 0f, 0f, .36f, .3f, .3f, .04f, .04f, .1f, .1f, .2f, 0f, 0f, .2f)
        8 -> floatArrayOf(.36f, 0f, 0f, .36f, .3f, .3f, .04f, .04f, .15f, 0f, 0f, .15f, .15f, 0f, 0f, .15f)
        else -> error("Unsupported channel count: $channels")
    }

    // Absolute reads: never consume PCM, store samples or include them in diagnostics.
    fun hasSignal(pcm: ByteBuffer): Boolean {
        var pos = pcm.position()
        while (pos + 1 < pcm.limit()) {
            if (pcm.getShort(pos).toInt() !in -32..32) return true
            pos += 2
        }
        return false
    }
}
