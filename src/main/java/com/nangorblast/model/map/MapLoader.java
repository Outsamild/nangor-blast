package com.nangorblast.model.map;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.nangorblast.model.block.DestructibleBlock;
import com.nangorblast.model.block.IndestructibleBlock;
import com.nangorblast.model.block.ReinforcedBlock;
import com.nangorblast.model.common.Position;
import com.nangorblast.model.powerup.PowerUp;
import com.nangorblast.model.powerup.PowerUpType;

public final class MapLoader {

    private MapLoader() { }

    public static GameMap load(Path file) throws IOException, InvalidMapException {
        return load(file, new Random());
    }

    /** Versi dengan Random dari luar, supaya bisa diuji (sama seperti PowerUpSpawner). */
    public static GameMap load(Path file, Random random) throws IOException, InvalidMapException {
        List<String> rows = new ArrayList<>();
        for (String line : Files.readAllLines(file)) {
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith(";")) {
                continue;
            }
            rows.add(trimmed);
        }

        if (rows.size() != GameMap.HEIGHT) {
            throw new InvalidMapException("Map harus " + GameMap.HEIGHT
                    + " baris, ditemukan " + rows.size());
        }

        GameMap map = new GameMap();
        boolean hasRemote = false;
        List<Position> destructibles = new ArrayList<>();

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
                    case 'D' -> {
                        map.addBlock(new DestructibleBlock(p));
                        destructibles.add(p);
                    }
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
                    case '+', 'f', 's', 'r', 'h' -> {
                        PowerUpType type = PowerUpType.fromSymbol(c);
                        map.addPowerUp(new PowerUp(p, type));
                        if (type == PowerUpType.REMOTE_DETONATOR) {
                            hasRemote = true;
                        }
                    }
                    default -> throw new InvalidMapException("Simbol tidak dikenal '" + c
                            + "' di baris " + (y + 1) + " kolom " + (x + 1));
                }
            }
        }

        // F06.3 aturan 9: bila tidak ada 'r', satu Destructible Block menyimpan
        // Remote Detonator (F04.2.2 aturan 3).
        if (!hasRemote) {
            if (destructibles.isEmpty()) {
                throw new InvalidMapException(
                        "Map tanpa 'r' harus punya minimal satu Destructible Block (F06.3 aturan 9)");
            }
            Position chosen = destructibles.get(random.nextInt(destructibles.size()));
            map.setHiddenRemote(chosen);
        }
        return map;
    }
}