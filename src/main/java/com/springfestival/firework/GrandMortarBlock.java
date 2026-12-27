package com.springfestival.firework;

import com.mojang.serialization.MapCodec;
import com.springfestival.registry.ModBlockEntities;
import com.springfestival.registry.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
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
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class GrandMortarBlock extends BaseEntityBlock implements FireworkIgnitionHelper.IgnitableFireworkBlock {
    public static final MapCodec<GrandMortarBlock> CODEC = simpleCodec(GrandMortarBlock::new);
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(2.0, 0.0, 2.0, 14.0, 3.0, 14.0),
            Block.box(4.0, 3.0, 4.0, 12.0, 16.0, 12.0)
    );

    public GrandMortarBlock(Properties properties) {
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
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        if (level.getBlockEntity(pos) instanceof GrandMortarBlockEntity be) {
            FireworkPalette palette = stack.getOrDefault(ModDataComponents.FIREWORK_PALETTE.get(), FireworkPalette.CRIMSON_GOLD);
            FireworkPattern pattern = stack.getOrDefault(ModDataComponents.FIREWORK_PATTERN.get(), FireworkPattern.PEONY);
            be.setConfig(palette, pattern);
        }
    }

    @Override
    public boolean ignite(Level level, BlockPos pos, BlockState state, @Nullable Player player) {
        if (state.getValue(LIT)) {
            return false;
        }
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof GrandMortarBlockEntity be) {
            if (be.getCooldown() > 0) {
                if (player != null) {
                    player.displayClientMessage(Component.literal("§7炮筒散热冷却中..."), true);
                }
                return false;
            }
            level.setBlock(pos, state.setValue(LIT, true), Block.UPDATE_ALL);
            be.lightFuse(player != null ? player.getYRot() : 0.0F);
            level.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0F, 0.9F);
            level.playSound(null, pos, SoundEvents.TNT_PRIMED, SoundSource.BLOCKS, 0.85F, 1.2F);
            if (player != null) {
                player.displayClientMessage(Component.literal("§6巨型礼花弹已引燃！【" + be.getPattern().getDisplayName() + " · " + be.getPalette().getDisplayName() + "】"), true);
            }
        }
        return true;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.getItem() instanceof DyeItem dyeItem && level.getBlockEntity(pos) instanceof GrandMortarBlockEntity be) {
            if (!level.isClientSide) {
                FireworkPalette palette = paletteForDye(dyeItem.getDyeColor());
                be.setConfig(palette, be.getPattern());
                level.playSound(null, pos, SoundEvents.DYE_USE, SoundSource.BLOCKS, 0.8F, 1.1F);
                player.displayClientMessage(Component.literal("§e已切换配色：" + palette.getDisplayName()), true);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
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
        if (!(level.getBlockEntity(pos) instanceof GrandMortarBlockEntity be)) {
            return InteractionResult.PASS;
        }
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide) {
                FireworkPattern next = be.getPattern().next();
                be.setConfig(be.getPalette(), next);
                level.playSound(null, pos, SoundEvents.ITEM_FRAME_ROTATE_ITEM, SoundSource.BLOCKS, 0.8F, 1.2F);
                player.displayClientMessage(Component.literal("§6已切换礼花图案：" + next.getDisplayName()), true);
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
        return new GrandMortarBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, ModBlockEntities.GRAND_MORTAR.get(), GrandMortarBlockEntity::serverTick);
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        ItemStack stack = new ItemStack(this.asItem());
        if (builder.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof GrandMortarBlockEntity be) {
            stack.set(ModDataComponents.FIREWORK_PALETTE.get(), be.getPalette());
            stack.set(ModDataComponents.FIREWORK_PATTERN.get(), be.getPattern());
        }
        return List.of(stack);
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        ItemStack stack = new ItemStack(this.asItem());
        if (level.getBlockEntity(pos) instanceof GrandMortarBlockEntity be) {
            stack.set(ModDataComponents.FIREWORK_PALETTE.get(), be.getPalette());
            stack.set(ModDataComponents.FIREWORK_PATTERN.get(), be.getPattern());
        }
        return stack;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        FireworkPalette palette = stack.getOrDefault(ModDataComponents.FIREWORK_PALETTE.get(), FireworkPalette.CRIMSON_GOLD);
        FireworkPattern pattern = stack.getOrDefault(ModDataComponents.FIREWORK_PATTERN.get(), FireworkPattern.PEONY);
        tooltip.add(Component.literal("图案：" + pattern.getDisplayName() + "  配色：" + palette.getDisplayName()).withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.literal("§7右键 / 红石发射超高空巨型礼花弹（可重复燃放）").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("§8潜行+右键切换图案，手持染料右键切换配色").withStyle(ChatFormatting.DARK_GRAY));
    }

    private static FireworkPalette paletteForDye(DyeColor dye) {
        return switch (dye) {
            case GREEN, LIME, CYAN -> FireworkPalette.IMPERIAL_JADE;
            case BLUE, LIGHT_BLUE -> FireworkPalette.ROYAL_SAPPHIRE;
            case PURPLE, MAGENTA, PINK -> FireworkPalette.VIOLET_DAWN;
            case WHITE, LIGHT_GRAY -> FireworkPalette.SILVER_FROST;
            case YELLOW, ORANGE -> FireworkPalette.RAINBOW_FEST;
            default -> FireworkPalette.CRIMSON_GOLD;
        };
    }
}
