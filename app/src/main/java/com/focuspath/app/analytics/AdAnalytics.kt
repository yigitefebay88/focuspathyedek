package com.focuspath.app.analytics

import android.content.Context
import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics

object AdAnalytics {

    const val FORMAT_BANNER = "banner"
    const val FORMAT_INTERSTITIAL = "interstitial"
    const val FORMAT_REWARDED = "rewarded"
    const val FORMAT_NATIVE = "native"
    const val FORMAT_APP_OPEN = "app_open"

    private fun analytics(context: Context): FirebaseAnalytics? = try {
        FirebaseAnalytics.getInstance(context.applicationContext)
    } catch (_: Exception) {
        null
    }

    private fun params(
        placement: String,
        adFormat: String,
        screenName: String,
        adUnitId: String
    ): Bundle = Bundle().apply {
        putString("placement", placement)
        putString("ad_format", adFormat)
        putString("screen_name", screenName)
        putString("ad_unit_id", adUnitId)
    }

    fun impression(
        context: Context,
        eventName: String,
        placement: String,
        adFormat: String,
        screenName: String,
        adUnitId: String
    ) {
        analytics(context)?.logEvent(eventName, params(placement, adFormat, screenName, adUnitId))
    }

    fun bannerImpression(context: Context, placement: String, screenName: String, adUnitId: String) {
        impression(context, "banner_ad_impression", placement, FORMAT_BANNER, screenName, adUnitId)
    }

    fun interstitialShown(context: Context, placement: String, screenName: String, adUnitId: String) {
        impression(context, "interstitial_shown", placement, FORMAT_INTERSTITIAL, screenName, adUnitId)
    }

    fun nativeShown(context: Context, placement: String, screenName: String, adUnitId: String) {
        impression(context, "native_ad_shown", placement, FORMAT_NATIVE, screenName, adUnitId)
    }

    fun appOpenShown(context: Context, placement: String, screenName: String, adUnitId: String) {
        impression(context, "app_open_ad_shown", placement, FORMAT_APP_OPEN, screenName, adUnitId)
    }

    fun rewardedShown(context: Context, placement: String, screenName: String, adUnitId: String) {
        impression(context, "rewarded_ad_shown", placement, FORMAT_REWARDED, screenName, adUnitId)
    }

    fun rewardedCompleted(context: Context, placement: String, screenName: String, adUnitId: String) {
        impression(context, "rewarded_ad_completed", placement, FORMAT_REWARDED, screenName, adUnitId)
    }

    fun rewardedFailed(context: Context, placement: String, reason: String) {
        analytics(context)?.logEvent("rewarded_ad_failed", Bundle().apply {
            putString("placement", placement)
            putString("ad_format", FORMAT_REWARDED)
            putString("failure_reason", reason)
        })
    }

    fun adRevenue(context: Context, adFormat: String, placement: String, screenName: String, adUnitId: String, valueMicros: Long, currency: String) {
        analytics(context)?.logEvent("ad_impression_revenue", Bundle().apply {
            putString("ad_format", adFormat)
            putString("placement", placement)
            putString("screen_name", screenName)
            putString("ad_unit_id", adUnitId)
            putString("currency", currency)
            putDouble(FirebaseAnalytics.Param.VALUE, valueMicros / 1_000_000.0)
        })
    }

    fun focusSessionStarted(context: Context, plannedMinutes: Int, isPomodoro: Boolean) {
        analytics(context)?.logEvent("focus_session_started", Bundle().apply {
            putLong("planned_minutes", plannedMinutes.toLong())
            putString("mode", if (isPomodoro) "pomodoro" else "timer")
        })
    }

    fun focusSessionCompleted(context: Context, minutes: Int, isPomodoro: Boolean) {
        analytics(context)?.logEvent("focus_session_completed", Bundle().apply {
            putLong("minutes", minutes.toLong())
            putString("mode", if (isPomodoro) "pomodoro" else "timer")
            putDouble(FirebaseAnalytics.Param.VALUE, minutes.toDouble())
        })
    }
}
