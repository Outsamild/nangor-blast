package com.nangorblast.model.explosion;

import static com.nangorblast.model.explosion.ExplosionTestKit.at;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.nangorblast.model.enemy.Enemy;
import com.nangorblast.model.event.GameEvent;
import com.nangorblast.model.map.GameMap;

class ExplosionManagerTest {

    private static final String CORRIDOR = "#P...........#";

    // ---------------- penyebaran (F03.2 poin 1, 2, 7-11) ----------------

    @Test
    void spreadsInPlusShapeAndStopsAtBlocksWithoutBurningThem() {
        GameMap map = ExplosionTestKit.load(
                "#...#........#",
                "#R..P.D......#",
                "#...#........#");
        BlastResult r = new BlastPropagator().compute(at(4, 2), 3, map);
        assertEquals(Set.of(at(4, 2), at(3, 2), at(2, 2), at(5, 2)), r.getArea());
        assertTrue(r.getBlocksHit().containsAll(List.of(at(1, 2), at(6, 2), at(4, 1), at(4, 3))));
    }

    @Test
    void rangeLimitsSpread() {
        GameMap map = ExplosionTestKit.load(CORRIDOR);
        BlastResult r = new BlastPropagator().compute(at(5, 1), 2, map);
        assertEquals(Set.of(at(3, 1), at(4, 1), at(5, 1), at(6, 1), at(7, 1)), r.getArea());
    }

    @Test
    void normalBombDestroysDestructibleButNotReinforced() {
        ExplosionTestKit k = new ExplosionTestKit("#R.P.D.......#");
        k.player.addBlastRange(1);                 // range 2: sampai R (1,1) dan D (5,1)
        k.press('b');
        k.tick(3.05);
        assertNull(k.map.getBlockAt(at(5, 1)), "Destructible hancur");
        assertNotNull(k.map.getBlockAt(at(1, 1)), "Reinforced tidak hancur oleh Normal Bomb");
        assertEquals(1, k.count(GameEvent.BlockDestroyed.class));
    }

    @Test
    void pumpedBombDestroysReinforcedAndTileBecomesWalkable() {
        ExplosionTestKit k = new ExplosionTestKit("#R.P.........#");
        k.press('e');
        k.press('b');                              // range 3 dari (3,1)
        for (int i = 0; i < 4; i++) {
            k.walk('d');                           // menjauh ke (7,1)
        }
        k.tick(3.5);
        assertNull(k.map.getBlockAt(at(1, 1)));
        assertTrue(k.map.isWalkable(at(1, 1)));
        assertEquals(3, k.player.getLives(), "di luar jangkauan");
    }

    @Test
    void passesLavaAndExitButLeavesPowerUps() {
        ExplosionTestKit k = new ExplosionTestKit("#P.HfX.......#");
        k.player.addBlastRange(4);
        k.walk('d');                               // (2,1)
        k.press('b');
        k.walk('a');
        k.tick(2.8);
        assertTrue(k.explosions.getExplosionTiles().containsAll(Set.of(at(3, 1), at(4, 1), at(5, 1))));
        assertNotNull(k.map.getPowerUpAt(at(4, 1)), "Power-Up tidak terkena ledakan");
    }

    // ---------------- durasi & kapasitas ----------------

    @Test
    void fireLastsHalfSecondThenCapacityReturns() {
        ExplosionTestKit k = new ExplosionTestKit(CORRIDOR);
        k.press('b');
        k.walk('d');
        k.walk('d');
        k.walk('d');                               // (4,1), t = 0,75
        k.tick(2.3);                               // t = 3,05: meledak
        assertTrue(k.explosions.isExplosionAt(at(1, 1)));
        assertEquals(1, k.player.getActiveBombs(), "kapasitas belum kembali selama api menyala");
        k.tick(0.4);                               // t = 3,45
        assertTrue(k.explosions.isExplosionAt(at(1, 1)));
        k.tick(0.1);                               // t = 3,55
        assertFalse(k.explosions.isExplosionAt(at(1, 1)), "padam setelah 0,5 detik");
        assertEquals(0, k.player.getActiveBombs());
        assertEquals(1, k.count(GameEvent.ExplosionEnded.class));
    }

