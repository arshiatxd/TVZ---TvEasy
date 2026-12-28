# TvEasy ProGuard rules
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# App models
-keep class com.tveasy.app.model.** { *; }

# Media3 / ExoPlayer & FFmpeg software audio decoder
-keep class androidx.media3.** { *; }
-keep class androidx.media3.decoder.ffmpeg.** { *; }
-keep class org.jellyfin.media3.** { *; }
-dontwarn androidx.media3.**
-dontwarn org.jellyfin.media3.**

# LibVLC native JNI callbacks
-keep class org.videolan.libvlc.** { *; }
-dontwarn org.videolan.libvlc.**

# OkHttp & DoH
-dontwarn okhttp3.**
-dontwarn okio.**
-keepnames class okhttp3.internal.publicsuffix.PublicSuffixDatabase

# Coil
-dontwarn coil.**
-keep class coil.util.** { *; }
