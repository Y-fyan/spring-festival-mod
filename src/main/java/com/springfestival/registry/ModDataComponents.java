package com.springfestival.registry;

import com.mojang.serialization.Codec;
import com.springfestival.SpringFestivalMod;
import com.springfestival.couplet.CoupletData;
import com.springfestival.firework.FireworkPalette;
import com.springfestival.firework.FireworkPattern;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModDataComponents {
    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, SpringFestivalMod.MOD_ID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<CoupletData>> COUPLET_DATA =
            DATA_COMPONENTS.registerComponentType("couplet_data", builder -> builder
                    .persistent(CoupletData.CODEC)
                    .networkSynchronized(CoupletData.STREAM_CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> SPARKLER_LIT =
            DATA_COMPONENTS.registerComponentType("sparkler_lit", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<FireworkPalette>> FIREWORK_PALETTE =
            DATA_COMPONENTS.registerComponentType("firework_palette", builder -> builder
                    .persistent(FireworkPalette.CODEC)
                    .networkSynchronized(FireworkPalette.STREAM_CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<FireworkPattern>> FIREWORK_PATTERN =
            DATA_COMPONENTS.registerComponentType("firework_pattern", builder -> builder
                    .persistent(FireworkPattern.CODEC)
                    .networkSynchronized(FireworkPattern.STREAM_CODEC));

    private ModDataComponents() {}
}
