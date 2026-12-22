# ShopZen — Google Play Console Declarations & Setup Guide

Extracted directly from the existing ShopZen repository (`app/build.gradle.kts`, `AndroidManifest.xml`, `docs/SECURITY.md`, `AboutScreen.kt`, `SupportScreen.kt`, `shopzen-website/`). Items marked **CONFIRM** have discrepancies or placeholder values in the codebase and must be finalized before production submission.

---

## 1. App Identity & Versioning

| Field | Value | Source |
|---|---|---|
| **Final App Name** | `ShopZen: Smart Shopping List` | Selected (28/30 chars) |
| **Package Name** | `com.barakwebsoft.shopzen` | `app/build.gradle.kts` |
| **Version Name** | `1.0` | `app/build.gradle.kts` |
| **Version Code** | `1` | `app/build.gradle.kts` |
| **Min SDK / Target SDK** | API 29 (Android 10) / API 37 | `app/build.gradle.kts` |
| **Developer Name** | `Barak WebSoft` | `AboutScreen.kt` |
| **Application Type** | App | Play Console |
| **Recommended Category** | `Shopping` | Validate against Play Console options |
| **Recommended Tags** | Shopping list, Grocery, Budgeting, Checklist, Productivity | Select up to 5 matching tags in Play Console |

## 2. Contact & Legal URLs

| Field | Value in Project | Status |
|---|---|---|
| **Developer Website** | `https://shopzen.barakwebsoft.com` | Verified across `AboutScreen.kt`, `SupportScreen.kt`, website README |
| **Support Email** | `support@barakwebsoft.com` (in `SupportScreen.kt`) / `connect@barakwebsoft.com` (in `shopzen-website/README.md`) | **CONFIRM** which mailbox is monitored and unify both |
| **Privacy Policy URL** | `https://shopzen.barakwebsoft.com/privacy-policy/` (website folder) vs. `https://shopzen.barakwebsoft.com/privacy.html` (`AboutScreen.kt`) vs. `https://barakwebsoft.com/shopzen/privacy-policy` (`docs/STORE_LISTING.md`) | **CONFIRM** canonical live HTTPS URL (must return 200 OK without login) |
| **Terms & Conditions URL** | `https://shopzen.barakwebsoft.com/terms.html` (`AboutScreen.kt`) | **CONFIRM** — no `terms.html` exists in `shopzen-website/` yet |

## 3. Monetization Declarations

| Declaration | Selection | Notes |
|---|---|---|
| **Contains Ads** | **Yes** | Google Mobile Ads (`play-services-ads`) banner ads on non-protected screens only (Home & History). **CRITICAL:** Replace sample AdMob App ID (`ca-app-pub-3940256099942544~3347511713`) in `AndroidManifest.xml` before production release. |
| **In-App Purchases / Subscriptions** | **Yes** | Yearly subscription product ID `remove_ads_yearly` via Google Play Billing (`play.billing`). Create and activate this subscription in Play Console and verify regional pricing, renewal terms, and grace period. |

## 4. Target Audience & Content Rating

- **Target Audience Recommendation:** 13+ / General audience (do **not** select children under 13 unless completing full Google Play Families Program compliance review).
- **Content Rating Questionnaire (IARC):** Utility/Shopping app with no user-generated public feeds, no violence, no gambling, no mature content, no location sharing. Expected result: **Everyone / PEGI 3 / Rated for 3+** (final rating comes from IARC questionnaire).

## 5. Data Safety Declaration (Summary from `docs/SECURITY.md`)

| Data Category | Data Type | Collected | Shared | Purpose / Handling |
|---|---|---|---|---|
| **Personal Info** | Name, Email, Phone, User IDs | No | No | No user accounts or login in MVP |
| **Financial Info** | Card / Payment / Purchase History | No | No | Handled exclusively by Google Play Billing |
| **App Activity** | Shopping lists, items, prices, budgets | No | No | Stored locally in Room SQLite (`shopzen.db`); never transmitted to Barak WebSoft |
| **Device or other IDs** | Advertising ID (`AD_ID`), IP Address | Yes (Google Mobile Ads SDK) | Yes (Google / AdMob) | Ad serving, frequency capping, fraud prevention, UMP consent |
| **Diagnostics** | Crash logs / performance metrics | No (no first-party analytics SDK) | SDK-level only if applicable | Verify current Play SDK Index disclosures for exact `play-services-ads` and `play.billing` versions |

- **Encrypted in transit:** Yes (HTTPS/TLS used by AdMob & Play Billing).
- **Deletion mechanism:** Local data is deleted by deleting lists/history in-app or clearing app storage / uninstalling.

## 6. App Access & Account Deletion

- **App Access:** All core functionality is available **without special login credentials**. Provide brief reviewer notes explaining how to test the Remove Ads subscription using a Play Console license tester account.
- **Account Deletion Policy Applicability:** **Not applicable** — ShopZen has no user account creation, login, or server-side user accounts in MVP.

## 7. Countries & Regions

- **Recommendation:** Roll out globally (all supported countries/regions) after confirming UMP consent configuration for EEA/UK/Switzerland and US state privacy regulations, and confirming `remove_ads_yearly` pricing availability in all target markets.
