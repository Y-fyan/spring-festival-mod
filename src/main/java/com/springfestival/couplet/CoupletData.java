package com.springfestival.couplet;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record CoupletData(
        String text,
        CoupletType type,
        CoupletStyle style,
        CoupletInk ink,
        boolean inverted,
        boolean wideOrTall
) {
    public static final int MAX_RAW_CHARS = 12;

    public static final CoupletData DEFAULT_UPPER = new CoupletData("爆竹声中一岁除", CoupletType.UPPER, CoupletStyle.RED_GOLD, CoupletInk.GOLD, false, true);
    public static final CoupletData DEFAULT_LOWER = new CoupletData("春风送暖入屠苏", CoupletType.LOWER, CoupletStyle.RED_GOLD, CoupletInk.GOLD, false, true);
    public static final CoupletData DEFAULT_HORIZONTAL = new CoupletData("万象更新", CoupletType.HORIZONTAL, CoupletStyle.RED_GOLD, CoupletInk.GOLD, false, false);
    public static final CoupletData DEFAULT_FU = new CoupletData("福", CoupletType.FU, CoupletStyle.RED_GOLD, CoupletInk.GOLD, false, false);

    public static final Codec<CoupletData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf("text").forGetter(CoupletData::text),
            CoupletType.CODEC.fieldOf("type").forGetter(CoupletData::type),
            CoupletStyle.CODEC.fieldOf("style").forGetter(CoupletData::style),
            CoupletInk.CODEC.fieldOf("ink").forGetter(CoupletData::ink),
            Codec.BOOL.optionalFieldOf("inverted", false).forGetter(CoupletData::inverted),
            Codec.BOOL.optionalFieldOf("wide_or_tall", true).forGetter(CoupletData::wideOrTall)
    ).apply(instance, CoupletData::new));

    public static final StreamCodec<ByteBuf, CoupletData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.stringUtf8(64), CoupletData::text,
            CoupletType.STREAM_CODEC, CoupletData::type,
            CoupletStyle.STREAM_CODEC, CoupletData::style,
            CoupletInk.STREAM_CODEC, CoupletData::ink,
            ByteBufCodecs.BOOL, CoupletData::inverted,
            ByteBufCodecs.BOOL, CoupletData::wideOrTall,
            CoupletData::new
    );

    public static String sanitizeText(String raw, CoupletType type) {
        if (raw == null) {
            return defaultFor(type).text();
        }
        String trimmed = raw.replace("\r", "").replace("\n", "").trim();
        if (trimmed.isEmpty()) {
            return defaultFor(type).text();
        }
        int maxCp = type.getMaxLength();
        int cpCount = trimmed.codePointCount(0, trimmed.length());
        if (cpCount <= maxCp) {
            return trimmed;
        }
        int endIndex = trimmed.offsetByCodePoints(0, maxCp);
        return trimmed.substring(0, endIndex);
    }

    public static CoupletData sanitized(String text, CoupletType type, CoupletStyle style, CoupletInk ink, boolean inverted, boolean wideOrTall) {
        return new CoupletData(
                sanitizeText(text, type),
                type,
                style,
                ink,
                type == CoupletType.FU && inverted,
                wideOrTall
        );
    }

    public static CoupletData defaultFor(CoupletType type) {
        return switch (type) {
            case UPPER -> DEFAULT_UPPER;
            case LOWER -> DEFAULT_LOWER;
            case HORIZONTAL -> DEFAULT_HORIZONTAL;
            case FU -> DEFAULT_FU;
        };
    }

    public CoupletData withInverted(boolean newInverted) {
        return new CoupletData(text, type, style, ink, newInverted, wideOrTall);
    }

    public CoupletData withWideOrTall(boolean newWideOrTall) {
        return new CoupletData(text, type, style, ink, inverted, newWideOrTall);
    }

    public String[] splitCodePoints() {
        int count = text.codePointCount(0, text.length());
        String[] result = new String[count];
        int offset = 0;
        for (int i = 0; i < count; i++) {
            int cp = text.codePointAt(offset);
            int charLen = Character.charCount(cp);
            result[i] = text.substring(offset, offset + charLen);
            offset += charLen;
        }
        return result;
    }
}
