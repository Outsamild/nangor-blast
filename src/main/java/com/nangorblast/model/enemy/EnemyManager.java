package com.nangorblast.model.enemy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import com.nangorblast.model.bomb.BombManager;
import com.nangorblast.model.common.DamageSourceIds;
import com.nangorblast.model.common.Position;
import com.nangorblast.model.map.GameMap;
import com.nangorblast.model.map.LavaState;
import com.nangorblast.model.map.LavaTile;
import com.nangorblast.model.player.Player;
import com.nangorblast.model.player.PlayerController;

/**
 * F09.3 poin 3 "Enemy Loop": menggerakkan semua Normal Enemy dan menjalankan serangan Boss,
 * lalu melukai player yang tersentuh musuh atau berada di area serangan boss.
 *
 * Musuh dibuat oleh {@link #spawnEnemies(GameMap)} (Factory Method) sebelum Arena dibuat,
 * karena Arena butuh daftar musuh untuk aturan gerak player.
 */
public class EnemyManager {

    private final GameMap map;
    private final List<Enemy> enemies;
    private final PlayerController players;
    private final BombManager bombs;
    private final EnemyContext context = new GameContext();

    /**
     * Inner class (non-static): konteks yang dilihat musuh. Memakai atribut milik EnemyManager
     * (map, enemies, bombs, players) secara langsung.
     */
    private class GameContext implements EnemyContext {
        @Override
        public GameMap getMap() {
            return map;
        }

        @Override
        public boolean isFreeFor(Enemy self, Position p) {
            return isWalkableForEnemy(map, p)
                    && !bombs.hasBombAt(p)
                    && !hasOtherEnemyAt(self, p);
        }

        @Override
        public List<Position> getPlayerPositions() {
            List<Position> result = new ArrayList<>();
            for (Player p : players.getPlayers()) {
                if (p.isAlive()) {
                    result.add(p.getPosition());
                }
            }
            return result;
        }
    }

    public EnemyManager(GameMap map, List<Enemy> enemies, PlayerController players, BombManager bombs) {
        this.map = map;
        this.enemies = enemies;
        this.players = players;
        this.bombs = bombs;
    }

    /**
     * F00.2 poin 2-4: satu Normal Enemy per titik spawn E (bergantian Patrol, Chase, Patrol, ...
     * sehingga 3 Patrol + 2 Chase), dan Hades di titik B.
     * @return list thread-safe (CopyOnWriteArrayList) sesuai catatan di Arena
     */
    public static List<Enemy> spawnEnemies(GameMap map) {
        List<Enemy> result = new CopyOnWriteArrayList<>();
        List<Position> spawns = map.getEnemySpawns();
        for (int i = 0; i < spawns.size(); i++) {
            Position spawn = spawns.get(i);
            List<Position> route = PatrolRoute.forSpawn(map, spawn);
            result.add(i % 2 == 0 ? new PatrolEnemy(route, spawn) : new ChaseEnemy(route, spawn));
        }
        if (map.getBossSpawn() != null) {
            result.add(new Hades(map.getBossSpawn()));
        }
        return result;
    }

    // ================= enemy loop =================

    /** Dipanggil enemy loop setiap tick; tidak dipanggil saat PAUSED. */
    public void update(double delta) {
        for (Enemy enemy : enemies) {
            if (enemy.isActive()) {
                enemy.update(delta, context);
            }
        }
        damagePlayers();
    }

    /** F01.2.2 poin 1: kontak dengan musuh dan serangan boss masing-masing melukai 1 nyawa. */
    private void damagePlayers() {
        for (Player player : players.getPlayers()) {
            if (!player.isAlive()) {
                continue;
            }
            Position at = player.getPosition();
            for (Enemy enemy : enemies) {
                if (!enemy.isActive()) {
                    continue;
                }
                if (at.equals(enemy.getPosition())) {
                    // kontak: invulnerability 1,5 dtk setelah terluka mencegah damage berulang
                    players.damage(player, DamageSourceIds.next());
                }
                if (enemy.getAttackArea().contains(at)) {
                    players.damage(player, enemy.getAttackSourceId()); // serangan boss (polymorphism)
                }
            }
        }
    }

    // ================= query =================

    public List<Enemy> getEnemies() {
        return Collections.unmodifiableList(enemies);
    }

    /** F09.4 WIN: semua Normal Enemy dan Boss sudah kalah. */
    public boolean allDefeated() {
        for (Enemy e : enemies) {
            if (e.isActive()) {
                return false;
            }
        }
        return true;
    }

    public int activeCount() {
        int n = 0;
        for (Enemy e : enemies) {
            if (e.isActive()) {
                n++;
            }
        }
        return n;
    }

    private boolean hasOtherEnemyAt(Enemy self, Position p) {
        for (Enemy e : enemies) {
            if (e != self && e.isActive() && p.equals(e.getPosition())) {
                return true;
            }
        }
        return false;
    }

    /** Musuh menghindari lava yang akan atau sedang erupsi (disepakati tim). */
    static boolean isWalkableForEnemy(GameMap map, Position p) {
        if (!map.isInside(p) || !map.isWalkable(p)) {
            return false;
        }
        LavaTile lava = map.getLavaAt(p);
        return lava == null || lava.getState() == LavaState.DORMANT;
    }

    /** Konteks minimal tanpa player dan bomb, untuk Enemy.update(delta, GameMap). */
    static EnemyContext mapOnlyContext(GameMap map) {
        return new EnemyContext() {
            @Override
            public GameMap getMap() {
                return map;
            }

            @Override
            public boolean isFreeFor(Enemy self, Position p) {
                return isWalkableForEnemy(map, p);
            }

            @Override
            public List<Position> getPlayerPositions() {
                return List.of();
            }
        };
    }
}
