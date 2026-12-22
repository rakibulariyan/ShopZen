# ShopZen — Asset Validation Report

Validated automatically with Python Pillow (`13.0.0`) and visual inspection on generated files inside `play-store-assets/`.

## 1. Google Play Store Text Metadata Validation

| Field | Google Play Limit | Actual Length | Status |
|---|---|---|---|
| **App Title** (`ShopZen: Smart Shopping List`) | ≤ 30 chars | 28 chars | PASS |
| **Short Description** | ≤ 80 chars | 72 chars | PASS |
| **Full Description** (`listing/full-description.txt`) | ≤ 4,000 chars | 3,712 chars | PASS |
| **Release Notes** (`listing/release-notes.txt`) | ≤ 500 chars | 494 chars | PASS |

## 2. Graphic Asset Dimension, Mode & File Size Validation

| Asset Path | Dimensions | Mode | Size | Play Spec | Status |
|---|---|---|---|---|---|
| `icon/play-store-icon-512x512.png` | 512 × 512 | RGBA (32-bit) | 31.2 KB | 512×512 PNG, ≤ 1 MB, no baked corners | PASS |
| `feature-graphic/feature-graphic-1024x500.png` | 1024 × 500 | RGB (24-bit) | 146.9 KB | 1024×500 PNG no alpha, ≤ 15 MB | PASS |
| `feature-graphic/concept-01.png` | 1024 × 500 | RGB (24-bit) | 146.9 KB | Concept 1 (Selected final) | PASS |
| `feature-graphic/concept-02.png` | 1024 × 500 | RGB (24-bit) | 79.9 KB | Concept 2 (Light theme) | PASS |
| `feature-graphic/concept-03.png` | 1024 × 500 | RGB (24-bit) | 96.2 KB | Concept 3 (Split emerald) | PASS |
| `screenshots/phone/01-hero.png` | 1080 × 1920 | RGB (24-bit) | 210.1 KB | 9:16 PNG no alpha, ≤ 8 MB | PASS |
| `screenshots/phone/02-shopping-lists.png` | 1080 × 1920 | RGB (24-bit) | 245.6 KB | 9:16 PNG no alpha, ≤ 8 MB | PASS |
| `screenshots/phone/03-budget.png` | 1080 × 1920 | RGB (24-bit) | 245.6 KB | 9:16 PNG no alpha, ≤ 8 MB | PASS |
| `screenshots/phone/04-add-item.png` | 1080 × 1920 | RGB (24-bit) | 201.8 KB | 9:16 PNG no alpha, ≤ 8 MB | PASS |
| `screenshots/phone/05-shopping-progress.png` | 1080 × 1920 | RGB (24-bit) | 247.5 KB | 9:16 PNG no alpha, ≤ 8 MB | PASS |
| `screenshots/phone/06-history.png` | 1080 × 1920 | RGB (24-bit) | 252.0 KB | 9:16 PNG no alpha, ≤ 8 MB | PASS |
| `screenshots/phone/07-offline.png` | 1080 × 1920 | RGB (24-bit) | 231.8 KB | 9:16 PNG no alpha, ≤ 8 MB | PASS |
| `screenshots/phone/08-personalization.png` | 1080 × 1920 | RGB (24-bit) | 270.4 KB | 9:16 PNG no alpha, ≤ 8 MB | PASS |

## 3. Branding & Marketing Asset Validation

| Asset Path | Dimensions | Mode | Size | Status |
|---|---|---|---|---|
| `branding/logo.svg` | Vector (420 × 100) | SVG | — | PASS |
| `branding/logo-transparent.png` | 1200 × 300 | RGBA | ~33.5 KB | PASS |
| `branding/logo-light.png` | 1200 × 300 | RGB | ~34.7 KB | PASS |
| `branding/logo-dark.png` | 1200 × 300 | RGB | ~34.0 KB | PASS |
| `marketing/facebook-post.png` | 1080 × 1080 | RGB | 217.4 KB | PASS |
| `marketing/instagram-post.png` | 1080 × 1350 | RGB | 157.6 KB | PASS |
| `marketing/facebook-cover.png` | 1640 × 624 | RGB | 224.6 KB | PASS |
| `marketing/story-promotion.png` | 1080 × 1920 | RGB | 184.9 KB | PASS |
| `marketing/website-hero.png` | 1600 × 900 | RGB | 189.7 KB | PASS |
| `source/editable-design-assets/shopzen-icon.svg` | Vector (512 × 512) | SVG | — | PASS |
| `source/editable-design-assets/apple-touch-icon.png` | 180 × 180 | RGBA | 15.9 KB | PASS |
| `source/editable-design-assets/favicon-32x32.png` | 32 × 32 | RGBA | 1.9 KB | PASS |
| `source/editable-design-assets/favicon-16x16.png` | 16 × 16 | RGBA | 0.7 KB | PASS |

## 4. Visual QA Refinements Applied
1. Replaced basket handle line-joint arc with smooth overlapping ellipses in `play-store-icon-512x512.png` (and all badges) to eliminate tiny hairline diagonal ticks.
2. Re-balanced dual-phone horizontal placement in `08-personalization.png` for cleaner right-edge margin.
3. Increased vertical spacing between `ShopZen` wordmark and tagline in `logo-*.png` so the `p` descender does not touch the tagline.

## 5. Screenshot Authenticity Note
All 8 phone screenshots (`screenshots/phone/01-hero.png` … `08-personalization.png`) and `screenshots/raw/*.png` are **high-fidelity rendered UI mockups** built strictly from ShopZen's verified Compose source code, Material 3 Botanical color tokens, and implemented screens (no ads, no debug indicators, no fabricated features). If you want raw live Android device captures prior to uploading to Google Play Console, capture them on an emulator/physical phone using a clean sample dataset and drop them into `screenshots/raw/`.
