# AuraTV ProGuard / R8 Optimization Rules

# Preserve stack traces and line numbers for crash reporting (Crashlytics)
-keepattributes SourceFile,LineNumberTable
-keepattributes *Annotation*
-keepattributes Signature
-keepattributes InnerClasses,EnclosingMethod

# Room Database
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }
-dontwarn androidx.room.paging.**

# Data Models & Entities
-keep class com.example.data.model.** { *; }
-keep class com.example.data.db.** { *; }

# Moshi & Retrofit
-keepclassmembers class * {
    @com.squareup.moshi.* <fields>;
    @com.squareup.moshi.* <methods>;
}
-keep @com.squareup.moshi.JsonClass class * { *; }
-keep class com.squareup.moshi.** { *; }
-dontwarn com.squareup.moshi.**
-dontwarn okio.**
-dontwarn retrofit2.**

# Coil Image Loading
-keep class coil.** { *; }
-dontwarn coil.**

# Kotlin Coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembers class kotlinx.coroutines.** {
    volatile <fields>;
}

# Android TV / Leanback components
-keep class androidx.tv.** { *; }

# Aura TV Modular Hub & Media3 / SMBJ
-keep class com.soloprono.auratv.feature.ambient.data.** { *; }
-keep class com.hierynomus.smbj.auth.** { *; }
-keep class com.hierynomus.security.jce.** { *; }
-dontwarn com.hierynomus.**
-dontwarn org.bouncycastle.**
-dontwarn javax.naming.**
-dontwarn javax.el.**
-dontwarn java.lang.management.**
