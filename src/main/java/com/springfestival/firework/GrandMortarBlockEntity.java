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

public class GrandMortarBlockEntity extends BlockEntity {
    private FireworkPalette palette = FireworkPalette.CRIMSON_GOLD;
    private FireworkPattern pattern = FireworkPattern.PEONY;
    private int fuseTicks = 0;
    private int cooldown = 0;
    private float launchYaw = 0.0F;

    public GrandMortarBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.GRAND_MORTAR.get(), pos, state);
    }

    public FireworkPalette getPalette() {
        return palette;
    }

    public FireworkPattern getPattern() {
        return pattern;
    }

    public int getCooldown() {
        return cooldown;
    }

    public void setConfig(FireworkPalette palette, FireworkPattern pattern) {
        this.palette = palette;
        this.pattern = pattern;
        setChanged();
    }

    public void lightFuse(float yaw) {
        this.fuseTicks = 36;
        this.launchYaw = yaw;
        setChanged();
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, GrandMortarBlockEntity be) {
        if (!(level instanceof ServerLevel sl)) {
            return;
        }
        if (be.cooldown > 0) {
            be.cooldown--;
        }
        if (be.fuseTicks <= 0) {
            return;
        }
        if (be.fuseTicks % 2 == 0) {
            ModNetworking.broadcastFountainBurst(sl, new FountainBurstPayload(
                    pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5,
                    FountainBurstPayload.KIND_FUSE, be.palette, 1.15F
            ));
        }
        be.fuseTicks--;
        if (be.fuseTicks == 0) {
            // Launch giant aerial shell!
            GrandMortarShellEntity shell = new GrandMortarShellEntity(
                    sl, pos.getX() + 0.5, pos.getY() + 1.15, pos.getZ() + 0.5,
                    be.palette, be.pattern, 1.95F, 34, be.launchYaw
            );
            shell.setDeltaMovement(
                    (sl.random.nextDouble() - 0.5) * 0.08,
                    1.66,
                    (sl.random.nextDouble() - 0.5) * 0.08
            );
            sl.addFreshEntity(shell);

            ModNetworking.broadcastFountainBurst(sl, new FountainBurstPayload(
                    pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5,
                    FountainBurstPayload.KIND_MUZZLE, be.palette, 2.2F
            ));
            sl.playSound(null, pos, SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.BLOCKS, 2.8F, 0.62F);
            sl.playSound(null, pos, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 0.7F, 1.65F);

            be.cooldown = 40;
            sl.setBlock(pos, state.setValue(GrandMortarBlock.LIT, false), Block.UPDATE_ALL);
            be.setChanged();
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Palette", palette.getId());
        tag.putInt("Pattern", pattern.getId());
        tag.putInt("Fuse", fuseTicks);
        tag.putInt("Cooldown", cooldown);
        tag.putFloat("Yaw", launchYaw);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.palette = FireworkPalette.BY_ID.apply(tag.getInt("Palette"));
        this.pattern = FireworkPattern.BY_ID.apply(tag.getInt("Pattern"));
        this.fuseTicks = tag.getInt("Fuse");
        this.cooldown = tag.getInt("Cooldown");
        this.launchYaw = tag.getFloat("Yaw");
    }
}
