#!/usr/bin/env python3
"""Generate crisp Minecraft-style pixel art textures for springfestival."""
from pathlib import Path
from PIL import Image, ImageDraw
import random

ROOT = Path(__file__).resolve().parent.parent / "src" / "main" / "resources"
ASSETS = ROOT / "assets" / "springfestival"
TEX_ITEM = ASSETS / "textures" / "item"
TEX_BLOCK = ASSETS / "textures" / "block"
TEX_PART = ASSETS / "textures" / "particle"

for d in (TEX_ITEM, TEX_BLOCK, TEX_PART):
    d.mkdir(parents=True, exist_ok=True)

rng = random.Random(20270206)  # Year of the Goat CNY seed

def rgba(hex_str, a=255):
    h = hex_str.lstrip("#")
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), a)

def new_img(w=16, h=16):
    return Image.new("RGBA", (w, h), (0, 0, 0, 0))

def save(img, path):
    img.save(path, "PNG")

# Palette
RED_DARK = rgba("#7A0D10")
RED_DEEP = rgba("#A3161A")
RED_MAIN = rgba("#C92020")
RED_BRIGHT = rgba("#E63B2E")
RED_HIGH = rgba("#FF5E47")

GOLD_DARK = rgba("#8F5B08")
GOLD_MID = rgba("#C98A14")
GOLD_MAIN = rgba("#F2BD29")
GOLD_BRIGHT = rgba("#FFE46B")
GOLD_WHITE = rgba("#FFF7C2")

WOOD_DARK = rgba("#3D1E10")
WOOD_MID = rgba("#5C2E18")
WOOD_LIGHT = rgba("#7E4224")

CHAR_DARK = rgba("#1E1A18")
CHAR_MID = rgba("#3A3330")
CHAR_LIGHT = rgba("#59504C")

INK_BLACK = rgba("#141214")
INK_HIGH = rgba("#342F33")

CREAM = rgba("#FFF1CF")
CREAM_SHADE = rgba("#E0CA9B")

# ---------------------------------------------------------------------------
# ITEMS
# ---------------------------------------------------------------------------

def gen_red_paper():
    img = new_img()
    px = img.load()
    # Slightly angled folded stack of gold-flecked red Xuan paper
    for y in range(2, 14):
        for x in range(2, 14):
            if (x == 2 and y == 2) or (x == 13 and y == 13):
                continue
            if x == 2 or y == 2:
                px[x, y] = RED_BRIGHT
            elif x == 13 or y == 13:
                px[x, y] = RED_DARK
            elif x == 12 or y == 12:
                px[x, y] = RED_DEEP
            else:
                px[x, y] = RED_MAIN if (x + y) % 5 != 0 else RED_DEEP
    # Gold border corner accents
    for (x, y) in [(4, 4), (5, 4), (4, 5), (11, 4), (10, 4), (11, 5),
                   (4, 11), (5, 11), (4, 10), (11, 11), (10, 11), (11, 10)]:
        px[x, y] = GOLD_MAIN
    # Gold flecks (洒金)
    for (x, y) in [(6, 6), (9, 5), (7, 9), (10, 8), (5, 8), (8, 7), (9, 10)]:
        px[x, y] = GOLD_BRIGHT if (x + y) % 2 == 0 else GOLD_MID
    save(img, TEX_ITEM / "red_paper.png")

def gen_red_envelope():
    img = new_img()
    d = ImageDraw.Draw(img)
    d.rectangle((3, 1, 12, 14), fill=RED_MAIN, outline=RED_DARK)
    d.line((4, 2, 4, 12), fill=RED_HIGH)
    d.line((11, 3, 11, 13, 4, 13), fill=RED_DEEP)
    d.polygon([(4, 2), (11, 2), (11, 4), (8, 7), (7, 7), (4, 4)], fill=RED_BRIGHT)
    d.line([(4, 4), (7, 7), (8, 7), (11, 4)], fill=GOLD_MID)
    d.line((4, 2, 11, 2), fill=RED_HIGH)
    # Square-holed gold coin sealing the flap
    d.rectangle((6, 6, 9, 9), fill=RED_DEEP, outline=GOLD_MAIN)
    d.line((6, 8, 6, 6, 8, 6), fill=GOLD_BRIGHT)
    d.point([(5, 11), (6, 12), (9, 12), (10, 11)], fill=GOLD_MAIN)
    save(img, TEX_ITEM / "red_envelope.png")

