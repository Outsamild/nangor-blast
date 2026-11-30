package com.nangorblast.model.bomb;

import static com.nangorblast.model.bomb.BombTestKit.at;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.nangorblast.model.common.Direction;
import com.nangorblast.model.event.GameEvent;
import com.nangorblast.model.player.Player;

class BombKickTest {

    private static final String CORRIDOR = "#P...........#";

    /** Pasang bomb di (2,1), lalu mundur ke (1,1) sehingga bomb ada tepat di kanan player. */
    private static Bomb placeBombRightOfPlayer(BombTestKit k) {
        k.walk('d');
        k.press('b');
        k.walk('a');
        return k.bombs.getBombAt(at(2, 1));
    }

    @Test
    void walkingIntoBombKicksItUntilWall() {
        BombTestKit k = new BombTestKit(CORRIDOR);
        Bomb bomb = placeBombRightOfPlayer(k);
        k.press('d');                                   // jalan ke arah bomb = tendang
        assertEquals(at(1, 1), k.pos(), "penendang tidak ikut pindah");
        assertTrue(bomb.isSliding());
        assertEquals(1, k.count(GameEvent.BombKicked.class));
        k.tick(2.0);
        assertEquals(at(12, 1), bomb.getPosition(), "berhenti tepat sebelum dinding");
        assertFalse(bomb.isSliding());
        assertTrue(k.bombs.hasBombAt(at(12, 1)));
        assertFalse(k.bombs.hasBombAt(at(2, 1)), "tile lama sudah kosong");
    }

    @Test
    void slidingBombKeepsItsFuseAndDetonatesWhereItStops() {
        BombTestKit k = new BombTestKit(CORRIDOR);
        Bomb bomb = placeBombRightOfPlayer(k);          // dipasang di t = 0,25
        k.press('d');
        k.tick(2.95);                                   // t ≈ 3,45
        assertFalse(bomb.isActive(), "fuse tetap berjalan selama meluncur");
        assertEquals(at(12, 1), bomb.getPosition());
        assertEquals(0, k.player.getActiveBombs());
    }

    @Test
    void stopsBeforeEnemy() {
        BombTestKit k = new BombTestKit("#P......E....#");
        Bomb bomb = placeBombRightOfPlayer(k);
        k.press('d');
        k.tick(1.0);
        assertEquals(at(7, 1), bomb.getPosition());
    }

    @Test
    void stopsBeforeBlock() {
        BombTestKit k = new BombTestKit("#P.....D.....#");
        Bomb bomb = placeBombRightOfPlayer(k);
        k.press('d');
        k.tick(1.0);
        assertEquals(at(6, 1), bomb.getPosition());
    }

    @Test
    void stopsBeforeAnotherBomb() {
        BombTestKit k = new BombTestKit(CORRIDOR);
        k.player.addBombCapacity(1);
        k.player.activateRemoteDetonator();
        for (int i = 0; i < 5; i++) {
            k.walk('d');                                // (6,1)
        }
        k.press('r');
        k.press('b');                                   // Remote Bomb di (6,1)
        for (int i = 0; i < 4; i++) {
            k.walk('a');                                // kembali ke (2,1)
        }
        k.press('n');
        k.press('b');                                   // Normal Bomb di (2,1)
        k.walk('a');                                    // (1,1)
        k.press('d');
        k.tick(1.0);
        assertEquals(at(5, 1), k.bombs.getBombAt(at(5, 1)).getPosition());
        assertNotNull(k.bombs.getBombAt(at(6, 1)), "bomb yang tertabrak tidak bergerak");
    }

    @Test
    void stopsBeforeAnotherPlayer() {
        BombTestKit k = new BombTestKit(CORRIDOR);
        Player other = new Player("Pemain 2", at(8, 1));
        k.controller.addPlayer(other);
        Bomb bomb = placeBombRightOfPlayer(k);
        k.press('d');
        k.tick(1.0);
        assertEquals(at(7, 1), bomb.getPosition());
    }

    @Test
    void kickIntoObstacleDoesNothing() {
        BombTestKit k = new BombTestKit("#P.D.........#");
        Bomb bomb = placeBombRightOfPlayer(k);
        k.press('d');
        assertFalse(bomb.isSliding());
        assertEquals(at(2, 1), bomb.getPosition());
        assertEquals(0, k.count(GameEvent.BombKicked.class));
        assertEquals(at(1, 1), k.pos(), "player tetap tidak bisa masuk tile bomb");
    }

    @Test
    void kickCanBeDisabled() {
        BombTestKit k = new BombTestKit(CORRIDOR);
        k.bombs.setKickEnabled(false);
        Bomb bomb = placeBombRightOfPlayer(k);
        k.press('d');
        k.tick(0.5);
        assertEquals(at(2, 1), bomb.getPosition());
    }

    @Test
    void slidingBombBlocksPlayerAndCannotBeKickedAgain() {
        BombTestKit k = new BombTestKit(CORRIDOR);
        Bomb bomb = placeBombRightOfPlayer(k);
        assertTrue(k.bombs.kick(k.player, bomb, Direction.RIGHT));
        assertFalse(k.bombs.kick(k.player, bomb, Direction.LEFT), "sedang meluncur");
        k.tick(0.15);                                   // bomb sudah di (3,1)
        k.walk('d');                                    // player ke (2,1)
        k.walk('d');                                    // tile berikutnya mungkin bomb → tidak bisa masuk
        assertFalse(k.pos().equals(bomb.getPosition()), "player tidak pernah menempati tile bomb");
    }

    @Test
    void kickedRemoteBombCanStillBeDetonated() {
        BombTestKit k = new BombTestKit(CORRIDOR);
        k.player.activateRemoteDetonator();
        k.press('r');
        Bomb bomb = placeBombRightOfPlayer(k);
        k.press('d');
        k.tick(2.0);
        assertEquals(at(12, 1), bomb.getPosition());
        k.press('q');
        assertFalse(bomb.isActive());
        assertFalse(k.bombs.hasBombAt(at(12, 1)));
    }
}
