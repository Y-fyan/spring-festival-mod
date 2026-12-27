package com.springfestival.firework;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class FireworkIgnitionHelper {
    private FireworkIgnitionHelper() {}

    public static boolean tryIgniteBlock(Level level, BlockPos pos, Player player) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof IgnitableFireworkBlock ignitable) {
            return ignitable.ignite(level, pos, state, player);
        }
        return false;
    }

    public interface IgnitableFireworkBlock {
        boolean ignite(Level level, BlockPos pos, BlockState state, Player player);
    }
}
