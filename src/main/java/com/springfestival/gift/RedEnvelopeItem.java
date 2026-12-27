package com.springfestival.gift;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;

import java.util.List;

public final class RedEnvelopeItem extends Item {
    public RedEnvelopeItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean canFitInsideContainerItems(ItemStack stack) {
        return false;
    }

    static ItemStack seal(ItemStack envelope, ItemStack gift) {
        if (envelope.getCount() != 1 || envelope.has(DataComponents.CONTAINER) || gift.isEmpty()
                || !gift.canFitInsideContainerItems() || gift.getCount() > gift.getMaxStackSize()) {
            return ItemStack.EMPTY;
        }
        ItemStack sealed = envelope.copy();
        sealed.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(gift)));
        return sealed;
    }

    static ItemStack open(ItemStack envelope) {
        ItemContainerContents contents = envelope.get(DataComponents.CONTAINER);
        return contents != null && contents.getSlots() == 1 && envelope.getCount() == 1
                ? contents.copyOne() : ItemStack.EMPTY;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack envelope = player.getItemInHand(hand);
        if (hand != InteractionHand.MAIN_HAND) return InteractionResultHolder.pass(envelope);
        if (level.isClientSide) return InteractionResultHolder.success(envelope);

        if (!envelope.has(DataComponents.CONTAINER)) {
            ItemStack gift = player.getOffhandItem();
            if (!player.isShiftKeyDown() || gift.isEmpty()) return hint(player, envelope, "pack");
            ItemStack sealed = seal(envelope, gift);
            if (sealed.isEmpty()) return hint(player, envelope, "invalid");
            player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
            level.playSound(null, player.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1F, 1F);
            return hint(player, sealed, "sealed");
        }

        // Holding the packing gesture must not immediately reopen the envelope.
        if (player.isShiftKeyDown()) return hint(player, envelope, "open");
        ItemStack gift = open(envelope);
        if (gift.isEmpty()) return hint(player, envelope, "invalid");
        level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.6F, 1.4F);
        // Replace the envelope in place, even when the recipient's inventory is full.
        return InteractionResultHolder.consume(gift);
    }

    private static InteractionResultHolder<ItemStack> hint(Player player, ItemStack envelope, String key) {
        player.displayClientMessage(Component.translatable("item.springfestival.red_envelope." + key), true);
        return InteractionResultHolder.consume(envelope);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return stack.has(DataComponents.CONTAINER) || super.isFoil(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        String key = stack.has(DataComponents.CONTAINER) ? "open" : "pack";
        tooltip.add(Component.translatable("item.springfestival.red_envelope." + key).withStyle(ChatFormatting.GOLD));
    }
}
