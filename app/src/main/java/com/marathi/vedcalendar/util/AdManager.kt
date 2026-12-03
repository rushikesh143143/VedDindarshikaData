package com.marathi.vedcalendar.util

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object AdManager {
    private const val TAG = "AdManager"

    @Volatile
    private var isInitialized = false
    @Volatile
    private var interstitialAd: InterstitialAd? = null
    @Volatile
    private var isInterstitialLoading = false
    private val clickCounter = java.util.concurrent.atomic.AtomicInteger(0)

    /**
     * MobileAds SDK सुरुवातीला बॅकग्राउंड थ्रेडवर सुरू करणे
     */
    fun initialize(context: Context) {
        if (isInitialized) return
        synchronized(this) {
            if (isInitialized) return
            isInitialized = true
        }

        CoroutineScope(Dispatchers.IO).launch {
            try {
                Log.d(TAG, "Initializing MobileAds SDK...")
                MobileAds.initialize(context) { initializationStatus ->
                    Log.d(TAG, "MobileAds initialized: $initializationStatus")
                }
                // पहिली इंटरस्टिशियल ॲड मेन थ्रेडवर प्री-लोड करा
                loadInterstitialAd(context.applicationContext)
            } catch (e: Exception) {
                Log.e(TAG, "Error initializing MobileAds: ${e.message}", e)
            }
        }
    }

    /**
     * फुल स्क्रीन जाहिरात आधीच बॅकग्राउंडला मेन थ्रेडवर लोड करून ठेवणे
     */
    fun loadInterstitialAd(context: Context) {
        CoroutineScope(Dispatchers.Main).launch {
            if (!FeatureFlags.isInterstitialAdsEnabled(context)) {
                Log.d(TAG, "Interstitial ads are disabled via FeatureFlags")
                interstitialAd = null
                return@launch
            }

            if (interstitialAd != null || isInterstitialLoading) {
                return@launch
            }

            isInterstitialLoading = true
            val adRequest = AdRequest.Builder().build()
            val adUnitId = AdConfig.INTERSTITIAL_AD_UNIT_ID
            Log.d(TAG, "Loading Interstitial Ad with ID: $adUnitId (isTestMode=${AdConfig.IS_TEST_MODE})")
            InterstitialAd.load(
                context,
                adUnitId,
                adRequest,
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        Log.d(TAG, "Interstitial ad successfully loaded")
                        interstitialAd = ad
                        isInterstitialLoading = false
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        Log.w(TAG, "Interstitial ad failed to load: ${error.message} (Code: ${error.code})")
                        interstitialAd = null
                        isInterstitialLoading = false
                    }
                }
            )
        }
    }

    /**
     * दर N क्लिक्सनंतर इंटरस्टिशियल ॲड दाखवणे
     * @param activity सध्याची Activity
     * @param onActionAfterAd ॲड बंद झाल्यानंतर किंवा ॲड लोड नसताना पुढील कृती
     */
    fun showInterstitialOnInterval(activity: Activity, onActionAfterAd: () -> Unit) {
        if (!FeatureFlags.isInterstitialAdsEnabled(activity)) {
            onActionAfterAd()
            return
        }

        val currentCount = clickCounter.incrementAndGet()
        val interval = FeatureFlags.getInterstitialInterval(activity)
        Log.d(TAG, "Click count: $currentCount, Interval: $interval")

        if (currentCount % interval != 0) {
            onActionAfterAd()
            return
        }

        val ad = interstitialAd
        if (ad != null) {
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    Log.d(TAG, "Interstitial ad dismissed by user")
                    interstitialAd = null
                    loadInterstitialAd(activity.applicationContext)
                    onActionAfterAd()
                }

                override fun onAdFailedToShowFullScreenContent(error: AdError) {
                    Log.w(TAG, "Interstitial ad failed to show: ${error.message}")
                    interstitialAd = null
                    loadInterstitialAd(activity.applicationContext)
                    onActionAfterAd()
                }
            }
            ad.show(activity)
        } else {
            Log.d(TAG, "Interstitial ad not ready yet, proceeding without ad")
            loadInterstitialAd(activity.applicationContext)
            onActionAfterAd()
        }
    }
    fun getAdaptiveAdSize(context: Context): AdSize {
        return try {
            val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as? android.view.WindowManager
            val adWidthPixels: Float = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R && windowManager != null) {
                val windowMetrics = windowManager.currentWindowMetrics
                val bounds = windowMetrics.bounds
                val insets = windowMetrics.windowInsets.getInsetsIgnoringVisibility(
                    android.view.WindowInsets.Type.systemBars() or android.view.WindowInsets.Type.displayCutout()
                )
                (bounds.width() - insets.left - insets.right).toFloat()
            } else {
                @Suppress("DEPRECATION")
                val displayMetrics = context.resources.displayMetrics
                displayMetrics.widthPixels.toFloat()
            }

            val density = context.resources.displayMetrics.density
            val adWidth = if (density > 0f) (adWidthPixels / density).toInt() else 360
            val effectiveWidth = if (adWidth > 0) adWidth else 360
            AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, effectiveWidth)
        } catch (e: Exception) {
            Log.w(TAG, "Fallback to default banner size due to error: ${e.message}")
            AdSize.BANNER
        }
    }

    // Native Ad Caching - स्क्रोलिंग दरम्यान वारंवार निष्फळ Requests पाठवणे रोखण्यासाठी
    private val nativeAdCache = java.util.concurrent.ConcurrentHashMap<String, com.google.android.gms.ads.nativead.NativeAd>()
    private val nativeAdLoading = java.util.Collections.synchronizedSet(mutableSetOf<String>())

    fun getCachedNativeAd(slotKey: String): com.google.android.gms.ads.nativead.NativeAd? {
        return nativeAdCache[slotKey]
    }

    fun loadNativeAdForSlot(
        context: Context,
        adUnitId: String,
        slotKey: String,
        onLoaded: (com.google.android.gms.ads.nativead.NativeAd) -> Unit,
        onFailed: (LoadAdError) -> Unit
    ) {
        val cached = nativeAdCache[slotKey]
        if (cached != null) {
            onLoaded(cached)
            return
        }
        if (nativeAdLoading.contains(slotKey)) {
            return
        }
        nativeAdLoading.add(slotKey)

        val videoOptions = com.google.android.gms.ads.VideoOptions.Builder()
            .setStartMuted(true)
            .build()

        val adLoader = com.google.android.gms.ads.AdLoader.Builder(context.applicationContext, adUnitId)
            .forNativeAd { ad ->
                nativeAdLoading.remove(slotKey)
                nativeAdCache[slotKey]?.destroy()
                nativeAdCache[slotKey] = ad
                onLoaded(ad)
                Log.d(TAG, "Native Ad loaded for slot [$slotKey]: ${ad.headline}")
            }
            .withAdListener(object : AdListener() {
                override fun onAdFailedToLoad(error: LoadAdError) {
                    nativeAdLoading.remove(slotKey)
                    onFailed(error)
                    Log.w(TAG, "Native Ad failed for slot [$slotKey]: ${error.message} (Code: ${error.code})")
                }
            })
            .withNativeAdOptions(
                com.google.android.gms.ads.nativead.NativeAdOptions.Builder()
                    .setAdChoicesPlacement(com.google.android.gms.ads.nativead.NativeAdOptions.ADCHOICES_TOP_RIGHT)
                    .setVideoOptions(videoOptions)
                    .build()
            )
            .build()

        adLoader.loadAd(AdRequest.Builder().build())
    }
}

