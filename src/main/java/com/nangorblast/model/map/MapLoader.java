package com.nangorblast.model.map;

import com.nangorblast.model.block.DestructibleBlock;
import com.nangorblast.model.block.IndestructibleBlock;
import com.nangorblast.model.block.ReinforcedBlock;
import com.nangorblast.model.common.Position;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class MapLoader {

    private MapLoader() { }

    public static GameMap load(Path file) throws IOException, InvalidMapException {
        List<String> rows = new ArrayList<>();
        for (String line : Files.readAllLines(file)) {
            if (line.isBlank() || line.startsWith(";")) {
                continue;
            }
            rows.add(line);
        }

        if (rows.size() != GameMap.HEIGHT) {
            throw new InvalidMapException("Map harus " + GameMap.HEIGHT
                    + " baris, ditemukan " + rows.size());
        }

        GameMap map = new GameMap();
        for (int y = 0; y < GameMap.HEIGHT; y++) {
            String row = rows.get(y);
            if (row.length() != GameMap.WIDTH) {
                throw new InvalidMapException("Baris " + (y + 1) + ": harus "
                        + GameMap.WIDTH + " karakter, ditemukan " + row.length());
            }
            for (int x = 0; x < GameMap.WIDTH; x++) {
                char c = row.charAt(x);
                Position p = new Position(x, y);
                switch (c) {
                    case '#' -> map.addBlock(new IndestructibleBlock(p));
                    case 'D' -> map.addBlock(new DestructibleBlock(p));
                    case 'R' -> map.addBlock(new ReinforcedBlock(p));
                    case '.' -> { }  
                    case 'P' -> map.setPlayerSpawn(p);
                    case 'E' -> map.addEnemySpawn(p);
                    case 'B' -> map.setBossSpawn(p);
                    case 'X' -> {
                        map.setTerrain(p, TerrainType.EXIT);
                        map.setExit(p);
                    }
                    case 'H' -> map.addLava(p);
                    default -> throw new InvalidMapException("Simbol tidak dikenal '" + c
                            + "' di baris " + (y + 1) + " kolom " + (x + 1));
                }
            }
        }
        return map;
    }
}