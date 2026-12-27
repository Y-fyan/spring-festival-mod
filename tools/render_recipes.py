#!/usr/bin/env python3
"""Render Minecraft-style 3x3 crafting recipe guide images directly from actual recipe JSONs."""
import io
import json
import zipfile
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont

MOD_ROOT = Path(__file__).resolve().parent.parent
RECIPE_DIR = MOD_ROOT / "src" / "main" / "resources" / "data" / "springfestival" / "recipe"
ASSETS = MOD_ROOT / "src" / "main" / "resources" / "assets" / "springfestival" / "textures"
LOGO_PATH = MOD_ROOT / "src" / "main" / "resources" / "logo.png"
MC_RES_JAR = MOD_ROOT / "build" / "moddev" / "artifacts" / "neoforge-21.1.219-client-extra-aka-minecraft-resources.jar"
OUT_DIR = MOD_ROOT / "docs" / "recipes"
OUT_DIR.mkdir(parents=True, exist_ok=True)

def load_font(size, bold=False):
    names = ["msyhbd.ttc", "simhei.ttf", "msyh.ttc"] if bold else ["msyh.ttc", "simsun.ttc"]
    for n in names:
        p = Path(r"C:\Windows\Fonts") / n
        if p.exists():
            return ImageFont.truetype(str(p), size)
    return ImageFont.load_default()

F_TITLE = load_font(28, bold=True)
F_SUB = load_font(15, bold=False)
F_CARD = load_font(16, bold=True)
F_BADGE = load_font(11, bold=True)
F_CNT = load_font(14, bold=True)
F_LEG = load_font(12, bold=False)
F_NOTE = load_font(13, bold=False)

zh_names = {
    "minecraft:paper": "纸",
    "minecraft:red_dye": "红染料",
    "minecraft:black_dye": "黑染料",
    "minecraft:ink_sac": "墨囊",
    "minecraft:gold_nugget": "金粒",
    "minecraft:gold_ingot": "金锭",
    "minecraft:iron_ingot": "铁锭",
    "minecraft:feather": "羽毛",
    "minecraft:stick": "木棍",
    "#minecraft:planks": "任意木板",
    "minecraft:torch": "火把",
    "minecraft:gunpowder": "火药",
    "minecraft:glowstone_dust": "荧石粉",
    "minecraft:string": "线",
    "springfestival:red_paper": "红纸",
    "springfestival:gold_ink": "金墨",
    "springfestival:calligraphy_brush": "毛笔",
    "springfestival:couplet_table": "春联案几",
    "springfestival:chinese_lantern": "大红宫灯",
    "springfestival:couplet_vertical": "春联竖联",
    "springfestival:couplet_horizontal": "春联横批",
    "springfestival:fu_character": "新春福字",
    "springfestival:golden_sparkler": "金辉仙女棒",
    "springfestival:crimson_sparkler": "绯红仙女棒",
    "springfestival:rainbow_sparkler": "七彩仙女棒",
    "springfestival:roman_candle": "罗马烛光",
    "springfestival:gatling_firework": "新春加特林",
    "springfestival:firework_cake": "25发礼花箱",
    "springfestival:grand_mortar": "巨型礼花炮筒",
    "springfestival:fountain_firework": "满天星喷泉",
    "springfestival:firecracker_string": "连环挂鞭炮",
}

mc_zip = zipfile.ZipFile(MC_RES_JAR, "r") if MC_RES_JAR.exists() else None
icon_cache = {}

def load_mc_tex(path_in_jar):
    if mc_zip and path_in_jar in mc_zip.namelist():
        return Image.open(io.BytesIO(mc_zip.read(path_in_jar))).convert("RGBA")
    return None

