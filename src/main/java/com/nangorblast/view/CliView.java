package com.nangorblast.view;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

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

    private void drawMenu(TextGraphics g, MainMenu menu) {
        g.setForegroundColor(TextColor.ANSI.YELLOW);
        g.putString(LEFT, 1, "=== NANGOR BLAST ===");
        g.setForegroundColor(TextColor.ANSI.DEFAULT);
        if (menu.isShowingHelp()) {
            drawHelp(g);
            return;
        }
        for (int i = 0; i < MainMenu.ITEMS.size(); i++) {
            String mark = i == menu.getSelected() ? "> " : "  ";
            g.putString(LEFT + 2, 3 + i, mark + (i + 1) + ". " + MainMenu.ITEMS.get(i));
        }
        g.putString(LEFT, 8, "Pilih dengan angka 1/2/3, atau panah atas/bawah lalu Enter.");
        if (!menu.getMessage().isEmpty()) {
            g.setForegroundColor(TextColor.ANSI.RED);
            g.putString(LEFT, 10, menu.getMessage());
        }
    }

    private void drawHelp(TextGraphics g) {
        String[] lines = {
            "HOW TO PLAY",
            "",
            "Tujuan: kalahkan semua enemy dan boss, lalu capai pintu keluar (X)",
            "sebelum waktu habis dan nyawa tidak habis.",
            "",
            "W A S D / panah : bergerak",
            "B : pasang bomb          N / E / R : pilih bomb Normal / Pumped / Remote",
            "Q : ledakkan Remote Bomb  P : pause",
            "",
            "Tekan tombol apa saja untuk kembali ke menu."
        };
        for (int i = 0; i < lines.length; i++) {
            g.putString(LEFT, 3 + i, lines[i]);
        }
    }

    // ================= F09.3 print map =================

    private void drawGame(TextGraphics g, Game game, GameState state) {
        GameMap map = game.getMap();
        Player player = game.getPlayer();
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

        for (int y = 0; y < GameMap.HEIGHT; y++) {
            for (int x = 0; x < GameMap.WIDTH; x++) {
                Position p = new Position(x, y);
                drawTile(g, map, p, player, fire, enemyAt, bombAt, bossWarning, bossAttack);
            }
        }
        drawStatus(g, game, player, state);
    }

    private void drawTile(TextGraphics g, GameMap map, Position p, Player player, Set<Position> fire,
            Map<Position, Enemy> enemyAt, Map<Position, Bomb> bombAt,
            Set<Position> bossWarning, Set<Position> bossAttack) {
        char symbol = '.';
        TextColor color = TextColor.ANSI.DEFAULT;

        Block block = map.getBlockAt(p);
        PowerUp powerUp = map.getPowerUpAt(p);
        LavaTile lava = map.getLavaAt(p);

        if (map.getTerrain(p) == TerrainType.EXIT) {
            symbol = 'X';
            color = TextColor.ANSI.GREEN;
        }
        if (lava != null) {
            // legenda F07.2: lava selalu 'H'; statusnya dibedakan lewat warna
            LavaState s = lava.getState();
            symbol = 'H';
            color = s == LavaState.ERUPTING ? TextColor.ANSI.RED_BRIGHT
                    : s == LavaState.WARNING ? TextColor.ANSI.YELLOW_BRIGHT : TextColor.ANSI.RED;
        }
        if (powerUp != null) {
            symbol = powerUp.getType().getSymbol();
            color = TextColor.ANSI.GREEN;
        }
        if (block != null) {
            // jenis block dibaca dari aturan hancurnya (polymorphism), bukan instanceof
            symbol = block.canBeDestroyedBy(BombType.NORMAL) ? 'D'
                    : block.canBeDestroyedBy(BombType.PUMPED) ? 'R' : '#';
            color = TextColor.ANSI.WHITE;
        }
        Bomb bomb = bombAt.get(p);
        if (bomb != null) {
            symbol = bomb.getSymbol();
            color = TextColor.ANSI.CYAN;
        }
        if (bossWarning.contains(p)) {
            symbol = '!';
            color = TextColor.ANSI.YELLOW_BRIGHT;
        }
        if (bossAttack.contains(p)) {
            symbol = '!';
            color = TextColor.ANSI.RED_BRIGHT;
        }
        Enemy enemy = enemyAt.get(p);
        if (enemy != null) {
            symbol = enemy.getSymbol();                   // 'E' atau 'B'
            color = enemy.isBoss() ? TextColor.ANSI.RED_BRIGHT : TextColor.ANSI.MAGENTA;
        }
        if (player.isAlive() && player.getPosition().equals(p)) {
            symbol = 'P';
            color = player.isInvulnerable() ? TextColor.ANSI.YELLOW : TextColor.ANSI.GREEN;
        }
        if (fire.contains(p)) {
            symbol = '*';
            color = TextColor.ANSI.YELLOW;
        }
        g.setForegroundColor(color);
        g.putString(LEFT + p.getX() * 2, TOP + p.getY(), String.valueOf(symbol));
        g.setForegroundColor(TextColor.ANSI.DEFAULT);
    }

    private void drawStatus(TextGraphics g, Game game, Player player, GameState state) {
        int row = TOP + GameMap.HEIGHT + 1;
        int seconds = (int) Math.ceil(game.getTimeLeft());
        g.putString(LEFT, row, String.format("Nyawa: %d   Skor: %d   Waktu: %d:%02d",
                player.getLives(), game.getScore().getScore(), seconds / 60, seconds % 60));
        g.putString(LEFT, row + 1, String.format("Bomb: %s   Slot: %d/%d   Jangkauan: %d   Remote: %s",
                player.getSelectedBombType().getName(),
                player.getBombCapacity() - player.getActiveBombs(), player.getBombCapacity(),
                player.getBlastRange(), player.isRemoteUnlocked() ? "ya" : "tidak"));
        for (Enemy e : game.getEnemies()) {
            if (e.isBoss() && e.isActive()) {
                g.putString(LEFT, row + 2, "Boss HP: " + e.getHealth() + "/" + e.getMaxHealth()
                        + (e.isVulnerable() ? "   RENTAN - serang sekarang!" : ""));
            }
        }
        if (!game.getLastMessage().isEmpty()) {
            g.setForegroundColor(TextColor.ANSI.RED);
            g.putString(LEFT, row + 3, game.getLastMessage());
            g.setForegroundColor(TextColor.ANSI.DEFAULT);
        }
        List<String> footer = footerFor(state, game);
        for (int i = 0; i < footer.size(); i++) {
            g.putString(LEFT, row + 5 + i, footer.get(i));
        }
    }

    private List<String> footerFor(GameState state, Game game) {
        return switch (state) {
            case PAUSED -> List.of("=== PAUSE ===", "[P] Lanjut   [R] Restart   [M] Menu Utama");
            case WIN -> List.of("MENANG! Skor akhir: " + game.getScore().getScore(),
                    "[R] Main lagi   [M] Menu Utama");
            case LOSE -> List.of("KALAH. Skor akhir: " + game.getScore().getScore(),
                    "[R] Coba lagi   [M] Menu Utama");
            default -> List.of("WASD/panah: gerak   B: bomb   N/E/R: jenis bomb   Q: detonate   P: pause");
        };
    }
}