def gen_gold_ink():
    img = new_img()
    px = img.load()
    # Small porcelain ink bottle with shimmering liquid gold
    # Cork
    for x in range(6, 10):
        px[x, 2] = WOOD_LIGHT
        px[x, 3] = WOOD_MID
    # Neck
    for x in range(6, 10):
        px[x, 4] = CREAM_SHADE
    px[5, 4] = CHAR_DARK
    px[10, 4] = CHAR_DARK
    # Body
    for y in range(5, 13):
        x0 = 4 if y in (5, 12) else 3
        x1 = 11 if y in (5, 12) else 12
        for x in range(x0, x1 + 1):
            if y == 12 or x == x1 or x == x0:
                px[x, y] = CHAR_DARK if y >= 10 else INK_HIGH
            elif y >= 8:
                px[x, y] = GOLD_MID if x > 8 else GOLD_MAIN
            else:
                px[x, y] = rgba("#262028")
    # Shimmer on liquid gold
    px[5, 8] = GOLD_WHITE
    px[6, 8] = GOLD_BRIGHT
    px[7, 9] = GOLD_BRIGHT
    px[6, 10] = GOLD_MAIN
    px[5, 9] = GOLD_BRIGHT
    # Red label band with gold dot
    for x in range(5, 11):
        px[x, 6] = RED_MAIN
        px[x, 7] = RED_DEEP
    px[7, 6] = GOLD_BRIGHT
    px[8, 6] = GOLD_BRIGHT
    px[7, 7] = GOLD_MAIN
    # Bottom
    for x in range(5, 11):
        px[x, 13] = CHAR_DARK
    save(img, TEX_ITEM / "gold_ink.png")

def gen_calligraphy_brush():
    img = new_img()
    px = img.load()
    # Diagonal Chinese bamboo/lacquer brush with white & gold-tipped bristles
    # Handle (top-right to lower-left)
    for i in range(9):
        x = 13 - i
        y = 2 + i
        px[x, y] = WOOD_LIGHT
        if x - 1 >= 0:
            px[x - 1, y] = RED_MAIN if i % 3 == 0 else WOOD_MID
        if y + 1 < 16:
            px[x, y + 1] = WOOD_DARK
    # Gold ferrule ring
    px[4, 10] = GOLD_BRIGHT
    px[5, 10] = GOLD_MAIN
    px[4, 11] = GOLD_MID
    px[5, 11] = GOLD_DARK
    # End cap red tassel
    px[14, 1] = RED_BRIGHT
    px[14, 2] = GOLD_MAIN
    px[15, 2] = RED_MAIN
    # Bristles dipped in gold ink
    px[3, 11] = CREAM
    px[3, 12] = CREAM
    px[4, 12] = CREAM_SHADE
    px[2, 12] = CREAM
    px[2, 13] = GOLD_BRIGHT
    px[3, 13] = GOLD_MAIN
    px[1, 14] = GOLD_WHITE
    px[2, 14] = GOLD_MAIN
    save(img, TEX_ITEM / "calligraphy_brush.png")