    // ---------------- player (F03.2 poin 3-4) ----------------

    @Test
    void ownBombHurtsOnceAndRespawnIsOutsideFire() {
        ExplosionTestKit k = new ExplosionTestKit(CORRIDOR);
        k.press('b');
        k.tick(3.05);
        assertEquals(2, k.player.getLives(), "tidak kebal terhadap bomb sendiri");
        assertFalse(k.explosions.isExplosionAt(k.pos()), "respawn tidak di dalam api");
        k.tick(0.45);
        assertEquals(2, k.player.getLives(), "satu ledakan hanya melukai sekali");
    }

    @Test
    void walkingIntoActiveFireHurts() {
        ExplosionTestKit k = new ExplosionTestKit(CORRIDOR);
        k.player.activateRemoteDetonator();
        k.walk('d');
        k.walk('d');                               // (3,1)
        k.press('r');
        k.press('b');                              // Remote Bomb di (3,1), api (2..4,1)
        k.walk('d');
        k.walk('d');                               // (5,1)
        k.press('q');                              // ledakkan
        assertEquals(3, k.player.getLives());
        k.press('a');                              // masuk ke (4,1) yang terbakar
        k.tick(0.1);
        assertEquals(2, k.player.getLives());
    }

    @Test
    void invulnerablePlayerIsNotHurt() {
        ExplosionTestKit k = new ExplosionTestKit(CORRIDOR);
        k.press('b');
        k.tick(3.05);                              // terluka, respawn, kebal 1,5 detik
        int lives = k.player.getLives();
        assertTrue(k.player.isInvulnerable());
        k.player.addBombCapacity(1);               // bomb pertama masih dihitung selama apinya menyala
        k.player.activateRemoteDetonator();
        k.press('r');
        k.press('b');
        k.press('q');                              // ledakan kedua tepat di posisi player
        assertTrue(k.explosions.isExplosionAt(k.pos()), "ledakan kedua benar-benar terjadi");
        assertEquals(lives, k.player.getLives());
    }

    // ---------------- enemy & boss (F03.2 poin 5) ----------------

    @Test
    void normalEnemyDiesAndScoreEventIsPublished() {
        ExplosionTestKit k = new ExplosionTestKit("#P..E........#");
        k.walk('d');
        k.walk('d');                               // (3,1) di sebelah enemy
        k.press('b');
        k.walk('a');
        k.walk('a');                               // (1,1), aman
        k.tick(3.0);
        Enemy enemy = k.enemies.get(0);
        assertFalse(enemy.isActive());
        assertEquals(1, k.count(GameEvent.EnemyDefeated.class));
        assertEquals(3, k.player.getLives());
    }

    @Test
    void enemyBehindBlockIsSafe() {
        ExplosionTestKit k = new ExplosionTestKit("#P.DE........#");
        k.player.addBlastRange(4);
        k.walk('d');                               // (2,1)
        k.press('b');
        k.walk('a');
        k.tick(3.0);
        assertTrue(k.enemies.get(0).isActive(), "ledakan berhenti di block");
    }

    @Test
    void vulnerableBossTakesTwoFromPumpedOnlyOnce() {
        ExplosionTestKit k = new ExplosionTestKit(true, "#P.B.........#");
        k.walk('d');                               // (2,1)
        k.press('e');
        k.press('b');
        k.walk('a');
        k.tick(4.8);
        assertEquals(6, k.enemies.get(0).getHealth(), "Pumped = 2 damage, sekali walau api 0,5 detik");
    }

