package com.springfestival.firework;

import java.util.Map;

/** Crisp 5x7 pixel font for aerial sky firework countdown numbers and year display. */
public final class CountdownDigits {
    public static final int WIDTH = 5;
    public static final int HEIGHT = 7;

    private static final Map<Character, String[]> GLYPHS = Map.ofEntries(
            Map.entry('0', new String[]{
                    ".###.",
                    "#...#",
                    "#..##",
                    "#.#.#",
                    "##..#",
                    "#...#",
                    ".###."
            }),
            Map.entry('1', new String[]{
                    "..#..",
                    ".##..",
                    "..#..",
                    "..#..",
                    "..#..",
                    "..#..",
                    ".###."
            }),
            Map.entry('2', new String[]{
                    ".###.",
                    "#...#",
                    "....#",
                    "..##.",
                    ".#...",
                    "#....",
                    "#####"
            }),
            Map.entry('3', new String[]{
                    ".###.",
                    "#...#",
                    "....#",
                    ".###.",
                    "....#",
                    "#...#",
                    ".###."
            }),
            Map.entry('4', new String[]{
                    "...#.",
                    "..##.",
                    ".#.#.",
                    "#..#.",
                    "#####",
                    "...#.",
                    "...#."
            }),
            Map.entry('5', new String[]{
                    "#####",
                    "#....",
                    "####.",
                    "....#",
                    "....#",
                    "#...#",
                    ".###."
            }),
            Map.entry('6', new String[]{
                    ".###.",
                    "#....",
                    "####.",
                    "#...#",
                    "#...#",
                    "#...#",
                    ".###."
            }),
            Map.entry('7', new String[]{
                    "#####",
                    "....#",
                    "...#.",
                    "..#..",
                    ".#...",
                    ".#...",
                    ".#..."
            }),
            Map.entry('8', new String[]{
                    ".###.",
                    "#...#",
                    "#...#",
                    ".###.",
                    "#...#",
                    "#...#",
                    ".###."
            }),
            Map.entry('9', new String[]{
                    ".###.",
                    "#...#",
                    "#...#",
                    ".####",
                    "....#",
                    "...#.",
                    ".##.."
            })
    );

    private CountdownDigits() {}

    public static String[] glyph(char ch) {
        return GLYPHS.get(ch);
    }

    public static boolean isSupported(char ch) {
        return GLYPHS.containsKey(ch);
    }
}
