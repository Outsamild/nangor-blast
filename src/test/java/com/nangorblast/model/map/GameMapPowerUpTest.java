package com.nangorblast.model.map;

import static org.junit.jupiter.api.Assertions.*;

import com.nangorblast.model.block.DestructibleBlock;
import com.nangorblast.model.block.IndestructibleBlock;
import com.nangorblast.model.common.BombType;
import com.nangorblast.model.common.Position;
import com.nangorblast.model.powerup.PowerUpReceiver;
import com.nangorblast.model.powerup.PowerUpSpawner;
import java.util.Random;
import org.junit.jupiter.api.Test;

class GameMapPowerUpTest {

    /** Random palsu: nextDouble() selalu 0.0, jadi PASTI di bawah 0.3 (muncul). */
    private static final Random ALWAYS_SPAWN = new Random() {
        @Override
        public double nextDouble() {
            return 0.0;
        }
    };

    /** Random palsu: nextDouble() selalu 0.99, jadi PASTI tidak muncul. */
    private static final Random NEVER_SPAWN = new Random() {
        @Override
        public double nextDouble() {
            return 0.99;
        }
    };

    /** Penerima kosong: test ini hanya peduli power-up terambil atau tidak. */
    private static final PowerUpReceiver DUMMY = new PowerUpReceiver() {
        @Override public void addBombCapacity(int amount) { }
        @Override public void addBlastRange(int amount) { }
        @Override public void addSpeedBonus(double amount) { }
        @Override public void activateRemoteDetonator() { }
        @Override public void addLife(int amount) { }
    };

    @Test
    void destroyedDestructibleCanDropPowerUp() {
        GameMap map = new GameMap();
        Position p = new Position(3, 3);
        map.addBlock(new DestructibleBlock(p));

        assertTrue(map.hitBlockAt(p, BombType.NORMAL, new PowerUpSpawner(ALWAYS_SPAWN)));
        assertNotNull(map.getPowerUpAt(p));             // power-up muncul di p
        assertTrue(map.isWalkable(p));         // aturan 4: tile bisa dilalui
    }

    @Test
    void noPowerUpWhenRandomSaysNo() {
        GameMap map = new GameMap();
        Position p = new Position(3, 3);
        map.addBlock(new DestructibleBlock(p));

        map.hitBlockAt(p, BombType.NORMAL, new PowerUpSpawner(NEVER_SPAWN));
        assertNull(map.getPowerUpAt(p));
    }

    @Test
    void indestructibleNeverDropsPowerUp() {
        GameMap map = new GameMap();
        Position p = new Position(2, 2);
        map.addBlock(new IndestructibleBlock(p));

        assertFalse(map.hitBlockAt(p, BombType.PUMPED, new PowerUpSpawner(ALWAYS_SPAWN)));
        assertNull(map.getPowerUpAt(p));
    }

    @Test
    void collectedPowerUpIsRemovedFromMap() {
        GameMap map = new GameMap();
        Position p = new Position(3, 3);
        map.addBlock(new DestructibleBlock(p));
        map.hitBlockAt(p, BombType.NORMAL, new PowerUpSpawner(ALWAYS_SPAWN));

        assertTrue(map.collectPowerUpAt(p, DUMMY));
        assertNull(map.getPowerUpAt(p));                 // aturan 2
        assertFalse(map.collectPowerUpAt(p, DUMMY));      // tidak bisa diambil lagi
    }
}