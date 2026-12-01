package com.nangorblast.model.game;

import static com.nangorblast.model.common.GameConstants.GAME_TIME_SECONDS;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import com.nangorblast.model.bomb.BombManager;
import com.nangorblast.model.combat.Arena;
import com.nangorblast.model.common.DamageSourceIds;
import com.nangorblast.model.common.Position;
import com.nangorblast.model.enemy.Boss;
import com.nangorblast.model.enemy.ChaseEnemy;
import com.nangorblast.model.enemy.Enemy;
import com.nangorblast.model.enemy.Hades;
import com.nangorblast.model.event.EventBus;
import com.nangorblast.model.event.GameEvent;
import com.nangorblast.model.explosion.ExplosionManager;
import com.nangorblast.model.map.GameMap;
import com.nangorblast.model.map.InvalidMapException;
import com.nangorblast.model.map.MapLoader;
import com.nangorblast.model.player.Player;
import com.nangorblast.model.player.PlayerController;

/**
 * F00 dan F09: menyiapkan permainan (inisialisasi, restart), menjalankan satu tick Game Process,
 * memeriksa kondisi akhir, dan mengatur pause.
 *
 * Concurrency: method publik synchronized, karena thread game loop, thread input, dan tampilan
 * membacanya bersamaan. Urutan lock selalu Game, lalu PlayerController, BombManager,
 * ExplosionManager, Player (sama dengan urutan yang dijaga modul Player, Bomb, dan Explosion).
 */
public class Game {

    private final Path mapFile;
    private final EventBus<GameEvent> bus = new EventBus<>();
    private final ScoreBoard score = new ScoreBoard();
    private final List<Enemy> enemies = new CopyOnWriteArrayList<>();

    private GameMap map;
    private PlayerController controller;
    private BombManager bombs;
    private ExplosionManager explosions;
    private Player player;
    private double timeLeft;
    private GameState state = GameState.MENU;
    private volatile String lastMessage = "";

    public Game(Path mapFile) {
        this.mapFile = mapFile;
        // Observer: skor bertambah setiap enemy kalah (F08.1 poin 2)
        bus.subscribe(GameEvent.EnemyDefeated.class, e -> {
            if (e.getEnemy() instanceof Boss) {
                score.addBossKill();
            } else {
                score.addNormalEnemyKill();
            }
        });
        // aksi gagal ditampilkan view (misalnya bomb penuh)
        bus.subscribe(GameEvent.ActionFailed.class, e -> lastMessage = e.getMessage());
    }

    // ================= F00: inisialisasi dan restart =================

    /** F00.2: inisialisasi. Dipanggil lagi untuk restart (F00.4). */
    public synchronized void start() throws IOException, InvalidMapException {
        MapValidator.validate(mapFile);                      // F00.3: map tidak valid, game tidak mulai
        map = MapLoader.load(mapFile);                       // 1. muat map

        enemies.clear();                                     // 2-4. entitas dari map
        for (Position p : map.getEnemySpawns()) {
            enemies.add(new ChaseEnemy(List.of(p)));
        }
        if (map.getBossSpawn() != null) {
            enemies.add(new Hades(map.getBossSpawn()));
        }

        Arena arena = new Arena(map, enemies);
        controller = new PlayerController(arena, bus);
        bombs = new BombManager(arena, bus);                 // 5. bomb kosong
        bombs.registerWith(controller);
        explosions = new ExplosionManager(arena, bombs, bus); // 5. explosion kosong
        explosions.registerWith(controller);

        player = new Player("Deeper", map.getPlayerSpawn()); // 3. player di spawn
        controller.addPlayer(player);

        score.reset();                                       // 6. skor 0, timer 300
        timeLeft = GAME_TIME_SECONDS;
        lastMessage = "";
        state = GameState.PLAYING;                           // 8. mulai bermain
    }

    /** F00.4 Restart: kembali ke kondisi awal. */
    public synchronized void restart() throws IOException, InvalidMapException {
        start();
    }

    // ================= F09.3: satu tick Game Process =================

    /**
     * Dipanggil game loop setiap tick. Hanya berjalan saat PLAYING, sehingga saat PAUSED enemy,
     * fuse bomb, lava, dan timer ikut berhenti (F09.5).
     */
    public synchronized void update(double delta) {
        if (state != GameState.PLAYING) {
            return;
        }
        map.updateMechanics(delta);              // lava
        controller.update(delta);                // jeda gerak, invulnerability, damage lava
        explosions.update(delta);                // api ledakan (sebelum bomb, sesuai komentar F03)
        bombs.update(delta);                     // fuse dan bomb meluncur
        for (Enemy e : enemies) {                // Enemy Loop
            if (e.isActive()) {
                e.update(delta, map);
            }
        }
        damagePlayerOnContact();
        timeLeft = Math.max(0, timeLeft - delta);
        checkGameOver();
    }

    /** Enemy yang berdiri di tile player melukai player; satu sourceId baru per kontak. */
    private void damagePlayerOnContact() {
        for (Enemy e : enemies) {
            if (e.isActive() && player.isAlive() && e.getPosition().equals(player.getPosition())) {
                controller.damage(player, DamageSourceIds.next());
            }
        }
    }

    /** F09.4: WIN bila semua enemy dan boss kalah dan player di pintu keluar; LOSE bila nyawa atau waktu habis. */
    private void checkGameOver() {
        if (!player.isAlive() || timeLeft <= 0) {
            state = GameState.LOSE;
            return;
        }
        boolean allDefeated = enemies.stream().noneMatch(Enemy::isActive);
        if (allDefeated && player.getPosition().equals(map.getExit())) {
            score.addWinBonus(player.getLives(), (int) timeLeft);   // bonus hanya saat WIN (F08.1 poin 5)
            state = GameState.WIN;
        }
    }

    // ================= F09.5: pause dan menu =================

    public synchronized void pause() {
        if (state == GameState.PLAYING) {
            state = GameState.PAUSED;
        }
    }

    public synchronized void resume() {
        if (state == GameState.PAUSED) {
            state = GameState.PLAYING;
        }
    }

    public synchronized void backToMenu() {
        state = GameState.MENU;
    }

    // ================= getter (dipakai view dan controller) =================

    public synchronized GameState getState() { return state; }
    public synchronized double getTimeLeft() { return timeLeft; }
    public synchronized GameMap getMap() { return map; }
    public synchronized Player getPlayer() { return player; }
    public synchronized PlayerController getController() { return controller; }
    public synchronized BombManager getBombs() { return bombs; }
    public synchronized ExplosionManager getExplosions() { return explosions; }
    public synchronized List<Enemy> getEnemies() { return List.copyOf(enemies); }
    public ScoreBoard getScore() { return score; }
    public EventBus<GameEvent> getBus() { return bus; }
    public String getLastMessage() { return lastMessage; }
}
