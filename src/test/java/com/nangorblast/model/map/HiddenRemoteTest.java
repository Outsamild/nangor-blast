package com.nangorblast.model.map;

import static org.junit.jupiter.api.Assertions.*;

import com.nangorblast.model.common.BombType;
import com.nangorblast.model.common.Position;
import com.nangorblast.model.powerup.PowerUp;
import com.nangorblast.model.powerup.PowerUpSpawner;
import com.nangorblast.model.powerup.PowerUpType;
import java.nio.file.Path;
import java.util.Random;
import org.junit.jupiter.api.Test;

class HiddenRemoteTest {

    private static final Path RED_MOUNTAIN = Path.of("config/maps/red_mountain.txt");

    /** Random palsu yang membuat spawner biasa TIDAK pernah memunculkan power-up. */
    private static final Random NEVER_SPAWN = new Random() {
        @Override
        public double nextDouble() {
            return 0.99;
        }
    };

    @Test
    void redMountainHidesRemoteInDestructibleBlock() throws Exception {
        GameMap map = MapLoader.load(RED_MOUNTAIN, new Random(1));
        Position hidden = map.getHiddenRemote();

        assertNotNull(hidden);                                  // aturan 9: pasti ada
        assertNotNull(map.getBlockAt(hidden));                  // masih tertutup block
        assertTrue(map.getBlockAt(hidden).canDropPowerUp());   // dan block-nya Destructible
    }

    @Test
    void destroyingHiddenBlockAlwaysDropsRemote() throws Exception {
        GameMap map = MapLoader.load(RED_MOUNTAIN, new Random(1));
        Position hidden = map.getHiddenRemote();

        assertTrue(map.hitBlockAt(hidden, BombType.NORMAL, new PowerUpSpawner(NEVER_SPAWN)));   // spawner biasa TIDAK pernah muncul

        PowerUp pu = map.getPowerUpAt(hidden);
        assertNotNull(pu);
        assertEquals(PowerUpType.REMOTE_DETONATOR, pu.getType());
    }

    @Test
    void otherDestructibleStillUsesChance() throws Exception {
        GameMap map = MapLoader.load(RED_MOUNTAIN, new Random(1));
        Position hidden = map.getHiddenRemote();

        Position other = hidden.equals(new Position(4, 1)) ? new Position(4, 8) : new Position(4, 1);

        map.hitBlockAt(other, BombType.NORMAL, new PowerUpSpawner(NEVER_SPAWN));
        assertNull(map.getPowerUpAt(other));                   
    }
}