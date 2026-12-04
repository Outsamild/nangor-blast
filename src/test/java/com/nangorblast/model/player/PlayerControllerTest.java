package com.nangorblast.model.player;

import static com.nangorblast.model.player.PlayerTestKit.at;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.nangorblast.model.common.DamageSourceIds;
import com.nangorblast.model.common.Direction;
import com.nangorblast.model.enemy.ChaseEnemy;
import com.nangorblast.model.event.GameEvent;
import com.nangorblast.model.powerup.PowerUpType;

class PlayerControllerTest {

    private static final String CORRIDOR = "#P...........#";

    // ---------------- F01.2.1 pergerakan ----------------

    @Test
    void blockedByWallsAndLimitedBySpeed() {
        PlayerTestKit k = new PlayerTestKit(CORRIDOR);
        k.walk('w');
        assertEquals(at(1, 1), k.pos(), "tidak menembus block / batas map");
        k.press('d');
        k.press('d'); // ditekan lagi sebelum jeda gerak habis
        assertEquals(at(2, 1), k.pos(), "gerak dibatasi kecepatan");
        k.tick(0.25);
        k.press('d');
        assertEquals(at(3, 1), k.pos());
        assertEquals(Direction.RIGHT, k.player.getDirection(), "arah terakhir tercatat");
        assertEquals(2, k.count(GameEvent.PlayerMoved.class));
    }

    @Test
    void cannotWalkThroughDestructibleOrReinforcedBlock() {
        PlayerTestKit k = new PlayerTestKit("#PD..........#", "#R...........#");
        k.walk('d');
        k.walk('s');
        assertEquals(at(1, 1), k.pos());
    }

    @Test
    void cannotWalkIntoEnemy() {
        PlayerTestKit k = new PlayerTestKit("#PE..........#");
        k.walk('d');
        assertEquals(at(1, 1), k.pos());
    }

    @Test
    void canWalkOnLavaAndExit() {
        PlayerTestKit k = new PlayerTestKit("#PHX.........#");
        k.walk('d');
        k.walk('d');
        assertEquals(at(3, 1), k.pos());
    }

    @Test
    void speedUpShortensStep() {
        PlayerTestKit k = new PlayerTestKit(CORRIDOR);
        k.player.addSpeedBonus(1.0);
        k.press('d');
        k.tick(0.15); // langkah sekarang 0,125 detik
        k.press('d');
        assertEquals(at(3, 1), k.pos());
    }

    @Test
    void extraMovementRuleFromOtherModuleIsRespected() {
        PlayerTestKit k = new PlayerTestKit(CORRIDOR);
        // seperti yang akan dipasang modul Bomb (F02): tile bomb tidak bisa dimasuki
        k.controller.addMovementRule((player, target, dir) -> target.equals(at(2, 1)));
        k.walk('d');
        assertEquals(at(1, 1), k.pos());
    }

    // ---------------- Power-Up ----------------

    @Test
    void collectsPowerUpWhenEnteringTile() {
        PlayerTestKit k = new PlayerTestKit("#P.f.........#");
        k.walk('d');
        k.walk('d');
        assertEquals(2, k.player.getBlastRange());
        assertNull(k.map.getPowerUpAt(at(3, 1)), "power-up hilang dari map");
        assertEquals(PowerUpType.FIRE_UP, k.first(GameEvent.PowerUpCollected.class).getType());
    }

    // ---------------- F01.2.2 nyawa, lava, respawn ----------------

    @Test
    void eruptingLavaCostsExactlyOneLifeThenRespawnAtSpawn() {
        PlayerTestKit k = new PlayerTestKit("#P.H.........#");
        k.walk('d');
        k.walk('d'); // t = 0,5: berdiri di lava (3,1) yang masih DORMANT
        assertEquals(at(3, 1), k.pos());
        k.tick(3.3); // t = 3,8: WARNING
        assertEquals(3, k.player.getLives(), "WARNING belum melukai");
        k.tick(0.4); // t = 4,2: ERUPTING
        assertEquals(2, k.player.getLives());
        assertEquals(at(1, 1), k.pos(), "respawn di titik spawn");
        assertTrue(k.player.isInvulnerable());
        assertEquals(1, k.count(GameEvent.PlayerRespawned.class));
    }

    @Test
    void sameAttackDamagesOnlyOnce() {
        PlayerTestKit k = new PlayerTestKit(CORRIDOR);
        long attack = DamageSourceIds.next();
        assertTrue(k.controller.damage(k.player, attack));
        k.tick(2); // invulnerable sudah habis
        assertFalse(k.controller.damage(k.player, attack), "serangan yang sama");
        assertTrue(k.controller.damage(k.player, DamageSourceIds.next()), "serangan lain");
        assertEquals(1, k.player.getLives());
    }

