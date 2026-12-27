#!/usr/bin/env python3
"""Generate all blockstates, 3D block/item models, particle defs, loot tables, recipes, and lang files."""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent / "src" / "main" / "resources"
ASSETS = ROOT / "assets" / "springfestival"
DATA = ROOT / "data" / "springfestival"

def write_json(path: Path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

# ---------------------------------------------------------------------------
# PARTICLES
# ---------------------------------------------------------------------------
for p in ("festival_spark", "festival_bloom", "festival_confetti"):
    write_json(ASSETS / "particles" / f"{p}.json", {
        "textures": [f"springfestival:{p}"]
    })

# ---------------------------------------------------------------------------
# BLOCKSTATES & 3D MODELS
# ---------------------------------------------------------------------------

# Couplet blocks (rendered via CoupletBlockEntityRenderer; particle texture for break particles)
for cb in ("couplet_vertical", "couplet_horizontal", "fu_character"):
    write_json(ASSETS / "blockstates" / f"{cb}.json", {
        "variants": {"": {"model": f"springfestival:block/{cb}"}}
    })
    write_json(ASSETS / "models" / "block" / f"{cb}.json", {
        "textures": {"particle": "springfestival:item/red_paper"}
    })
    write_json(ASSETS / "models" / "item" / f"{cb}.json", {
        "parent": "minecraft:item/generated",
        "textures": {"layer0": f"springfestival:item/{cb}"}
    })

# Couplet Table (carved Chinese rosewood desk with legs + Xuan paper top)
write_json(ASSETS / "blockstates" / "couplet_table.json", {
    "variants": {"": {"model": "springfestival:block/couplet_table"}}
})
write_json(ASSETS / "models" / "block" / "couplet_table.json", {
    "textures": {
        "top": "springfestival:block/couplet_table_top",
        "side": "springfestival:block/couplet_table_side",
        "bottom": "springfestival:block/couplet_table_bottom",
        "particle": "springfestival:block/couplet_table_top"
    },
    "elements": [
        {
            "from": [0, 12, 0], "to": [16, 16, 16],
            "faces": {
                "up":    {"uv": [0, 0, 16, 16], "texture": "#top"},
                "down":  {"uv": [0, 0, 16, 16], "texture": "#bottom"},
                "north": {"uv": [0, 0, 16, 4],  "texture": "#side"},
                "south": {"uv": [0, 0, 16, 4],  "texture": "#side"},
                "west":  {"uv": [0, 0, 16, 4],  "texture": "#side"},
                "east":  {"uv": [0, 0, 16, 4],  "texture": "#side"}
            }
        },
        # Apron rails
        {
            "from": [1, 10, 1], "to": [15, 12, 15],
            "faces": {
                "north": {"uv": [1, 3, 15, 5], "texture": "#side"},
                "south": {"uv": [1, 3, 15, 5], "texture": "#side"},
                "west":  {"uv": [1, 3, 15, 5], "texture": "#side"},
                "east":  {"uv": [1, 3, 15, 5], "texture": "#side"},
                "down":  {"uv": [1, 1, 15, 15], "texture": "#bottom"}
            }
        },
        # 4 legs
        *[
            {
                "from": [x0, 0, z0], "to": [x0 + 2, 12, z0 + 2],
                "faces": {
                    "north": {"uv": [1, 4, 3, 16], "texture": "#side"},
                    "south": {"uv": [1, 4, 3, 16], "texture": "#side"},
                    "west":  {"uv": [1, 4, 3, 16], "texture": "#side"},
                    "east":  {"uv": [1, 4, 3, 16], "texture": "#side"},
                    "down":  {"uv": [0, 0, 2, 2],  "texture": "#bottom"}
                }
            }
            for (x0, z0) in [(1, 1), (13, 1), (1, 13), (13, 13)]
        ]
    ]
})
write_json(ASSETS / "models" / "item" / "couplet_table.json", {
    "parent": "springfestival:block/couplet_table"
})

# Chinese Lantern (standing & hanging!)
write_json(ASSETS / "blockstates" / "chinese_lantern.json", {
    "variants": {
        "hanging=false": {"model": "springfestival:block/chinese_lantern"},
        "hanging=true":  {"model": "springfestival:block/chinese_lantern_hanging"}
    }
})
def lantern_model(hanging: bool):
    y_off = 1 if hanging else 0
    elements = [
        # Main glowing red lantern body
        {
            "from": [3, 2 + y_off, 3], "to": [13, 12 + y_off, 13],
            "faces": {
                "north": {"uv": [0, 2, 16, 14], "texture": "#side"},
                "south": {"uv": [0, 2, 16, 14], "texture": "#side"},
                "west":  {"uv": [0, 2, 16, 14], "texture": "#side"},
                "east":  {"uv": [0, 2, 16, 14], "texture": "#side"},
                "up":    {"uv": [0, 0, 16, 16], "texture": "#top"},
                "down":  {"uv": [0, 0, 16, 16], "texture": "#top"}
            }
        },
        # Top gold cap
        {
            "from": [5, 12 + y_off, 5], "to": [11, 14 + y_off, 11],
            "faces": {
                "north": {"uv": [0, 0, 16, 2], "texture": "#side"},
                "south": {"uv": [0, 0, 16, 2], "texture": "#side"},
                "west":  {"uv": [0, 0, 16, 2], "texture": "#side"},
                "east":  {"uv": [0, 0, 16, 2], "texture": "#side"},
                "up":    {"uv": [4, 4, 12, 12], "texture": "#top"}
            }
        },
        # Bottom gold ring
        {
            "from": [5, 0 + y_off, 5], "to": [11, 2 + y_off, 11],
            "faces": {
                "north": {"uv": [0, 14, 16, 16], "texture": "#side"},
                "south": {"uv": [0, 14, 16, 16], "texture": "#side"},
                "west":  {"uv": [0, 14, 16, 16], "texture": "#side"},
                "east":  {"uv": [0, 14, 16, 16], "texture": "#side"},
                "down":  {"uv": [4, 4, 12, 12], "texture": "#top"}
            }
        }
    ]
    if hanging:
        # Gold chain/cord at top
        elements.append({
            "from": [7.5, 14, 7.5], "to": [8.5, 16, 8.5],
            "faces": {
                "north": {"uv": [7, 0, 9, 2], "texture": "#side"},
                "south": {"uv": [7, 0, 9, 2], "texture": "#side"},
                "west":  {"uv": [7, 0, 9, 2], "texture": "#side"},
                "east":  {"uv": [7, 0, 9, 2], "texture": "#side"},
                "up":    {"uv": [7, 7, 9, 9], "texture": "#top"}
            }
        })
        # Red & gold tassel below
        elements.append({
            "from": [7, 0, 7], "to": [9, 1, 9],
            "faces": {
                "north": {"uv": [0, 0, 2, 2], "texture": "#side"},
                "south": {"uv": [0, 0, 2, 2], "texture": "#side"},
                "west":  {"uv": [0, 0, 2, 2], "texture": "#side"},
                "east":  {"uv": [0, 0, 2, 2], "texture": "#side"},
                "down":  {"uv": [0, 0, 2, 2], "texture": "#side"}
            }
        })
    return {
        "textures": {
            "side": "springfestival:block/chinese_lantern_side",
            "top": "springfestival:block/chinese_lantern_top",
            "particle": "springfestival:block/chinese_lantern_side"
        },
        "elements": elements
    }

write_json(ASSETS / "models" / "block" / "chinese_lantern.json", lantern_model(False))
write_json(ASSETS / "models" / "block" / "chinese_lantern_hanging.json", lantern_model(True))
write_json(ASSETS / "models" / "item" / "chinese_lantern.json", {
    "parent": "springfestival:block/chinese_lantern_hanging"
})

# Firework Cake (25-shot festive box, fresh vs spent)
write_json(ASSETS / "blockstates" / "firework_cake.json", {
    "variants": {
        "lit=false,spent=false": {"model": "springfestival:block/firework_cake"},
        "lit=true,spent=false":  {"model": "springfestival:block/firework_cake"},
        "lit=false,spent=true":  {"model": "springfestival:block/firework_cake_spent"},
        "lit=true,spent=true":   {"model": "springfestival:block/firework_cake_spent"}
    }
})
def cake_model(top_tex, side_tex):
    return {
        "textures": {"top": top_tex, "side": side_tex, "particle": side_tex},
        "elements": [{
            "from": [2, 0, 2], "to": [14, 10, 14],
            "faces": {
                "up":    {"uv": [0, 0, 16, 16], "texture": "#top"},
                "down":  {"uv": [0, 0, 16, 16], "texture": "#side"},
                "north": {"uv": [0, 0, 16, 16], "texture": "#side"},
                "south": {"uv": [0, 0, 16, 16], "texture": "#side"},
                "west":  {"uv": [0, 0, 16, 16], "texture": "#side"},
                "east":  {"uv": [0, 0, 16, 16], "texture": "#side"}
            }
        }]
    }
write_json(ASSETS / "models" / "block" / "firework_cake.json",
           cake_model("springfestival:block/firework_cake_top", "springfestival:block/firework_cake_side"))
write_json(ASSETS / "models" / "block" / "firework_cake_spent.json",
           cake_model("springfestival:block/firework_cake_spent_top", "springfestival:block/firework_cake_spent_side"))
write_json(ASSETS / "models" / "item" / "firework_cake.json", {"parent": "springfestival:block/firework_cake"})

# Grand Mortar Cannon
write_json(ASSETS / "blockstates" / "grand_mortar.json", {
    "variants": {
        "lit=false": {"model": "springfestival:block/grand_mortar"},
        "lit=true":  {"model": "springfestival:block/grand_mortar"}
    }
})
write_json(ASSETS / "models" / "block" / "grand_mortar.json", {
    "textures": {
        "side": "springfestival:block/grand_mortar_side",
        "top": "springfestival:block/grand_mortar_top",
        "base": "springfestival:block/couplet_table_bottom",
        "particle": "springfestival:block/grand_mortar_side"
    },
    "elements": [
        # Heavy wooden pedestal base
        {
            "from": [2, 0, 2], "to": [14, 3, 14],
            "faces": {
                "up":    {"uv": [0, 0, 16, 16], "texture": "#base"},
                "down":  {"uv": [0, 0, 16, 16], "texture": "#base"},
                "north": {"uv": [0, 0, 16, 4],  "texture": "#base"},
                "south": {"uv": [0, 0, 16, 4],  "texture": "#base"},
                "west":  {"uv": [0, 0, 16, 4],  "texture": "#base"},
                "east":  {"uv": [0, 0, 16, 4],  "texture": "#base"}
            }
        },
        # Tall crimson & gold mortar barrel
        {
            "from": [4, 3, 4], "to": [12, 16, 12],
            "faces": {
                "up":    {"uv": [0, 0, 16, 16], "texture": "#top"},
                "north": {"uv": [0, 0, 16, 16], "texture": "#side"},
                "south": {"uv": [0, 0, 16, 16], "texture": "#side"},
                "west":  {"uv": [0, 0, 16, 16], "texture": "#side"},
                "east":  {"uv": [0, 0, 16, 16], "texture": "#side"}
            }
        }
    ]
})
write_json(ASSETS / "models" / "item" / "grand_mortar.json", {"parent": "springfestival:block/grand_mortar"})

# Fountain Firework (stepped crimson-gold cone)
write_json(ASSETS / "blockstates" / "fountain_firework.json", {
    "variants": {
        "lit=false": {"model": "springfestival:block/fountain_firework"},
        "lit=true":  {"model": "springfestival:block/fountain_firework"}
    }
})
write_json(ASSETS / "models" / "block" / "fountain_firework.json", {
    "textures": {
        "side": "springfestival:block/fountain_side",
        "top": "springfestival:block/fountain_top",
        "particle": "springfestival:block/fountain_side"
    },
    "elements": [
        {
            "from": [4, 0, 4], "to": [12, 4, 12],
            "faces": {f: {"uv": [0, 10, 16, 16], "texture": "#side"} for f in ("north", "south", "west", "east")}
                     | {"up": {"uv": [0, 0, 16, 16], "texture": "#top"}, "down": {"uv": [0, 0, 16, 16], "texture": "#top"}}
        },
        {
            "from": [5, 4, 5], "to": [11, 10, 11],
            "faces": {f: {"uv": [2, 4, 14, 10], "texture": "#side"} for f in ("north", "south", "west", "east")}
                     | {"up": {"uv": [2, 2, 14, 14], "texture": "#top"}}
        },
        {
            "from": [6, 10, 6], "to": [10, 13, 10],
            "faces": {f: {"uv": [4, 0, 12, 4], "texture": "#side"} for f in ("north", "south", "west", "east")}
                     | {"up": {"uv": [3, 3, 13, 13], "texture": "#top"}}
        }
    ]
})
write_json(ASSETS / "models" / "item" / "fountain_firework.json", {"parent": "springfestival:block/fountain_firework"})

# Firecracker String (crossed hanging billboard planes!)
write_json(ASSETS / "blockstates" / "firecracker_string.json", {
    "variants": {
        "lit=false": {"model": "springfestival:block/firecracker_string"},
        "lit=true":  {"model": "springfestival:block/firecracker_string"}
    }
})
write_json(ASSETS / "models" / "block" / "firecracker_string.json", {
    "parent": "minecraft:block/cross",
    "render_type": "minecraft:cutout",
    "textures": {
        "cross": "springfestival:block/firecracker_string"
    }
})
write_json(ASSETS / "models" / "item" / "firecracker_string.json", {
    "parent": "minecraft:item/generated",
    "textures": {"layer0": "springfestival:item/firecracker_string"}
})

# Countdown Firework Launcher (rotatable + lit dial!)
write_json(ASSETS / "blockstates" / "countdown_firework.json", {
    "variants": {
        "facing=north,lit=false": {"model": "springfestival:block/countdown_firework"},
        "facing=south,lit=false": {"model": "springfestival:block/countdown_firework", "y": 180},
        "facing=west,lit=false":  {"model": "springfestival:block/countdown_firework", "y": 270},
        "facing=east,lit=false":  {"model": "springfestival:block/countdown_firework", "y": 90},
        "facing=north,lit=true":  {"model": "springfestival:block/countdown_firework_lit"},
        "facing=south,lit=true":  {"model": "springfestival:block/countdown_firework_lit", "y": 180},
        "facing=west,lit=true":   {"model": "springfestival:block/countdown_firework_lit", "y": 270},
        "facing=east,lit=true":   {"model": "springfestival:block/countdown_firework_lit", "y": 90}
    }
})
def countdown_model(side_tex):
    return {
        "textures": {
            "side": side_tex,
            "top": "springfestival:block/countdown_top",
            "base": "springfestival:block/couplet_table_bottom",
            "particle": side_tex
        },
        "elements": [
            # Wide stepped pedestal base
            {
                "from": [1, 0, 1], "to": [15, 4, 15],
                "faces": {
                    "up":    {"uv": [0, 0, 16, 16], "texture": "#base"},
                    "down":  {"uv": [0, 0, 16, 16], "texture": "#base"},
                    "north": {"uv": [0, 12, 16, 16], "texture": "#side"},
                    "south": {"uv": [0, 12, 16, 16], "texture": "#side"},
                    "west":  {"uv": [0, 12, 16, 16], "texture": "#side"},
                    "east":  {"uv": [0, 12, 16, 16], "texture": "#side"}
                }
            },
            # Main clock-dial launcher body
            {
                "from": [2, 4, 2], "to": [14, 13, 14],
                "faces": {
                    "up":    {"uv": [0, 0, 16, 16], "texture": "#top"},
                    "north": {"uv": [0, 0, 16, 16], "texture": "#side"},
                    "south": {"uv": [0, 0, 16, 16], "texture": "#side"},
                    "west":  {"uv": [0, 0, 16, 16], "texture": "#side"},
                    "east":  {"uv": [0, 0, 16, 16], "texture": "#side"}
                }
            },
            # Upper mortar muzzle ring
            {
                "from": [5, 13, 5], "to": [11, 16, 11],
                "faces": {
                    "up":    {"uv": [2, 2, 14, 14], "texture": "#top"},
                    "north": {"uv": [3, 0, 13, 4], "texture": "#side"},
                    "south": {"uv": [3, 0, 13, 4], "texture": "#side"},
                    "west":  {"uv": [3, 0, 13, 4], "texture": "#side"},
                    "east":  {"uv": [3, 0, 13, 4], "texture": "#side"}
                }
            }
        ]
    }
write_json(ASSETS / "models" / "block" / "countdown_firework.json",
           countdown_model("springfestival:block/countdown_side"))
write_json(ASSETS / "models" / "block" / "countdown_firework_lit.json",
           countdown_model("springfestival:block/countdown_side_lit"))
write_json(ASSETS / "models" / "item" / "countdown_firework.json",
           {"parent": "springfestival:block/countdown_firework"})

# ---------------------------------------------------------------------------
# ITEM MODELS (simple + lit sparkler overrides!)
# ---------------------------------------------------------------------------
for simple in ("red_paper", "red_envelope", "gold_ink", "calligraphy_brush", "roman_candle", "gatling_firework"):
    parent = "minecraft:item/handheld" if simple in ("calligraphy_brush", "roman_candle", "gatling_firework") else "minecraft:item/generated"
    write_json(ASSETS / "models" / "item" / f"{simple}.json", {
        "parent": parent,
        "textures": {"layer0": f"springfestival:item/{simple}"}
    })

for sp in ("golden_sparkler", "crimson_sparkler", "rainbow_sparkler"):
    write_json(ASSETS / "models" / "item" / f"{sp}.json", {
        "parent": "minecraft:item/handheld",
        "textures": {"layer0": f"springfestival:item/{sp}"},
        "overrides": [
            {
                "predicate": {"springfestival:lit": 1.0},
                "model": f"springfestival:item/{sp}_lit"
            }
        ]
    })
    write_json(ASSETS / "models" / "item" / f"{sp}_lit.json", {
        "parent": "minecraft:item/handheld",
        "textures": {"layer0": f"springfestival:item/{sp}_lit"}
    })

# ---------------------------------------------------------------------------
# LOOT TABLES (1.21.1 singular loot_table/blocks/)
# ---------------------------------------------------------------------------
for simple_block in ("couplet_table", "chinese_lantern", "fountain_firework", "firecracker_string", "countdown_firework"):
    write_json(DATA / "loot_table" / "blocks" / f"{simple_block}.json", {
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1,
            "bonus_rolls": 0,
            "entries": [{"type": "minecraft:item", "name": f"springfestival:{simple_block}"}],
            "conditions": [{"condition": "minecraft:survives_explosion"}]
        }]
    })