/**
 * जेटपॅक कंपोज साठी पूर्ण आडवी जागा व्यापणारी Adaptive Banner जाहिरात
 */
@Composable
fun BannerAdView(
    modifier: Modifier = Modifier,
    adUnitId: String = AdConfig.BANNER_AD_UNIT_ID
) {
    val context = LocalContext.current
    val isBannerEnabled = FeatureFlags.isBannerAdsEnabled

    if (!isBannerEnabled) {
        return
    }

    var isAdLoaded by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }

    val adSize = androidx.compose.runtime.remember(context) {
        AdManager.getAdaptiveAdSize(context)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(if (isAdLoaded) adSize.height.dp else 0.dp)
            .background(if (isAdLoaded) Color.White else Color.Transparent),
        contentAlignment = Alignment.Center
    ) {
        AndroidView(
            modifier = Modifier.fillMaxWidth(),
            factory = { ctx ->
                AdView(ctx).apply {
                    setAdSize(adSize)
                    this.adUnitId = adUnitId
                    adListener = object : AdListener() {
                        override fun onAdLoaded() {
                            isAdLoaded = true
                            Log.d("AdManager", "Adaptive Banner ad successfully loaded ($adSize) [Unit: $adUnitId]")
                        }

                        override fun onAdFailedToLoad(error: LoadAdError) {
                            isAdLoaded = false
                            Log.w("AdManager", "Adaptive Banner ad failed to load: ${error.message} (Code: ${error.code}) [Unit: $adUnitId]")
                        }
                    }
                    loadAd(AdRequest.Builder().build())
                }
            },
            update = { adView ->
                // जर AdSize किंवा युनिट आयडी री-कंपोझ झाला तर योग्य साईझ सेट ठेवणे
                if (adView.adSize != adSize) {
                    adView.setAdSize(adSize)
                }
            },
            onRelease = { adView ->
                adView.destroy()
            }
        )
    }
}

