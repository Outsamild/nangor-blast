package com.nangorblast.model.map;

import com.nangorblast.model.common.Position;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class LavaTileTest {

    @Test
    void followsSpecCycle() {
        LavaTile lava = new LavaTile(new Position(8, 1));
        assertEquals(LavaState.DORMANT, lava.getState());

        lava.update(2.9);                                   // total 2.9 detik
        assertEquals(LavaState.DORMANT, lava.getState());

        lava.update(0.2);                                   // total 3.1 detik
        assertEquals(LavaState.WARNING, lava.getState());
        assertFalse(lava.isDangerous());                    // peringatan, belum melukai

        lava.update(1.0);                                   // total 4.1 detik
        assertEquals(LavaState.ERUPTING, lava.getState());
        assertTrue(lava.isDangerous());

        lava.update(1.0);                                   // total 5.1 detik
        assertEquals(LavaState.DORMANT, lava.getState());
    }

    @Test
    void eachEruptionGetsNewNumber() {
        LavaTile lava = new LavaTile(new Position(8, 1));
        lava.update(4.5);                                   // erupsi pertama
        long first = lava.getEruptionCount();
        lava.update(0.2);                                   // masih erupsi yang sama
        assertEquals(first, lava.getEruptionCount());
        lava.update(5.0);                                   // satu siklus penuh kemudian
        assertEquals(first + 1, lava.getEruptionCount());
    }

    @Test
    void mapUpdatesAllLava() throws Exception {
        GameMap map = MapLoader.load(Path.of("config/maps/red_mountain.txt"));
        Position lava = new Position(8, 1);
        assertFalse(map.isDangerous(lava));                 // awal: DORMANT
        map.updateMechanics(4.5);                           // masuk ERUPTING
        assertTrue(map.isDangerous(lava));
        assertFalse(map.isDangerous(new Position(1, 1)));   // tile biasa tidak pernah berbahaya
    }
}