# ---------------------------------------------------------------------------
# RECIPES (1.21.1 singular recipe/ and result.id)
# ---------------------------------------------------------------------------
def shaped(name, pattern, key, out_id, count=1):
    write_json(DATA / "recipe" / f"{name}.json", {
        "type": "minecraft:crafting_shaped",
        "pattern": pattern,
        "key": key,
        "result": {"id": out_id, "count": count}
    })

def shapeless(name, ingredients, out_id, count=1):
    write_json(DATA / "recipe" / f"{name}.json", {
        "type": "minecraft:crafting_shapeless",
        "ingredients": ingredients,
        "result": {"id": out_id, "count": count}
    })

# Materials & Calligraphy Bench
shapeless("red_paper", [
    {"item": "minecraft:paper"}, {"item": "minecraft:paper"},
    {"item": "minecraft:paper"}, {"item": "minecraft:paper"},
    {"item": "minecraft:red_dye"}
], "springfestival:red_paper", 4)

shapeless("red_envelope", [
    {"item": "springfestival:red_paper"},
    {"item": "minecraft:gold_nugget"}
], "springfestival:red_envelope")

shapeless("gold_ink", [
    {"item": "minecraft:black_dye"},
    {"item": "minecraft:gold_nugget"},
    {"item": "minecraft:gold_nugget"}
], "springfestival:gold_ink", 2)

