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

public class FireworkCakeBlockEntity extends BlockEntity {
    private boolean active = false;
    private int timer = 0;
    private int shotsFired = 0;
    private float audienceYaw = 0.0F;

    public FireworkCakeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FIREWORK_CAKE.get(), pos, state);
    }

    public void startShow(float yaw) {
        this.active = true;
        this.timer = 0;
        this.shotsFired = 0;
        this.audienceYaw = yaw;
        setChanged();
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, FireworkCakeBlockEntity be) {
        if (!be.active || !(level instanceof ServerLevel sl)) {
            return;
        }
        be.timer++;

        // Fuse phase: 30 ticks (1.5s)
        if (be.timer <= 30) {
            if (be.timer % 2 == 0) {
                ModNetworking.broadcastFountainBurst(sl, new FountainBurstPayload(
                        pos.getX() + 0.5, pos.getY() + 0.68, pos.getZ() + 0.5,
                        FountainBurstPayload.KIND_FUSE, FireworkPalette.CRIMSON_GOLD, 1.0F
                ));
            }
            return;
        }

        int showTick = be.timer - 30;
        // Act 1: 5 opening crimson-gold peonies (showTick 1, 11, 21, 31, 41)
        if (be.shotsFired < 5 && showTick >= 1 + be.shotsFired * 10) {
            fireShell(sl, pos, FireworkPalette.CRIMSON_GOLD, FireworkPattern.PEONY,
                    1.25F, 26 + sl.random.nextInt(6), 0.14, 1.25, be.audienceYaw);
            be.shotsFired++;
            be.setChanged();
            return;
        }

        // Act 2: 8 colorful alternating ring/heart/star shots (showTick 58..142)
        if (be.shotsFired >= 5 && be.shotsFired < 13 && showTick >= 58 + (be.shotsFired - 5) * 12) {
            int i = be.shotsFired - 5;
            FireworkPalette[] palettes = {
                    FireworkPalette.IMPERIAL_JADE, FireworkPalette.ROYAL_SAPPHIRE,
                    FireworkPalette.VIOLET_DAWN, FireworkPalette.RAINBOW_FEST
            };
            FireworkPattern[] patterns = {
                    FireworkPattern.DOUBLE_RING, FireworkPattern.HEART,
                    FireworkPattern.STAR, FireworkPattern.DOUBLE_RING
            };
            fireShell(sl, pos, palettes[i % palettes.length], patterns[i % patterns.length],
                    1.4F, 28 + sl.random.nextInt(6), 0.24, 1.38, be.audienceYaw);
            be.shotsFired++;
            be.setChanged();
            return;
        }

        // Act 3: 8 high-altitude golden willow & brocade cascades (showTick 160..230)
        if (be.shotsFired >= 13 && be.shotsFired < 21 && showTick >= 160 + (be.shotsFired - 13) * 10) {
            int i = be.shotsFired - 13;
            FireworkPalette palette = i % 2 == 0 ? FireworkPalette.CRIMSON_GOLD : FireworkPalette.RAINBOW_FEST;
            FireworkPattern pattern = i % 3 == 0 ? FireworkPattern.BROCADE : FireworkPattern.WILLOW;
            fireShell(sl, pos, palette, pattern,
                    1.6F, 32 + sl.random.nextInt(5), 0.22, 1.52, be.audienceYaw);
            be.shotsFired++;
            be.setChanged();
            return;
        }

        // Act 4: Grand Finale 4-way volley + central glowing "福" burst!
        if (be.shotsFired == 21 && showTick >= 255) {
            fireShell(sl, pos, FireworkPalette.CRIMSON_GOLD, FireworkPattern.FU_BURST,
                    2.05F, 36, 0.0, 1.68, be.audienceYaw);
            fireShell(sl, pos, FireworkPalette.RAINBOW_FEST, FireworkPattern.BROCADE,
                    1.75F, 33, 0.34, 1.58, be.audienceYaw);
            fireShell(sl, pos, FireworkPalette.IMPERIAL_JADE, FireworkPattern.WILLOW,
                    1.7F, 32, 0.34, 1.55, be.audienceYaw);
            fireShell(sl, pos, FireworkPalette.VIOLET_DAWN, FireworkPattern.HEART,
                    1.6F, 30, 0.3, 1.5, be.audienceYaw);
            be.shotsFired = 25;
            be.setChanged();
            return;
        }

        // Linger a moment then mark spent
        if (be.shotsFired >= 25 && showTick >= 285) {
            be.active = false;
            be.setChanged();
            sl.setBlock(pos, state.setValue(FireworkCakeBlock.LIT, false).setValue(FireworkCakeBlock.SPENT, true), Block.UPDATE_ALL);
        }
    }

    private static void fireShell(ServerLevel sl, BlockPos pos, FireworkPalette palette, FireworkPattern pattern,
                                  float scale, int life, double spread, double vy, float yaw) {
        double ox = (sl.random.nextDouble() - 0.5) * 0.4;
        double oz = (sl.random.nextDouble() - 0.5) * 0.4;
        GrandMortarShellEntity shell = new GrandMortarShellEntity(
                sl, pos.getX() + 0.5 + ox, pos.getY() + 0.72, pos.getZ() + 0.5 + oz,
                palette, pattern, scale, life, yaw
        );
        shell.setDeltaMovement(
                (sl.random.nextDouble() - 0.5) * spread,
                vy + (sl.random.nextDouble() - 0.5) * 0.08,
                (sl.random.nextDouble() - 0.5) * spread
        );
        sl.addFreshEntity(shell);
        ModNetworking.broadcastFountainBurst(sl, new FountainBurstPayload(
                pos.getX() + 0.5, pos.getY() + 0.68, pos.getZ() + 0.5,
                FountainBurstPayload.KIND_MUZZLE, palette, 1.5F
        ));
        sl.playSound(null, pos, SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.BLOCKS, 1.8F, 0.85F + sl.random.nextFloat() * 0.3F);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("Active", active);
        tag.putInt("Timer", timer);
        tag.putInt("ShotsFired", shotsFired);
        tag.putFloat("Yaw", audienceYaw);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.active = tag.getBoolean("Active");
        this.timer = tag.getInt("Timer");
        this.shotsFired = tag.getInt("ShotsFired");
        this.audienceYaw = tag.getFloat("Yaw");
    }
}
