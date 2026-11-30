package com.nangorblast.model.player;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Predicate;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.nangorblast.model.combat.Arena;
import com.nangorblast.model.common.DamageSourceIds;
import com.nangorblast.model.common.Direction;
import com.nangorblast.model.common.Position;
import com.nangorblast.model.event.EventBus;
import com.nangorblast.model.event.GameEvent;
import com.nangorblast.model.map.GameMap;
import com.nangorblast.model.map.LavaTile;
import com.nangorblast.model.powerup.PowerUp;

/**
 * Aturan F01.2: pergerakan sesuai kecepatan dan tabrakan, ambil Power-Up, damage dari Lava,
 * nyawa, respawn, dan invulnerability.
 *
 * <h3>Concurrency</h3>
 * Thread input (requestMove) dan thread game loop (update) mengubah player yang sama, jadi semua
 * method publik {@code synchronized} pada objek controller ini (tidak ada dua langkah yang
 * berjalan bersamaan). Modul lain yang ingin melukai player (kontak enemy, serangan boss)
 * memakai {@link #damage(Player, long)}.
 *
 * Urutan lock selalu: controller lalu player, tidak pernah sebaliknya, sehingga tidak ada
 * deadlock. Karena itu listener EventBus dan MovementRule tidak boleh memanggil method
 * synchronized milik PlayerController.
 */
public class PlayerController {

    private static final Logger LOG = LoggerFactory.getLogger(PlayerController.class);

    private final Arena arena;
    private final EventBus<GameEvent> bus;
    private final RespawnLocator respawnLocator = new RespawnLocator();
    private final List<MovementRule> movementRules = new CopyOnWriteArrayList<>();
    private final List<Predicate<Position>> respawnHazards = new CopyOnWriteArrayList<>();

    public PlayerController(Arena arena, EventBus<GameEvent> bus) {
        this.arena = arena;
        this.bus = bus;

        // F01.2.1 poin 2: block dan batas map, enemy, player lain (B04)
        addMovementRule((player, target, dir) -> !arena.getMap().isWalkable(target));
        addMovementRule((player, target, dir) -> arena.hasEnemyAt(target));
        addMovementRule((player, target, dir) -> arena.hasPlayerAt(target, player));

        // tile yang dihindari saat respawn
        addRespawnHazard(arena::hasEnemyAt);
        addRespawnHazard(p -> arena.getMap().isDangerous(p));
    }

    public final void addMovementRule(MovementRule rule) {
        movementRules.add(rule);
    }

    /** Tile yang tidak boleh dipilih sebagai lokasi respawn (F02/F03 menambah: bomb, api). */
    public final void addRespawnHazard(Predicate<Position> hazard) {
        respawnHazards.add(hazard);
    }

    public synchronized void addPlayer(Player player) {
        arena.addPlayer(player);
        player.setDamageListener(this::onPlayerDamaged);
    }

    // ================= F01.2.1 / F01.2.3 pergerakan =================

    /**
     * Pemain menekan tombol arah. Diabaikan bila jeda gerak (ditentukan kecepatan) belum habis.
     * @return true bila player berpindah tile; false bila terhalang (posisi tetap)
     */
    public synchronized boolean requestMove(Player player, Direction direction) {
        if (!player.isAlive() || player.getMoveCooldown() > 0) {
            return false;
        }
        player.face(direction);
        Position from = player.getPosition();
        Position to = direction.next(from);
        for (MovementRule rule : movementRules) {
            if (rule.blocks(player, to, direction)) {
                return false;
            }
        }
        player.moveTo(to, direction);
        player.setMoveCooldown(1.0 / player.getSpeed());
        bus.publish(new GameEvent.PlayerMoved(player, from, to));
        collectPowerUp(player, to);
        return true;
    }

    /** F06.3 poin 1: Power-Up diambil saat player memasuki tile-nya. */
    private void collectPowerUp(Player player, Position at) {
        GameMap map = arena.getMap();
        PowerUp powerUp = map.getPowerUpAt(at);
        if (powerUp != null && map.collectPowerUpAt(at, player)) {
            bus.publish(new GameEvent.PowerUpCollected(player, powerUp.getType(), at));
        }
    }

    // ================= F01.2.2 nyawa & F01.2.4 respawn =================

    /**
     * Lukai player (kontak enemy, serangan boss, ledakan). Buat satu sourceId per serangan dengan
     * DamageSourceIds.next(); serangan yang sama tidak akan melukai dua kali.
     * @return true bila nyawa berkurang
     */
    public synchronized boolean damage(Player player, long sourceId) {
        return player.takeDamage(1, sourceId);
    }

    /** Dipanggil Player setelah nyawanya benar-benar berkurang. */
    private void onPlayerDamaged(Player player) {
        LOG.info("{} terkena damage, sisa nyawa {}", player.getName(), player.getLives());
        bus.publish(new GameEvent.PlayerDamaged(player, player.getLives()));
        if (!player.isAlive()) {
            bus.publish(new GameEvent.PlayerOutOfLives(player));
            return;
        }
        Position at = respawnLocator.find(player.getSpawnPoint(), arena.getMap(),
                p -> isTakenOrUnsafe(player, p));
        player.respawnAt(at);
        bus.publish(new GameEvent.PlayerRespawned(player, at));
    }

    private boolean isTakenOrUnsafe(Player self, Position p) {
        if (arena.hasPlayerAt(p, self)) {
            return true;
        }
        for (Predicate<Position> hazard : respawnHazards) {
            if (hazard.test(p)) {
                return true;
            }
        }
        return false;
    }

    /** Berdiri di Lava ERUPTING = 1 damage per erupsi (sourceId dari eruptionCount). */
    private void checkLava(Player player) {
        Position p = player.getPosition();
        LavaTile lava = arena.getMap().getLavaAt(p);
        if (lava != null && lava.isDangerous()) {
            player.takeDamage(1, DamageSourceIds.lava(p, lava.getEruptionCount()));
        }
    }

    // ================= game loop =================

    /**
     * Dipanggil game loop setiap tick setelah GameMap.updateMechanics(delta).
     * Saat PAUSED tidak dipanggil, sehingga invulnerability dan jeda gerak ikut berhenti.
     */
    public synchronized void update(double delta) {
        for (Player player : arena.getPlayers()) {
            if (!player.isAlive()) {
                continue;
            }
            player.tickTimers(delta);
            checkLava(player);
        }
    }

    /** F00.4 Restart: kembalikan semua player ke kondisi awal. */
    public synchronized void reset() {
        arena.getPlayers().forEach(Player::reset);
    }

    public List<Player> getPlayers() {
        return List.copyOf(arena.getPlayers());
    }
}
