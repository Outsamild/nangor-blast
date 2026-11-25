package com.nangorblast.model.map;

import com.nangorblast.model.common.Position;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class MapMaker {
    private final char[][] grid = new char[GameMap.HEIGHT][GameMap.WIDTH];

    public MapMaker() {
        // Inisialisasi awal dengan floor (.)
        for (int y = 0; y < GameMap.HEIGHT; y++) {
            for (int x = 0; x < GameMap.WIDTH; x++) {
                grid[y][x] = '.';
            }
        }
    }

    public void setCell(int x, int y, char symbol) {
        if (x >= 0 && x < GameMap.WIDTH && y >= 0 && y < GameMap.HEIGHT) {
            grid[y][x] = symbol;
        }
    }

    public void saveToFile(Path path) throws IOException {
        List<String> lines = new ArrayList<>();
        for (int y = 0; y < GameMap.HEIGHT; y++) {
            StringBuilder sb = new StringBuilder();
            for (int x = 0; x < GameMap.WIDTH; x++) {
                sb.append(grid[y][x]);
            }
            lines.add(sb.toString());
        }
        Files.write(path, lines);
    }
}