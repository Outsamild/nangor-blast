package com.nangorblast.model.enemy;

import static org.junit.jupiter.api.Assertions.*;

import com.nangorblast.model.common.Position;
import java.util.List;
import org.junit.jupiter.api.Test;

class EnemyTest {

    @Test
    void chaseEnemyIsDefeatedByOneHit() {
        ChaseEnemy e = new ChaseEnemy(List.of(new Position(1, 1), new Position(2, 1)));
        assertTrue(e.isActive());

        assertTrue(e.takeDamage(1, 0L));
        assertTrue(e.isDefeated());
        assertFalse(e.isActive());
        assertFalse(e.takeDamage(1, 0L));        // sudah kalah, tidak bisa kena lagi
    }

    @Test
    void hadesStartsWithEightHealthInPhaseOne() {
        Hades h = new Hades(new Position(9, 7));
        assertEquals(8, h.getHealth());
        assertEquals(1, h.getCurrentPhase());
        assertEquals(500, h.getScoreValue());
    }

    @Test
    void hadesIgnoresDamageWhenNotVulnerable() {
        Hades h = new Hades(new Position(9, 7));
        assertFalse(h.isVulnerable());
        assertFalse(h.takeDamage(1, 0L));
        assertEquals(8, h.getHealth());
    }
}
