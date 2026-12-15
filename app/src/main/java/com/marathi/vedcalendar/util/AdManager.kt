package com.marathi.vedcalendar.util

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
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
                CrashReporter.recordNonFatal(e, "MobileAds initialize failed")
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
            val displayMetrics = context.resources.displayMetrics
            val density = displayMetrics.density
            val widthPixels = displayMetrics.widthPixels.toFloat()
            val adWidth = if (density > 0f) (widthPixels / density).toInt() else 360
            val effectiveWidth = maxOf(320, adWidth)
            AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, effectiveWidth)
        } catch (e: Exception) {
            Log.w(TAG, "Fallback to default banner size due to error: ${e.message}")
            AdSize.BANNER
        }
    }

    private const val MAX_NON_VIDEO_RETRY_ATTEMPTS = 1

    // Native Ad Caching - स्क्रोलिंग दरम्यान वारंवार निष्फळ Requests पाठवणे रोखण्यासाठी
    private val nativeAdCache = java.util.concurrent.ConcurrentHashMap<String, com.google.android.gms.ads.nativead.NativeAd>()
    private val nativeAdLoading = java.util.Collections.synchronizedSet(mutableSetOf<String>())
    private val mainHandler by lazy { android.os.Handler(android.os.Looper.getMainLooper()) }

    internal fun shouldAcceptNativeAd(
        hasMediaContent: Boolean,
        hasVideoContent: Boolean,
        requireVideoOnly: Boolean
    ): Boolean {
        if (!requireVideoOnly) return true
        return hasMediaContent && hasVideoContent
    }

    internal fun shouldRetryNonVideoNativeAd(
        attempt: Int,
        maxRetryAttempts: Int = MAX_NON_VIDEO_RETRY_ATTEMPTS,
        requireVideoOnly: Boolean
    ): Boolean = requireVideoOnly && attempt < maxRetryAttempts

    internal fun isActivityAlive(activity: Activity?): Boolean =
        activity != null && !activity.isFinishing && !activity.isDestroyed

    internal fun computeMediaHeightPx(density: Float, aspectRatio: Float, widthPx: Int): Int {
        val safeDensity = if (density > 0f) density else 3f
        val minH = (170f * safeDensity).toInt()
        val maxH = (240f * safeDensity).toInt()
        val defaultH = (195f * safeDensity).toInt()
        if (aspectRatio <= 0.1f || widthPx <= 0) return defaultH
        return (widthPx / aspectRatio).toInt().coerceIn(minH, maxH)
    }

    fun getCachedNativeAd(
        slotKey: String,
        requireVideoOnly: Boolean = true
    ): com.google.android.gms.ads.nativead.NativeAd? {
        val cached = nativeAdCache[slotKey] ?: return null
        val media = cached.mediaContent
        if (!shouldAcceptNativeAd(media != null, media?.hasVideoContent() == true, requireVideoOnly)) {
            nativeAdCache.remove(slotKey, cached)
            mainHandler.postDelayed({ runCatching { cached.destroy() } }, 1500L)
            return null
        }
        return cached
    }

    fun loadNativeAdForSlot(
        context: Context,
        adUnitId: String,
        slotKey: String,
        requireVideoOnly: Boolean = true,
        attempt: Int = 0,
        onLoaded: (com.google.android.gms.ads.nativead.NativeAd) -> Unit,
        onFailed: (LoadAdError?) -> Unit
    ) {
        val cached = getCachedNativeAd(slotKey, requireVideoOnly)
        if (cached != null) {
            mainHandler.post { onLoaded(cached) }
            return
        }
        if (attempt == 0 && !nativeAdLoading.add(slotKey)) {
            return
        }

        try {
            val appCtx = context.applicationContext ?: context
            val videoOptions = com.google.android.gms.ads.VideoOptions.Builder()
                .setStartMuted(true)
                .setCustomControlsRequested(false)
                .setClickToExpandRequested(false)
                .build()

            val adLoader = com.google.android.gms.ads.AdLoader.Builder(appCtx, adUnitId)
                .forNativeAd { ad ->
                    val mediaContent = runCatching { ad.mediaContent }.getOrNull()
                    val hasVideo = runCatching { mediaContent?.hasVideoContent() == true }.getOrDefault(false)

                    if (!shouldAcceptNativeAd(mediaContent != null, hasVideo, requireVideoOnly)) {
                        Log.w(TAG, "Rejected non-video NativeAd for slot [$slotKey] (attempt=$attempt)")
                        mainHandler.post { runCatching { ad.destroy() } }

                        if (shouldRetryNonVideoNativeAd(attempt, MAX_NON_VIDEO_RETRY_ATTEMPTS, requireVideoOnly)) {
                            mainHandler.postDelayed({
                                loadNativeAdForSlot(
                                    context = appCtx,
                                    adUnitId = adUnitId,
                                    slotKey = slotKey,
                                    requireVideoOnly = true,
                                    attempt = attempt + 1,
                                    onLoaded = onLoaded,
                                    onFailed = onFailed
                                )
                            }, 450L)
                        } else {
                            nativeAdLoading.remove(slotKey)
                            mainHandler.post { onFailed(null) }
                        }
                        return@forNativeAd
                    }

                    nativeAdLoading.remove(slotKey)
                    runCatching {
                        mediaContent?.videoController?.videoLifecycleCallbacks =
                            object : com.google.android.gms.ads.VideoController.VideoLifecycleCallbacks() {
                                override fun onVideoStart() {
                                    Log.d(TAG, "Native video started [$slotKey]")
                                }

                                override fun onVideoPlay() {
                                    Log.d(TAG, "Native video playing [$slotKey]")
                                }

                                override fun onVideoPause() {
                                    Log.d(TAG, "Native video paused [$slotKey]")
                                }

                                override fun onVideoEnd() {
                                    Log.d(TAG, "Native video ended [$slotKey]")
                                }
                            }
                    }

                    val previous = nativeAdCache.put(slotKey, ad)
                    if (previous != null && previous !== ad) {
                        mainHandler.postDelayed({ runCatching { previous.destroy() } }, 1500L)
                    }
                    mainHandler.post { onLoaded(ad) }
                    Log.d(TAG, "Video Native Ad loaded for slot [$slotKey]: ${ad.headline}")
                }
                .withAdListener(object : AdListener() {
                    override fun onAdFailedToLoad(error: LoadAdError) {
                        nativeAdLoading.remove(slotKey)
                        mainHandler.post { onFailed(error) }
                        Log.w(TAG, "Native Ad failed for slot [$slotKey]: ${error.message} (Code: ${error.code})")
                    }
                })
                .withNativeAdOptions(
                    com.google.android.gms.ads.nativead.NativeAdOptions.Builder()
                        .setAdChoicesPlacement(com.google.android.gms.ads.nativead.NativeAdOptions.ADCHOICES_TOP_RIGHT)
                        .setMediaAspectRatio(com.google.android.gms.ads.nativead.NativeAdOptions.NATIVE_MEDIA_ASPECT_RATIO_LANDSCAPE)
                        .setVideoOptions(videoOptions)
                        .build()
                )
                .build()

            adLoader.loadAd(AdRequest.Builder().build())
        } catch (t: Throwable) {
            nativeAdLoading.remove(slotKey)
            mainHandler.post { onFailed(null) }
            Log.e(TAG, "Native Ad load exception for slot [$slotKey]: ${t.message}", t)
            CrashReporter.recordNonFatal(t, "NativeAd load exception slot=$slotKey")
        }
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

    var isAdLoaded by remember { mutableStateOf(false) }
    var currentAdSize by remember(context) {
        mutableStateOf(AdManager.getAdaptiveAdSize(context))
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(if (isAdLoaded) Color.White else Color.Transparent)
            .layout { measurable, constraints ->
                val placeable = measurable.measure(constraints)
                val displayHeight = if (isAdLoaded) placeable.height else 0
                layout(placeable.width, displayHeight) {
                    if (isAdLoaded) {
                        placeable.placeRelative(0, 0)
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        key(currentAdSize, adUnitId) {
            AndroidView(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(currentAdSize.height.dp),
                factory = { ctx ->
                    val adCtx = ctx.findActivity() ?: ctx
                    AdView(adCtx).apply {
                        LanguageManager.ensureResourcesMatchLanguage(ctx)
                        setAdSize(currentAdSize)
                        this.adUnitId = adUnitId
                        adListener = object : AdListener() {
                            override fun onAdLoaded() {
                                isAdLoaded = true
                                LanguageManager.ensureResourcesMatchLanguage(ctx)
                                Log.d("AdManager", "Banner ad successfully loaded ($currentAdSize) [Unit: $adUnitId]")
                            }

                            override fun onAdFailedToLoad(error: LoadAdError) {
                                LanguageManager.ensureResourcesMatchLanguage(ctx)
                                Log.w("AdManager", "Banner ad failed to load ($currentAdSize): ${error.message} (Code: ${error.code}) [Unit: $adUnitId]")
                                if (currentAdSize != AdSize.BANNER) {
                                    isAdLoaded = false
                                    currentAdSize = AdSize.BANNER
                                } else {
                                    isAdLoaded = false
                                }
                            }
                        }
                        loadAd(AdRequest.Builder().build())
                    }
                },
                onRelease = { adView ->
                    runCatching { adView.destroy() }
                }
            )
        }
    }
}

/**
 * जेटपॅक कंपोज साठी पॉलिसी-कम्प्लायंट Native Video Advanced जाहिरात (Video-Only Card Ad)
 * सर्व ठिकाणी फक्त Video Native Ads दाखवून क्रॅश-मुक्त प्लेबॅक सुरक्षित करते.
 */
@Composable
fun NativeAdCardView(
    modifier: Modifier = Modifier,
    adUnitId: String = AdConfig.nativeAdUnitId(videoOnly = true),
    showMedia: Boolean = true,
    requireVideoOnly: Boolean = true,
    slotKey: String = "default",
    enabled: Boolean = true
) {
    val context = LocalContext.current
    val isNativeEnabled = FeatureFlags.isNativeAdsEnabled

    if (!isNativeEnabled) {
        return
    }

    val activity = remember(context) { context.findActivity() }
    if (activity != null && !AdManager.isActivityAlive(activity)) {
        return
    }

    // एकदा दृश्यमान झाल्यावर AndroidView स्वाइप दरम्यान अचानक unmount होऊ नये म्हणून लॅच वापरणे
    var hasBeenActivated by remember(slotKey) { mutableStateOf(enabled) }
    androidx.compose.runtime.LaunchedEffect(enabled) {
        if (enabled) hasBeenActivated = true
    }

    var nativeAd by remember(slotKey) {
        mutableStateOf(AdManager.getCachedNativeAd(slotKey, requireVideoOnly = requireVideoOnly))
    }
    var isFailed by remember(slotKey) { mutableStateOf(false) }

    androidx.compose.runtime.LaunchedEffect(adUnitId, slotKey, hasBeenActivated, requireVideoOnly) {
        if (hasBeenActivated && nativeAd == null) {
            AdManager.loadNativeAdForSlot(
                context = context,
                adUnitId = adUnitId,
                slotKey = slotKey,
                requireVideoOnly = requireVideoOnly,
                onLoaded = { ad ->
                    LanguageManager.ensureResourcesMatchLanguage(context)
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
    val hasValidVideo = remember(currentAd) {
        runCatching {
            val media = currentAd?.mediaContent
            AdManager.shouldAcceptNativeAd(
                hasMediaContent = media != null,
                hasVideoContent = media?.hasVideoContent() == true,
                requireVideoOnly = requireVideoOnly
            )
        }.getOrDefault(false)
    }

    if (currentAd != null && !isFailed && hasValidVideo) {
        val badgeText = androidx.compose.ui.res.stringResource(com.marathi.vedcalendar.R.string.ad_badge_label)
        val ctaFallbackText = androidx.compose.ui.res.stringResource(com.marathi.vedcalendar.R.string.ad_cta_fallback)
        androidx.compose.runtime.key(slotKey, currentAd) {
            AndroidView(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                factory = { ctx ->
                    val hostCtx = ctx.findActivity()?.takeIf { AdManager.isActivityAlive(it) } ?: ctx
                    val adView = com.google.android.gms.ads.nativead.NativeAdView(hostCtx)
                    LanguageManager.ensureResourcesMatchLanguage(ctx)

                    val cardLayout = android.widget.LinearLayout(hostCtx).apply {
                        orientation = android.widget.LinearLayout.VERTICAL
                        setPadding(32, 24, 32, 28)
                        val bg = android.graphics.drawable.GradientDrawable().apply {
                            setColor(android.graphics.Color.WHITE)
                            cornerRadius = 32f
                            setStroke(2, android.graphics.Color.parseColor("#E2E8F0"))
                        }
                        background = bg
                    }

                    val topRow = android.widget.LinearLayout(hostCtx).apply {
                        orientation = android.widget.LinearLayout.HORIZONTAL
                        gravity = android.view.Gravity.CENTER_VERTICAL
                    }

                    val adBadge = android.widget.TextView(hostCtx).apply {
                        text = badgeText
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

                    val advertiserView = android.widget.TextView(hostCtx).apply {
                        textSize = 11.5f
                        setTextColor(android.graphics.Color.parseColor("#64748B"))
                        setPadding(16, 0, 0, 0)
                        maxLines = 1
                        ellipsize = android.text.TextUtils.TruncateAt.END
                    }
                    topRow.addView(advertiserView)
                    cardLayout.addView(topRow)

                    val contentRow = android.widget.LinearLayout(hostCtx).apply {
                        orientation = android.widget.LinearLayout.HORIZONTAL
                        setPadding(0, 16, 0, 12)
                        gravity = android.view.Gravity.CENTER_VERTICAL
                    }

                    val iconView = android.widget.ImageView(hostCtx).apply {
                        layoutParams = android.widget.LinearLayout.LayoutParams(110, 110).apply {
                            marginEnd = 24
                        }
                        scaleType = android.widget.ImageView.ScaleType.FIT_CENTER
                    }
                    contentRow.addView(iconView)

                    val textColumn = android.widget.LinearLayout(hostCtx).apply {
                        orientation = android.widget.LinearLayout.VERTICAL
                        layoutParams = android.widget.LinearLayout.LayoutParams(
                            0,
                            android.widget.LinearLayout.LayoutParams.WRAP_CONTENT,
                            1f
                        )
                    }

                    val headlineView = android.widget.TextView(hostCtx).apply {
                        textSize = 15f
                        typeface = android.graphics.Typeface.DEFAULT_BOLD
                        setTextColor(android.graphics.Color.parseColor("#780016"))
                        maxLines = 1
                        ellipsize = android.text.TextUtils.TruncateAt.END
                    }
                    textColumn.addView(headlineView)

                    val bodyView = android.widget.TextView(hostCtx).apply {
                        textSize = 12.5f
                        setTextColor(android.graphics.Color.parseColor("#475569"))
                        setPadding(0, 4, 0, 0)
                        maxLines = 2
                        ellipsize = android.text.TextUtils.TruncateAt.END
                    }
                    textColumn.addView(bodyView)
                    contentRow.addView(textColumn)
                    cardLayout.addView(contentRow)

                    if (showMedia || requireVideoOnly) {
                        val density = hostCtx.resources.displayMetrics.density
                        val aspect = runCatching { currentAd.mediaContent?.aspectRatio ?: 1.77f }.getOrDefault(1.77f)
                        val approxW = (hostCtx.resources.displayMetrics.widthPixels - (64 * density).toInt()).coerceAtLeast(300)
                        val heightPx = AdManager.computeMediaHeightPx(density, aspect, approxW)

                        // MediaView वर थेट clipToOutline लावल्यास काही GPU वर SurfaceView/TextureView क्रॅश होतो,
                        // म्हणून वेगळा FrameLayout कंटेनर वापरतो.
                        val mediaContainer = android.widget.FrameLayout(hostCtx).apply {
                            layoutParams = android.widget.LinearLayout.LayoutParams(
                                android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                                heightPx
                            ).apply {
                                setMargins(0, 0, 0, 18)
                            }
                            setBackgroundColor(android.graphics.Color.parseColor("#0F172A"))
                        }

                        val mediaView = com.google.android.gms.ads.nativead.MediaView(hostCtx).apply {
                            layoutParams = android.widget.FrameLayout.LayoutParams(
                                android.widget.FrameLayout.LayoutParams.MATCH_PARENT,
                                android.widget.FrameLayout.LayoutParams.MATCH_PARENT,
                                android.view.Gravity.CENTER
                            )
                        }
                        mediaContainer.addView(mediaView)
                        cardLayout.addView(mediaContainer)
                        adView.mediaView = mediaView
                    }

                    val ctaView = android.widget.Button(hostCtx).apply {
                        layoutParams = android.widget.LinearLayout.LayoutParams(
                            android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                            110
                        )
                        textSize = 13.5f
                        typeface = android.graphics.Typeface.DEFAULT_BOLD
                        setTextColor(android.graphics.Color.WHITE)
                        val btnBg = android.graphics.drawable.GradientDrawable().apply {
                            setColor(android.graphics.Color.parseColor("#780016"))
                            cornerRadius = 20f
                        }
                        background = btnBg
                    }
                    cardLayout.addView(ctaView)

                    adView.headlineView = headlineView
                    adView.bodyView = bodyView
                    adView.callToActionView = ctaView
                    adView.iconView = iconView
                    adView.advertiserView = advertiserView

                    adView.addView(cardLayout)
                    adView
                },
                update = { adView ->
                    runCatching {
                        val hostActivity = adView.context.findActivity()
                        if (hostActivity != null && !AdManager.isActivityAlive(hostActivity)) {
                            return@runCatching
                        }
                        if (adView.tag !== currentAd) {
                            (adView.headlineView as? android.widget.TextView)?.text = currentAd.headline
                            (adView.bodyView as? android.widget.TextView)?.text = currentAd.body ?: ""
                            (adView.callToActionView as? android.widget.Button)?.text =
                                currentAd.callToAction ?: ctaFallbackText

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

                            adView.mediaView?.visibility =
                                if ((showMedia || requireVideoOnly) && currentAd.mediaContent != null) {
                                    android.view.View.VISIBLE
                                } else {
                                    android.view.View.GONE
                                }

                            adView.tag = currentAd
                            adView.setNativeAd(currentAd)
                        }
                    }.onFailure { err ->
                        Log.e("AdManager", "NativeAdView bind failed for slot [$slotKey]: ${err.message}", err)
                        CrashReporter.recordNonFatal(err, "NativeAdView bind failed slot=$slotKey")
                    }
                },
                onRelease = { adView ->
                    // Cached NativeAd पुढील स्वाइप/डायलॉग बंद झाल्यावर पुन्हा सुरक्षितपणे वापरता यावा म्हणून
                    // adView.destroy() किंवा mediaView.mediaContent = null न करता फक्त tag संदर्भ मोकळा करतो.
                    runCatching {
                        adView.tag = null
                    }
                }
            )
        }
    }
}
