package com.springfestival.gift;

import net.minecraft.SharedConstants;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.fml.loading.LoadingModList;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class RedEnvelopeItemTest {
    @BeforeAll
    static void setup() {
        if (LoadingModList.get() == null) {
            LoadingModList.of(List.of(), List.of(), List.of(), List.of(), Map.of());
        }
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void preservesWholeStackAndCustomComponents() {
        // Use a vanilla stack as the component carrier outside the mod loader.
        ItemStack envelope = new ItemStack(Items.PAPER);
        ItemStack gift = new ItemStack(Items.DIAMOND, 32);
        gift.set(DataComponents.CUSTOM_NAME, Component.literal("生日快乐"));
        ItemStack expected = gift.copy();
        ItemStack sealed = RedEnvelopeItem.seal(envelope, gift);
        gift.shrink(10);
        RegistryAccess registries = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
        ItemStack restored = ItemStack.parse(registries, sealed.save(registries)).orElseThrow();
        assertTrue(ItemStack.matches(expected, RedEnvelopeItem.open(restored)));
        assertTrue(RedEnvelopeItem.seal(sealed, gift).isEmpty());
        assertTrue(RedEnvelopeItem.open(envelope).isEmpty());
    }

    @Test
    void rejectsInvalidGiftsAndStackedEnvelopes() {
        ItemStack envelope = new ItemStack(Items.PAPER);
        assertTrue(RedEnvelopeItem.seal(envelope, ItemStack.EMPTY).isEmpty());
        assertTrue(RedEnvelopeItem.seal(envelope, new ItemStack(Items.SHULKER_BOX)).isEmpty());
        assertTrue(RedEnvelopeItem.seal(envelope, new ItemStack(Items.DIAMOND, 65)).isEmpty());
        envelope.setCount(2);
        assertTrue(RedEnvelopeItem.seal(envelope, new ItemStack(Items.DIAMOND)).isEmpty());
    }
}