shapeless("gold_ink_from_sac", [
    {"item": "minecraft:ink_sac"},
    {"item": "minecraft:gold_nugget"},
    {"item": "minecraft:gold_nugget"}
], "springfestival:gold_ink", 2)

shaped("calligraphy_brush", [
    "  F",
    " S ",
    "G  "
], {
    "F": {"item": "minecraft:feather"},
    "S": {"item": "minecraft:stick"},
    "G": {"item": "minecraft:gold_nugget"}
}, "springfestival:calligraphy_brush", 1)

shaped("couplet_table", [
    "RBI",
    "PPP",
    "P P"
], {
    "R": {"item": "springfestival:red_paper"},
    "B": {"item": "springfestival:calligraphy_brush"},
    "I": {"item": "springfestival:gold_ink"},
    "P": {"tag": "minecraft:planks"}
}, "springfestival:couplet_table", 1)

# Quick Couplets & Fu without needing table
shaped("couplet_vertical_quick", [
    "R",
    "I",
    "R"
], {
    "R": {"item": "springfestival:red_paper"},
    "I": {"item": "springfestival:gold_ink"}
}, "springfestival:couplet_vertical", 2)

shaped("couplet_horizontal_quick", [
    "RIR"
], {
    "R": {"item": "springfestival:red_paper"},
    "I": {"item": "springfestival:gold_ink"}
}, "springfestival:couplet_horizontal", 2)

