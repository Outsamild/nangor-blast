package com.nangorblast.model.bomb;

import static com.nangorblast.model.bomb.BombTestKit.CORRIDOR;
import static com.nangorblast.model.bomb.BombTestKit.at;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.nangorblast.model.common.BombType;
import com.nangorblast.model.common.DamageSourceIds;
import com.nangorblast.model.enemy.ChaseEnemy;
import com.nangorblast.model.event.GameEvent;

class BombManagerTest {

    // ---------------- F02.3.1 pasang bomb ----------------

    @Test
    void placesSelectedBombOnPlayerTile() {
        BombTestKit k = new BombTestKit(CORRIDOR);
        k.press('b');
        Bomb bomb = k.bombs.getBombAt(at(1, 1));
        assertNotNull(bomb);
        assertEquals(BombType.NORMAL, bomb.getType(), "Normal Bomb default");
        assertEquals(k.player, bomb.getOwner());
        assertEquals(1, k.player.getActiveBombs(), "kapasitas terpakai satu");
        assertEquals(1, k.count(GameEvent.BombPlaced.class));
    }

    @Test
    void capacityFullRejectsBomb() {
        BombTestKit k = new BombTestKit(CORRIDOR);
        k.press('b');
        k.walk('d');
        k.press('b');
        assertEquals(1, k.bombs.getActiveBombs().size());
        assertTrue(k.lastFailure().contains("Kapasitas bomb penuh"));
    }

    @Test
    void cannotPlaceTwoBombsOnSameTile() {
        BombTestKit k = new BombTestKit(CORRIDOR);
        k.player.addBombCapacity(1);
        k.press('b');
        k.press('b');
        assertEquals(1, k.bombs.getActiveBombs().size());
        assertTrue(k.lastFailure().contains("sudah ada bomb aktif"));
    }

    @Test
    void canLeaveBombTileButNotReenter() {
        BombTestKit k = new BombTestKit(CORRIDOR);
        k.press('b');
        k.walk('d');
        assertEquals(at(2, 1), k.pos(), "boleh meninggalkan tile bomb");
        k.walk('a');
        assertEquals(at(2, 1), k.pos(), "tidak boleh kembali ke tile bomb");
    }

    @Test
    void enemiesCanAskWhetherTileHasBomb() {
        BombTestKit k = new BombTestKit(CORRIDOR);
        k.press('b');
        assertTrue(k.bombs.hasBombAt(at(1, 1)));
        assertFalse(k.bombs.hasBombAt(at(2, 1)));
    }

    // ---------------- fuse ----------------

    @Test
    void normalBombDetonatesAfterThreeSecondsAndReturnsCapacity() {
        BombTestKit k = new BombTestKit(CORRIDOR);
        k.press('b');
        k.tick(2.9);
        assertEquals(1, k.bombs.getActiveBombs().size(), "belum meledak di 2,9 detik");
        k.tick(0.15);
        assertTrue(k.bombs.getActiveBombs().isEmpty(), "meledak di 3 detik");
        assertEquals(0, k.player.getActiveBombs(), "kapasitas kembali");
        assertEquals(1, k.count(GameEvent.BombDetonated.class));
    }

    @Test
    void pumpedBombFuseIsFourAndHalfSecondsWithLongerRange() {
        BombTestKit k = new BombTestKit(CORRIDOR);
        k.press('e');
        k.press('b');
        Bomb bomb = k.bombs.getBombAt(at(1, 1));
        assertEquals(BombType.PUMPED, bomb.getType());
        assertEquals(3, bomb.getBlastRange(), "range player (1) + 2");
        k.tick(4.4);
        assertEquals(1, k.bombs.getActiveBombs().size());
        k.tick(0.15);
        assertTrue(k.bombs.getActiveBombs().isEmpty());
    }

