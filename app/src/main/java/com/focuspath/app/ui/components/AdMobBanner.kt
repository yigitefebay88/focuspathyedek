package com.focuspath.app.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.focuspath.app.BuildConfig
import com.focuspath.app.analytics.AdAnalytics
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val RELEASE_BANNER_AD_UNIT_ID = "ca-app-pub-7737712979922293/2783652330"
private const val TEST_BANNER_AD_UNIT_ID = "ca-app-pub-3940256099942544/6300978111"

private val bannerAdUnitId: String
    get() = if (BuildConfig.DEBUG) TEST_BANNER_AD_UNIT_ID else RELEASE_BANNER_AD_UNIT_ID

@Composable
fun AdMobBanner(
    modifier: Modifier = Modifier,
    placement: String = "bottom_bar",
    screenName: String = "unknown",
    visible: Boolean = true
) {
    var ready by rememberSaveable { mutableStateOf(false) }
    var everVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!ready) {
            delay(3000)
            ready = true
        }
    }
    if (visible) everVisible = true

    Box(modifier = modifier.fillMaxWidth().height(if (visible) 50.dp else 0.dp)) {
        if (ready && everVisible) {
            BannerAdView(placement = placement, screenName = screenName, visible = visible)
        }
    }
}

@Composable
private fun BannerAdView(placement: String, screenName: String, visible: Boolean) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var retried by remember { mutableStateOf(false) }
    var retryJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    val adView = remember {
        AdView(context).apply {
            setAdSize(AdSize.BANNER)
            adUnitId = bannerAdUnitId
        }
    }

    LaunchedEffect(adView) {
        adView.adListener = object : AdListener() {
            override fun onAdImpression() {
                AdAnalytics.bannerImpression(context, placement, screenName, bannerAdUnitId)
            }

            override fun onAdFailedToLoad(error: com.google.android.gms.ads.LoadAdError) {
                // Tek bir başarısız istek banner'ı oturum boyunca boş bırakmasın.
                if (!retried) {
                    retried = true
                    retryJob = scope.launch {
                        delay(20_000)
                        runCatching { adView.loadAd(AdRequest.Builder().build()) }
                    }
                }
            }
        }
    }

    // Rıza tamamlandığında yükle: canRequestAds başlangıçta false olduğu için
    // eskiden banner hiç yüklenmiyor ve bir daha denenmiyordu.
    val canRequest = AdMobConsentManager.canRequestAds
    LaunchedEffect(adView, canRequest) {
        if (canRequest) {
            runCatching { adView.loadAd(AdRequest.Builder().build()) }
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    var resumed by remember { mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) resumed = true
            if (event == Lifecycle.Event.ON_PAUSE) resumed = false
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(adView, visible, resumed) {
        runCatching { if (visible && resumed) adView.resume() else adView.pause() }
    }

    DisposableEffect(adView) {
        onDispose {
            retryJob?.cancel()
            runCatching {
                adView.destroy()
            }
        }
    }

    AndroidView(
        modifier = Modifier.fillMaxWidth(),
        factory = { adView }
    )
}
