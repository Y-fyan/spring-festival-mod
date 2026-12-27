package com.springfestival.client;

import com.springfestival.SpringFestivalMod;
import com.springfestival.firework.SparklerItem;
import com.springfestival.registry.ModBlockEntities;
import com.springfestival.registry.ModEntities;
import com.springfestival.registry.ModItems;
import com.springfestival.registry.ModMenuTypes;
import com.springfestival.registry.ModParticles;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

@EventBusSubscriber(modid = SpringFestivalMod.MOD_ID, value = Dist.CLIENT)
public final class ClientModEvents {
    private ClientModEvents() {}

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ResourceLocation litProp = SpringFestivalMod.id("lit");
            ItemProperties.register(ModItems.GOLDEN_SPARKLER.get(), litProp, (stack, level, entity, seed) -> SparklerItem.isLit(stack) ? 1.0F : 0.0F);
            ItemProperties.register(ModItems.CRIMSON_SPARKLER.get(), litProp, (stack, level, entity, seed) -> SparklerItem.isLit(stack) ? 1.0F : 0.0F);
            ItemProperties.register(ModItems.RAINBOW_SPARKLER.get(), litProp, (stack, level, entity, seed) -> SparklerItem.isLit(stack) ? 1.0F : 0.0F);
        });
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.COUPLET.get(), CoupletBlockEntityRenderer::new);
        event.registerEntityRenderer(ModEntities.HANDHELD_SHELL.get(), EmptyProjectileRenderer::new);
        event.registerEntityRenderer(ModEntities.GRAND_MORTAR_SHELL.get(), EmptyProjectileRenderer::new);
        event.registerEntityRenderer(ModEntities.COUNTDOWN_SHELL.get(), EmptyProjectileRenderer::new);
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenuTypes.COUPLET_TABLE.get(), CoupletTableScreen::new);
    }

    @SubscribeEvent
    public static void registerParticles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticles.FESTIVAL_SPARK.get(), sprites -> {
            ClientParticleHandler.setSparkSprites(sprites);
            return (SimpleParticleType type, net.minecraft.client.multiplayer.ClientLevel level,
                    double x, double y, double z, double xd, double yd, double zd) ->
                    new FestivalSparkParticle(level, x, y, z, xd, yd, zd,
                            0xFFFFE566, 0xFFFF6618, 0.2F, 20, 0.2F, 0.92F, true, false, sprites, sprites);
        });
        event.registerSpriteSet(ModParticles.FESTIVAL_BLOOM.get(), sprites -> {
            ClientParticleHandler.setBloomSprites(sprites);
            return (SimpleParticleType type, net.minecraft.client.multiplayer.ClientLevel level,
                    double x, double y, double z, double xd, double yd, double zd) ->
                    new FestivalBloomParticle(level, x, y, z, 0xFFFFF5CC, 0.6F, 6, sprites);
        });
        event.registerSpriteSet(ModParticles.FESTIVAL_CONFETTI.get(), sprites -> {
            ClientParticleHandler.setConfettiSprites(sprites);
            return (SimpleParticleType type, net.minecraft.client.multiplayer.ClientLevel level,
                    double x, double y, double z, double xd, double yd, double zd) ->
                    new FestivalConfettiParticle(level, x, y, z, xd, yd, zd, 0xFFD91E26, 0.1F, 60, sprites);
        });
    }
}
