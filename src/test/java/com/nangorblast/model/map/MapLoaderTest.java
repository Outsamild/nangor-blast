package com.nangorblast.model.map;

import com.nangorblast.model.block.Block;
import com.nangorblast.model.block.DestructibleBlock;
import com.nangorblast.model.common.BombType;
import com.nangorblast.model.common.Position;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class MapLoaderTest {

    private GameMap loadRedMountain() throws Exception {
        return MapLoader.load(Path.of("config/maps/red_mountain.txt"));
    }

    @Test
    void spawnsAndExitAreRead() throws Exception {
        GameMap map = loadRedMountain();
        assertEquals(new Position(1, 1), map.getPlayerSpawn());
        assertEquals(new Position(12, 1), map.getExit());
        assertEquals(new Position(9, 7), map.getBossSpawn());
        assertEquals(5, map.getEnemySpawns().size());
    }

    @Test
    void lavaIsWalkable() throws Exception {
        GameMap map = loadRedMountain();
        Position lava = new Position(8, 1);
        assertEquals(TerrainType.LAVA, map.getTerrain(lava));
        assertTrue(map.isWalkable(lava));
    }

    @Test
    void destructibleBlockBecomesWalkableAfterDestroyed() throws Exception {
        GameMap map = loadRedMountain();
        Position d = new Position(4, 1);                      // spek: D di baris 2 kolom 5
        Block block = map.getBlockAt(d);
        assertInstanceOf(DestructibleBlock.class, block);
        assertFalse(map.isWalkable(d));                  // sebelum hancur
        block.hitBy(BombType.NORMAL);
        assertTrue(map.isWalkable(d));                  // sesudah hancur
    }

    @Test
    void outsideMapIsNotWalkable() throws Exception {
        GameMap map = loadRedMountain();
        assertFalse(map.isWalkable(new Position(-1, 0)));
        assertFalse(map.isWalkable(new Position(14, 0)));   // tepat 1 kolom di kanan map
    }

    @Test
    void wrongRowLengthThrows() throws Exception {
        Path tmp = Files.createTempFile("bad", ".txt");
        Files.writeString(tmp, "#####\n");                      // baris kependekan
        assertThrows(InvalidMapException.class, () -> MapLoader.load(tmp));
    }
}