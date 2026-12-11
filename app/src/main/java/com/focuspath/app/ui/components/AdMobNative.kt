package com.focuspath.app.ui.components

import android.graphics.Color as AndroidColor
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.focuspath.app.BuildConfig
import com.focuspath.app.analytics.AdAnalytics
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.nativead.AdChoicesView
import com.google.android.gms.ads.nativead.MediaView
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdOptions
import com.google.android.gms.ads.nativead.NativeAdView

private const val RELEASE_NATIVE_AD_UNIT_ID = "ca-app-pub-7737712979922293/4095434236"
private const val TEST_NATIVE_AD_UNIT_ID = "ca-app-pub-3940256099942544/2247696110"

private val nativeAdUnitId: String
    get() = if (BuildConfig.DEBUG) TEST_NATIVE_AD_UNIT_ID else RELEASE_NATIVE_AD_UNIT_ID

private val isNativeConfigured: Boolean
    get() = !nativeAdUnitId.contains("XXXXXXXXXX")

private object NativeAdCache {
    private val ads = mutableMapOf<String, NativeAd>()
    private val loading = mutableSetOf<String>()

    fun get(key: String): NativeAd? = ads[key]
    fun isLoading(key: String): Boolean = key in loading
    private val failedAt = mutableMapOf<String, Long>()
    private const val RETRY_BACKOFF_MS = 90_000L

    fun markLoading(key: String) { loading += key }
    fun clearLoading(key: String) { loading -= key }
    fun markFailed(key: String) { failedAt[key] = System.currentTimeMillis() }
    fun inBackoff(key: String): Boolean = failedAt[key]?.let { System.currentTimeMillis() - it < RETRY_BACKOFF_MS } ?: false

    fun put(key: String, ad: NativeAd) {
        val previous = ads.put(key, ad)
        if (previous !== ad) previous?.destroy()
    }
}

@Composable
fun AdMobNativeCard(
    placement: String,
    screenName: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
    cardIndex: Int = 0
) {
    if (!isNativeConfigured) return

    val context = LocalContext.current
    val cacheKey = "$placement#$cardIndex"
    var nativeAd by remember(cacheKey) { mutableStateOf(NativeAdCache.get(cacheKey)) }
    var adView by remember(cacheKey) { mutableStateOf<NativeAdView?>(null) }

    LaunchedEffect(cacheKey) {
        if (!AdMobConsentManager.canRequestAds) return@LaunchedEffect
        if (nativeAd != null || NativeAdCache.isLoading(cacheKey) || NativeAdCache.inBackoff(cacheKey)) return@LaunchedEffect
        NativeAdCache.markLoading(cacheKey)
        val loader = AdLoader.Builder(context, nativeAdUnitId)
            .forNativeAd { ad ->
                NativeAdCache.clearLoading(cacheKey)
                NativeAdCache.put(cacheKey, ad)
                nativeAd = ad
            }
            .withAdListener(object : AdListener() {
                override fun onAdFailedToLoad(error: LoadAdError) {
                    NativeAdCache.clearLoading(cacheKey)
                    NativeAdCache.markFailed(cacheKey)
                    android.util.Log.d("FocusPathAds", "Native failed: ${error.code} ${error.message}")
                }

                override fun onAdImpression() {
                    AdAnalytics.nativeShown(context, placement, screenName, nativeAdUnitId)
                }
            })
            .withNativeAdOptions(
                NativeAdOptions.Builder()
                    .setAdChoicesPlacement(NativeAdOptions.ADCHOICES_TOP_RIGHT)
                    .build()
            )
            .build()
        loader.loadAd(AdRequest.Builder().build())
    }

    DisposableEffect(cacheKey) {
        onDispose {
            adView?.destroy()
            adView = null
        }
    }

    val ad = nativeAd ?: return

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1B1B1B)),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.25f))
    ) {
        AndroidView(
            modifier = Modifier.fillMaxWidth().padding(10.dp),
            factory = { ctx ->
                buildNativeAdView(ctx, ad, accentColor).also { adView = it }
            },
            update = { view ->
                view.setNativeAd(ad)
            }
        )
    }
}

