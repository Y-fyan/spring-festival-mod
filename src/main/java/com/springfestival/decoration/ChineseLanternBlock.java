package com.springfestival.decoration;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class ChineseLanternBlock extends Block {
    public static final BooleanProperty HANGING = BlockStateProperties.HANGING;

    private static final VoxelShape STANDING_SHAPE = Shapes.or(
            Block.box(3.0, 2.0, 3.0, 13.0, 12.0, 13.0),
            Block.box(5.0, 0.0, 5.0, 11.0, 2.0, 11.0),
            Block.box(5.0, 12.0, 5.0, 11.0, 14.0, 11.0)
    );
    private static final VoxelShape HANGING_SHAPE = Shapes.or(
            Block.box(3.0, 3.0, 3.0, 13.0, 13.0, 13.0),
            Block.box(5.0, 13.0, 5.0, 11.0, 15.0, 11.0),
            Block.box(7.0, 15.0, 7.0, 9.0, 16.0, 9.0),
            Block.box(7.0, 0.0, 7.0, 9.0, 3.0, 9.0)
    );

    public ChineseLanternBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(HANGING, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HANGING);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        for (Direction dir : context.getNearestLookingDirections()) {
            if (dir.getAxis() == Direction.Axis.Y) {
                return this.defaultBlockState().setValue(HANGING, dir == Direction.UP);
            }
        }
        return this.defaultBlockState();
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(HANGING) ? HANGING_SHAPE : STANDING_SHAPE;
    }
}
