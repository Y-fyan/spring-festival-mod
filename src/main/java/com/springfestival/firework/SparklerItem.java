package com.springfestival.firework;

import com.springfestival.network.FountainBurstPayload;
import com.springfestival.network.ModNetworking;
import com.springfestival.registry.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import java.util.List;

public class SparklerItem extends Item {
    public static final int MAX_BURN_TICKS = 360; // 18 seconds

    public enum Variant {
        GOLDEN("金辉", 0xFFFFD84D, FireworkPalette.CRIMSON_GOLD),
        CRIMSON("绯红", 0xFFFF5538, FireworkPalette.CRIMSON_GOLD),
        RAINBOW("七彩", 0xFFFF66FF, FireworkPalette.RAINBOW_FEST);

        private final String label;
        private final int barColor;
        private final FireworkPalette palette;

        Variant(String label, int barColor, FireworkPalette palette) {
            this.label = label;
            this.barColor = barColor;
            this.palette = palette;
        }

        public String getLabel() {
            return label;
        }

        public int getBarColor() {
            return barColor;
        }

        public FireworkPalette getPalette() {
            return palette;
        }
    }

    private final Variant variant;

    public SparklerItem(Variant variant, Properties properties) {
        super(properties);
        this.variant = variant;
    }

    public Variant getVariant() {
        return variant;
    }

    public static boolean isLit(ItemStack stack) {
        return Boolean.TRUE.equals(stack.get(ModDataComponents.SPARKLER_LIT.get()));
    }

    public static void setLit(ItemStack stack, boolean lit) {
        stack.set(ModDataComponents.SPARKLER_LIT.get(), lit);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        ItemStack stack = context.getItemInHand();
        Player player = context.getPlayer();
        if (isLit(stack) && FireworkIgnitionHelper.tryIgniteBlock(level, context.getClickedPos(), player)) {
            if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
                ModNetworking.broadcastFountainBurst(serverLevel, new FountainBurstPayload(
                        context.getClickedPos().getX() + 0.5,
                        context.getClickedPos().getY() + 0.9,
                        context.getClickedPos().getZ() + 0.5,
                        FountainBurstPayload.KIND_SPARKLER_POP,
                        variant.getPalette(),
                        1.0F
                ));
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useOn(context);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isInWaterRainOrBubble() && !isLit(stack)) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.literal("§b下雨或水中无法点燃仙女棒"), true);
            }
            return InteractionResultHolder.fail(stack);
        }
        boolean nextLit = !isLit(stack);
        if (!level.isClientSide) {
            setLit(stack, nextLit);
            if (nextLit) {
                level.playSound(null, player.blockPosition(), SoundEvents.FLINTANDSTEEL_USE, SoundSource.PLAYERS, 0.8F, 1.35F);
                level.playSound(null, player.blockPosition(), SoundEvents.FIREWORK_ROCKET_TWINKLE, SoundSource.PLAYERS, 0.4F, 1.9F);
                player.displayClientMessage(Component.literal("§6✦ " + variant.getLabel() + "仙女棒已点燃！右键可熄灭，也能点燃地面烟花"), true);
            } else {
                level.playSound(null, player.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.45F, 1.8F);
                player.displayClientMessage(Component.literal("§7仙女棒已熄灭"), true);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (!isLit(stack) || !(entity instanceof Player player)) {
            return;
        }
        boolean inHand = isSelected || player.getOffhandItem() == stack;
        if (!inHand) {
            return;
        }
        if (level.isClientSide) {
            return;
        }
        // Extinguish in rain or water
        if (player.isInWaterRainOrBubble()) {
            setLit(stack, false);
            level.playSound(null, player.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.5F, 1.6F);
            if (level instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.SMOKE, player.getX(), player.getY() + 1.2, player.getZ(), 6, 0.2, 0.2, 0.2, 0.02);
            }
            player.displayClientMessage(Component.literal("§b仙女棒被水熄灭了"), true);
            return;
        }

        // Occasional delicate crackle sound
        int dmg = stack.getDamageValue();
        if (dmg % 9 == 0) {
            float pitch = 1.6F + level.random.nextFloat() * 0.5F;
            level.playSound(null, player.blockPosition(), SoundEvents.CAMPFIRE_CRACKLE, SoundSource.PLAYERS, 0.35F, pitch);
        }
        if (dmg % 24 == 12) {
            level.playSound(null, player.blockPosition(), SoundEvents.FIREWORK_ROCKET_TWINKLE, SoundSource.PLAYERS, 0.14F, 1.9F + level.random.nextFloat() * 0.3F);
        }

        if (!player.getAbilities().instabuild) {
            int nextDmg = dmg + 1;
            if (nextDmg >= stack.getMaxDamage()) {
                level.playSound(null, player.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.3F, 1.9F);
                if (level instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.SMOKE, player.getX(), player.getY() + 1.3, player.getZ(), 5, 0.15, 0.15, 0.15, 0.02);
                }
                player.displayClientMessage(Component.literal("§7仙女棒燃尽了"), true);
                stack.shrink(1);
            } else {
                stack.setDamageValue(nextDmg);
            }
        }
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return isLit(stack) || stack.getDamageValue() > 0;
    }

    @Override
    public int getBarColor(ItemStack stack) {
        if (variant == Variant.RAINBOW) {
            float hue = (System.currentTimeMillis() % 1800L) / 1800.0F;
            return Mth.hsvToRgb(hue, 0.85F, 1.0F);
        }
        return variant.getBarColor();
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return isLit(stack);
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !ItemStack.isSameItem(oldStack, newStack) || isLit(oldStack) != isLit(newStack);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int remainingSec = Math.max(0, (stack.getMaxDamage() - stack.getDamageValue()) / 20);
        tooltip.add(Component.literal(isLit(stack) ? "§e● 正在绚丽燃烧中！" : "§7右键点燃，手持挥舞拉出星火光弧").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("§6剩余燃烧时间：约 " + remainingSec + " 秒").withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.literal("§8点燃后右键地面烟花或鞭炮可直接引燃").withStyle(ChatFormatting.DARK_GRAY));
    }
}