    @Test
    void bossIgnoresExplosionWhenNotVulnerable() {
        ExplosionTestKit k = new ExplosionTestKit(false, "#P.B.........#");
        k.walk('d');
        k.press('b');
        k.walk('a');
        k.tick(3.1);
        assertEquals(8, k.enemies.get(0).getHealth());
    }

    // ---------------- ledakan berantai (F02.3 poin 7, F03.2 poin 6) ----------------

    @Test
    void chainReactionDetonatesEachBombExactlyOnce() {
        ExplosionTestKit k = new ExplosionTestKit(CORRIDOR);
        k.player.addBombCapacity(1);
        k.press('b');                              // A (1,1), t = 0
        k.walk('d');
        k.press('b');                              // B (2,1), t = 0,25
        for (int i = 0; i < 4; i++) {
            k.walk('d');                           // (6,1), t = 1,25
        }
        k.tick(1.85);                              // t = 3,1: A meledak dan memicu B
        assertTrue(k.bombs.getActiveBombs().isEmpty(), "B ikut meledak");
        assertEquals(2, k.count(GameEvent.BombDetonated.class));
        assertTrue(k.explosions.isExplosionAt(at(3, 1)), "api B mencapai (3,1)");
        k.tick(1.0);
        assertEquals(0, k.player.getActiveBombs(), "kapasitas kedua bomb kembali");
        assertEquals(3, k.player.getLives());
    }

    @Test
    void restartClearsFire() {
        ExplosionTestKit k = new ExplosionTestKit(CORRIDOR);
        k.player.activateRemoteDetonator();
        k.press('r');
        k.press('b');
        k.walk('d');
        k.walk('d');
        k.press('q');
        assertFalse(k.explosions.getExplosionTiles().isEmpty());
        k.explosions.clear();
        k.bombs.clear();
        k.controller.reset();
        assertTrue(k.explosions.getExplosionTiles().isEmpty());
    }

    // ---------------- concurrency ----------------

    /** Menyimpan error dari thread lain (synchronized, seperti SynchronizedCounter). */
    private static class ErrorHolder {
        private Throwable error;

        synchronized void set(Throwable t) {
            error = t;
        }

        synchronized Throwable get() {
            return error;
        }
    }

    @Test
    void inputAndGameLoopRunTogetherWithoutDeadlock() throws InterruptedException {
        ExplosionTestKit k = new ExplosionTestKit(CORRIDOR, "#............#", "#............#");
        k.player.addBombCapacity(2);
        k.player.activateRemoteDetonator();
        ErrorHolder errors = new ErrorHolder();

        Thread loop = new Thread(() -> {
            try {
                while (!Thread.currentThread().isInterrupted()) {
                    k.map.updateMechanics(0.01);
                    k.controller.update(0.01);
                    k.explosions.update(0.01);
                    k.bombs.update(0.01);
                }
            } catch (RuntimeException e) {
                errors.set(e);
            }
        }, "game-loop");
        Thread input = new Thread(() -> {
            try {
                char[] keys = {'r', 'b', 'd', 'q', 'n', 'b', 's', 'e', 'b', 'a', 'q', 'w'};
                for (int i = 0; i < 20000; i++) {
                    k.press(keys[i % keys.length]);
                }
            } catch (RuntimeException e) {
                errors.set(e);
            }
        }, "input");

        loop.start();
        input.start();
        input.join(10000);
        assertFalse(input.isAlive(), "thread input macet: kemungkinan deadlock");
        loop.interrupt();
        loop.join(10000);
        assertFalse(loop.isAlive(), "thread game loop macet: kemungkinan deadlock");

        assertNull(errors.get());
        int bombsOnMap = k.bombs.getActiveBombs().size();
        int fires = k.explosions.getActiveExplosions().size();
        assertEquals(bombsOnMap + fires, k.player.getActiveBombs(),
                "kapasitas terpakai = bomb di map + api yang masih menyala");
    }
}
