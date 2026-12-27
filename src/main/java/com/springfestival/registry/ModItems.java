package com.springfestival.registry;

import com.springfestival.SpringFestivalMod;
import com.springfestival.couplet.CoupletData;
import com.springfestival.couplet.CoupletItem;
import com.springfestival.couplet.CoupletType;
import com.springfestival.firework.FireworkPalette;
import com.springfestival.firework.FireworkPattern;
import com.springfestival.firework.GatlingFireworkItem;
import com.springfestival.firework.RomanCandleItem;
import com.springfestival.firework.SparklerItem;
import com.springfestival.gift.RedEnvelopeItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(SpringFestivalMod.MOD_ID);

    // Crafting materials & tools
    public static final DeferredItem<Item> RED_PAPER = ITEMS.register("red_paper",
            () -> new Item(new Item.Properties()));

    public static final DeferredItem<RedEnvelopeItem> RED_ENVELOPE = ITEMS.register("red_envelope",
            () -> new RedEnvelopeItem(new Item.Properties().stacksTo(1)));

    public static final DeferredItem<Item> GOLD_INK = ITEMS.register("gold_ink",
            () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> CALLIGRAPHY_BRUSH = ITEMS.register("calligraphy_brush",
            () -> new Item(new Item.Properties().stacksTo(1)));

    // Couplet crafting table & decoration
    public static final DeferredItem<BlockItem> COUPLET_TABLE = ITEMS.register("couplet_table",
            () -> new BlockItem(ModBlocks.COUPLET_TABLE.get(), new Item.Properties()));

    public static final DeferredItem<BlockItem> CHINESE_LANTERN = ITEMS.register("chinese_lantern",
            () -> new BlockItem(ModBlocks.CHINESE_LANTERN.get(), new Item.Properties()));

    // Couplet & Fu items (storing custom text/style/ink in DataComponents)
    public static final DeferredItem<CoupletItem> COUPLET_VERTICAL = ITEMS.register("couplet_vertical",
            () -> new CoupletItem(ModBlocks.COUPLET_VERTICAL.get(), CoupletType.UPPER,
                    new Item.Properties().stacksTo(16).component(ModDataComponents.COUPLET_DATA.get(), CoupletData.DEFAULT_UPPER)));

    public static final DeferredItem<CoupletItem> COUPLET_HORIZONTAL = ITEMS.register("couplet_horizontal",
            () -> new CoupletItem(ModBlocks.COUPLET_HORIZONTAL.get(), CoupletType.HORIZONTAL,
                    new Item.Properties().stacksTo(16).component(ModDataComponents.COUPLET_DATA.get(), CoupletData.DEFAULT_HORIZONTAL)));

    public static final DeferredItem<CoupletItem> FU_CHARACTER = ITEMS.register("fu_character",
            () -> new CoupletItem(ModBlocks.FU_CHARACTER.get(), CoupletType.FU,
                    new Item.Properties().stacksTo(16).component(ModDataComponents.COUPLET_DATA.get(), CoupletData.DEFAULT_FU)));

    // Sparklers (仙女棒)
    public static final DeferredItem<SparklerItem> GOLDEN_SPARKLER = ITEMS.register("golden_sparkler",
            () -> new SparklerItem(SparklerItem.Variant.GOLDEN, new Item.Properties().stacksTo(1).durability(SparklerItem.MAX_BURN_TICKS)));

    public static final DeferredItem<SparklerItem> CRIMSON_SPARKLER = ITEMS.register("crimson_sparkler",
            () -> new SparklerItem(SparklerItem.Variant.CRIMSON, new Item.Properties().stacksTo(1).durability(SparklerItem.MAX_BURN_TICKS)));

    public static final DeferredItem<SparklerItem> RAINBOW_SPARKLER = ITEMS.register("rainbow_sparkler",
            () -> new SparklerItem(SparklerItem.Variant.RAINBOW, new Item.Properties().stacksTo(1).durability(SparklerItem.MAX_BURN_TICKS)));

    // Handheld Fireworks (手持烟花)
    public static final DeferredItem<RomanCandleItem> ROMAN_CANDLE = ITEMS.register("roman_candle",
            () -> new RomanCandleItem(new Item.Properties().stacksTo(1).durability(RomanCandleItem.MAX_SHOTS)));

    public static final DeferredItem<GatlingFireworkItem> GATLING_FIREWORK = ITEMS.register("gatling_firework",
            () -> new GatlingFireworkItem(new Item.Properties().stacksTo(1).durability(GatlingFireworkItem.MAX_SHOTS)));

    // Large Ground Fireworks & Firecrackers (大型地面烟花 & 鞭炮)
    public static final DeferredItem<BlockItem> FIREWORK_CAKE = ITEMS.register("firework_cake",
            () -> new BlockItem(ModBlocks.FIREWORK_CAKE.get(), new Item.Properties().stacksTo(16)));

    public static final DeferredItem<BlockItem> GRAND_MORTAR = ITEMS.register("grand_mortar",
            () -> new BlockItem(ModBlocks.GRAND_MORTAR.get(), new Item.Properties().stacksTo(16)
                    .component(ModDataComponents.FIREWORK_PALETTE.get(), FireworkPalette.CRIMSON_GOLD)
                    .component(ModDataComponents.FIREWORK_PATTERN.get(), FireworkPattern.PEONY)));

    public static final DeferredItem<BlockItem> FOUNTAIN_FIREWORK = ITEMS.register("fountain_firework",
            () -> new BlockItem(ModBlocks.FOUNTAIN_FIREWORK.get(), new Item.Properties().stacksTo(16)));

    public static final DeferredItem<BlockItem> FIRECRACKER_STRING = ITEMS.register("firecracker_string",
            () -> new BlockItem(ModBlocks.FIRECRACKER_STRING.get(), new Item.Properties().stacksTo(32)));

    public static final DeferredItem<BlockItem> COUNTDOWN_FIREWORK = ITEMS.register("countdown_firework",
            () -> new BlockItem(ModBlocks.COUNTDOWN_FIREWORK.get(), new Item.Properties().stacksTo(16)));

    private ModItems() {}
}
