package com.barakwebsoft.shopzen.integration

import com.barakwebsoft.shopzen.core.navigation.ShopZenRoutes
import com.barakwebsoft.shopzen.core.policy.ProtectedScreenPolicy
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Ad placement gate regression tests (SZ-060, SZ-052).
 * Verifies strict policy enforcement across all navigation destinations:
 * Ads must NEVER appear on Market Mode, Settings, About, Support, Debug Tools, Budget screens,
 * or Purchase/Billing screens.
 */
class AdPlacementGateRegressionTest {

    @Test
    fun protectedRoutes_strictlyProhibitAds_regardlessOfParameters() {
        val protectedRoutes = listOf(
            ShopZenRoutes.MARKET_MODE,
            "market_mode/list-123",
            "market_mode/list-456?refresh=true",
            ShopZenRoutes.SETTINGS,
            ShopZenRoutes.ABOUT,
            ShopZenRoutes.SUPPORT,
            ShopZenRoutes.DEBUG_TOOLS,
            "budget",
            "budget/list-123",
            "budget_metrics/list-123",
            "purchase",
            "billing",
            "remove_ads",
            "subscription"
        )

        for (route in protectedRoutes) {
            assertTrue("Route '$route' must be detected as protected", ProtectedScreenPolicy.isProtectedDestination(route))
            assertFalse("canShowAd must strictly return false for protected route '$route'", ProtectedScreenPolicy.canShowAd(route))
        }
    }

    @Test
    fun protectedScreenNames_strictlyIdentified() {
        val protectedScreens = listOf(
            "MARKET_MODE",
            "market_mode",
            "SETTINGS",
            "settings",
            "ABOUT",
            "SUPPORT",
            "DEBUG_TOOLS",
            "BUDGET",
            "FINANCIAL_METRICS",
            "PURCHASE",
            "BILLING",
            "REMOVE_ADS"
        )

        for (screen in protectedScreens) {
            assertTrue("Screen name '$screen' must be identified as protected", ProtectedScreenPolicy.isProtectedScreen(screen))
        }
    }

    @Test
    fun nullAndBlankRoutes_prohibitAds() {
        assertFalse("null route must never allow ads", ProtectedScreenPolicy.canShowAd(null))
        assertFalse("empty route must never allow ads", ProtectedScreenPolicy.canShowAd(""))
        assertFalse("blank route must never allow ads", ProtectedScreenPolicy.canShowAd("   "))
    }

    @Test
    fun approvedRoutes_permitAdPlacement() {
        val eligibleRoutes = listOf(
            ShopZenRoutes.HOME,
            ShopZenRoutes.LIST_DETAILS,
            ShopZenRoutes.CREATE_LIST,
            ShopZenRoutes.EDIT_LIST,
            ShopZenRoutes.ADD_EDIT_ITEM,
            ShopZenRoutes.HISTORY,
            ShopZenRoutes.HISTORICAL_DETAILS
        )

        for (route in eligibleRoutes) {
            assertTrue("Route '$route' is an approved ad placement surface", ProtectedScreenPolicy.canShowAd(route))
            assertFalse("Route '$route' is not a protected destination", ProtectedScreenPolicy.isProtectedDestination(route))
        }
    }
}
