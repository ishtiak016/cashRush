# Cash Rush — Money Challenge · Android v1.0.0

Android Studio source project for SK PRIME GLOBAL LLC. Package `com.skprime.cashrush` (proposed, verify uniqueness). Portrait, minimum Android 7.0 (API 24), compile/target API 36. Native Kotlin Activity with an isolated, bundled HTML/CSS/JavaScript WebView game; no backend, login, remote web page or game framework. This hybrid approach was chosen to deliver a consistent, editable eight-screen interface quickly. It is not a Jetpack Compose implementation.

## Quick start (Ubuntu)

1. Extract `CashRush` and open the **CashRush folder** in Android Studio. Install Android SDK Platform 36 and its recommended Build Tools using SDK Manager. Use a supported Android Studio version for AGP 8.13.2 and Gradle JDK 17.
2. Internet is needed for the initial Gradle/SDK/Maven dependency download. This archive contains the complete app source, not Android Studio, Android SDK or third-party binaries. No wrapper JAR is bundled because the build environment could not download it.
3. For terminal use:
   ```sh
   cd ~/Downloads/CashRush
   chmod +x gradlew
   ./gradlew :app:assembleDebug
   ```
   The included `gradlew` is a small Linux/macOS bootstrap, not the standard binary wrapper. It downloads the official Gradle 8.13 ZIP and verifies the published SHA-256. It requires `curl`, `unzip`, `sha256sum`, and JDK 17. If using the Android Studio import dialog before running the bootstrap, choose a locally installed Gradle 8.13 distribution, or run `./gradlew wrapper --gradle-version 8.13` to generate the standard wrapper before opening/syncing. The SDK location is set by Android Studio in `local.properties`, or configure `ANDROID_HOME` yourself.
4. Debug APK path: `app/build/outputs/apk/debug/app-debug.apk`.
5. Android Studio Run, or use `adb install -r app/build/outputs/apk/debug/app-debug.apk` on your device. Debug always uses Google sample ad IDs, never your production IDs.

## What's included

- Eight screens: animated splash, home, level selector, gameplay, win, game over, currency selection, settings.
- Classic, Time Rush, Cashier, and daily puzzle; six currency modes. Main modes have 1,000 generated levels each, with independent progression.
- Local progress, saved round, lives, score, daily reward, sound effects, generated background music, vibration and light/dark themes. Rewards are virtual, not cash.
- Original editable SVG art and CSS-rendered fictional notes/coins. `docs/design-reference.png` is the earlier conceptual mockup, not a screenshot of the implementation.
- Native AdMob legacy SDK integration with banner (home only), occasional interstitial on result-to-home transitions, and opt-in rewarded ads for hints, extra life or bonus virtual coins. Google UMP consent and ad privacy options. No real ads by default in release.
- App icon PNG, feature graphic PNG, listing draft, privacy policy draft and app-ads.txt template in `store/`.
- Eight current 1080×1920 Play Store screenshots in `store/screenshots/`; regenerate them with `node scripts/capture-store-screenshots.mjs` (set `CHROME_PATH` if Chrome is elsewhere).
- Node engine tests and optional browser UI test script in `tests/`.

## Real AdMob configuration

Do not use live ads until you have confirmed the correct account, publisher eligibility and app readiness. Separate Gmail accounts do not automatically mean eligibility for duplicate AdSense/AdMob accounts. Resolve the prior account approval issue with Google if necessary.

1. In the eligible AdMob account add this Android app; create Banner, Interstitial and Rewarded units. Link the actual Play listing once published. Get the app ID (contains `~`) and each unit ID (contains `/`).
2. Put the four real IDs and `CASHRUSH_LIVE_ADS=true` into `~/.gradle/gradle.properties` using `ads.properties.example`. The build rejects placeholder IDs when live ads are enabled and checks all units belong to the same publisher. Debug still uses official test IDs. If `CASHRUSH_LIVE_ADS` is absent or false, release does not request ads. Do not publish a release with test ads or a sample publisher configured for live delivery.
3. In AdMob Privacy & messaging, configure required consent messages for your audience and regions. Review consent, app audience and ads behavior on real devices. Never click your own live ads. Rewarded ads only award after the SDK confirms an earned reward.
4. Merge the exact authorized publisher line into your site's existing `app-ads.txt`. Template supplied. Do not remove valid entries required by older apps. Set the correct developer website in Play Console and verify after linking the published app.
5. An ad showing on a debug device is not proof of account approval or production monetization. Approval and app readiness remain Google decisions.

## Signed AAB and Play Console

Create or use a secure upload keystore and back it up in at least two safe places. For a new app, run `scripts/create-upload-key.sh /absolute/private/path/cashrush-upload.jks`; the script keeps passwords out of the command line and shell history. Copy the signing and AdMob keys from `release.properties.example` into `~/.gradle/gradle.properties`—never into this repository. Then run `scripts/release-check.sh`; it tests the game, validates release configuration, builds the debug APK, and produces the signed AAB at `app/build/outputs/bundle/release/app-release.aab`.

- Verify title/package availability before the first upload; once published retain package and signing key. Increment `versionCode` for every update.
- Test on a physical device (small screen and latest Android), offline, rotation/background, consent, test ads, timeout, rewards and back navigation. Test the signed release in an internal track.
- Use the icon and feature graphic drafts from `store/`; take actual Android screenshots after testing (the design reference is not a real screenshot).
- Review `store/privacy-policy.html`, replace its effective date, revise the audience language and actual data practices, host it publicly at your actual domain, then enter that URL in Play Console. The draft is not legal certification. Complete Data safety, ads declaration, content rating and target audience honestly using the actual release SDK behavior. Do not declare data-free simply because gameplay is offline. If your audience includes children, implement and verify the relevant Families requirements and ad SDK configuration before publication; this initial implementation is not configured for child-directed ads.
- Use Play App Signing; complete any testing/verification requirements shown in your account. Publish only after all checks pass.

## Validation / known limitations

- `node tests/engine.test.js`: passed 24,000 deterministic puzzle configurations across six currencies and four modes, plus format/persistence checks.
- `node --check app/src/main/assets/game.js` and engine.js: passed.
- Browser UI test script: `python3 tests/ui_test.py` requires Python Playwright and Chrome/Chromium. A dependency-free headless Chrome visual smoke capture is saved at `store/ui-previews/02-home.png`; the complete interaction script still needs Playwright installed to run locally.
- `./gradlew :app:assembleDebug`: passed on November 30, 2026. Debug APK: `app/build/outputs/apk/debug/app-debug.apk`. AdMob/UMP and signed release behavior still require physical-device and Play internal-track verification.
- This is a v1 source MVP, not a tested production release. It intentionally omits shop purchases, online leaderboards, real cash, real banknotes and a server. UI art follows the concept theme rather than reproducing each illustrated mockup pixel-for-pixel.

## Official references

- https://developer.android.com/google/play/requirements/target-sdk
- https://developer.android.com/build/releases/agp-8-13-0-release-notes
- https://developers.google.com/admob/android/quick-start
- https://developers.google.com/admob/android/test-ads
- https://developers.google.com/admob/android/privacy