def make_iso_block(top_im, left_im, right_im, size=40):
    """Build a crisp Minecraft-style isometric 3D block icon from top/side textures."""
    # Render high-res affine faces onto transparent canvas
    canvas = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    def shade(im, factor):
        r, g, b, a = im.split()
        r = r.point(lambda v: int(v * factor))
        g = g.point(lambda v: int(v * factor))
        b = b.point(lambda v: int(v * factor))
        return Image.merge("RGBA", (r, g, b, a))

    s = 16
    t_im = top_im.resize((s, s), Image.NEAREST)
    l_im = shade(left_im.resize((s, s), Image.NEAREST), 0.82)
    r_im = shade(right_im.resize((s, s), Image.NEAREST), 0.65)

    # Pixel-mapped isometric cube centered in canvas
    cx, cy = size / 2.0, size / 2.0 + 1
    hw = size * 0.42
    hh = hw * 0.52
    bh = hw * 0.96
    px = canvas.load()
    tpx, lpx, rpx = t_im.load(), l_im.load(), r_im.load()

    # Draw simple nearest-sampled isometric faces via inverse mapping
    for py_i in range(size):
        for px_i in range(size):
            dx = px_i + 0.5 - cx
            dy = py_i + 0.5 - cy
            # Top diamond: center at (0, -hh), corners top(0,-2hh) right(hw,-hh) bot(0,0) left(-hw,-hh)
            u = (dx / hw + (dy + hh) / hh) / 2.0 + 0.5
            v = ((dy + hh) / hh - dx / hw) / 2.0 + 0.5
            if 0.0 <= u < 1.0 and 0.0 <= v < 1.0:
                c = tpx[min(15, int(u * 16)), min(15, int(v * 16))]
                if c[3] > 0:
                    px[px_i, py_i] = c
                continue
            # Left face: x in [-hw, 0], top edge from (-hw,-hh) to (0,0), height bh
            if -hw <= dx < 0:
                u = (dx + hw) / hw
                top_y = -hh * (1.0 - u)
                v = (dy - top_y) / bh
                if 0.0 <= v < 1.0:
                    c = lpx[min(15, int(u * 16)), min(15, int(v * 16))]
                    if c[3] > 0:
                        px[px_i, py_i] = c
                continue
            # Right face: x in [0, hw], top edge from (0,0) to (hw,-hh), height bh
            if 0 <= dx <= hw:
                u = dx / hw
                top_y = -hh * u
                v = (dy - top_y) / bh
                if 0.0 <= v < 1.0:
                    c = rpx[min(15, int(u * 16)), min(15, int(v * 16))]
                    if c[3] > 0:
                        px[px_i, py_i] = c
    return canvas

def get_icon(item_id, size=36):
    key = (item_id, size)
    if key in icon_cache:
        return icon_cache[key]

    im = None
    if item_id == "#minecraft:planks":
        p = load_mc_tex("assets/minecraft/textures/block/oak_planks.png")
        if p:
            im = make_iso_block(p, p, p, size)
    elif item_id.startswith("minecraft:"):
        name = item_id.split(":", 1)[1]
        im = load_mc_tex(f"assets/minecraft/textures/item/{name}.png")
        if im is None:
            im = load_mc_tex(f"assets/minecraft/textures/block/{name}.png")
        if im is not None:
            im = im.resize((size, size), Image.NEAREST)
    elif item_id.startswith("springfestival:"):
        name = item_id.split(":", 1)[1]
        iso_map = {
            "couplet_table": ("block/couplet_table_top.png", "block/couplet_table_side.png", "block/couplet_table_side.png"),
            "chinese_lantern": ("block/chinese_lantern_top.png", "block/chinese_lantern_side.png", "block/chinese_lantern_side.png"),
            "firework_cake": ("block/firework_cake_top.png", "block/firework_cake_side.png", "block/firework_cake_side.png"),
            "grand_mortar": ("block/grand_mortar_top.png", "block/grand_mortar_side.png", "block/grand_mortar_side.png"),
            "fountain_firework": ("block/fountain_top.png", "block/fountain_side.png", "block/fountain_side.png"),
        }
        if name in iso_map:
            t, l, r = iso_map[name]
            im = make_iso_block(
                Image.open(ASSETS / t).convert("RGBA"),
                Image.open(ASSETS / l).convert("RGBA"),
                Image.open(ASSETS / r).convert("RGBA"),
                size
            )
        else:
            p = ASSETS / "item" / f"{name}.png"
            if p.exists():
                im = Image.open(p).convert("RGBA").resize((size, size), Image.NEAREST)

    if im is None:
        im = Image.new("RGBA", (size, size), (220, 60, 60, 255))
    icon_cache[key] = im
    return im

