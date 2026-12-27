package com.springfestival.registry;

import com.springfestival.SpringFestivalMod;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES =
            DeferredRegister.create(Registries.PARTICLE_TYPE, SpringFestivalMod.MOD_ID);

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> FESTIVAL_SPARK =
            PARTICLE_TYPES.register("festival_spark", () -> new SimpleParticleType(true));

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> FESTIVAL_BLOOM =
            PARTICLE_TYPES.register("festival_bloom", () -> new SimpleParticleType(true));

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> FESTIVAL_CONFETTI =
            PARTICLE_TYPES.register("festival_confetti", () -> new SimpleParticleType(true));

    private ModParticles() {}
}
