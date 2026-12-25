# ProGuard & R8 Security Guide

WonderKids enables **R8** minification and resource shrinking (`isMinifyEnabled = true`, `isShrinkResources = true`) in release builds alongside custom rules in [`app/proguard-rules.pro`](../app/proguard-rules.pro).

## Key Hardening Measures

| Control | Directive | Security Purpose |
|---|---|---|
| **Package Flattening** | `-repackageclasses 'com.example.sec'` | Hides internal domain/package structure during static reverse-engineering |
| **Aggressive Overloading** | `-overloadaggressively` | Reuses short identifier names across unrelated types/methods |
| **Multi-Pass Optimization** | `-optimizationpasses 5` | Eliminates dead branches, dev helpers, and unused metadata |
| **Source File Masking** | `-renamesourcefileattribute SourceFile` | Scrubs original Kotlin filenames while keeping line numbers for Play Console crash symbolication |
| **Release Log Stripping** | `-assumenosideeffects class android.util.Log` | Removes `Log.v`, `Log.d`, `Log.i`, and `Log.w` calls in release bytecode so sensitive payloads never appear in device logs |
| **Release-Safe Logger** | `SecureLogger` (`com.example.security.SecureLogger`) | Gates non-error logs on `BuildConfig.DEBUG` and omits stack traces in release |

## Framework Preservation

- **Jetpack Compose:** Retains `@Composable`, `@Stable`, and `@Immutable` metadata for runtime stability.
- **AndroidX Room:** Preserves `@Entity` models, `@Dao` interfaces, `Migration` subclasses (`MIGRATION_1_2`, `MIGRATION_2_3`), and generated `AppDatabase_Impl` classes.
- **Parent Security Controls:** Retains `com.example.security.**` (`PinHasher`, `SecureLogger`) and `ParentGateDialogKt`.
- **Firebase AI Logic & App Check:** Keeps serialization types (`com.google.firebase.ai.**`, `kotlinx.serialization.**`) and `RecaptchaAppCheckProviderFactory` attestation hooks intact.
- **Moshi & Retrofit:** Retains `@JsonClass` / `@Json` field mappings and HTTP service interface annotations.

## Verification

```bash
gradle :app:testDebugUnitTest
gradle :app:lintDebug
# Requires KEYSTORE_PATH, STORE_PASSWORD, and KEY_PASSWORD environment variables
gradle bundleRelease
```

Upload the generated `mapping.txt` from `app/build/outputs/mapping/release/` to **Google Play Console** for de-obfuscated ANR and crash reporting.