shaped("fu_character_quick", [
    " R ",
    "RGR",
    " R "
], {
    "R": {"item": "springfestival:red_paper"},
    "G": {"item": "minecraft:gold_nugget"}
}, "springfestival:fu_character", 2)

# Chinese Lantern
shaped("chinese_lantern", [
    "GRG",
    "RTR",
    " R "
], {
    "R": {"item": "springfestival:red_paper"},
    "T": {"item": "minecraft:torch"},
    "G": {"item": "minecraft:gold_nugget"}
}, "springfestival:chinese_lantern", 2)

# Sparklers (仙女棒)
shaped("golden_sparkler", [
    "  G",
    " P ",
    "S  "
], {
    "G": {"item": "minecraft:gold_nugget"},
    "P": {"item": "minecraft:gunpowder"},
    "S": {"item": "minecraft:stick"}
}, "springfestival:golden_sparkler", 1)

shapeless("crimson_sparkler", [
    {"item": "springfestival:golden_sparkler"},
    {"item": "minecraft:red_dye"}
], "springfestival:crimson_sparkler", 1)

shapeless("rainbow_sparkler", [
    {"item": "springfestival:golden_sparkler"},
    {"item": "minecraft:glowstone_dust"}
], "springfestival:rainbow_sparkler", 1)

