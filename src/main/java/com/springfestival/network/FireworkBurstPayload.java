package com.springfestival.network;

import com.springfestival.SpringFestivalMod;
import com.springfestival.firework.FireworkPalette;
import com.springfestival.firework.FireworkPattern;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record FireworkBurstPayload(
        double x,
        double y,
        double z,
        FireworkPattern pattern,
        FireworkPalette palette,
        float scale,
        float yaw
) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<FireworkBurstPayload> TYPE =
            new CustomPacketPayload.Type<>(SpringFestivalMod.id("firework_burst"));

    public static final StreamCodec<ByteBuf, FireworkBurstPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public FireworkBurstPayload decode(ByteBuf buf) {
            double x = ByteBufCodecs.DOUBLE.decode(buf);
            double y = ByteBufCodecs.DOUBLE.decode(buf);
            double z = ByteBufCodecs.DOUBLE.decode(buf);
            FireworkPattern pattern = FireworkPattern.STREAM_CODEC.decode(buf);
            FireworkPalette palette = FireworkPalette.STREAM_CODEC.decode(buf);
            float scale = ByteBufCodecs.FLOAT.decode(buf);
            float yaw = ByteBufCodecs.FLOAT.decode(buf);
            return new FireworkBurstPayload(x, y, z, pattern, palette, scale, yaw);
        }

        @Override
        public void encode(ByteBuf buf, FireworkBurstPayload p) {
            ByteBufCodecs.DOUBLE.encode(buf, p.x);
            ByteBufCodecs.DOUBLE.encode(buf, p.y);
            ByteBufCodecs.DOUBLE.encode(buf, p.z);
            FireworkPattern.STREAM_CODEC.encode(buf, p.pattern);
            FireworkPalette.STREAM_CODEC.encode(buf, p.palette);
            ByteBufCodecs.FLOAT.encode(buf, p.scale);
            ByteBufCodecs.FLOAT.encode(buf, p.yaw);
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
