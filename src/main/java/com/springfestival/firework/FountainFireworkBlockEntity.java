package com.springfestival.firework;

import com.springfestival.network.FountainBurstPayload;
import com.springfestival.network.ModNetworking;
import com.springfestival.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class FountainFireworkBlockEntity extends BlockEntity {
    private static final int TOTAL_TICKS = 240; // 12 seconds

    private int ticks = 0;
    private boolean active = false;
    private FireworkPalette palette = FireworkPalette.CRIMSON_GOLD;

    public FountainFireworkBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FOUNTAIN_FIREWORK.get(), pos, state);
    }

    public FireworkPalette getPalette() {
        return palette;
    }

    public void setPalette(FireworkPalette palette) {
        this.palette = palette;
        setChanged();
    }

    public void start() {
        this.active = true;
        this.ticks = 0;
        setChanged();
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, FountainFireworkBlockEntity be) {
        if (!be.active || !(level instanceof ServerLevel sl)) {
            return;
        }
        be.ticks++;
        float intensity;
        FireworkPalette currentPalette;
        if (be.ticks < 70) {
            intensity = 0.75F;
            currentPalette = FireworkPalette.SILVER_FROST;
        } else if (be.ticks < 165) {
            intensity = 1.25F;
            currentPalette = be.palette;
        } else {
            intensity = 1.65F;
            currentPalette = FireworkPalette.RAINBOW_FEST;
        }

        if (be.ticks % 2 == 0) {
            ModNetworking.broadcastFountainBurst(sl, new FountainBurstPayload(
                    pos.getX() + 0.5, pos.getY() + 0.85, pos.getZ() + 0.5,
                    FountainBurstPayload.KIND_FOUNTAIN, currentPalette, intensity
            ));
        }
        if (be.ticks % 6 == 0) {
            sl.playSound(null, pos, SoundEvents.CAMPFIRE_CRACKLE, SoundSource.BLOCKS, 0.9F, 1.3F + sl.random.nextFloat() * 0.5F);
        }
        if (be.ticks > 160 && be.ticks % 10 == 0) {
            sl.playSound(null, pos, SoundEvents.FIREWORK_ROCKET_TWINKLE, SoundSource.BLOCKS, 0.8F, 1.4F + sl.random.nextFloat() * 0.4F);
        }

        if (be.ticks >= TOTAL_TICKS) {
            be.active = false;
            be.ticks = 0;
            sl.setBlock(pos, state.setValue(FountainFireworkBlock.LIT, false), Block.UPDATE_ALL);
            be.setChanged();
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("Active", active);
        tag.putInt("Ticks", ticks);
        tag.putInt("Palette", palette.getId());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.active = tag.getBoolean("Active");
        this.ticks = tag.getInt("Ticks");
        this.palette = FireworkPalette.BY_ID.apply(tag.getInt("Palette"));
    }
}
