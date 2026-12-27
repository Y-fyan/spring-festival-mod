#!/usr/bin/env python3
"""Render faithful effect preview images using the mod's real textures, palettes, and particle math."""
import math
import random
from pathlib import Path
from PIL import Image, ImageChops, ImageDraw, ImageFilter, ImageFont

MOD_ROOT = Path(__file__).resolve().parent.parent
ASSETS = MOD_ROOT / "src" / "main" / "resources" / "assets" / "springfestival"
LOGO_PATH = MOD_ROOT / "src" / "main" / "resources" / "logo.png"
OUT_DIR = MOD_ROOT / "docs" / "previews"
OUT_DIR.mkdir(parents=True, exist_ok=True)

def load_font(size, bold=False, kai=False):
    candidates = (
        ["STKAITI.TTF", "simkai.ttf", "msyhbd.ttc"] if kai else
        ["msyhbd.ttc", "simhei.ttf", "msyh.ttc"] if bold else
        ["msyh.ttc", "simsun.ttc"]
    )
    for name in candidates:
        p = Path(r"C:\Windows\Fonts") / name
        if p.exists():
            return ImageFont.truetype(str(p), size)
    return ImageFont.load_default()

F_TITLE = load_font(28, bold=True)
F_SUB = load_font(16, bold=False)
F_HEAD = load_font(19, bold=True)
F_LABEL = load_font(14, bold=True)
F_SMALL = load_font(12, bold=False)
F_KAI_LG = load_font(44, kai=True)
F_KAI_MD = load_font(22, kai=True)
F_KAI_SM = load_font(16, kai=True)
F_GUI = load_font(13, bold=False)
F_GUI_B = load_font(14, bold=True)

def rgb(hex_int):
    return ((hex_int >> 16) & 0xFF, (hex_int >> 8) & 0xFF, hex_int & 0xFF)

SPARK_TEX = Image.open(ASSETS / "textures" / "particle" / "festival_spark.png").convert("RGBA")
BLOOM_TEX = Image.open(ASSETS / "textures" / "particle" / "festival_bloom.png").convert("RGBA")
CONFETTI_TEX = Image.open(ASSETS / "textures" / "particle" / "festival_confetti.png").convert("RGBA")

def tint_sprite(tex, color_rgb, size, alpha_mul=1.0):
    sz = max(2, int(round(size)))
    im = tex.resize((sz, sz), Image.BILINEAR)
    r, g, b, a = im.split()
    cr, cg, cb = color_rgb
    r = r.point(lambda v: int(v * cr / 255))
    g = g.point(lambda v: int(v * cg / 255))
    b = b.point(lambda v: int(v * cb / 255))
    a = a.point(lambda v: min(255, int(v * alpha_mul)))
    return Image.merge("RGBA", (r, g, b, a))

def add_glow(canvas_rgb, x, y, tex, color_rgb, size, alpha=1.0):
    """Additive blend glow sprite onto RGB canvas for true night-sky luminance."""
    sp = tint_sprite(tex, color_rgb, size, alpha)
    sr, sg, sb, sa = sp.split()
    # Multiply rgb by alpha for additive blend
    ar = ImageChops.multiply(sr, sa)
    ag = ImageChops.multiply(sg, sa)
    ab = ImageChops.multiply(sb, sa)
    add_img = Image.merge("RGB", (ar, ag, ab))
    ix = int(round(x - sp.width / 2))
    iy = int(round(y - sp.height / 2))
    # Crop inside bounds
    w, h = canvas_rgb.size
    if ix >= w or iy >= h or ix + sp.width <= 0 or iy + sp.height <= 0:
        return
    sx0 = max(0, -ix)
    sy0 = max(0, -iy)
    dx0 = max(0, ix)
    dy0 = max(0, iy)
    cw = min(sp.width - sx0, w - dx0)
    ch = min(sp.height - sy0, h - dy0)
    if cw <= 0 or ch <= 0:
        return
    patch = canvas_rgb.crop((dx0, dy0, dx0 + cw, dy0 + ch))
    src = add_img.crop((sx0, sy0, sx0 + cw, sy0 + ch))
    canvas_rgb.paste(ImageChops.add(patch, src), (dx0, dy0))

def draw_gradient_bg(w, h, top_rgb, bot_rgb):
    img = Image.new("RGB", (w, h))
    px = img.load()
    for y in range(h):
        t = y / max(1, h - 1)
        c = (
            int(top_rgb[0] + (bot_rgb[0] - top_rgb[0]) * t),
            int(top_rgb[1] + (bot_rgb[1] - top_rgb[1]) * t),
            int(top_rgb[2] + (bot_rgb[2] - top_rgb[2]) * t),
        )
        for x in range(w):
            px[x, y] = c
    return img