    @Test
    void invulnerableForOneAndHalfSecondsAfterRespawn() {
        PlayerTestKit k = new PlayerTestKit(CORRIDOR);
        k.controller.damage(k.player, DamageSourceIds.next());
        k.tick(1.4);
        assertFalse(k.controller.damage(k.player, DamageSourceIds.next()), "masih invulnerable");
        k.tick(0.15);
        assertTrue(k.controller.damage(k.player, DamageSourceIds.next()), "invulnerable habis");
    }

    @Test
    void respawnGoesToNearestFreeTileWhenSpawnTaken() {
        PlayerTestKit k = new PlayerTestKit(CORRIDOR);
        k.walk('d');
        k.walk('d');
        k.walk('d');                                       // (4,1)
        k.enemies.add(new ChaseEnemy(List.of(at(1, 1)))); // enemy berdiri di titik spawn
        k.controller.damage(k.player, DamageSourceIds.next());
        assertEquals(at(2, 1), k.pos());
    }

    @Test
    void outOfLivesPublishesEventAndStopsMovement() {
        PlayerTestKit k = new PlayerTestKit(CORRIDOR);
        for (int i = 0; i < 3; i++) {
            k.controller.damage(k.player, DamageSourceIds.next());
            k.tick(1.6);
        }
        assertFalse(k.player.isAlive());
        assertEquals(1, k.count(GameEvent.PlayerOutOfLives.class));
        k.walk('d');
        assertEquals(0, k.count(GameEvent.PlayerMoved.class), "player mati tidak bisa bergerak");
    }

    @Test
    void resetRestoresPositionAndStats() {
        PlayerTestKit k = new PlayerTestKit(CORRIDOR);
        k.walk('d');
        k.walk('d');
        k.player.addBlastRange(2);
        k.controller.damage(k.player, DamageSourceIds.next());
        k.controller.reset();
        assertEquals(at(1, 1), k.pos());
        assertEquals(3, k.player.getLives());
        assertEquals(1, k.player.getBlastRange());
    }

    @Test
    void playerListCannotBeModifiedFromOutside() {
        PlayerTestKit k = new PlayerTestKit(CORRIDOR);
        boolean rejected = false;
        try {
            k.controller.getPlayers().add(new Player("Penyusup", at(2, 1)));
        } catch (UnsupportedOperationException e) {
            rejected = true;
        }
        assertTrue(rejected, "information hiding: daftar player tidak bisa diubah dari luar");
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
    void inputAndGameLoopThreadsRunTogetherSafely() throws InterruptedException {
        PlayerTestKit k = new PlayerTestKit(CORRIDOR, "#............#", "#...H........#");
        ErrorHolder errors = new ErrorHolder();

        Thread loop = new Thread(() -> {
            try {
                while (!Thread.currentThread().isInterrupted()) {
                    k.map.updateMechanics(0.01);
                    k.controller.update(0.01);
                }
            } catch (RuntimeException e) {
                errors.set(e);
            }
        }, "game-loop");
        Thread input = new Thread(() -> {
            try {
                char[] keys = {'d', 's', 'a', 'w', 'd', 'd', 's'};
                for (int i = 0; i < 20000; i++) {
                    k.press(keys[i % keys.length]);
                }
            } catch (RuntimeException e) {
                errors.set(e);
            }
        }, "input");

        loop.start();
        input.start();
        input.join();       // tunggu thread input selesai (materi Thread Join)
        loop.interrupt();   // minta game loop berhenti (materi Interrupts)
        loop.join();

        assertNull(errors.get());
        assertTrue(k.map.isWalkable(k.pos()), "player tidak pernah berada di tile terlarang");
    }

    @Test
    void simultaneousAttacksCostOnlyOneLife() throws InterruptedException {
        PlayerTestKit k = new PlayerTestKit(CORRIDOR);
        Thread[] attackers = new Thread[8];
        for (int i = 0; i < attackers.length; i++) {
            attackers[i] = new Thread(() -> k.controller.damage(k.player, DamageSourceIds.next()), "enemy-" + i);
        }
        for (Thread t : attackers) {
            t.start();
        }
        for (Thread t : attackers) {
            t.join();
        }
        assertEquals(2, k.player.getLives(), "invulnerable langsung aktif setelah serangan pertama");
    }
}