/**
 * जेटपॅक कंपोज साठी पॉलिसी-कम्प्लायंट Native Advanced जाहिरात (Card Ad)
 * पंचांग तपशील, सुविचार आणि अधिक माहिती (मुहूर्त/एकादशी) याद्यांमध्ये वापरण्यासाठी.
 * Google Policy 100% compliant:
 * 1. स्पष्ट 'जाहिरात' / 'Ad' बॅज
 * 2. सेपरेट कार्ड व बॉर्डर, नो इनव्हॅलिड क्लिक्स
 * 3. हेडलाईन, बॉडी, आयकॉन व कॉल-टू-ॲक्शन बटण
 */
@Composable
fun NativeAdCardView(
    modifier: Modifier = Modifier,
    adUnitId: String = AdConfig.NATIVE_AD_UNIT_ID,
    showMedia: Boolean = false,
    slotKey: String = "default",
    enabled: Boolean = true
) {
    val context = LocalContext.current
    val isNativeEnabled = FeatureFlags.isNativeAdsEnabled

    if (!isNativeEnabled || !enabled) {
        return
    }

    var nativeAd by remember(slotKey) {
        mutableStateOf(AdManager.getCachedNativeAd(slotKey))
    }
    var isFailed by remember(slotKey) { mutableStateOf(false) }

    androidx.compose.runtime.LaunchedEffect(adUnitId, slotKey, showMedia, enabled) {
        if (enabled && nativeAd == null) {
            AdManager.loadNativeAdForSlot(
                context = context,
                adUnitId = adUnitId,
                slotKey = slotKey,
                onLoaded = { ad ->
                    nativeAd = ad
                    isFailed = false
                },
                onFailed = {
                    isFailed = true
                }
            )
        }
    }

    val currentAd = nativeAd
    if (currentAd != null && !isFailed) {
        AndroidView(
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            factory = { ctx ->
                val adView = com.google.android.gms.ads.nativead.NativeAdView(ctx)

                // बाह्य मुख्य कार्ड लेआउट
                val cardLayout = android.widget.LinearLayout(ctx).apply {
                    orientation = android.widget.LinearLayout.VERTICAL
                    setPadding(32, 24, 32, 28)
                    val bg = android.graphics.drawable.GradientDrawable().apply {
                        setColor(android.graphics.Color.WHITE)
                        cornerRadius = 32f
                        setStroke(2, android.graphics.Color.parseColor("#E2E8F0"))
                    }
                    background = bg
                }

                // वरची पट्टी: [Ad बॅज] + [Advertiser/Rating माहिती]
                val topRow = android.widget.LinearLayout(ctx).apply {
                    orientation = android.widget.LinearLayout.HORIZONTAL
                    gravity = android.view.Gravity.CENTER_VERTICAL
                }

                val adBadge = android.widget.TextView(ctx).apply {
                    text = "जाहिरात"
                    textSize = 10.5f
                    setTextColor(android.graphics.Color.parseColor("#B45309"))
                    val badgeBg = android.graphics.drawable.GradientDrawable().apply {
                        setColor(android.graphics.Color.parseColor("#FEF3C7"))
                        cornerRadius = 8f
                        setStroke(1, android.graphics.Color.parseColor("#FDE68A"))
                    }
                    background = badgeBg
                    setPadding(14, 4, 14, 4)
                    typeface = android.graphics.Typeface.DEFAULT_BOLD
                }
                topRow.addView(adBadge)

                val advertiserView = android.widget.TextView(ctx).apply {
                    textSize = 11.5f
                    setTextColor(android.graphics.Color.parseColor("#64748B"))
                    setPadding(16, 0, 0, 0)
                    maxLines = 1
                    ellipsize = android.text.TextUtils.TruncateAt.END
                }
                topRow.addView(advertiserView)
                cardLayout.addView(topRow)

                // मुख्य कंटेन्ट रो: [Icon] + [Headline व Body]
                val contentRow = android.widget.LinearLayout(ctx).apply {
                    orientation = android.widget.LinearLayout.HORIZONTAL
                    setPadding(0, 16, 0, 12)
                    gravity = android.view.Gravity.CENTER_VERTICAL
                }

                val iconView = android.widget.ImageView(ctx).apply {
                    layoutParams = android.widget.LinearLayout.LayoutParams(110, 110).apply {
                        marginEnd = 24
                    }
                    scaleType = android.widget.ImageView.ScaleType.FIT_CENTER
                }
                contentRow.addView(iconView)

                val textColumn = android.widget.LinearLayout(ctx).apply {
                    orientation = android.widget.LinearLayout.VERTICAL
                    layoutParams = android.widget.LinearLayout.LayoutParams(
                        0,
                        android.widget.LinearLayout.LayoutParams.WRAP_CONTENT,
                        1f
                    )
                }

                val headlineView = android.widget.TextView(ctx).apply {
                    textSize = 15f
                    typeface = android.graphics.Typeface.DEFAULT_BOLD
                    setTextColor(android.graphics.Color.parseColor("#780016")) // VedPrimaryMaroon
                    maxLines = 1
                    ellipsize = android.text.TextUtils.TruncateAt.END
                }
                textColumn.addView(headlineView)

                val bodyView = android.widget.TextView(ctx).apply {
                    textSize = 12.5f
                    setTextColor(android.graphics.Color.parseColor("#475569"))
                    setPadding(0, 4, 0, 0)
                    maxLines = 2
                    ellipsize = android.text.TextUtils.TruncateAt.END
                }
                textColumn.addView(bodyView)
                contentRow.addView(textColumn)
                cardLayout.addView(contentRow)

                // व्हिडिओ / मीडिया व्ह्यू (MediaView)
                if (showMedia) {
                    val mediaView = com.google.android.gms.ads.nativead.MediaView(ctx).apply {
                        val density = ctx.resources.displayMetrics.density
                        val heightPx = (190 * density).toInt()
                        layoutParams = android.widget.LinearLayout.LayoutParams(
                            android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                            heightPx
                        ).apply {
                            setMargins(0, 0, 0, 18)
                        }
                        val mediaBg = android.graphics.drawable.GradientDrawable().apply {
                            setColor(android.graphics.Color.parseColor("#F8FAFC"))
                            cornerRadius = 20f
                        }
                        background = mediaBg
                        clipToOutline = true
                    }
                    cardLayout.addView(mediaView)
                    adView.mediaView = mediaView
                }

                // Call to Action (CTA) Button
                val ctaView = android.widget.Button(ctx).apply {
                    layoutParams = android.widget.LinearLayout.LayoutParams(
                        android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                        110
                    )
                    textSize = 13.5f
                    typeface = android.graphics.Typeface.DEFAULT_BOLD
                    setTextColor(android.graphics.Color.WHITE)
                    val btnBg = android.graphics.drawable.GradientDrawable().apply {
                        setColor(android.graphics.Color.parseColor("#780016")) // VedPrimaryMaroon
                        cornerRadius = 20f
                    }
                    background = btnBg
                }
                cardLayout.addView(ctaView)

                // AdView चे Asset References सेट करणे
                adView.headlineView = headlineView
                adView.bodyView = bodyView
                adView.callToActionView = ctaView
                adView.iconView = iconView
                adView.advertiserView = advertiserView

                adView.addView(cardLayout)
                adView
            },
            update = { adView ->
                (adView.headlineView as? android.widget.TextView)?.text = currentAd.headline
                (adView.bodyView as? android.widget.TextView)?.text = currentAd.body ?: ""
                (adView.callToActionView as? android.widget.Button)?.text = currentAd.callToAction ?: "अधिक माहिती"

                val icon = currentAd.icon
                val iconView = adView.iconView as? android.widget.ImageView
                if (icon != null && icon.drawable != null && iconView != null) {
                    iconView.setImageDrawable(icon.drawable)
                    iconView.visibility = android.view.View.VISIBLE
                } else {
                    iconView?.visibility = android.view.View.GONE
                }

                val advertiser = currentAd.advertiser
                val advertiserView = adView.advertiserView as? android.widget.TextView
                if (!advertiser.isNullOrBlank() && advertiserView != null) {
                    advertiserView.text = " • $advertiser"
                    advertiserView.visibility = android.view.View.VISIBLE
                } else {
                    advertiserView?.visibility = android.view.View.GONE
                }

                val mediaView = adView.mediaView
                if (showMedia && mediaView != null) {
                    val mediaContent = currentAd.mediaContent
                    if (mediaContent != null) {
                        mediaView.mediaContent = mediaContent
                        mediaView.visibility = android.view.View.VISIBLE
                    } else {
                        mediaView.visibility = android.view.View.GONE
                    }
                }

                if (adView.tag !== currentAd) {
                    adView.tag = currentAd
                    adView.setNativeAd(currentAd)
                }
            }
        )
    }
}
