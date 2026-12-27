package com.springfestival.network;

import com.springfestival.SpringFestivalMod;
import com.springfestival.client.ClientParticleHandler;
import com.springfestival.couplet.CoupletCraftHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class ModNetworking {
    private ModNetworking() {}

    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(SpringFestivalMod.MOD_ID).versioned("1");

        registrar.playToServer(
                CraftCoupletPayload.TYPE,
                CraftCoupletPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer player) {
                        CoupletCraftHelper.handleCraft(player, payload);
                    }
                })
        );

        registrar.playToClient(
                FireworkBurstPayload.TYPE,
                FireworkBurstPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> ClientParticleHandler.handleFireworkBurst(payload))
        );

        registrar.playToClient(
                FountainBurstPayload.TYPE,
                FountainBurstPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> ClientParticleHandler.handleFountainBurst(payload))
        );

        registrar.playToClient(
                CountdownBurstPayload.TYPE,
                CountdownBurstPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> ClientParticleHandler.handleCountdownBurst(payload))
        );
    }

    public static void broadcastFireworkBurst(ServerLevel level, FireworkBurstPayload payload) {
        PacketDistributor.sendToPlayersNear(level, null, payload.x(), payload.y(), payload.z(), 192.0D, payload);
    }

    public static void broadcastFountainBurst(ServerLevel level, FountainBurstPayload payload) {
        PacketDistributor.sendToPlayersNear(level, null, payload.x(), payload.y(), payload.z(), 96.0D, payload);
    }

    public static void broadcastCountdownBurst(ServerLevel level, CountdownBurstPayload payload) {
        PacketDistributor.sendToPlayersNear(level, null, payload.x(), payload.y(), payload.z(), 220.0D, payload);
    }
}
