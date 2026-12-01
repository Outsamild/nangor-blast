package com.nangorblast.model.enemy;

import static com.nangorblast.model.enemy.EnemyTestKit.at;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.nangorblast.model.common.Position;
import com.nangorblast.model.map.GameMap;

class NormalEnemyTest {

    // Koridor mendatar di baris 1, x = 1..12
    private static final String[] CORRIDOR = {
            "##############",
            "#P...E......X#",
            "##############",
            "#D############",
            "##############",
            "##############",
            "##############",
            "##############",
            "##############",
            "##############"};

    @Test
    void patrolRouteIsLongestCorridorThroughSpawn() throws Exception {
        GameMap map = EnemyTestKit.map(CORRIDOR);
        List<Position> route = PatrolRoute.forSpawn(map, at(5, 1));
        assertEquals(12, route.size());
        assertEquals(at(1, 1), route.get(0));
        assertEquals(at(12, 1), route.get(11));
    }

    @Test
    void moveAtTheirOwnSpeedNotEveryTick() throws Exception {
        GameMap map = EnemyTestKit.map(CORRIDOR);
        PatrolEnemy e = new PatrolEnemy(PatrolRoute.forSpawn(map, at(5, 1)), at(5, 1));
        EnemyTestKit.FakeContext ctx = new EnemyTestKit.FakeContext(map);

        for (int i = 0; i < 10; i++) {
            e.update(0.05, ctx);                   // 0,5 detik < 1/1,25 = 0,8 detik
        }
        assertEquals(at(5, 1), e.getPosition(), "belum waktunya melangkah");
        for (int i = 0; i < 6; i++) {
            e.update(0.05, ctx);                   // total 0,8 detik
        }
        assertEquals(at(6, 1), e.getPosition(), "satu langkah setelah 0,8 detik");
    }

    @Test
    void patrolBouncesBetweenEndsOfRoute() throws Exception {
        GameMap map = EnemyTestKit.map(CORRIDOR);
        PatrolEnemy e = new PatrolEnemy(PatrolRoute.forSpawn(map, at(5, 1)), at(12, 1));
        EnemyTestKit.FakeContext ctx = new EnemyTestKit.FakeContext(map);
        e.update(1.0, ctx);
        assertEquals(at(11, 1), e.getPosition(), "di ujung kanan, berbalik ke kiri");
    }

    @Test
    void chaseEnemyChasesPlayerWithinThreeTilesThenReturnsToPatrol() throws Exception {
        GameMap map = EnemyTestKit.map(CORRIDOR);
        ChaseEnemy e = new ChaseEnemy(List.of(at(8, 1), at(9, 1), at(10, 1)), at(8, 1));
        EnemyTestKit.FakeContext ctx = new EnemyTestKit.FakeContext(map);

        ctx.players.add(at(5, 1));                 // jarak 3 = masuk jarak deteksi
        e.update(1.0, ctx);
        assertEquals(ChaseEnemy.ChaseMode.CHASE, e.getMode());
        assertEquals(at(7, 1), e.getPosition(), "melangkah mendekati player");

        ctx.players.clear();
        ctx.players.add(at(1, 1));                 // jauh
        e.update(1.0, ctx);
        assertEquals(ChaseEnemy.ChaseMode.PATROL, e.getMode());
        assertEquals(at(8, 1), e.getPosition(), "kembali ke jalur patrol");
    }

    @Test
    void chaseEnemyIgnoresPlayerFartherThanThree() throws Exception {
        GameMap map = EnemyTestKit.map(CORRIDOR);
        ChaseEnemy e = new ChaseEnemy(List.of(at(8, 1), at(9, 1)), at(8, 1));
        EnemyTestKit.FakeContext ctx = new EnemyTestKit.FakeContext(map);
        ctx.players.add(at(4, 1));                 // jarak 4
        e.update(1.0, ctx);
        assertEquals(ChaseEnemy.ChaseMode.PATROL, e.getMode());
        assertEquals(at(9, 1), e.getPosition());
    }

    @Test
    void enemiesDoNotStepOntoLavaThatIsAboutToErupt() throws Exception {
        GameMap map = EnemyTestKit.map(
                "##############",
                "#P...EH.....X#",
                "##############",
                "#D############",
                "##############",
                "##############",
                "##############",
                "##############",
                "##############",
                "##############");
        PatrolEnemy e = new PatrolEnemy(List.of(at(5, 1), at(6, 1), at(7, 1)), at(5, 1));
        EnemyTestKit.FakeContext ctx = new EnemyTestKit.FakeContext(map);
        map.updateMechanics(3.2);                  // lava masuk WARNING
        e.update(1.0, ctx);
        assertEquals(at(5, 1), e.getPosition());
    }
}
