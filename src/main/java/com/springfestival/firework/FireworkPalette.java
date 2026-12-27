package com.springfestival.firework;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;

import java.util.function.IntFunction;

public enum FireworkPalette implements StringRepresentable {
    CRIMSON_GOLD(0, "crimson_gold", "红金祥瑞", new int[]{0xFFFF3328, 0xFFFFD84D, 0xFFFF7A26, 0xFFFFF4C0}),
    IMPERIAL_JADE(1, "imperial_jade", "翡翠仙踪", new int[]{0xFF2EFF94, 0xFFFFE45C, 0xFF00D9B5, 0xFFD9FFF0}),
    ROYAL_SAPPHIRE(2, "royal_sapphire", "星海宝蓝", new int[]{0xFF3B8CFF, 0xFF4CF7FF, 0xFFEAF6FF, 0xFFFFE066}),
    VIOLET_DAWN(3, "violet_dawn", "紫气东来", new int[]{0xFFC74DFF, 0xFFFF5EC4, 0xFFFFD966, 0xFFFFE5FF}),
    SILVER_FROST(4, "silver_frost", "银白冰华", new int[]{0xFFFFFFFF, 0xFFD4EEFF, 0xFF9CD4FF, 0xFFFFF5D1}),
    RAINBOW_FEST(5, "rainbow_fest", "盛世七彩", new int[]{0xFFFF2E4D, 0xFFFFA826, 0xFFFFEB3B, 0xFF38FF7E, 0xFF38C7FF, 0xFFBF52FF, 0xFFFF66C4});

    public static final IntFunction<FireworkPalette> BY_ID = ByIdMap.continuous(FireworkPalette::getId, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
    public static final Codec<FireworkPalette> CODEC = StringRepresentable.fromEnum(FireworkPalette::values);
    public static final StreamCodec<ByteBuf, FireworkPalette> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, FireworkPalette::getId);

    private final int id;
    private final String serializedName;
    private final String displayName;
    private final int[] colors;

    FireworkPalette(int id, String serializedName, String displayName, int[] colors) {
        this.id = id;
        this.serializedName = serializedName;
        this.displayName = displayName;
        this.colors = colors;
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

    public int[] getColors() {
        return colors;
    }

    public int primaryColor() {
        return colors[0];
    }

    public int secondaryColor() {
        return colors[Math.min(1, colors.length - 1)];
    }

    public int pick(int index) {
        return colors[Math.floorMod(index, colors.length)];
    }

    public FireworkPalette next() {
        FireworkPalette[] vals = values();
        return vals[(ordinal() + 1) % vals.length];
    }
}
