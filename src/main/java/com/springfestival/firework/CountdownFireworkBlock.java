package com.springfestival.firework;

import com.mojang.serialization.MapCodec;
import com.springfestival.registry.ModBlockEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.time.ZoneId;
import java.util.List;

public class CountdownFireworkBlock extends BaseEntityBlock implements FireworkIgnitionHelper.IgnitableFireworkBlock {
    public static final MapCodec<CountdownFireworkBlock> CODEC = simpleCodec(CountdownFireworkBlock::new);
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(1.0, 0.0, 1.0, 15.0, 4.0, 15.0),
            Block.box(2.0, 4.0, 2.0, 14.0, 13.0, 14.0),
            Block.box(5.0, 13.0, 5.0, 11.0, 16.0, 11.0)
    );

    public CountdownFireworkBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(LIT, false)
                .setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT, FACING);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        // Faces toward the player who places it so sky countdown digits orient cleanly toward the viewer
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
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
        return arm(level, pos, state, player, false);
    }

    private boolean arm(Level level, BlockPos pos, BlockState state, @Nullable Player player, boolean rehearsal) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof CountdownFireworkBlockEntity be) {
            long now = System.currentTimeMillis();
            long target = rehearsal
                    ? now + CountdownTimeHelper.REHEARSAL_DURATION_MS
                    : CountdownTimeHelper.nextNewYearEpochMillis(now, ZoneId.systemDefault());
            int year = CountdownTimeHelper.yearOf(target, ZoneId.systemDefault());
            be.arm(target, year, rehearsal);
            level.setBlock(pos, state.setValue(LIT, true), Block.UPDATE_ALL);
            level.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0F, 1.05F);
            level.playSound(null, pos, SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.BLOCKS, 1.0F, rehearsal ? 1.35F : 1.0F);
            if (player != null) {
                if (rehearsal) {
                    player.displayClientMessage(Component.literal("§6✦ 倒计时演练模式已启动！约 1.3 秒后开始发射（空中炸开时刻精确对齐 30→1→" + year + "）"), true);
                } else {
                    long rem = target - now;
                    player.displayClientMessage(Component.literal("§6✦ 新年倒计时礼花已点火待命！距 " + year + " 年 1 月 1 日还有 "
                            + CountdownTimeHelper.formatRemaining(rem) + "（提前 1.7 秒发射，保证空中炸开时刻准点）"), true);
                }
            }
        }
        return true;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (!state.getValue(LIT) && (stack.is(Items.FLINT_AND_STEEL) || stack.is(Items.FIRE_CHARGE)
                || (stack.getItem() instanceof SparklerItem && SparklerItem.isLit(stack)))) {
            if (arm(level, pos, state, player, player.isShiftKeyDown())) {
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof CountdownFireworkBlockEntity be)) {
            return InteractionResult.PASS;
        }
        if (state.getValue(LIT)) {
            if (!level.isClientSide) {
                if (player.isShiftKeyDown()) {
                    be.disarm();
                    level.setBlock(pos, state.setValue(LIT, false), Block.UPDATE_ALL);
                    level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.7F, 1.4F);
                    player.displayClientMessage(Component.literal("§7倒计时礼花已取消待命"), true);
                } else {
                    long rem = be.getTargetEpochMillis() - System.currentTimeMillis();
                    String prefix = be.isRehearsal() ? "§e演练倒计时剩余：" : "§6距 " + be.getTargetYear() + " 年元旦还有：";
                    player.displayClientMessage(Component.literal(prefix + CountdownTimeHelper.formatRemaining(rem) + "（潜行+右键可取消）"), true);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        arm(level, pos, state, player, player.isShiftKeyDown());
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston) {
        if (!level.isClientSide && level.hasNeighborSignal(pos) && !state.getValue(LIT)) {
            arm(level, pos, state, null, false);
        }
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CountdownFireworkBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, ModBlockEntities.COUNTDOWN_FIREWORK.get(), CountdownFireworkBlockEntity::serverTick);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("§6根据系统时间自动在 1 月 1 日前 30 秒发射空中倒计时烟花").withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.literal("§e飞行提前量自动补偿：以【空中炸开时刻】严格对齐 30→1→零点！").withStyle(ChatFormatting.YELLOW));
        tooltip.add(Component.literal("§7右键 / 红石启动跨年模式（待命时右键查看剩余时间）").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("§8潜行+右键启动 30 秒演练测试模式（无需等到除夕）").withStyle(ChatFormatting.DARK_GRAY));
    }
}
