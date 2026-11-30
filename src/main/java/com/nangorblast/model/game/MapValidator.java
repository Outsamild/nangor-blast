package com.nangorblast.model.game;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

import com.nangorblast.model.map.GameMap;
import com.nangorblast.model.map.InvalidMapException;

/**
 * F00.3: validasi map sebelum permainan dimulai. MapLoader hanya mengecek ukuran dan simbol,
 * jadi jumlah titik spawn dan jalur menuju boss dan pintu keluar dicek di sini.
 */
public final class MapValidator {

    private static final int ENEMY_SPAWNS = 5;

    private MapValidator() { }

    public static void validate(Path file) throws IOException, InvalidMapException {
        List<String> rows = new ArrayList<>();
        for (String line : Files.readAllLines(file)) {
            String t = line.trim();
            if (!t.isEmpty() && !t.startsWith(";")) {
                rows.add(t);
            }
        }
        validate(rows);
    }

    public static void validate(List<String> rows) throws InvalidMapException {
        if (rows.size() != GameMap.HEIGHT) {
            throw new InvalidMapException("Map harus " + GameMap.HEIGHT + " baris, ditemukan " + rows.size());
        }
        int players = 0;
        int enemies = 0;
        int bosses = 0;
        int exits = 0;
        int startX = -1;
        int startY = -1;
        for (int y = 0; y < GameMap.HEIGHT; y++) {
            if (rows.get(y).length() != GameMap.WIDTH) {
                throw new InvalidMapException("Baris " + (y + 1) + " harus " + GameMap.WIDTH + " karakter");
            }
            for (int x = 0; x < GameMap.WIDTH; x++) {
                switch (rows.get(y).charAt(x)) {
                    case 'P' -> { players++; startX = x; startY = y; }
                    case 'E' -> enemies++;
                    case 'B' -> bosses++;
                    case 'X' -> exits++;
                    default -> { }
                }
            }
        }
        if (players != 1) {
            throw new InvalidMapException("Harus tepat 1 spawn Player, ditemukan " + players);
        }
        if (enemies != ENEMY_SPAWNS) {
            throw new InvalidMapException("Harus tepat " + ENEMY_SPAWNS + " spawn Normal Enemy, ditemukan " + enemies);
        }
        if (bosses != 1) {
            throw new InvalidMapException("Harus tepat 1 spawn Boss, ditemukan " + bosses);
        }
        if (exits != 1) {
            throw new InvalidMapException("Harus tepat 1 pintu keluar, ditemukan " + exits);
        }
        checkReachable(rows, startX, startY);
    }

    /** Jalur dari Player ke boss dan pintu keluar; hanya block '#' yang tidak bisa dilewati/dihancurkan. */
    private static void checkReachable(List<String> rows, int startX, int startY) throws InvalidMapException {
        boolean[][] seen = new boolean[GameMap.HEIGHT][GameMap.WIDTH];
        Deque<int[]> queue = new ArrayDeque<>();
        queue.add(new int[] {startX, startY});
        seen[startY][startX] = true;
        int[][] steps = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        while (!queue.isEmpty()) {
            int[] cur = queue.poll();
            for (int[] s : steps) {
                int nx = cur[0] + s[0];
                int ny = cur[1] + s[1];
                boolean inside = nx >= 0 && nx < GameMap.WIDTH && ny >= 0 && ny < GameMap.HEIGHT;
                if (inside && !seen[ny][nx] && rows.get(ny).charAt(nx) != '#') {
                    seen[ny][nx] = true;
                    queue.add(new int[] {nx, ny});
                }
            }
        }
        for (int y = 0; y < GameMap.HEIGHT; y++) {
            for (int x = 0; x < GameMap.WIDTH; x++) {
                char c = rows.get(y).charAt(x);
                if ((c == 'B' || c == 'X') && !seen[y][x]) {
                    throw new InvalidMapException("Player tidak bisa mencapai "
                            + (c == 'B' ? "area boss" : "pintu keluar"));
                }
            }
        }
    }
}
