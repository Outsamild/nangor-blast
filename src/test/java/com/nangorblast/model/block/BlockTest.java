package com.nangorblast.model.block;

import com.nangorblast.model.common.BombType;
import com.nangorblast.model.common.Position;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BlockTest {
    private final Position pos = new Position(1, 1);

    @Test
    void newBlockIsActive() {
        Block b = new DestructibleBlock(pos);
        assertTrue(b.isActive());
    }

    @Test
    void indestructibleNeverBreaks() {
        Block b = new IndestructibleBlock(pos);
        assertFalse(b.hitBy(BombType.NORMAL));
        assertFalse(b.hitBy(BombType.REMOTE));
        assertFalse(b.hitBy(BombType.PUMPED));
        assertTrue(b.isActive());
    }

    @Test
    void destructibleBreaksByAnyBomb() {
        Block b = new DestructibleBlock(pos);
        assertTrue(b.hitBy(BombType.REMOTE));
        assertFalse(b.isActive());
    }

    @Test
    void reinforcedOnlyBreaksByPumped() {
        Block b = new ReinforcedBlock(pos);
        assertFalse(b.hitBy(BombType.NORMAL));
        assertTrue(b.hitBy(BombType.PUMPED));
    }

    @Test
    void destroyedBlockCannotBreakTwice() {
        Block b = new DestructibleBlock(pos);
        b.hitBy(BombType.NORMAL);
        assertFalse(b.hitBy(BombType.NORMAL));
    }
}