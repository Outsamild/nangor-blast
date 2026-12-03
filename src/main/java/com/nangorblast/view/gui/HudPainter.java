package com.nangorblast.view.gui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.List;
import java.util.Locale;

import com.nangorblast.model.common.BombType;
import com.nangorblast.model.common.GameConstants;
import com.nangorblast.model.enemy.Enemy;
import com.nangorblast.model.game.Game;
import com.nangorblast.model.player.Player;

/**
 * HUD di bawah papan (F09.3: nyawa, skor, timer) dengan gaya plat tambang. Tiga bagian:
 * kiri = pemain 1; tengah = timer, skor, dan musuh tersisa; kanan = Hades, atau pemain 2
 * saat multiplayer (Hades lalu pindah ke tengah dalam versi ringkas).
 */
final class HudPainter {
    private static final int SIDE_W = 280;
    private static final int ICON = 20;

    private final SpriteSheet sprites;

    HudPainter(SpriteSheet sprites) {
        this.sprites = sprites;
    }

    /** Dipanggil GamePanel di dalam synchronized (game). */
    void paint(Graphics2D g, Game game, int x, int y, int w, int h) {
        g.setColor(Ui.VOID);
        g.fillRect(x, y, w, h);
        Ui.plate(g, x + 6, y + 6, w - 12, h - 10);

        List<Player> players = game.getPlayers();
        boolean multi = players.size() > 1;                 // dua pemain?
        Enemy boss = findBoss(game);
        int left = x + 22;
        int right = x + w - 22 - SIDE_W;
        int top = y + 14;
        int centerX = left + SIDE_W + 16;
        int centerW = right - 16 - centerX;

        paintPlayer(g, players.get(0), 1, left, top);
        paintClock(g, game, centerX, top, centerW);
        if (multi) {
            paintPlayer(g, players.get(1), 2, right, top);
            paintBossCompact(g, boss, enemiesLeft(game), centerX, top + 44, centerW);
        } else {
            paintEnemies(g, enemiesLeft(game), centerX, top + 44);
            paintBoss(g, boss, right, top);
        }
    }

    // ---------------- pemain ----------------

    private void paintPlayer(Graphics2D g, Player p, int number, int x, int y) {
        g.setFont(Ui.display(20f));
        Color nameColor = !p.isAlive() ? Ui.TEXT_DIM : number == 1 ? Ui.COOL : Ui.GOLD;
        String name = number == 1 ? "DEEPER" : "DEEPER 2";
        Ui.text(g, name, x, y + 18, nameColor, false);
        int nameW = g.getFontMetrics().stringWidth(name);

        // jenis bomb terpilih tepat setelah nama
        BombType type = p.getSelectedBombType();
        g.setFont(Ui.display(14f));
        Ui.text(g, type.getName().toUpperCase(Locale.ROOT), x + nameW + 8, y + 17, bombColor(type), false);

        // nyawa: slot sebanyak max(nyawa awal, nyawa sekarang), yang terisi terang, sisanya redup
        int slots = Math.max(GameConstants.START_LIVES, Math.min(p.getLives(), GameConstants.MAX_LIVES));
        int hx = x + SIDE_W - slots * (ICON + 2);
        for (int i = 0; i < slots; i++) {
            icon(g, "pu_heart", hx + i * (ICON + 2), y + 2, i < p.getLives());   // terang bila nyawa ke-i masih ada
        }

        // baris statistik dalam slot cekung
        int sy = y + 30;
        Ui.inset(g, x, sy, SIDE_W, 34);
        int cx = x + 8;
        cx = stat(g, "bomb_normal", (p.getBombCapacity() - p.getActiveBombs()) + "/" + p.getBombCapacity(), cx, sy);
        cx = stat(g, "pu_fire_up", String.valueOf(p.getBlastRange()), cx, sy);
        stat(g, "pu_speed_up", "+" + Math.round(p.getSpeedBonus() * 100) + "%", cx, sy);
        if (p.isRemoteUnlocked()) {
            icon(g, "pu_remote", x + SIDE_W - ICON - 8, sy + 7, true);
        }
    }

    /** Ikon + angka; mengembalikan x untuk statistik berikutnya. */
    private int stat(Graphics2D g, String iconName, String value, int x, int slotY) {
        icon(g, iconName, x, slotY + 7, true);
        g.setFont(Ui.display(17f));
        Ui.text(g, value, x + ICON + 6, slotY + 24, Ui.TEXT, false);
        return x + ICON + 6 + g.getFontMetrics().stringWidth(value) + 14;
    }

    private static Color bombColor(BombType type) {
        if (type == BombType.PUMPED) {
            return Ui.EMBER_HI;
        }
        return type == BombType.REMOTE ? Ui.COOL : Ui.TEXT_DIM;
    }

    // ---------------- timer & skor ----------------

