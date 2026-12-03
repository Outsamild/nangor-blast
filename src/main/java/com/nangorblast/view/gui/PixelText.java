package com.nangorblast.view.gui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.Locale;
import java.util.Map;

/**
 * Huruf & angka pixel 5x7 buatan sendiri untuk angka dan label pendek (timer, skor, statistik HUD,
 * keycap, teks skor melayang). Dibuat karena angka pada font yang tersedia kurang jelas
 * (misalnya "4" Silkscreen terbaca seperti "Ч"; "5" Pixelify mirip "S").
 *
 * Aturan bentuk: 4 tertutup, 0 bergaris miring (beda dengan O), 1 berkaki (beda dengan I),
 * 5 atas datar (beda dengan S), 8 dua lingkaran (beda dengan B). Satu pixel huruf = {@code scale}
 * pixel logis; pada skala 2 satu pixel huruf sama besar dengan satu pixel sprite.
 * Huruf kecil digambar sebagai huruf besar; karakter yang tidak dikenal menjadi spasi.
 */
final class PixelText {
    static final int ROWS = 7;

    private static final Map<Character, String[]> GLYPHS = Map.ofEntries(
            Map.entry('0', new String[] {".###.", "#...#", "#..##", "#.#.#", "##..#", "#...#", ".###."}),
            Map.entry('1', new String[] {"..#..", ".##..", "..#..", "..#..", "..#..", "..#..", ".###."}),
            Map.entry('2', new String[] {".###.", "#...#", "....#", "...#.", "..#..", ".#...", "#####"}),
            Map.entry('3', new String[] {"####.", "....#", "....#", ".###.", "....#", "....#", "####."}),
            Map.entry('4', new String[] {"...#.", "..##.", ".#.#.", "#..#.", "#####", "...#.", "...#."}),
            Map.entry('5', new String[] {"#####", "#....", "####.", "....#", "....#", "#...#", ".###."}),
            Map.entry('6', new String[] {"..##.", ".#...", "#....", "####.", "#...#", "#...#", ".###."}),
            Map.entry('7', new String[] {"#####", "....#", "...#.", "..#..", ".#...", ".#...", ".#..."}),
            Map.entry('8', new String[] {".###.", "#...#", "#...#", ".###.", "#...#", "#...#", ".###."}),
            Map.entry('9', new String[] {".###.", "#...#", "#...#", ".####", "....#", "...#.", ".##.."}),
            Map.entry('A', new String[] {".###.", "#...#", "#...#", "#####", "#...#", "#...#", "#...#"}),
            Map.entry('B', new String[] {"####.", "#...#", "#...#", "####.", "#...#", "#...#", "####."}),
            Map.entry('C', new String[] {".###.", "#...#", "#....", "#....", "#....", "#...#", ".###."}),
            Map.entry('D', new String[] {"####.", "#...#", "#...#", "#...#", "#...#", "#...#", "####."}),
            Map.entry('E', new String[] {"#####", "#....", "#....", "####.", "#....", "#....", "#####"}),
            Map.entry('F', new String[] {"#####", "#....", "#....", "####.", "#....", "#....", "#...."}),
            Map.entry('G', new String[] {".###.", "#...#", "#....", "#.###", "#...#", "#...#", ".####"}),
            Map.entry('H', new String[] {"#...#", "#...#", "#...#", "#####", "#...#", "#...#", "#...#"}),
            Map.entry('I', new String[] {"###", ".#.", ".#.", ".#.", ".#.", ".#.", "###"}),
            Map.entry('J', new String[] {"..###", "...#.", "...#.", "...#.", "...#.", "#..#.", ".##.."}),
            Map.entry('K', new String[] {"#...#", "#..#.", "#.#..", "##...", "#.#..", "#..#.", "#...#"}),
            Map.entry('L', new String[] {"#....", "#....", "#....", "#....", "#....", "#....", "#####"}),
            Map.entry('M', new String[] {"#...#", "##.##", "#.#.#", "#.#.#", "#...#", "#...#", "#...#"}),
            Map.entry('N', new String[] {"#...#", "##..#", "#.#.#", "#..##", "#...#", "#...#", "#...#"}),
            Map.entry('O', new String[] {".###.", "#...#", "#...#", "#...#", "#...#", "#...#", ".###."}),
            Map.entry('P', new String[] {"####.", "#...#", "#...#", "####.", "#....", "#....", "#...."}),
            Map.entry('Q', new String[] {".###.", "#...#", "#...#", "#...#", "#.#.#", "#..#.", ".##.#"}),
            Map.entry('R', new String[] {"####.", "#...#", "#...#", "####.", "#.#..", "#..#.", "#...#"}),
            Map.entry('S', new String[] {".###.", "#...#", "#....", ".###.", "....#", "#...#", ".###."}),
            Map.entry('T', new String[] {"#####", "..#..", "..#..", "..#..", "..#..", "..#..", "..#.."}),
            Map.entry('U', new String[] {"#...#", "#...#", "#...#", "#...#", "#...#", "#...#", ".###."}),
            Map.entry('V', new String[] {"#...#", "#...#", "#...#", "#...#", "#...#", ".#.#.", "..#.."}),
            Map.entry('W', new String[] {"#...#", "#...#", "#...#", "#.#.#", "#.#.#", "##.##", "#...#"}),
            Map.entry('X', new String[] {"#...#", "#...#", ".#.#.", "..#..", ".#.#.", "#...#", "#...#"}),
            Map.entry('Y', new String[] {"#...#", "#...#", ".#.#.", "..#..", "..#..", "..#..", "..#.."}),
            Map.entry('Z', new String[] {"#####", "....#", "...#.", "..#..", ".#...", "#....", "#####"}),
            Map.entry(':', new String[] {".", "#", ".", ".", ".", "#", "."}),
            Map.entry('/', new String[] {"....#", "....#", "...#.", "..#..", ".#...", "#....", "#...."}),
            Map.entry('+', new String[] {".....", "..#..", "..#..", "#####", "..#..", "..#..", "....."}),
            Map.entry('-', new String[] {"....", "....", "....", "####", "....", "....", "...."}),
            Map.entry('%', new String[] {"##..#", "##..#", "...#.", "..#..", ".#...", "#..##", "#..##"}),
            Map.entry('!', new String[] {"#", "#", "#", "#", "#", ".", "#"}),
            Map.entry('.', new String[] {".", ".", ".", ".", ".", ".", "#"}),
            Map.entry(' ', new String[] {"...", "...", "...", "...", "...", "...", "..."}));

