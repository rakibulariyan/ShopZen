package com.barakwebsoft.shopzen.core.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError

/**
 * Official Google sample banner ad unit ID for development and testing.
 */
const val TEST_BANNER_AD_UNIT_ID = "ca-app-pub-3940256099942544/6300978111"

/**
 * Material 3 Composable hosting an Anchored Adaptive AdMob banner [AdView].
 *
 * Requirements & Optimization:
 * 1. Dynamically computes the Google Mobile Ads SDK Anchored Adaptive Banner size
 *    based on available screen width.
 * 2. Reserves layout height to prevent content jumps during loading.
 * 3. Gracefully collapses (height 0) on ad load failures or offline state.
 * 4. Retains [AdView] instance across recompositions and keyboard state changes
 *    to prevent duplicate ad requests.
 * 5. Cleanly disposes [AdView] resources when removed from composition.
 */
@Composable
fun AdMobBannerView(
    modifier: Modifier = Modifier,
    adUnitId: String = TEST_BANNER_AD_UNIT_ID,
    customAdSize: AdSize? = null,
    onAdLoaded: () -> Unit = {},
    onAdFailedToLoad: (LoadAdError) -> Unit = {}
) {
    if (LocalInspectionMode.current) {
        // Compose Preview fallback
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(50.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "AdMob Adaptive Banner Preview",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    val context = LocalContext.current
    val density = LocalDensity.current

    var adLoaded by remember { mutableStateOf(false) }
    var adFailed by remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        val widthDp = maxWidth.value.toInt()

        val adSize = remember(widthDp, customAdSize) {
            customAdSize ?: if (widthDp > 0) {
                AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, widthDp)
            } else {
                AdSize.BANNER
            }
        }

        val calculatedHeightDp = remember(adSize, density.density) {
            val pxHeight = adSize.getHeightInPixels(context)
            if (pxHeight > 0) (pxHeight / density.density).dp else 50.dp
        }

        // If ad load failed, collapse container to 0.dp so no blank white gap is left on screen
        val effectiveHeight = if (adFailed) 0.dp else calculatedHeightDp

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(effectiveHeight),
            contentAlignment = Alignment.Center
        ) {
            val adView = remember(context, adUnitId, adSize) {
                AdView(context).apply {
                    setAdSize(adSize)
                    setAdUnitId(adUnitId)
                    adListener = object : AdListener() {
                        override fun onAdLoaded() {
                            adLoaded = true
                            adFailed = false
                            onAdLoaded()
                        }

                        override fun onAdFailedToLoad(error: LoadAdError) {
                            adLoaded = false
                            adFailed = true
                            onAdFailedToLoad(error)
                        }
                    }
                    try {
                        loadAd(AdRequest.Builder().build())
                    } catch (_: Throwable) {
                        adFailed = true
                    }
                }
            }

            DisposableEffect(adView) {
                onDispose {
                    try {
                        adView.destroy()
                    } catch (_: Throwable) {}
                }
            }

            if (!adFailed) {
                AndroidView(
                    modifier = Modifier.fillMaxWidth(),
                    factory = { adView }
                )
            }
        }
    }
}

/**
 * Reusable alias for [AdMobBannerView] emphasizing Anchored Adaptive Banner integration.
 */
@Composable
fun AdaptiveBannerAd(
    modifier: Modifier = Modifier,
    adUnitId: String = TEST_BANNER_AD_UNIT_ID,
    onAdLoaded: () -> Unit = {},
    onAdFailedToLoad: (LoadAdError) -> Unit = {}
) {
    AdMobBannerView(
        modifier = modifier,
        adUnitId = adUnitId,
        onAdLoaded = onAdLoaded,
        onAdFailedToLoad = onAdFailedToLoad
    )
}
