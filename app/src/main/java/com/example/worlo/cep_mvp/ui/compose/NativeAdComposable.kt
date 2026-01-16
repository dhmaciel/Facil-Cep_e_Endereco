package com.example.worlo.cep_mvp.ui.compose

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.example.worlo.cep_mvp.BuildConfig
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.nativead.NativeAd

/**
 * Compose-native implementation of AdMob Native Ad
 * Uses pure Compose components instead of AndroidView
 */
@Composable
fun NativeAdComposable(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var nativeAd by remember { mutableStateOf<NativeAd?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    // Load ad
    DisposableEffect(Unit) {
        Log.d("NativeAdComposable", "Starting to load native ad")
        
        val adLoader = AdLoader.Builder(context, BuildConfig.NATIVE_AD_UNIT_ID)
            .forNativeAd { ad ->
                nativeAd?.destroy()
                nativeAd = ad
                isLoading = false
                Log.d("NativeAdComposable", "Native ad loaded successfully")
            }
            .withAdListener(object : AdListener() {
                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                    isLoading = false
                    Log.e("NativeAdComposable", "Failed to load native ad: ${loadAdError.message}")
                }
            })
            .build()

        adLoader.loadAd(AdRequest.Builder().build())

        onDispose {
            Log.d("NativeAdComposable", "Disposing native ad")
            nativeAd?.destroy()
        }
    }

    // Show loading or ad
    when {
        isLoading -> {
            // Optional: Show loading indicator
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
        nativeAd != null -> {
            NativeAdContent(
                nativeAd = nativeAd!!,
                modifier = modifier
            )
        }
    }
}

/**
 * Renders the native ad content using Compose
 */
@Composable
private fun NativeAdContent(
    nativeAd: NativeAd,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Ad badge
            Surface(
                shape = RoundedCornerShape(4.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Text(
                    text = "Anúncio",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }

            // Header row (icon + headline + rating)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                // App icon
                nativeAd.icon?.drawable?.let { drawable ->
                    val bitmap = drawable.toBitmap()
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "Ad icon",
                        modifier = Modifier
                            .size(48.dp)
                            .padding(end = 12.dp),
                        contentScale = ContentScale.Fit
                    )
                }

                // Headline, advertiser, and rating
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    // Headline
                    nativeAd.headline?.let { headline ->
                        Text(
                            text = headline,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Star rating and advertiser
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        nativeAd.starRating?.let { rating ->
                            if (rating > 0) {
                                Text(
                                    text = "★".repeat(rating.toInt()),
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                        }

                        nativeAd.advertiser?.let { advertiser ->
                            Text(
                                text = advertiser,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Body text
            nativeAd.body?.let { body ->
                Text(
                    text = body,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }

            // Media content (if available)
            // Note: MediaView requires AndroidView, so we skip it for pure Compose
            // You can add images if needed using nativeAd.images

            // Call to action button
            nativeAd.callToAction?.let { ctaText ->
                Button(
                    onClick = { 
                        // The click is handled by AdMob SDK
                        Log.d("NativeAdComposable", "CTA clicked")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = ctaText,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
