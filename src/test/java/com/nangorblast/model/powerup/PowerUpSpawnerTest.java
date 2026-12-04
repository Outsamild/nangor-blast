package com.nangorblast.model.powerup;

import static org.junit.jupiter.api.Assertions.*;

import com.nangorblast.model.common.Position;
import java.util.Optional;
import java.util.Random;
import org.junit.jupiter.api.Test;

class PowerUpSpawnerTest {

    @Test
    void spawnRateIsAboutThirtyPercent() {
        PowerUpSpawner spawner = new PowerUpSpawner(new Random(123));   // seed tetap, angka bebas
        int trials = 10_000;
        int spawned = 0;

        for (int i = 0; i < trials; i++) {
            if (spawner.trySpawn(new Position(0, 0)).isPresent()) {
                spawned++;
            }
        }

        double rate = (double) spawned / trials;
        assertEquals(0.3, rate, 0.02);      // 30% dengan toleransi 2%
    }

    @Test
    void spawnedPowerUpIsAtGivenPositionAndActive() {
        PowerUpSpawner spawner = new PowerUpSpawner(new Random(7));
        Position pos = new Position(4, 2);

        Optional<PowerUp> result = Optional.empty();
        while (result.isEmpty()) {          // ulangi sampai ada yang muncul
            result = spawner.trySpawn(pos);
        }

        PowerUp p = result.get();
        assertEquals(pos, p.getPosition());
        assertTrue(p.isActive());
    }
}