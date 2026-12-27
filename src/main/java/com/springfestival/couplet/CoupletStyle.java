package com.springfestival.couplet;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;

import java.util.function.IntFunction;

public enum CoupletStyle implements StringRepresentable {
    RED_GOLD(0, "red_gold", "洒金红纸", 0xFFC61F1F, 0xFF931214, 0xFFF2BD29, 0xFFFFE57F),
    BROCADE(1, "brocade", "祥云织锦", 0xFF8E1118, 0xFF5D0A10, 0xFFE6B022, 0xFFFFDA66),
    IMPERIAL_YELLOW(2, "imperial_yellow", "宫灯明黄", 0xFFD9A126, 0xFFA87412, 0xFFB81D1A, 0xFFE0392E);

    public static final IntFunction<CoupletStyle> BY_ID = ByIdMap.continuous(CoupletStyle::getId, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
    public static final Codec<CoupletStyle> CODEC = StringRepresentable.fromEnum(CoupletStyle::values);
    public static final StreamCodec<ByteBuf, CoupletStyle> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, CoupletStyle::getId);

    private final int id;
    private final String serializedName;
    private final String displayName;
    private final int paperColor;
    private final int innerShadeColor;
    private final int borderColor;
    private final int accentColor;

    CoupletStyle(int id, String serializedName, String displayName, int paperColor, int innerShadeColor, int borderColor, int accentColor) {
        this.id = id;
        this.serializedName = serializedName;
        this.displayName = displayName;
        this.paperColor = paperColor;
        this.innerShadeColor = innerShadeColor;
        this.borderColor = borderColor;
        this.accentColor = accentColor;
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

    public int getPaperColor() {
        return paperColor;
    }

    public int getInnerShadeColor() {
        return innerShadeColor;
    }

    public int getBorderColor() {
        return borderColor;
    }

    public int getAccentColor() {
        return accentColor;
    }

    public CoupletStyle next() {
        CoupletStyle[] vals = values();
        return vals[(ordinal() + 1) % vals.length];
    }
}
