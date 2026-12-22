"""
ShopZen Google Play Store & Marketing Asset Generator
Generates all branding logos, full-bleed 512x512 Play Store icon,
3 feature graphic concepts + final 1024x500 feature graphic,
8 portrait 1080x1920 phone screenshots modeled on the verified Compose UI,
and social/website marketing assets.

Uses Pillow with 2x supersampling for crisp anti-aliased rendering.
"""
import math
import os
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont, ImageFilter

ROOT = Path(__file__).resolve().parents[2]  # play-store-assets/
FONTS_DIR = Path(r"C:\Windows\Fonts")

# Exact ShopZen color tokens (from app/.../ui/theme/Color.kt)
C_PRIMARY = (22, 132, 91)          # #16845B
C_PRIMARY_DARK = (16, 92, 67)      # #105C43
C_ACCENT = (184, 233, 134)         # #B8E986
C_BG_LIGHT = (247, 249, 247)       # #F7F9F7
C_SURFACE_LIGHT = (255, 255, 255)  # #FFFFFF
C_VAR_LIGHT = (235, 240, 235)      # #EBF0EB
C_TEXT_LIGHT = (23, 34, 29)        # #17221D
C_MUTED_LIGHT = (104, 118, 110)    # #68766E

C_BG_DARK = (18, 26, 23)           # #121A17
C_SURFACE_DARK = (28, 41, 34)      # #1C2922
C_VAR_DARK = (38, 56, 47)          # #26382F
C_TEXT_DARK = (241, 245, 242)      # #F1F5F2
C_MUTED_DARK = (161, 176, 167)     # #A1B0A7

C_WARNING = (229, 163, 35)         # #E5A323
C_ERROR = (215, 70, 70)            # #D74646
C_WHITE = (255, 255, 255)


def font(size: int, weight: str = "regular") -> ImageFont.FreeTypeFont:
    mapping = {
        "bold": "segoeuib.ttf",
        "semibold": "seguisb.ttf",
        "regular": "segoeui.ttf",
        "light": "segoeuil.ttf",
        "black": "segoeuib.ttf",
    }
    p = FONTS_DIR / mapping.get(weight, "segoeui.ttf")
    if not p.exists():
        p = FONTS_DIR / "arial.ttf"
    return ImageFont.truetype(str(p), size)


def make_diagonal_gradient(w: int, h: int, c1, c2, angle_factor: float = 0.5) -> Image.Image:
    """Fast smooth diagonal gradient using numpy-free linear interpolation via resize."""
    gw, gh = 64, 64
    small = Image.new("RGB", (gw, gh))
    px = small.load()
    for y in range(gh):
        ty = y / max(1, gh - 1)
        for x in range(gw):
            tx = x / max(1, gw - 1)
            t = tx * (1.0 - angle_factor) + ty * angle_factor
            t = max(0.0, min(1.0, t))
            px[x, y] = (
                int(c1[0] + (c2[0] - c1[0]) * t),
                int(c1[1] + (c2[1] - c1[1]) * t),
                int(c1[2] + (c2[2] - c1[2]) * t),
            )
    return small.resize((w, h), Image.Resampling.BICUBIC)


def add_radial_glow(img: Image.Image, cx: int, cy: int, radius: int, color, alpha: int = 70):
    overlay = Image.new("RGBA", img.size, (0, 0, 0, 0))
    d = ImageDraw.Draw(overlay)
    for step in range(12, 0, -1):
        r = int(radius * step / 12)
        a = int(alpha * (1 - step / 13) ** 1.6)
        d.ellipse((cx - r, cy - r, cx + r, cy + r), fill=(*color, a))
    base = img.convert("RGBA")
    base.alpha_composite(overlay)
    return base


def draw_shopzen_emblem(draw: ImageDraw.ImageDraw, cx: float, cy: float, size: float,
                        stroke_scale: float = 1.0, basket_color=C_WHITE, check_color=C_ACCENT):
    """Draws the exact ShopZen basket + lime checkmark emblem centered at (cx, cy)."""
    s = size / 108.0
    def pt(x, y):
        return (cx + (x - 54) * s, cy + (y - 54) * s)

    # Basket handle (smooth overlapping circles along arc — zero line-joint artifacts)
    w_handle = max(2, int(round(4.8 * s * stroke_scale)))
    r_handle = w_handle / 2
    for i in range(121):
        ang = math.pi + math.pi * (i / 120.0)
        hx = 54 + 16 * math.cos(ang)
        hy = 44 + 18 * math.sin(ang)
        px, py = pt(hx, hy)
        draw.ellipse((px - r_handle, py - r_handle, px + r_handle, py + r_handle), fill=basket_color)

    # Rim
    w_rim = max(2, int(round(5.4 * s * stroke_scale)))
    p1, p2 = pt(30, 46), pt(78, 46)
    draw.line([p1, p2], fill=basket_color, width=w_rim)
    r = w_rim / 2
    for p in (p1, p2):
        draw.ellipse((p[0] - r, p[1] - r, p[0] + r, p[1] + r), fill=basket_color)

    # Basket body
    body_pts = [pt(34, 51), pt(40.5, 75), pt(43, 78.5), pt(65, 78.5), pt(67.5, 75), pt(74, 51)]
    w_body = max(2, int(round(4.8 * s * stroke_scale)))
    draw.line(body_pts, fill=basket_color, width=w_body, joint="curve")
    for p in body_pts:
        r = w_body / 2
        draw.ellipse((p[0] - r, p[1] - r, p[0] + r, p[1] + r), fill=basket_color)

    # Checkmark (lime accent)
    check_pts = [pt(42.5, 62.5), pt(50.5, 70.5), pt(66.5, 53)]
    w_chk = max(2, int(round(6.2 * s * stroke_scale)))
    draw.line(check_pts, fill=check_color, width=w_chk, joint="curve")
    for p in check_pts:
        r = w_chk / 2
        draw.ellipse((p[0] - r, p[1] - r, p[0] + r, p[1] + r), fill=check_color)


