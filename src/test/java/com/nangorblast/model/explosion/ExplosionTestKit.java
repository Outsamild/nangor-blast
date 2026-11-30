package com.nangorblast.model.explosion;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;

import com.nangorblast.controller.command.KeyBindings;
import com.nangorblast.model.bomb.BombManager;
import com.nangorblast.model.combat.Arena;
import com.nangorblast.model.common.Position;
import com.nangorblast.model.enemy.ChaseEnemy;
import com.nangorblast.model.enemy.Enemy;
import com.nangorblast.model.enemy.Hades;
import com.nangorblast.model.event.EventBus;
import com.nangorblast.model.event.GameEvent;
import com.nangorblast.model.map.GameMap;
import com.nangorblast.model.map.InvalidMapException;
import com.nangorblast.model.map.MapLoader;
import com.nangorblast.model.player.Player;
import com.nangorblast.model.player.PlayerController;
import com.nangorblast.model.powerup.PowerUpSpawner;

/**
 * Lingkungan tes F03: map asli, enemy asli, PlayerController (F01), BombManager (F02),
 * ExplosionManager (F03). 'E' menjadi ChaseEnemy, 'B' menjadi Boss Hades.
 */
final class ExplosionTestKit {

    static final String WALL = "##############";

    /** Hades yang kerentanannya bisa diatur dari tes (field vulnerable milik Boss bersifat protected). */
    static final class TestBoss extends Hades {
        TestBoss(Position p, boolean isVulnerable) {
            super(p);
            this.vulnerable = isVulnerable;
        }
    }

    final GameMap map;
    final List<Enemy> enemies = new CopyOnWriteArrayList<>();
    final EventBus<GameEvent> bus = new EventBus<>();
    final PlayerController controller;
    final BombManager bombs;
    final ExplosionManager explosions;
    final Player player;
    final KeyBindings keys;
    final List<GameEvent> events = new CopyOnWriteArrayList<>();

    ExplosionTestKit(String... rows) {
        this(false, rows);
    }

    ExplosionTestKit(boolean bossVulnerable, String... rows) {
        map = load(rows);
        for (Position p : map.getEnemySpawns()) {
            enemies.add(new ChaseEnemy(List.of(p)));
        }
        if (map.getBossSpawn() != null) {
            enemies.add(new TestBoss(map.getBossSpawn(), bossVulnerable));
        }
        Arena arena = new Arena(map, enemies);
        controller = new PlayerController(arena, bus);
        bombs = new BombManager(arena, bus);
        bombs.registerWith(controller);
        explosions = new ExplosionManager(arena, bombs, bus, neverSpawnPowerUps());
        explosions.registerWith(controller);
        player = new Player("Deeper", map.getPlayerSpawn());
        controller.addPlayer(player);
        keys = KeyBindings.defaults(controller, bus).bindBombKeys(bombs);
        bus.subscribe(GameEvent.class, events::add);
    }

    static GameMap load(String... rows) {
        List<String> all = new ArrayList<>();
        all.add(WALL);
        all.addAll(List.of(rows));
        while (all.size() < 8) {
            all.add(WALL);
        }
        all.add("#...........r#");
        all.add(WALL);
        try {
            Path file = Files.createTempFile("map", ".txt");
            Files.write(file, all);
            GameMap map = MapLoader.load(file, new Random(0));
            Files.delete(file);
            return map;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (InvalidMapException e) {
            throw new IllegalArgumentException(e);
        }
    }

    /** Spawner yang tidak pernah memunculkan Power-Up, supaya tes tidak bergantung keberuntungan. */
    private static PowerUpSpawner neverSpawnPowerUps() {
        return new PowerUpSpawner(new Random() {
            private static final long serialVersionUID = 1L;

            @Override
            public double nextDouble() {
                return 0.99;
            }
        });
    }

    void press(char key) {
        keys.handle(key, player);
    }

    /** Simulasi game loop per 50 ms dengan urutan: lava, player, explosion, bomb. */
    void tick(double seconds) {
        double step = 0.05;
        for (double t = 0; t < seconds - 1e-9; t += step) {
            map.updateMechanics(step);
            controller.update(step);
            explosions.update(step);
            bombs.update(step);
        }
    }

    void walk(char key) {
        press(key);
        tick(0.25);
    }

    Position pos() {
        return player.getPosition();
    }

    static Position at(int x, int y) {
        return new Position(x, y);
    }

    long count(Class<? extends GameEvent> type) {
        return events.stream().filter(type::isInstance).count();
    }
}
