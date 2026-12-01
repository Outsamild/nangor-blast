
package com.nangorblast.model.enemy;

import static org.junit.jupiter.api.Assertions.*;

import com.nangorblast.model.common.Position;
import com.nangorblast.model.map.GameMap;
import java.util.List;
import org.junit.jupiter.api.Test;

class EnemyTest {

    private static class TestEnemy extends Enemy {
        TestEnemy(Position position, int health, int scoreValue) {
            super(position, health, scoreValue);
        }

        @Override
        public void update(double delta, GameMap map) {
            // Tidak ada pergerakan untuk keperluan testing.
        }
    }

    private static class TestNormalEnemy extends NormalEnemy {
        TestNormalEnemy(List<Position> patrolPath) {
            super(patrolPath, 3, 100);
        }

        @Override
        public void update(double delta, GameMap map) {
            // Tidak ada pergerakan untuk keperluan testing.
        }
    }

    @Test
    void enemyStartsWithCorrectAttributes() {
        Position position = new Position(1, 2);
        TestEnemy enemy = new TestEnemy(position, 5, 100);

        assertSame(position, enemy.getPosition());
        assertEquals(5, enemy.getHealth());
        assertEquals(100, enemy.getScoreValue());
        assertTrue(enemy.isActive());
        assertFalse(enemy.isDefeated());
    }

    @Test
    void enemyTakesDamageCorrectly() {
        TestEnemy enemy = new TestEnemy(new Position(1, 2), 5, 100);

        assertTrue(enemy.takeDamage(2, 0L));
        assertEquals(3, enemy.getHealth());
        assertTrue(enemy.isActive());
    }

    @Test
    void enemyIsDefeatedWhenHealthReachesZero() {
        TestEnemy enemy = new TestEnemy(new Position(1, 2), 3, 100);

        assertTrue(enemy.takeDamage(3, 0L));
        assertEquals(0, enemy.getHealth());
        assertTrue(enemy.isDefeated());
        assertFalse(enemy.isActive());
    }

    @Test
    void defeatedEnemyCannotTakeMoreDamage() {
        TestEnemy enemy = new TestEnemy(new Position(1, 2), 2, 100);

        enemy.takeDamage(2, 0L);

        assertFalse(enemy.takeDamage(1, 0L));
        assertEquals(0, enemy.getHealth());
    }

    @Test
    void normalEnemyStartsAtFirstPatrolPosition() {
        Position first = new Position(1, 1);
        Position second = new Position(2, 1);

        TestNormalEnemy enemy =
                new TestNormalEnemy(List.of(first, second));

        assertSame(first, enemy.getPosition());
        assertEquals(3, enemy.getHealth());
        assertEquals(100, enemy.getScoreValue());
    }

    @Test
    void normalEnemyMovesAlongPatrolPath() {
        Position first = new Position(1, 1);
        Position second = new Position(2, 1);

        TestNormalEnemy enemy =
                new TestNormalEnemy(List.of(first, second));

        assertSame(second, enemy.nextPatrolStep(null));
        assertSame(first, enemy.nextPatrolStep(null));
    }
}
