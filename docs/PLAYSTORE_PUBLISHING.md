# Google Play Store & Families Policy Publishing Guide

WonderKids is engineered for production distribution on **Google Play** and complies with the **Google Play Families Policy**, **COPPA**, and **Teacher Approved** quality guidelines.

## 1. Google Play Families & COPPA Checklist

- **Age-Appropriate Content (Ages 3–11):** All mini-games and WonderBuddy AI tutor prompts are tailored to early learners with encouraging, kid-safe guardrails.
- **Zero Ads & Zero Trackers:** No ad SDKs, behavioral tracking, or external marketing links are included.
- **Hardened Parent Gate:** Settings, profile management, and parent analytics are protected by a PBKDF2-hashed 4-digit PIN with persisted attempt lockout and an optional grown-up math challenge tab.
- **Local Backup Protection:** `android:allowBackup="false"` and explicit exclusion rules in `backup_rules.xml` and `data_extraction_rules.xml` keep learner and parent data strictly on-device.
- **Least-Privilege Permissions:** Only `INTERNET` and `ACCESS_NETWORK_STATE` are requested for Firebase AI Logic (`WonderBuddy AI`). No camera, microphone, location, or broad media storage permissions are declared.
- **Store Metadata Readiness:**
  - App Title (`WonderKids`) is concise (10 chars, under the 30-char Play Console limit).
  - Custom adaptive launcher icon and mipmap assets included.
  - Play Store feature graphic and compliance vector symbols included.

## 2. Production Release Checklist

1. Store your upload keystore and credentials in GitHub Actions Secrets or Play Console (`KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD`). Never commit `.jks` or `.keystore` files.
2. Confirm `app/google-services.json` is present (`MissingGoogleServicesStrategy.ERROR` enforces this during builds).
3. Run verification checks:
   ```bash
   gradle :app:testDebugUnitTest
   gradle :app:lintDebug
   ```
4. Build the R8-minified, resource-shrunk Android App Bundle (`validateReleaseSigningEnv` runs automatically):
   ```bash
   gradle bundleRelease
   ```
5. Upload `app/build/outputs/bundle/release/app-release.aab` and `mapping.txt` to Google Play Console, complete the **Data Safety** form (confirming zero data sold or shared with third parties), and opt into the **Families / Teacher Approved** review track.
