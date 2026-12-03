package com.nangorblast.view.gui;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Locale;

import com.nangorblast.view.MainMenu;

/**
 * Menu utama (F09.1). Judul dan tombol di sepertiga kiri supaya gunung berapi di lukisan
 * latar tetap terlihat. Pilihan aktif dan pesan kesalahan dibaca dari MainMenu.
 */
final class MenuPanel extends ScaledPanel {
    private static final int PANEL_X = 48;
    private static final int PANEL_Y = 300;
    private static final int PANEL_W = 384;
    private static final int ROW_H = 44;
    private static final int ROW_GAP = 8;
    private static final int PAD = 16;
    private static final int INFO_H = 64;

    /** Keterangan untuk tiap pilihan, urutannya sama dengan MainMenu.ITEMS. */
    private static final List<String> DESCRIPTIONS = List.of(
        "Main sendirian di map Red Mountain.",
        "Dua pemain di satu keyboard: WASD dan panah.",
        "Kontrol, simbol peta, dan cara mengalahkan Hades.",
        "Tutup game.");

    private final SpriteSheet sprites;
    private final MainMenu menu;

    MenuPanel(SpriteSheet sprites, MainMenu menu) {
        super(SwingView.WIDTH, SwingView.HEIGHT);
        this.sprites = sprites;
        this.menu = menu;
    }

    @Override
    protected void paintLogical(Graphics2D g) {
        int w = logicalWidth();
        int h = logicalHeight();
        paintBackground(g, sprites.raw("menu_background"), w, h);

        // ---- judul ----
        g.setFont(Ui.display(18f));
        Ui.text(g, "R E D   M O U N T A I N", PANEL_X, 104, Ui.EMBER_HI, true);
        g.setFont(Ui.display(80f));
        Ui.text(g, "NANGOR", PANEL_X - 4, 182, Ui.TEXT, true);
        Ui.text(g, "BLAST", PANEL_X - 4, 252, Ui.GOLD, true);
        g.setFont(Ui.bodyBold(17f));
        Ui.text(g, "Kalahkan Hades, lalu temukan jalan keluar.", PANEL_X, 284, Ui.TEXT, true);

        // ---- plat berisi tombol ----
        int count = MainMenu.ITEMS.size();
        int listH = count * ROW_H + (count - 1) * ROW_GAP;
        int panelH = PAD + listH + 16 + INFO_H + PAD;
        Ui.plate(g, PANEL_X, PANEL_Y, PANEL_W, panelH);

        int active = menu.getSelected();
        int y = PANEL_Y + PAD;
        for (int i = 0; i < count; i++) {
            Rectangle r = new Rectangle(PANEL_X + PAD, y, PANEL_W - 2 * PAD, ROW_H);
            boolean hot = i == active;
            Ui.button(g, r, hot ? Ui.State.FOCUSED : Ui.State.NORMAL);
            int kw = Ui.keycap(g, r.x + 12, r.y + ROW_H / 2 - 1, String.valueOf(i + 1), hot);
            g.setFont(Ui.display(22f));
            String label = MainMenu.ITEMS.get(i).toUpperCase(Locale.ROOT);
            Ui.text(g, label, r.x + 12 + kw + 12, r.y + 29, Ui.TEXT, false);
            if (hot) {
                Ui.pointer(g, PANEL_X - 20, r.y + ROW_H / 2, Ui.EMBER_HI);
            }
            y += ROW_H + ROW_GAP;
        }

        // ---- slot keterangan: pesan kesalahan menang atas keterangan ----
        int infoX = PANEL_X + PAD;
        int infoY = PANEL_Y + PAD + listH + 16;
        int infoW = PANEL_W - 2 * PAD;
        Ui.inset(g, infoX, infoY, infoW, INFO_H);
        String error = menu.getMessage();
        if (!error.isEmpty()) {
            g.setFont(Ui.bodyBold(15f));
            Ui.text(g, error, infoX + 12, infoY + 38, Ui.DANGER, false);
        } else {
            g.setFont(Ui.body(15f));
            Ui.text(g, DESCRIPTIONS.get(active), infoX + 12, infoY + 38, Ui.TEXT, false);
        }

        // ---- petunjuk kontrol ----
        int fy = PANEL_Y + panelH + 34;
        int fx = PANEL_X;
        g.setFont(Ui.bodyBold(14f));
        fx += Ui.keycap(g, fx, fy, "UP", false) + 4;
        fx += Ui.keycap(g, fx, fy, "DOWN", false) + 8;
        Ui.text(g, "pilih", fx, fy + 5, Ui.TEXT, true);
        fx += g.getFontMetrics().stringWidth("pilih") + 16;
        fx += Ui.keycap(g, fx, fy, "ENTER", false) + 8;
        Ui.text(g, "buka", fx, fy + 5, Ui.TEXT, true);
    }

    /** Lukisan latar memenuhi layar tanpa gepeng (sisi yang kelebihan terpotong), plus bayangan kiri. */
    static void paintBackground(Graphics2D g, BufferedImage bg, int w, int h) {
        double scale = Math.max((double) w / bg.getWidth(), (double) h / bg.getHeight());
        int bw = (int) Math.round(bg.getWidth() * scale);
        int bh = (int) Math.round(bg.getHeight() * scale);
        g.drawImage(bg, (w - bw) / 2, (h - bh) / 2, bw, bh, null);
        g.setPaint(new GradientPaint(0, 0, new Color(18, 12, 16, 225), 560, 0, new Color(18, 12, 16, 0)));
        g.fillRect(0, 0, w, h);
    }
}