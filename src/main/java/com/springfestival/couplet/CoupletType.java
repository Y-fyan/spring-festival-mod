package com.springfestival.couplet;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;

import java.util.function.IntFunction;

public enum CoupletType implements StringRepresentable {
    UPPER(0, "upper", "上联", 11),
    LOWER(1, "lower", "下联", 11),
    HORIZONTAL(2, "horizontal", "横批", 6),
    FU(3, "fu", "福字", 1);

    public static final IntFunction<CoupletType> BY_ID = ByIdMap.continuous(CoupletType::getId, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
    public static final Codec<CoupletType> CODEC = StringRepresentable.fromEnum(CoupletType::values);
    public static final StreamCodec<ByteBuf, CoupletType> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, CoupletType::getId);

    private final int id;
    private final String serializedName;
    private final String displayName;
    private final int maxLength;

    CoupletType(int id, String serializedName, String displayName, int maxLength) {
        this.id = id;
        this.serializedName = serializedName;
        this.displayName = displayName;
        this.maxLength = maxLength;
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

    public int getMaxLength() {
        return maxLength;
    }

    public boolean isVertical() {
        return this == UPPER || this == LOWER;
    }
}