def gen_couplet_scroll(filename, horizontal=False, fu=False):
    img = new_img()
    px = img.load()
    if fu:
        # Diamond rotated red Fu plaque with gold border and crisp pixel Fu motif
        cx, cy = 7.5, 7.5
        for y in range(16):
            for x in range(16):
                d = abs(x - cx) + abs(y - cy)
                if d <= 6.8:
                    if d >= 5.6:
                        px[x, y] = GOLD_MAIN if (x + y) % 2 == 0 else GOLD_DARK
                    elif d >= 4.7:
                        px[x, y] = RED_DARK
                    else:
                        px[x, y] = RED_MAIN if (x + y) % 3 != 0 else RED_BRIGHT
        # Stylized gold "福" silhouette in center
        gold_pts = [
            (6, 5), (7, 5), (8, 5), (9, 5),
            (5, 6), (6, 6), (8, 6), (9, 6),
            (5, 7), (6, 7), (7, 7), (8, 7), (9, 7), (10, 7),
            (6, 8), (8, 8), (10, 8),
            (5, 9), (6, 9), (7, 9), (8, 9), (9, 9),
            (6, 10), (8, 10), (9, 10),
        ]
        for (x, y) in gold_pts:
            px[x, y] = GOLD_BRIGHT
        save(img, TEX_ITEM / filename)
        return

    if horizontal:
        # Horizontal door banner (横批)
        for y in range(4, 12):
            for x in range(1, 15):
                if y in (4, 11) or x in (1, 14):
                    px[x, y] = GOLD_MAIN
                elif y in (5, 10) or x in (2, 13):
                    px[x, y] = RED_DARK
                else:
                    px[x, y] = RED_MAIN
        # 4 tiny gold character glyphs
        for gx in (4, 6, 9, 11):
            px[gx, 7] = GOLD_BRIGHT
            px[gx, 8] = GOLD_BRIGHT
            if gx in (4, 9):
                px[gx, 6] = GOLD_MID
        save(img, TEX_ITEM / filename)
        return

    # Vertical scroll (上联 / 下联)
    for y in range(1, 15):
        for x in range(4, 12):
            if y in (1, 14) or x in (4, 11):
                px[x, y] = GOLD_MAIN
            elif y in (2, 13) or x in (5, 10):
                px[x, y] = RED_DARK
            else:
                px[x, y] = RED_MAIN
    # Golden roller bars top & bottom
    for x in range(3, 13):
        px[x, 1] = GOLD_BRIGHT
        px[x, 14] = GOLD_MID
    px[3, 1] = GOLD_DARK
    px[12, 1] = GOLD_DARK
    px[3, 14] = GOLD_DARK
    px[12, 14] = GOLD_DARK
    # Vertical gold glyphs
    for gy in (4, 6, 8, 10, 12):
        px[7, gy] = GOLD_BRIGHT
        px[8, gy] = GOLD_MAIN if gy % 4 == 0 else GOLD_BRIGHT
    save(img, TEX_ITEM / filename)

def gen_sparkler(filename, tip_colors, lit=False):
    img = new_img()
    px = img.load()
    # Thin wire handle from bottom-left to middle
    for i in range(6):
        x = 2 + i
        y = 13 - i
        px[x, y] = rgba("#888C94") if i % 2 == 0 else rgba("#B4B8BF")
    # Coated sparkling powder rod
    for i in range(6):
        x = 8 + i
        y = 7 - i
        if lit and i >= 4:
            px[x, y] = GOLD_WHITE
        else:
            px[x, y] = tip_colors[i % len(tip_colors)]
        if x + 1 < 16 and y < 16 and not (lit and i == 5):
            px[x + 1, y] = tip_colors[(i + 1) % len(tip_colors)]
    if lit:
        # Bright radiating spark star at tip (13, 2)
        for dx, dy in [(0, 0), (1, 0), (-1, 0), (0, 1), (0, -1)]:
            nx, ny = 13 + dx, 2 + dy
            if 0 <= nx < 16 and 0 <= ny < 16:
                px[nx, ny] = GOLD_WHITE if (dx == 0 and dy == 0) else tip_colors[0]
        for dx, dy in [(2, 0), (-2, 0), (0, 2), (0, -2), (1, 1), (-1, -1), (1, -1), (-1, 1)]:
            nx, ny = 13 + dx, 2 + dy
            if 0 <= nx < 16 and 0 <= ny < 16:
                px[nx, ny] = tip_colors[1 % len(tip_colors)]
    save(img, TEX_ITEM / filename)

