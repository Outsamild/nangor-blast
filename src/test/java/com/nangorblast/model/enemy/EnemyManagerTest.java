package com.nangorblast.model.enemy;

import static com.nangorblast.model.enemy.EnemyTestKit.at;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.nangorblast.model.bomb.BombManager;
import com.nangorblast.model.combat.Arena;
import com.nangorblast.model.event.EventBus;
import com.nangorblast.model.event.GameEvent;
import com.nangorblast.model.map.GameMap;
import com.nangorblast.model.player.Player;
import com.nangorblast.model.player.PlayerController;

class EnemyManagerTest {

    @Test
    void spawnsThreePatrolTwoChaseAndHadesOnRedMountain() throws Exception {
        GameMap map = com.nangorblast.model.map.MapLoader.load(
                java.nio.file.Path.of("config/maps/red_mountain.txt"), new java.util.Random(1));
        List<Enemy> enemies = EnemyManager.spawnEnemies(map);
        assertEquals(3, enemies.stream().filter(e -> e instanceof PatrolEnemy).count());
        assertEquals(2, enemies.stream().filter(e -> e instanceof ChaseEnemy).count());
        assertEquals(1, enemies.stream().filter(Enemy::isBoss).count());
    }

    @Test
    void contactWithNormalEnemyCostsOneLife() throws Exception {
        GameMap map = EnemyTestKit.map(
                "##############",
                "#P.E........X#",
                "##############",
                "#D############",
                "##############",
                "##############",
                "##############",
                "##############",
                "##############",
                "##############");
        List<Enemy> enemies = new java.util.concurrent.CopyOnWriteArrayList<>();
        ChaseEnemy chaser = new ChaseEnemy(List.of(at(3, 1)), at(3, 1));
        enemies.add(chaser);
        EventBus<GameEvent> bus = new EventBus<>();
        Arena arena = new Arena(map, enemies);
        PlayerController players = new PlayerController(arena, bus);
        Player p = new Player("Deeper", at(1, 1));
        players.addPlayer(p);
        BombManager bombs = new BombManager(arena, bus);
        EnemyManager manager = new EnemyManager(map, enemies, players, bombs);

        manager.update(1.0);                       // musuh melangkah ke (2,1)
        manager.update(1.0);                       // musuh masuk tile player = kontak
        assertEquals(2, p.getLives());
        assertTrue(p.isInvulnerable());
    }
}
