# Software Security Framework (SSF) & Supply Chain Security

WonderKids adheres to **OpenSSF Best Practices**, **SLSA Level 3** provenance principles, and **OWASP MASVS-L2** mobile security controls designed for children's educational software.

## 1. Zero Hardcoded Secrets & AI Attestation

- **No Client API Keys:** WonderKids never embeds `GEMINI_API_KEY`, Stripe secret keys, or third-party credentials in source files, Gradle scripts, or `metadata.json`.
- **Firebase App Check:** All WonderBuddy AI calls (`Firebase.ai`) are protected by **Firebase App Check** (`DebugAppCheckProviderFactory` in debug, `RecaptchaAppCheckProviderFactory` in release).
- **Strict Firebase Config Validation:** `MissingGoogleServicesStrategy.ERROR` fails builds immediately if `app/google-services.json` is absent.

## 2. Local Data Protection & Parent Gate Security

- **Cloud Backup Disabled:** `android:allowBackup="false"` is set in `AndroidManifest.xml`, and both `backup_rules.xml` and `data_extraction_rules.xml` explicitly exclude all local domains (`root`, `file`, `database`, `sharedpref`, `external`) from cloud backup and device transfer.
- **Salted PBKDF2 Parent PIN Hashing:** `PinHasher` hashes parent PINs with `PBKDF2WithHmacSHA256` (120,000 iterations, 16-byte `SecureRandom` salt) and verifies with constant-time comparison (`MessageDigest.isEqual`). Legacy plaintext PINs are upgraded automatically on startup.
- **Persisted PIN Lockout:** Failed Parent Gate attempts (PIN and optional Math Gate) are persisted in Room (`failedPinAttempts`, `pinLockoutUntilEpochMs`). Exceeding the parent-configured threshold (3, 5, or 10 tries) locks access for the configured cooldown (30s, 60s, or 5m).
- **No Default Bypass:** Hardcoded fallback PIN bypasses have been removed. Changing the PIN requires confirming the current PIN first.
- **Explicit Room Migrations:** `fallbackToDestructiveMigration()` is replaced with explicit `MIGRATION_1_2` and `MIGRATION_2_3` upgrades and `exportSchema = true` (`app/schemas/`).

## 3. Release Build, Logging & Signing Hygiene

- **R8 & Resource Shrinking:** `isMinifyEnabled = true` and `isShrinkResources = true` are enabled for release builds.
- **Release-Only Logging Safety:** `SecureLogger` and ProGuard `-assumenosideeffects` prevent `v/d/i/w` debug logging in production builds.
- **CI Signing Validation:** `validateReleaseSigningEnv` fails `assembleRelease` and `bundleRelease` early if `KEYSTORE_PATH`, `STORE_PASSWORD`, or `KEY_PASSWORD` are unset or missing. `.gitignore` blocks `*.jks` and `*.keystore` files, and `.github/workflows/android-ci.yml` verifies tests, lint, config presence, and keystore hygiene.
- **Least-Privilege Permissions:** Only normal install-time permissions (`INTERNET` and `ACCESS_NETWORK_STATE`) are declared in `AndroidManifest.xml`.
