package com.tveasy.app.ui.player

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.MimeTypes
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.audio.AudioCapabilities
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.exoplayer.audio.DefaultAudioSink
import androidx.media3.exoplayer.mediacodec.MediaCodecInfo
import androidx.media3.exoplayer.mediacodec.MediaCodecSelector

@OptIn(UnstableApi::class)
class TvSafeRenderersFactory(
    context: Context,
    private val mode: Mode
) : DefaultRenderersFactory(context) {

    enum class Mode {
        FFMPEG_PCM,
        SOFTWARE_CODEC_PCM,
        DEFAULT
    }

    init {
        setEnableDecoderFallback(true)
        when (mode) {
            Mode.FFMPEG_PCM -> {
                setExtensionRendererMode(EXTENSION_RENDERER_MODE_PREFER)
                setMediaCodecSelector(SoftwareAudioFirstSelector)
            }
            Mode.SOFTWARE_CODEC_PCM -> {
                setExtensionRendererMode(EXTENSION_RENDERER_MODE_OFF)
                setMediaCodecSelector(SoftwareAudioFirstSelector)
            }
            Mode.DEFAULT -> {
                setExtensionRendererMode(EXTENSION_RENDERER_MODE_ON)
            }
        }
    }

    @Suppress("DEPRECATION")
    override fun buildAudioSink(
        context: Context,
        enableFloatOutput: Boolean,
        enableAudioTrackPlaybackParams: Boolean
    ): AudioSink? {
        if (mode == Mode.FFMPEG_PCM || mode == Mode.SOFTWARE_CODEC_PCM) {
            return DefaultAudioSink.Builder(context)
                .setAudioCapabilities(AudioCapabilities.DEFAULT_AUDIO_CAPABILITIES)
                .setEnableFloatOutput(false)
                .setEnableAudioTrackPlaybackParams(false)
                .build()
        }
        return super.buildAudioSink(context, enableFloatOutput, enableAudioTrackPlaybackParams)
    }

    private object SoftwareAudioFirstSelector : MediaCodecSelector {
        override fun getDecoderInfos(
            mimeType: String,
            requiresSecureDecoder: Boolean,
            requiresTunnelingDecoder: Boolean
        ): MutableList<MediaCodecInfo> {
            val decoders = MediaCodecSelector.DEFAULT.getDecoderInfos(
                mimeType,
                requiresSecureDecoder,
                requiresTunnelingDecoder
            )
            if (!MimeTypes.isAudio(mimeType) || decoders.size <= 1) {
                return decoders
            }
            return decoders.sortedBy { info ->
                val isSw = info.softwareOnly ||
                    info.name.startsWith("OMX.google.", ignoreCase = true) ||
                    info.name.startsWith("c2.android.", ignoreCase = true)
                if (isSw) 0 else 1
            }.toMutableList()
        }
    }
}
