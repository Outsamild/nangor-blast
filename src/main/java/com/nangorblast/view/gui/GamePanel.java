package com.nangorblast.view.gui;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.util.List;
import java.util.Locale;
import java.awt.Rectangle;

import com.nangorblast.model.block.Block;
import com.nangorblast.model.bomb.Bomb;
import com.nangorblast.model.common.BombType;
import com.nangorblast.model.common.Position;
import com.nangorblast.model.enemy.ChaseEnemy;
import com.nangorblast.model.enemy.Enemy;
import com.nangorblast.model.enemy.EnemyConstants;
import com.nangorblast.model.game.Game;
import com.nangorblast.model.game.GameState;
import com.nangorblast.model.map.GameMap;
import com.nangorblast.model.map.LavaState;
import com.nangorblast.model.map.LavaTile;
import com.nangorblast.model.map.TerrainType;
import com.nangorblast.model.player.Player;
import com.nangorblast.model.powerup.PowerUp;

/**
 * Papan permainan (F09.3 versi GUI). Membaca model dengan cara yang sama seperti CliView,
 * tetapi menggambar sprite berlapis: tanah -> lava -> arena -> power-up -> bomb -> peringatan
 * -> ledakan -> serangan -> musuh -> Hades -> player.
 */
final class GamePanel extends ScaledPanel {
    static final int T = SpriteSheet.TILE;
    static final int BOARD_W = GameMap.WIDTH * T;     // 896
    static final int BOARD_H = GameMap.HEIGHT * T;    // 640
    static final int HUD_H = 96;

    private static final long BLINK_MS = 120;
    private static final Color ARENA_LINE = new Color(255, 90, 40, 190);
    private static final Color ARENA_FILL = new Color(255, 60, 0, 22);
    private static final Rectangle PAUSE_PANEL = new Rectangle(268, 176, 360, 268);
    private static final Rectangle RESULT_PANEL = new Rectangle(208, 136, 480, 356);
    private static final Rectangle RESULT_BUTTON = new Rectangle(248, 380, 400, 52);

    private final SpriteSheet sprites;
    private final Game game;
    private final HudPainter hud;

    GamePanel(SpriteSheet sprites, Game game) {
        super(BOARD_W, BOARD_H + HUD_H);
        this.sprites = sprites;
        this.game = game;
        this.hud = new HudPainter(sprites);
    }

    @Override
    protected void paintLogical(Graphics2D g) {
        boolean blink = (System.currentTimeMillis() / BLINK_MS) % 2 == 0;
        // Kunci yang sama dengan method synchronized di Game: tidak menggambar update setengah jadi.
        synchronized (game) {
            drawBoard(g, blink);
            HudPainter.paintToast(g, game.getLastMessage(), BOARD_W);   // pesan seperti "Bomb penuh"
            hud.paint(g, game, 0, BOARD_H, BOARD_W, HUD_H);
            GameState state = game.getState();
            if (state == GameState.PAUSED) {
                drawPause(g);
            } else if (state == GameState.WIN || state == GameState.LOSE) {
                drawResult(g, state == GameState.WIN);
            }
        }
    }

