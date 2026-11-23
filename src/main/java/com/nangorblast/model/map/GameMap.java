package com.nangorblast.model.map;

import com.nangorblast.model.block.Block;
import com.nangorblast.model.common.Position;
import com.nangorblast.model.powerup.PowerUp;
import com.nangorblast.model.powerup.PowerUpReceiver;
import com.nangorblast.model.common.BombType;
import com.nangorblast.model.powerup.PowerUpSpawner;
import com.nangorblast.model.powerup.PowerUpType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GameMap {
    public static final int WIDTH = 14;
    public static final int HEIGHT = 10;

    private final TerrainType[][] grid;              // [y][x]
    private final Map<Position, Block> blocks;
    private final List<Position> enemySpawns;
    private final Map<Position, LavaTile> lavaTiles;
    private final Map<Position, PowerUp> powerUps;
    private Position playerSpawn;
    private Position bossSpawn;
    private Position exit;
    private Position hiddenRemote;

    public GameMap() {
        grid = new TerrainType[HEIGHT][WIDTH];
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                grid[y][x] = TerrainType.FLOOR;      
            }
        }
        blocks = new HashMap<>();
        powerUps = new HashMap<>();
        enemySpawns = new ArrayList<>();
        lavaTiles = new HashMap<>();
    }


    public boolean isInside(Position p) {
        return p.getX() >= 0 && p.getX() < WIDTH
            && p.getY() >= 0 && p.getY() < HEIGHT;
    }

    public TerrainType getTerrain(Position p) {
        return grid[p.getY()][p.getX()];
    }

    public Block getBlockAt(Position p) {
        Block b = blocks.get(p);
        if (b != null && b.isActive()) {
            return b;
        }
        return null;
    }

    public boolean isWalkable(Position p) {
        if (!isInside(p)) {
            return false;
        }
        return getTerrain(p).isWalkable() && getBlockAt(p) == null;
    }

        /** Lava di posisi p, atau null kalau tile itu bukan lava. */
    public LavaTile getLavaAt(Position p) {
        return lavaTiles.get(p);
    }

    /** Apakah tile p sedang berbahaya (lava ERUPTING)? Dipakai Player (Visakha). */
    public boolean isDangerous(Position p) {
        LavaTile lava = getLavaAt(p);
        return lava != null && lava.isDangerous();
    }

    /** Power-Up yang masih tersedia di posisi p, atau null. */
    public PowerUp getPowerUpAt(Position p) {
        PowerUp pu = powerUps.get(p);
        if (pu != null && pu.isActive()) {
            return pu;
        }
        return null;
    }

    /**
     * Dipanggil game loop saat Player masuk tile p (F06.3 aturan 1-2).
     * Hanya menerima PowerUpReceiver, jadi enemy tidak bisa mengambil (aturan 3).
     * @return true bila ada Power-Up yang diambil
     */
    public boolean collectPowerUpAt(Position p, PowerUpReceiver receiver) {
        PowerUp pu = getPowerUpAt(p);
        if (pu == null) {
            return false;
        }
        boolean taken = pu.collect(receiver);
        if (taken) {
            powerUps.remove(p);            // aturan 2: hapus dari map
        }
        return taken;
    }

    /**
     * Dipanggil Explosion (Visakha) untuk tile p yang terkena ledakan.
     * Bila block hancur dan boleh menjatuhkan Power-Up, spawner menentukan (30%).
     * @return true bila ada block yang hancur
     */
    public boolean hitBlockAt(Position p, BombType type, PowerUpSpawner spawner) {
        Block b = getBlockAt(p);
        if (b == null) {
            return false;
        }
        boolean destroyed = b.hitBy(type);
        if (destroyed && b.canDropPowerUp()) {
            if (p.equals(hiddenRemote)) {
                addPowerUp(new PowerUp(p, PowerUpType.REMOTE_DETONATOR));   // pasti muncul
            } else {
                spawner.trySpawn(p).ifPresent(this::addPowerUp);
            }
        }
        return destroyed;
    }

    /** Dipanggil game loop (Farel) setiap tick; TIDAK dipanggil saat pause. */
    public void updateMechanics(double delta) {
        for (LavaTile lava : lavaTiles.values()) {
            lava.update(delta);
        }
    }

    public Position getPlayerSpawn() { return playerSpawn; }
    public Position getBossSpawn()   { return bossSpawn; }
    public Position getExit()        { return exit; }
    public Position getHiddenRemote() { return hiddenRemote; }

    public List<Position> getEnemySpawns() {
        return Collections.unmodifiableList(enemySpawns);
    }

    void setTerrain(Position p, TerrainType t)  { grid[p.getY()][p.getX()] = t; }
    void addBlock(Block b)                      { blocks.put(b.getPosition(), b); }
    void addEnemySpawn(Position p)              { enemySpawns.add(p); }
    void setPlayerSpawn(Position p)             { playerSpawn = p; }
    void setBossSpawn(Position p)               { bossSpawn = p; }
    void setExit(Position p)                    { exit = p; }
    void setHiddenRemote(Position p)            { hiddenRemote = p; }
    void addLava(Position p) {
        setTerrain(p, TerrainType.LAVA);
        lavaTiles.put(p, new LavaTile(p));
    }
    void addPowerUp(PowerUp pu) { powerUps.put(pu.getPosition(), pu); }
}