    private void paintClock(Graphics2D g, Game game, int x, int y, int w) {
        int half = (w - 8) / 2;
        int seconds = (int) Math.ceil(game.getTimeLeft());
        boolean low = seconds <= 30;                                   // 30 detik terakhir: merah berkedip
        boolean blinkOff = low && (System.currentTimeMillis() / 400) % 2 == 0;

        Ui.inset(g, x, y, half, 34);
        icon(g, "icon_timer", x + 8, y + 7, true);
        g.setFont(Ui.display(24f));
        Ui.textRight(g, Ui.clock(seconds), x + half - 8, y + 26,
                low ? (blinkOff ? Ui.EMBER_HI : Ui.DANGER) : Ui.TEXT, false);

        int sx = x + half + 8;
        Ui.inset(g, sx, y, half, 34);
        icon(g, "icon_score", sx + 8, y + 7, true);
        Ui.textRight(g, String.valueOf(game.getScore().getScore()), sx + half - 8, y + 26, Ui.GOLD, false);
    }

    private void paintEnemies(Graphics2D g, int left, int x, int y) {
        icon(g, "enemy_patrol", x, y, true);
        if (left > 0) {
            g.setFont(Ui.display(17f));
            Ui.text(g, String.valueOf(left), x + ICON + 6, y + 17, Ui.TEXT, false);
            g.setFont(Ui.body(14f));
            Ui.text(g, "musuh tersisa (termasuk Hades)", x + ICON + 26, y + 16, Ui.TEXT_DIM, false);
        } else {
            g.setFont(Ui.bodyBold(15f));
            Ui.text(g, "Pintu keluar terbuka!", x + ICON + 6, y + 16, new Color(0x8AD65A), false);
        }
    }

    // ---------------- Hades ----------------

    private void paintBoss(Graphics2D g, Enemy boss, int x, int y) {
        g.setFont(Ui.display(20f));
        if (boss == null) {
            Ui.text(g, "HADES", x, y + 18, Ui.TEXT_DIM, false);
            g.setFont(Ui.bodyBold(14f));
            Ui.textRight(g, "Kalah, menuju pintu keluar", x + SIDE_W, y + 17, new Color(0x8AD65A), false);
            Ui.segments(g, x, y + 32, SIDE_W, 22, 0, 8, Ui.DANGER);
            return;
        }
        Ui.text(g, "HADES", x, y + 18, Ui.TEXT, false);
        g.setFont(Ui.bodyBold(13f));
        String status = boss.isVulnerable() ? "RENTAN! Serang!" : "Mengawasi arena";
        Ui.textRight(g, status, x + SIDE_W, y + 17, boss.isVulnerable() ? Ui.COOL : Ui.EMBER_HI, false);
        Ui.segments(g, x, y + 32, SIDE_W, 22, boss.getHealth(), boss.getMaxHealth(),
                boss.isVulnerable() ? Ui.COOL : Ui.DANGER);
    }

    /** Multiplayer: Hades versi ringkas di bagian tengah, karena bagian kanan dipakai pemain 2. */
    private void paintBossCompact(Graphics2D g, Enemy boss, int left, int x, int y, int w) {
        g.setFont(Ui.display(14f));
        Ui.text(g, "HADES", x, y + 17, boss == null ? Ui.TEXT_DIM : Ui.TEXT, false);
        int bx = x + 54;
        int barW = w - 54 - 52;
        if (boss == null) {
            Ui.segments(g, bx, y + 4, barW, 18, 0, 8, Ui.DANGER);
        } else {
            Ui.segments(g, bx, y + 4, barW, 18, boss.getHealth(), boss.getMaxHealth(),
                    boss.isVulnerable() ? Ui.COOL : Ui.DANGER);
        }
        icon(g, "enemy_patrol", x + w - 46, y + 2, true);
        g.setFont(Ui.display(16f));
        Ui.text(g, String.valueOf(left), x + w - 22, y + 18, left == 0 ? new Color(0x8AD65A) : Ui.TEXT, false);
    }

    // ---------------- toast pesan ----------------

    /** Pesan singkat (misalnya "Bomb penuh") di baris tembok paling atas papan. */
    static void paintToast(Graphics2D g, String message, int boardW) {
        if (message == null || message.isEmpty()) {
            return;
        }
        g.setFont(Ui.bodyBold(16f));
        int tw = g.getFontMetrics().stringWidth(message);
        int w = Math.min(boardW - 40, tw + 48);
        int h = 36;
        int x = (boardW - w) / 2;
        int y = 14;
        Ui.plate(g, x, y, w, h);
        Ui.pointer(g, x + 14, y + h / 2, Ui.EMBER_HI);
        Ui.text(g, message, x + 32, y + 24, Ui.TEXT, false);
    }

    // ---------------- helper ----------------

    private static Enemy findBoss(Game game) {
        for (Enemy e : game.getEnemies()) {
            if (e.isActive() && e.isBoss()) {
                return e;
            }
        }
        return null;
    }

    private static int enemiesLeft(Game game) {
        int n = 0;
        for (Enemy e : game.getEnemies()) {
            if (e.isActive()) {
                n++;
            }
        }
        return n;
    }

    /** Ikon kecil dari sprite; redup (on=false) untuk slot nyawa yang kosong. */
    private void icon(Graphics2D g, String name, int x, int y, boolean on) {
        Graphics2D p = (Graphics2D) g.create();
        try {
            if (!on) {
                p.setComposite(java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.SRC_OVER, 0.25f));
            }
            p.drawImage(sprites.raw(name), x, y, ICON, ICON, null);
        } finally {
            p.dispose();
        }
    }
}