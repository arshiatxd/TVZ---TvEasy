# TvEasy ProGuard rules
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# App models
-keep class com.tveasy.app.model.** { *; }

# Media3 / ExoPlayer
-keep class androidx.media3.** { *; }
-dontwarn androidx.media3.**

# OkHttp & DoH
-dontwarn okhttp3.**
-dontwarn okio.**
-keepnames class okhttp3.internal.publicsuffix.PublicSuffixDatabase

# Coil
-dontwarn coil.**
-keep class coil.util.** { *; }

# LibVLC native JNI bindings
-keep class org.videolan.libvlc.** { *; }
-dontwarn org.videolan.**
