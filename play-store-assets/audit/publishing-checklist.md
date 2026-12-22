# ShopZen — Google Play Publishing Checklist

**Current Readiness Status:** **ASSETS READY — PRE-RELEASE CODE/LEGAL ITEMS PENDING**

---

## A. Completed Deliverables (Ready to Upload / Use)
- [x] Selected ASO title (`ShopZen: Smart Shopping List`, 28/30 chars) + 5 evaluated alternatives
- [x] Selected short description (72/80 chars) + 5 alternatives
- [x] Full Play Store description (`3,712 / 4,000` chars) accurately distinguishing offline core vs. internet-dependent SDKs
- [x] Release notes (`494 / 500` chars) for v1.0 (`versionCode = 1`)
- [x] ASO strategy & Console declarations guide
- [x] Full-bleed `512 × 512` 32-bit PNG Play Store icon (no baked rounded corners)
- [x] Brand SVGs, transparent/light/dark PNG wordmarks, favicons & brand guidelines
- [x] 3 Feature Graphic concepts + selected final `1024 × 500` RGB PNG
- [x] 8 Portrait `1080 × 1920` phone screenshots + raw UI renders (no ads, no debug indicators)
- [x] Social & website marketing graphics + 20-second video storyboard

## B. Critical Pre-Release Items Found in Codebase (Must Resolve Before Production Upload)
- [ ] **Replace Test AdMob App ID:** `app/src/main/AndroidManifest.xml` still contains Google's sample test App ID (`ca-app-pub-3940256099942544~3347511713`). Replace with your production AdMob App ID and production banner ad unit IDs before publishing.
- [ ] **Unify Support Email:** `SupportScreen.kt` uses `support@barakwebsoft.com` while `shopzen-website/README.md` uses `connect@barakwebsoft.com`. Confirm the live monitored mailbox and update Play Console + app + website to match.
- [ ] **Canonical Privacy Policy URL:** Three different URLs appear across the repo:
  - `https://shopzen.barakwebsoft.com/privacy-policy/` (`shopzen-website/README.md`)
  - `https://shopzen.barakwebsoft.com/privacy.html` (`AboutScreen.kt`)
  - `https://barakwebsoft.com/shopzen/privacy-policy` (`docs/STORE_LISTING.md`)
  Confirm the live HTTPS URL (must return `200 OK` without login) and align everywhere.
- [ ] **Terms & Conditions Page:** `AboutScreen.kt` links to `https://shopzen.barakwebsoft.com/terms.html`, but no `terms.html` exists in `shopzen-website/`. Create and deploy it or remove the dead link.
- [ ] **Activate Subscription Product:** Create and activate `remove_ads_yearly` in Google Play Console with localized pricing and test via a license tester account.
- [ ] **Optional Live Device Screenshots:** If desired, replace the high-fidelity rendered mockups in `screenshots/raw/` with live device/emulator screenshots (clean sample data, no test ads) and re-frame.
- [ ] **Official Google Play Badge:** Download the official SVG/PNG badge from Google Play Brand Resource Center for final website/video use.
- [ ] **Existing Unit Test Alignment:** If switching from `ShopZen: Grocery List & Budget` to `ShopZen: Smart Shopping List`, update `docs/STORE_LISTING.md` and `StoreListingAndReleaseValidationTest.kt` in a dedicated code commit.

## C. Play Console Manual Submission Steps
1. Upload signed `app-release.aab` (verify release keystore & Play App Signing).
2. Complete **App content**: Privacy Policy, Ads (`Yes`), App Access (no login required), Content Rating (IARC), Target Audience (13+), Data Safety (per `console-declarations.md`).
3. Upload metadata from `listing/store-listing.md`, `listing/full-description.txt`, and `listing/release-notes.txt`.
4. Upload `icon/play-store-icon-512x512.png`, `feature-graphic/feature-graphic-1024x500.png`, and `screenshots/phone/01-hero.png` … `08-personalization.png`.
5. Run internal/closed testing track and verify AdMob UMP consent + Play Billing before promoting to production.