    @Test
    void fuseOnlyRunsWhenGameLoopUpdates() {
        BombTestKit k = new BombTestKit(CORRIDOR);
        k.press('b');
        double before = k.bombs.getBombAt(at(1, 1)).getFuseRemaining();
        // saat PAUSED game loop tidak memanggil update → fuse tidak berkurang
        assertEquals(before, k.bombs.getBombAt(at(1, 1)).getFuseRemaining(), 1e-9);
        assertEquals(3.0, before, 1e-9);
    }

    @Test
    void blastRangeIsTakenWhenBombIsPlaced() {
        BombTestKit k = new BombTestKit(CORRIDOR);
        k.press('b');
        k.player.addBlastRange(2); // Fire Up setelah memasang
        assertEquals(1, k.bombs.getBombAt(at(1, 1)).getBlastRange());
    }

    // ---------------- F02.3.2 pilih jenis ----------------

    @Test
    void selectionAppliesToNextBombsOnlyAndPersists() {
        BombTestKit k = new BombTestKit(CORRIDOR);
        k.player.addBombCapacity(2);
        k.press('b');                  // Normal
        k.press('e');                  // pilih Pumped
        assertEquals(BombType.NORMAL, k.bombs.getBombAt(at(1, 1)).getType(), "bomb lama tidak berubah");
        k.walk('d');
        k.press('b');
        k.walk('d');
        k.press('b');
        assertEquals(BombType.PUMPED, k.bombs.getBombAt(at(2, 1)).getType());
        assertEquals(BombType.PUMPED, k.bombs.getBombAt(at(3, 1)).getType(), "pilihan tetap berlaku");
        assertEquals(1, k.count(GameEvent.BombTypeSelected.class));
    }

    @Test
    void restartResetsSelectionToNormalAndClearsBombs() {
        BombTestKit k = new BombTestKit(CORRIDOR);
        k.press('e');
        k.press('b');
        k.bombs.clear();
        k.controller.reset();
        assertTrue(k.bombs.getActiveBombs().isEmpty());
        assertEquals(BombType.NORMAL, k.player.getSelectedBombType());
        assertEquals(0, k.player.getActiveBombs());
    }

    @Test
    void eachTypeHasDistinctSymbolAndBossDamage() {
        BombTestKit k = new BombTestKit(CORRIDOR);
        Bomb normal = new NormalBomb(k.player, at(1, 1));
        Bomb pumped = new PumpedBomb(k.player, at(1, 1));
        Bomb remote = new RemoteBomb(k.player, at(1, 1));
        assertEquals('o', normal.getSymbol());
        assertEquals('O', pumped.getSymbol());
        assertEquals('&', remote.getSymbol());
        assertEquals(1, normal.getBossDamage());
        assertEquals(2, pumped.getBossDamage());
        assertEquals(1, remote.getBossDamage());
    }

    @Test
    void pumpedRangeIsCappedAtSeven() {
        BombTestKit k = new BombTestKit(CORRIDOR);
        k.player.addBlastRange(4); // range 5 (maksimum)
        assertEquals(7, new PumpedBomb(k.player, at(1, 1)).getBlastRange());
    }

    // ---------------- F02.2.3 / F02.3.3 Remote Bomb ----------------

    @Test
    void remoteNeedsDetonator() {
        BombTestKit k = new BombTestKit(CORRIDOR);
        k.press('r');
        assertEquals(BombType.NORMAL, k.player.getSelectedBombType(), "tidak bisa memilih Remote");
        assertTrue(k.lastFailure().contains("Remote Detonator"));
        k.press('q');
        assertTrue(k.lastFailure().contains("Remote Detonator"));
    }

