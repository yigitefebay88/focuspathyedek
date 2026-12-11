package com.focuspath.app.ui.components

import android.app.Activity
import android.content.Context
import com.focuspath.app.BuildConfig
import com.focuspath.app.analytics.AdAnalytics
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback

object AdMobInterstitialManager {
    private const val RELEASE_AD_UNIT_ID = "ca-app-pub-7737712979922293/2161775154"
    private const val TEST_AD_UNIT_ID = "ca-app-pub-3940256099942544/1033173712"

    private val adUnitId: String
        get() = if (BuildConfig.DEBUG) TEST_AD_UNIT_ID else RELEASE_AD_UNIT_ID

    private val BLOCKED_SCREENS = setOf("settings", "purchase", "paywall", "timer")

    @Volatile var enabled = true
    @Volatile var cooldownMs = 60_000L
    @Volatile var startupGraceMs = 60_000L

    private const val MAX_AD_AGE_MS = 55 * 60 * 1000L

    private var lastShownAt = 0L
    private var loadedAt = 0L
    private val processStart = System.currentTimeMillis()
    private var interstitialAd: InterstitialAd? = null
    private var isLoading = false
    private var isShowing = false

    private val handler = android.os.Handler(android.os.Looper.getMainLooper())

    private fun loadAdLater(context: Context) {
        val app = context.applicationContext
        handler.postDelayed({ loadAd(app) }, cooldownMs)
    }

    fun loadAd(context: Context) {
        if (interstitialAd != null || isLoading) return
        if (!AdMobConsentManager.canRequestAds) return
        isLoading = true
        InterstitialAd.load(
            context.applicationContext,
            adUnitId,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdFailedToLoad(adError: LoadAdError) {
                    android.util.Log.e("FocusPathAds", "Interstitial failed to load: ${adError.code} ${adError.message}")
                    interstitialAd = null
                    isLoading = false
                }

                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                    loadedAt = System.currentTimeMillis()
                    isLoading = false
                }
            }
        )
    }

    fun loadConfig() {
        try {
            com.google.firebase.firestore.FirebaseFirestore.getInstance().collection("app_config").document("ads").get()
                .addOnSuccessListener { doc ->
                    doc.getBoolean("interstitial_enabled")?.let { enabled = it }
                    doc.getLong("cooldown_sec")?.let { cooldownMs = (it * 1000).coerceAtLeast(60_000L) }
                    doc.getLong("startup_grace_sec")?.let { startupGraceMs = (it * 1000).coerceAtLeast(0L) }
                }
                .addOnFailureListener { e ->
                    android.util.Log.d("FocusPathAds", "Interstitial config could not be loaded: ${e.message}")
                }
        } catch (e: Exception) {
            android.util.Log.d("FocusPathAds", "Interstitial config could not be loaded: ${e.message}")
        }
    }

    fun maybeShow(
        activity: Activity,
        placement: String,
        isPremium: Boolean,
        isFocusActive: Boolean,
        screenName: String = "unknown",
        onDone: () -> Unit = {}
    ) {
        val now = System.currentTimeMillis()
        if (!enabled || isPremium || isFocusActive || isShowing || activity.isFinishing ||
            screenName in BLOCKED_SCREENS ||
            now - processStart < startupGraceMs ||
            now - lastShownAt < cooldownMs
        ) {
            onDone()
            return
        }

        val ad = interstitialAd
        if (ad == null || System.currentTimeMillis() - loadedAt >= MAX_AD_AGE_MS) {
            interstitialAd = null
            loadedAt = 0L
            loadAd(activity)
            onDone()
            return
        }

        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                isShowing = false
                interstitialAd = null
                loadedAt = 0L
                loadAdLater(activity)
                onDone()
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                android.util.Log.e("FocusPathAds", "Interstitial failed to show: ${adError.code} ${adError.message}")
                isShowing = false
                interstitialAd = null
                loadedAt = 0L
                loadAdLater(activity)
                onDone()
            }

            override fun onAdImpression() {
                lastShownAt = System.currentTimeMillis()
                AdAnalytics.interstitialShown(activity, placement, screenName, adUnitId)
            }
        }
        isShowing = true
        ad.show(activity)
    }
}