private fun buildNativeAdView(
    context: android.content.Context,
    ad: NativeAd,
    accentColor: Color
): NativeAdView {
    val density = context.resources.displayMetrics.density
    fun dp(value: Int) = (value * density).toInt()
    val accent = accentColor.toArgbCompat()

    val root = NativeAdView(context).apply {
        layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    val column = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        layoutParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.WRAP_CONTENT
        )
    }

    val headerRow = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    val adLabel = TextView(context).apply {
        text = "Reklam"
        textSize = 10f
        setTextColor(AndroidColor.parseColor("#9E9E9E"))
        letterSpacing = 0.08f
        layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    }
    val adChoices = AdChoicesView(context).apply {
        layoutParams = LinearLayout.LayoutParams(dp(16), dp(16))
    }
    headerRow.addView(adLabel)
    headerRow.addView(adChoices)
    column.addView(headerRow)

    val contentRow = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(0, dp(8), 0, 0)
    }

    val icon = ImageView(context).apply {
        layoutParams = LinearLayout.LayoutParams(dp(44), dp(44))
        scaleType = ImageView.ScaleType.CENTER_CROP
        setBackgroundColor(AndroidColor.parseColor("#2A2A2A"))
    }
    contentRow.addView(icon)

    val textColumn = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        setPadding(dp(10), 0, 0, 0)
    }

    val headline = TextView(context).apply {
        textSize = 14f
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(AndroidColor.WHITE)
        maxLines = 1
        ellipsize = TextUtils.TruncateAt.END
    }
    val body = TextView(context).apply {
        textSize = 11f
        setTextColor(AndroidColor.parseColor("#BDBDBD"))
        maxLines = 2
        ellipsize = TextUtils.TruncateAt.END
        setPadding(0, dp(2), 0, 0)
    }
    val advertiser = TextView(context).apply {
        textSize = 10f
        setTextColor(AndroidColor.parseColor("#8A8A8A"))
        maxLines = 1
        setPadding(0, dp(2), 0, 0)
    }
    textColumn.addView(headline)
    textColumn.addView(body)
    textColumn.addView(advertiser)
    contentRow.addView(textColumn)
    column.addView(contentRow)

    val mediaView: MediaView? = ad.mediaContent?.let { media ->
        MediaView(context).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(120)
            ).apply { topMargin = dp(8) }
            setMediaContent(media)
        }
    }
    mediaView?.let { column.addView(it) }

    val cta = Button(context).apply {
        text = "Daha fazla"
        textSize = 11f
        isAllCaps = false
        setTextColor(AndroidColor.parseColor("#121212"))
        background = GradientDrawable().apply {
            cornerRadius = dp(8).toFloat()
            setColor(accent)
        }
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            dp(36)
        ).apply { topMargin = dp(8) }
    }
    column.addView(cta)

    root.addView(column)

    root.headlineView = headline
    root.bodyView = body
    root.callToActionView = cta
    root.iconView = icon
    root.advertiserView = advertiser
    root.adChoicesView = adChoices
    mediaView?.let { root.mediaView = it }

    headline.text = ad.headline
    body.text = ad.body
    body.visibility = if (ad.body.isNullOrBlank()) View.GONE else View.VISIBLE
    advertiser.text = ad.advertiser
    advertiser.visibility = if (ad.advertiser.isNullOrBlank()) View.GONE else View.VISIBLE
    cta.text = ad.callToAction ?: "Daha fazla"
    ad.icon?.let { icon.setImageDrawable(it.drawable) }
    icon.visibility = if (ad.icon == null) View.GONE else View.VISIBLE

    root.setNativeAd(ad)
    return root
}

private fun Color.toArgbCompat(): Int = android.graphics.Color.argb(
    (alpha * 255).toInt(),
    (red * 255).toInt(),
    (green * 255).toInt(),
    (blue * 255).toInt()
)
