package com.springfestival.couplet;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;

import java.util.function.IntFunction;

public enum CoupletInk implements StringRepresentable {
    GOLD(0, "gold", "烫金", 0xFFFFDF5A, 0xFF7D4B00),
    BLACK(1, "black", "玄墨", 0xFF1A1412, 0x00000000),
    VERMILION(2, "vermilion", "朱砂", 0xFFA30D12, 0xFF470406);

    public static final IntFunction<CoupletInk> BY_ID = ByIdMap.continuous(CoupletInk::getId, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
    public static final Codec<CoupletInk> CODEC = StringRepresentable.fromEnum(CoupletInk::values);
    public static final StreamCodec<ByteBuf, CoupletInk> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, CoupletInk::getId);

    private final int id;
    private final String serializedName;
    private final String displayName;
    private final int color;
    private final int shadowColor;

    CoupletInk(int id, String serializedName, String displayName, int color, int shadowColor) {
        this.id = id;
        this.serializedName = serializedName;
        this.displayName = displayName;
        this.color = color;
        this.shadowColor = shadowColor;
    }

    public int getId() {
        return id;
    }

    @Override
    public String getSerializedName() {
        return serializedName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getColor() {
        return color;
    }

    public int getShadowColor() {
        return shadowColor;
    }

    public CoupletInk next() {
        CoupletInk[] vals = values();
        return vals[(ordinal() + 1) % vals.length];
    }
}
