# Bharatiya Shiksha — Cross-Platform Build & Publishing Guide (Web, Android & iOS)

> **Environment Note:** This AI Studio workspace compiles and tests the **native Android (Kotlin + Jetpack Compose)** app directly. Because iOS `.ipa` builds require macOS + Xcode and Next.js + Capacitor builds require a Node.js web workspace, use the Capacitor configuration in this folder alongside your uploaded Next.js web repository to generate and maintain the Web + iOS + Android Capacitor wrapper without altering your existing web UI.

---

## 1. Shared Backend Architecture (Web, Android & iOS)
All three platforms connect to the exact same **Supabase PostgreSQL + Auth + Storage** backend and your hosted Next.js/AWS API endpoints:
- **Public client config:** `SUPABASE_URL`, `SUPABASE_ANON_KEY`, `BUNNY_LIBRARY_ID`, `BUNNY_CDN_HOSTNAME`, `RAZORPAY_KEY_ID`, `API_BASE_URL`
- **Server-only secrets (never bundled in APK or IPA):** `SUPABASE_SERVICE_ROLE_KEY`, `RAZORPAY_KEY_SECRET`, `BUNNY_API_KEY`, `RESEND_API_KEY`, `WHATSAPP_ACCESS_TOKEN`

---

## 2. Setting Up Capacitor Around the Existing Next.js Web App
In your Next.js web repository root (do not break existing Next.js routes):

```bash
npm install @capacitor/core @capacitor/cli \
  @capacitor/app @capacitor/camera @capacitor/filesystem \
  @capacitor/push-notifications @capacitor/splash-screen @capacitor/status-bar
npm install -D @capacitor/assets

# Copy capacitor.config.ts from this directory into your Next.js repo root
npx cap add android
npx cap add ios
```

### Generate Icons & Splash Screens for Android & iOS
Place your `1024x1024` icon at `resources/icon.png` and `2732x2732` splash at `resources/splash.png`, then run:
```bash
npx capacitor-assets generate --iconBackgroundColor '#0F172A' --splashBackgroundColor '#0F172A'
```

### Separate Platform Build Scripts (`package.json`)
```json
{
  "scripts": {
    "build:web": "next build",
    "sync:android": "CAP_SERVER_URL=https://bharatiyashiksha.in npx cap sync android",
    "sync:ios": "CAP_SERVER_URL=https://bharatiyashiksha.in npx cap sync ios",
    "open:android": "npx cap open android",
    "open:ios": "npx cap open ios"
  }
}
```

---

## 3. Building & Publishing Android (APK & Google Play AAB)
From this Android project (or from `android/` after `npx cap sync android`):

1. **Run automated mobile feature tests:**
   ```bash
   ./gradlew :app:testDebugUnitTest
   ```
2. **Generate Release APK (sideload / QA):**
   ```bash
   ./gradlew :app:assembleRelease
   ```
3. **Generate Release AAB (Google Play Store):**
   ```bash
   ./gradlew :app:bundleRelease
   ```
   Output: `app/build/outputs/bundle/release/app-release.aab`
4. **Google Play Checklist:**
   - Uses zero-permission Android Photo Picker (`PickVisualMedia`) and SAF (`OpenDocument`) — no restricted storage permissions.
   - `POST_NOTIFICATIONS` and `CAMERA` requested cleanly at runtime.
   - Host `https://bharatiyashiksha.in/.well-known/assetlinks.json` with your Play App Signing SHA-256 to verify HTTPS App Links.

---

## 4. Building & Publishing iOS (App Store & TestFlight — macOS + Xcode)
1. Merge `ios-info-plist-additions.xml` into `ios/App/App/Info.plist`.
2. Open the Xcode workspace:
   ```bash
   npx cap open ios
   ```
3. In Xcode **Signing & Capabilities**:
   - Select your Apple Developer Team and Bundle ID (`com.aistudio.bharatiyashiksha.xkqpmz`).
   - Add **Push Notifications** and **Associated Domains** (`applinks:bharatiyashiksha.in`).
   - Host `https://bharatiyashiksha.in/.well-known/apple-app-site-association` for Universal Links.
4. Archive & Upload:
   - Select **Any iOS Device (arm64)** → **Product → Archive** → **Distribute App → App Store Connect**.
   - Test via **TestFlight** before submitting for App Store Review.
