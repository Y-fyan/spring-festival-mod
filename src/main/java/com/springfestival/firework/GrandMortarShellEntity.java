package com.springfestival.firework;

import com.springfestival.client.ClientParticleHandler;
import com.springfestival.network.FireworkBurstPayload;
import com.springfestival.network.ModNetworking;
import com.springfestival.registry.ModEntities;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class GrandMortarShellEntity extends Entity {
    private static final EntityDataAccessor<Integer> DATA_PALETTE = SynchedEntityData.defineId(GrandMortarShellEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_PATTERN = SynchedEntityData.defineId(GrandMortarShellEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_SCALE = SynchedEntityData.defineId(GrandMortarShellEntity.class, EntityDataSerializers.FLOAT);

    private int maxLife = 34;
    private int life = 0;
    private float burstYaw = 0.0F;

    public GrandMortarShellEntity(EntityType<? extends GrandMortarShellEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public GrandMortarShellEntity(Level level, double x, double y, double z,
                                  FireworkPalette palette, FireworkPattern pattern,
                                  float scale, int maxLife, float burstYaw) {
        this(ModEntities.GRAND_MORTAR_SHELL.get(), level);
        this.setPos(x, y, z);
        this.entityData.set(DATA_PALETTE, palette.getId());
        this.entityData.set(DATA_PATTERN, pattern.getId());
        this.entityData.set(DATA_SCALE, scale);
        this.maxLife = maxLife;
        this.burstYaw = burstYaw;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_PALETTE, 0);
        builder.define(DATA_PATTERN, 0);
        builder.define(DATA_SCALE, 1.75F);
    }

    public FireworkPalette getPalette() {
        return FireworkPalette.BY_ID.apply(this.entityData.get(DATA_PALETTE));
    }

    public FireworkPattern getPattern() {
        return FireworkPattern.BY_ID.apply(this.entityData.get(DATA_PATTERN));
    }

    public float getScale() {
        return this.entityData.get(DATA_SCALE);
    }

    @Override
    public void tick() {
        super.tick();
        Vec3 pos = this.position();
        Vec3 vel = this.getDeltaMovement();

        if (level().isClientSide) {
            ClientParticleHandler.spawnCometTrail(pos.x, pos.y, pos.z, vel.x, vel.y, vel.z,
                    getPalette(), 1.6F);
        }

        this.setPos(pos.add(vel));
        this.setDeltaMovement(vel.x * 0.985, vel.y * 0.972 - 0.008, vel.z * 0.985);
        this.life++;

        if (!level().isClientSide && this.life >= this.maxLife) {
            explode();
        }
    }

    private void explode() {
        if (level() instanceof ServerLevel serverLevel) {
            float scale = getScale();
            ModNetworking.broadcastFireworkBurst(serverLevel, new FireworkBurstPayload(
                    getX(), getY(), getZ(), getPattern(), getPalette(), scale, burstYaw
            ));

            // Layered deep booming celebration acoustics
            serverLevel.playSound(null, getX(), getY(), getZ(), SoundEvents.FIREWORK_ROCKET_LARGE_BLAST,
                    SoundSource.AMBIENT, 6.0F, 0.72F + level().random.nextFloat() * 0.14F);
            serverLevel.playSound(null, getX(), getY(), getZ(), SoundEvents.FIREWORK_ROCKET_LARGE_BLAST_FAR,
                    SoundSource.AMBIENT, 8.0F, 0.85F + level().random.nextFloat() * 0.14F);
            serverLevel.playSound(null, getX(), getY(), getZ(), SoundEvents.FIREWORK_ROCKET_TWINKLE,
                    SoundSource.AMBIENT, 4.0F, 0.95F + level().random.nextFloat() * 0.2F);
            serverLevel.playSound(null, getX(), getY(), getZ(), SoundEvents.FIREWORK_ROCKET_TWINKLE_FAR,
                    SoundSource.AMBIENT, 5.0F, 1.0F);
        }
        this.discard();
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.life = tag.getInt("Life");
        this.maxLife = Math.max(10, tag.getInt("MaxLife"));
        this.burstYaw = tag.getFloat("BurstYaw");
        this.entityData.set(DATA_PALETTE, tag.getInt("Palette"));
        this.entityData.set(DATA_PATTERN, tag.getInt("Pattern"));
        this.entityData.set(DATA_SCALE, tag.getFloat("Scale") <= 0 ? 1.75F : tag.getFloat("Scale"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Life", life);
        tag.putInt("MaxLife", maxLife);
        tag.putFloat("BurstYaw", burstYaw);
        tag.putInt("Palette", this.entityData.get(DATA_PALETTE));
        tag.putInt("Pattern", this.entityData.get(DATA_PATTERN));
        tag.putFloat("Scale", this.entityData.get(DATA_SCALE));
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 220.0 * 220.0;
    }
}