def draw_icon_badge(size: int, rounded_ratio: float = 0.0) -> Image.Image:
    """Renders ShopZen icon at 2x supersampling and downsamples cleanly."""
    ss = size * 2
    grad = make_diagonal_gradient(ss, ss, C_PRIMARY, C_PRIMARY_DARK, 0.52).convert("RGBA")
    # Subtle inner top-left highlight for depth
    grad = add_radial_glow(grad, int(ss * 0.28), int(ss * 0.22), int(ss * 0.65), C_ACCENT, alpha=38)
    d = ImageDraw.Draw(grad)
    draw_shopzen_emblem(d, ss / 2, ss / 2 + ss * 0.015, ss * 0.96, stroke_scale=1.05)

    if rounded_ratio > 0:
        mask = Image.new("L", (ss, ss), 0)
        md = ImageDraw.Draw(mask)
        rad = int(ss * rounded_ratio)
        md.rounded_rectangle((0, 0, ss - 1, ss - 1), radius=rad, fill=255)
        out = Image.new("RGBA", (ss, ss), (0, 0, 0, 0))
        out.paste(grad, (0, 0), mask)
        grad = out

    return grad.resize((size, size), Image.Resampling.LANCZOS)


def generate_icon_and_branding():
    # 1. Play Store 512x512 full-bleed PNG (NO baked rounded corners)
    icon_dir = ROOT / "icon"
    icon_dir.mkdir(parents=True, exist_ok=True)
    play_icon = draw_icon_badge(512, rounded_ratio=0.0)
    play_icon.save(icon_dir / "play-store-icon-512x512.png", "PNG", optimize=True)

    # 2. Favicons in source/editable-design-assets/
    src_dir = ROOT / "source" / "editable-design-assets"
    src_dir.mkdir(parents=True, exist_ok=True)
    fav_512 = draw_icon_badge(512, rounded_ratio=0.22)
    fav_512.resize((32, 32), Image.Resampling.LANCZOS).save(src_dir / "favicon-32x32.png", "PNG")
    fav_512.resize((16, 16), Image.Resampling.LANCZOS).save(src_dir / "favicon-16x16.png", "PNG")
    fav_512.resize((180, 180), Image.Resampling.LANCZOS).save(src_dir / "apple-touch-icon.png", "PNG")

    # 3. Horizontal brand wordmarks
    b_dir = ROOT / "branding"
    b_dir.mkdir(parents=True, exist_ok=True)

    def make_wordmark(mode: str) -> Image.Image:
        w, h = 1200, 300
        if mode == "transparent":
            img = Image.new("RGBA", (w, h), (0, 0, 0, 0))
            shop_col, zen_col, sub_col = C_TEXT_LIGHT, C_PRIMARY, C_MUTED_LIGHT
        elif mode == "light":
            img = Image.new("RGBA", (w, h), (*C_BG_LIGHT, 255))
            shop_col, zen_col, sub_col = C_TEXT_LIGHT, C_PRIMARY, C_MUTED_LIGHT
        else:
            img = Image.new("RGBA", (w, h), (*C_BG_DARK, 255))
            shop_col, zen_col, sub_col = C_TEXT_DARK, C_ACCENT, C_MUTED_DARK

        badge = draw_icon_badge(190, rounded_ratio=0.24)
        img.alpha_composite(badge, (70, 55))

        d = ImageDraw.Draw(img)
        f_title = font(118, "bold")
        f_sub = font(30, "semibold")
        x0 = 300
        y0 = 46
        d.text((x0, y0), "Shop", font=f_title, fill=shop_col)
        shop_w = d.textlength("Shop", font=f_title)
        d.text((x0 + shop_w, y0), "Zen", font=f_title, fill=zen_col)
        d.text((x0 + 4, y0 + 168), "Plan Smart. Shop Easy.  •  By Barak WebSoft", font=f_sub, fill=sub_col)
        return img

    make_wordmark("transparent").save(b_dir / "logo-transparent.png", "PNG", optimize=True)
    make_wordmark("light").convert("RGB").save(b_dir / "logo-light.png", "PNG", optimize=True)
    make_wordmark("dark").convert("RGB").save(b_dir / "logo-dark.png", "PNG", optimize=True)


# ---------------------------------------------------------------------------
# Authentic ShopZen Compose UI screen renderers (400 x 866 logical canvas)
# ---------------------------------------------------------------------------
SW, SH = 400, 866  # Phone viewport aspect ~1:2.16


def draw_status_bar(d: ImageDraw.ImageDraw, dark: bool = False, offline: bool = False):
    fg = C_TEXT_DARK if dark else C_TEXT_LIGHT
    d.text((24, 12), "9:41", font=font(14, "semibold"), fill=fg)
    if offline:
        # Small subtle offline pill inside status area
        d.rounded_rectangle((158, 11, 242, 31), radius=10, fill=C_VAR_DARK if dark else C_VAR_LIGHT)
        d.text((170, 13), "Offline", font=font(11, "semibold"), fill=C_ACCENT if dark else C_PRIMARY_DARK)
    # Signal bars + battery icon (right side)
    bx = SW - 44
    d.rounded_rectangle((bx, 15, bx + 22, 26), radius=3, outline=fg, width=2)
    d.rectangle((bx + 3, 18, bx + 17, 23), fill=fg)
    d.rectangle((bx + 23, 18, bx + 25, 23), fill=fg)
    for i in range(3):
        h = 5 + i * 3
        d.rectangle((bx - 22 + i * 5, 26 - h, bx - 19 + i * 5, 26), fill=fg if not offline else (C_MUTED_DARK if dark else C_MUTED_LIGHT))


def draw_bottom_nav(d: ImageDraw.ImageDraw, active: str = "home", dark: bool = False):
    bg = C_SURFACE_DARK if dark else C_SURFACE_LIGHT
    border = C_VAR_DARK if dark else C_VAR_LIGHT
    d.rectangle((0, SH - 68, SW, SH), fill=bg)
    d.line((0, SH - 68, SW, SH - 68), fill=border, width=1)
    items = [("home", "Lists"), ("history", "History"), ("settings", "Settings")]
    centers = [72, 200, 328]
    for (key, label), cx in zip(items, centers):
        is_act = (key == active)
        pill_col = C_PRIMARY_DARK if dark else (225, 245, 214)
        fg = (C_ACCENT if dark else C_PRIMARY) if is_act else (C_MUTED_DARK if dark else C_MUTED_LIGHT)
        if is_act:
            d.rounded_rectangle((cx - 32, SH - 58, cx + 32, SH - 30), radius=14, fill=pill_col)
        # Minimal geometric icons
        if key == "home":
            for ry in (-6, 0, 6):
                d.line((cx - 9, SH - 44 + ry, cx + 9, SH - 44 + ry), fill=fg, width=2)
        elif key == "history":
            d.ellipse((cx - 9, SH - 53, cx + 9, SH - 35), outline=fg, width=2)
            d.line((cx, SH - 49, cx, SH - 44, cx + 4, SH - 41), fill=fg, width=2)
        else:
            d.ellipse((cx - 8, SH - 52, cx + 8, SH - 36), outline=fg, width=2)
            d.ellipse((cx - 3, SH - 47, cx + 3, SH - 41), fill=fg)
        tw = d.textlength(label, font=font(11, "semibold" if is_act else "regular"))
        d.text((cx - tw / 2, SH - 25), label, font=font(11, "semibold" if is_act else "regular"), fill=fg)