def draw_stars_and_village(img, rng, horizon_y):
    d = ImageDraw.Draw(img)
    w, h = img.size
    for _ in range(140):
        sx = rng.randint(0, w - 1)
        sy = rng.randint(0, horizon_y - 25)
        b = rng.randint(140, 255)
        r = 1 if rng.random() < 0.85 else 2
        d.ellipse([sx, sy, sx + r, sy + r], fill=(b, b, min(255, b + 15)))
    # Distant snowy mountain silhouette
    pts = [(0, h)]
    for x in range(0, w + 40, 40):
        my = horizon_y - 12 - int(18 * math.sin(x * 0.008) + 12 * math.cos(x * 0.019))
        pts.append((x, my))
    pts.append((w, h))
    d.polygon(pts, fill=(14, 18, 36))
    # Foreground MC-style village roof silhouettes + glowing red lanterns
    d.rectangle([0, horizon_y + 18, w, h], fill=(10, 11, 20))
    houses = [(80, 74, 110), (260, 96, 86), (480, 66, 130), (740, 88, 120), (960, 72, 110), (1140, 94, 96)]
    for hx, hw, hh in houses:
        hy = horizon_y + 24 - hh // 2
        d.rectangle([hx, hy, hx + hw, horizon_y + 26], fill=(18, 16, 26))
        d.polygon([(hx - 12, hy + 2), (hx + hw // 2, hy - 28), (hx + hw + 12, hy + 2)], fill=(26, 20, 32))
        # Warm lit windows
        for wx in range(hx + 14, hx + hw - 16, 24):
            d.rectangle([wx, hy + 16, wx + 12, hy + 30], fill=(240, 178, 72))
        # Tiny red lantern glow under eaves
        for lx in (hx - 6, hx + hw + 6):
            add_glow(img, lx, hy + 8, BLOOM_TEX, (255, 70, 30), 28, 0.75)
            d.ellipse([lx - 4, hy + 4, lx + 4, hy + 13], fill=(230, 42, 34))

# ---------------------------------------------------------------------------
# 1. ITEMS & BLOCKS TEXTURE SHOWCASE
# ---------------------------------------------------------------------------
def render_items_overview():
    w, h = 1200, 760
    img = draw_gradient_bg(w, h, (46, 12, 14), (24, 9, 12))
    d = ImageDraw.Draw(img)
    # Festive gold double border
    d.rectangle([10, 10, w - 11, h - 11], outline=(228, 178, 56), width=3)
    d.rectangle([18, 18, w - 19, h - 19], outline=(148, 86, 24), width=1)

    # Header with real mod logo
    logo = Image.open(LOGO_PATH).convert("RGBA").resize((62, 62), Image.NEAREST)
    img.paste(logo, (36, 32), logo)
    d.text((114, 34), "新春岁禧 (springfestival) · 模组物品与方块贴图总览", font=F_TITLE, fill=(255, 224, 108))
    d.text((114, 72), "Minecraft 1.21.1 · NeoForge 21.1.219  |  基于模组真实 PNG 贴图放大展示（含未点燃 / 点燃状态对比）", font=F_SUB, fill=(235, 198, 152))
    d.line([36, 108, w - 36, 108], fill=(214, 158, 42), width=2)

    sections = [
        ("春联与福字制作材料 / 装饰", 126, [
            ("item/red_paper.png", "洒金红宣纸"),
            ("item/gold_ink.png", "鎏金墨汁"),
            ("item/calligraphy_brush.png", "狼毫年画笔"),
            ("block/couplet_table_top.png", "春联案几(顶)"),
            ("block/couplet_table_side.png", "春联案几(侧)"),
            ("item/couplet_vertical.png", "春联竖联"),
            ("item/couplet_horizontal.png", "春联横批"),
            ("item/fu_character.png", "新春福字"),
            ("block/chinese_lantern_side.png", "大红宫灯"),
        ]),
        ("仙女棒（未点燃 → 右键点燃状态）", 306, [
            ("item/golden_sparkler.png", "金辉仙女棒"),
            ("item/golden_sparkler_lit.png", "金辉(点燃)"),
            ("item/crimson_sparkler.png", "绯红仙女棒"),
            ("item/crimson_sparkler_lit.png", "绯红(点燃)"),
            ("item/rainbow_sparkler.png", "七彩仙女棒"),
            ("item/rainbow_sparkler_lit.png", "七彩(点燃)"),
        ]),
        ("手持烟花、大型地面烟花与鞭炮", 486, [
            ("item/roman_candle.png", "罗马烛光(8连发)"),
            ("item/gatling_firework.png", "加特林烟花(36连)"),
            ("block/firework_cake_side.png", "25发礼花箱(侧)"),
            ("block/firework_cake_top.png", "礼花箱(顶25孔)"),
            ("block/firework_cake_spent_top.png", "礼花箱(燃尽)"),
            ("block/grand_mortar_side.png", "巨型礼花炮筒(侧)"),
            ("block/grand_mortar_top.png", "炮筒口(顶)"),
            ("block/fountain_side.png", "满天星喷泉(侧)"),
            ("item/firecracker_string.png", "新春连环挂鞭炮"),
        ]),
    ]

    for title, sy, items in sections:
        d.text((40, sy), f"◆ {title}", font=F_HEAD, fill=(255, 214, 96))
        count = len(items)
        card_w = 114 if count >= 8 else 156
        gap = 10 if count >= 8 else 24
        start_x = 40
        for i, (rel, label) in enumerate(items):
            cx = start_x + i * (card_w + gap)
            cy = sy + 32
            ch = 122
            d.rounded_rectangle([cx, cy, cx + card_w, cy + ch], radius=8, fill=(58, 22, 24), outline=(196, 138, 42), width=2)
            tex = Image.open(ASSETS / "textures" / rel).convert("RGBA").resize((76, 76), Image.NEAREST)
            img.paste(tex, (cx + (card_w - 76) // 2, cy + 12), tex)
            bbox = d.textbbox((0, 0), label, font=F_SMALL)
            tw = bbox[2] - bbox[0]
            d.text((cx + (card_w - tw) // 2, cy + 96), label, font=F_SMALL, fill=(250, 232, 198))

    d.text((40, h - 42), "注：此图为直接读取模组内真实 PNG 贴图生成的展示卡，非游戏实机截图。", font=F_SMALL, fill=(195, 152, 128))
    out = OUT_DIR / "preview_items_and_blocks.png"
    img.save(out)
    return out

# ---------------------------------------------------------------------------
# 2. COUPLETS ON DOOR + WRITING TABLE GUI PREVIEW
# ---------------------------------------------------------------------------
def draw_scroll(d, x0, y0, x1, y1, paper, shade, border, accent, rollers=False):
    d.rectangle([x0, y0, x1, y1], fill=border)
    d.rectangle([x0 + 3, y0 + 3, x1 - 3, y1 - 3], fill=shade)
    d.rectangle([x0 + 6, y0 + 6, x1 - 6, y1 - 6], fill=paper)
    # Corner gold flourishes
    cs = 8
    for (cx, cy) in [(x0 + 6, y0 + 6), (x1 - 6 - cs, y0 + 6), (x0 + 6, y1 - 6 - cs), (x1 - 6 - cs, y1 - 6 - cs)]:
        d.rectangle([cx, cy, cx + cs, cy + cs], fill=accent)
    if rollers:
        d.rectangle([x0 - 6, y0 - 7, x1 + 6, y0 + 4], fill=border)
        d.rectangle([x0 - 6, y1 - 4, x1 + 6, y1 + 7], fill=border)
        d.rectangle([x0 - 9, y0 - 8, x0 - 2, y0 + 5], fill=accent)
        d.rectangle([x1 + 2, y0 - 8, x1 + 9, y0 + 5], fill=accent)
        d.rectangle([x0 - 9, y1 - 5, x0 - 2, y1 + 8], fill=accent)
        d.rectangle([x1 + 2, y1 - 5, x1 + 9, y1 + 8], fill=accent)

def draw_vertical_couplet(img, d, cx, y0, w, h, text, style, ink):
    paper, shade, border, accent = style
    ink_col, ink_sh = ink
    x0, x1, y1 = cx - w // 2, cx + w // 2, y0 + h
    draw_scroll(d, x0, y0, x1, y1, paper, shade, border, accent, rollers=True)
    n = len(text)
    inner_h = h - 24
    step = inner_h / n
    f = load_font(max(14, min(32, int(step * 0.80))), kai=True)
    for i, ch in enumerate(text):
        cy = y0 + 12 + (i + 0.5) * step
        bb = d.textbbox((0, 0), ch, font=f)
        tw, th = bb[2] - bb[0], bb[3] - bb[1]
        tx, ty = cx - tw // 2 - bb[0], cy - th // 2 - bb[1]
        if ink_sh:
            d.text((tx + 1, ty + 1), ch, font=f, fill=ink_sh)
        d.text((tx, ty), ch, font=f, fill=ink_col)

def draw_horizontal_banner(d, cx, cy, w, h, text, style, ink):
    paper, shade, border, accent = style
    ink_col, ink_sh = ink
    draw_scroll(d, cx - w // 2, cy - h // 2, cx + w // 2, cy + h // 2, paper, shade, border, accent, rollers=False)
    n = len(text)
    inner_w = w - 28
    step = inner_w / n
    f = load_font(max(16, min(32, int(h * 0.62))), kai=True)
    for i, ch in enumerate(text):
        tx_c = cx - inner_w / 2 + (i + 0.5) * step
        bb = d.textbbox((0, 0), ch, font=f)
        tw, th = bb[2] - bb[0], bb[3] - bb[1]
        tx, ty = tx_c - tw // 2 - bb[0], cy - th // 2 - bb[1]
        if ink_sh:
            d.text((tx + 1, ty + 1), ch, font=f, fill=ink_sh)
        d.text((tx, ty), ch, font=f, fill=ink_col)

def draw_fu_diamond(img, cx, cy, radius, ch, style, ink, inverted=False):
    paper, shade, border, accent = style
    ink_col, ink_sh = ink
    d = ImageDraw.Draw(img)
    pts_outer = [(cx, cy - radius), (cx + radius, cy), (cx, cy + radius), (cx - radius, cy)]
    r2 = radius - 5
    pts_mid = [(cx, cy - r2), (cx + r2, cy), (cx, cy + r2), (cx - r2, cy)]
    r3 = radius - 9
    pts_in = [(cx, cy - r3), (cx + r3, cy), (cx, cy + r3), (cx - r3, cy)]
    d.polygon(pts_outer, fill=border)
    d.polygon(pts_mid, fill=shade)
    d.polygon(pts_in, fill=paper)
    # Render char on temp image so inverted=True rotates cleanly 180°
    f = load_font(int(radius * 1.05), kai=True)
    sz = radius * 2
    tmp = Image.new("RGBA", (sz, sz), (0, 0, 0, 0))
    td = ImageDraw.Draw(tmp)
    bb = td.textbbox((0, 0), ch, font=f)
    tw, th = bb[2] - bb[0], bb[3] - bb[1]
    tx, ty = sz // 2 - tw // 2 - bb[0], sz // 2 - th // 2 - bb[1]
    if ink_sh:
        td.text((tx + 2, ty + 2), ch, font=f, fill=ink_sh)
    td.text((tx, ty), ch, font=f, fill=ink_col)
    if inverted:
        tmp = tmp.rotate(180)
    img.paste(tmp, (cx - sz // 2, cy - sz // 2), tmp)

def render_couplets_and_gui():
    w, h = 1240, 720
    img = draw_gradient_bg(w, h, (26, 22, 38), (44, 24, 22))
    d = ImageDraw.Draw(img)
    d.rectangle([10, 10, w - 11, h - 11], outline=(228, 178, 56), width=3)

    d.text((34, 26), "春联与福字贴墙效果 + 书写台 GUI 预览（模拟渲染）", font=F_TITLE, fill=(255, 224, 108))
    d.text((34, 62), "左侧：模拟原版门框与大红宫灯挂载效果（支持 3 种纸底纹 / 3 种墨色 / 正倒福）  |  右侧：CoupletTableScreen 真实配色与布局还原", font=F_SMALL, fill=(224, 198, 166))

    # --- LEFT PANEL: Minecraft wooden house door facade ---
    px0, py0, px1, py1 = 34, 98, 572, 680
    d.rounded_rectangle([px0, py0, px1, py1], radius=8, fill=(22, 26, 46), outline=(196, 146, 48), width=2)

    # Stone foundation & snowy ground
    d.rectangle([px0 + 2, py1 - 68, px1 - 2, py1 - 2], fill=(215, 222, 234))
    # Oak plank wall blocks (MC style grid)
    rng = random.Random(7)
    wx0, wy0, wx1, wy1 = px0 + 48, py0 + 82, px1 - 48, py1 - 68
    d.rectangle([wx0, wy0, wx1, wy1], fill=(138, 102, 64))
    for by in range(wy0, wy1, 32):
        for bx in range(wx0, wx1, 32):
            v = rng.randint(-10, 10)
            c = (138 + v, 102 + v // 2, 64 + v // 2)
            d.rectangle([bx, by, min(bx + 31, wx1), min(by + 31, wy1)], fill=c, outline=(108, 76, 44))
    # Roof eaves + snow cap
    d.polygon([(wx0 - 30, wy0 + 4), ((wx0 + wx1) // 2, py0 + 18), (wx1 + 30, wy0 + 4)], fill=(78, 32, 28))
    d.polygon([(wx0 - 34, wy0 + 2), ((wx0 + wx1) // 2, py0 + 14), (wx1 + 34, wy0 + 2),
               (wx1 + 30, wy0 + 10), ((wx0 + wx1) // 2, py0 + 22), (wx0 - 30, wy0 + 10)], fill=(230, 236, 245))

    # Hanging glowing Chinese lanterns on both eaves!
    lantern_tex = Image.open(ASSETS / "textures" / "block" / "chinese_lantern_side.png").convert("RGBA").resize((44, 44), Image.NEAREST)
    for lx in (wx0 + 26, wx1 - 26):
        add_glow(img, lx, wy0 + 46, BLOOM_TEX, (255, 118, 42), 140, 0.7)
        d.line([lx, wy0 + 8, lx, wy0 + 26], fill=(224, 178, 56), width=3)
        img.paste(lantern_tex, (lx - 22, wy0 + 26), lantern_tex)
        d.rectangle([lx - 4, wy0 + 70, lx + 4, wy0 + 84], fill=(220, 42, 34))

    # Double wooden oak door centered
    dcx = (wx0 + wx1) // 2
    door_w, door_h = 152, 224
    dy0, dy1 = wy1 - door_h, wy1
    d.rectangle([dcx - door_w // 2 - 4, dy0 - 4, dcx + door_w // 2 + 4, dy1], fill=(72, 46, 24))
    for side_x in (dcx - door_w // 2, dcx + 1):
        d.rectangle([side_x, dy0, side_x + door_w // 2 - 2, dy1], fill=(156, 114, 68), outline=(92, 60, 32), width=2)
        d.rectangle([side_x + 12, dy0 + 20, side_x + door_w // 2 - 14, dy0 + 80], fill=(96, 68, 40), outline=(74, 48, 24))
        d.rectangle([side_x + 12, dy0 + 104, side_x + door_w // 2 - 14, dy0 + 194], fill=(122, 86, 48), outline=(74, 48, 24))
    # Iron/gold handles
    d.rectangle([dcx - 14, dy0 + 114, dcx - 8, dy0 + 124], fill=(60, 56, 52))
    d.rectangle([dcx + 8, dy0 + 114, dcx + 14, dy0 + 124], fill=(60, 56, 52))

    RED_GOLD = ((198, 31, 31), (147, 18, 20), (242, 189, 41), (255, 229, 127))
    BROCADE = ((142, 17, 24), (93, 10, 16), (230, 176, 34), (255, 218, 102))
    YELLOW = ((217, 161, 38), (168, 116, 18), (184, 29, 26), (224, 57, 46))
    INK_GOLD = ((255, 223, 90), (125, 75, 0))
    INK_BLACK = ((26, 20, 18), None)
    INK_VERM = ((163, 13, 18), (71, 4, 6))

    # Couplet set mounted on door frame!
    draw_horizontal_banner(d, dcx, dy0 - 44, 216, 56, "万象更新", RED_GOLD, INK_GOLD)
    draw_vertical_couplet(img, d, dcx - door_w // 2 - 42, dy0 - 4, 56, 226, "爆竹声中一岁除", RED_GOLD, INK_GOLD)
    draw_vertical_couplet(img, d, dcx + door_w // 2 + 42, dy0 - 4, 56, 226, "春风送暖入屠苏", RED_GOLD, INK_GOLD)
    # Inverted Fu (倒福!) on door!
    draw_fu_diamond(img, dcx, dy0 + 82, 46, "福", RED_GOLD, INK_GOLD, inverted=True)

    # Bottom style swatch strip inside left panel
    sw_y = py1 - 54
    d.text((px0 + 18, sw_y + 14), "更多纸张/墨色：", font=F_SMALL, fill=(76, 34, 24))
    draw_fu_diamond(img, px0 + 188, sw_y + 22, 26, "福", RED_GOLD, INK_GOLD, inverted=False)
    draw_fu_diamond(img, px0 + 278, sw_y + 22, 26, "福", BROCADE, INK_GOLD, inverted=True)
    draw_fu_diamond(img, px0 + 368, sw_y + 22, 26, "春", YELLOW, INK_VERM, inverted=False)
    draw_fu_diamond(img, px0 + 458, sw_y + 22, 26, "吉", YELLOW, INK_BLACK, inverted=False)

    # --- RIGHT PANEL: Exact CoupletTableScreen (262x220 scaled 2.22x) ---
    sc = 2.22
    gx0, gy0 = 598, 122
    gw, gh = int(262 * sc), int(220 * sc)

    def gf(rx, ry, rx1, ry1, col):
        d.rectangle([gx0 + int(rx * sc), gy0 + int(ry * sc), gx0 + int(rx1 * sc), gy0 + int(ry1 * sc)], fill=col)

    def gbtn(rx, ry, rw, rh, label, active=True):
        bg = (118, 118, 118) if active else (72, 72, 72)
        bd_hi = (176, 176, 176) if active else (95, 95, 95)
        bd_lo = (52, 52, 52) if active else (42, 42, 42)
        gf(rx, ry, rx + rw, ry + rh, bd_lo)
        gf(rx, ry, rx + rw - 1, ry + rh - 1, bd_hi)
        gf(rx + 1, ry + 1, rx + rw - 1, ry + rh - 1, bg)
        bb = d.textbbox((0, 0), label, font=F_GUI)
        tw, th = bb[2] - bb[0], bb[3] - bb[1]
        d.text((gx0 + (rx + rw / 2) * sc - tw / 2, gy0 + (ry + rh / 2) * sc - th / 2 - 1),
               label, font=F_GUI, fill=(255, 255, 255) if active else (175, 175, 175))

    def gslot(rx, ry):
        gf(rx, ry, rx + 18, ry + 18, (143, 107, 58))
        gf(rx + 1, ry + 1, rx + 17, ry + 17, (217, 195, 156))

    # GUI frame (exact hex colors from CoupletTableScreen.java!)
    gf(0, 0, 262, 220, (62, 18, 18))
    gf(2, 2, 260, 218, (212, 157, 40))
    gf(4, 4, 258, 216, (90, 23, 23))
    gf(6, 6, 256, 214, (245, 230, 200))
    gf(6, 6, 256, 18, (158, 23, 27))
    gf(6, 18, 256, 19, (230, 180, 56))
    d.text((gx0 + 131 * sc - 72, gy0 + 8 * sc - 2), "新春春联与福字书写台", font=F_GUI_B, fill=(255, 229, 127))

    # Tabs
    for i, lbl in enumerate(["上联", "下联", "横批", "福字"]):
        gbtn(10 + i * 38, 20, 36, 16, lbl, active=(i != 0))
    # EditBox
    gf(10, 42, 160, 60, (160, 160, 160))
    gf(11, 43, 159, 59, (0, 0, 0))
    d.text((gx0 + 16 * sc, gy0 + 47 * sc - 1), "爆竹声中一岁除|", font=F_GUI_B, fill=(240, 240, 240))
    # Option buttons
    gbtn(10, 64, 74, 16, "纸：洒金红纸")
    gbtn(86, 64, 74, 16, "墨：烫金")
    gbtn(10, 82, 74, 16, "大门双格联")
    gbtn(86, 82, 74, 16, "换经典吉言")
    gbtn(10, 100, 74, 16, "题写单件")
    gbtn(86, 100, 74, 16, "一键整副")

    # Material box bottom-left
    gf(10, 125, 72, 196, (140, 28, 31))
    gf(12, 127, 70, 194, (234, 210, 168))
    gslot(17, 130)
    gslot(43, 130)
    rp_ico = Image.open(ASSETS / "textures" / "item" / "red_paper.png").convert("RGBA").resize((30, 30), Image.NEAREST)
    gi_ico = Image.open(ASSETS / "textures" / "item" / "gold_ink.png").convert("RGBA").resize((30, 30), Image.NEAREST)
    img.paste(rp_ico, (gx0 + int(19 * sc), gy0 + int(132 * sc)), rp_ico)
    img.paste(gi_ico, (gx0 + int(45 * sc), gy0 + int(132 * sc)), gi_ico)
    d.text((gx0 + 16 * sc, gy0 + 151 * sc), "红纸", font=F_SMALL, fill=(122, 20, 20))
    d.text((gx0 + 42 * sc, gy0 + 151 * sc), "金墨", font=F_SMALL, fill=(122, 20, 20))
    d.text((gx0 + 15 * sc, gy0 + 165 * sc), "单:1纸1墨", font=F_SMALL, fill=(90, 46, 20))
    d.text((gx0 + 15 * sc, gy0 + 177 * sc), "套:3纸1墨", font=F_SMALL, fill=(90, 46, 20))

    # Live preview pane top-right of GUI
    gf(168, 21, 252, 115, (125, 27, 30))
    gf(170, 23, 250, 113, (58, 31, 24))
    draw_horizontal_banner(d, gx0 + int(210 * sc), gy0 + int(35 * sc), int(58 * sc), int(15 * sc), "万象更新", RED_GOLD, INK_GOLD)
    draw_vertical_couplet(img, d, gx0 + int(189 * sc), gy0 + int(48 * sc), int(18 * sc), int(62 * sc), "爆竹声中一岁除", RED_GOLD, INK_GOLD)
    draw_vertical_couplet(img, d, gx0 + int(231 * sc), gy0 + int(48 * sc), int(18 * sc), int(62 * sc), "春风送暖入屠苏", RED_GOLD, INK_GOLD)

    # Player inventory slots
    d.text((gx0 + 88 * sc, gy0 + 119 * sc), "物品栏", font=F_SMALL, fill=(74, 37, 16))
    for r in range(3):
        for c in range(9):
            gslot(87 + c * 18, 130 + r * 18)
    for c in range(9):
        gslot(87 + c * 18, 188)

    # Caption under GUI
    d.text((gx0 + 12, gy0 + gh + 18), "● 支持中文输入法直接书写任意词句，右侧实时预览", font=F_SUB, fill=(255, 224, 130))
    d.text((gx0 + 12, gy0 + gh + 44), "● 内置 22 组经典与 MC 彩蛋春联，如「红石通达连千里 / 钻石满仓庆丰年」", font=F_SMALL, fill=(224, 198, 166))
    d.text((gx0 + 12, gy0 + gh + 66), "● 注：此图为依据渲染器与 GUI 代码参数还原的模拟效果预览图。", font=F_SMALL, fill=(190, 150, 130))

    out = OUT_DIR / "preview_couplets_and_gui.png"
    img.save(out)
    return out

# ---------------------------------------------------------------------------
# 3. ALL 7 LARGE AERIAL FIREWORK PATTERNS (exact FU_BITMAP & palettes!)
# ---------------------------------------------------------------------------
FU_BITMAP = [
    ".##..######",
    "..#........",
    "####.#####.",
    "..#..#...#.",
    ".###.#####.",
    "#.#.#......",
    "..#..######",
    "..#..#.#..#",
    "..#..######",
    "..#..#.#..#",
    "..#..######",
]

PALETTES = {
    "crimson_gold": [(255, 51, 40), (255, 216, 77), (255, 122, 38), (255, 244, 192)],
    "imperial_jade": [(46, 255, 148), (255, 228, 92), (0, 217, 181), (217, 255, 240)],
    "royal_sapphire": [(59, 140, 255), (76, 247, 255), (234, 246, 255), (255, 224, 102)],
    "violet_dawn": [(199, 77, 255), (255, 94, 196), (255, 217, 102), (255, 229, 255)],
    "rainbow_fest": [(255, 46, 77), (255, 168, 38), (255, 235, 59), (56, 255, 126), (56, 199, 255), (191, 82, 255), (255, 102, 196)],
}

def burst_peony(img, cx, cy, pal, rad, rng):
    add_glow(img, cx, cy, BLOOM_TEX, (255, 245, 208), rad * 0.9, 0.55)
    add_glow(img, cx, cy, BLOOM_TEX, pal[0], rad * 1.4, 0.35)
    for i in range(130):
        th = rng.random() * math.tau
        ph = math.acos(2 * rng.random() - 1)
        r = rad * (0.72 + rng.random() * 0.32)
        px = cx + math.sin(ph) * math.cos(th) * r
        py = cy + math.cos(ph) * r + (r / rad) ** 2 * 10
        col = pal[i % len(pal)]
        # Faint radial trail dots
        for t in (0.45, 0.68, 0.85):
            add_glow(img, cx + (px - cx) * t, cy + (py - cy) * t, SPARK_TEX, col, 6, 0.32)
        add_glow(img, px, py, SPARK_TEX, col, 14, 0.92)
    for i in range(44):
        th = rng.random() * math.tau
        r = rad * (0.2 + rng.random() * 0.3)
        add_glow(img, cx + math.cos(th) * r, cy + math.sin(th) * r, SPARK_TEX, (255, 248, 214), 10, 0.85)

def burst_willow(img, cx, cy, pal, rad, rng):
    add_glow(img, cx, cy, BLOOM_TEX, (255, 230, 140), rad * 1.1, 0.4)
    for i in range(95):
        ang = rng.random() * math.tau
        spd = rad * (0.45 + rng.random() * 0.65)
        vx = math.cos(ang) * spd
        vy = math.sin(ang) * spd * 0.72 - rad * 0.15
        col = pal[i % len(pal)] if len(pal) > 5 else ((255, 242, 176) if i % 3 == 0 else (255, 201, 64))
        for step in range(1, 10):
            t = step / 9.0
            px = cx + vx * t
            py = cy + vy * t + (t ** 2.1) * rad * 0.92
            alpha = 0.25 + 0.68 * t
            c = col if t > 0.45 else (255, 224, 128)
            add_glow(img, px, py, SPARK_TEX, c, 5 + t * 8, alpha * (0.45 if step < 9 else 1.0))

def burst_double_ring(img, cx, cy, pal, rad, rng):
    add_glow(img, cx, cy, BLOOM_TEX, pal[1], rad * 0.85, 0.4)
    for ring in range(2):
        tilt = 0.48 if ring == 0 else -0.52
        col = pal[ring % len(pal)]
        for i in range(64):
            a = math.tau * i / 64
            rx = math.cos(a) * rad
            ry = math.sin(a) * rad * 0.36
            x2 = rx * math.cos(tilt) - ry * math.sin(tilt)
            y2 = rx * math.sin(tilt) + ry * math.cos(tilt)
            add_glow(img, cx + x2, cy + y2, SPARK_TEX, col, 14, 0.95)
            add_glow(img, cx + x2 * 0.88, cy + y2 * 0.88, SPARK_TEX, (255, 255, 255), 6, 0.35)
    for i in range(28):
        a = rng.random() * math.tau
        r = rng.random() * rad * 0.32
        add_glow(img, cx + math.cos(a) * r, cy + math.sin(a) * r, SPARK_TEX, (255, 255, 255), 11, 0.85)

def burst_heart(img, cx, cy, pal, rad, rng):
    add_glow(img, cx, cy, BLOOM_TEX, (255, 110, 180), rad * 1.1, 0.35)
    for i in range(96):
        t = math.tau * i / 96
        hx = 16 * (math.sin(t) ** 3) / 16.0
        hy = -(13 * math.cos(t) - 5 * math.cos(2 * t) - 2 * math.cos(3 * t) - math.cos(4 * t)) / 16.0
        col = (255, 216, 133) if i % 4 == 0 else pal[i % len(pal)]
        add_glow(img, cx + hx * rad, cy + hy * rad, SPARK_TEX, col, 15, 0.95)
    for i in range(44):
        t = math.tau * i / 44
        hx = 16 * (math.sin(t) ** 3) / 16.0 * 0.56
        hy = -(13 * math.cos(t) - 5 * math.cos(2 * t) - 2 * math.cos(3 * t) - math.cos(4 * t)) / 16.0 * 0.56
        add_glow(img, cx + hx * rad, cy + hy * rad, SPARK_TEX, (255, 240, 245), 11, 0.88)

def burst_star(img, cx, cy, pal, rad, rng):
    add_glow(img, cx, cy, BLOOM_TEX, (255, 235, 112), rad * 0.95, 0.4)
    for i in range(100):
        edge = (i / 100.0) * 10.0
        seg = int(edge)
        lt = edge - seg
        a0 = -math.pi / 2 + seg * math.pi / 5
        a1 = -math.pi / 2 + (seg + 1) * math.pi / 5
        r0 = 1.0 if seg % 2 == 0 else 0.42
        r1 = 1.0 if (seg + 1) % 2 == 0 else 0.42
        px = cx + (math.cos(a0) * r0 * (1 - lt) + math.cos(a1) * r1 * lt) * rad
        py = cy + (math.sin(a0) * r0 * (1 - lt) + math.sin(a1) * r1 * lt) * rad
        col = (255, 235, 112) if seg % 2 == 0 else pal[0]
        add_glow(img, px, py, SPARK_TEX, col, 14, 0.96)

def burst_brocade(img, cx, cy, pal, rad, rng):
    add_glow(img, cx, cy, BLOOM_TEX, (255, 222, 102), rad * 1.25, 0.45)
    for i in range(130):
        th = rng.random() * math.tau
        ph = math.acos(2 * rng.random() - 1)
        spd = rad * (0.55 + rng.random() * 0.55)
        vx = math.sin(ph) * math.cos(th) * spd
        vy = math.cos(ph) * spd * 0.85
        col = (255, 222, 102) if i % 2 == 0 else pal[i % len(pal)]
        for step in range(1, 8):
            t = step / 7.0
            px = cx + vx * t
            py = cy + vy * t + (t ** 2) * rad * 0.48
            add_glow(img, px, py, SPARK_TEX, col, 5 + t * 8, 0.25 + 0.7 * t * (0.5 if step < 7 else 1.0))

def burst_fu(img, cx, cy, pal, rad, rng):
    add_glow(img, cx, cy, BLOOM_TEX, (255, 180, 60), rad * 1.5, 0.45)
    # Diamond crimson & gold border ring!
    for i in range(64):
        t = i / 64.0 * 4.0
        side = int(t)
        f = t - side
        if side == 0: dx, dy = rad * f, -rad * (1 - f)
        elif side == 1: dx, dy = rad * (1 - f), rad * f
        elif side == 2: dx, dy = -rad * f, rad * (1 - f)
        else: dx, dy = -rad * (1 - f), -rad * f
        col = (255, 46, 46) if i % 2 == 0 else (255, 216, 77)
        add_glow(img, cx + dx, cy + dy, SPARK_TEX, col, 16, 0.95)
    # Exact 11x11 verified FU_BITMAP!
    rows = len(FU_BITMAP)
    cols = len(FU_BITMAP[0])
    spacing = rad * 0.088
    for r, row in enumerate(FU_BITMAP):
        for c, ch in enumerate(row):
            if ch == "#":
                px = cx + (c - (cols - 1) / 2) * spacing
                py = cy + (r - (rows - 1) / 2) * spacing
                add_glow(img, px, py, BLOOM_TEX, (255, 200, 50), 16, 0.45)
                add_glow(img, px, py, SPARK_TEX, (255, 232, 108), 16, 1.0)
    for i in range(44):
        a = rng.random() * math.tau
        r = rad * (1.1 + rng.random() * 0.35)
        add_glow(img, cx + math.cos(a) * r, cy + math.sin(a) * r, SPARK_TEX, (255, 244, 192), 11, 0.8)

def render_fireworks_night_sky():
    w, h = 1280, 740
    img = draw_gradient_bg(w, h, (6, 8, 22), (24, 18, 42))
    rng = random.Random(2027)
    draw_stars_and_village(img, rng, h - 106)

    # Grand central "福" burst!
    burst_fu(img, 640, 256, PALETTES["crimson_gold"], 144, rng)
    # Flanking 6 distinct patterns!
    burst_peony(img, 148, 215, PALETTES["crimson_gold"], 96, rng)
    burst_willow(img, 368, 198, PALETTES["rainbow_fest"], 92, rng)
    burst_double_ring(img, 912, 198, PALETTES["royal_sapphire"], 96, rng)
    burst_heart(img, 1122, 224, PALETTES["violet_dawn"], 96, rng)
    burst_star(img, 248, 445, PALETTES["crimson_gold"], 88, rng)
    burst_brocade(img, 1028, 438, PALETTES["imperial_jade"], 92, rng)

    # Subtle rising comet trail leading up to central Fu
    for i in range(26):
        t = i / 25.0
        tx = 640 + math.sin(t * 2.5) * 6
        ty = h - 98 - t * 210
        add_glow(img, tx, ty, SPARK_TEX, (255, 226, 128), 6 + t * 5, 0.25 + 0.55 * t)

    d = ImageDraw.Draw(img)
    d.rectangle([10, 10, w - 11, h - 11], outline=(228, 178, 56), width=2)
    d.text((34, 24), "大型高空礼花 · 7 种图案夜空绽放模拟效果", font=F_TITLE, fill=(255, 224, 108))
    d.text((34, 60), "使用模组真实 festival_spark / festival_bloom 粒子贴图、色盘与 11×11「福」字点阵算法绘制（192 格远距可见）", font=F_SMALL, fill=(220, 210, 235))

    labels = [
        (148, 336, "红金牡丹 (PEONY)"),
        (368, 332, "垂落金柳 (WILLOW)"),
        (640, 428, "★ 压轴「福」字礼花 (FU_BURST)"),
        (912, 322, "星河双环 (DOUBLE_RING)"),
        (1122, 352, "祥云心形 (HEART)"),
        (248, 554, "金星闪耀 (STAR)"),
        (1028, 558, "锦冠瀑布 (BROCADE)"),
    ]
    for lx, ly, txt in labels:
        bb = d.textbbox((0, 0), txt, font=F_LABEL)
        tw = bb[2] - bb[0]
        d.rounded_rectangle([lx - tw // 2 - 10, ly - 12, lx + tw // 2 + 10, ly + 14], radius=6, fill=(24, 16, 36), outline=(212, 162, 52))
        d.text((lx - tw // 2, ly - 8), txt, font=F_LABEL, fill=(255, 232, 138))

    d.text((34, h - 38), "注：此图为依据模组粒子算法渲染的模拟效果预览图，非 Minecraft 实机截图。", font=F_SMALL, fill=(185, 175, 200))
    out = OUT_DIR / "preview_fireworks_night_sky.png"
    img.save(out)
    return out

# ---------------------------------------------------------------------------
# 4. HANDHELD SPARKLERS, ROMAN CANDLE, GATLING, FOUNTAIN & FIRECRACKERS
# ---------------------------------------------------------------------------
def render_handheld_and_ground():
    w, h = 1240, 740
    img = draw_gradient_bg(w, h, (16, 12, 26), (10, 8, 18))
    rng = random.Random(2028)
    d = ImageDraw.Draw(img)
    d.rectangle([10, 10, w - 11, h - 11], outline=(228, 178, 56), width=2)
    d.text((34, 24), "仙女棒 / 手持烟花 / 地面喷泉 / 连环鞭炮 效果预览（模拟渲染）", font=F_TITLE, fill=(255, 224, 108))

    panels = [
        (30, 78, 580, 302, "① 手持仙女棒（金辉 / 绯红 / 七彩）— 挥舞星火弧线"),
        (630, 78, 580, 302, "② 手持烟花（罗马烛光 8 连发 & 新春加特林 36 连发）"),
        (30, 400, 580, 294, "③ 满天星喷泉烟花（三阶段 12 秒高喷）"),
        (630, 400, 580, 294, "④ 新春连环挂鞭炮 & 大型 25 发礼花箱"),
    ]
    for px, py, pw, ph, title in panels:
        sub = draw_gradient_bg(pw, ph, (10, 10, 24), (24, 16, 30))
        img.paste(sub, (px, py))

    # Panel 1: 3 sparklers waving glowing arcs
    sp_specs = [
        ("golden_sparkler_lit.png", (150, 260), (255, 221, 102), (255, 123, 26), False),
        ("crimson_sparkler_lit.png", (320, 232), (255, 92, 56), (255, 196, 120), False),
        ("rainbow_sparkler_lit.png", (490, 260), (255, 92, 255), (68, 255, 255), True),
    ]
    for idx, (fn, (sx, sy), c1, c2, rainbow) in enumerate(sp_specs):
        # Waving arc trail
        for k in range(34):
            t = k / 33.0
            ax = sx + 22 - t * 115
            ay = sy - 22 + math.sin(t * 3.1) * 46 + t * 28
            col = (
                int(128 + 127 * math.sin(t * 6.0)),
                int(128 + 127 * math.sin(t * 6.0 + 2.1)),
                int(128 + 127 * math.sin(t * 6.0 + 4.2)),
            ) if rainbow else (c1 if k % 2 == 0 else c2)
            add_glow(img, ax, ay, SPARK_TEX, col, 6 + (1 - t) * 8, 0.25 + (1 - t) * 0.6)
        # Main tip radiant spray
        add_glow(img, sx + 22, sy - 22, BLOOM_TEX, c1, 66, 0.85)
        for _ in range(42):
            ang = rng.random() * math.tau
            dist = 10 + rng.random() * 58
            tx = sx + 22 + math.cos(ang) * dist
            ty = sy - 22 + math.sin(ang) * dist + (dist / 60) ** 2 * 18
            col = (
                int(128 + 127 * math.sin(ang)),
                int(128 + 127 * math.sin(ang + 2.1)),
                int(128 + 127 * math.sin(ang + 4.2)),
            ) if rainbow else (c1 if rng.random() < 0.65 else c2)
            add_glow(img, tx, ty, SPARK_TEX, col, 8 + rng.random() * 7, 0.9)
        ico = Image.open(ASSETS / "textures" / "item" / fn).convert("RGBA").resize((68, 68), Image.NEAREST)
        img.paste(ico, (sx - 34, sy - 34), ico)

    # Panel 2: Roman Candle & Gatling barrage
    rc = Image.open(ASSETS / "textures" / "item" / "roman_candle.png").convert("RGBA").resize((68, 68), Image.NEAREST)
    img.paste(rc, (662, 278), rc)
    gt = Image.open(ASSETS / "textures" / "item" / "gatling_firework.png").convert("RGBA").resize((76, 76), Image.NEAREST)
    img.paste(gt, (660, 170), gt)
    # Rapid rainbow barrage arcs!
    for i in range(11):
        ang = -0.52 + i * 0.085
        col = PALETTES["rainbow_fest"][i % 7]
        for s in range(18):
            t = s / 17.0
            bx = 724 + math.cos(ang) * (t * 255)
            by = 188 + math.sin(ang) * (t * 210) + t * t * 38
            add_glow(img, bx, by, SPARK_TEX, col, 6 + t * 5, 0.3 + 0.6 * t)
    burst_peony(img, 1020, 175, PALETTES["rainbow_fest"], 60, rng)
    burst_fu(img, 1118, 222, PALETTES["crimson_gold"], 52, rng)
    burst_double_ring(img, 965, 298, PALETTES["royal_sapphire"], 46, rng)
    # Roman candle tracers
    for i in range(2):
        col = PALETTES["crimson_gold"][i]
        for s in range(16):
            t = s / 15.0
            add_glow(img, 720 + t * 210, 295 - t * 25 + i * 18, SPARK_TEX, col, 7 + t * 4, 0.4 + 0.55 * t)

    # Panel 3: 3-phase Starlight Fountain geyser
    ft_x, ft_y = 320, 672
    ft_ico = Image.open(ASSETS / "textures" / "block" / "fountain_side.png").convert("RGBA").resize((44, 48), Image.NEAREST)
    img.paste(ft_ico, (ft_x - 22, ft_y - 34), ft_ico)
    add_glow(img, ft_x, ft_y - 42, BLOOM_TEX, (255, 224, 128), 85, 0.85)
    for i in range(180):
        vx = (rng.random() - 0.5) * 2.2
        vy = 0.65 + rng.random() * 1.45
        t = rng.random()
        px = ft_x + vx * t * 92
        py = ft_y - 38 - vy * t * 185 + (t ** 2) * 145
        col = PALETTES["rainbow_fest"][i % 7] if i % 4 == 0 else ((255, 240, 180) if i % 2 == 0 else (255, 130, 38))
        add_glow(img, px, py, SPARK_TEX, col, 6 + rng.random() * 9, 0.88)

    # Panel 4: Firecracker string + confetti + 25-shot cake box launching
    fc_ico = Image.open(ASSETS / "textures" / "block" / "firecracker_string.png").convert("RGBA").resize((92, 92), Image.NEAREST)
    img.paste(fc_ico, (715, 486), fc_ico)
    for _ in range(36):
        fx = 760 + (rng.random() - 0.5) * 115
        fy = 550 + (rng.random() - 0.5) * 110
        add_glow(img, fx, fy, SPARK_TEX, (255, 200, 72) if rng.random() < 0.5 else (255, 76, 34), 10, 0.85)
    # Tumbling red/gold paper confetti!
    for _ in range(70):
        cx = 760 + (rng.random() - 0.5) * 210
        cy = 505 + rng.random() * 185
        col = (255, 200, 51) if rng.random() < 0.2 else (217, 30, 38)
        sp = tint_sprite(CONFETTI_TEX, col, 8 + rng.random() * 5, 0.92).rotate(rng.randint(0, 180), expand=True)
        img.paste(sp, (int(cx), int(cy)), sp)

    # 25-shot Cake Box + multi-volley sky shoots
    ck_ico = Image.open(ASSETS / "textures" / "block" / "firework_cake_side.png").convert("RGBA").resize((66, 52), Image.NEAREST)
    img.paste(ck_ico, (1012, 622), ck_ico)
    for dx in (-18, 0, 18):
        for s in range(18):
            t = s / 17.0
            add_glow(img, 1045 + dx * (1 + t * 2.6), 620 - t * 145, SPARK_TEX, (255, 224, 112), 6 + t * 5, 0.35 + 0.6 * t)
    burst_peony(img, 995, 488, PALETTES["crimson_gold"], 48, rng)
    burst_willow(img, 1108, 492, PALETTES["imperial_jade"], 46, rng)

    # Draw panel borders & crisp titles on top
    d = ImageDraw.Draw(img)
    for px, py, pw, ph, title in panels:
        d.rectangle([px, py, px + pw, py + ph], outline=(212, 162, 52), width=2)
        d.rectangle([px, py, px + pw, py + 28], fill=(82, 22, 24))
        d.text((px + 12, py + 5), title, font=F_LABEL, fill=(255, 226, 128))

    d.text((34, h - 32), "注：此图为依据模组真实贴图、配色与粒子参数绘制的模拟效果预览图，非游戏实机截图。", font=F_SMALL, fill=(195, 165, 155))
    out = OUT_DIR / "preview_handheld_and_ground.png"
    img.save(out)
    return out

if __name__ == "__main__":
    for fn in (render_items_overview, render_couplets_and_gui, render_fireworks_night_sky, render_handheld_and_ground):
        p = fn()
        print("Saved:", p)