def load_recipe(stem):
    d = json.loads((RECIPE_DIR / f"{stem}.json").read_text(encoding="utf-8"))
    is_shaped = d["type"].endswith("crafting_shaped")
    grid = [[None for _ in range(3)] for _ in range(3)]
    counts = {}

    if is_shaped:
        pat = d["pattern"]
        rows = len(pat)
        cols = max(len(r) for r in pat)
        r_off = (3 - rows) // 2
        c_off = (3 - cols) // 2
        for r_i, row in enumerate(pat):
            for c_i, ch in enumerate(row):
                if ch != " ":
                    k = d["key"][ch]
                    item_id = k["item"] if "item" in k else "#" + k["tag"]
                    grid[r_i + r_off][c_i + c_off] = item_id
                    counts[item_id] = counts.get(item_id, 0) + 1
    else:
        ings = [x["item"] if "item" in x else "#" + x["tag"] for x in d["ingredients"]]
        for idx, item_id in enumerate(ings[:9]):
            grid[idx // 3][idx % 3] = item_id
            counts[item_id] = counts.get(item_id, 0) + 1

    out_id = d["result"]["id"]
    out_cnt = d["result"].get("count", 1)
    return {
        "stem": stem,
        "shaped": is_shaped,
        "grid": grid,
        "counts": counts,
        "out_id": out_id,
        "out_cnt": out_cnt,
    }

def draw_mc_slot(d, x, y, sz):
    d.rectangle([x, y, x + sz - 1, y + sz - 1], fill=(139, 139, 139))
    d.line([x, y, x + sz - 2, y], fill=(55, 55, 55), width=2)
    d.line([x, y, x, y + sz - 2], fill=(55, 55, 55), width=2)
    d.line([x + 1, y + sz - 1, x + sz - 1, y + sz - 1], fill=(255, 255, 255), width=2)
    d.line([x + sz - 1, y + 1, x + sz - 1, y + sz - 1], fill=(255, 255, 255), width=2)

def draw_recipe_card(img, d, x, y, w, h, recipe, custom_title=None):
    # Card shell (festive lacquer border + classic MC light-gray crafting panel inside)
    d.rounded_rectangle([x, y, x + w, y + h], radius=10, fill=(68, 22, 24), outline=(218, 166, 48), width=2)
    # Title bar
    title = custom_title or zh_names.get(recipe["out_id"], recipe["out_id"])
    d.text((x + 14, y + 10), f"{title} ×{recipe['out_cnt']}", font=F_CARD, fill=(255, 228, 126))
    # Shaped / Shapeless pill
    b_txt = "有序" if recipe["shaped"] else "无序"
    b_bg = (162, 42, 34) if recipe["shaped"] else (44, 108, 138)
    d.rounded_rectangle([x + w - 52, y + 11, x + w - 12, y + 30], radius=5, fill=b_bg)
    d.text((x + w - 44, y + 12), b_txt, font=F_BADGE, fill=(255, 248, 226))

    # Classic Minecraft crafting table inner tray
    tx0, ty0 = x + 14, y + 38
    tw, th = w - 28, 152
    d.rounded_rectangle([tx0, ty0, tx0 + tw, ty0 + th], radius=6, fill=(198, 198, 198), outline=(85, 85, 85), width=2)

    slot_sz = 42
    gap = 4
    gx0 = tx0 + 18
    gy0 = ty0 + (th - (slot_sz * 3 + gap * 2)) // 2

    for r in range(3):
        for c in range(3):
            sx = gx0 + c * (slot_sz + gap)
            sy = gy0 + r * (slot_sz + gap)
            draw_mc_slot(d, sx, sy, slot_sz)
            item_id = recipe["grid"][r][c]
            if item_id:
                ico = get_icon(item_id, 32)
                img.paste(ico, (sx + (slot_sz - 32) // 2, sy + (slot_sz - 32) // 2), ico)

    # Crisp arrow
    ax = gx0 + 3 * (slot_sz + gap) + 18
    ay = ty0 + th // 2
    d.rectangle([ax, ay - 5, ax + 24, ay + 5], fill=(92, 92, 92))
    d.polygon([(ax + 22, ay - 14), (ax + 40, ay), (ax + 22, ay + 14)], fill=(92, 92, 92))

    # Output large slot
    out_sz = 58
    ox = ax + 56
    oy = ty0 + (th - out_sz) // 2
    draw_mc_slot(d, ox, oy, out_sz)
    out_ico = get_icon(recipe["out_id"], 44)
    img.paste(out_ico, (ox + (out_sz - 44) // 2, oy + (out_sz - 44) // 2), out_ico)
    if recipe["out_cnt"] > 1:
        ct = str(recipe["out_cnt"])
        d.text((ox + out_sz - 14, oy + out_sz - 19), ct, font=F_CNT, fill=(25, 25, 25))
        d.text((ox + out_sz - 15, oy + out_sz - 20), ct, font=F_CNT, fill=(255, 255, 255))

    # Ingredient legend line below tray
    parts = [f"{zh_names.get(k, k)}×{v}" for k, v in recipe["counts"].items()]
    leg = "材料：" + "  ".join(parts)
    d.text((x + 14, ty0 + th + 8), leg, font=F_LEG, fill=(242, 222, 188))

def draw_sheet(filename, title, subtitle, recipe_items, footer_note=None):
    cols = 3
    rows = 3
    cw, ch = 356, 224
    mx, my = 32, 114
    gx, gy = 18, 18
    extra_h = 84 if footer_note else 38
    w = mx * 2 + cols * cw + (cols - 1) * gx
    h = my + rows * ch + (rows - 1) * gy + extra_h

    img = Image.new("RGB", (w, h), (38, 12, 14))
    d = ImageDraw.Draw(img)
    # Subtle warm top-to-bottom tint
    for yy in range(h):
        t = yy / h
        c = (int(48 - 22 * t), int(14 - 6 * t), int(16 - 5 * t))
        d.line([0, yy, w, yy], fill=c)
    d.rectangle([10, 10, w - 11, h - 11], outline=(228, 178, 56), width=3)
    d.rectangle([17, 17, w - 18, h - 18], outline=(138, 82, 26), width=1)

    logo = Image.open(LOGO_PATH).convert("RGBA").resize((60, 60), Image.NEAREST)
    img.paste(logo, (34, 30), logo)
    d.text((108, 32), title, font=F_TITLE, fill=(255, 226, 112))
    d.text((108, 69), subtitle, font=F_SUB, fill=(235, 200, 158))
    d.line([32, 102, w - 32, 102], fill=(214, 158, 42), width=2)

    for idx, (stem, label) in enumerate(recipe_items):
        r, c = divmod(idx, cols)
        rec = load_recipe(stem)
        draw_recipe_card(img, d, mx + c * (cw + gx), my + r * (ch + gy), cw, ch, rec, custom_title=label)

    if footer_note:
        ny = my + rows * ch + (rows - 1) * gy + 12
        d.rounded_rectangle([mx, ny, w - mx, ny + 52], radius=8, fill=(84, 22, 22), outline=(224, 172, 52), width=2)
        bb = d.textbbox((0, 0), footer_note, font=F_NOTE)
        tw = bb[2] - bb[0]
        d.text(((w - tw) // 2, ny + 16), footer_note, font=F_NOTE, fill=(255, 232, 158))

    out = OUT_DIR / filename
    img.save(out)
    print("Saved:", out)

if __name__ == "__main__":
    draw_sheet(
        "recipes_couplets_and_decor.png",
        "新春岁禧 · 合成配方表（一）春联、福字、材料与宫灯",
        "Minecraft 1.21.1 · NeoForge  |  直接读取模组真实 recipe JSON 与游戏原版材质生成",
        [
            ("red_paper", "洒金红宣纸"),
            ("gold_ink", "鎏金墨汁（黑染料）"),
            ("gold_ink_from_sac", "鎏金墨汁（墨囊）"),
            ("calligraphy_brush", "狼毫年画笔"),
            ("couplet_table", "春联案几"),
            ("chinese_lantern", "大红宫灯"),
            ("couplet_vertical_quick", "春联竖联（快捷）"),
            ("couplet_horizontal_quick", "春联横批（快捷）"),
            ("fu_character_quick", "新春福字（快捷）"),
        ],
        footer_note="★ 推荐：右键放置「春联案几」打开书写台自由输入任意汉字与配色！ 单件：红纸×1 + 金墨×1  |  一键整副（上联+下联+横批）：红纸×3 + 金墨×1  |  创造模式免费"
    )
    draw_sheet(
        "recipes_fireworks.png",
        "新春岁禧 · 合成配方表（二）仙女棒、手持与大型烟花 / 鞭炮",
        "Minecraft 1.21.1 · NeoForge  |  所有大型地面烟花与鞭炮均支持 右键 / 点燃的仙女棒 / 打火石 / 红石信号 触发",
        [
            ("golden_sparkler", "金辉仙女棒"),
            ("crimson_sparkler", "绯红仙女棒"),
            ("rainbow_sparkler", "七彩仙女棒"),
            ("roman_candle", "手持喷花筒（罗马烛光）"),
            ("gatling_firework", "新春加特林烟花"),
            ("firework_cake", "大型 25 发组合礼花箱"),
            ("grand_mortar", "巨型高空礼花炮筒"),
            ("fountain_firework", "满天星喷泉烟花"),
            ("firecracker_string", "新春连环挂鞭炮"),
        ],
        footer_note="★ 玩法提示：仙女棒右键点燃后可直接点地面烟花  |  巨型高空礼花炮筒可重复燃放，潜行+右键换 7 种图案（含「福」字礼花）、手持染料右键换 6 种配色  |  喷泉潜行+右键换配色"
    )
