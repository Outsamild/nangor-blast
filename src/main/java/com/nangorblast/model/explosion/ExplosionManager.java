package com.nangorblast.model.explosion;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.nangorblast.model.bomb.Bomb;
import com.nangorblast.model.bomb.BombManager;
import com.nangorblast.model.bomb.DetonationHandler;
import com.nangorblast.model.combat.Arena;
import com.nangorblast.model.common.Position;
import com.nangorblast.model.enemy.Enemy;
import com.nangorblast.model.event.EventBus;
import com.nangorblast.model.event.GameEvent;
import com.nangorblast.model.map.GameMap;
import com.nangorblast.model.player.Player;
import com.nangorblast.model.player.PlayerController;
import com.nangorblast.model.powerup.PowerUpSpawner;

/**
 * F03: mengubah bomb yang meledak menjadi Explosion, menghancurkan block, melukai player,
 * enemy, dan boss, serta memicu bomb lain yang terkena api (ledakan berantai).
 *
 * Mengimplementasikan DetonationHandler dari F02, sehingga BombManager tidak perlu diubah
 * (Dependency Inversion Principle).
 *
 * Ledakan berantai (F03.2 poin 6): bomb yang terkena api hanya di-trigger, lalu meledak pada
 * update berikutnya (±1 tick). Satu tick hanya memproses satu "gelombang" rantai, sehingga
 * rantai sepanjang apa pun tidak membuat game macet, dan tidak ada rekursi.
 *
 * Concurrency: method publik synchronized. Urutan lock: BombManager → ExplosionManager → Player.
 * ExplosionManager tidak pernah memanggil method synchronized milik BombManager atau
 * PlayerController, jadi urutan itu tidak pernah terbalik (bebas deadlock).
 */
public class ExplosionManager implements DetonationHandler {

    private static final Logger LOG = LoggerFactory.getLogger(ExplosionManager.class);

    private final Arena arena;
    private final BombManager bombs;
    private final EventBus<GameEvent> bus;
    private final PowerUpSpawner spawner;
    private final BlastPropagator propagator = new BlastPropagator();
    private final List<Explosion> active = new ArrayList<>();

    public ExplosionManager(Arena arena, BombManager bombs, EventBus<GameEvent> bus) {
        this(arena, bombs, bus, new PowerUpSpawner());
    }

    /** Versi dengan PowerUpSpawner dari luar (untuk test dengan Random ber-seed). */
    public ExplosionManager(Arena arena, BombManager bombs, EventBus<GameEvent> bus, PowerUpSpawner spawner) {
        this.arena = arena;
        this.bombs = bombs;
        this.bus = bus;
        this.spawner = spawner;
    }

    /**
     * Sambungkan ke modul lain: BombManager menyerahkan bomb yang meledak ke kelas ini,
     * dan player tidak akan respawn di tile yang sedang terbakar.
     */
    public void registerWith(PlayerController controller) {
        bombs.setDetonationHandler(this);
        controller.addRespawnHazard(this::isExplosionAt);
    }

    // ================= bomb meledak =================

    /** Dipanggil BombManager untuk bomb yang baru meledak (sudah dihapus dari map). */
    @Override
    public synchronized void onDetonated(List<Bomb> exploded) {
        for (Bomb bomb : exploded) {
            explode(bomb);
        }
    }

    private void explode(Bomb bomb) {
        GameMap map = arena.getMap();
        BlastResult result = propagator.compute(bomb.getPosition(), bomb.getBlastRange(), map);

        // F03.2 poin 8-11: block yang terkena; hancur atau tidak ditentukan modul Block
        for (Position blockPos : result.getBlocksHit()) {
            if (map.hitBlockAt(blockPos, bomb.getType(), spawner)) {
                bus.publish(new GameEvent.BlockDestroyed(blockPos, bomb.getType()));
            }
        }

        Explosion explosion = new Explosion(bomb, result.getArea());
        active.add(explosion);
        LOG.debug("{} meledak, {} tile terbakar", bomb, result.getArea().size());
        bus.publish(new GameEvent.BombDetonated(bomb));
        bus.publish(new GameEvent.ExplosionStarted(explosion));
        applyEffects(explosion);
    }

    /**
     * F03.2 poin 3-6: lukai player dan enemy di area, dan picu bomb aktif di area.
     * Dipanggil saat ledakan muncul dan di setiap update selama api menyala, sehingga yang
     * masuk ke api tetap terkena (tetapi maksimal sekali per ledakan).
     */
    private void applyEffects(Explosion explosion) {
        for (Position p : explosion.getArea()) {
            for (Player player : arena.playersAt(p)) {
                explosion.hit(player);
            }
            for (Enemy enemy : arena.enemiesAt(p)) {
                if (explosion.hit(enemy) && !enemy.isActive()) {
                    bus.publish(new GameEvent.EnemyDefeated(enemy, explosion.getOwner()));
                }
            }
            Bomb other = bombs.getBombAt(p);
            if (other != null && other.isActive()) {
                other.trigger(); // meledak pada update BombManager berikutnya
            }
        }
    }

    // ================= game loop =================

    /**
     * Dipanggil game loop setiap tick, SEBELUM bombManager.update(delta). Api yang menyala
     * tetap melukai siapa pun yang masuk; api yang sudah 0,5 detik dipadamkan dan kapasitas
     * bomb dikembalikan ke pemiliknya (F01.2.5 poin 3).
     */
    public synchronized void update(double delta) {
        Iterator<Explosion> it = active.iterator();
        while (it.hasNext()) {
            Explosion explosion = it.next();
            applyEffects(explosion);
            explosion.tick(delta);
            if (!explosion.isActive()) {
                it.remove();
                explosion.getOwner().onBombFinished();
                bus.publish(new GameEvent.ExplosionEnded(explosion));
            }
        }
    }

    /** F00.4 Restart: padamkan semua api. */
    public synchronized void clear() {
        active.clear();
    }

    // ================= query =================

    public synchronized boolean isExplosionAt(Position p) {
        for (Explosion explosion : active) {
            if (explosion.covers(p)) {
                return true;
            }
        }
        return false;
    }

    /** Untuk tampilan: semua tile yang sedang terbakar (digambar '*'). */
    public synchronized Set<Position> getExplosionTiles() {
        Set<Position> tiles = new HashSet<>();
        for (Explosion explosion : active) {
            tiles.addAll(explosion.getArea());
        }
        return tiles;
    }

    public synchronized List<Explosion> getActiveExplosions() {
        return new ArrayList<>(active);
    }
}