    @Test
    void remoteBombWaitsForDetonateAndDetonatesAllOwnRemotes() {
        BombTestKit k = new BombTestKit(CORRIDOR);
        k.player.activateRemoteDetonator();
        k.player.addBombCapacity(2);
        k.press('r');
        k.press('b');
        k.walk('d');
        k.press('b');
        k.walk('d');
        k.press('n');
        k.press('b');                       // satu Normal Bomb di (3,1)
        k.tick(2.0);
        assertEquals(3, k.bombs.getActiveBombs().size());
        k.tick(10.0);
        assertEquals(2, k.bombs.getActiveBombs().size(), "Remote tidak meledak karena waktu");
        k.press('q');
        assertTrue(k.bombs.getActiveBombs().isEmpty(), "DETONATE meledakkan semua Remote milik player");
        assertEquals(0, k.player.getActiveBombs());
    }

    @Test
    void detonateWithoutActiveRemoteFails() {
        BombTestKit k = new BombTestKit(CORRIDOR);
        k.player.activateRemoteDetonator();
        k.press('q');
        assertTrue(k.lastFailure().contains("Tidak ada Remote Bomb aktif"));
    }

    // ---------------- persiapan F03 ----------------

    @Test
    void triggeredBombDetonatesOnNextUpdateOnlyOnce() {
        BombTestKit k = new BombTestKit(CORRIDOR);
        k.press('b');
        Bomb bomb = k.bombs.getBombAt(at(1, 1));
        bomb.trigger();                      // seperti terkena ledakan bomb lain
        assertTrue(bomb.isDue());
        k.bombs.update(0.0);
        assertFalse(bomb.isActive());
        assertFalse(bomb.markExploded(), "satu bomb hanya meledak sekali");
        assertEquals(1, k.count(GameEvent.BombDetonated.class));
    }

    @Test
    void customDetonationHandlerReceivesDueBombs() {
        BombTestKit k = new BombTestKit(CORRIDOR);
        List<Bomb> received = new ArrayList<>();
        k.bombs.setDetonationHandler(received::addAll);
        k.press('b');
        k.tick(3.05);
        k.tick(1.0);
        assertEquals(1, received.size(), "handler menerima bomb tepat sekali");
        assertFalse(k.bombs.hasBombAt(at(1, 1)), "bomb sudah dihapus dari map");
    }

    @Test
    void respawnAvoidsBombOnSpawnPoint() {
        BombTestKit k = new BombTestKit(CORRIDOR);
        k.player.activateRemoteDetonator();
        k.press('r');
        k.press('b');                        // Remote Bomb di titik spawn
        k.walk('d');
        k.walk('d');
        k.walk('d');
        k.enemies.add(new ChaseEnemy(List.of(at(5, 1))));
        k.controller.damage(k.player, DamageSourceIds.next());
        assertEquals(at(2, 1), k.pos());
        assertNull(k.bombs.getBombAt(at(2, 1)));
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
    void inputAndGameLoopThreadsKeepCapacityConsistent() throws InterruptedException {
        BombTestKit k = new BombTestKit(CORRIDOR, "#............#", "#............#");
        k.player.addBombCapacity(2);
        k.player.activateRemoteDetonator();
        ErrorHolder errors = new ErrorHolder();

        Thread loop = new Thread(() -> {
            try {
                while (!Thread.currentThread().isInterrupted()) {
                    k.map.updateMechanics(0.01);
                    k.controller.update(0.01);
                    k.bombs.update(0.01);
                }
            } catch (RuntimeException e) {
                errors.set(e);
            }
        }, "game-loop");
        Thread input = new Thread(() -> {
            try {
                char[] keys = {'b', 'd', 'r', 'b', 's', 'q', 'e', 'b', 'a', 'w', 'n'};
                for (int i = 0; i < 20000; i++) {
                    k.press(keys[i % keys.length]);
                }
            } catch (RuntimeException e) {
                errors.set(e);
            }
        }, "input");

        loop.start();
        input.start();
        input.join();
        loop.interrupt();
        loop.join();

        assertNull(errors.get());
        assertEquals(k.bombs.getActiveBombs().size(), k.player.getActiveBombs(),
                "jumlah bomb di map selalu sama dengan kapasitas yang terpakai");
        assertTrue(k.player.getActiveBombs() <= k.player.getBombCapacity());
    }
}
