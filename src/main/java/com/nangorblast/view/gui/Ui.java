package com.nangorblast.view.gui;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.io.IOException;
import java.io.InputStream;

/** Sistem visual GUI: palet, font, panel logam berbingkai perunggu, slot cekung, tombol, dan teks. */
final class Ui {
    // ---------------- warna (sama dengan referensi) ----------------
    static final Color VOID = new Color(0x120C10);
    static final Color PLATE = new Color(0x2B2229);
    static final Color PLATE_HI = new Color(0x40343C);
    static final Color PLATE_LO = new Color(0x1A1317);
    static final Color RIM = new Color(0x8E6128);
    static final Color RIM_HI = new Color(0xD9A441);
    static final Color RIVET = new Color(0x6E5A4E);
    static final Color INSET = new Color(0x150F13);
    static final Color OUTLINE = new Color(0x0B0709);
    static final Color EMBER = new Color(0xE8691E);
    static final Color EMBER_DK = new Color(0x9C3A12);
    static final Color EMBER_HI = new Color(0xFFB347);
    static final Color GOLD = new Color(0xFFD257);
    static final Color DANGER = new Color(0xE5442F);
    static final Color HAZARD = new Color(0xF2C230);
    static final Color COOL = new Color(0x6FB7FF);
    static final Color TEXT = new Color(0xF3E6CF);
    static final Color TEXT_DIM = new Color(0xB8A690);

    // ---------------- ukuran ----------------
    /** Satu "pixel UI" = 2 px, sejajar dengan sprite yang diperbesar 2x. */
    static final int PX = 2;
    static final int CUT = 4;

    // ---------------- font ----------------
    private static final Font PIXEL_BOLD = load("PixelifySans-Bold.ttf", Font.SANS_SERIF, Font.BOLD);
    private static final Font BODY = load("AtkinsonHyperlegible-Regular.ttf", Font.SANS_SERIF, Font.PLAIN);
    private static final Font BODY_BOLD = load("AtkinsonHyperlegible-Bold.ttf", Font.SANS_SERIF, Font.BOLD);

    private Ui() { }

    /** Judul, tombol, label, angka. */
    static Font display(float size) {
        return PIXEL_BOLD.deriveFont(size);
    }

    /** Kalimat (petunjuk, keterangan). */
    static Font body(float size) {
        return BODY.deriveFont(size);
    }

    static Font bodyBold(float size) {
        return BODY_BOLD.deriveFont(size);
    }

    private static Font load(String file, String fallback, int style) {
        try (InputStream in = Ui.class.getResourceAsStream("/fonts/" + file)) {
            if (in != null) {
                return Font.createFont(Font.TRUETYPE_FONT, in);
            }
        } catch (IOException | FontFormatException e) {
            // jatuh ke font bawaan Java di bawah
        }
        return new Font(fallback, style, 12);
    }

    // ---------------- bentuk dasar ----------------

    /** Persegi dengan sudut terpotong sebesar c. */
    static Polygon chamfer(int x, int y, int w, int h, int c) {
        return new Polygon(
                new int[] {x + c, x + w - c, x + w, x + w, x + w - c, x + c, x, x},
                new int[] {y, y, y + c, y + h - c, y + h, y + h, y + h - c, y + c}, 8);
    }

    private static void pixelMode(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
    }

    /** Plat besi berbingkai perunggu dengan paku keling di empat sudut: panel utama. */
    static void plate(Graphics2D g, int x, int y, int w, int h) {
        Graphics2D p = (Graphics2D) g.create();
        try {
            pixelMode(p);
            p.setColor(OUTLINE);
            p.fill(chamfer(x - PX, y - PX, w + 2 * PX, h + 2 * PX, CUT + PX));   // garis luar gelap
            p.setColor(RIM);
            p.fill(chamfer(x, y, w, h, CUT));                                    // bingkai perunggu
            p.setColor(RIM_HI);
            p.fillRect(x + CUT, y, w - 2 * CUT, PX);                             // kilau bingkai atas
            p.setColor(PLATE);
            p.fill(chamfer(x + 2 * PX, y + 2 * PX, w - 4 * PX, h - 4 * PX, CUT)); // permukaan plat
            rivet(p, x + 4 * PX, y + 4 * PX);
            rivet(p, x + w - 6 * PX, y + 4 * PX);
            rivet(p, x + 4 * PX, y + h - 6 * PX);
            rivet(p, x + w - 6 * PX, y + h - 6 * PX);
        } finally {
            p.dispose();
        }
    }

