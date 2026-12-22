# ShopZen — Development Tasks

> Status values: `NOT STARTED`, `IN PROGRESS`, `BLOCKED`, `DONE`. Mark `DONE` only after implementation and the stated verification have been completed. Update this file as tasks are verified.

## Phase 0 — Project inspection and foundation
- [x] SZ-001 Inspect existing Android Studio project, Gradle configuration, package IDs and Git status.
- [x] SZ-002 Confirm application ID/namespace, SDK configuration and compatible toolchain versions.
- [x] SZ-003 Establish package/module structure and dependency conventions without unnecessary modules.
- [x] SZ-004 Implement Material 3 theme tokens, typography and light/dark/system theme foundation.
- [x] SZ-005 Establish navigation shell and app-level UI state handling.
- [x] SZ-006 Verify debug build and document actual setup.

## Phase 1 — Local data foundation
- [x] SZ-010 Define Room entities, relationships, indices and schema export.
- [x] SZ-011 Implement DAOs and observable queries.
- [x] SZ-012 Implement repositories and domain models/mappers.
- [x] SZ-013 Implement database migrations and migration tests.
- [x] SZ-014 Implement DataStore preferences.
- [x] SZ-015 Test CRUD, foreign keys, transactions and persistence.

## Phase 2 — Shopping list workflows
- [x] SZ-020 Home list overview and empty state.
- [x] SZ-021 Create, edit, archive and delete shopping lists.
- [x] SZ-022 Duplicate list with new IDs and reset purchase state/prices.
- [x] SZ-023 List details and item ordering.
- [x] SZ-024 Add, edit and delete shopping items.
- [x] SZ-025 Categories and category selection.
- [x] SZ-026 Search and filtering.
- [x] SZ-027 Validate critical list/item flows with tests.

## Phase 3 — Market Mode and budget
- [x] SZ-030 Implement exact money and quantity calculation utilities.
- [x] SZ-031 Implement purchased/pending item state and undo.
- [x] SZ-032 Implement Market Mode, large touch targets and haptic feedback.
- [x] SZ-033 Implement actual price entry.
- [x] SZ-034 Implement budget summary, over-budget warning and unpriced-item handling.
- [x] SZ-035 Ensure Market Mode, Add/Edit Item and Budget screens contain no ads.
- [x] SZ-036 Test rounding, zero-decimal currencies, large values and edge cases.

## Phase 4 — History and settings
- [x] SZ-040 Implement atomic archive and immutable history snapshots.
- [x] SZ-041 Implement history list and historical detail screens.
- [x] SZ-042 Implement currency selection per list and locale-based default.
- [x] SZ-043 Implement appearance and app preferences.
- [x] SZ-044 Implement data export/import only if confirmed in the approved MVP scope (Resolved: Deferred to V1 per ADR-014 and PRD Section 7).
- [x] SZ-045 Test archive, snapshot integrity and deletion behavior.

## Phase 5 — Monetization
- [x] SZ-050 Verify current Google Mobile Ads SDK and UMP integration guidance.
- [x] SZ-051 Implement consent flow and privacy-safe ad initialization.
- [x] SZ-052 Add ads only to approved placements; never in protected screens.
- [x] SZ-053 Verify current Google Play Billing integration guidance.
- [x] SZ-054 Implement yearly Remove Ads entitlement using Play-provided localized price.
- [x] SZ-055 Handle pending, purchased, cancelled, expired, restored and unavailable states.
- [x] SZ-056 Test billing/ad behavior; do not trust a local boolean as purchase proof.

## Phase 6 — Release readiness
- [x] SZ-060 Complete critical journey and regression tests.
- [x] SZ-061 Review accessibility, small screens, theme and performance.
- [x] SZ-062 Review privacy disclosures, permissions and Data safety declarations.
- [x] SZ-063 Verify current Play target API and store requirements.
- [ ] SZ-064 Configure release signing securely and verify AAB (Skipped per user instruction; handover signing runbook documented in `docs/PRODUCTION_CHECKLIST.md`).
- [x] SZ-065 Prepare store listing assets and release notes.
- [x] SZ-066 Complete production checklist and release handover.
- [x] SZ-067 Design and implement ShopZen app icon & splash screen (Adaptive icon, monochrome dynamic theme, legacy mipmaps, Play Store 512px icon, Android 12+ SplashScreen API).
- [x] SZ-068 Build ShopZen official static website (shopzen.barakwebsoft.com) with HTML5, CSS3, vanilla JS, SEO metadata, interactive app preview mockups, Hostinger .htaccess, and audited Google Play HTML Privacy Policy.
- [x] SZ-069 Fix Home Screen empty-state duplicate Create List CTA (conditionally render FAB only when lists are loaded and non-empty; preserve single CTA in empty state).
- [x] SZ-070 Fix oversized top header and vertical spacing (eliminate duplicated status bar insets across Scaffold/NavHost, implement shared ShopZenHomeTopBar/ShopZenScreenTopBar, harmonize background container colors).
- [x] SZ-071 Fix Android status bar icon visibility in Light Theme (dynamically update status bar icon appearance in ShopZenTheme via WindowInsetsControllerCompat on startup and settings theme toggles).
- [x] SZ-072 Implement About screen, Support screen, Header Debug Symbol (restricted to BuildConfig.DEBUG), and Settings "Made in India 🇮🇳 By Barak WebSoft" branding footer.
- [x] SZ-073 Global AdMob Banner Optimization & Keyboard-Aware Placement (Fixed home list ad disappearance, created centralized AdVisibilityPolicy, Anchored Adaptive Banner, AdAwareScaffold, KeyboardVisibilityObserver, expanded eligible placements to Home, List Details, New/Edit List, Add/Edit Item, History, Historical Details, and suppressed ads on protected screens/open keyboard).
- [x] SZ-074 Master Android Production Release, R8 Shrinking, Security & Google Play Compliance Audit (Enabled R8 code and resource shrinking, configured ProGuard rules, audited manifest permissions & Data Safety rules, verified 16 KB page size compatibility, executed lintRelease, 299 unit tests, assembleRelease, and bundleRelease).

## Deferred / not MVP
- [ ] Future: widgets, voice item entry, templates, sharing/export enhancements.
- [ ] Future: family real-time sync and cloud backup.
- [ ] Future: barcode scanning and pantry/low-stock management.
- [ ] Explicitly avoid initially: AI assistant, grocery delivery marketplace, live retailer price comparison, retailer integrations and currency conversion.

## Current task
- **Current:** Completed Master Android Production Release Audit (`SZ-074`).
- **Next:** Upload generated AAB (`app/build/outputs/bundle/release/app-release.aab`) to Google Play Console Internal / Closed Testing track.
- **Blockers:** None. All 299 unit/integration tests passing. Release builds (`assembleRelease`, `bundleRelease`, `lintRelease`) verified.
