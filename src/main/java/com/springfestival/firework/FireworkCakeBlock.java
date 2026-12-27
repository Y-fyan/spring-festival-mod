package com.springfestival.firework;

import com.mojang.serialization.MapCodec;
import com.springfestival.registry.ModBlockEntities;
import com.springfestival.registry.ModItems;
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
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class FireworkCakeBlock extends BaseEntityBlock implements FireworkIgnitionHelper.IgnitableFireworkBlock {
    public static final MapCodec<FireworkCakeBlock> CODEC = simpleCodec(FireworkCakeBlock::new);
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    public static final BooleanProperty SPENT = BooleanProperty.create("spent");

    private static final VoxelShape SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 10.0, 14.0);

    public FireworkCakeBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(LIT, false).setValue(SPENT, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT, SPENT);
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
        if (state.getValue(LIT) || state.getValue(SPENT)) {
            return false;
        }
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof FireworkCakeBlockEntity be) {
            level.setBlock(pos, state.setValue(LIT, true), Block.UPDATE_ALL);
            be.startShow(player != null ? player.getYRot() : 0.0F);
            level.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0F, 1.1F);
            level.playSound(null, pos, SoundEvents.TNT_PRIMED, SoundSource.BLOCKS, 0.7F, 1.4F);
            if (player != null) {
                player.displayClientMessage(Component.literal("§6✦ 大型 25 发礼花箱已点燃！快退后欣赏四幕盛典！"), true);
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
        if (state.getValue(SPENT)) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.literal("§7这箱礼花已经燃放完毕，敲掉可回收火药与红纸"), true);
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
        return new FireworkCakeBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, ModBlockEntities.FIREWORK_CAKE.get(), FireworkCakeBlockEntity::serverTick);
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        if (state.getValue(SPENT)) {
            return List.of(new ItemStack(Items.GUNPOWDER, 1), new ItemStack(ModItems.RED_PAPER.get(), 1));
        }
        return List.of(new ItemStack(this.asItem()));
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("§625 发全自动四幕大型组合礼花箱").withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.literal("§7右键 / 仙女棒 / 打火石 / 红石信号均可点燃").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("§c压轴四发齐射，正中绽放「福」字礼花！").withStyle(ChatFormatting.RED));
    }
}
