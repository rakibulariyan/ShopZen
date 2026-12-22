package com.barakwebsoft.shopzen.core.ui.components

import com.barakwebsoft.shopzen.core.monetization.AdVisibilityPolicy
import com.barakwebsoft.shopzen.core.navigation.ShopZenRoutes
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Verification test suite for SafeAdPlacementContainer & AdVisibilityPolicy:
 * Validates that ads are strictly prohibited on protected screens (Market Mode, Settings, About, Support,
 * Budget screen, Purchase/Billing), and permitted on eligible surfaces (Home, List Details, New/Edit List,
 * Add/Edit Item, History, Historical Details) when consent is granted, Remove Ads is not active,
 * and soft keyboard policy does not suppress banner display.
 */
class SafeAdPlacementContainerTest {

    private fun simulateContainer(
        route: String?,
        isAdsRemoved: Boolean = false,
        canRequestAds: Boolean = true,
        isKeyboardVisible: Boolean = false
    ): Boolean {
        return AdVisibilityPolicy.canShowBanner(
            route = route,
            isAdsRemoved = isAdsRemoved,
            canRequestAds = canRequestAds,
            isKeyboardVisible = isKeyboardVisible
        )
    }

    @Test
    fun protectedScreen_marketMode_neverRendersAd() {
        val patternRoute = ShopZenRoutes.MARKET_MODE
        val instantiatedRoute = ShopZenRoutes.marketMode("list-123")

        assertFalse("Pattern route must never emit ad", simulateContainer(patternRoute))
        assertFalse("Instantiated Market Mode route must never emit ad", simulateContainer(instantiatedRoute))
    }

    @Test
    fun protectedScreen_settingsAboutSupport_neverRendersAd() {
        val protectedRoutes = listOf(
            ShopZenRoutes.SETTINGS,
            ShopZenRoutes.ABOUT,
            ShopZenRoutes.SUPPORT,
            ShopZenRoutes.DEBUG_TOOLS
        )
        for (route in protectedRoutes) {
            assertFalse("Protected route '$route' must never emit ad", simulateContainer(route))
        }
    }

    @Test
    fun protectedScreen_budgetAndFinancialMetrics_neverRendersAd() {
        val budgetRoutes = listOf("budget", "budget/summary", "budget/breakdown", "/budget/")
        for (route in budgetRoutes) {
            assertFalse("Budget screen '$route' must never emit ad", simulateContainer(route))
        }
    }

    @Test
    fun protectedScreen_purchaseAndBilling_neverRendersAd() {
        val billingRoutes = listOf("purchase", "purchase/remove_ads", "billing", "remove_ads", "subscription")
        for (route in billingRoutes) {
            assertFalse("Billing screen '$route' must never emit ad", simulateContainer(route))
        }
    }

    @Test
    fun eligibleScreens_permitAdPlacementWhenKeyboardClosed() {
        val eligibleRoutes = listOf(
            ShopZenRoutes.HOME,
            ShopZenRoutes.LIST_DETAILS,
            ShopZenRoutes.listDetails("list-123"),
            ShopZenRoutes.CREATE_LIST,
            ShopZenRoutes.editList("list-123"),
            ShopZenRoutes.ADD_EDIT_ITEM,
            ShopZenRoutes.addEditItem("list-123", "item-456"),
            ShopZenRoutes.HISTORY,
            ShopZenRoutes.historicalDetails("history-123")
        )

        for (route in eligibleRoutes) {
            val shouldEmit = simulateContainer(route, isAdsRemoved = false, canRequestAds = true, isKeyboardVisible = false)
            assertTrue("Eligible route '$route' must permit ad placement", shouldEmit)
        }
    }

    @Test
    fun formScreens_suppressBannerWhenKeyboardIsOpen() {
        val formRoutes = listOf(
            ShopZenRoutes.CREATE_LIST,
            ShopZenRoutes.editList("list-123"),
            ShopZenRoutes.ADD_EDIT_ITEM,
            ShopZenRoutes.addEditItem("list-123", "item-456")
        )

        for (route in formRoutes) {
            val shouldEmit = simulateContainer(route, isAdsRemoved = false, canRequestAds = true, isKeyboardVisible = true)
            assertFalse("Form route '$route' must suppress ad banner when keyboard is open", shouldEmit)
        }
    }

    @Test
    fun entitlementActive_whenRemoveAdsPurchased_neverRendersAdEvenOnHome() {
        val homeRoute = ShopZenRoutes.HOME
        val shouldEmit = simulateContainer(homeRoute, isAdsRemoved = true, canRequestAds = true)
        assertFalse("Active Remove Ads entitlement must completely suppress ad rendering", shouldEmit)
    }

    @Test
    fun consentNotGranted_whenCanRequestAdsIsFalse_neverRendersAdEvenOnHome() {
        val homeRoute = ShopZenRoutes.HOME
        val shouldEmit = simulateContainer(homeRoute, isAdsRemoved = false, canRequestAds = false)
        assertFalse("Missing UMP consent must completely suppress ad rendering", shouldEmit)
    }

    @Test
    fun nullOrBlankRoute_neverRendersAd() {
        assertFalse("Null route must never emit ad", simulateContainer(null))
        assertFalse("Blank route must never emit ad", simulateContainer("   "))
        assertFalse("Empty route must never emit ad", simulateContainer(""))
    }
}