def gen_roman_candle():
    img = new_img()
    px = img.load()
    # Diagonal festive red-and-gold handheld tube
    for i in range(12):
        x = 2 + i
        y = 13 - i
        band = (i // 2) % 3
        c_main = RED_MAIN if band == 0 else (GOLD_MAIN if band == 1 else RED_BRIGHT)
        c_dark = RED_DARK if band != 1 else GOLD_DARK
        px[x, y] = c_main
        if x + 1 < 16:
            px[x + 1, y] = c_dark
        if y - 1 >= 0:
            px[x, y - 1] = GOLD_BRIGHT if band == 1 else RED_HIGH
    # Black/charred nozzle at top-right
    px[13, 1] = CHAR_DARK
    px[14, 1] = CHAR_MID
    px[14, 2] = CHAR_DARK
    px[15, 0] = GOLD_WHITE
    px[15, 1] = GOLD_BRIGHT
    # Wooden grip cap at bottom-left
    px[1, 14] = WOOD_DARK
    px[2, 14] = WOOD_MID
    px[1, 13] = WOOD_MID
    save(img, TEX_ITEM / "roman_candle.png")

def gen_gatling_firework():
    img = new_img()
    px = img.load()
    # Bundled multi-barrel red & gold Gatling firework tube!
    for i in range(10):
        x = 2 + i
        y = 12 - i
        for w in range(-1, 3):
            nx = x + w
            ny = y + (1 if w > 1 else 0)
            if 0 <= nx < 16 and 0 <= ny < 16:
                if i in (2, 7):
                    px[nx, ny] = GOLD_BRIGHT if w == 0 else GOLD_MAIN
                elif w == -1:
                    px[nx, ny] = RED_HIGH
                elif w == 0:
                    px[nx, ny] = RED_MAIN
                elif w == 1:
                    px[nx, ny] = RED_DEEP
                else:
                    px[nx, ny] = RED_DARK
    # Multi-barrel openings cluster at top-right
    for (x, y) in [(11, 1), (12, 1), (13, 2), (14, 3), (12, 2), (13, 3)]:
        px[x, y] = CHAR_DARK
    px[11, 2] = GOLD_MAIN
    px[13, 1] = GOLD_BRIGHT
    px[14, 2] = GOLD_BRIGHT
    # Fuse sparks
    px[14, 1] = GOLD_WHITE
    px[15, 0] = rgba("#FF7038")
    # Handle strap at bottom
    px[3, 14] = WOOD_DARK
    px[4, 14] = WOOD_MID
    px[5, 14] = GOLD_MAIN
    px[4, 13] = WOOD_MID
    save(img, TEX_ITEM / "gatling_firework.png")

# ---------------------------------------------------------------------------
# BLOCKS
# ---------------------------------------------------------------------------

def gen_couplet_table():
    # Top: red Xuan paper mat + inkstone + brush + gold border
    top = new_img()
    px = top.load()
    for y in range(16):
        for x in range(16):
            if x in (0, 15) or y in (0, 15):
                px[x, y] = WOOD_DARK
            elif x in (1, 14) or y in (1, 14):
                px[x, y] = WOOD_LIGHT
            else:
                px[x, y] = WOOD_MID
    # Red Xuan paper spread in center
    for y in range(3, 13):
        for x in range(2, 11):
            if x in (2, 10) or y in (3, 12):
                px[x, y] = GOLD_MAIN
            else:
                px[x, y] = RED_MAIN if (x + y) % 4 != 0 else RED_BRIGHT
    # Inkstone with gold ink on right
    for y in range(4, 9):
        for x in range(11, 14):
            px[x, y] = CHAR_DARK
    px[12, 5] = GOLD_BRIGHT
    px[12, 6] = GOLD_MAIN
    px[12, 7] = GOLD_MID
    # Brush resting beside paper
    for y in range(10, 14):
        px[12, y] = WOOD_LIGHT
    px[12, 10] = GOLD_WHITE
    px[12, 11] = GOLD_MAIN
    # Calligraphy marks on red paper
    for (x, y) in [(5, 5), (6, 5), (5, 7), (7, 7), (6, 9), (8, 10), (7, 6)]:
        px[x, y] = GOLD_BRIGHT
    save(top, TEX_BLOCK / "couplet_table_top.png")

    # Side: carved rosewood Chinese table with apron & gold trim
    side = new_img()
    px = side.load()
    for y in range(16):
        for x in range(16):
            if y < 3:
                px[x, y] = WOOD_DARK if y == 0 else (WOOD_LIGHT if y == 1 else GOLD_MAIN)
            elif y < 5:
                px[x, y] = RED_DEEP if 2 <= x <= 13 else WOOD_DARK
            elif x in (1, 2, 13, 14):
                px[x, y] = WOOD_MID if x in (1, 14) else WOOD_DARK
            elif y == 11 and 2 <= x <= 13:
                px[x, y] = WOOD_MID
            else:
                px[x, y] = (0, 0, 0, 0)
    # Decorative gold cloud key on apron
    for x in (4, 5, 10, 11):
        px[x, 3] = GOLD_MAIN
    px[7, 3] = GOLD_BRIGHT
    px[8, 3] = GOLD_BRIGHT
    save(side, TEX_BLOCK / "couplet_table_side.png")

    bottom = new_img()
    px = bottom.load()
    for y in range(16):
        for x in range(16):
            px[x, y] = WOOD_DARK if (x in (0, 15) or y in (0, 15)) else WOOD_MID
    save(bottom, TEX_BLOCK / "couplet_table_bottom.png")

def gen_chinese_lantern():
    side = new_img()
    px = side.load()
    for y in range(16):
        for x in range(16):
            if y in (0, 1, 14, 15):
                px[x, y] = GOLD_DARK if y in (0, 15) else GOLD_MAIN
            elif x in (0, 4, 8, 12, 15):
                px[x, y] = RED_DEEP
            else:
                # Warm glowing gradient toward center
                dist = abs(y - 7.5)
                if dist < 2.2:
                    px[x, y] = rgba("#FF8844")
                elif dist < 4.2:
                    px[x, y] = RED_BRIGHT
                else:
                    px[x, y] = RED_MAIN
    # Subtle golden diamond band around waist
    for x in (2, 6, 10, 14):
        px[x, 7] = GOLD_BRIGHT
        px[x, 8] = GOLD_MAIN
    save(side, TEX_BLOCK / "chinese_lantern_side.png")

    top = new_img()
    px = top.load()
    for y in range(16):
        for x in range(16):
            d = max(abs(x - 7.5), abs(y - 7.5))
            if d > 5:
                px[x, y] = RED_MAIN
            elif d > 3:
                px[x, y] = GOLD_MAIN
            else:
                px[x, y] = GOLD_DARK
    px[7, 7] = GOLD_BRIGHT
    px[8, 7] = GOLD_BRIGHT
    px[7, 8] = GOLD_BRIGHT
    px[8, 8] = GOLD_BRIGHT
    save(top, TEX_BLOCK / "chinese_lantern_top.png")

def gen_firework_cake():
    # Side: festive red & gold celebration box with fireworks motif
    side = new_img()
    px = side.load()
    for y in range(16):
        for x in range(16):
            if y in (0, 15) or x in (0, 15):
                px[x, y] = GOLD_DARK
            elif y in (1, 14) or x in (1, 14):
                px[x, y] = GOLD_MAIN
            elif y == 2 or y == 13:
                px[x, y] = RED_DARK
            else:
                px[x, y] = RED_MAIN if (x + y) % 5 != 0 else RED_DEEP
    # Golden firework burst emblem in center
    center = (7, 7)
    px[7, 7] = GOLD_WHITE
    px[8, 7] = GOLD_WHITE
    for dx, dy in [(-3, -2), (-2, -1), (3, -2), (2, -1), (-3, 2), (-2, 1),
                   (3, 2), (2, 1), (0, -3), (0, 3), (-4, 0), (4, 0)]:
        nx, ny = 7 + dx, 7 + dy
        if 2 <= nx <= 13 and 2 <= ny <= 13:
            px[nx, ny] = GOLD_BRIGHT if abs(dx) + abs(dy) <= 3 else GOLD_MAIN
    save(side, TEX_BLOCK / "firework_cake_side.png")

    # Top: 5x5 grid of paper-sealed mortar tubes!
    top = new_img()
    px = top.load()
    for y in range(16):
        for x in range(16):
            if x in (0, 15) or y in (0, 15):
                px[x, y] = GOLD_MAIN
            else:
                px[x, y] = RED_DEEP
    for row in range(5):
        for col in range(5):
            tx = 1 + col * 3
            ty = 1 + row * 3
            c = GOLD_MAIN if (row + col) % 2 == 0 else CREAM_SHADE
            px[tx, ty] = c
            px[tx + 1, ty] = c
            px[tx, ty + 1] = c
            px[tx + 1, ty + 1] = rgba("#D86B22") if (row == 2 and col == 2) else c
    save(top, TEX_BLOCK / "firework_cake_top.png")

    # Spent/burnt top
    spent = new_img()
    px = spent.load()
    for y in range(16):
        for x in range(16):
            if x in (0, 15) or y in (0, 15):
                px[x, y] = CHAR_LIGHT
            else:
                px[x, y] = CHAR_MID
    for row in range(5):
        for col in range(5):
            tx = 1 + col * 3
            ty = 1 + row * 3
            px[tx, ty] = INK_BLACK
            px[tx + 1, ty] = INK_BLACK
            px[tx, ty + 1] = INK_BLACK
            px[tx + 1, ty + 1] = CHAR_DARK
    save(spent, TEX_BLOCK / "firework_cake_spent_top.png")

    # Spent side
    spent_side = new_img()
    px = spent_side.load()
    for y in range(16):
        for x in range(16):
            if y in (0, 15) or x in (0, 15):
                px[x, y] = CHAR_DARK
            elif y < 5:
                px[x, y] = CHAR_MID if (x + y) % 2 == 0 else CHAR_DARK
            else:
                px[x, y] = rgba("#6E2624") if (x + y) % 3 == 0 else CHAR_LIGHT
    save(spent_side, TEX_BLOCK / "firework_cake_spent_side.png")

def gen_grand_mortar():
    side = new_img()
    px = side.load()
    for y in range(16):
        for x in range(16):
            # Lacquered crimson barrel with gold bands
            if y in (2, 3, 8, 9, 13, 14):
                px[x, y] = GOLD_BRIGHT if y in (2, 8, 13) else GOLD_MID
            elif y in (0, 15):
                px[x, y] = WOOD_DARK
            elif x in (0, 1, 14, 15):
                px[x, y] = RED_DARK
            elif x in (5, 6, 7):
                px[x, y] = RED_BRIGHT
            else:
                px[x, y] = RED_MAIN
    # Subtle cloud studs on middle band
    for x in (3, 7, 11):
        px[x, 8] = GOLD_WHITE
        px[x, 9] = GOLD_DARK
    save(side, TEX_BLOCK / "grand_mortar_side.png")

    top = new_img()
    px = top.load()
    for y in range(16):
        for x in range(16):
            dx = x - 7.5
            dy = y - 7.5
            r = (dx * dx + dy * dy) ** 0.5
            if r < 4.5:
                px[x, y] = INK_BLACK
            elif r < 5.6:
                px[x, y] = CHAR_LIGHT
            elif r < 6.8:
                px[x, y] = GOLD_MAIN
            else:
                px[x, y] = RED_DEEP
    # Little golden fuse tail in middle
    px[7, 7] = GOLD_BRIGHT
    px[8, 6] = GOLD_MAIN
    save(top, TEX_BLOCK / "grand_mortar_top.png")

def gen_fountain_firework():
    side = new_img()
    px = side.load()
    for y in range(16):
        for x in range(16):
            if y in (0, 15):
                px[x, y] = GOLD_DARK
            elif (x + y) % 4 == 0:
                px[x, y] = GOLD_MAIN
            elif (x + y) % 4 == 1:
                px[x, y] = GOLD_BRIGHT if y < 6 else RED_BRIGHT
            else:
                px[x, y] = RED_MAIN if y >= 4 else RED_DEEP
    save(side, TEX_BLOCK / "fountain_side.png")

    top = new_img()
    px = top.load()
    for y in range(16):
        for x in range(16):
            r = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            if r < 2.2:
                px[x, y] = GOLD_WHITE
            elif r < 3.6:
                px[x, y] = CHAR_DARK
            elif r < 6.0:
                px[x, y] = GOLD_MAIN
            else:
                px[x, y] = RED_MAIN
    save(top, TEX_BLOCK / "fountain_top.png")

def gen_firecracker_string():
    # Hanging string of crisp red firecrackers with gold rings
    img = new_img()
    px = img.load()
    # Gold hanging hook / Chinese knot at top
    for x in (6, 7, 8, 9):
        px[x, 0] = GOLD_MAIN
    px[7, 1] = GOLD_BRIGHT
    px[8, 1] = GOLD_BRIGHT
    px[6, 1] = RED_MAIN
    px[9, 1] = RED_MAIN
    # Central braided fuse cord
    for y in range(2, 15):
        px[7, y] = GOLD_MID
        px[8, y] = GOLD_DARK
    # Alternating left/right angled red crackers
    for row in range(6):
        y = 2 + row * 2
        if row % 2 == 0:
            for x in range(3, 8):
                px[x, y] = RED_BRIGHT if x == 4 else RED_MAIN
                px[x, y + 1] = RED_DARK
            px[3, y] = GOLD_MAIN
            px[3, y + 1] = GOLD_DARK
        else:
            for x in range(8, 13):
                px[x, y] = RED_BRIGHT if x == 11 else RED_MAIN
                px[x, y + 1] = RED_DARK
            px[12, y] = GOLD_MAIN
            px[12, y + 1] = GOLD_DARK
        # Side crackers for fullness
        if row % 2 == 1:
            for x in range(4, 7):
                px[x, y] = RED_DEEP
        else:
            for x in range(9, 12):
                px[x, y] = RED_DEEP
    # Bottom dangling tassel fuse
    px[7, 14] = GOLD_BRIGHT
    px[8, 15] = rgba("#FF8030")
    save(img, TEX_ITEM / "firecracker_string.png")
    save(img, TEX_BLOCK / "firecracker_string.png")

def gen_pure_white():
    img = Image.new("RGBA", (16, 16), (255, 255, 255, 255))
    save(img, TEX_BLOCK / "couplet_white.png")

def gen_countdown_firework():
    # Side: regal crimson & gold launcher with a glowing golden clock dial face!
    side = new_img()
    px = side.load()
    for y in range(16):
        for x in range(16):
            if y in (0, 15) or x in (0, 15):
                px[x, y] = GOLD_DARK
            elif y in (1, 14) or x in (1, 14):
                px[x, y] = GOLD_MAIN
            else:
                px[x, y] = RED_DEEP if (x + y) % 5 == 0 else RED_MAIN
    # Golden clock dial circle centered
    for y in range(16):
        for x in range(16):
            r = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            if 4.0 <= r <= 5.1:
                px[x, y] = GOLD_BRIGHT if (x + y) % 2 == 0 else GOLD_MAIN
            elif r < 4.0:
                px[x, y] = rgba("#1E1216")
    # Clock hands pointing nearly to midnight (12 o'clock!)
    for (hx, hy) in [(7, 4), (7, 5), (7, 6), (7, 7), (8, 7), (8, 5), (8, 4)]:
        px[hx, hy] = GOLD_WHITE if (hx, hy) in ((7, 4), (7, 7)) else GOLD_BRIGHT
    # Corner tick marks
    for (tx, ty) in [(4, 7), (11, 7), (7, 11), (8, 11)]:
        px[tx, ty] = GOLD_MAIN
    save(side, TEX_BLOCK / "countdown_side.png")

    # Side lit: dial glows warm white-gold!
    side_lit = side.copy()
    lpx = side_lit.load()
    for y in range(16):
        for x in range(16):
            r = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            if r < 4.0:
                lpx[x, y] = rgba("#4E2012") if (x, y) not in ((7, 4), (7, 5), (7, 6), (7, 7), (8, 7)) else GOLD_WHITE
            elif 4.0 <= r <= 5.1:
                lpx[x, y] = GOLD_WHITE if (x + y) % 2 == 0 else GOLD_BRIGHT
    save(side_lit, TEX_BLOCK / "countdown_side_lit.png")

    # Top: golden compass ring + dark mortar launch bore
    top = new_img()
    px = top.load()
    for y in range(16):
        for x in range(16):
            r = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            if x in (0, 15) or y in (0, 15):
                px[x, y] = GOLD_MAIN
            elif r < 3.6:
                px[x, y] = INK_BLACK
            elif r < 4.8:
                px[x, y] = CHAR_LIGHT
            elif r < 6.4:
                px[x, y] = GOLD_BRIGHT if (int(x) + int(y)) % 2 == 0 else GOLD_MAIN
            else:
                px[x, y] = RED_MAIN
    px[7, 7] = GOLD_WHITE
    px[8, 7] = rgba("#FF8833")
    save(top, TEX_BLOCK / "countdown_top.png")

# ---------------------------------------------------------------------------
# PARTICLES (white base so vertex color tints them brightly!)
# ---------------------------------------------------------------------------

def gen_particle_spark():
    img = new_img(16, 16)
    px = img.load()
    cx, cy = 7.5, 7.5
    for y in range(16):
        for x in range(16):
            dx = abs(x - cx)
            dy = abs(y - cy)
            d = (dx * dx + dy * dy) ** 0.5
            # Soft glowing star core + cross flare
            cross = max(0.0, 1.0 - max(min(dx, dy) / 1.4, max(dx, dy) / 7.2))
            core = max(0.0, 1.0 - d / 5.5) ** 1.4
            a = min(1.0, max(core, cross * 0.85))
            if a > 0.04:
                px[x, y] = (255, 255, 255, int(a * 255))
    save(img, TEX_PART / "festival_spark.png")

def gen_particle_bloom():
    img = new_img(16, 16)
    px = img.load()
    cx, cy = 7.5, 7.5
    for y in range(16):
        for x in range(16):
            d = ((x - cx) ** 2 + (y - cy) ** 2) ** 0.5
            a = max(0.0, 1.0 - d / 7.8) ** 1.7
            if a > 0.02:
                px[x, y] = (255, 255, 255, int(a * 255))
    save(img, TEX_PART / "festival_bloom.png")

def gen_particle_confetti():
    img = new_img(8, 8)
    px = img.load()
    for y in range(1, 7):
        for x in range(2, 6):
            px[x, y] = (255, 255, 255, 255)
    save(img, TEX_PART / "festival_confetti.png")

# ---------------------------------------------------------------------------
# MOD LOGO (64x64)
# ---------------------------------------------------------------------------

def gen_logo():
    img = new_img(64, 64)
    d = ImageDraw.Draw(img)
    # Deep crimson background
    d.rectangle([0, 0, 63, 63], fill=RED_DEEP)
    # Double gold border
    d.rectangle([2, 2, 61, 61], outline=GOLD_MAIN, width=2)
    d.rectangle([6, 6, 57, 57], outline=GOLD_DARK, width=1)
    # Red diamond Fu plaque in center
    d.polygon([(32, 10), (54, 32), (32, 54), (10, 32)], fill=RED_BRIGHT, outline=GOLD_BRIGHT)
    d.polygon([(32, 14), (50, 32), (32, 50), (14, 32)], fill=RED_MAIN, outline=GOLD_MID)
    # Corner firework sparkles
    for (cx, cy) in [(12, 12), (52, 12), (12, 52), (52, 52)]:
        d.line([cx - 4, cy, cx + 4, cy], fill=GOLD_BRIGHT, width=1)
        d.line([cx, cy - 4, cx, cy + 4], fill=GOLD_BRIGHT, width=1)
        d.point((cx, cy), fill=GOLD_WHITE)
    # Clean blocky gold "福" pixel pattern centered in diamond (11x11 scaled x2)
    fu = [
        "01100111111",
        "00100000000",
        "11110111110",
        "00100100010",
        "01110111110",
        "10101000000",
        "00100111111",
        "00100101001",
        "00100111111",
        "00100101001",
        "00100111111",
    ]
    ox, oy = 21, 21
    for r, row in enumerate(fu):
        for c, ch in enumerate(row):
            if ch == "1":
                d.rectangle([ox + c * 2, oy + r * 2, ox + c * 2 + 1, oy + r * 2 + 1], fill=GOLD_BRIGHT)
    save(img, ROOT / "logo.png")

if __name__ == "__main__":
    gen_red_paper()
    gen_red_envelope()
    gen_gold_ink()
    gen_calligraphy_brush()
    gen_couplet_scroll("couplet_vertical.png", horizontal=False, fu=False)
    gen_couplet_scroll("couplet_horizontal.png", horizontal=True, fu=False)
    gen_couplet_scroll("fu_character.png", horizontal=False, fu=True)

    # Sparklers (unlit and lit overlays)
    gen_sparkler("golden_sparkler.png", [GOLD_BRIGHT, GOLD_MAIN, GOLD_MID], lit=False)
    gen_sparkler("golden_sparkler_lit.png", [GOLD_WHITE, GOLD_BRIGHT, rgba("#FFA028")], lit=True)
    gen_sparkler("crimson_sparkler.png", [rgba("#FF7050"), RED_BRIGHT, GOLD_MAIN], lit=False)
    gen_sparkler("crimson_sparkler_lit.png", [GOLD_WHITE, rgba("#FF5A38"), rgba("#FF2848")], lit=True)
    gen_sparkler("rainbow_sparkler.png", [rgba("#FF55AA"), rgba("#55FFDD"), rgba("#FFEE55"), rgba("#66AAFF")], lit=False)
    gen_sparkler("rainbow_sparkler_lit.png", [GOLD_WHITE, rgba("#FF66FF"), rgba("#44FFFF"), rgba("#FFEE44")], lit=True)

    gen_roman_candle()
    gen_gatling_firework()

    gen_couplet_table()
    gen_chinese_lantern()
    gen_firework_cake()
    gen_grand_mortar()
    gen_fountain_firework()
    gen_firecracker_string()
    gen_pure_white()
    gen_countdown_firework()

    gen_particle_spark()
    gen_particle_bloom()
    gen_particle_confetti()
    gen_logo()
    print("Generated all textures successfully!")