    /** Paku keling kecil. */
    static void rivet(Graphics2D g, int x, int y) {
        g.setColor(RIVET);
        g.fillRect(x, y, 2 * PX, PX);
        g.setColor(RIM_HI);
        g.fillRect(x, y, PX, PX);
    }

    /** Slot cekung untuk angka (HUD, skor akhir). */
    static void inset(Graphics2D g, int x, int y, int w, int h) {
        Graphics2D p = (Graphics2D) g.create();
        try {
            pixelMode(p);
            p.setColor(INSET);
            p.fill(chamfer(x, y, w, h, PX * 2));
            p.setColor(OUTLINE);
            p.fillRect(x + PX * 2, y, w - PX * 4, PX);          // bayangan dalam atas
            p.setColor(PLATE_HI);
            p.fillRect(x + PX * 2, y + h - PX, w - PX * 4, PX); // tepi bawah terkena cahaya
        } finally {
            p.dispose();
        }
    }

    /** Keadaan tombol: FOCUSED = yang akan dijalankan Enter (warna bara). */
    enum State { NORMAL, FOCUSED }

    static void button(Graphics2D g, Rectangle r, State state) {
        Graphics2D p = (Graphics2D) g.create();
        try {
            pixelMode(p);
            boolean focused = state == State.FOCUSED;
            Color face = focused ? EMBER : PLATE_HI;
            Color top = focused ? EMBER_HI : new Color(0x55474F);
            Color rim = focused ? EMBER_DK : RIM;
            p.setColor(OUTLINE);
            p.fill(chamfer(r.x - PX, r.y - PX, r.width + 2 * PX, r.height + 2 * PX, CUT + PX));
            p.setColor(rim);
            p.fill(chamfer(r.x, r.y, r.width, r.height, CUT));
            p.setColor(face);
            p.fill(chamfer(r.x + PX, r.y + PX, r.width - 2 * PX, r.height - 3 * PX, CUT - PX));
            p.setColor(top);
            p.fillRect(r.x + CUT, r.y + PX, r.width - 2 * CUT, PX);   // kilau atas
        } finally {
            p.dispose();
        }
    }

    // ---------------- teks ----------------

    /**
     * Teks dengan garis tepi gelap supaya terbaca di atas lukisan.
     * outline=false: cukup bayangan tipis (untuk teks di atas panel polos).
     */
    static void text(Graphics2D g, String s, int x, int baseline, Color c, boolean outline) {
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        if (outline) {
            g.setColor(OUTLINE);
            for (int dx = -PX; dx <= PX; dx += PX) {
                for (int dy = -PX; dy <= 2 * PX; dy += PX) {
                    if (dx != 0 || dy != 0) {
                        g.drawString(s, x + dx, baseline + dy);   // teks gelap bergeser ke sekeliling
                    }
                }
            }
        } else {
            g.setColor(new Color(0, 0, 0, 150));
            g.drawString(s, x, baseline + PX);
        }
        g.setColor(c);
        g.drawString(s, x, baseline);                              // teks utama di atasnya
    }

    static void textCentered(Graphics2D g, String s, int cx, int baseline, Color c, boolean outline) {
        int w = g.getFontMetrics().stringWidth(s);
        text(g, s, cx - w / 2, baseline, c, outline);
    }

    static void textRight(Graphics2D g, String s, int right, int baseline, Color c, boolean outline) {
    int w = g.getFontMetrics().stringWidth(s);
    text(g, s, right - w, baseline, c, outline);
    }

    /** Detik -> "m:ss". */
    static String clock(int seconds) {
        int s = Math.max(0, seconds);
        int sec = s % 60;
        return (s / 60) + (sec < 10 ? ":0" : ":") + sec;
    }

