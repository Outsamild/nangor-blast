package com.nangorblast.model.powerup;

import static org.junit.jupiter.api.Assertions.*;

import com.nangorblast.model.common.Position;
import org.junit.jupiter.api.Test;

class PowerUpTest {

    /** Penerima palsu: hanya mencatat efek, tanpa batas maksimal. */
    private static class FakeReceiver implements PowerUpReceiver {
        int bombs, range, lives;
        double speed;
        boolean remote;

        @Override public void addBombCapacity(int amount) { bombs += amount; }
        @Override public void addBlastRange(int amount) { range += amount; }
        @Override public void addSpeedBonus(double amount) { speed += amount; }
        @Override public void activateRemoteDetonator() { remote = true; }
        @Override public void addLife(int amount) { lives += amount; }
    }

    @Test
    void bombUpAddsOneBombCapacity() {
        FakeReceiver r = new FakeReceiver();
        PowerUp p = new PowerUp(new Position(2, 3), PowerUpType.BOMB_UP);

        assertTrue(p.collect(r));
        assertEquals(1, r.bombs);
        assertFalse(p.isActive());
    }

    @Test
    void cannotBeCollectedTwice() {
        FakeReceiver r = new FakeReceiver();
        PowerUp p = new PowerUp(new Position(1, 1), PowerUpType.HEART);

        assertTrue(p.collect(r));
        assertFalse(p.collect(r));      // ambil kedua kali harus gagal
        assertEquals(1, r.lives);       // nyawa hanya bertambah sekali
    }

    @Test
    void speedUpAddsFiftyPercent() {
        // tulis sendiri: buat FakeReceiver dan PowerUp SPEED_UP,
        // collect, lalu cek r.speed == 0.5
        // petunjuk: untuk double pakai assertEquals(expected, actual, 1e-9)
        FakeReceiver r = new FakeReceiver();
        PowerUp p = new PowerUp(new Position(1, 1), PowerUpType.SPEED_UP);
        assertTrue(p.collect(r));
        assertEquals(0.5, r.speed, 1e-9);
    }

    @Test
    void thereAreExactlyFiveTypes() {
        assertEquals(5, PowerUpType.values().size());
    }
}