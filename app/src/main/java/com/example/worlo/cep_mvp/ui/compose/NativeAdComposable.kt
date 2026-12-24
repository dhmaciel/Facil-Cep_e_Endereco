package com.example.worlo.cep_mvp.ui.compose

import android.util.Log
import android.view.LayoutInflater
import android.widget.Button
import android.widget.ImageView
import android.widget.RatingBar
import android.widget.TextView
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.worlo.cep_mvp.BuildConfig
import com.example.worlo.cep_mvp.R
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView

/**
 * Native Ad Composable using AndroidView with proper NativeAdView
 * This ensures click actions are properly registered with AdMob SDK
 */
private const val DEBUG_ADS_ENABLED = true

fun shouldShowAds(): Boolean {
    return if (BuildConfig.DEBUG) DEBUG_ADS_ENABLED else true
}

@Composable
fun NativeAdComposable(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var nativeAd by remember { mutableStateOf<NativeAd?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var hasError by remember { mutableStateOf(false) }

    // Load ad
    DisposableEffect(Unit) {
        Log.d("NativeAdComposable", "Starting to load native ad")
        
        val adLoader = AdLoader.Builder(context, BuildConfig.NATIVE_AD_UNIT_ID)
            .forNativeAd { ad ->
                nativeAd?.destroy()
                nativeAd = ad
                isLoading = false
                hasError = false
                Log.d("NativeAdComposable", "Native ad loaded successfully")
            }
            .withAdListener(object : AdListener() {
                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                    isLoading = false
                    hasError = true
                    Log.e("NativeAdComposable", "Failed to load native ad: ${loadAdError.message} (code: ${loadAdError.code})")
                }
            })
            .build()

        adLoader.loadAd(AdRequest.Builder().build())

        onDispose {
            Log.d("NativeAdComposable", "Disposing native ad")
            nativeAd?.destroy()
        }
    }

    // Show loading, error, or ad
    when {
        isLoading -> {
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .height(80.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.dp
                )
            }
        }
        hasError -> {
            // Don't show anything on error - just collapse the space
            Spacer(modifier = Modifier.height(0.dp))
        }
        nativeAd != null -> {
            NativeAdViewComposable(
                nativeAd = nativeAd!!,
                modifier = modifier
            )
        }
    }
}

/**
 * Renders native ad using AndroidView with NativeAdView
 * This properly registers click actions with the AdMob SDK
 */
@Composable
private fun NativeAdViewComposable(
    nativeAd: NativeAd,
    modifier: Modifier = Modifier
) {

    AndroidView(
        modifier = modifier.fillMaxWidth(),
        factory = { ctx ->
            val adView = LayoutInflater.from(ctx)
                .inflate(R.layout.ad_unified_native, null) as NativeAdView
            
            // Populate the native ad view
            populateNativeAdView(nativeAd, adView)
            
            adView
        },
        update = {
            // Update if needed when recomposition happens
        }
    )
}

/**
 * Populates the NativeAdView with ad data and registers click actions
 */
private fun populateNativeAdView(nativeAd: NativeAd, adView: NativeAdView) {
    // Set the ad components
    adView.headlineView = adView.findViewById(R.id.ad_headline)
    adView.bodyView = adView.findViewById(R.id.ad_body)
    adView.callToActionView = adView.findViewById(R.id.ad_call_to_action)
    adView.iconView = adView.findViewById(R.id.ad_app_icon)
    adView.starRatingView = adView.findViewById(R.id.ad_stars)
    adView.advertiserView = adView.findViewById(R.id.ad_advertiser)
    adView.mediaView = adView.findViewById(R.id.ad_media)

    // Populate the views with data
    (adView.headlineView as? TextView)?.text = nativeAd.headline
    
    nativeAd.body?.let { body ->
        (adView.bodyView as? TextView)?.text = body
        adView.bodyView?.visibility = android.view.View.VISIBLE
    } ?: run {
        adView.bodyView?.visibility = android.view.View.GONE
    }
    
    nativeAd.callToAction?.let { cta ->
        (adView.callToActionView as? Button)?.text = cta
        adView.callToActionView?.visibility = android.view.View.VISIBLE
    } ?: run {
        adView.callToActionView?.visibility = android.view.View.INVISIBLE
    }
    
    nativeAd.icon?.let { icon ->
        (adView.iconView as? ImageView)?.setImageDrawable(icon.drawable)
        adView.iconView?.visibility = android.view.View.VISIBLE
    } ?: run {
        adView.iconView?.visibility = android.view.View.GONE
    }
    
    nativeAd.starRating?.let { rating ->
        (adView.starRatingView as? RatingBar)?.rating = rating.toFloat()
        adView.starRatingView?.visibility = android.view.View.VISIBLE
    } ?: run {
        adView.starRatingView?.visibility = android.view.View.GONE
    }
    
    nativeAd.advertiser?.let { advertiser ->
        (adView.advertiserView as? TextView)?.text = advertiser
        adView.advertiserView?.visibility = android.view.View.VISIBLE
    } ?: run {
        adView.advertiserView?.visibility = android.view.View.GONE
    }
    
    // Hide media view to save space - we want a compact ad
    // MediaView can take up too much space and hide the main content
    adView.mediaView?.visibility = android.view.View.GONE

    // Register the native ad with the view - THIS IS CRITICAL!
    // This tells AdMob which views are clickable and handles impressions
    adView.setNativeAd(nativeAd)
    
    Log.d("NativeAdComposable", "Native ad view populated and registered")
}
