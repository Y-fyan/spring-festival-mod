package com.springfestival.network;

import com.springfestival.SpringFestivalMod;
import com.springfestival.firework.FireworkPalette;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record FountainBurstPayload(
        double x,
        double y,
        double z,
        byte kind,
        FireworkPalette palette,
        float intensity
) implements CustomPacketPayload {
    public static final byte KIND_FOUNTAIN = 0;
    public static final byte KIND_FIRECRACKER = 1;
    public static final byte KIND_FUSE = 2;
    public static final byte KIND_MUZZLE = 3;
    public static final byte KIND_SPARKLER_POP = 4;

    public static final CustomPacketPayload.Type<FountainBurstPayload> TYPE =
            new CustomPacketPayload.Type<>(SpringFestivalMod.id("fountain_burst"));

    public static final StreamCodec<ByteBuf, FountainBurstPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.DOUBLE, FountainBurstPayload::x,
            ByteBufCodecs.DOUBLE, FountainBurstPayload::y,
            ByteBufCodecs.DOUBLE, FountainBurstPayload::z,
            ByteBufCodecs.BYTE, FountainBurstPayload::kind,
            FireworkPalette.STREAM_CODEC, FountainBurstPayload::palette,
            ByteBufCodecs.FLOAT, FountainBurstPayload::intensity,
            FountainBurstPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