def draw_progress_bar(d: ImageDraw.ImageDraw, x1, y1, x2, y2, pct: float, track_col, fill_col):
    d.rounded_rectangle((x1, y1, x2, y2), radius=(y2 - y1) // 2, fill=track_col)
    pw = max(y2 - y1, int((x2 - x1) * max(0.0, min(1.0, pct))))
    if pct > 0:
        d.rounded_rectangle((x1, y1, x1 + pw, y2), radius=(y2 - y1) // 2, fill=fill_col)


def render_app_screen(kind: str) -> Image.Image:
    dark = kind in ("personalization_dark", "market_dark")
    bg = C_BG_DARK if dark else C_BG_LIGHT
    surf = C_SURFACE_DARK if dark else C_SURFACE_LIGHT
    var = C_VAR_DARK if dark else C_VAR_LIGHT
    txt = C_TEXT_DARK if dark else C_TEXT_LIGHT
    mut = C_MUTED_DARK if dark else C_MUTED_LIGHT
    pri = C_ACCENT if dark else C_PRIMARY
    on_pri = C_BG_DARK if dark else C_WHITE

    img = Image.new("RGB", (SW, SH), bg)
    d = ImageDraw.Draw(img)
    draw_status_bar(d, dark=dark, offline=(kind == "offline"))

    if kind in ("home", "lists", "offline"):
        # Home Top Bar
        d.text((22, 48), "ShopZen", font=font(24, "bold"), fill=txt)
        d.text((22, 78), "Plan Smart. Shop Easy.", font=font(12, "regular"), fill=mut)
        badge_small = draw_icon_badge(36, rounded_ratio=0.28)
        img.paste(badge_small, (SW - 58, 52), badge_small)

        # Search bar
        d.rounded_rectangle((20, 108, SW - 20, 150), radius=21, fill=var)
        d.text((52, 119), "Search shopping lists...", font=font(14, "regular"), fill=mut)
        d.ellipse((32, 122, 44, 134), outline=mut, width=2)
        d.line((42, 132, 46, 136), fill=mut, width=2)

        y = 166
        if kind == "offline":
            d.rounded_rectangle((20, y, SW - 20, y + 60), radius=16, fill=(225, 245, 214))
            d.text((38, y + 10), "Offline Mode Ready", font=font(14, "bold"), fill=C_PRIMARY_DARK)
            d.text((38, y + 32), "All lists stored locally on this device. No signal needed.", font=font(11, "regular"), fill=C_PRIMARY_DARK)
            y += 74

        if kind == "lists":
            cards = [
                ("Weekly Groceries", "8 / 12 items", "USD  $64.20 / $90.00", 0.67, C_PRIMARY, "Updated today"),
                ("Monthly Pantry Stock", "5 / 14 items", "INR  ₹1,420 / ₹3,500", 0.36, C_PRIMARY, "Updated 2d ago"),
                ("Weekend BBQ Party", "9 / 10 items", "USD  $118.50 / $110.00", 0.90, C_ERROR, "Over budget by $8.50"),
                ("Home Cleaning Run", "2 / 6 items", "EUR  €18.40 / €45.00", 0.33, C_PRIMARY, "Updated 4d ago"),
            ]
        else:
            cards = [
                ("Weekly Groceries", "7 / 11 items", "$62.40 of $85.00", 0.64, C_PRIMARY, "USD • Updated today"),
                ("Fresh Produce Run", "4 / 6 items", "₹480 of ₹750", 0.67, C_PRIMARY, "INR • Updated 2h ago"),
                ("Household Essentials", "2 / 8 items", "$24.90 of $60.00", 0.25, C_PRIMARY, "USD • Yesterday"),
            ]

        for title, count, money, pct, bar_col, sub in cards:
            ch = 128 if kind != "lists" else 118
            d.rounded_rectangle((20, y, SW - 20, y + ch), radius=18, fill=surf, outline=var, width=1)
            d.text((38, y + 16), title, font=font(16, "bold"), fill=txt)
            # Item pill
            pw = int(d.textlength(count, font=font(11, "semibold"))) + 18
            d.rounded_rectangle((SW - 38 - pw, y + 16, SW - 38, y + 38), radius=11, fill=var)
            d.text((SW - 38 - pw + 9, y + 19), count, font=font(11, "semibold"), fill=txt)
            d.text((38, y + 46), money, font=font(14, "semibold"), fill=bar_col)
            draw_progress_bar(d, 38, y + 74, SW - 38, y + 83, pct, var, bar_col)
            d.text((38, y + 92), sub, font=font(12, "regular"), fill=mut if bar_col != C_ERROR else C_ERROR)
            y += ch + 14

        # Subtle privacy reassurance chip
        if y < SH - 140:
            d.rounded_rectangle((20, y + 2, SW - 20, y + 42), radius=12, fill=var)
            d.text((38, y + 14), "Local SQLite Storage • No Account Required", font=font(12, "semibold"), fill=C_PRIMARY_DARK)

        # Extended FAB
        d.rounded_rectangle((SW - 148, SH - 134, SW - 20, SH - 84), radius=16, fill=C_PRIMARY)
        d.text((SW - 122, SH - 119), "+  New List", font=font(15, "bold"), fill=C_WHITE)
        draw_bottom_nav(d, active="home", dark=dark)

    elif kind == "budget":
        d.text((22, 48), "‹  Weekly Groceries", font=font(21, "bold"), fill=txt)
        d.text((22, 78), "Budget & Financial Summary (USD)", font=font(12, "regular"), fill=mut)

        # Financial Metrics Card
        d.rounded_rectangle((20, 108, SW - 20, 314), radius=20, fill=surf, outline=var, width=1)
        d.text((38, 126), "BUDGET OVERVIEW", font=font(11, "bold"), fill=C_PRIMARY)
        d.text((38, 148), "$68.40", font=font(34, "bold"), fill=txt)
        d.text((38, 192), "Actual spent of $85.00 budget  (80%)", font=font(13, "regular"), fill=mut)
        draw_progress_bar(d, 38, 222, SW - 38, 234, 0.80, var, C_PRIMARY)

        # 3-stat row
        stats = [("Estimated", "$74.20"), ("Actual", "$68.40"), ("Remaining", "$16.60")]
        for i, (lbl, val) in enumerate(stats):
            sx = 38 + i * 112
            d.text((sx, 250), lbl, font=font(11, "regular"), fill=mut)
            d.text((sx, 268), val, font=font(16, "bold"), fill=C_PRIMARY if i == 2 else txt)

        # Non-blocking warning sample card
        d.rounded_rectangle((20, 330, SW - 20, 386), radius=14, fill=(255, 245, 220), outline=C_WARNING, width=1)
        d.text((38, 341), "1 purchased item missing actual price", font=font(12, "bold"), fill=(130, 86, 0))
        d.text((38, 360), "Totals stay transparent — tap item to confirm price.", font=font(11, "regular"), fill=(130, 86, 0))

        # Category Breakdown
        d.text((24, 408), "Spend by Category", font=font(15, "bold"), fill=txt)
        cats = [
            ("Vegetables & Fruits", "$22.40", 0.72, C_PRIMARY),
            ("Dairy & Bakery", "$18.50", 0.58, C_PRIMARY_DARK),
            ("Meat & Fish", "$16.00", 0.50, C_PRIMARY),
            ("Groceries & Pantry", "$11.50", 0.36, C_WARNING),
        ]
        y = 438
        for cname, cval, cpct, ccol in cats:
            d.rounded_rectangle((20, y, SW - 20, y + 66), radius=14, fill=surf, outline=var, width=1)
            d.text((36, y + 12), cname, font=font(14, "semibold"), fill=txt)
            vw = d.textlength(cval, font=font(14, "bold"))
            d.text((SW - 36 - vw, y + 12), cval, font=font(14, "bold"), fill=txt)
            draw_progress_bar(d, 36, y + 42, SW - 36, y + 50, cpct, var, ccol)
            y += 76

        # Exact math footer pill
        d.rounded_rectangle((20, y + 6, SW - 20, y + 48), radius=12, fill=var)
        d.text((36, y + 19), "Exact integer minor-unit math  •  Zero Ads", font=font(12, "semibold"), fill=C_PRIMARY_DARK)

        # CTA button
        d.rounded_rectangle((20, SH - 78, SW - 20, SH - 24), radius=14, fill=C_PRIMARY)
        lbl = "Start Market Mode"
        lw = d.textlength(lbl, font=font(16, "bold"))
        d.text((SW / 2 - lw / 2, SH - 62), lbl, font=font(16, "bold"), fill=C_WHITE)

    elif kind == "add_item":
        d.text((22, 48), "‹  Add Item", font=font(22, "bold"), fill=txt)
        d.text((22, 78), "Weekly Groceries  •  USD ($)", font=font(12, "regular"), fill=mut)

        def draw_field(y, label, val, w=SW - 40, x=20):
            d.text((x + 4, y), label, font=font(12, "semibold"), fill=mut)
            d.rounded_rectangle((x, y + 20, x + w, y + 66), radius=12, fill=surf, outline=C_PRIMARY if y == 114 else var, width=2 if y == 114 else 1)
            d.text((x + 14, y + 32), val, font=font(15, "semibold"), fill=txt)

        draw_field(114, "Item Name *", "Organic Avocados")

        # Category chips
        d.text((24, 198), "Category", font=font(12, "semibold"), fill=mut)
        chips = [("Vegetables", True), ("Fruits", False), ("Dairy", False), ("Bakery", False),
                 ("Groceries", False), ("Meat & Fish", False), ("Cleaning", False)]
        cx, cy = 20, 222
        for cname, sel in chips:
            cw = int(d.textlength(cname, font=font(12, "semibold"))) + 26
            if cx + cw > SW - 20:
                cx = 20
                cy += 42
            d.rounded_rectangle((cx, cy, cx + cw, cy + 34), radius=17,
                                fill=C_PRIMARY if sel else surf,
                                outline=C_PRIMARY if sel else var, width=1)
            d.text((cx + 13, cy + 8), cname, font=font(12, "semibold"), fill=C_WHITE if sel else txt)
            cx += cw + 8

        draw_field(318, "Quantity", "2", w=170, x=20)
        draw_field(318, "Unit", "kg", w=174, x=206)
        draw_field(404, "Estimated Unit Price (USD)", "$4.50")
        draw_field(490, "Notes (Optional)", "Ripe, ready for salads this week")

        # Line total preview
        d.rounded_rectangle((20, 580, SW - 20, 646), radius=16, fill=(225, 245, 214))
        d.text((38, 594), "Estimated Line Total", font=font(12, "semibold"), fill=C_PRIMARY_DARK)
        d.text((38, 613), "$9.00", font=font(22, "bold"), fill=C_PRIMARY_DARK)
        d.text((SW - 140, 608), "2 kg × $4.50", font=font(13, "semibold"), fill=C_PRIMARY_DARK)

        # Save CTA
        d.rounded_rectangle((20, SH - 120, SW - 20, SH - 64), radius=14, fill=C_PRIMARY)
        lbl = "Save Item"
        lw = d.textlength(lbl, font=font(16, "bold"))
        d.text((SW / 2 - lw / 2, SH - 103), lbl, font=font(16, "bold"), fill=C_WHITE)
        d.text((120, SH - 46), "Zero ads on item entry screens", font=font(11, "regular"), fill=mut)

    elif kind in ("market", "market_dark"):
        d.text((22, 48), "‹  Market Mode", font=font(22, "bold"), fill=txt)
        d.text((22, 78), "One-handed shopping • Weekly Groceries", font=font(12, "regular"), fill=mut)

        # HUD
        d.rounded_rectangle((20, 108, SW - 20, 216), radius=18, fill=C_PRIMARY_DARK if not dark else C_SURFACE_DARK)
        d.text((38, 122), "IN CART", font=font(11, "bold"), fill=C_ACCENT)
        d.text((38, 138), "5 / 9", font=font(28, "bold"), fill=C_WHITE)
        d.text((160, 122), "ACTUAL SPEND", font=font(11, "bold"), fill=C_ACCENT)
        d.text((160, 138), "$42.80", font=font(28, "bold"), fill=C_WHITE)
        draw_progress_bar(d, 38, 188, SW - 38, 198, 5/9, (40, 110, 84), C_ACCENT)

        items = [
            ("Fresh Spinach", "2 bunch • Est. $3.50", "$3.20", True),
            ("Whole Milk", "2 L • Est. $4.20", "$4.20", True),
            ("Sourdough Bread", "1 loaf • Est. $5.00", "$5.40", True),
            ("Free-Range Eggs", "12 pcs • Est. $6.00", "Est. $6.00", False),
            ("Greek Yogurt", "500 g • Est. $4.50", "Est. $4.50", False),
            ("Chicken Breast", "1 kg • Est. $11.00", "Est. $11.00", False),
            ("Dish Soap", "1 bottle • Est. $3.80", "Est. $3.80", False),
        ]
        y = 236
        for name, sub, price, done in items:
            d.rounded_rectangle((20, y, SW - 20, y + 66), radius=16, fill=surf, outline=var, width=1)
            if done:
                d.rounded_rectangle((36, y + 18, 66, y + 48), radius=10, fill=C_PRIMARY if not dark else C_ACCENT)
                d.line((43, y + 33, 49, y + 39, 59, y + 27), fill=C_WHITE if not dark else C_BG_DARK, width=3)
            else:
                d.rounded_rectangle((36, y + 18, 66, y + 48), radius=10, outline=C_PRIMARY if not dark else C_ACCENT, width=2)
            d.text((80, y + 14), name, font=font(15, "bold"), fill=mut if done else txt)
            if done:
                tw = d.textlength(name, font=font(15, "bold"))
                d.line((80, y + 25, 80 + tw, y + 25), fill=mut, width=2)
            d.text((80, y + 37), sub, font=font(11, "regular"), fill=mut)
            pw = d.textlength(price, font=font(14, "bold"))
            d.text((SW - 36 - pw, y + 23), price, font=font(14, "bold"), fill=pri if done else txt)
            y += 76

        # Undo Snackbar
        d.rounded_rectangle((20, SH - 76, SW - 20, SH - 26), radius=14, fill=C_TEXT_LIGHT if not dark else C_VAR_DARK)
        d.text((38, SH - 60), "Marked Sourdough Bread as bought", font=font(13, "regular"), fill=C_WHITE)
        d.text((SW - 82, SH - 60), "UNDO", font=font(13, "bold"), fill=C_ACCENT)

    elif kind == "history":
        d.text((22, 48), "Shopping History", font=font(24, "bold"), fill=txt)
        d.text((22, 78), "Immutable archived trip snapshots", font=font(12, "regular"), fill=mut)

        trips = [
            ("Weekly Groceries", "Dec 18, 2026", "14 / 14 items", "$81.60", "Budget $85.00 • Saved $3.40", True),
            ("Monthly Pantry", "Dec 10, 2026", "22 / 22 items", "₹3,290", "Budget ₹3,500 • Saved ₹210", True),
            ("Holiday Dinner Prep", "Dec 02, 2026", "18 / 18 items", "$146.20", "Budget $140.00 • +$6.20", False),
            ("Fresh Produce Run", "Nov 26, 2026", "8 / 8 items", "$29.40", "Budget $35.00 • Saved $5.60", True),
            ("Cleaning Essentials", "Nov 19, 2026", "6 / 6 items", "€34.80", "Budget €40.00 • Saved €5.20", True),
        ]
        y = 114
        for title, dt, cnt, tot, sub, under in trips:
            d.rounded_rectangle((20, y, SW - 20, y + 114), radius=18, fill=surf, outline=var, width=1)
            d.text((38, y + 16), title, font=font(16, "bold"), fill=txt)
            tw = d.textlength(tot, font=font(17, "bold"))
            d.text((SW - 38 - tw, y + 15), tot, font=font(17, "bold"), fill=C_PRIMARY if under else C_ERROR)
            d.text((38, y + 44), f"{dt}  •  {cnt}", font=font(12, "regular"), fill=mut)
            col_bg = (225, 245, 214) if under else (255, 232, 232)
            col_fg = C_PRIMARY_DARK if under else C_ERROR
            sw = int(d.textlength(sub, font=font(11, "semibold"))) + 20
            d.rounded_rectangle((38, y + 72, 38 + sw, y + 96), radius=10, fill=col_bg)
            d.text((48, y + 76), sub, font=font(11, "semibold"), fill=col_fg)
            y += 128

        draw_bottom_nav(d, active="history", dark=dark)

    elif kind in ("personalization_light", "personalization_dark"):
        d.text((22, 48), "Settings", font=font(24, "bold"), fill=txt)
        y = 100
        sections = [
            ("Currency & Regional", [("Default Currency", "USD ($) • US Dollar")]),
            ("Appearance", [("Theme Mode", "Dark (Botanical Night)" if dark else "Light (Botanical)"), ("Tactile Haptics", "Enabled")]),
            ("ShopZen Premium", [("Remove Ads Yearly", "Optional Google Play subscription")]),
            ("Support & Info", [("Support & Help", "FAQ & email support"), ("About ShopZen", "v1.0 • Made in India")]),
        ]
        for header, rows in sections:
            d.text((24, y), header, font=font(12, "bold"), fill=pri)
            y += 24
            for rtitle, rsub in rows:
                d.rounded_rectangle((20, y, SW - 20, y + 66), radius=16, fill=surf, outline=var, width=1)
                d.text((38, y + 12), rtitle, font=font(15, "semibold"), fill=txt)
                d.text((38, y + 36), rsub, font=font(12, "regular"), fill=mut)
                if rtitle == "Tactile Haptics":
                    d.rounded_rectangle((SW - 78, y + 20, SW - 34, y + 44), radius=12, fill=pri)
                    d.ellipse((SW - 56, y + 23, SW - 37, y + 41), fill=on_pri)
                y += 74
            y += 12

        draw_bottom_nav(d, active="settings", dark=dark)

    return img


def make_phone_mockup(screen: Image.Image, target_h: int = 1280, bezel_color=(20, 26, 23),
                      shadow: bool = True, border_accent=None) -> Image.Image:
    """Wraps a rendered app screen in a modern minimal Android phone frame."""
    scale = target_h / (SH + 44)
    iw = int(SW * scale)
    ih = int(SH * scale)
    pad = max(10, int(18 * scale))
    fw = iw + pad * 2
    fh = ih + pad * 2
    outer_r = int(52 * scale)
    inner_r = int(38 * scale)

    canvas_pad = int(48 * scale) if shadow else 4
    canvas = Image.new("RGBA", (fw + canvas_pad * 2, fh + canvas_pad * 2), (0, 0, 0, 0))

    if shadow:
        sh = Image.new("RGBA", canvas.size, (0, 0, 0, 0))
        sd = ImageDraw.Draw(sh)
        sd.rounded_rectangle(
            (canvas_pad + 6, canvas_pad + 18, canvas_pad + fw + 6, canvas_pad + fh + 18),
            radius=outer_r, fill=(8, 18, 14, 110)
        )
        sh = sh.filter(ImageFilter.GaussianBlur(radius=int(22 * scale)))
        canvas.alpha_composite(sh)

    fd = ImageDraw.Draw(canvas)
    outline_col = border_accent if border_accent else (62, 78, 70)
    fd.rounded_rectangle(
        (canvas_pad, canvas_pad, canvas_pad + fw, canvas_pad + fh),
        radius=outer_r, fill=bezel_color, outline=outline_col, width=max(2, int(3 * scale))
    )

    scr = screen.resize((iw, ih), Image.Resampling.LANCZOS).convert("RGBA")
    mask = Image.new("L", (iw, ih), 0)
    ImageDraw.Draw(mask).rounded_rectangle((0, 0, iw - 1, ih - 1), radius=inner_r, fill=255)
    canvas.paste(scr, (canvas_pad + pad, canvas_pad + pad), mask)

    # Punch-hole camera
    cam_r = max(3, int(6 * scale))
    cx = canvas_pad + fw // 2
    cy = canvas_pad + pad + int(16 * scale)
    fd.ellipse((cx - cam_r, cy - cam_r, cx + cam_r, cy + cam_r), fill=(12, 16, 14))
    return canvas


def generate_feature_graphics():
    fg_dir = ROOT / "feature-graphic"
    fg_dir.mkdir(parents=True, exist_ok=True)
    W, H = 1024, 500

    # --- Concept 01 (SELECTED FINAL): Deep Botanical Dark + Dual Phone Mockups ---
    bg1 = make_diagonal_gradient(W, H, (16, 92, 67), (14, 24, 20), 0.55)
    bg1 = add_radial_glow(bg1, 790, 260, 340, C_ACCENT, alpha=52)
    bg1 = add_radial_glow(bg1, 140, 80, 240, C_PRIMARY, alpha=60)
    d = ImageDraw.Draw(bg1)

    badge = draw_icon_badge(72, rounded_ratio=0.24)
    bg1.alpha_composite(badge, (64, 72))
    d.text((152, 82), "Shop", font=font(42, "bold"), fill=C_WHITE)
    sw = d.textlength("Shop", font=font(42, "bold"))
    d.text((152 + sw, 82), "Zen", font=font(42, "bold"), fill=C_ACCENT)

    d.text((64, 178), "Shop Smarter.", font=font(54, "bold"), fill=C_WHITE)
    d.text((64, 238), "Spend Better.", font=font(54, "bold"), fill=C_ACCENT)
    d.text((66, 320), "Shopping Lists  •  Budget Planner  •  Expense Tracking", font=font(18, "semibold"), fill=C_MUTED_DARK)

    # Subtle chips
    for cx, txt_lbl in [(66, "Offline-First"), (218, "No Account Needed"), (414, "Multi-Currency")]:
        pw = int(d.textlength(txt_lbl, font=font(14, "semibold"))) + 26
        d.rounded_rectangle((cx, 376, cx + pw, 412), radius=18, fill=(28, 52, 42), outline=(66, 128, 98), width=1)
        d.text((cx + 13, 384), txt_lbl, font=font(14, "semibold"), fill=C_ACCENT)

    m_back = make_phone_mockup(render_app_screen("budget"), target_h=450, shadow=True)
    m_front = make_phone_mockup(render_app_screen("home"), target_h=490, shadow=True)
    bg1.alpha_composite(m_back.rotate(-8, expand=True, resample=Image.Resampling.BICUBIC), (700, 48))
    bg1.alpha_composite(m_front.rotate(4, expand=True, resample=Image.Resampling.BICUBIC), (585, 34))

    c1_rgb = bg1.convert("RGB")
    c1_rgb.save(fg_dir / "concept-01.png", "PNG", optimize=True)
    c1_rgb.save(fg_dir / "feature-graphic-1024x500.png", "PNG", optimize=True)

    # --- Concept 02: Crisp Botanical Light ---
    bg2 = make_diagonal_gradient(W, H, C_BG_LIGHT, (226, 240, 224), 0.5).convert("RGBA")
    d2 = ImageDraw.Draw(bg2)
    badge2 = draw_icon_badge(74, rounded_ratio=0.24)
    bg2.alpha_composite(badge2, (64, 70))
    d2.text((64, 174), "Shop Smarter.", font=font(56, "bold"), fill=C_TEXT_LIGHT)
    d2.text((64, 236), "Spend Better.", font=font(56, "bold"), fill=C_PRIMARY)
    d2.text((66, 322), "Offline-first grocery lists & exact budget tracking", font=font(20, "semibold"), fill=C_MUTED_LIGHT)
    d2.rounded_rectangle((66, 378, 290, 418), radius=20, fill=C_PRIMARY)
    d2.text((92, 388), "By Barak WebSoft", font=font(16, "bold"), fill=C_WHITE)
    m2 = make_phone_mockup(render_app_screen("market"), target_h=520, shadow=True)
    bg2.alpha_composite(m2, (650, 20))
    bg2.convert("RGB").save(fg_dir / "concept-02.png", "PNG", optimize=True)

    # --- Concept 03: Diagonal Split Bold Emerald ---
    bg3 = make_diagonal_gradient(W, H, C_PRIMARY, C_PRIMARY_DARK, 0.45).convert("RGBA")
    d3 = ImageDraw.Draw(bg3)
    d3.polygon([(560, 0), (W, 0), (W, H), (440, H)], fill=C_BG_DARK)
    badge3 = draw_icon_badge(84, rounded_ratio=0.24)
    bg3.alpha_composite(badge3, (64, 80))
    d3.text((64, 194), "ShopZen", font=font(60, "bold"), fill=C_WHITE)
    d3.text((64, 268), "Plan Smart. Shop Easy.", font=font(24, "semibold"), fill=C_ACCENT)
    d3.text((64, 326), "Lists • Budget • Market Mode", font=font(19, "regular"), fill=(220, 240, 230))
    d3.text((64, 410), "Made in India — By Barak WebSoft", font=font(14, "semibold"), fill=(180, 220, 200))
    m3 = make_phone_mockup(render_app_screen("personalization_dark"), target_h=440, shadow=True)
    m3b = make_phone_mockup(render_app_screen("history"), target_h=460, shadow=True)
    bg3.alpha_composite(m3, (740, 42))
    bg3.alpha_composite(m3b, (530, 30))
    bg3.convert("RGB").save(fg_dir / "concept-03.png", "PNG", optimize=True)


def generate_phone_screenshots():
    out_dir = ROOT / "screenshots" / "phone"
    raw_dir = ROOT / "screenshots" / "raw"
    out_dir.mkdir(parents=True, exist_ok=True)
    raw_dir.mkdir(parents=True, exist_ok=True)

    W, H = 1080, 1920
    specs = [
        ("01-hero.png", "home", "Shop Smarter, Every Day", "Your offline-first shopping list & budget planner", "dark"),
        ("02-shopping-lists.png", "lists", "Organize Every\nShopping Trip", "Multiple lists with live item progress & currencies", "light"),
        ("03-budget.png", "budget", "Stay Within\nYour Budget", "Track estimated totals vs. actual spending", "dark"),
        ("04-add-item.png", "add_item", "Add Items\nin Seconds", "Categories, quantities, units, prices & notes", "light"),
        ("05-shopping-progress.png", "market", "Never Miss\nan Item", "One-handed Market Mode with quick undo", "dark"),
        ("06-history.png", "history", "Keep Track of\nYour Spending", "Immutable archived snapshots of past trips", "light"),
        ("07-offline.png", "offline", "Your Lists,\nEven Offline", "Local SQLite storage — no account required", "dark"),
        ("08-personalization.png", "personalization_dual", "Designed\nAround You", "Light & Dark themes, currencies & haptics", "light"),
    ]

    for fname, kind, headline, sub, theme in specs:
        if theme == "dark":
            bg = make_diagonal_gradient(W, H, (16, 92, 67), C_BG_DARK, 0.58)
            bg = add_radial_glow(bg, W // 2, 1080, 560, C_ACCENT, alpha=34)
            h_col, s_col, f_col = C_WHITE, C_ACCENT, C_MUTED_DARK
        else:
            bg = make_diagonal_gradient(W, H, C_BG_LIGHT, (226, 240, 224), 0.65).convert("RGBA")
            bg = add_radial_glow(bg, W // 2, 1120, 520, C_PRIMARY, alpha=20)
            h_col, s_col, f_col = C_TEXT_LIGHT, C_PRIMARY_DARK, C_MUTED_LIGHT

        d = ImageDraw.Draw(bg)

        # Top pill brand mark
        pill_bg = (24, 54, 42) if theme == "dark" else (225, 245, 214)
        pill_fg = C_ACCENT if theme == "dark" else C_PRIMARY_DARK
        d.rounded_rectangle((W // 2 - 110, 74, W // 2 + 110, 118), radius=22, fill=pill_bg)
        b_mini = draw_icon_badge(28, rounded_ratio=0.25)
        bg.alpha_composite(b_mini, (W // 2 - 90, 82))
        d.text((W // 2 - 52, 84), "ShopZen", font=font(22, "bold"), fill=pill_fg)

        # Headline (centered)
        lines = headline.split("\n")
        hy = 152
        for line in lines:
            lw = d.textlength(line, font=font(68, "bold"))
            d.text((W / 2 - lw / 2, hy), line, font=font(68, "bold"), fill=h_col)
            hy += 80

        sw = d.textlength(sub, font=font(28, "semibold"))
        d.text((W / 2 - sw / 2, hy + 12), sub, font=font(28, "semibold"), fill=s_col)

        # Device mockup(s)
        if kind == "personalization_dual":
            raw_l = render_app_screen("personalization_light")
            raw_d = render_app_screen("personalization_dark")
            raw_l.save(raw_dir / "settings-light.png", "PNG")
            raw_d.save(raw_dir / "settings-dark.png", "PNG")
            ml = make_phone_mockup(raw_l, target_h=1150, shadow=True)
            md = make_phone_mockup(raw_d, target_h=1210, shadow=True)
            bg.alpha_composite(ml, (42, 505))
            bg.alpha_composite(md, (382, 470))
        else:
            raw_img = render_app_screen(kind)
            raw_img.save(raw_dir / fname, "PNG")
            mk = make_phone_mockup(raw_img, target_h=1360, shadow=True)
            bg.alpha_composite(mk, ((W - mk.width) // 2, 420))

        # Subtle footer
        ft = "Made in India — By Barak WebSoft"
        fw = d.textlength(ft, font=font(20, "regular"))
        d.text((W / 2 - fw / 2, H - 54), ft, font=font(20, "regular"), fill=f_col)

        bg.convert("RGB").save(out_dir / fname, "PNG", optimize=True)


def generate_marketing_assets():
    m_dir = ROOT / "marketing"
    m_dir.mkdir(parents=True, exist_ok=True)

    # 1. Facebook Post (1080 x 1080)
    bg = make_diagonal_gradient(1080, 1080, C_PRIMARY_DARK, C_BG_DARK, 0.55)
    bg = add_radial_glow(bg, 760, 560, 420, C_ACCENT, alpha=42)
    d = ImageDraw.Draw(bg)
    badge = draw_icon_badge(84, rounded_ratio=0.24)
    bg.alpha_composite(badge, (72, 72))
    d.text((174, 86), "ShopZen", font=font(46, "bold"), fill=C_WHITE)
    d.text((72, 220), "Shop Smarter.", font=font(76, "bold"), fill=C_WHITE)
    d.text((72, 308), "Spend Better.", font=font(76, "bold"), fill=C_ACCENT)
    d.text((72, 430), "Offline-first shopping lists,\nbudget planning & Market Mode.", font=font(32, "semibold"), fill=C_MUTED_DARK)
    d.rounded_rectangle((72, 570, 430, 636), radius=33, fill=C_ACCENT)
    d.text((112, 586), "Available for Android", font=font(28, "bold"), fill=C_BG_DARK)
    d.text((72, 990), "shopzen.barakwebsoft.com  •  Made in India", font=font(22, "semibold"), fill=C_MUTED_DARK)
    mk = make_phone_mockup(render_app_screen("home"), target_h=820, shadow=True)
    bg.alpha_composite(mk.rotate(6, expand=True, resample=Image.Resampling.BICUBIC), (560, 180))
    bg.convert("RGB").save(m_dir / "facebook-post.png", "PNG", optimize=True)

    # 2. Instagram Post (1080 x 1350)
    bg = make_diagonal_gradient(1080, 1350, C_PRIMARY_DARK, C_BG_DARK, 0.6)
    bg = add_radial_glow(bg, 540, 820, 460, C_ACCENT, alpha=38)
    d = ImageDraw.Draw(bg)
    b = draw_icon_badge(72, rounded_ratio=0.24)
    bg.alpha_composite(b, (540 - 36, 68))
    hl = "Organize Every\nGrocery Run"
    y = 170
    for ln in hl.split("\n"):
        lw = d.textlength(ln, font=font(68, "bold"))
        d.text((540 - lw / 2, y), ln, font=font(68, "bold"), fill=C_WHITE)
        y += 80
    sb = "Plan lists • Track budget • Shop offline"
    sw = d.textlength(sb, font=font(30, "semibold"))
    d.text((540 - sw / 2, y + 14), sb, font=font(30, "semibold"), fill=C_ACCENT)
    mk = make_phone_mockup(render_app_screen("market"), target_h=860, shadow=True)
    bg.alpha_composite(mk, (540 - mk.width // 2, 410))
    ft = "ShopZen  •  By Barak WebSoft  •  Made in India"
    fw = d.textlength(ft, font=font(22, "semibold"))
    d.text((540 - fw / 2, 1296), ft, font=font(22, "semibold"), fill=C_MUTED_DARK)
    bg.convert("RGB").save(m_dir / "instagram-post.png", "PNG", optimize=True)

    # 3. Facebook Cover (1640 x 624)
    bg = make_diagonal_gradient(1640, 624, C_PRIMARY_DARK, C_BG_DARK, 0.5)
    bg = add_radial_glow(bg, 1240, 320, 380, C_ACCENT, alpha=45)
    d = ImageDraw.Draw(bg)
    b = draw_icon_badge(86, rounded_ratio=0.24)
    bg.alpha_composite(b, (100, 110))
    d.text((208, 120), "Shop", font=font(56, "bold"), fill=C_WHITE)
    sw = d.textlength("Shop", font=font(56, "bold"))
    d.text((208 + sw, 120), "Zen", font=font(56, "bold"), fill=C_ACCENT)
    d.text((100, 238), "Shop Smarter. Spend Better.", font=font(60, "bold"), fill=C_WHITE)
    d.text((100, 326), "Offline-First Shopping Lists • Budget Planner • Market Mode", font=font(26, "semibold"), fill=C_ACCENT)
    d.text((100, 410), "shopzen.barakwebsoft.com   •   Made in India — By Barak WebSoft", font=font(22, "regular"), fill=C_MUTED_DARK)
    m1 = make_phone_mockup(render_app_screen("budget"), target_h=540, shadow=True)
    m2 = make_phone_mockup(render_app_screen("home"), target_h=580, shadow=True)
    bg.alpha_composite(m1.rotate(-8, expand=True, resample=Image.Resampling.BICUBIC), (1230, 38))
    bg.alpha_composite(m2.rotate(5, expand=True, resample=Image.Resampling.BICUBIC), (1055, 16))
    bg.convert("RGB").save(m_dir / "facebook-cover.png", "PNG", optimize=True)

    # 4. Story Promotion (1080 x 1920)
    bg = make_diagonal_gradient(1080, 1920, C_PRIMARY, C_BG_DARK, 0.58)
    bg = add_radial_glow(bg, 540, 1060, 580, C_ACCENT, alpha=40)
    d = ImageDraw.Draw(bg)
    b = draw_icon_badge(108, rounded_ratio=0.24)
    bg.alpha_composite(b, (540 - 54, 140))
    hl = "Shop Smarter.\nSpend Better."
    y = 290
    for i, ln in enumerate(hl.split("\n")):
        lw = d.textlength(ln, font=font(78, "bold"))
        d.text((540 - lw / 2, y), ln, font=font(78, "bold"), fill=C_WHITE if i == 0 else C_ACCENT)
        y += 92
    mk = make_phone_mockup(render_app_screen("home"), target_h=1120, shadow=True)
    bg.alpha_composite(mk, (540 - mk.width // 2, 520))
    d.rounded_rectangle((280, 1690, 800, 1776), radius=43, fill=C_ACCENT)
    cta = "Get ShopZen on Android"
    cw = d.textlength(cta, font=font(32, "bold"))
    d.text((540 - cw / 2, 1712), cta, font=font(32, "bold"), fill=C_BG_DARK)
    ft = "shopzen.barakwebsoft.com"
    fw = d.textlength(ft, font=font(24, "semibold"))
    d.text((540 - fw / 2, 1824), ft, font=font(24, "semibold"), fill=C_MUTED_DARK)
    bg.convert("RGB").save(m_dir / "story-promotion.png", "PNG", optimize=True)

    # 5. Website Hero Banner (1600 x 900)
    bg = make_diagonal_gradient(1600, 900, C_BG_LIGHT, (224, 240, 222), 0.5).convert("RGBA")
    bg = add_radial_glow(bg, 1180, 450, 480, C_PRIMARY, alpha=26)
    d = ImageDraw.Draw(bg)
    b = draw_icon_badge(82, rounded_ratio=0.24)
    bg.alpha_composite(b, (96, 130))
    d.text((196, 142), "Shop", font=font(48, "bold"), fill=C_TEXT_LIGHT)
    sw = d.textlength("Shop", font=font(48, "bold"))
    d.text((196 + sw, 142), "Zen", font=font(48, "bold"), fill=C_PRIMARY)
    d.text((96, 266), "Shop Smarter.", font=font(78, "bold"), fill=C_TEXT_LIGHT)
    d.text((96, 356), "Spend Better.", font=font(78, "bold"), fill=C_PRIMARY)
    d.text((96, 474), "The calm, offline-first shopping list and\ngrocery budget planner for Android.", font=font(30, "regular"), fill=C_MUTED_LIGHT)
    d.rounded_rectangle((96, 608, 438, 682), radius=16, fill=C_PRIMARY)
    d.text((134, 628), "Download on Android", font=font(26, "bold"), fill=C_WHITE)
    d.text((96, 790), "No account required  •  Local SQLite storage  •  Made in India", font=font(21, "semibold"), fill=C_MUTED_LIGHT)
    m_h1 = make_phone_mockup(render_app_screen("budget"), target_h=710, shadow=True)
    m_h2 = make_phone_mockup(render_app_screen("home"), target_h=760, shadow=True)
    bg.alpha_composite(m_h1, (1140, 100))
    bg.alpha_composite(m_h2, (880, 68))
    bg.convert("RGB").save(m_dir / "website-hero.png", "PNG", optimize=True)


def main():
    print("Generating icon & branding...")
    generate_icon_and_branding()
    print("Generating feature graphics (3 concepts + final)...")
    generate_feature_graphics()
    print("Generating 8 phone screenshots (+ raw screens)...")
    generate_phone_screenshots()
    print("Generating marketing assets...")
    generate_marketing_assets()
    print("All assets generated successfully.")


if __name__ == "__main__":
    main()
