package com.focuspath.app.ui.components

import android.app.Activity
import android.content.Context
import com.focuspath.app.BuildConfig
import com.google.android.ump.ConsentDebugSettings
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import java.util.concurrent.atomic.AtomicBoolean

object AdMobConsentManager {

    private val DEBUG_TEST_DEVICE_IDS = emptyList<String>()

    private val canRequestAdsSnapshot = androidx.compose.runtime.mutableStateOf(false)

    /**
     * Rıza durumu. Snapshot state olarak tutuluyor ki banner gibi bileşenler
     * bunu gözlemleyip rıza tamamlandığında yüklemeyi tekrar deneyebilsin.
     */
    var canRequestAds: Boolean
        get() = canRequestAdsSnapshot.value
        private set(value) {
            canRequestAdsSnapshot.value = value
        }

    @Volatile
    var privacyOptionsRequired: Boolean = false
        private set

    private val inFlight = AtomicBoolean(false)

    private fun consentInformation(context: Context): ConsentInformation =
        UserMessagingPlatform.getConsentInformation(context.applicationContext)

    private fun requestParameters(context: Context): ConsentRequestParameters {
        val builder = ConsentRequestParameters.Builder()
            .setTagForUnderAgeOfConsent(false)
        if (BuildConfig.DEBUG) {
            val debugSettings = ConsentDebugSettings.Builder(context)
                .setDebugGeography(ConsentDebugSettings.DebugGeography.DEBUG_GEOGRAPHY_EEA)
                .apply { DEBUG_TEST_DEVICE_IDS.forEach { addTestDeviceHashedId(it) } }
                .build()
            builder.setConsentDebugSettings(debugSettings)
        }
        return builder.build()
    }

    private fun refreshState(info: ConsentInformation) {
        canRequestAds = info.canRequestAds()
        privacyOptionsRequired =
            info.privacyOptionsRequirementStatus ==
                ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
        android.util.Log.d(
            "FocusPathAds",
            "Consent state: canRequestAds=$canRequestAds privacyOptionsRequired=$privacyOptionsRequired status=${info.consentStatus}"
        )
    }

    fun requestConsent(activity: Activity, onDone: () -> Unit = {}) {
        if (!inFlight.compareAndSet(false, true)) {
            onDone()
            return
        }
        val info = consentInformation(activity)
        info.requestConsentInfoUpdate(
            activity,
            requestParameters(activity),
            {
                refreshState(info)
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { formError ->
                    refreshState(info)
                    if (formError != null) {
                        android.util.Log.w(
                            "FocusPathAds",
                            "Consent form not shown: ${formError.errorCode} ${formError.message}"
                        )
                    }
                    inFlight.set(false)
                    onDone()
                }
            },
            { requestError ->
                refreshState(info)
                android.util.Log.w(
                    "FocusPathAds",
                    "Consent info update failed: ${requestError.errorCode} ${requestError.message}"
                )
                inFlight.set(false)
                onDone()
            }
        )
    }

    fun showPrivacyOptionsForm(activity: Activity, onDone: (String?) -> Unit = {}) {
        UserMessagingPlatform.showPrivacyOptionsForm(activity) { formError ->
            refreshState(consentInformation(activity))
            onDone(formError?.message)
        }
    }

    fun reset(activity: Activity) {
        consentInformation(activity).reset()
        canRequestAds = false
        privacyOptionsRequired = false
    }
}
