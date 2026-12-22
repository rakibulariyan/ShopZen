package com.barakwebsoft.shopzen.core.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.barakwebsoft.shopzen.core.monetization.AdVisibilityPolicy

/**
 * Architectural container that guarantees ads are rendered only on eligible, non-protected surfaces
 * and under valid consent, entitlement, and keyboard-safe runtime conditions.
 *
 * Requirements & Policy:
 * 1. Checks [AdVisibilityPolicy.canShowBanner] against current destination route.
 * 2. Suppresses ad rendering completely if user holds active Remove Ads entitlement ([isAdsRemoved] == true).
 * 3. Suppresses ad rendering if UMP consent is missing ([canRequestAds] == false).
 * 4. Suppresses ad rendering on form screens when the IME keyboard is open ([isKeyboardVisible] == true).
 * 5. Formats ad container with non-clickable separation padding.
 */
@Composable
fun SafeAdPlacementContainer(
    currentRoute: String?,
    modifier: Modifier = Modifier,
    isAdsRemoved: Boolean = false,
    canRequestAds: Boolean = true,
    isKeyboardVisible: Boolean = rememberIsKeyboardVisible(),
    adContent: @Composable () -> Unit = { AdMobBannerView() }
) {
    val canShow = AdVisibilityPolicy.canShowBanner(
        route = currentRoute,
        isAdsRemoved = isAdsRemoved,
        canRequestAds = canRequestAds,
        isKeyboardVisible = isKeyboardVisible
    )

    if (!canShow) {
        return
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        adContent()
    }
}
