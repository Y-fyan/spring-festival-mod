package com.springfestival.firework;

import com.mojang.serialization.MapCodec;
import com.springfestival.registry.ModBlockEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class FountainFireworkBlock extends BaseEntityBlock implements FireworkIgnitionHelper.IgnitableFireworkBlock {
    public static final MapCodec<FountainFireworkBlock> CODEC = simpleCodec(FountainFireworkBlock::new);
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(4.0, 0.0, 4.0, 12.0, 4.0, 12.0),
            Block.box(5.0, 4.0, 5.0, 11.0, 10.0, 11.0),
            Block.box(6.0, 10.0, 6.0, 10.0, 13.0, 10.0)
    );

    public FountainFireworkBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(LIT, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public boolean ignite(Level level, BlockPos pos, BlockState state, @Nullable Player player) {
        if (state.getValue(LIT)) {
            return false;
        }
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof FountainFireworkBlockEntity be) {
            level.setBlock(pos, state.setValue(LIT, true), Block.UPDATE_ALL);
            be.start();
            level.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0F, 1.2F);
            if (player != null) {
                player.displayClientMessage(Component.literal("§6满天星喷泉烟花已点燃！"), true);
            }
        }
        return true;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.is(Items.FLINT_AND_STEEL) || stack.is(Items.FIRE_CHARGE)
                || (stack.getItem() instanceof SparklerItem && SparklerItem.isLit(stack))) {
            if (ignite(level, pos, state, player)) {
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player.isShiftKeyDown() && level.getBlockEntity(pos) instanceof FountainFireworkBlockEntity be) {
            if (!level.isClientSide) {
                FireworkPalette next = be.getPalette().next();
                be.setPalette(next);
                player.displayClientMessage(Component.literal("§e喷泉配色已切换：" + next.getDisplayName()), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (ignite(level, pos, state, player)) {
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston) {
        if (!level.isClientSide && level.hasNeighborSignal(pos)) {
            ignite(level, pos, state, null);
        }
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FountainFireworkBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, ModBlockEntities.FOUNTAIN_FIREWORK.get(), FountainFireworkBlockEntity::serverTick);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("§6持续 12 秒的三阶段高喷满天星喷泉！").withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.literal("§7右键 / 仙女棒 / 红石点燃，潜行+右键切换配色").withStyle(ChatFormatting.GRAY));
    }
}
