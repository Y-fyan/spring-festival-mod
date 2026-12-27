package com.springfestival.registry;

import com.springfestival.SpringFestivalMod;
import com.springfestival.couplet.CoupletData;
import com.springfestival.couplet.CoupletInk;
import com.springfestival.couplet.CoupletStyle;
import com.springfestival.couplet.CoupletType;
import com.springfestival.firework.FireworkPalette;
import com.springfestival.firework.FireworkPattern;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, SpringFestivalMod.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> SPRING_FESTIVAL_TAB =
            CREATIVE_TABS.register("spring_festival", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.springfestival"))
                    .icon(() -> new ItemStack(ModItems.FU_CHARACTER.get()))
                    .displayItems((params, output) -> {
                        // Materials & Bench
                        output.accept(ModItems.COUPLET_TABLE.get());
                        output.accept(ModItems.RED_PAPER.get());
                        output.accept(ModItems.RED_ENVELOPE.get());
                        output.accept(ModItems.GOLD_INK.get());
                        output.accept(ModItems.CALLIGRAPHY_BRUSH.get());
                        output.accept(ModItems.CHINESE_LANTERN.get());

                        // Preset Couplets & Fu examples
                        output.accept(withCouplet(ModItems.COUPLET_VERTICAL.get().getDefaultInstance(),
                                new CoupletData("爆竹声中一岁除", CoupletType.UPPER, CoupletStyle.RED_GOLD, CoupletInk.GOLD, false, true)));
                        output.accept(withCouplet(ModItems.COUPLET_VERTICAL.get().getDefaultInstance(),
                                new CoupletData("春风送暖入屠苏", CoupletType.LOWER, CoupletStyle.RED_GOLD, CoupletInk.GOLD, false, true)));
                        output.accept(withCouplet(ModItems.COUPLET_HORIZONTAL.get().getDefaultInstance(),
                                new CoupletData("万象更新", CoupletType.HORIZONTAL, CoupletStyle.RED_GOLD, CoupletInk.GOLD, false, false)));
                        output.accept(withCouplet(ModItems.FU_CHARACTER.get().getDefaultInstance(),
                                new CoupletData("福", CoupletType.FU, CoupletStyle.RED_GOLD, CoupletInk.GOLD, false, false)));
                        output.accept(withCouplet(ModItems.FU_CHARACTER.get().getDefaultInstance(),
                                new CoupletData("福", CoupletType.FU, CoupletStyle.BROCADE, CoupletInk.GOLD, true, false)));
                        output.accept(withCouplet(ModItems.FU_CHARACTER.get().getDefaultInstance(),
                                new CoupletData("春", CoupletType.FU, CoupletStyle.IMPERIAL_YELLOW, CoupletInk.VERMILION, false, false)));

                        // Sparklers
                        output.accept(ModItems.GOLDEN_SPARKLER.get());
                        output.accept(ModItems.CRIMSON_SPARKLER.get());
                        output.accept(ModItems.RAINBOW_SPARKLER.get());

                        // Handheld Fireworks
                        output.accept(ModItems.ROMAN_CANDLE.get());
                        output.accept(ModItems.GATLING_FIREWORK.get());

                        // Large Ground Fireworks & Firecrackers
                        output.accept(ModItems.FIREWORK_CAKE.get());
                        output.accept(withMortar(FireworkPalette.CRIMSON_GOLD, FireworkPattern.FU_BURST));
                        output.accept(withMortar(FireworkPalette.CRIMSON_GOLD, FireworkPattern.PEONY));
                        output.accept(withMortar(FireworkPalette.RAINBOW_FEST, FireworkPattern.WILLOW));
                        output.accept(withMortar(FireworkPalette.VIOLET_DAWN, FireworkPattern.HEART));
                        output.accept(withMortar(FireworkPalette.ROYAL_SAPPHIRE, FireworkPattern.DOUBLE_RING));
                        output.accept(withMortar(FireworkPalette.IMPERIAL_JADE, FireworkPattern.BROCADE));
                        output.accept(ModItems.FOUNTAIN_FIREWORK.get());
                        output.accept(ModItems.FIRECRACKER_STRING.get());
                        output.accept(ModItems.COUNTDOWN_FIREWORK.get());
                    })
                    .build());

    private static ItemStack withCouplet(ItemStack stack, CoupletData data) {
        stack.set(ModDataComponents.COUPLET_DATA.get(), data);
        return stack;
    }

    private static ItemStack withMortar(FireworkPalette palette, FireworkPattern pattern) {
        ItemStack stack = ModItems.GRAND_MORTAR.get().getDefaultInstance();
        stack.set(ModDataComponents.FIREWORK_PALETTE.get(), palette);
        stack.set(ModDataComponents.FIREWORK_PATTERN.get(), pattern);
        return stack;
    }

    private ModCreativeTabs() {}
}
