package com.nangorblast.model.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;

import org.junit.jupiter.api.Test;

import com.nangorblast.model.common.Direction;
import com.nangorblast.model.common.GameConstants;
import com.nangorblast.model.common.Position;

/** Tes F00 (inisialisasi, restart) dan F09 (state, timer, pause, kondisi kalah). Tanpa tampilan. */
class GameTest {

    private static final Path MAP = Path.of("config", "maps", "red_mountain.txt");

    private Game startedGame() throws Exception {
        Game game = new Game(MAP);
        game.start();
        return game;
    }

    @Test
    void startsInMenuAndStartMakesItPlaying() throws Exception {
        Game game = new Game(MAP);
        assertEquals(GameState.MENU, game.getState());
        game.start();
        assertEquals(GameState.PLAYING, game.getState());
    }

    @Test
    void initialStateFollowsSpec() throws Exception {
        Game game = startedGame();
        assertEquals(GameConstants.GAME_TIME_SECONDS, game.getTimeLeft(), 1e-9);   // 300 detik
        assertEquals(0, game.getScore().getScore());
        assertEquals(new Position(1, 1), game.getPlayer().getPosition());          // spawn Player
        assertEquals(6, game.getEnemies().size());                                  // 5 Normal Enemy + Hades
    }

    @Test
    void timerCountsDownWhilePlaying() throws Exception {
        Game game = startedGame();
        game.update(1.0);
        assertEquals(299.0, game.getTimeLeft(), 1e-6);
    }

    @Test
    void pauseStopsTimer() throws Exception {
        Game game = startedGame();
        game.pause();
        game.update(5.0);
        assertEquals(GameState.PAUSED, game.getState());
        assertEquals(GameConstants.GAME_TIME_SECONDS, game.getTimeLeft(), 1e-9);
        game.resume();
        assertEquals(GameState.PLAYING, game.getState());
    }

    @Test
    void playerMovesThroughController() throws Exception {
        Game game = startedGame();
        game.update(0.5);
        assertTrue(game.getController().requestMove(game.getPlayer(), Direction.DOWN));
        assertEquals(new Position(1, 2), game.getPlayer().getPosition());
    }

    @Test
    void loseWhenTimeRunsOut() throws Exception {
        Game game = startedGame();
        for (int i = 0; i < 1300 && game.getState() == GameState.PLAYING; i++) {
            game.update(0.25);
        }
        assertEquals(GameState.LOSE, game.getState());
    }

    @Test
    void loseWhenOutOfLives() throws Exception {
        Game game = startedGame();
        for (int i = 0; i < 3; i++) {
            game.getPlayer().takeDamage(1, 9000 + i);
            game.update(2.0);                      // lewati masa kebal
        }
        assertEquals(GameState.LOSE, game.getState());
    }

    @Test
    void restartBringsEverythingBackToStart() throws Exception {
        Game game = startedGame();
        for (int i = 0; i < 1300 && game.getState() == GameState.PLAYING; i++) {
            game.update(0.25);
        }
        game.restart();
        assertEquals(GameState.PLAYING, game.getState());
        assertEquals(GameConstants.GAME_TIME_SECONDS, game.getTimeLeft(), 1e-9);
        assertEquals(0, game.getScore().getScore());
        assertEquals(new Position(1, 1), game.getPlayer().getPosition());
        assertEquals(3, game.getPlayer().getLives());
    }
}