# Handheld Fireworks
shaped("roman_candle", [
    " RG",
    "RPR",
    "SR "
], {
    "R": {"item": "springfestival:red_paper"},
    "G": {"item": "minecraft:gold_nugget"},
    "P": {"item": "minecraft:gunpowder"},
    "S": {"item": "minecraft:stick"}
}, "springfestival:roman_candle", 1)

shaped("gatling_firework", [
    "CCC",
    "RPR",
    "GIG"
], {
    "C": {"item": "springfestival:roman_candle"},
    "R": {"item": "springfestival:red_paper"},
    "P": {"item": "minecraft:gunpowder"},
    "G": {"item": "minecraft:string"},
    "I": {"item": "minecraft:gold_ingot"}
}, "springfestival:gatling_firework", 1)

# Large Ground Fireworks & Firecrackers
shaped("firework_cake", [
    "RPR",
    "PGP",
    "RPR"
], {
    "R": {"item": "springfestival:red_paper"},
    "P": {"item": "minecraft:gunpowder"},
    "G": {"item": "minecraft:gold_ingot"}
}, "springfestival:firework_cake", 1)

shaped("grand_mortar", [
    "IPI",
    "RGR",
    "WPW"
], {
    "I": {"item": "minecraft:iron_ingot"},
    "P": {"item": "minecraft:gunpowder"},
    "R": {"item": "springfestival:red_paper"},
    "G": {"item": "minecraft:gold_ingot"},
    "W": {"tag": "minecraft:planks"}
}, "springfestival:grand_mortar", 1)

