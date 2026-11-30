package com.nangorblast.model.explosion;

import static com.nangorblast.model.explosion.ExplosionTestKit.at;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.nangorblast.model.event.GameEvent;

/** B02 bersama F03: bomb yang ditendang tetap mengikuti mekanisme Explosion. */
class BombKickExplosionTest {

    private static final String CORRIDOR = "#P...........#";

    @Test
    void kickedBombExplodesAtNewPositionAndHitsEnemyFromDistance() {
        ExplosionTestKit k = new ExplosionTestKit("#P........E..#");
        k.walk('d');
        k.press('b');                                   // (2,1)
        k.walk('a');
        k.press('d');                                   // tendang: berhenti di (9,1), sebelum enemy (10,1)
        k.tick(3.2);
        assertEquals(1, k.count(GameEvent.EnemyDefeated.class), "menyerang enemy dari jarak jauh");
        assertEquals(3, k.player.getLives(), "penendang aman");
    }

    @Test
    void bombKickedIntoActiveFireExplodesRightAway() {
        ExplosionTestKit k = new ExplosionTestKit(CORRIDOR);
        k.player.addBombCapacity(1);
        k.press('b');                                   // A (1,1), t = 0
        k.walk('d');
        k.walk('d');
        k.walk('d');                                    // (4,1)
        k.press('b');                                   // B (4,1), t = 0,75
        k.walk('d');                                    // (5,1)
        k.tick(2.0);                                    // t ≈ 3,0: api A di (1,1)-(2,1)
        k.press('a');                                   // tendang B ke kiri, masuk api
        k.tick(0.3);
        assertTrue(k.bombs.getActiveBombs().isEmpty(), "B langsung terpicu oleh api");
        assertEquals(2, k.count(GameEvent.BombDetonated.class));
        assertEquals(3, k.player.getLives());
    }
}
