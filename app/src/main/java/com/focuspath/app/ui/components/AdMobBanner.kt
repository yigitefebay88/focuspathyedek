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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import kotlinx.coroutines.delay

@Composable
fun AdMobBanner(modifier: Modifier = Modifier) {
    var ready by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!ready) {
            delay(3000)
            ready = true
        }
    }

    Box(modifier = modifier.fillMaxWidth().height(50.dp)) {
        if (ready) {
            BannerAdView()
        }
    }
}

@Composable
private fun BannerAdView() {
    val context = LocalContext.current
    val adView = remember {
        AdView(context).apply {
            setAdSize(AdSize.BANNER)
            adUnitId = "ca-app-pub-7737712979922293/2783652330"
        }
    }

    LaunchedEffect(adView) {
        runCatching { adView.loadAd(AdRequest.Builder().build()) }
    }

    DisposableEffect(adView) {
        onDispose {
            runCatching { adView.destroy() }
        }
    }

    AndroidView(
        modifier = Modifier.fillMaxWidth(),
        factory = { adView }
    )
}
