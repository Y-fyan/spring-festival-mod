package com.springfestival.network;

import com.springfestival.SpringFestivalMod;
import com.springfestival.couplet.CoupletInk;
import com.springfestival.couplet.CoupletStyle;
import com.springfestival.couplet.CoupletType;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record CraftCoupletPayload(
        boolean craftFullSet,
        CoupletType coupletType,
        String upperText,
        String lowerText,
        String horizontalText,
        String fuText,
        CoupletStyle style,
        CoupletInk ink,
        boolean inverted,
        boolean wideOrTall
) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<CraftCoupletPayload> TYPE =
            new CustomPacketPayload.Type<>(SpringFestivalMod.id("craft_couplet"));

    public static final StreamCodec<ByteBuf, CraftCoupletPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public CraftCoupletPayload decode(ByteBuf buf) {
            boolean fullSet = ByteBufCodecs.BOOL.decode(buf);
            CoupletType type = CoupletType.STREAM_CODEC.decode(buf);
            String upper = ByteBufCodecs.stringUtf8(64).decode(buf);
            String lower = ByteBufCodecs.stringUtf8(64).decode(buf);
            String horizontal = ByteBufCodecs.stringUtf8(64).decode(buf);
            String fu = ByteBufCodecs.stringUtf8(16).decode(buf);
            CoupletStyle style = CoupletStyle.STREAM_CODEC.decode(buf);
            CoupletInk ink = CoupletInk.STREAM_CODEC.decode(buf);
            boolean inverted = ByteBufCodecs.BOOL.decode(buf);
            boolean wideOrTall = ByteBufCodecs.BOOL.decode(buf);
            return new CraftCoupletPayload(fullSet, type, upper, lower, horizontal, fu, style, ink, inverted, wideOrTall);
        }

        @Override
        public void encode(ByteBuf buf, CraftCoupletPayload payload) {
            ByteBufCodecs.BOOL.encode(buf, payload.craftFullSet);
            CoupletType.STREAM_CODEC.encode(buf, payload.coupletType);
            ByteBufCodecs.stringUtf8(64).encode(buf, payload.upperText);
            ByteBufCodecs.stringUtf8(64).encode(buf, payload.lowerText);
            ByteBufCodecs.stringUtf8(64).encode(buf, payload.horizontalText);
            ByteBufCodecs.stringUtf8(16).encode(buf, payload.fuText);
            CoupletStyle.STREAM_CODEC.encode(buf, payload.style);
            CoupletInk.STREAM_CODEC.encode(buf, payload.ink);
            ByteBufCodecs.BOOL.encode(buf, payload.inverted);
            ByteBufCodecs.BOOL.encode(buf, payload.wideOrTall);
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
