package com.barakwebsoft.shopzen.core.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Reusable layout Scaffold component for ShopZen screens that seamlessly incorporates
 * anchored adaptive banner advertising and keyboard visibility handling.
 *
 * Placed in [core/ui/components] per architecture specifications to ensure uniform,
 * policy-compliant ad placement across all eligible screens.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdAwareScaffold(
    currentRoute: String?,
    modifier: Modifier = Modifier,
    isAdsRemoved: Boolean = false,
    canRequestAds: Boolean = true,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    snackbarHost: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    floatingActionButtonPosition: FabPosition = FabPosition.End,
    contentWindowInsets: WindowInsets = ScaffoldDefaults.contentWindowInsets,
    adUnitId: String = TEST_BANNER_AD_UNIT_ID,
    content: @Composable (PaddingValues) -> Unit
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = topBar,
        bottomBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
                SafeAdPlacementContainer(
                    currentRoute = currentRoute,
                    isAdsRemoved = isAdsRemoved,
                    canRequestAds = canRequestAds
                ) {
                    AdMobBannerView(adUnitId = adUnitId)
                }
                bottomBar()
            }
        },
        snackbarHost = snackbarHost,
        floatingActionButton = floatingActionButton,
        floatingActionButtonPosition = floatingActionButtonPosition,
        contentWindowInsets = contentWindowInsets,
        content = content
    )
}
