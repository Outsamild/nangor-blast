package com.nangorblast.view.gui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Locale;

import com.nangorblast.model.common.GameConstants;
import com.nangorblast.model.enemy.EnemyConstants;

/**
 * Layar How to Play (F09.1.1: tujuan permainan dan daftar kontrol), versi GUI. Isinya sama
 * dengan teks How to Play di CLI, tetapi disusun agar mudah dipindai: tujuan, kontrol per pemain
 * dengan keycap, lalu bomb, bahaya Red Mountain, dan Power-Up dengan sprite aslinya.
 */
final class HowToPanel extends ScaledPanel {
    private static final int M = 32;               // margin plat
    private static final int COL_GAP = 24;

    private final SpriteSheet sprites;

    HowToPanel(SpriteSheet sprites) {
        super(SwingView.WIDTH, SwingView.HEIGHT);
        this.sprites = sprites;
    }

    @Override
    protected void paintLogical(Graphics2D g) {
        int w = logicalWidth();
        int h = logicalHeight();
        MenuPanel.paintBackground(g, sprites.raw("menu_background"), w, h);    // pakai ulang latar dari MenuPanel
        g.setColor(new Color(18, 12, 16, 150));
        g.fillRect(0, 0, w, h);

        int px = M;
        int py = 20;
        int pw = w - 2 * M;
        int ph = h - 40;
        Ui.plate(g, px, py, pw, ph);                                 // plat logam besar
        int x = px + 28;
        int inner = pw - 56;

        // ---- judul + cara kembali ----
        g.setFont(Ui.display(34f));
        Ui.text(g, "HOW TO PLAY", x, py + 50, Ui.TEXT, false);
        g.setFont(Ui.bodyBold(14f));
        String back = "tombol apa saja: kembali ke menu";
        Ui.text(g, back, px + pw - 28 - g.getFontMetrics().stringWidth(back), py + 43, Ui.TEXT_DIM, false);

        // ---- tujuan ----
        int y = py + 70;
        Ui.inset(g, x, y, inner, 56);
        g.drawImage(sprites.raw("enemy_patrol"), x + 10, y + 12, 32, 32, null);
        g.drawImage(sprites.raw("boss_hades"), x + 44, y + 10, 36, 36, null);
        Ui.pointer(g, x + 88, y + 28, Ui.EMBER_HI);
        g.drawImage(sprites.raw("exit"), x + 104, y + 12, 32, 32, null);
        g.setFont(Ui.bodyBold(16f));
        Ui.text(g, "Kalahkan 5 musuh dan Hades, lalu masuk pintu keluar (X)", x + 152, y + 24, Ui.TEXT, false);
        g.setFont(Ui.body(15f));
        Ui.text(g, "sebelum waktu 5 menit habis. Nyawa awal " + GameConstants.START_LIVES + ".",
                x + 152, y + 45, Ui.TEXT_DIM, false);

        // ---- kontrol dua kolom ----
        int colW = (inner - COL_GAP) / 2;
        int c2 = x + colW + COL_GAP;
        y += 80;
        heading(g, "KONTROL DEEPER", x, y, Ui.COOL);
        heading(g, "KONTROL DEEPER 2 (MULTIPLAYER)", c2, y, Ui.GOLD);
        int ry = y + 26;
        row(g, x, ry, new String[] {"W", "A", "S", "D"}, "Bergerak");
        row(g, c2, ry, new String[] {"UP", "DOWN", "<", ">"}, "Bergerak");
        ry += 30;
        row(g, x, ry, new String[] {"B"}, "Pasang bomb");
        row(g, c2, ry, new String[] {"L"}, "Pasang bomb");          // tombol bomb pemain 2 (lihat GameInput.keys)
        ry += 30;
        row(g, x, ry, new String[] {"N", "E", "R"}, "Pilih Normal / Pumped / Remote");
        row(g, c2, ry, new String[] {"I", "O", "U"}, "Pilih Normal / Pumped / Remote");
        ry += 30;
        row(g, x, ry, new String[] {"Q"}, "Ledakkan Remote Bomb");
        row(g, c2, ry, new String[] {"J"}, "Ledakkan Remote Bomb");
        ry += 34;
        g.setColor(Ui.PLATE_LO);
        g.fillRect(x, ry - 14, inner, 2);
        row(g, x, ry + 2, new String[] {"P", "ESC"}, "Pause  (R restart, M menu)");
        g.setFont(Ui.body(15f));
        Ui.text(g, "Jalan ke arah bomb untuk menendangnya.", c2, ry + 7, Ui.TEXT, false);

        // ---- bomb & bahaya Red Mountain ----
        y = ry + 52;
        heading(g, "BOMB", x, y, Ui.EMBER_HI);
        heading(g, "BAHAYA RED MOUNTAIN", c2, y, Ui.EMBER_HI);
        int iy = y + 14;
        item(g, sprites.raw("bomb_normal"), x, iy, colW, "Normal", "Meledak setelah 3 detik.");
        item(g, sprites.raw("bomb_pumped"), x, iy + 56, colW, "Pumped",
                "4,5 detik, jangkauan lebih jauh, menghancurkan Reinforced, 2 damage ke Hades.");
        item(g, sprites.raw("bomb_remote"), x, iy + 112, colW, "Remote",
                "Meledak saat Q ditekan. Perlu Remote Detonator (tersembunyi di satu block).");
        item(g, sprites.raw("lava_warning"), c2, iy, colW, "Lava",
                "Kuning = 1 detik lagi menyembur. Saat menyembur: -1 nyawa.");
        item(g, sprites.raw("boss_hades"), c2, iy + 56, colW, "Hades",
                "Menyerang hanya di arena " + EnemyConstants.BOSS_ARENA_RADIUS
                        + " tile (kotak kemerahan). Rentan sesaat setelah Heavy Punch / Spin.");
        item(g, sprites.raw("warning_tile"), c2, iy + 112, colW, "Tile !",
                "Akan diserang 1 detik lagi. Menyingkir!");

        // ---- power-up ----
        y = iy + 186;
        heading(g, "POWER-UP", x, y, Ui.EMBER_HI);
        String[][] pu = {{"pu_bomb_up", "Bomb Up", "+1 bomb"}, {"pu_fire_up", "Fire Up", "+1 jangkauan"},
            {"pu_speed_up", "Speed Up", "+50% laju"}, {"pu_remote", "Remote", "buka Remote"},
            {"pu_heart", "Heart", "+1 nyawa"}};
        int slot = inner / pu.length;
        for (int i = 0; i < pu.length; i++) {
            int ix = x + i * slot;
            g.drawImage(sprites.raw(pu[i][0]), ix, y + 12, 32, 32, null);
            g.setFont(Ui.display(15f));
            Ui.text(g, pu[i][1].toUpperCase(Locale.ROOT), ix + 40, y + 26, Ui.TEXT, false);
            g.setFont(Ui.body(13f));
            Ui.text(g, pu[i][2], ix + 40, y + 43, Ui.TEXT_DIM, false);
        }
    }

