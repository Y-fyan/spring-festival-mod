package com.springfestival.firework;

import com.springfestival.client.ClientParticleHandler;
import com.springfestival.network.CountdownBurstPayload;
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

/** Aerial firework shell that bursts into crisp sky countdown digits or the New Year year number at exact target time. */
public class CountdownShellEntity extends Entity {
    private static final EntityDataAccessor<Integer> DATA_PALETTE = SynchedEntityData.defineId(CountdownShellEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<String> DATA_TEXT = SynchedEntityData.defineId(CountdownShellEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Float> DATA_SCALE = SynchedEntityData.defineId(CountdownShellEntity.class, EntityDataSerializers.FLOAT);

    private int maxLife = CountdownTimeHelper.NOMINAL_FLIGHT_TICKS;
    private int life = 0;
    private float burstYaw = 0.0F;
    private boolean climax = false;

    public CountdownShellEntity(EntityType<? extends CountdownShellEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public CountdownShellEntity(Level level, double x, double y, double z,
                                String text, FireworkPalette palette,
                                float scale, int maxLife, float burstYaw, boolean climax) {
        this(ModEntities.COUNTDOWN_SHELL.get(), level);
        this.setPos(x, y, z);
        this.entityData.set(DATA_TEXT, text == null ? "0" : text);
        this.entityData.set(DATA_PALETTE, palette.getId());
        this.entityData.set(DATA_SCALE, scale);
        this.maxLife = Math.max(8, maxLife);
        this.burstYaw = burstYaw;
        this.climax = climax;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_PALETTE, 0);
        builder.define(DATA_TEXT, "0");
        builder.define(DATA_SCALE, 1.55F);
    }

    public FireworkPalette getPalette() {
        return FireworkPalette.BY_ID.apply(this.entityData.get(DATA_PALETTE));
    }

    public String getDisplayText() {
        return this.entityData.get(DATA_TEXT);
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
                    getPalette(), climax ? 1.75F : 1.35F);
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
            ModNetworking.broadcastCountdownBurst(serverLevel, new CountdownBurstPayload(
                    getX(), getY(), getZ(), getDisplayText(), getPalette(), getScale(), burstYaw
            ));
            if (climax) {
                serverLevel.playSound(null, getX(), getY(), getZ(), SoundEvents.FIREWORK_ROCKET_LARGE_BLAST,
                        SoundSource.AMBIENT, 7.0F, 0.7F);
                serverLevel.playSound(null, getX(), getY(), getZ(), SoundEvents.FIREWORK_ROCKET_LARGE_BLAST_FAR,
                        SoundSource.AMBIENT, 9.0F, 0.85F);
                serverLevel.playSound(null, getX(), getY(), getZ(), SoundEvents.FIREWORK_ROCKET_TWINKLE,
                        SoundSource.AMBIENT, 5.0F, 1.0F);
                serverLevel.playSound(null, getX(), getY(), getZ(), SoundEvents.FIREWORK_ROCKET_TWINKLE_FAR,
                        SoundSource.AMBIENT, 6.0F, 1.05F);
            } else {
                serverLevel.playSound(null, getX(), getY(), getZ(), SoundEvents.FIREWORK_ROCKET_LARGE_BLAST,
                        SoundSource.AMBIENT, 4.5F, 0.92F + level().random.nextFloat() * 0.14F);
                serverLevel.playSound(null, getX(), getY(), getZ(), SoundEvents.FIREWORK_ROCKET_TWINKLE,
                        SoundSource.AMBIENT, 2.8F, 1.1F);
            }
        }
        this.discard();
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.life = tag.getInt("Life");
        this.maxLife = Math.max(8, tag.getInt("MaxLife"));
        this.burstYaw = tag.getFloat("BurstYaw");
        this.climax = tag.getBoolean("Climax");
        this.entityData.set(DATA_PALETTE, tag.getInt("Palette"));
        this.entityData.set(DATA_TEXT, tag.getString("Text"));
        this.entityData.set(DATA_SCALE, tag.getFloat("Scale") <= 0 ? 1.55F : tag.getFloat("Scale"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Life", life);
        tag.putInt("MaxLife", maxLife);
        tag.putFloat("BurstYaw", burstYaw);
        tag.putBoolean("Climax", climax);
        tag.putInt("Palette", this.entityData.get(DATA_PALETTE));
        tag.putString("Text", this.entityData.get(DATA_TEXT));
        tag.putFloat("Scale", this.entityData.get(DATA_SCALE));
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 240.0 * 240.0;
    }
}
