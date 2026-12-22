package com.barakwebsoft.shopzen.core.monetization

import com.barakwebsoft.shopzen.core.policy.ProtectedScreenPolicy

/**
 * Centralized policy governing AdMob banner advertisement eligibility and visibility
 * across all ShopZen navigation routes and runtime interaction states.
 *
 * Implements PRD Section 5 & 6, AdMob policy guidelines, and keyboard-aware safety rules:
 * 1. Screen Eligibility: Ads allowed on Lists overview (Home), List Details, New List, Edit List,
 *    Add/Edit Item, History, and Historical Details.
 * 2. Protected Screens: Ads strictly forbidden on Market Mode, Settings, About, Support,
 *    Debug Tools, Budget, and Billing/Purchase flows.
 * 3. Entitlement & Consent: Ads disabled for verified premium users (`isAdsRemoved`) or
 *    when UMP ad consent is not granted (`canRequestAds == false`).
 * 4. Keyboard Safety: Banner is hidden on form input screens when the IME keyboard is visible
 *    to preserve input field focus, scrollability, action button access, and prevent accidental clicks.
 */
object AdVisibilityPolicy {

    /**
     * Set of route prefixes that are explicitly eligible to display anchored banner advertisements.
     */
    val ELIGIBLE_ROUTE_PREFIXES: Set<String> = setOf(
        "home",
        "list_details",
        "create_list",
        "edit_list",
        "add_edit_item",
        "history",
        "historical_details"
    )

    /**
     * Set of route prefixes corresponding to form screens with keyboard input fields
     * where ads must be suppressed while the soft keyboard is open.
     */
    val FORM_INPUT_ROUTE_PREFIXES: Set<String> = setOf(
        "create_list",
        "edit_list",
        "add_edit_item"
    )

    /**
     * Checks if a destination route is eligible for displaying banner advertisements.
     *
     * @param route The navigation route string (e.g., "home", "list_details/123", "add_edit_item/123?itemId=456")
     * @return true if the route matches an eligible destination and is not protected, false otherwise.
     */
    fun isRouteEligible(route: String?): Boolean {
        if (route.isNullOrBlank()) return false

        // Check if route is protected by ProtectedScreenPolicy
        if (ProtectedScreenPolicy.isProtectedDestination(route)) {
            return false
        }

        val cleanRoute = route.substringBefore('?').trim().trim('/')
        if (cleanRoute.isEmpty()) return false

        val baseRoute = cleanRoute.substringBefore('/')

        return ELIGIBLE_ROUTE_PREFIXES.any { prefix ->
            baseRoute.equals(prefix, ignoreCase = true) ||
                cleanRoute.equals(prefix, ignoreCase = true)
        }
    }

    /**
     * Determines whether keyboard presence should suppress ad banner display for the given route.
     *
     * On form input screens (Add/Edit Item, New/Edit List), open keyboard consumes screen height
     * and poses high accidental-click risk near interactive text fields and submit buttons.
     */
    fun isKeyboardPolicySuppressed(route: String?, isKeyboardVisible: Boolean): Boolean {
        if (!isKeyboardVisible || route.isNullOrBlank()) return false

        val cleanRoute = route.substringBefore('?').trim().trim('/')
        val baseRoute = cleanRoute.substringBefore('/')

        return FORM_INPUT_ROUTE_PREFIXES.any { prefix ->
            baseRoute.equals(prefix, ignoreCase = true) ||
                cleanRoute.equals(prefix, ignoreCase = true)
        }
    }

    /**
     * Master decision function for banner ad visibility.
     *
     * @param route Current navigation destination route.
     * @param isAdsRemoved Whether user holds an active Remove Ads purchase.
     * @param canRequestAds Whether UMP consent allows requesting ads.
     * @param isKeyboardVisible Whether the soft keyboard is currently open.
     * @return true if an anchored banner ad should be mounted and rendered, false otherwise.
     */
    fun canShowBanner(
        route: String?,
        isAdsRemoved: Boolean,
        canRequestAds: Boolean,
        isKeyboardVisible: Boolean = false
    ): Boolean {
        if (isAdsRemoved) return false
        if (!canRequestAds) return false
        if (!isRouteEligible(route)) return false
        if (isKeyboardPolicySuppressed(route, isKeyboardVisible)) return false

        return true
    }
}
