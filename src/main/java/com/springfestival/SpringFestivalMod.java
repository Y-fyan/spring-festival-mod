package com.springfestival;

import com.mojang.logging.LogUtils;
import com.springfestival.network.ModNetworking;
import com.springfestival.registry.ModBlockEntities;
import com.springfestival.registry.ModBlocks;
import com.springfestival.registry.ModCreativeTabs;
import com.springfestival.registry.ModDataComponents;
import com.springfestival.registry.ModEntities;
import com.springfestival.registry.ModItems;
import com.springfestival.registry.ModMenuTypes;
import com.springfestival.registry.ModParticles;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

@Mod(SpringFestivalMod.MOD_ID)
public class SpringFestivalMod {
    public static final String MOD_ID = "springfestival";
    public static final Logger LOGGER = LogUtils.getLogger();

    public SpringFestivalMod(IEventBus modEventBus) {
        ModDataComponents.DATA_COMPONENTS.register(modEventBus);
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        ModEntities.ENTITY_TYPES.register(modEventBus);
        ModMenuTypes.MENUS.register(modEventBus);
        ModParticles.PARTICLE_TYPES.register(modEventBus);
        ModCreativeTabs.CREATIVE_TABS.register(modEventBus);

        modEventBus.addListener(ModNetworking::registerPayloads);
        LOGGER.info("新春岁禧 (Spring Festival Celebration) initialized!");
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
