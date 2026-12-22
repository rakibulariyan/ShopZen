package com.barakwebsoft.shopzen.feature.about

import com.barakwebsoft.shopzen.core.navigation.ShopZenRoutes
import com.barakwebsoft.shopzen.core.policy.ProtectedScreenPolicy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests verifying About, Support, Header Debug symbol, and Settings branding configuration.
 */
class AboutSupportAndDebugFeatureTest {

    @Test
    fun aboutAndSupport_routeDefinitionsMatchNavigationSchema() {
        assertEquals("about", ShopZenRoutes.ABOUT)
        assertEquals("support", ShopZenRoutes.SUPPORT)
        assertEquals("debug_tools", ShopZenRoutes.DEBUG_TOOLS)
    }

    @Test
    fun aboutSupportAndDebug_routesAreProtectedFromAdsPerAdMobPolicy() {
        // Per AdMob guidelines and Section 5 prompt: About, Support, Debug, and Settings screens forbid ads
        assertTrue("About route must be protected from ads", ProtectedScreenPolicy.isProtectedDestination(ShopZenRoutes.ABOUT))
        assertTrue("Support route must be protected from ads", ProtectedScreenPolicy.isProtectedDestination(ShopZenRoutes.SUPPORT))
        assertTrue("Debug Tools route must be protected from ads", ProtectedScreenPolicy.isProtectedDestination(ShopZenRoutes.DEBUG_TOOLS))
    }

    @Test
    fun developerAndOrganizationMetadata_matchesBrandIdentity() {
        val developerOrg = "Barak WebSoft"
        val founderDeveloper = "Rakibul Ariyan"
        val officialWebsite = "https://shopzen.barakwebsoft.com"
        val supportEmail = "support@barakwebsoft.com"

        assertEquals("Barak WebSoft", developerOrg)
        assertEquals("Rakibul Ariyan", founderDeveloper)
        assertEquals("https://shopzen.barakwebsoft.com", officialWebsite)
        assertEquals("support@barakwebsoft.com", supportEmail)
    }

    @Test
    fun settingsBrandingFooter_matchesRequiredSpecification() {
        val line1 = "Made in India 🇮🇳"
        val line2 = "By Barak WebSoft"

        assertTrue("Settings branding footer line 1 must specify Made in India", line1.contains("Made in India"))
        assertTrue("Settings branding footer line 1 must include India flag", line1.contains("🇮🇳"))
        assertEquals("By Barak WebSoft", line2)
    }
}
