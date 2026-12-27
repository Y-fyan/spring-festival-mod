package com.springfestival.couplet;

import java.util.List;

public final class CoupletPresets {
    public record Preset(String upper, String lower, String horizontal) {}

    public static final List<Preset> ALL = List.of(
            new Preset("爆竹声中一岁除", "春风送暖入屠苏", "万象更新"),
            new Preset("天增岁月人增寿", "春满乾坤福满门", "福满人间"),
            new Preset("千门万户曈曈日", "总把新桃换旧符", "辞旧迎新"),
            new Preset("岁岁平安多福寿", "年年有余庆丰登", "吉星高照"),
            new Preset("一帆风顺年年好", "万事如意步步高", "心想事成"),
            new Preset("和气生财兴百业", "春风得意展宏图", "大吉大利"),
            new Preset("财源广进千家喜", "福寿康宁万事兴", "五福临门"),
            new Preset("瑞雪纷飞迎岁至", "梅花绽放报春来", "春回大地"),
            new Preset("喜居宝地千年旺", "福照家门万事兴", "喜迎新春"),
            new Preset("迎新春事事如意", "接鸿福步步高升", "好运连连"),
            new Preset("春风吹暖神州地", "紫气东来幸福家", "紫气东来"),
            new Preset("四季平安福满堂", "八方进宝喜盈门", "四季平安"),
            new Preset("丹凤呈祥龙献瑞", "红桃贺岁杏迎春", "吉祥如意"),
            new Preset("家和万事皆如意", "人顺千秋永平安", "阖家欢乐"),
            new Preset("红灯高挂迎新岁", "爆竹齐鸣贺丰年", "欢度佳节"),
            new Preset("百福临门常有余", "祥云绕户永平安", "迎春接福"),
            new Preset("日丽风和绣宇宙", "春光明媚暖人间", "欣欣向荣"),
            new Preset("画堂春暖祥云集", "玉树花开喜气浓", "恭贺新禧"),
            // Minecraft themed Easter-egg couplets!
            new Preset("红石通达连千里", "钻石满仓庆丰年", "存档永固"),
            new Preset("末影珍珠迎春到", "苦力怕也送福来", "岁岁平安"),
            new Preset("铁镐凿开黄金梦", "火把照亮团圆路", "炉火长明"),
            new Preset("下界不惧风霜雪", "主世同欢烟火年", "方块大吉")
    );

    public static final List<String> FU_CHARS = List.of(
            "福", "春", "财", "吉", "喜", "安", "禄", "寿", "康", "旺", "顺", "发"
    );

    private CoupletPresets() {}

    public static Preset get(int index) {
        int i = Math.floorMod(index, ALL.size());
        return ALL.get(i);
    }
}
