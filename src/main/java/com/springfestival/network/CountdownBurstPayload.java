package com.springfestival.network;

import com.springfestival.SpringFestivalMod;
import com.springfestival.firework.FireworkPalette;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record CountdownBurstPayload(
        double x,
        double y,
        double z,
        String text,
        FireworkPalette palette,
        float scale,
        float yaw
) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<CountdownBurstPayload> TYPE =
            new CustomPacketPayload.Type<>(SpringFestivalMod.id("countdown_burst"));

    public static final StreamCodec<ByteBuf, CountdownBurstPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public CountdownBurstPayload decode(ByteBuf buf) {
            double x = ByteBufCodecs.DOUBLE.decode(buf);
            double y = ByteBufCodecs.DOUBLE.decode(buf);
            double z = ByteBufCodecs.DOUBLE.decode(buf);
            String text = ByteBufCodecs.stringUtf8(16).decode(buf);
            FireworkPalette palette = FireworkPalette.STREAM_CODEC.decode(buf);
            float scale = ByteBufCodecs.FLOAT.decode(buf);
            float yaw = ByteBufCodecs.FLOAT.decode(buf);
            return new CountdownBurstPayload(x, y, z, text, palette, scale, yaw);
        }

        @Override
        public void encode(ByteBuf buf, CountdownBurstPayload p) {
            ByteBufCodecs.DOUBLE.encode(buf, p.x);
            ByteBufCodecs.DOUBLE.encode(buf, p.y);
            ByteBufCodecs.DOUBLE.encode(buf, p.z);
            ByteBufCodecs.stringUtf8(16).encode(buf, p.text);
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
