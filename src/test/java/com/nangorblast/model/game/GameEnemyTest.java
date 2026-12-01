package com.nangorblast.model.game;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.nangorblast.model.common.Position;
import com.nangorblast.model.enemy.ChaseEnemy;
import com.nangorblast.model.enemy.Enemy;
import com.nangorblast.model.enemy.PatrolEnemy;

/** Integrasi F00 + F05: Game membuat musuh lewat EnemyManager dan menjalankannya tiap tick. */
class GameEnemyTest {

    private static final Path MAP = Path.of("config", "maps", "red_mountain.txt");

    @Test
    void redMountainHasThreePatrolTwoChaseAndHades() throws Exception {
        Game game = new Game(MAP);
        game.start();
        List<Enemy> enemies = game.getEnemies();
        assertEquals(6, enemies.size());
        assertEquals(3, enemies.stream().filter(e -> e instanceof PatrolEnemy).count());
        assertEquals(2, enemies.stream().filter(e -> e instanceof ChaseEnemy).count());
        assertEquals(1, enemies.stream().filter(Enemy::isBoss).count());
    }

    @Test
    void normalEnemiesMoveWhilePlayingAndStopWhilePaused() throws Exception {
        Game game = new Game(MAP);
        game.start();
        List<Position> before = positions(game);
        for (int i = 0; i < 20; i++) {
            game.update(0.05);                    // 1 detik
        }
        List<Position> after = positions(game);
        assertNotEquals(before, after, "minimal satu musuh berpindah dalam 1 detik");

        game.pause();
        for (int i = 0; i < 40; i++) {
            game.update(0.05);
        }
        assertEquals(after, positions(game), "F09.5: musuh berhenti saat PAUSED");
    }

    private static List<Position> positions(Game game) {
        return game.getEnemies().stream().map(Enemy::getPosition).toList();
    }
}
