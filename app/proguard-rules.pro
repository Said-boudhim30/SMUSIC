# SMUSIC R8 / ProGuard Optimization & Compatibility Rules
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Kotlin & Serialization Metadata
-keep class kotlin.Metadata { *; }
-dontwarn kotlin.reflect.jvm.internal.**

# Preserve immutable app/owner identity & data models used by Moshi and Room
-keep class com.example.core.AppIdentity { *; }
-keep class com.example.data.** { *; }
-keepclassmembers class com.example.data.** { *; }

# Moshi Kotlin reflection adapter safety
-keepclasseswithmembers class * {
    @com.squareup.moshi.Json <fields>;
}
-keep class com.squareup.moshi.** { *; }

# Room entities, DAOs & generated database implementations
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao class * { *; }

# Media3 ExoPlayer & Background PlaybackService
-keep class com.example.audio.PlaybackService { *; }
-keep class androidx.media3.** { *; }

# Android AudioEffect DSP & Hardware Visualizer
-keep class android.media.audiofx.** { *; }

# Palette & Coroutines
-keep class androidx.palette.** { *; }
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
