package com.barakwebsoft.shopzen.core.monetization

import com.barakwebsoft.shopzen.core.navigation.ShopZenRoutes
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for [AdVisibilityPolicy] verifying route eligibility, form screen keyboard policy,
 * entitlement suppression, and UMP consent handling.
 */
class AdVisibilityPolicyTest {

    @Test
    fun isRouteEligible_returnsTrue_forApprovedScreens() {
        val approvedRoutes = listOf(
            ShopZenRoutes.HOME,
            ShopZenRoutes.LIST_DETAILS,
            ShopZenRoutes.listDetails("123"),
            ShopZenRoutes.CREATE_LIST,
            ShopZenRoutes.EDIT_LIST,
            ShopZenRoutes.editList("123"),
            ShopZenRoutes.ADD_EDIT_ITEM,
            ShopZenRoutes.addEditItem("123", "456"),
            ShopZenRoutes.HISTORY,
            ShopZenRoutes.HISTORICAL_DETAILS,
            ShopZenRoutes.historicalDetails("789")
        )

        for (route in approvedRoutes) {
            assertTrue("Route '$route' must be eligible", AdVisibilityPolicy.isRouteEligible(route))
        }
    }

    @Test
    fun isRouteEligible_returnsFalse_forProtectedAndNonContentScreens() {
        val protectedRoutes = listOf(
            ShopZenRoutes.MARKET_MODE,
            ShopZenRoutes.marketMode("123"),
            ShopZenRoutes.SETTINGS,
            ShopZenRoutes.ABOUT,
            ShopZenRoutes.SUPPORT,
            ShopZenRoutes.DEBUG_TOOLS,
            "purchase",
            "billing",
            "subscription",
            "remove_ads",
            "budget",
            null,
            "",
            "   "
        )

        for (route in protectedRoutes) {
            assertFalse("Route '$route' must not be eligible", AdVisibilityPolicy.isRouteEligible(route))
        }
    }

    @Test
    fun isKeyboardPolicySuppressed_suppressesFormScreensOnlyWhenKeyboardOpen() {
        val formRoutes = listOf(
            ShopZenRoutes.CREATE_LIST,
            ShopZenRoutes.editList("123"),
            ShopZenRoutes.ADD_EDIT_ITEM,
            ShopZenRoutes.addEditItem("123", "456")
        )

        for (route in formRoutes) {
            assertTrue("Form route '$route' must be suppressed when keyboard open", AdVisibilityPolicy.isKeyboardPolicySuppressed(route, isKeyboardVisible = true))
            assertFalse("Form route '$route' must NOT be suppressed when keyboard closed", AdVisibilityPolicy.isKeyboardPolicySuppressed(route, isKeyboardVisible = false))
        }

        // Non-form eligible routes (Home, List Details, History) should not be suppressed by keyboard visibility
        val nonFormRoutes = listOf(
            ShopZenRoutes.HOME,
            ShopZenRoutes.LIST_DETAILS,
            ShopZenRoutes.HISTORY
        )

        for (route in nonFormRoutes) {
            assertFalse("Non-form route '$route' should not be suppressed by keyboard", AdVisibilityPolicy.isKeyboardPolicySuppressed(route, isKeyboardVisible = true))
        }
    }

    @Test
    fun canShowBanner_evaluatesAllConditionsCorrectly() {
        val home = ShopZenRoutes.HOME
        val createList = ShopZenRoutes.CREATE_LIST
        val settings = ShopZenRoutes.SETTINGS

        // Baseline eligible
        assertTrue(AdVisibilityPolicy.canShowBanner(home, isAdsRemoved = false, canRequestAds = true, isKeyboardVisible = false))
        assertTrue(AdVisibilityPolicy.canShowBanner(createList, isAdsRemoved = false, canRequestAds = true, isKeyboardVisible = false))

        // Ads removed entitlement
        assertFalse(AdVisibilityPolicy.canShowBanner(home, isAdsRemoved = true, canRequestAds = true))

        // Consent missing
        assertFalse(AdVisibilityPolicy.canShowBanner(home, isAdsRemoved = false, canRequestAds = false))

        // Protected destination
        assertFalse(AdVisibilityPolicy.canShowBanner(settings, isAdsRemoved = false, canRequestAds = true))

        // Keyboard open on form screen
        assertFalse(AdVisibilityPolicy.canShowBanner(createList, isAdsRemoved = false, canRequestAds = true, isKeyboardVisible = true))
    }
}
