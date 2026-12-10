package com.skprime.cashrush

import android.os.Bundle
import android.view.View
import android.view.WindowInsets
import android.webkit.*
import android.widget.LinearLayout
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.webkit.WebViewAssetLoader
import com.google.android.gms.ads.*
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.ump.*

class MainActivity : ComponentActivity() {
    private lateinit var web: WebView
    private lateinit var root: LinearLayout
    private var banner: AdView? = null
    private var interstitial: InterstitialAd? = null
    private var rewarded: RewardedAd? = null
    private var initialized = false
    private var home = false
    private var fullscreenAd = false
    private var rewardLoading = false
    private var interLoading = false
    private val consent by lazy { UserMessagingPlatform.getConsentInformation(this) }
    private val origin = "https://appassets.androidplatform.net/assets/"
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(0xff041b16.toInt()) }
        web = WebView(this)
        val loader = WebViewAssetLoader.Builder().addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(this)).build()
        web.settings.apply { javaScriptEnabled = true; domStorageEnabled = true; allowFileAccess = false; allowContentAccess = false; mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW; setSupportZoom(false) }
        web.webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? {
                return if (request.url.toString().startsWith(origin)) loader.shouldInterceptRequest(request.url) else WebResourceResponse("text/plain", "UTF-8", null)
            }
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean = !request.url.toString().startsWith(origin)
            override fun onPageFinished(view: WebView, url: String) {
                super.onPageFinished(view, url)
                if (url == origin + "index.html") {
                    view.evaluateJavascript("window.CashRush && window.CashRush.ensureReady()", null)
                }
            }
        }
        web.addJavascriptInterface(Bridge(), "NativeGame")
        root.addView(web, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
        if (android.os.Build.VERSION.SDK_INT >= 30) {
            window.setDecorFitsSystemWindows(false)
            root.setOnApplyWindowInsetsListener { v, ins ->
                val bars = ins.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout())
                v.setPadding(bars.left,bars.top,bars.right,bars.bottom); ins
            }
            root.requestApplyInsets()
        }
        web.loadUrl(origin + "index.html")
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() { js("window.CashRush && window.CashRush.back()") }
        })
        if (BuildConfig.ADS_ENABLED) {
            consent.requestConsentInfoUpdate(this, ConsentRequestParameters.Builder().build(), {
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(this) { _ -> startAds() }
            }, { _ -> startAds() })
            startAds()
        }
    }
    private fun js(code: String) { if (!isDestroyed) web.evaluateJavascript(code, null) }
    private fun startAds() {
        if (!BuildConfig.ADS_ENABLED || !consent.canRequestAds() || initialized || isDestroyed) return
        initialized = true
        MobileAds.initialize(this) { runOnUiThread { if (!isDestroyed) { showBanner(); loadInterstitial(); loadRewarded() } } }
    }
    private fun allowed() = initialized && consent.canRequestAds() && !isDestroyed
    private fun showBanner() {
        if (!allowed() || !home) { banner?.visibility = View.GONE; return }
        if (banner == null) {
            banner = AdView(this).apply { adUnitId = BuildConfig.BANNER_ID; setAdSize(AdSize.BANNER); visibility = View.GONE
                adListener = object : AdListener() { override fun onAdLoaded() { visibility = if(home && allowed()) View.VISIBLE else View.GONE } }
            }
            root.addView(banner, LinearLayout.LayoutParams(-1, -2)); banner?.loadAd(AdRequest.Builder().build())
        } else if (banner?.responseInfo != null) banner?.visibility = View.VISIBLE
    }
    private fun loadInterstitial() {
        if (!allowed() || interLoading || interstitial != null) return
        interLoading = true
        InterstitialAd.load(this, BuildConfig.INTERSTITIAL_ID, AdRequest.Builder().build(), object : InterstitialAdLoadCallback() {
            override fun onAdLoaded(ad: InterstitialAd) { interLoading = false; interstitial = ad }
            override fun onAdFailedToLoad(error: LoadAdError) { interLoading = false; interstitial = null }
        })
    }
    private fun loadRewarded() {
        if (!allowed() || rewardLoading || rewarded != null) return
        rewardLoading = true
        RewardedAd.load(this, BuildConfig.REWARDED_ID, AdRequest.Builder().build(), object : RewardedAdLoadCallback() {
            override fun onAdLoaded(ad: RewardedAd) { rewardLoading = false; rewarded = ad }
            override fun onAdFailedToLoad(error: LoadAdError) { rewardLoading = false; rewarded = null }
        })
    }
    inner class Bridge {
        @JavascriptInterface fun screen(name: String) { runOnUiThread { home = name == "home"; showBanner(); loadRewarded(); loadInterstitial() } }
        @JavascriptInterface fun interstitial() { runOnUiThread {
            val ad = interstitial
            if (ad != null && allowed() && !fullscreenAd) {
                interstitial = null; fullscreenAd = true
                ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                    override fun onAdDismissedFullScreenContent() { fullscreenAd = false; loadInterstitial() }
                    override fun onAdFailedToShowFullScreenContent(error: AdError) { fullscreenAd = false; loadInterstitial() }
                }; ad.show(this@MainActivity)
            } else loadInterstitial()
        } }
        @JavascriptInterface fun reward(token: String) { runOnUiThread {
            if (!token.matches(Regex("[a-zA-Z0-9_-]{1,60}"))) return@runOnUiThread
            val ad = rewarded
            if (ad == null || !allowed() || fullscreenAd) { js("window.CashRush.rewardResult('$token',false)"); loadRewarded(); return@runOnUiThread }
            rewarded = null; fullscreenAd = true; var earned = false
            fun finish() { fullscreenAd = false; js("window.CashRush.rewardResult('$token',$earned)"); loadRewarded() }
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() { finish() }
                override fun onAdFailedToShowFullScreenContent(error: AdError) { finish() }
            }
            ad.show(this@MainActivity) { earned = true }
        } }
        @JavascriptInterface fun privacyOptions() { runOnUiThread {
            if (!BuildConfig.ADS_ENABLED || consent.privacyOptionsRequirementStatus != ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED) { js("window.CashRush.notice('No ad privacy form is currently required.')"); return@runOnUiThread }
            UserMessagingPlatform.showPrivacyOptionsForm(this@MainActivity) { _ ->
                banner?.destroy(); banner = null; interstitial = null; rewarded = null; startAds(); showBanner(); loadInterstitial(); loadRewarded()
            }
        } }
        @JavascriptInterface fun exit() { runOnUiThread { finish() } }
    }
    override fun onPause() { js("window.CashRush && window.CashRush.pauseForBackground()"); web.onPause(); banner?.pause(); super.onPause() }
    override fun onResume() { super.onResume(); if (::web.isInitialized) web.onResume(); banner?.resume() }
    override fun onDestroy() { banner?.destroy(); web.removeJavascriptInterface("NativeGame"); web.destroy(); super.onDestroy() }
}
