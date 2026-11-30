package com.nangorblast.model.bomb;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;

import com.nangorblast.controller.command.KeyBindings;
import com.nangorblast.model.combat.Arena;
import com.nangorblast.model.common.Position;
import com.nangorblast.model.enemy.ChaseEnemy;
import com.nangorblast.model.enemy.Enemy;
import com.nangorblast.model.event.EventBus;
import com.nangorblast.model.event.GameEvent;
import com.nangorblast.model.map.GameMap;
import com.nangorblast.model.map.InvalidMapException;
import com.nangorblast.model.map.MapLoader;
import com.nangorblast.model.player.Player;
import com.nangorblast.model.player.PlayerController;

/**
 * Lingkungan tes F02: map asli dari MapLoader, PlayerController (F01), BombManager, dan pencatat
 * event. Baris yang diberikan ditaruh mulai y = 1; baris y = 8 berisi 'r' yang terkurung tembok
 * supaya MapLoader tidak menyembunyikan Remote Detonator di block tes.
 */
final class BombTestKit {

    static final String WALL = "##############";
    static final String CORRIDOR = "#P...........#";

    final GameMap map;
    final List<Enemy> enemies = new CopyOnWriteArrayList<>();
    final EventBus<GameEvent> bus = new EventBus<>();
    final PlayerController controller;
    final BombManager bombs;
    final Player player;
    final KeyBindings keys;
    final List<GameEvent> events = new CopyOnWriteArrayList<>();

    BombTestKit(String... rows) {
        map = load(rows);
        for (Position p : map.getEnemySpawns()) {
            enemies.add(new ChaseEnemy(List.of(p)));
        }
        Arena arena = new Arena(map, enemies);
        controller = new PlayerController(arena, bus);
        bombs = new BombManager(arena, bus);
        bombs.registerWith(controller);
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

    void press(char key) {
        keys.handle(key, player);
    }

    /** Simulasi game loop per 50 ms: lava, player, lalu bomb. */
    void tick(double seconds) {
        double step = 0.05;
        for (double t = 0; t < seconds - 1e-9; t += step) {
            map.updateMechanics(step);
            controller.update(step);
            bombs.update(step);
        }
    }

    /** Tekan tombol arah lalu tunggu satu langkah penuh (4 tile/detik). */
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

    String lastFailure() {
        String message = null;
        for (GameEvent e : events) {
            if (e instanceof GameEvent.ActionFailed failed) {
                message = failed.getMessage();
            }
        }
        return message;
    }
}
