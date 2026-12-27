package com.springfestival.firework;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;

import java.util.function.IntFunction;

public enum FireworkPattern implements StringRepresentable {
    PEONY(0, "peony", "红金牡丹"),
    WILLOW(1, "willow", "垂落金柳"),
    DOUBLE_RING(2, "double_ring", "星河双环"),
    HEART(3, "heart", "祥云心形"),
    STAR(4, "star", "金星闪耀"),
    BROCADE(5, "brocade", "锦冠瀑布"),
    FU_BURST(6, "fu_burst", "福字礼花");

    public static final IntFunction<FireworkPattern> BY_ID = ByIdMap.continuous(FireworkPattern::getId, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
    public static final Codec<FireworkPattern> CODEC = StringRepresentable.fromEnum(FireworkPattern::values);
    public static final StreamCodec<ByteBuf, FireworkPattern> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, FireworkPattern::getId);

    /** 11x11 crisp bitmap for glowing sky "福" firework (matches verified mod logo). */
    public static final String[] FU_BITMAP = {
            ".##..######",
            "..#........",
            "####.#####.",
            "..#..#...#.",
            ".###.#####.",
            "#.#.#......",
            "..#..######",
            "..#..#.#..#",
            "..#..######",
            "..#..#.#..#",
            "..#..######"
    };

    private final int id;
    private final String serializedName;
    private final String displayName;

    FireworkPattern(int id, String serializedName, String displayName) {
        this.id = id;
        this.serializedName = serializedName;
        this.displayName = displayName;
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

    public FireworkPattern next() {
        FireworkPattern[] vals = values();
        return vals[(ordinal() + 1) % vals.length];
    }
}