    private void drawBoard(Graphics2D g, boolean blink) {
        GameMap map = game.getMap();
        Enemy boss = null;
        for (Enemy e : game.getEnemies()) {
            if (e.isActive() && e.isBoss()) {               // cari Hades di antara musuh
                boss = e;
            }
        }

        // 1. tanah: lantai, pintu keluar, block, lava, power-up
        for (int y = 0; y < GameMap.HEIGHT; y++) {
            for (int x = 0; x < GameMap.WIDTH; x++) {
                Position p = new Position(x, y);
                draw(g, "floor", p);
                if (map.getTerrain(p) == TerrainType.EXIT) {
                    draw(g, "exit", p);
                }
                LavaTile lava = map.getLavaAt(p);
                if (lava != null) {
                    draw(g, lavaSprite(lava.getState()), p);
                }
                PowerUp powerUp = map.getPowerUpAt(p);
                if (powerUp != null) {
                    draw(g, powerUpSprite(powerUp.getType().getSymbol()), p);
                }
                Block block = map.getBlockAt(p);                    // block di posisi p (lihat CliView)
                if (block != null) {
                    draw(g, blockSprite(block), p);
                }
            }
        }

        // 2. arena Hades
        if (boss != null) {
            drawArena(g, boss.getPosition());
        }

        // 3. bomb
        for (Bomb b : game.getBombs().getActiveBombs()) {
            draw(g, "bomb_" + b.getType().getName().toLowerCase(Locale.ROOT), b.getPosition());
        }

        // 4. peringatan serangan Hades (berkedip) dan 5. ledakan
        if (boss != null) {
            Composite old = g.getComposite();
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, blink ? 0.95f : 0.6f));
            for (Position p : boss.getWarningArea()) {              // tile yang akan kena 1 detik lagi
                draw(g, "warning_tile", p);
            }
            g.setComposite(old);
        }
        for (Position p : game.getExplosions().getExplosionTiles()) {
            draw(g, "explosion_center", p);
        }

        // 6. serangan Hades yang sedang aktif
        if (boss != null) {
            for (Position p : boss.getAttackArea()) {
                fill(g, p, new Color(255, 40, 0, 150));
                g.setColor(new Color(255, 220, 120));
                g.setStroke(new BasicStroke(3));
                g.drawRect(p.getX() * T + 4, p.getY() * T + 4, T - 8, T - 8);
            }
        }

        // 7. musuh biasa, 8. Hades
        for (Enemy e : game.getEnemies()) {
            if (e.isActive() && !e.isBoss()) {
                draw(g, e instanceof ChaseEnemy ? "enemy_chase" : "enemy_patrol", e.getPosition());
            }
        }
        if (boss != null) {
            drawBoss(g, boss, blink);
        }

        // 9. semua player (1 atau 2): berkedip saat invulnerable, diberi label P1/P2 bila multiplayer
        List<Player> players = game.getPlayers();                // daftar semua pemain
        for (int i = 0; i < players.size(); i++) {
            Player player = players.get(i);
            if (player.isAlive() && (!player.isInvulnerable() || blink)) {   // berkedip saat kebal
                draw(g, "player", player.getPosition());
                if (players.size() > 1) {
                    int px = player.getPosition().getX() * T;
                    int py = player.getPosition().getY() * T;
                    g.setFont(Ui.display(14f));
                    Ui.text(g, "P" + (i + 1), px + 4, py + 14, i == 0 ? Ui.COOL : Ui.GOLD, true);
                }
            }
        }
    }

    /** Arena Hades: kotak +-BOSS_ARENA_RADIUS tile, garis putus-putus. Di luar kotak player aman. */
    private void drawArena(Graphics2D g, Position boss) {
        int r = EnemyConstants.BOSS_ARENA_RADIUS;
        int minX = Math.max(1, boss.getX() - r);                     // jangan kurang dari kolom 1
        int minY = Math.max(1, boss.getY() - r);
        int maxX = Math.min(GameMap.WIDTH - 2, boss.getX() + r);     // jangan lewat kolom sebelum tembok kanan
        int maxY = Math.min(GameMap.HEIGHT - 2, boss.getY() + r);
        int x = minX * T;
        int y = minY * T;
        int w = (maxX - minX + 1) * T;
        int h = (maxY - minY + 1) * T;
        g.setColor(ARENA_FILL);
        g.fillRect(x, y, w, h);
        g.setColor(ARENA_LINE);
        int dash = 10;
        int period = 18;
        int t = 4;
        for (int i = 0; i < w; i += period) {
            int len = Math.min(dash, w - i);
            g.fillRect(x + i, y + 2, len, t);                 // atas
            g.fillRect(x + i, y + h - 2 - t, len, t);         // bawah
        }
        for (int i = 0; i < h; i += period) {
            int len = Math.min(dash, h - i);
            g.fillRect(x + 2, y + i, t, len);                 // kiri
            g.fillRect(x + w - 2 - t, y + i, t, len);         // kanan
        }
    }

    /** Hades: lingkaran biru saat rentan, lalu sprite, lalu bar HP kecil di atas kepalanya. */
    private void drawBoss(Graphics2D g, Enemy boss, boolean blink) {
        int px = boss.getPosition().getX() * T;
        int py = boss.getPosition().getY() * T;
        if (boss.isVulnerable()) {
            g.setColor(blink ? new Color(80, 160, 255, 170) : new Color(80, 160, 255, 90));
            g.fillOval(px - 6, py - 6, T + 12, T + 12);
        }
        g.drawImage(sprites.tile("boss_hades"), px, py, null);
        int barW = T - 8;
        g.setColor(Color.BLACK);
        g.fillRect(px + 4, py - 8, barW, 6);
        g.setColor(boss.isVulnerable() ? new Color(80, 160, 255) : new Color(230, 40, 30));
        g.fillRect(px + 4, py - 8, barW * boss.getHealth() / boss.getMaxHealth(), 6);
    }

        // ---------------- F09.5 pause, F09.4 menang/kalah ----------------

    /** Pause: papan digelapkan, lalu plat kecil berisi tombol yang berlaku saat pause. */
    private void drawPause(Graphics2D g) {
        g.setColor(new Color(10, 6, 8, 170));
        g.fillRect(0, 0, BOARD_W, BOARD_H);
        Rectangle r = PAUSE_PANEL;
        Ui.plate(g, r.x, r.y, r.width, r.height);
        g.setFont(Ui.display(44f));
        Ui.textCentered(g, "PAUSED", r.x + r.width / 2, r.y + 64, Ui.TEXT, false);
        g.setColor(Ui.PLATE_LO);
        g.fillRect(r.x + 24, r.y + 86, r.width - 48, 2);
        int y = r.y + 124;
        legend(g, r.x + 40, y, "P", "Lanjutkan");            // tombol lanjut saat pause
        legend(g, r.x + 40, y + 44, "R", "Restart dari awal");
        legend(g, r.x + 40, y + 88, "M", "Kembali ke menu");
    }

    /** Satu baris petunjuk: keycap lalu keterangan. */
    private static void legend(Graphics2D g, int x, int cy, String key, String label) {
        int kw = Ui.keycap(g, x, cy, key, false);
        g.setFont(Ui.bodyBold(17f));
        Ui.text(g, label, Math.max(x + kw + 8, x + 60), cy + 6, Ui.TEXT, false);
    }

    /** Menang/kalah: papan digelapkan, plat hasil (judul, alasan, skor, sisa waktu, nyawa), tombol utama. */
    private void drawResult(Graphics2D g, boolean win) {
        g.setColor(new Color(10, 6, 8, 185));
        g.fillRect(0, 0, BOARD_W, BOARD_H);
        Rectangle r = RESULT_PANEL;
        int cx = r.x + r.width / 2;
        Ui.plate(g, r.x, r.y, r.width, r.height);
        g.setFont(Ui.display(52f));
        Ui.textCentered(g, win ? "MENANG!" : "KALAH", cx, r.y + 70, win ? Ui.GOLD : Ui.DANGER, false);
        g.setFont(Ui.body(16f));
        int seconds = (int) Math.ceil(game.getTimeLeft());
        String reason = win ? "Hades tumbang dan kamu keluar dari Red Mountain."
                : seconds <= 0 ? "Waktu habis sebelum kamu mencapai pintu keluar."
                : "Nyawa habis. Coba atur jarak dari ledakan dan lava.";
        Ui.textCentered(g, reason, cx, r.y + 102, Ui.TEXT_DIM, false);

        // statistik: skor, sisa waktu, nyawa (dua pemain: "2 / 0")
        int sy = r.y + 124;
        int scoreW = 184;
        int smallW = (r.width - 2 * 40 - scoreW - 2 * 12) / 2;
        int sx = r.x + 40;
        stat(g, sx, sy, scoreW, "SKOR", String.valueOf(game.getScore().getScore()), Ui.GOLD);
        stat(g, sx + scoreW + 12, sy, smallW, "SISA WAKTU", Ui.clock(seconds), Ui.TEXT);
        StringBuilder lives = new StringBuilder();
        for (Player p : game.getPlayers()) {
            lives.append(lives.length() == 0 ? "" : " / ").append(p.getLives());
        }
        stat(g, sx + scoreW + smallW + 24, sy, smallW, "NYAWA", lives.toString(), Ui.TEXT);

        // tombol utama: menang -> menu, kalah -> coba lagi
        Rectangle b = RESULT_BUTTON;
        Ui.button(g, b, Ui.State.FOCUSED);
        String key = win ? "M" : "R";
        String label = win ? "KEMBALI KE MENU" : "COBA LAGI";
        g.setFont(Ui.display(24f));
        int lw = g.getFontMetrics().stringWidth(label);
        int start = b.x + (b.width - (24 + 12 + lw)) / 2;
        int kw = Ui.keycap(g, start, b.y + b.height / 2 - 1, key, true);
        g.setFont(Ui.display(24f));
        Ui.text(g, label, start + kw + 12, b.y + 34, Ui.TEXT, false);

        // pilihan kedua: kebalikan dari tombol utama
        int ly = b.y + b.height + 30;
        legend(g, r.x + 150, ly, win ? "R" : "M", win ? "Main lagi" : "Menu utama");
    }

    private static void stat(Graphics2D g, int x, int y, int w, String label, String value, Color color) {
        Ui.inset(g, x, y, w, 64);
        g.setFont(Ui.display(13f));
        Ui.text(g, label, x + 12, y + 20, Ui.TEXT_DIM, false);
        PixelText.drawRight(g, value, x + w - 12, y + 28, 4, color, false);   // angka pixel 5x7, skala 4
    }

    // ---------------- nama sprite ----------------

    /** Jenis block dibaca dari aturan hancurnya (polymorphism), sama seperti CliView. */
    private static String blockSprite(Block block) {
        if (block.canBeDestroyedBy(BombType.NORMAL)) {      // 'D': hancur oleh bomb apa pun
            return "block_destructible";
        }
        return block.canBeDestroyedBy(BombType.PUMPED) ? "block_reinforced" : "block_indestructible";
    }

    private static String lavaSprite(LavaState state) {
        return state == LavaState.ERUPTING ? "lava_erupting"
                : state == LavaState.WARNING ? "lava_warning" : "lava_dormant";
    }

    private static String powerUpSprite(char symbol) {
        return switch (symbol) {
            case '+' -> "pu_bomb_up";
            case 'f' -> "pu_fire_up";
            case 's' -> "pu_speed_up";
            case 'r' -> "pu_remote";
            default -> "pu_heart";
        };
    }

    // ---------------- helper ----------------

    private void draw(Graphics2D g, String sprite, Position p) {
        g.drawImage(sprites.tile(sprite), p.getX() * T, p.getY() * T, null);
    }

    private static void fill(Graphics2D g, Position p, Color c) {
        g.setColor(c);
        g.fillRect(p.getX() * T, p.getY() * T, T, T);
    }
}