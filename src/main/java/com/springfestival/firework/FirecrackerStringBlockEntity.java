package com.springfestival.firework;

import com.springfestival.network.FountainBurstPayload;
import com.springfestival.network.ModNetworking;
import com.springfestival.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class FirecrackerStringBlockEntity extends BlockEntity {
    private boolean active = false;
    private boolean keepAfter = false;
    private int ticks = 0;

    public FirecrackerStringBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FIRECRACKER_STRING.get(), pos, state);
    }

    public void start(boolean creative) {
        this.active = true;
        this.keepAfter = creative;
        this.ticks = 0;
        setChanged();
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, FirecrackerStringBlockEntity be) {
        if (!be.active || !(level instanceof ServerLevel sl)) {
            return;
        }
        be.ticks++;
        int duration = 68;
        if (be.ticks % 3 == 0) {
            double progress = Math.min(1.0, (double) be.ticks / duration);
            double py = pos.getY() + 0.1 + progress * 0.85;
            ModNetworking.broadcastFountainBurst(sl, new FountainBurstPayload(
                    pos.getX() + 0.5, py, pos.getZ() + 0.5,
                    FountainBurstPayload.KIND_FIRECRACKER, FireworkPalette.CRIMSON_GOLD, 1.0F
            ));
            sl.sendParticles(ParticleTypes.SMOKE, pos.getX() + 0.5, py, pos.getZ() + 0.5, 2, 0.18, 0.12, 0.18, 0.02);
            sl.playSound(null, pos, SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.BLOCKS, 1.3F, 1.65F + sl.random.nextFloat() * 0.5F);
            if (be.ticks % 6 == 0) {
                sl.playSound(null, pos, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 0.35F, 1.9F + sl.random.nextFloat() * 0.25F);
            }
        }
        if (be.ticks >= duration) {
            // Big final celebratory pop!
            ModNetworking.broadcastFountainBurst(sl, new FountainBurstPayload(
                    pos.getX() + 0.5, pos.getY() + 0.55, pos.getZ() + 0.5,
                    FountainBurstPayload.KIND_FIRECRACKER, FireworkPalette.CRIMSON_GOLD, 2.2F
            ));
            sl.playSound(null, pos, SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, SoundSource.BLOCKS, 2.2F, 1.2F);
            be.active = false;
            if (be.keepAfter) {
                be.ticks = 0;
                sl.setBlock(pos, state.setValue(FirecrackerStringBlock.LIT, false), Block.UPDATE_ALL);
                be.setChanged();
            } else {
                sl.removeBlock(pos, false);
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("Active", active);
        tag.putBoolean("KeepAfter", keepAfter);
        tag.putInt("Ticks", ticks);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.active = tag.getBoolean("Active");
        this.keepAfter = tag.getBoolean("KeepAfter");
        this.ticks = tag.getInt("Ticks");
    }
}
