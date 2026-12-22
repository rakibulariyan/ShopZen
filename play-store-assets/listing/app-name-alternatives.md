# ShopZen — Google Play App Name Alternatives

Evaluated against Google Play's **30-character maximum title limit** and metadata policies (no promotional terms like "Free" or "Best", no emojis, no keyword stuffing).

| # | Candidate Title | Char Count | Keyword Relevance | Brand Recognition | Search Intent Match | Readability | Global Suitability | Verdict |
|---|---|---|---|---|---|---|---|---|
| 1 | `ShopZen: Smart Shopping List` | 28 | High (`shopping list`) | High (leads with ShopZen) | Broad everyday + grocery shopping | Excellent | High | **Recommended** |
| 2 | `ShopZen: Grocery List & Budget` | 30 | Very High (`grocery list`, `budget`) | High | Grocery & budget-focused shoppers | Strong | High | Existing listing baseline (also strong) |
| 3 | `ShopZen: List & Budget Planner` | 30 | High (`list`, `budget planner`) | High | Planners & budget trackers | Strong | High | Good alternative |
| 4 | `ShopZen: Grocery & Market List` | 30 | High (`grocery`, `market list`) | High | In-store / local market shoppers | Good | Medium (regional phrasing) | Regional niche |
| 5 | `ShopZen: Offline Shopping List` | 30 | High (`offline shopping list`) | High | Privacy & low-signal shoppers | Very Good | High | Strong secondary differentiator |

## Selected Primary Title

**`ShopZen: Smart Shopping List`** (28 / 30 characters)

### Why This Title Wins
1. **Brand-first authority:** Places `ShopZen` at the front for direct brand searches and visual recognition on the launcher and Play Store cards.
2. **Broadest high-intent keyword:** `Shopping List` captures both grocery shoppers and general everyday household shopping (cleaning, personal care, pantry, and others), matching ShopZen's actual default categories.
3. **Comfortably under the limit:** Leaves 2 characters of breathing room (28/30) and never feels cramped or truncated on compact mobile devices.
4. **Global clarity:** Universally understood phrasing across English-speaking markets (India, US, UK, Canada, Australia, EU).
5. **Policy-safe:** Zero superlatives, zero promotional words, zero punctuation clutter.

> **Note:** Existing unit test `StoreListingAndReleaseValidationTest.kt` currently checks `docs/STORE_LISTING.md` for `ShopZen: Grocery List & Budget`. That test was intentionally left untouched (no app code changes). If Barak WebSoft adopts `ShopZen: Smart Shopping List` in Play Console, update `docs/STORE_LISTING.md` and the test assertion in a dedicated code task.
