# ==============================================================================
# WonderKids Production R8 / ProGuard Hardening Configuration
# Aligned with OWASP MASVS-L2, OpenSSF Best Practices, and Google Play Policy
# ==============================================================================

# ------------------------------------------------------------------------------
# 1. Optimization & Obfuscation Hardening
# ------------------------------------------------------------------------------
-optimizationpasses 5
-allowaccessmodification
-overloadaggressively
-repackageclasses 'com.example.sec'
-renamesourcefileattribute SourceFile
-keepattributes SourceFile,LineNumberTable,*Annotation*,Signature,InnerClasses,EnclosingMethod

# ------------------------------------------------------------------------------
# 2. Strip Non-Production Logging (PII & Child Data Protection / COPPA)
# ------------------------------------------------------------------------------
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int i(...);
    public static int d(...);
    public static int w(...);
}

# ------------------------------------------------------------------------------
# 3. Kotlin & Coroutines Runtime Preservation
# ------------------------------------------------------------------------------
-keep class kotlin.Metadata { *; }
-dontwarn kotlin.reflect.**
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembers class kotlinx.coroutines.** {
    volatile <fields>;
}

# ------------------------------------------------------------------------------
# 4. Jetpack Compose & Navigation Preservation
# ------------------------------------------------------------------------------
-keep class androidx.compose.runtime.** { *; }
-keep @androidx.compose.runtime.Composable class * { *; }
-keep @androidx.compose.runtime.Stable class * { *; }
-keep @androidx.compose.runtime.Immutable class * { *; }

# ------------------------------------------------------------------------------
# 5. AndroidX Room Database & Local Models (Offline-First Persistence)
# ------------------------------------------------------------------------------
-keep class * extends androidx.room.RoomDatabase
-keep class * extends androidx.room.migration.Migration
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }
-keep class com.example.data.model.** { *; }
-keep class com.example.data.local.** { *; }
-dontwarn androidx.room.paging.**

# ------------------------------------------------------------------------------
# 6. Parent Gate, PIN Hashing & Child Safety Controls
# ------------------------------------------------------------------------------
-keep class com.example.ui.components.ParentGateDialogKt { *; }
-keep class com.example.security.** { *; }
-keep class com.example.ai.AppCheckHelperKt { *; }

# ------------------------------------------------------------------------------
# 7. Firebase AI Logic, App Check & reCAPTCHA Attestation
# ------------------------------------------------------------------------------
-keep class com.google.firebase.ai.** { *; }
-keep class com.google.firebase.appcheck.** { *; }
-keep class com.google.android.recaptcha.** { *; }
-keep class kotlinx.serialization.** { *; }
-keepattributes RuntimeVisibleAnnotations,RuntimeInvisibleAnnotations

# ------------------------------------------------------------------------------
# 8. Moshi, Retrofit & OkHttp Serialization Rules
# ------------------------------------------------------------------------------
-keep @com.squareup.moshi.JsonClass class * { *; }
-keepclassmembers class * {
    @com.squareup.moshi.Json <fields>;
}
-keepclasseswithmembers class * {
    @retrofit2.http.* <methods>;
}
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
