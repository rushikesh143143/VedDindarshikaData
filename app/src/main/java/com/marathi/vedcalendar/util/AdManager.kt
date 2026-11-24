package com.marathi.vedcalendar.util

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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

    private var isInitialized = false
    private var interstitialAd: InterstitialAd? = null
    private var isInterstitialLoading = false
    private var clickCounter = 0

    /**
     * MobileAds SDK सुरुवातीला बॅकग्राउंड थ्रेडवर सुरू करणे
     */
    fun initialize(context: Context) {
        if (isInitialized) return
        isInitialized = true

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

        clickCounter++
        val interval = FeatureFlags.getInterstitialInterval(activity)
        Log.d(TAG, "Click count: $clickCounter, Interval: $interval")

        if (clickCounter % interval != 0) {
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
        val displayMetrics = context.resources.displayMetrics
        val adWidthPixels = displayMetrics.widthPixels
        val density = displayMetrics.density
        val adWidth = (adWidthPixels / density).toInt()
        return AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, adWidth)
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
            onRelease = { adView ->
                adView.destroy()
            }
        )
    }
}