    /** Bar bersegmen: satu segmen = satu nilai (misalnya HP Hades). */
    static void segments(Graphics2D g, int x, int y, int w, int h, int value, int max, Color fill) {
        Graphics2D p = (Graphics2D) g.create();
        try {
            pixelMode(p);
            p.setColor(OUTLINE);
            p.fillRect(x, y, w, h);
            int gap = PX;
            int segW = (w - 2 * PX - (max - 1) * gap) / max;
            int sx = x + PX + (w - 2 * PX - (segW * max + gap * (max - 1))) / 2;
            for (int i = 0; i < max; i++) {
                boolean on = i < value;
                p.setColor(on ? fill : INSET);
                p.fillRect(sx, y + PX, segW, h - 2 * PX);
                if (on) {
                    p.setColor(fill.brighter());
                    p.fillRect(sx, y + PX, segW, PX);
                }
                sx += segW + gap;
            }
        } finally {
            p.dispose();
        }
    }

    /** Memecah teks menjadi beberapa baris agar tidak lebih lebar dari width. */
    static java.util.List<String> wrap(Graphics2D g, String s, int width) {
        java.util.List<String> lines = new java.util.ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : s.split(" ")) {
            String test = line.length() == 0 ? word : line + " " + word;
            if (g.getFontMetrics().stringWidth(test) > width && line.length() > 0) {
                lines.add(line.toString());          // baris penuh: simpan, mulai baris baru
                line = new StringBuilder(word);
            } else {
                line = new StringBuilder(test);      // masih muat: tambahkan kata
            }
        }
        if (line.length() > 0) {
            lines.add(line.toString());
        }
        return lines;
    }

    /** Panah pixel ke kanan: penanda pilihan aktif. */
    static void pointer(Graphics2D g, int x, int cy, Color c) {
        Graphics2D p = (Graphics2D) g.create();
        try {
            pixelMode(p);
            p.setColor(OUTLINE);
            for (int i = 0; i < 6; i++) {
                int len = 12 - i * 2;
                p.fillRect(x + i * 2 - 2, cy - len / 2 - 2, 4, len + 4);
            }
            p.setColor(c);
            for (int i = 0; i < 5; i++) {
                int len = 10 - i * 2;
                p.fillRect(x + i * 2, cy - len / 2, 2, len);
            }
        } finally {
            p.dispose();
        }
    }

    /**
     * Keycap: kotak kecil berisi nama tombol keyboard. "UP" dan "DOWN" digambar sebagai
     * segitiga karena font pixel tidak punya simbol panah. Mengembalikan lebar keycap.
     */
    static int keycap(Graphics2D g, int x, int centerY, String key, boolean onEmber) {
        Graphics2D p = (Graphics2D) g.create();
        try {
            boolean arrow = key.equals("UP") || key.equals("DOWN");
            p.setFont(display(13f));
            int w = arrow ? 24 : Math.max(24, p.getFontMetrics().stringWidth(key) + 12);
            int h = 22;
            int y = centerY - h / 2;
            pixelMode(p);
            p.setColor(OUTLINE);
            p.fillRect(x, y, w, h);
            p.setColor(onEmber ? EMBER_DK : new Color(0x55474F));
            p.fillRect(x + PX, y + PX, w - 2 * PX, h - 2 * PX);
            p.setColor(onEmber ? EMBER_HI : TEXT_DIM);
            p.fillRect(x + PX, y + PX, w - 2 * PX, PX);
            p.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            p.setColor(TEXT);
            if (arrow) {
                int cx = x + w / 2;
                int cy = y + h / 2;
                int dir = key.equals("UP") ? -1 : 1;           // ujung segitiga ke atas atau ke bawah
                p.fillPolygon(new int[] {cx - 5, cx + 5, cx},
                        new int[] {cy - 2 * dir, cy - 2 * dir, cy + 4 * dir}, 3);
            } else {
                p.drawString(key, x + (w - p.getFontMetrics().stringWidth(key)) / 2, y + 16);
            }
            return w;
        } finally {
            p.dispose();
        }
    }
}