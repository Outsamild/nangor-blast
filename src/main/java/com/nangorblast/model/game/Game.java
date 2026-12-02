package com.nangorblast.model.game;

import static com.nangorblast.model.common.GameConstants.GAME_TIME_SECONDS;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import com.nangorblast.model.bomb.BombManager;
import com.nangorblast.model.combat.Arena;
import com.nangorblast.model.enemy.Enemy;
import com.nangorblast.model.enemy.EnemyManager;
import com.nangorblast.model.event.EventBus;
import com.nangorblast.model.event.GameEvent;
import com.nangorblast.model.common.Direction;
import com.nangorblast.model.common.Position;
import com.nangorblast.model.explosion.ExplosionManager;
import com.nangorblast.model.map.GameMap;
import com.nangorblast.model.map.InvalidMapException;
import com.nangorblast.model.map.MapLoader;
import com.nangorblast.model.player.Player;
import com.nangorblast.model.player.PlayerController;

/**
 * F00 dan F09: menyiapkan permainan (inisialisasi, restart), menjalankan satu tick Game Process,
 * memeriksa kondisi akhir, dan mengatur pause. B04: bisa dimainkan satu atau dua pemain (co-op);
 * map, musuh, skor, dan timer dipakai bersama, sedangkan nyawa, posisi, dan Power-Up per pemain.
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
    private EnemyManager enemyManager;
    private final List<Player> players = new CopyOnWriteArrayList<>();
    private int playerCount = 1;
    private double timeLeft;
    private GameState state = GameState.MENU;
    private volatile String lastMessage = "";

    public Game(Path mapFile) {
        this.mapFile = mapFile;
        // Observer: skor bertambah setiap enemy kalah (F08.1 poin 2)
        bus.subscribe(GameEvent.EnemyDefeated.class, e -> {
            if (e.getEnemy().isBoss()) {
                score.addBossKill();
            } else {
                score.addNormalEnemyKill();
            }
        });
        // aksi gagal ditampilkan view (misalnya bomb penuh)
        bus.subscribe(GameEvent.ActionFailed.class, e -> lastMessage = e.getMessage());
    }

    // ================= F00: inisialisasi dan restart =================

    /** Mulai permainan satu pemain. */
    public synchronized void start() throws IOException, InvalidMapException {
        start(1);
    }

    /** B04: mulai permainan dengan 1 atau 2 pemain. */
    public synchronized void start(int numberOfPlayers) throws IOException, InvalidMapException {
        playerCount = Math.max(1, Math.min(2, numberOfPlayers));
        begin();
    }

    /** F00.2: inisialisasi. Dipanggil lagi untuk restart (F00.4), dengan jumlah pemain yang sama. */
    private void begin() throws IOException, InvalidMapException {
        MapValidator.validate(mapFile);                      // F00.3: map tidak valid, game tidak mulai
        map = MapLoader.load(mapFile);                       // 1. muat map

        enemies.clear();                                     // 2-4. entitas dari map:
        enemies.addAll(EnemyManager.spawnEnemies(map));      //    3 Patrol + 2 Chase di E, Hades di B

        Arena arena = new Arena(map, enemies);
        controller = new PlayerController(arena, bus);
        bombs = new BombManager(arena, bus);                 // 5. bomb kosong
        bombs.registerWith(controller);
        explosions = new ExplosionManager(arena, bombs, bus); // 5. explosion kosong
        explosions.registerWith(controller);

        players.clear();                                     // 3. player di spawn
        Player first = new Player("Deeper", map.getPlayerSpawn());
        controller.addPlayer(first);
        players.add(first);
        if (playerCount >= 2) {                              // B04: pemain kedua di sebelah pemain pertama
            Player second = new Player("Deeper 2", secondSpawn());
            controller.addPlayer(second);
            players.add(second);
        }
        enemyManager = new EnemyManager(map, enemies, controller, bombs);

        score.reset();                                       // 6. skor 0, timer 300
        timeLeft = GAME_TIME_SECONDS;
        lastMessage = "";
        state = GameState.PLAYING;                           // 8. mulai bermain
    }

    /** F00.4 Restart: kembali ke kondisi awal. */
    public synchronized void restart() throws IOException, InvalidMapException {
        begin();
    }

    /** Petak kosong terdekat di sebelah spawn pemain pertama (map hanya punya satu titik spawn Player). */
    private Position secondSpawn() {
        Position spawn = map.getPlayerSpawn();
        // utamakan sebelah kanan, supaya pemain pertama tidak langsung terhalang saat berjalan ke bawah
        for (Direction direction : List.of(Direction.RIGHT, Direction.DOWN, Direction.LEFT, Direction.UP)) {
            Position candidate = new Position(spawn.getX() + direction.getDx(), spawn.getY() + direction.getDy());
            if (map.isWalkable(candidate)) {
                return candidate;
            }
        }
        return spawn;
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
        enemyManager.update(delta);              // Enemy Loop: gerak, serangan boss, damage kontak
        timeLeft = Math.max(0, timeLeft - delta);
        checkGameOver();
    }

    /**
     * F09.4 dan B04: LOSE bila semua pemain kehabisan nyawa atau waktu habis. WIN bila semua enemy
     * dan boss kalah dan setidaknya satu pemain yang masih hidup berada di pintu keluar.
     */
    private void checkGameOver() {
        boolean anyAlive = players.stream().anyMatch(Player::isAlive);
        if (!anyAlive || timeLeft <= 0) {
            state = GameState.LOSE;
            return;
        }
        boolean allDefeated = enemies.stream().noneMatch(Enemy::isActive);
        boolean someoneAtExit = players.stream()
                .anyMatch(p -> p.isAlive() && p.getPosition().equals(map.getExit()));
        if (allDefeated && someoneAtExit) {
            int lives = players.stream().mapToInt(Player::getLives).sum();
            score.addWinBonus(lives, (int) timeLeft);               // bonus hanya saat WIN (F08.1 poin 5)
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
    /** Pemain pertama (mode satu pemain hanya punya ini). */
    public synchronized Player getPlayer() { return players.get(0); }
    /** Semua pemain: 1 pada mode biasa, 2 pada Multiplayer. */
    public synchronized List<Player> getPlayers() { return List.copyOf(players); }
    public synchronized int getPlayerCount() { return playerCount; }
    public synchronized PlayerController getController() { return controller; }
    public synchronized BombManager getBombs() { return bombs; }
    public synchronized ExplosionManager getExplosions() { return explosions; }
    public synchronized List<Enemy> getEnemies() { return List.copyOf(enemies); }
    public ScoreBoard getScore() { return score; }
    public EventBus<GameEvent> getBus() { return bus; }
    public String getLastMessage() { return lastMessage; }
}