    private PixelText() { }

    private static String[] glyph(char c) {
        String[] g = GLYPHS.get(Character.toUpperCase(c));
        return g != null ? g : GLYPHS.get(' ');
    }

    /** Lebar teks dalam pixel logis (spasi antar-huruf 1 pixel huruf). */
    static int width(String s, int scale) {
        int w = 0;
        for (int i = 0; i < s.length(); i++) {
            w += (glyph(s.charAt(i))[0].length() + (i < s.length() - 1 ? 1 : 0)) * scale;   // lebar huruf + 1 kolom jarak, dikali skala
        }
        return w;
    }

    static int height(int scale) {
        return ROWS * scale;
    }

    /**
     * Gambar teks dengan sudut kiri-atas di (x, y).
     *
     * @param outline true: garis tepi gelap penuh (di atas gambar/papan); false: bayangan bawah-kanan saja
     */
    static void draw(Graphics2D g, String s, int x, int y, int scale, Color color, boolean outline) {
        String text = s.toUpperCase(Locale.ROOT);
        g.setColor(Ui.OUTLINE);
        if (outline) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dx = -1; dx <= 1; dx++) {
                    if (dx != 0 || dy != 0) {
                        paint(g, text, x + dx * scale, y + dy * scale, scale);
                    }
                }
            }
        } else {
            paint(g, text, x + scale / 2 + 1, y + scale / 2 + 1, scale);
        }
        g.setColor(color);
        paint(g, text, x, y, scale);
    }

    static void drawRight(Graphics2D g, String s, int right, int y, int scale, Color color, boolean outline) {
        draw(g, s, right - width(s, scale), y, scale, color, outline);
    }

    static void drawCentered(Graphics2D g, String s, int cx, int y, int scale, Color color, boolean outline) {
        draw(g, s, cx - width(s, scale) / 2, y, scale, color, outline);
    }

    private static void paint(Graphics2D g, String s, int x, int y, int scale) {
        int cx = x;
        for (int i = 0; i < s.length(); i++) {
            String[] gl = glyph(s.charAt(i));
            for (int r = 0; r < gl.length; r++) {
                String row = gl[r];
                int c = 0;
                while (c < row.length()) {
                    if (row.charAt(c) != '#') {          // titik '.' = kosong, lewati
                        c++;
                        continue;
                    }
                    int start = c;
                    while (c < row.length() && row.charAt(c) == '#') {
                        c++;
                    }
                    g.fillRect(cx + start * scale, y + r * scale, (c - start) * scale, scale);   // baris ke-r
                }
            }
            cx += (gl[0].length() + 1) * scale;          // geser ke huruf berikutnya (+ jarak 1 kolom)
        }
    }

}