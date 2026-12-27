package com.springfestival;

import com.springfestival.couplet.CoupletData;
import com.springfestival.couplet.CoupletInk;
import com.springfestival.couplet.CoupletPresets;
import com.springfestival.couplet.CoupletStyle;
import com.springfestival.couplet.CoupletType;
import com.springfestival.firework.FireworkPalette;
import com.springfestival.firework.FireworkPattern;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CoupletAndFireworkTest {

    @Test
    void testCoupletSanitizeAndDefaults() {
        assertEquals("爆竹声中一岁除", CoupletData.sanitizeText(null, CoupletType.UPPER));
        assertEquals("万象更新", CoupletData.sanitizeText("   \n\r  ", CoupletType.HORIZONTAL));
        assertEquals("福", CoupletData.sanitizeText("福寿安康", CoupletType.FU));

        String longUpper = "一二三四五六七八九十甲乙丙";
        String sanitized = CoupletData.sanitizeText(longUpper, CoupletType.UPPER);
        assertEquals(CoupletType.UPPER.getMaxLength(), sanitized.codePointCount(0, sanitized.length()));

        CoupletData vertical = CoupletData.sanitized("春风得意", CoupletType.UPPER, CoupletStyle.RED_GOLD, CoupletInk.GOLD, true, true);
        assertFalse(vertical.inverted(), "Non-FU couplets must not store inverted=true");

        CoupletData fu = CoupletData.sanitized("春", CoupletType.FU, CoupletStyle.BROCADE, CoupletInk.BLACK, true, false);
        assertTrue(fu.inverted());
        assertArrayEquals(new String[]{"春"}, fu.splitCodePoints());
    }

    @Test
    void testPresetsFitConstraints() {
        assertTrue(CoupletPresets.ALL.size() >= 20);
        for (CoupletPresets.Preset preset : CoupletPresets.ALL) {
            assertFalse(preset.upper().isBlank());
            assertFalse(preset.lower().isBlank());
            assertFalse(preset.horizontal().isBlank());
            assertTrue(preset.upper().codePointCount(0, preset.upper().length()) <= CoupletType.UPPER.getMaxLength());
            assertTrue(preset.lower().codePointCount(0, preset.lower().length()) <= CoupletType.LOWER.getMaxLength());
            assertTrue(preset.horizontal().codePointCount(0, preset.horizontal().length()) <= CoupletType.HORIZONTAL.getMaxLength());
            assertEquals(preset.upper().length(), preset.lower().length(),
                    "Upper and lower couplets should match in length: " + preset.upper() + " / " + preset.lower());
        }
        assertFalse(CoupletPresets.FU_CHARS.isEmpty());
    }

    @Test
    void testFireworkEnumsAndFuBitmap() {
        for (FireworkPalette palette : FireworkPalette.values()) {
            assertSame(palette, FireworkPalette.BY_ID.apply(palette.getId()));
            assertTrue(palette.getColors().length >= 3);
            for (int argb : palette.getColors()) {
                assertEquals(0xFF, (argb >>> 24) & 0xFF, "Palette color should be fully opaque: " + palette);
            }
        }
        for (FireworkPattern pattern : FireworkPattern.values()) {
            assertSame(pattern, FireworkPattern.BY_ID.apply(pattern.getId()));
        }
        int width = FireworkPattern.FU_BITMAP[0].length();
        assertTrue(FireworkPattern.FU_BITMAP.length >= 11);
        for (String row : FireworkPattern.FU_BITMAP) {
            assertEquals(width, row.length(), "FU bitmap rows must have equal width");
        }
    }

    @Test
    void testCoupletEnumsRoundTrip() {
        for (CoupletType t : CoupletType.values()) {
            assertSame(t, CoupletType.BY_ID.apply(t.getId()));
        }
        for (CoupletStyle s : CoupletStyle.values()) {
            assertSame(s, CoupletStyle.BY_ID.apply(s.getId()));
        }
        for (CoupletInk ink : CoupletInk.values()) {
            assertSame(ink, CoupletInk.BY_ID.apply(ink.getId()));
        }
    }
}