shaped("fountain_firework", [
    " L ",
    "RPR",
    "G G"
], {
    "L": {"item": "minecraft:glowstone_dust"},
    "R": {"item": "springfestival:red_paper"},
    "P": {"item": "minecraft:gunpowder"},
    "G": {"item": "minecraft:gold_nugget"}
}, "springfestival:fountain_firework", 2)

shaped("firecracker_string", [
    " S ",
    "RPR",
    "RPR"
], {
    "S": {"item": "minecraft:string"},
    "R": {"item": "springfestival:red_paper"},
    "P": {"item": "minecraft:gunpowder"}
}, "springfestival:firecracker_string", 4)

shaped("countdown_firework", [
    "GCG",
    "RPR",
    "IPI"
], {
    "G": {"item": "minecraft:gold_ingot"},
    "C": {"item": "minecraft:clock"},
    "R": {"item": "springfestival:red_paper"},
    "P": {"item": "minecraft:gunpowder"},
    "I": {"item": "minecraft:iron_ingot"}
}, "springfestival:countdown_firework", 1)

# ---------------------------------------------------------------------------
# LOCALIZATIONS (zh_cn & en_us)
# ---------------------------------------------------------------------------
zh_cn = {
    "itemGroup.springfestival": "新春岁禧",
    "container.springfestival.couplet_table": "春联与福字书写台",

    "item.springfestival.red_paper": "洒金红宣纸",
    "item.springfestival.red_envelope": "红包",
    "item.springfestival.red_envelope.pack": "主手拿红包，副手放礼物，潜行右键装入整组",
    "item.springfestival.red_envelope.open": "已封好 · 主手拿红包，松开潜行后右键拆开",
    "item.springfestival.red_envelope.sealed": "红包已封好，可以送人了！",
    "item.springfestival.red_envelope.invalid": "无法装入或取出该物品。红包不能嵌套。",
    "item.springfestival.gold_ink": "鎏金墨汁",
    "item.springfestival.calligraphy_brush": "狼毫年画笔",

    "block.springfestival.couplet_table": "春联案几",
    "block.springfestival.chinese_lantern": "大红宫灯",
    "block.springfestival.couplet_vertical": "春联竖联",
    "block.springfestival.couplet_horizontal": "春联横批",
    "block.springfestival.fu_character": "新春福字",

    "item.springfestival.golden_sparkler": "金辉仙女棒",
    "item.springfestival.crimson_sparkler": "绯红仙女棒",
    "item.springfestival.rainbow_sparkler": "七彩仙女棒",
    "item.springfestival.roman_candle": "手持喷花筒（罗马烛光）",
    "item.springfestival.gatling_firework": "新春加特林烟花",

    "block.springfestival.firework_cake": "大型 25 发组合礼花箱",
    "block.springfestival.grand_mortar": "巨型高空礼花炮筒",
    "block.springfestival.fountain_firework": "满天星喷泉烟花",
    "block.springfestival.firecracker_string": "新春连环挂鞭炮",
    "block.springfestival.countdown_firework": "新年倒计时礼花炮台",

    "entity.springfestival.handheld_shell": "手持礼花弹",
    "entity.springfestival.grand_mortar_shell": "巨型礼花弹",
    "entity.springfestival.countdown_shell": "倒计时礼花弹"
}
en_us = {
    "itemGroup.springfestival": "Spring Festival Celebration",
    "container.springfestival.couplet_table": "Couplet & Fu Writing Desk",

    "item.springfestival.red_paper": "Gold-Flecked Red Paper",
    "item.springfestival.red_envelope": "Red Envelope",
    "item.springfestival.red_envelope.pack": "Sneak and use in main hand to seal the entire offhand stack",
    "item.springfestival.red_envelope.open": "Sealed · Use in main hand without sneaking to open",
    "item.springfestival.red_envelope.sealed": "Envelope sealed and ready to give!",
    "item.springfestival.red_envelope.invalid": "Cannot transfer this item. Envelopes cannot be nested.",
    "item.springfestival.gold_ink": "Gold Calligraphy Ink",
    "item.springfestival.calligraphy_brush": "Calligraphy Brush",

    "block.springfestival.couplet_table": "Couplet Writing Table",
    "block.springfestival.chinese_lantern": "Festival Red Lantern",
    "block.springfestival.couplet_vertical": "Vertical Couplet Scroll",
    "block.springfestival.couplet_horizontal": "Horizontal Banner Scroll",
    "block.springfestival.fu_character": "Fu Character Plaque",

    "item.springfestival.golden_sparkler": "Golden Sparkler",
    "item.springfestival.crimson_sparkler": "Crimson Sparkler",
    "item.springfestival.rainbow_sparkler": "Rainbow Sparkler",
    "item.springfestival.roman_candle": "Roman Candle",
    "item.springfestival.gatling_firework": "Festive Gatling Firework",

    "block.springfestival.firework_cake": "Grand 25-Shot Firework Cake",
    "block.springfestival.grand_mortar": "Grand Aerial Mortar",
    "block.springfestival.fountain_firework": "Starlight Fountain Firework",
    "block.springfestival.firecracker_string": "Firecracker String",
    "block.springfestival.countdown_firework": "New Year Countdown Firework",

    "entity.springfestival.handheld_shell": "Handheld Firework Shell",
    "entity.springfestival.grand_mortar_shell": "Grand Mortar Shell",
    "entity.springfestival.countdown_shell": "Countdown Firework Shell"
}

write_json(ASSETS / "lang" / "zh_cn.json", zh_cn)
write_json(ASSETS / "lang" / "en_us.json", en_us)

print("Generated all blockstates, models, loot tables, recipes, particles, and lang files!")
