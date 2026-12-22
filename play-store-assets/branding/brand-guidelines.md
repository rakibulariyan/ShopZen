# ShopZen — Brand Guidelines

**Brand Name:** ShopZen  
**Developer:** Barak WebSoft  
**Website:** https://shopzen.barakwebsoft.com  
**Tagline:** *Plan Smart. Shop Easy.*  
**Store Hero Headline:** *Shop Smarter. Spend Better.*  
**Footer:** Made in India — By Barak WebSoft.

---

## 1. Brand Personality
Smart • Minimal • Modern • Calm • Organized • Trustworthy

## 2. Color Palette (Extracted from `ui/theme/Color.kt`)

| Role | Token Name | Hex | RGB | Usage |
|---|---|---|---|---|
| **Primary (Brand Green)** | `ShopZenPrimary` | `#16845B` | `22, 132, 91` | Main actions, brand badge gradient start, light theme primary |
| **Primary Dark (Forest Green)** | `ShopZenPrimaryDark` | `#105C43` | `16, 92, 67` | Deep forest green emphasis, gradient end, dark surfaces |
| **Accent (Lime Green)** | `ShopZenAccent` | `#B8E986` | `184, 233, 134` | Checkmark emblem, dark theme primary, highlights |
| **Light Background** | `ShopZenLightBackground` | `#F7F9F7` | `247, 249, 247` | App & marketing light canvas |
| **Light Surface** | `ShopZenLightSurface` | `#FFFFFF` | `255, 255, 255` | Cards, sheets, elevated surfaces |
| **Light Surface Variant** | `ShopZenLightSurfaceVariant` | `#EBF0EB` | `235, 240, 235` | Search bars, subtle containers |
| **Light Main Text** | `ShopZenMainTextLight` | `#17221D` | `23, 34, 29` | Primary headings and body text |
| **Light Secondary Text** | `ShopZenSecondaryTextLight` | `#68766E` | `104, 118, 110` | Supporting labels & captions |
| **Dark Background** | `ShopZenDarkBackground` | `#121A17` | `18, 26, 23` | Botanical Night background |
| **Dark Surface** | `ShopZenDarkSurface` | `#1C2922` | `28, 41, 34` | Dark mode cards & sheets |
| **Dark Surface Variant** | `ShopZenDarkSurfaceVariant` | `#26382F` | `38, 56, 47` | Dark mode inputs & chips |
| **Dark Main Text** | `ShopZenMainTextDark` | `#F1F5F2` | `241, 245, 242` | Primary dark-mode text |
| **Dark Secondary Text** | `ShopZenSecondaryTextDark` | `#A1B0A7` | `161, 176, 167` | Secondary dark-mode text |
| **Success** | `ShopZenSuccess` | `#16845B` | `22, 132, 91` | Completed states |
| **Warning** | `ShopZenWarning` | `#E5A323` | `229, 163, 35` | Budget caution alerts |
| **Error** | `ShopZenError` | `#D74646` | `215, 70, 70` | Over-budget / destructive states |

## 3. Typography
- **In-app (`ui/theme/Type.kt`):** Android Material 3 default sans-serif (`Roboto` / system default) with tabular numerals recommended for prices.
- **Marketing & Brand Assets:** Clean humanist/geometric sans-serif (`Segoe UI` / `Inter` / `Roboto` fallback stack).
- **Hierarchy:** Bold headlines (`700–800`), Medium/SemiBold labels (`500–600`), Regular body copy (`400`).

## 4. Logo Usage & Emblem Notes
- The official ShopZen adaptive launcher icon (`ic_launcher_foreground.xml` + `ic_launcher_background.xml`) uses a **minimalist white shopping basket with an accent lime-green (`#B8E986`) checkmark** over a diagonal botanical green gradient (`#16845B` → `#105C43`).
- Clear space: Maintain at least 20% of the icon width around the emblem.
- Play Store 512×512 icon: **Full-bleed square canvas without baked rounded corners or outer drop shadows** (Google Play applies platform masking dynamically).
- Do not stretch, rotate, recolor with off-brand hues, or add promotional badges onto the logo.

## 5. Asset Variants Produced
- `logo.svg` — Editable horizontal vector wordmark (light theme)
- `logo-transparent.png` — Transparent PNG horizontal wordmark
- `logo-light.png` — Wordmark on `#F7F9F7` light canvas
- `logo-dark.png` — Wordmark on `#121A17` dark canvas
- `../icon/play-store-icon-512x512.png` — Full-bleed 512×512 Play Store icon
- `../source/editable-design-assets/shopzen-icon.svg` — Editable icon emblem vector
- `../source/editable-design-assets/favicon-32x32.png` — Website favicon
