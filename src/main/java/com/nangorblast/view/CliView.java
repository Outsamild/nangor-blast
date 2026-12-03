package com.nangorblast.view;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.googlecode.lanterna.SGR;
import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.screen.Screen;
import com.nangorblast.model.block.Block;
import com.nangorblast.model.bomb.Bomb;
import com.nangorblast.model.common.BombType;
import com.nangorblast.model.common.Position;
import com.nangorblast.model.enemy.Enemy;
import com.nangorblast.model.game.Game;
import com.nangorblast.model.game.GameState;
import com.nangorblast.model.map.GameMap;
import com.nangorblast.model.map.LavaState;
import com.nangorblast.model.map.LavaTile;
import com.nangorblast.model.map.TerrainType;
import com.nangorblast.model.player.Player;
import com.nangorblast.model.powerup.PowerUp;

/** Tampilan terminal memakai Lanterna. Hanya thread game loop yang menggambar. */
public class CliView implements GameView {

    private static final int LEFT = 2;
    private static final int TOP = 2;

    private final Screen screen;

    public CliView(Screen screen) {
        this.screen = screen;
    }

    @Override
    public void render(Game game, MainMenu menu) {
        try {
            screen.clear();
            TextGraphics g = screen.newTextGraphics();
            GameState state = game.getState();
            if (state == GameState.MENU) {
                drawMenu(g, menu);
            } else {
                drawGame(g, game, state);
            }
            screen.refresh();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    // ================= F09.1 menu =================

    private static final String[] TITLE = {
        " _   _                               ____  _           _   ",
        "| \\ | | __ _ _ __   __ _  ___  _ __  | __ )| | __ _ ___| |_ ",
        "|  \\| |/ _` | '_ \\ / _` |/ _ \\| '__| |  _ \\| |/ _` / __| __|",
        "| |\\  | (_| | | | | (_| | (_) | |    | |_) | | (_| \\__ \\ |_ ",
        "|_| \\_|\\__,_|_| |_|\\__, |\\___/|_|    |____/|_|\\__,_|___/\\__|",
        "                   |___/                                    "
    };

    private static final String[] DESCRIPTIONS = {
        "Main sendirian di map Red Mountain.",
        "2 pemain: P1 WASD, P2 panah.",
        "Tujuan permainan dan daftar tombol.",
        "Keluar dari permainan."
    };

    private int backdropRows = 24;
    private int backdropCols = 80;

    /** Latar menu: gradasi gelap ke merah, gunung berapi, dan sungai lava yang berkedip. */
    private void paintBackdrop(TextGraphics g) {
        TerminalSize size = screen.getTerminalSize();
        int cols = size.getColumns();
        int rows = size.getRows();
        backdropRows = rows;
        backdropCols = cols;
        String blank = " ".repeat(cols);
        for (int y = 0; y < rows; y++) {
            g.setBackgroundColor(rowBackground(y));
            g.putString(0, y, blank);
        }
        long t = System.currentTimeMillis() / 300;
        if (cols >= 80 && rows >= 22) {                       // gunung berapi di kanan bawah
            int center = cols - 13;
            int base = rows - 4;
            for (int k = 0; k < 9; k++) {
                int half = 1 + (int) (k * 1.4);
                int y = base - 8 + k;
                for (int x = center - half; x <= center + half; x++) {
                    boolean crater = k == 0;
                    boolean streak = !crater && Math.abs(x - center) <= (k % 3 == 0 ? 0 : 1) && (k + t) % 3 != 0;
                    g.setBackgroundColor(crater ? ORANGE : streak ? LAVA_FIRE_BG
                            : (x == center - half || x == center + half) ? MOUNTAIN_EDGE : MOUNTAIN);
                    g.putString(x, y, " ");
                }
            }
        }
        TextColor.RGB[] lava = {LAVA_SLEEP_BG, LAVA_FIRE_BG, ORANGE, LAVA_FIRE_BG, LAVA_SLEEP_BG};
        for (int y = rows - 3; y < rows; y++) {               // sungai lava
            for (int x = 0; x < cols; x++) {
                g.setBackgroundColor(lava[(int) ((x * 7L + y * 13L + t) % lava.length)]);
                g.putString(x, y, " ");
            }
        }
        for (int i = 0; i < 12; i++) {                        // percikan api naik dari lava
            int x = (i * 23 + 5) % cols;
            int y = rows - 4 - (int) ((t + i * 5L) % 12);
            if (y > 0) {
                g.setBackgroundColor(rowBackground(y));
                g.setForegroundColor(ORANGE);
                g.putString(x, y, i % 3 == 0 ? "*" : ".");
            }
        }
    }

    private TextColor.RGB rowBackground(int y) {
        double f = (double) y / Math.max(1, backdropRows - 1);
        return new TextColor.RGB((int) (12 + 85 * f), (int) (6 + 18 * f), (int) (10 - 4 * f));
    }

    /** Teks di atas latar: warna latar mengikuti baris supaya gradasi tidak terputus. */
    private void put(TextGraphics g, int x, int y, String text, TextColor fg, boolean bold) {
        putOn(g, x, y, text, fg, rowBackground(y), bold);
    }

    private void putOn(TextGraphics g, int x, int y, String text, TextColor fg, TextColor bg, boolean bold) {
        g.setBackgroundColor(bg);
        g.setForegroundColor(fg);
        if (bold) {
            g.enableModifiers(SGR.BOLD);
        }
        g.putString(x, y, text);
        if (bold) {
            g.disableModifiers(SGR.BOLD);
        }
    }

    private int centerX(int width) {
        return Math.max(0, (backdropCols - width) / 2);
    }

    private void putCentered(TextGraphics g, int y, String text, TextColor fg, boolean bold) {
        put(g, centerX(text.length()), y, text, fg, bold);
    }

    /** Teks di tengah sebuah bilah berlatar warna (dipakai tombol menu, petunjuk, dan pesan error). */
    private void bar(TextGraphics g, int x, int y, int width, String text, TextColor fg, TextColor bg, boolean bold) {
        String shown = text.length() > width - 2 ? text.substring(0, width - 3) + "~" : text;
        int left = (width - shown.length()) / 2;
        String line = " ".repeat(left) + shown + " ".repeat(width - left - shown.length());
        putOn(g, x, y, line, fg, bg, bold);
    }

    private void drawMenu(TextGraphics g, MainMenu menu) {
        paintBackdrop(g);
        if (menu.isShowingHelp()) {
            drawHelp(g);
            return;
        }
        int titleX = centerX(TITLE[1].length());
        for (int i = 0; i < TITLE.length; i++) {
            put(g, titleX, 1 + i, TITLE[i], TextColor.ANSI.RED_BRIGHT, true);
        }
        putCentered(g, 7, "Red Mountain Edition - bertahanlah dari lava dan Hades!", TextColor.ANSI.YELLOW_BRIGHT, false);

        int bx = centerX(BUTTON_WIDTH);
        int y = 9;
        for (int i = 0; i < MainMenu.ITEMS.size(); i++) {
            boolean chosen = i == menu.getSelected();
            bar(g, bx, y, BUTTON_WIDTH, (i + 1) + ". " + MainMenu.ITEMS.get(i),
                    chosen ? TextColor.ANSI.WHITE_BRIGHT : BUTTON_FG, chosen ? BUTTON_SEL_BG : BUTTON_BG, chosen);
            if (chosen) {
                put(g, bx - 3, y, ">>", TextColor.ANSI.YELLOW_BRIGHT, true);
                put(g, bx + BUTTON_WIDTH + 1, y, "<<", TextColor.ANSI.YELLOW_BRIGHT, true);
            }
            y += 2;
        }
        putCentered(g, y, DESCRIPTIONS[menu.getSelected()], TextColor.ANSI.CYAN_BRIGHT, false);
        bar(g, bx, y + 2, BUTTON_WIDTH, "1-4 atau panah + Enter", TextColor.ANSI.WHITE_BRIGHT, BAR_BG, false);
        if (!menu.getMessage().isEmpty()) {
            int errorWidth = Math.min(54, Math.max(30, backdropCols - 8));
            bar(g, centerX(errorWidth), y + 4, errorWidth, "! " + menu.getMessage(),
                    TextColor.ANSI.WHITE_BRIGHT, ERROR_BG, true);
        }
    }

    private void drawHelp(TextGraphics g) {
        String[] lines = {
            "TUJUAN",
            "  Kalahkan semua enemy dan Hades, lalu capai pintu keluar (X)",
            "  sebelum waktu habis dan nyawa tidak habis.",
            "",
            "KONTROL PLAYER 1 (mode 1 pemain: panah juga bisa)",
            "  W A S D bergerak   B bomb   N / E / R jenis bomb   Q detonate",
            "KONTROL PLAYER 2 (Multiplayer)",
            "  Panah bergerak     L bomb   I / O / U jenis bomb   J detonate",
            "  P                 pause (kedua mode)",
            "",
            "SIMBOL (sesuai legenda spesifikasi)",
            "  P player 1   2 player 2   E enemy   B boss   X pintu keluar",
            "  # tembok   D block biasa   R block keras   H lava",
            "  * ledakan   ! peringatan   + f s r h power-up",
            "",
            "Tekan tombol apa saja untuk kembali ke menu."
        };
        int panelWidth = 66;
        int px = centerX(panelWidth);
        for (int y = 0; y < lines.length + 4; y++) {                 // panel gelap di belakang teks
            putOn(g, px, y + 1, " ".repeat(panelWidth), TextColor.ANSI.WHITE, PANEL_BG, false);
        }
        bar(g, px, 1, panelWidth, "=== HOW TO PLAY ===", TextColor.ANSI.WHITE_BRIGHT, BUTTON_SEL_BG, true);
        for (int i = 0; i < lines.length; i++) {
            boolean header = lines[i].equals("TUJUAN") || lines[i].startsWith("KONTROL")
                    || lines[i].startsWith("SIMBOL");
            putOn(g, px + 2, 3 + i, lines[i], header ? TextColor.ANSI.CYAN_BRIGHT : BUTTON_FG, PANEL_BG, header);
        }
    }

    // ================= F09.3 print map =================

    private void drawGame(TextGraphics g, Game game, GameState state) {
        GameMap map = game.getMap();
        List<Player> players = game.getPlayers();
        Set<Position> fire = game.getExplosions().getExplosionTiles();
        Map<Position, Enemy> enemyAt = new HashMap<>();
        Set<Position> bossWarning = new HashSet<>();
        Set<Position> bossAttack = new HashSet<>();
        for (Enemy e : game.getEnemies()) {
            if (e.isActive()) {
                enemyAt.put(e.getPosition(), e);
                bossWarning.addAll(e.getWarningArea());   // F05.3.1: tanda '!' 1 detik sebelum serangan
                bossAttack.addAll(e.getAttackArea());     // serangan boss yang sedang aktif
            }
        }
        Map<Position, Bomb> bombAt = new HashMap<>();
        for (Bomb b : game.getBombs().getActiveBombs()) {
            bombAt.put(b.getPosition(), b);
        }
        boolean exitOpen = enemyAt.isEmpty();                    // pintu keluar hijau bila semua musuh kalah
        boolean blinkOn = (System.currentTimeMillis() / 250) % 2 == 0;

        for (int y = 0; y < GameMap.HEIGHT; y++) {
            for (int x = 0; x < GameMap.WIDTH; x++) {
                Position p = new Position(x, y);
                drawTile(g, map, p, players, fire, enemyAt, bombAt, bossWarning, bossAttack, exitOpen, blinkOn);
            }
        }
        drawStatus(g, game, players, state);
    }

    // Palet sel: huruf mengikuti legenda F07.2, warna latar yang membedakan jenisnya.
    private static final TextColor.RGB FLOOR_BG = new TextColor.RGB(28, 24, 24);
    private static final TextColor.RGB FLOOR_FG = new TextColor.RGB(70, 66, 66);
    private static final TextColor.RGB WALL_BG = new TextColor.RGB(72, 72, 80);
    private static final TextColor.RGB WALL_FG = new TextColor.RGB(150, 150, 160);
    private static final TextColor.RGB BRICK_BG = new TextColor.RGB(150, 85, 35);
    private static final TextColor.RGB BRICK_FG = new TextColor.RGB(255, 215, 150);
    private static final TextColor.RGB HARD_BG = new TextColor.RGB(95, 45, 35);
    private static final TextColor.RGB HARD_FG = new TextColor.RGB(255, 150, 90);
    private static final TextColor.RGB LAVA_SLEEP_BG = new TextColor.RGB(95, 22, 12);
    private static final TextColor.RGB LAVA_SLEEP_FG = new TextColor.RGB(255, 100, 70);
    private static final TextColor.RGB LAVA_FIRE_BG = new TextColor.RGB(225, 45, 20);
    private static final TextColor.RGB ORANGE = new TextColor.RGB(255, 150, 0);
    private static final TextColor.RGB BOMB_BG = new TextColor.RGB(30, 60, 100);
    private static final TextColor.RGB POWER_BG = new TextColor.RGB(70, 190, 110);
    private static final TextColor.RGB ENEMY_BG = new TextColor.RGB(130, 40, 150);
    private static final TextColor.RGB BOSS_BG = new TextColor.RGB(175, 30, 30);
    private static final TextColor.RGB BOSS_WEAK_BG = new TextColor.RGB(45, 90, 215);
    private static final TextColor.RGB PLAYER_BG = new TextColor.RGB(80, 215, 250);
    private static final TextColor.RGB MOUNTAIN = new TextColor.RGB(46, 28, 34);
    private static final TextColor.RGB MOUNTAIN_EDGE = new TextColor.RGB(70, 44, 48);
    private static final TextColor.RGB BUTTON_BG = new TextColor.RGB(60, 30, 24);
    private static final TextColor.RGB BUTTON_FG = new TextColor.RGB(255, 228, 195);
    private static final TextColor.RGB BUTTON_SEL_BG = new TextColor.RGB(205, 85, 20);
    private static final TextColor.RGB BAR_BG = new TextColor.RGB(45, 22, 18);
    private static final TextColor.RGB ERROR_BG = new TextColor.RGB(120, 20, 20);
    private static final TextColor.RGB PANEL_BG = new TextColor.RGB(34, 16, 14);
    private static final int BUTTON_WIDTH = 30;
    private static final TextColor.RGB PLAYER2_BG = new TextColor.RGB(120, 230, 120);
    private static final TextColor.RGB GHOST_BG = new TextColor.RGB(110, 110, 110);

    private void drawTile(TextGraphics g, GameMap map, Position p, List<Player> players, Set<Position> fire,
            Map<Position, Enemy> enemyAt, Map<Position, Bomb> bombAt,
            Set<Position> bossWarning, Set<Position> bossAttack, boolean exitOpen, boolean blinkOn) {
        char symbol = '.';
        TextColor fg = FLOOR_FG;
        TextColor bg = FLOOR_BG;

        Block block = map.getBlockAt(p);
        PowerUp powerUp = map.getPowerUpAt(p);
        LavaTile lava = map.getLavaAt(p);

        if (map.getTerrain(p) == TerrainType.EXIT) {
            symbol = 'X';
            fg = TextColor.ANSI.BLACK;
            bg = exitOpen ? TextColor.ANSI.GREEN_BRIGHT : TextColor.ANSI.YELLOW;
        }
        if (lava != null) {
            // legenda F07.2: lava selalu 'H'; statusnya dibedakan lewat warna (peringatan berkedip)
            LavaState s = lava.getState();
            symbol = 'H';
            if (s == LavaState.ERUPTING) {
                fg = TextColor.ANSI.YELLOW_BRIGHT;
                bg = LAVA_FIRE_BG;
            } else if (s == LavaState.WARNING) {
                fg = TextColor.ANSI.BLACK;
                bg = blinkOn ? TextColor.ANSI.YELLOW_BRIGHT : ORANGE;
            } else {
                fg = LAVA_SLEEP_FG;
                bg = LAVA_SLEEP_BG;
            }
        }
        if (powerUp != null) {
            symbol = powerUp.getType().getSymbol();
            fg = TextColor.ANSI.BLACK;
            bg = POWER_BG;
        }
        if (block != null) {
            // jenis block dibaca dari aturan hancurnya (polymorphism), bukan instanceof
            if (block.canBeDestroyedBy(BombType.NORMAL)) {
                symbol = 'D';
                fg = BRICK_FG;
                bg = BRICK_BG;
            } else if (block.canBeDestroyedBy(BombType.PUMPED)) {
                symbol = 'R';
                fg = HARD_FG;
                bg = HARD_BG;
            } else {
                symbol = '#';
                fg = WALL_FG;
                bg = WALL_BG;
            }
        }
        Bomb bomb = bombAt.get(p);
        if (bomb != null) {
            symbol = bomb.getSymbol();
            fg = TextColor.ANSI.WHITE_BRIGHT;
            bg = BOMB_BG;
        }
        if (bossWarning.contains(p)) {
            symbol = '!';
            fg = TextColor.ANSI.BLACK;
            bg = TextColor.ANSI.YELLOW_BRIGHT;
        }
        if (bossAttack.contains(p)) {
            symbol = '!';
            fg = TextColor.ANSI.WHITE_BRIGHT;
            bg = TextColor.ANSI.RED;
        }
        Enemy enemy = enemyAt.get(p);
        if (enemy != null) {
            symbol = enemy.getSymbol();                   // 'E' atau 'B'
            fg = TextColor.ANSI.WHITE_BRIGHT;
            bg = !enemy.isBoss() ? ENEMY_BG : enemy.isVulnerable() ? BOSS_WEAK_BG : BOSS_BG;
        }
        for (int i = 0; i < players.size(); i++) {
            Player player = players.get(i);
            if (player.isAlive() && player.getPosition().equals(p)) {
                symbol = i == 0 ? 'P' : '2';                       // P1 = 'P' (legenda), P2 = '2'
                fg = TextColor.ANSI.BLACK;
                bg = player.isInvulnerable() && !blinkOn ? GHOST_BG : (i == 0 ? PLAYER_BG : PLAYER2_BG);
            }
        }
        if (fire.contains(p)) {
            symbol = '*';
            fg = TextColor.ANSI.YELLOW_BRIGHT;
            bg = TextColor.ANSI.RED;
        }
        g.setForegroundColor(fg);
        g.setBackgroundColor(bg);
        g.putString(LEFT + p.getX() * 2, TOP + p.getY(), symbol + " ");   // 2 kolom per sel agar petanya padat
        g.setBackgroundColor(TextColor.ANSI.DEFAULT);
        g.setForegroundColor(TextColor.ANSI.DEFAULT);
    }

    private void drawStatus(TextGraphics g, Game game, List<Player> players, GameState state) {
        int row = TOP + GameMap.HEIGHT + 1;
        int seconds = (int) Math.ceil(game.getTimeLeft());
        g.putString(LEFT, row++, String.format("Skor: %d   Waktu: %d:%02d",
                game.getScore().getScore(), seconds / 60, seconds % 60));      // dipakai bersama (B04)
        for (int i = 0; i < players.size(); i++) {
            Player player = players.get(i);
            g.setForegroundColor(i == 0 ? TextColor.ANSI.CYAN_BRIGHT : TextColor.ANSI.GREEN_BRIGHT);
            g.putString(LEFT, row, "P" + (i + 1));
            g.setForegroundColor(TextColor.ANSI.RED_BRIGHT);
            g.putString(LEFT + 3, row, "<3 ".repeat(Math.max(0, player.getLives())));
            g.setForegroundColor(TextColor.ANSI.DEFAULT);
            g.putString(LEFT + 13, row, String.format("Bomb: %s %d/%d   Jangkauan: %d   Remote: %s",
                    player.getSelectedBombType().getName(),
                    player.getBombCapacity() - player.getActiveBombs(), player.getBombCapacity(),
                    player.getBlastRange(), player.isRemoteUnlocked() ? "ya" : "tidak"));
            row++;
        }
        for (Enemy e : game.getEnemies()) {
            if (e.isBoss() && e.isActive()) {
                g.putString(LEFT, row, "Boss HP: " + e.getHealth() + "/" + e.getMaxHealth()
                        + (e.isVulnerable() ? "   RENTAN - serang sekarang!" : ""));
            }
        }
        row++;
        if (!game.getLastMessage().isEmpty()) {
            g.setForegroundColor(TextColor.ANSI.RED);
            g.putString(LEFT, row, game.getLastMessage());
            g.setForegroundColor(TextColor.ANSI.DEFAULT);
        }
        row += 2;
        List<String> footer = footerFor(state, game);
        for (int i = 0; i < footer.size(); i++) {
            g.putString(LEFT, row + i, footer.get(i));
        }
    }

    private List<String> footerFor(GameState state, Game game) {
        return switch (state) {
            case PAUSED -> List.of("=== PAUSE ===", "[P] Lanjut   [R] Restart   [M] Menu Utama");
            case WIN -> List.of("MENANG! Skor akhir: " + game.getScore().getScore(),
                    "[R] Main lagi   [M] Menu Utama");
            case LOSE -> List.of("KALAH. Skor akhir: " + game.getScore().getScore(),
                    "[R] Coba lagi   [M] Menu Utama");
            default -> game.getPlayerCount() == 1
                    ? List.of("WASD/panah: gerak   B: bomb   N/E/R: jenis bomb   Q: detonate   P: pause")
                    : List.of("P1: WASD  B  N/E/R  Q        P2: panah  L  I/O/U  J        P: pause");
        };
    }
}
