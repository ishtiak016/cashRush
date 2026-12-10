plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
val sampleApp = "ca-app-pub-3940256099942544~3347511713"
val sampleBanner = "ca-app-pub-3940256099942544/6300978111"
val sampleInterstitial = "ca-app-pub-3940256099942544/1033173712"
val sampleRewarded = "ca-app-pub-3940256099942544/5224354917"
val liveAds = providers.gradleProperty("CASHRUSH_LIVE_ADS").orNull == "true"
fun configured(key: String, fallback: String): String = providers.gradleProperty(key).orNull?.trim()?.takeIf { it.isNotEmpty() } ?: fallback
val releaseApp = configured("CASHRUSH_AD_APP_ID", sampleApp)
val releaseBanner = configured("CASHRUSH_AD_BANNER_ID", sampleBanner)
val releaseInterstitial = configured("CASHRUSH_AD_INTERSTITIAL_ID", sampleInterstitial)
val releaseRewarded = configured("CASHRUSH_AD_REWARDED_ID", sampleRewarded)
fun secretProperty(name: String): String? = providers.gradleProperty(name)
    .orElse(providers.environmentVariable(name)).orNull
val releaseStoreFile = secretProperty("CASHRUSH_KEYSTORE_FILE")?.trim()
val releaseStorePassword = secretProperty("CASHRUSH_KEYSTORE_PASSWORD")
val releaseKeyAlias = secretProperty("CASHRUSH_KEY_ALIAS")?.trim()
val releaseKeyPassword = secretProperty("CASHRUSH_KEY_PASSWORD")
val releaseSigningReady = listOf(releaseStoreFile, releaseStorePassword, releaseKeyAlias, releaseKeyPassword).all { !it.isNullOrBlank() }
if (liveAds) {
    require(Regex("ca-app-pub-[0-9]{16}~[0-9]{10}").matches(releaseApp) && releaseApp != sampleApp) { "Set a real AdMob app ID." }
    val publisher = releaseApp.substringBefore('~')
    require(listOf(releaseBanner, releaseInterstitial, releaseRewarded).all { Regex("ca-app-pub-[0-9]{16}/[0-9]{10}").matches(it) && it.substringBefore('/') == publisher }) { "Set all three live ad units from the same publisher." }
    require(listOf(releaseBanner,releaseInterstitial,releaseRewarded).distinct().size == 3) { "Ad unit IDs must be distinct." }
}
android {
    namespace = "com.skprime.cashrush"
    compileSdk = 36
    defaultConfig { applicationId = "com.skprime.cashrush"; minSdk = 24; targetSdk = 36; versionCode = 2; versionName = "1.0.1" }
    buildFeatures { buildConfig = true }
    signingConfigs {
        create("release") {
            if (releaseSigningReady) {
                storeFile = file(requireNotNull(releaseStoreFile))
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }
    buildTypes {
        debug {
            manifestPlaceholders["admobAppId"] = sampleApp
            buildConfigField("boolean", "ADS_ENABLED", "true")
            buildConfigField("String", "BANNER_ID", "\"$sampleBanner\"")
            buildConfigField("String", "INTERSTITIAL_ID", "\"$sampleInterstitial\"")
            buildConfigField("String", "REWARDED_ID", "\"$sampleRewarded\"")
        }
        release {
            isMinifyEnabled = false
            if (releaseSigningReady) signingConfig = signingConfigs.getByName("release")
            manifestPlaceholders["admobAppId"] = if (liveAds) releaseApp else sampleApp
            buildConfigField("boolean", "ADS_ENABLED", liveAds.toString())
            buildConfigField("String", "BANNER_ID", "\"$releaseBanner\"")
            buildConfigField("String", "INTERSTITIAL_ID", "\"$releaseInterstitial\"")
            buildConfigField("String", "REWARDED_ID", "\"$releaseRewarded\"")
        }
    }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
}

tasks.register("releaseReadiness") {
    group = "verification"
    description = "Checks whether local signing and live-ad properties are ready for a Play release."
    doLast {
        check(releaseSigningReady) { "Release signing is not configured. Run scripts/build-signed-release.sh or configure the four CASHRUSH_KEY* values." }
        check(!liveAds || listOf(releaseApp, releaseBanner, releaseInterstitial, releaseRewarded).none { it.contains("XXXX") }) { "Live AdMob IDs are incomplete." }
        println("Release signing: ready")
        println("Live ads: ${if (liveAds) "enabled with production IDs" else "disabled"}")
    }
}
kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }
dependencies {
    implementation("androidx.activity:activity-ktx:1.10.1")
    implementation("androidx.webkit:webkit:1.14.0")
    implementation("com.google.android.gms:play-services-ads:25.5.0")
    implementation("com.google.android.ump:user-messaging-platform:3.2.0")
}
