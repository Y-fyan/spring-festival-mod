package com.springfestival.couplet;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CoupletTableBlock extends Block {
    private static final VoxelShape TOP = Block.box(0.0, 12.0, 0.0, 16.0, 16.0, 16.0);
    private static final VoxelShape LEG_NW = Block.box(1.0, 0.0, 1.0, 3.0, 12.0, 3.0);
    private static final VoxelShape LEG_NE = Block.box(13.0, 0.0, 1.0, 15.0, 12.0, 3.0);
    private static final VoxelShape LEG_SW = Block.box(1.0, 0.0, 13.0, 3.0, 12.0, 15.0);
    private static final VoxelShape LEG_SE = Block.box(13.0, 0.0, 13.0, 15.0, 12.0, 15.0);
    private static final VoxelShape SHAPE = Shapes.or(TOP, LEG_NW, LEG_NE, LEG_SW, LEG_SE);

    public CoupletTableBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            serverPlayer.openMenu(
                    new SimpleMenuProvider(
                            (id, inv, p) -> new CoupletTableMenu(id, inv, pos),
                            Component.translatable("container.springfestival.couplet_table")
                    ),
                    pos
            );
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
