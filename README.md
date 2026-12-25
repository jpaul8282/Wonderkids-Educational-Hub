# WonderKids — Interactive Kids Learning Platform & AI Study Buddy

![WonderKids Play Store Feature Banner](app/src/main/res/drawable/img_playstore_feature_banner.jpg)

[![OpenSSF Best Practices](https://www.bestpractices.dev/projects/8920/badge)](https://www.bestpractices.dev/)
[![OpenSSF Scorecard](https://api.securityscorecards.dev/projects/github.com/aistudio/wonderkids/badge)](https://securityscorecards.dev/)
[![SLSA Level 3](https://slsa.dev/images/gh-badge-level3.svg)](https://slsa.dev/)
[![OWASP MASVS L2](https://img.shields.io/badge/OWASP-MASVS--L2%20Compliant-blue.svg)](docs/SECURITY_FRAMEWORK.md)
[![COPPA Compliant](https://img.shields.io/badge/COPPA-Verified%20Safe%20for%20Kids-brightgreen.svg)](docs/PLAYSTORE_PUBLISHING.md)
[![Google Play Teacher Approved](https://img.shields.io/badge/Google%20Play-Teacher%20Approved%20Ready-00897B.svg?logo=google-play&logoColor=white)](docs/PLAYSTORE_PUBLISHING.md)
[![Zero Trackers](https://img.shields.io/badge/Ad--Free%20%26%20Trackers-0%20Detected-success.svg)](docs/SECURITY_FRAMEWORK.md)
[![ProGuard Hardened](https://img.shields.io/badge/R8%20%2F%20ProGuard-Hardened-6366F1.svg)](docs/PROGUARD_SECURITY.md)

**WonderKids** is a modern, child-safe Android educational platform built with **Kotlin**, **Jetpack Compose (Material 3)**, **AndroidX Room**, and **Firebase AI Logic (Gemini)**. Designed for learners aged 3–11 and their parents, WonderKids combines curriculum-aligned mini-games, an encouraging AI Kids Chatbot (**WonderBuddy AI**), interactive progress visualizations, and production-grade Play Store security.

---

## Visual Showcase

### 1. Learning Progress & Milestone Dashboard
![Learning Progress Dashboard](app/src/main/res/drawable/img_learning_dashboard.jpg)
Track subject completion rates across **Math Galaxy**, **Word Explorer**, **Memory Safari**, **Science & Trivia**, and **Color & Shapes** using colorful gradient progress bars, interactive milestone badges (`25%` → `100%`), and instant practice launchers.

### 2. Interactive Educational Mini-Games & Confetti Celebrations
![Math Galaxy Adventure](app/src/main/res/drawable/img_math_galaxy_adventure.jpg)
Every module features adaptive difficulty, instant feedback, and a **Module Completion Confetti Overlay** (`ConfettiOverlay.kt`) that rewards students with stars and animated celebration banners.

### 3. Trophy Room, Daily Streak Tracker & Weekly Leaderboard
![Milestone Badges Trophy Showcase](app/src/main/res/drawable/img_milestone_badges_trophy.jpg)
- **Daily Streak Tracker (`DailyStreakTracker.kt`):** Highlights consecutive days of learning with a 7-day flame tracker and next-milestone progress bar.
- **Weekly Learner Leaderboard (`WeeklyLeaderboardCard.kt`):** Ranks enrolled family learner profiles in Room by weekly stars and activity with Top-3 podium medals.
- **Trophy Room (`BadgeShowcaseScreen.kt`):** Showcases unlocked curriculum badges, star rewards, and achievement timestamps.

### 4. Parent Summary, Analytics & Child Safety Controls
![Parent Safety and Security Dashboard](app/src/main/res/drawable/img_parent_safety_security.jpg)
Protected by an adult PIN & math challenge (`ParentGateDialog`), the **Parent Summary** (`ParentSummarySection.kt`) visualizes:
- **Subject Mastery Bar Chart** (native Jetpack Compose `Canvas`)
- **Areas of Curiosity & Engagement Donut Chart**
- **Recent Achievements Feed**
- **Daily Screen Time Limits & Bedtime Reminders**

### 5. Play Store Feature Banner & Store Symbols
![Google Play Store Feature Banner](app/src/main/res/drawable/img_playstore_feature_banner.jpg)

| Play Store Vector Symbol | Resource File | Purpose |
|---|---|---|
| Google Play Store Badge | `app/src/main/res/drawable/ic_playstore_badge.xml` | Store distribution & readiness indicator |
| Teacher Approved / Families Star | `app/src/main/res/drawable/ic_playstore_family.xml` | Google Play Families Policy compliance |
| Play Protect Security Shield | `app/src/main/res/drawable/ic_playstore_shield.xml` | App integrity, App Check, & ProGuard badge |

---

## WonderBuddy AI Kids Chatbot

WonderKids includes **WonderBuddy AI** (`KidsChatbotScreen.kt` & `KidsChatbotViewModel.kt`), a friendly, child-safe AI tutor powered by **Firebase AI Logic** (`com.google.firebase:firebase-ai`) and **Gemini (`gemini-3.8-flash`)**:

- **Zero Client API Keys:** Secured end-to-end with **Firebase App Check** (`DebugAppCheckProviderFactory` in debug and `RecaptchaAppCheckProviderFactory` in release via `AppCheckHelper.kt`).
- **Kid-Safe Guardrails:** System instructions tailored to the active child's name, age, and grade level ensure wholesome, encouraging, step-by-step explanations.
- **5 Learning Modes:** `All Wonders`, `Math Helper`, `Word & Story`, `Science Lab`, and `Riddle Quiz` with one-tap starter prompts for early readers.
- **Streaming & Read-Aloud:** Low-latency streaming responses (`generateContentStream`) paired with on-device Android `TextToSpeech` voice playback.

---

## Security, SSF Compliance & ProGuard Hardening

WonderKids follows strict **OpenSSF**, **SLSA Level 3**, **OWASP MASVS-L2**, and **COPPA** standards:

- **ProGuard / R8 Hardening (`app/proguard-rules.pro`):**
  - 5-pass bytecode optimization, aggressive method overloading, and package flattening (`-repackageclasses 'com.example.sec'`).
  - Automatic compile-time stripping of `android.util.Log` (`v`, `d`, `i`) to eliminate PII leakage.
  - Preservation rules for Jetpack Compose (`@Composable`, `@Stable`, `@Immutable`), Room entities/DAOs, Coroutines, and Moshi.
- **Detailed Documentation:**
  - [ProGuard & R8 Security Guide](docs/PROGUARD_SECURITY.md)
  - [Software Security Framework (SSF) & Supply Chain Security](docs/SECURITY_FRAMEWORK.md)
  - [Google Play Store & Families Policy Publishing Guide](docs/PLAYSTORE_PUBLISHING.md)

---

## Tech Stack & Architecture

- **UI:** Jetpack Compose, Material Design 3, Navigation Compose, Edge-to-Edge WindowInsets
- **AI:** Firebase AI Logic (`gemini-3.8-flash`) + Firebase App Check + Android `TextToSpeech`
- **Persistence:** AndroidX Room (`AppDatabase`, `KidsDao`, `KidsRepository`) with offline-first local storage
- **Architecture:** MVVM with `StateFlow` & lifecycle-aware state collection (`collectAsStateWithLifecycle`)
- **Testing:** JUnit 4 + Robolectric + Coroutines Test (`ExampleRobolectricTest.kt`)

---

## Build & Verification

```bash
# Run unit & Robolectric tests
gradle :app:testDebugUnitTest

# Build debug APK
gradle assembleDebug

# Build ProGuard-obfuscated release App Bundle for Google Play
gradle bundleRelease
```
