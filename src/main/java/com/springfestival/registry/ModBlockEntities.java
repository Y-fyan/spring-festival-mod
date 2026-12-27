package com.springfestival.registry;

import com.springfestival.SpringFestivalMod;
import com.springfestival.couplet.CoupletBlockEntity;
import com.springfestival.firework.CountdownFireworkBlockEntity;
import com.springfestival.firework.FirecrackerStringBlockEntity;
import com.springfestival.firework.FireworkCakeBlockEntity;
import com.springfestival.firework.FountainFireworkBlockEntity;
import com.springfestival.firework.GrandMortarBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, SpringFestivalMod.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CoupletBlockEntity>> COUPLET =
            BLOCK_ENTITIES.register("couplet", () -> BlockEntityType.Builder.of(
                    CoupletBlockEntity::new,
                    ModBlocks.COUPLET_VERTICAL.get(),
                    ModBlocks.COUPLET_HORIZONTAL.get(),
                    ModBlocks.FU_CHARACTER.get()
            ).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FireworkCakeBlockEntity>> FIREWORK_CAKE =
            BLOCK_ENTITIES.register("firework_cake", () -> BlockEntityType.Builder.of(
                    FireworkCakeBlockEntity::new,
                    ModBlocks.FIREWORK_CAKE.get()
            ).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GrandMortarBlockEntity>> GRAND_MORTAR =
            BLOCK_ENTITIES.register("grand_mortar", () -> BlockEntityType.Builder.of(
                    GrandMortarBlockEntity::new,
                    ModBlocks.GRAND_MORTAR.get()
            ).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FountainFireworkBlockEntity>> FOUNTAIN_FIREWORK =
            BLOCK_ENTITIES.register("fountain_firework", () -> BlockEntityType.Builder.of(
                    FountainFireworkBlockEntity::new,
                    ModBlocks.FOUNTAIN_FIREWORK.get()
            ).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FirecrackerStringBlockEntity>> FIRECRACKER_STRING =
            BLOCK_ENTITIES.register("firecracker_string", () -> BlockEntityType.Builder.of(
                    FirecrackerStringBlockEntity::new,
                    ModBlocks.FIRECRACKER_STRING.get()
            ).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CountdownFireworkBlockEntity>> COUNTDOWN_FIREWORK =
            BLOCK_ENTITIES.register("countdown_firework", () -> BlockEntityType.Builder.of(
                    CountdownFireworkBlockEntity::new,
                    ModBlocks.COUNTDOWN_FIREWORK.get()
            ).build(null));

    private ModBlockEntities() {}
}