    private static void heading(Graphics2D g, String text, int x, int y, Color c) {
        g.setFont(Ui.display(17f));
        Ui.text(g, text, x, y, c, false);
    }

    /** Satu baris kontrol: deretan keycap lalu keterangan. */
    private static void row(Graphics2D g, int x, int cy, String[] keys, String label) {
        int cx = x;
        for (String k : keys) {
            cx += Ui.keycap(g, cx, cy, k, false) + 4;
        }
        g.setFont(Ui.body(15f));
        Ui.text(g, label, Math.max(cx + 8, x + 128), cy + 5, Ui.TEXT, false);
    }

    /** Ikon + nama + keterangan (maksimal 2 baris). */
    private static void item(Graphics2D g, BufferedImage img, int x, int y, int w, String name, String desc) {
        g.drawImage(img, x, y + 4, 32, 32, null);
        g.setFont(Ui.display(15f));
        Ui.text(g, name.toUpperCase(Locale.ROOT), x + 42, y + 17, Ui.TEXT, false);
        g.setFont(Ui.body(13f));
        List<String> lines = Ui.wrap(g, desc, w - 42);
        int ly = y + 33;
        for (int i = 0; i < lines.size() && i < 2; i++) {          // maksimal 2 baris
            Ui.text(g, lines.get(i), x + 42, ly, Ui.TEXT_DIM, false);
            ly += 15;
        }
    }
}