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
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class HandheldShellEntity extends Entity {
    private static final EntityDataAccessor<Integer> DATA_PALETTE = SynchedEntityData.defineId(HandheldShellEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_PATTERN = SynchedEntityData.defineId(HandheldShellEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_BIG = SynchedEntityData.defineId(HandheldShellEntity.class, EntityDataSerializers.BOOLEAN);

    private int maxLife = 22;
    private int life = 0;

    public HandheldShellEntity(EntityType<? extends HandheldShellEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public HandheldShellEntity(Level level, double x, double y, double z,
                               FireworkPalette palette, FireworkPattern pattern, boolean big, int maxLife) {
        this(ModEntities.HANDHELD_SHELL.get(), level);
        this.setPos(x, y, z);
        this.entityData.set(DATA_PALETTE, palette.getId());
        this.entityData.set(DATA_PATTERN, pattern.getId());
        this.entityData.set(DATA_BIG, big);
        this.maxLife = maxLife;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_PALETTE, 0);
        builder.define(DATA_PATTERN, 0);
        builder.define(DATA_BIG, false);
    }

    public FireworkPalette getPalette() {
        return FireworkPalette.BY_ID.apply(this.entityData.get(DATA_PALETTE));
    }

    public FireworkPattern getPattern() {
        return FireworkPattern.BY_ID.apply(this.entityData.get(DATA_PATTERN));
    }

    public boolean isBig() {
        return this.entityData.get(DATA_BIG);
    }

    @Override
    public void tick() {
        super.tick();
        Vec3 pos = this.position();
        Vec3 vel = this.getDeltaMovement();
        Vec3 next = pos.add(vel);

        if (level().isClientSide) {
            ClientParticleHandler.spawnCometTrail(pos.x, pos.y, pos.z, vel.x, vel.y, vel.z,
                    getPalette(), isBig() ? 1.15F : 0.72F);
        }

        BlockHitResult hit = level().clip(new ClipContext(pos, next, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        if (hit.getType() != HitResult.Type.MISS) {
            this.setPos(hit.getLocation());
            if (!level().isClientSide) {
                explode();
            }
            return;
        }

        this.setPos(next);
        this.setDeltaMovement(vel.multiply(0.96, 0.96, 0.96).add(0, -0.012, 0));
        this.life++;

        if (!level().isClientSide && this.life >= this.maxLife) {
            explode();
        }
    }

    private void explode() {
        if (level() instanceof ServerLevel serverLevel) {
            boolean big = isBig();
            FireworkPattern pattern = getPattern();
            FireworkPalette palette = getPalette();
            float scale = big ? 1.15F : 0.62F;

            ModNetworking.broadcastFireworkBurst(serverLevel, new FireworkBurstPayload(
                    getX(), getY(), getZ(), pattern, palette, scale, level().random.nextFloat() * 360.0F
            ));

            if (big) {
                serverLevel.playSound(null, getX(), getY(), getZ(), SoundEvents.FIREWORK_ROCKET_LARGE_BLAST,
                        SoundSource.AMBIENT, 3.5F, 0.95F + level().random.nextFloat() * 0.2F);
                serverLevel.playSound(null, getX(), getY(), getZ(), SoundEvents.FIREWORK_ROCKET_TWINKLE,
                        SoundSource.AMBIENT, 2.5F, 1.0F + level().random.nextFloat() * 0.2F);
            } else {
                serverLevel.playSound(null, getX(), getY(), getZ(), SoundEvents.FIREWORK_ROCKET_BLAST,
                        SoundSource.AMBIENT, 2.2F, 1.15F + level().random.nextFloat() * 0.35F);
            }
        }
        this.discard();
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.life = tag.getInt("Life");
        this.maxLife = tag.getInt("MaxLife");
        if (maxLife <= 0) {
            maxLife = 22;
        }
        this.entityData.set(DATA_PALETTE, tag.getInt("Palette"));
        this.entityData.set(DATA_PATTERN, tag.getInt("Pattern"));
        this.entityData.set(DATA_BIG, tag.getBoolean("Big"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Life", life);
        tag.putInt("MaxLife", maxLife);
        tag.putInt("Palette", this.entityData.get(DATA_PALETTE));
        tag.putInt("Pattern", this.entityData.get(DATA_PATTERN));
        tag.putBoolean("Big", this.entityData.get(DATA_BIG));
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 160.0 * 160.0;
    }
}
