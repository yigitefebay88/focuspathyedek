package com.focuspath.app.ui.components

import android.app.Activity
import android.content.Context
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback

object AdMobInterstitialManager {
    private const val RELEASE_AD_UNIT_ID = "ca-app-pub-7737712979922293/2161775154"
    private const val TEST_AD_UNIT_ID = "ca-app-pub-3940256099942544/1033173712"

    private val adUnitId: String
        get() = if (com.focuspath.app.BuildConfig.DEBUG || RELEASE_AD_UNIT_ID.contains("XXXX")) TEST_AD_UNIT_ID else RELEASE_AD_UNIT_ID

    @Volatile var enabled = true
    @Volatile var cooldownMs = 180_000L
    @Volatile var tabSwitchEvery = 6
    @Volatile var startupGraceMs = 60_000L

    private var lastShownAt = 0L
    private val processStart = System.currentTimeMillis()
    private var tabSwitchCount = 0
    private var interstitialAd: InterstitialAd? = null
    private var isLoading = false
    private var isShowing = false

    fun loadAd(context: Context) {
        if (interstitialAd != null) {
            android.util.Log.d("FocusPathAds", "Interstitial ad is already loaded, skipping reload.")
            return
        }
        if (isLoading) {
            android.util.Log.d("FocusPathAds", "Interstitial ad is currently loading, please wait...")
            return
        }

        isLoading = true
        android.util.Log.d("FocusPathAds", "Starting to load Interstitial Ad... Unit ID: $adUnitId")

        InterstitialAd.load(context.applicationContext, adUnitId, AdRequest.Builder().build(), object : InterstitialAdLoadCallback() {
            override fun onAdFailedToLoad(adError: LoadAdError) {
                android.util.Log.e("FocusPathAds", "Interstitial Ad Failed to Load! Error Code: ${adError.code}, Message: ${adError.message}")
                interstitialAd = null
                isLoading = false
            }

            override fun onAdLoaded(ad: InterstitialAd) {
                android.util.Log.d("FocusPathAds", "Interstitial Ad Successfully Loaded and Ready to Show!")
                interstitialAd = ad
                isLoading = false
            }
        })
    }

    fun loadConfig() {
        try {
            com.google.firebase.firestore.FirebaseFirestore.getInstance().collection("app_config").document("ads").get()
                .addOnSuccessListener { doc ->
                    doc.getBoolean("interstitial_enabled")?.let { enabled = it }
                    doc.getLong("cooldown_sec")?.let { cooldownMs = (it * 1000).coerceAtLeast(30_000L) }
                    doc.getLong("tab_switch_every")?.let { tabSwitchEvery = it.toInt().coerceAtLeast(2) }
                    doc.getLong("startup_grace_sec")?.let { startupGraceMs = it * 1000 }
                    android.util.Log.d("FocusPathAds", "Interstitial config loaded: enabled=$enabled, cooldownMs=$cooldownMs, tabSwitchEvery=$tabSwitchEvery, startupGraceMs=$startupGraceMs")
                }
                .addOnFailureListener { e ->
                    android.util.Log.d("FocusPathAds", "Interstitial config could not be loaded: ${e.message}")
                }
        } catch (e: Exception) {
            android.util.Log.d("FocusPathAds", "Interstitial config could not be loaded: ${e.message}")
        }
    }

    fun onTabSwitched(activity: Activity, isPremium: Boolean, isFocusActive: Boolean) {
        tabSwitchCount++
        if (tabSwitchCount % tabSwitchEvery == 0) {
            maybeShow(activity, "tab_switch", isPremium, isFocusActive)
        }
    }

    fun maybeShow(activity: Activity, placement: String, isPremium: Boolean, isFocusActive: Boolean, onDone: () -> Unit = {}) {
        val now = System.currentTimeMillis()
        if (!enabled || isPremium || isFocusActive || isShowing || now - processStart < startupGraceMs || now - lastShownAt < cooldownMs || activity.isFinishing) {
            onDone()
            return
        }

        val ad = interstitialAd
        if (ad == null) {
            loadAd(activity)
            onDone()
            return
        }

        ad.fullScreenContentCallback = object : com.google.android.gms.ads.FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                isShowing = false
                interstitialAd = null
                loadAd(activity)
                onDone()
            }

            override fun onAdFailedToShowFullScreenContent(adError: com.google.android.gms.ads.AdError) {
                android.util.Log.e("FocusPathAds", "Interstitial Ad Failed to Show! Error Code: ${adError.code}, Message: ${adError.message}")
                isShowing = false
                interstitialAd = null
                loadAd(activity)
                onDone()
            }

            override fun onAdShowedFullScreenContent() {
                lastShownAt = System.currentTimeMillis()
                com.google.firebase.analytics.FirebaseAnalytics.getInstance(activity).logEvent("interstitial_shown", android.os.Bundle().apply { putString("placement", placement) })
            }
        }
        isShowing = true
        ad.show(activity)
    }
}
