package com.nangorblast.model.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;

import org.junit.jupiter.api.Test;

import com.nangorblast.model.common.GameConstants;
import com.nangorblast.model.player.Player;

/** Tes B04: Local Multiplayer (dua pemain, co-op). */
class MultiplayerTest {

    private static final Path MAP = Path.of("config", "maps", "red_mountain.txt");

    private Game twoPlayerGame() throws Exception {
        Game game = new Game(MAP);
        game.start(2);
        return game;
    }

    /** Kurangi semua nyawa satu pemain; jeda 1,6 detik antar serangan karena ada masa kebal 1,5 detik. */
    private void killPlayer(Game game, Player player, int sourceBase) {
        for (int i = 0; i < GameConstants.MAX_LIVES && player.isAlive(); i++) {
            player.takeDamage(1, sourceBase + i);
            game.update(1.6);
        }
    }

    @Test
    void multiplayerStartsWithTwoPlayersOnDifferentTiles() throws Exception {
        Game game = twoPlayerGame();
        assertEquals(GameState.PLAYING, game.getState());
        assertEquals(2, game.getPlayers().size());
        assertNotEquals(game.getPlayers().get(0).getPosition(), game.getPlayers().get(1).getPosition());
    }

    @Test
    void singlePlayerStillHasOnePlayer() throws Exception {
        Game game = new Game(MAP);
        game.start();
        assertEquals(1, game.getPlayers().size());
    }

    @Test
    void eachPlayerHasOwnLives() throws Exception {
        Game game = twoPlayerGame();
        Player first = game.getPlayers().get(0);
        Player second = game.getPlayers().get(1);
        first.takeDamage(1, 7001);
        assertEquals(GameConstants.START_LIVES - 1, first.getLives());
        assertEquals(GameConstants.START_LIVES, second.getLives());
    }

    @Test
    void gameContinuesWhileOnePlayerIsStillAlive() throws Exception {
        Game game = twoPlayerGame();
        killPlayer(game, game.getPlayers().get(0), 8000);
        assertTrue(!game.getPlayers().get(0).isAlive());
        assertTrue(game.getPlayers().get(1).isAlive());
        assertEquals(GameState.PLAYING, game.getState());
    }

    @Test
    void loseWhenBothPlayersAreOutOfLives() throws Exception {
        Game game = twoPlayerGame();
        killPlayer(game, game.getPlayers().get(0), 8000);
        killPlayer(game, game.getPlayers().get(1), 9000);
        assertEquals(GameState.LOSE, game.getState());
    }

    @Test
    void timerAndScoreAreShared() throws Exception {
        Game game = twoPlayerGame();
        game.update(1.0);
        assertEquals(GameConstants.GAME_TIME_SECONDS - 1.0, game.getTimeLeft(), 1e-6);   // satu timer
        assertEquals(0, game.getScore().getScore());
    }

    @Test
    void restartKeepsTwoPlayers() throws Exception {
        Game game = twoPlayerGame();
        game.restart();
        assertEquals(2, game.getPlayers().size());
        assertEquals(GameState.PLAYING, game.getState());
    }

    @Test
    void startingSinglePlayerAfterMultiplayerGoesBackToOnePlayer() throws Exception {
        Game game = twoPlayerGame();
        game.start(1);
        assertEquals(1, game.getPlayers().size());
    }
}
