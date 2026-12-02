# Cash Rush — Play Store release checklist

## Decisions to confirm

- Final title: `Cash Rush: Money Challenge`
- Package: `com.skprime.cashrush` (cannot be changed after first release)
- Default language: English
- Price: Free (a free app cannot later become paid)
- Intended audience: recommended 13+ unless the app and ads are reconfigured for children
- Developer name: `SK PRIME GLOBAL LLC`
- Support email: `info@skprimegloballlc.com` (confirm this inbox works)

## Private local setup — do not send or commit passwords

1. Create an upload key for a new app:
   `scripts/create-upload-key.sh /absolute/private/path/cashrush-upload.jks`
2. Back up the keystore and passwords in at least two safe places.
3. Copy the fields from `release.properties.example` to `~/.gradle/gradle.properties`.
4. Add the real upload-key path/passwords and AdMob IDs there.
5. Run `scripts/release-check.sh` to create the signed AAB.

If this package was ever published before, do not create a new key; use its existing upload key or request an upload-key reset through Play Console.

## Assets already prepared

- Store icon: `store/app-icon-512.png`
- Feature graphic: `store/feature-graphic-1024x500.png`
- Eight phone screenshots: `store/screenshots/`
- Listing draft: `store/listing.txt`
- Privacy policy draft: `store/privacy-policy.html`
- app-ads.txt template: `store/app-ads.txt.template`
- Debug APK: `app/build/outputs/apk/debug/app-debug.apk`
- Signed AAB output after private signing setup: `app/build/outputs/bundle/release/app-release.aab`

## Play Console

- Finish account identity/contact verification and create the app as a Game / Puzzle.
- Upload the signed AAB first to Internal testing and enable Play App Signing.
- Complete App access, Ads declaration, Content rating, Target audience, News-app declaration if shown, Data safety, privacy-policy URL, and store contact details truthfully.
- Run the pre-launch report and test on physical phones before production.
- New personal developer accounts created after November 13, 2023 normally need a closed test with at least 12 continuously opted-in testers for 14 days before applying for production access.
- Current project target is Android 16 / API 36, matching the requirement for new apps and updates from August 31, 2026.

## Website and privacy

- Publish the reviewed privacy policy at a public HTTPS URL, for example `https://your-domain.com/cashrush/privacy`.
- Replace the effective-date placeholder and confirm the company/contact/audience wording before publishing.
- Put the developer website URL in Play Console.
- Publish the exact AdMob publisher line at `https://your-domain.com/app-ads.txt`; keep valid lines for any other apps.

## AdMob

- Use one eligible and verified AdMob/AdSense account.
- Add the Android app and create one Banner, one Interstitial, and one Rewarded ad unit.
- Put the App ID plus all three unit IDs only in `~/.gradle/gradle.properties`.
- Configure UMP consent/privacy messages and region settings.
- Publish and link the Play listing, verify app-ads.txt, then request/allow the AdMob app-readiness review.
- Use only Google test ads while developing; never click your own live ads.

## GitHub

- Local repository and `main` branch are initialized.
- Before the first commit, configure the owner's real Git name and email.
- Create an empty private GitHub repository, add it as `origin`, commit, and push.
- Keystores, local SDK paths, signing passwords, and production AdMob values are ignored or kept outside the repository.
