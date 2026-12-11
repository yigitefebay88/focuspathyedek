package com.focuspath.app.ui.components

import android.app.Activity
import android.content.Context
import android.widget.Toast
import com.focuspath.app.BuildConfig
import com.focuspath.app.analytics.AdAnalytics
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback

object AdMobRewardedManager {
    private const val RELEASE_AD_UNIT_ID = "ca-app-pub-7737712979922293/9538874785"
    private const val TEST_AD_UNIT_ID = "ca-app-pub-3940256099942544/5224354917"

    private val adUnitId: String
        get() = if (BuildConfig.DEBUG) TEST_AD_UNIT_ID else RELEASE_AD_UNIT_ID

    private var rewardedAd: RewardedAd? = null
    private var isLoading = false
    private var isShowing = false
    private var failCount = 0
    private val handler = android.os.Handler(android.os.Looper.getMainLooper())
    private var pendingShow: (() -> Unit)? = null
    private var pendingTimeout: Runnable? = null

    private fun watchedToday(context: Context): Boolean {
        val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
        return context.getSharedPreferences("focuspath_prefs", Context.MODE_PRIVATE).getString("LAST_REWARDED_WATCH_DATE", "") == today
    }

    private fun scheduleRetry(context: Context) {
        if (failCount > 4 && pendingShow == null) return
        val delayMs = (5000L * (1L shl (failCount - 1).coerceIn(0, 4))).coerceAtMost(60000L)
        handler.postDelayed({ loadAd(context) }, delayMs)
    }

    private fun clearPending() {
        pendingTimeout?.let { handler.removeCallbacks(it) }
        pendingTimeout = null
        pendingShow = null
    }

    fun loadAd(context: Context, force: Boolean = false) {
        if (rewardedAd != null || isLoading) return
        if (!AdMobConsentManager.canRequestAds) return
        if (!force && watchedToday(context)) return
        isLoading = true
        RewardedAd.load(
            context.applicationContext,
            adUnitId,
            AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdFailedToLoad(adError: LoadAdError) {
                    android.util.Log.e("FocusPathAds", "Rewarded failed to load: ${adError.code} ${adError.message}")
                    rewardedAd = null
                    isLoading = false
                    failCount++
                    scheduleRetry(context.applicationContext)
                }

                override fun onAdLoaded(ad: RewardedAd) {
                    rewardedAd = ad
                    isLoading = false
                    failCount = 0
                    val show = pendingShow
                    if (show != null) {
                        clearPending()
                        show()
                    }
                }
            }
        )
    }

    fun showAd(
        activity: Activity,
        placement: String = "rewarded",
        screenName: String = "unknown",
        onRewardEarned: () -> Unit
    ) {
        if (isShowing) return
        val ad = rewardedAd
        if (ad == null) {
            if (pendingShow != null) return
            Toast.makeText(activity, "Ödüllü video hazırlanıyor, hazır olunca otomatik açılacak...", Toast.LENGTH_SHORT).show()
            AdAnalytics.rewardedFailed(activity, placement, "not_loaded")
            pendingShow = { showAd(activity, placement, screenName, onRewardEarned) }
            val timeout = Runnable {
                if (pendingShow != null) {
                    clearPending()
                    Toast.makeText(activity, "Şu an gösterilecek reklam bulunamadı, lütfen daha sonra tekrar dene.", Toast.LENGTH_LONG).show()
                }
            }
            pendingTimeout = timeout
            handler.postDelayed(timeout, 10000L)
            failCount = 0
            loadAd(activity, force = true)
            return
        }

        var rewardGranted = false
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                isShowing = false
                rewardedAd = null
                loadAd(activity)
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                isShowing = false
                rewardedAd = null
                loadAd(activity)
                AdAnalytics.rewardedFailed(activity, placement, "show_failed_${error.code}")
                Toast.makeText(activity, "Reklam gösterilemedi, lütfen tekrar deneyin.", Toast.LENGTH_SHORT).show()
            }

            override fun onAdImpression() {
                AdAnalytics.rewardedShown(activity, placement, screenName, adUnitId)
            }
        }

        isShowing = true
        ad.show(activity) { _ ->
            if (!rewardGranted) {
                rewardGranted = true
                AdAnalytics.rewardedCompleted(activity, placement, screenName, adUnitId)
                onRewardEarned()
            }
        }
    }
}
