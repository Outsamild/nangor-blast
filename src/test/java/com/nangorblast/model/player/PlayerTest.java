package com.nangorblast.model.player;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.nangorblast.model.common.BombType;
import com.nangorblast.model.common.GameConstants;
import com.nangorblast.model.common.Position;
import com.nangorblast.model.powerup.PowerUp;
import com.nangorblast.model.powerup.PowerUpType;

class PlayerTest {

    private final Player player = new Player("Deeper", new Position(1, 1));

    @Test
    void startsWithSpecValues() {
        assertEquals(3, player.getLives());
        assertEquals(1, player.getBombCapacity());
        assertEquals(1, player.getBlastRange());
        assertEquals(BombType.NORMAL, player.getSelectedBombType());
        assertFalse(player.isRemoteUnlocked());
    }

    @Test
    void powerUpsRespectMaximums() {
        for (int i = 0; i < 10; i++) {
            for (PowerUpType type : PowerUpType.values()) {
                new PowerUp(player.getPosition(), type).collect(player);
            }
        }
        assertEquals(3, player.getBombCapacity());
        assertEquals(5, player.getBlastRange());
        assertEquals(5, player.getLives());
        assertEquals(GameConstants.BASE_SPEED * 2, player.getSpeed(), 1e-9);
        assertTrue(player.isRemoteUnlocked());
    }

    @Test
    void sameSourceDamagesOnlyOnce() {
        assertTrue(player.takeDamage(1, 42));
        assertTrue(player.isInvulnerable(), "langsung kebal setelah terluka");
        player.tickTimers(1.5);
        assertFalse(player.takeDamage(1, 42), "aktivasi yang sama tidak boleh melukai lagi");
        assertTrue(player.takeDamage(1, 43));
        assertEquals(1, player.getLives());
    }

    @Test
    void invulnerablePlayerTakesNoDamage() {
        player.respawnAt(new Position(1, 1));
        assertTrue(player.isInvulnerable());
        assertFalse(player.takeDamage(1, 7));
        player.tickTimers(1.5);
        assertFalse(player.isInvulnerable(), "invulnerable habis setelah 1,5 detik");
        assertTrue(player.takeDamage(1, 7));
    }

    @Test
    void resetRestoresEverything() {
        player.addBlastRange(2);
        player.activateRemoteDetonator();
        player.setSelectedBombType(BombType.PUMPED);
        player.takeDamage(1, 1);
        player.reset();
        assertFalse(player.isInvulnerable());
        assertEquals(3, player.getLives());
        assertEquals(1, player.getBlastRange());
        assertFalse(player.isRemoteUnlocked());
        assertEquals(BombType.NORMAL, player.getSelectedBombType());
    }
}
