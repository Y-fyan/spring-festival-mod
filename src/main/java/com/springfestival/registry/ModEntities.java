package com.springfestival.registry;

import com.springfestival.SpringFestivalMod;
import com.springfestival.firework.CountdownShellEntity;
import com.springfestival.firework.GrandMortarShellEntity;
import com.springfestival.firework.HandheldShellEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, SpringFestivalMod.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<HandheldShellEntity>> HANDHELD_SHELL =
            ENTITY_TYPES.register("handheld_shell", () -> EntityType.Builder.<HandheldShellEntity>of(
                    HandheldShellEntity::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(8)
                    .updateInterval(1)
                    .build("handheld_shell"));

    public static final DeferredHolder<EntityType<?>, EntityType<GrandMortarShellEntity>> GRAND_MORTAR_SHELL =
            ENTITY_TYPES.register("grand_mortar_shell", () -> EntityType.Builder.<GrandMortarShellEntity>of(
                    GrandMortarShellEntity::new, MobCategory.MISC)
                    .sized(0.4F, 0.4F)
                    .clientTrackingRange(12)
                    .updateInterval(1)
                    .build("grand_mortar_shell"));

    public static final DeferredHolder<EntityType<?>, EntityType<CountdownShellEntity>> COUNTDOWN_SHELL =
            ENTITY_TYPES.register("countdown_shell", () -> EntityType.Builder.<CountdownShellEntity>of(
                    CountdownShellEntity::new, MobCategory.MISC)
                    .sized(0.45F, 0.45F)
                    .clientTrackingRange(14)
                    .updateInterval(1)
                    .build("countdown_shell"));

    private ModEntities() {}
}
