package com.nangorblast.model.bomb;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.nangorblast.model.combat.Arena;
import com.nangorblast.model.common.BombType;
import com.nangorblast.model.common.GameActionException;
import com.nangorblast.model.common.Position;
import com.nangorblast.model.common.PositionIndex;
import com.nangorblast.model.event.EventBus;
import com.nangorblast.model.event.GameEvent;
import com.nangorblast.model.player.Player;
import com.nangorblast.model.player.PlayerController;

/**
 * F02: mengelola bomb aktif, yaitu memilih jenis bomb, memasang, fuse real-time, dan
 * Remote Detonate. BombManager menentukan kapan bomb meledak; akibat ledakannya
 * diserahkan ke DetonationHandler.
 *
 * Concurrency: method yang mengubah state dibuat synchronized (thread input memasang bomb,
 * thread game loop menjalankan fuse). Urutan lock: PlayerController → BombManager → Player,
 * tidak pernah sebaliknya. hasBombAt tidak synchronized (ConcurrentHashMap) supaya enemy loop
 * dan aturan gerak player bisa bertanya tanpa menunggu.
 */
public class BombManager {

    private static final Logger LOG = LoggerFactory.getLogger(BombManager.class);

    private final Arena arena;
    private final EventBus<GameEvent> bus;
    private final BombFactory factory;
    private final PositionIndex<Bomb> bombs = new PositionIndex<>();
    private DetonationHandler detonationHandler = new SimpleDetonation();

    /**
     * Inner class (non-static): handler sementara sampai F03 masuk. Bisa langsung memakai
     * atribut private milik BombManager (bus) karena terikat ke objek BombManager-nya.
     * Kapasitas bomb dikembalikan ke pemilik (F01.2.5 poin 3).
     */
    private class SimpleDetonation implements DetonationHandler {
        @Override
        public void onDetonated(List<Bomb> exploded) {
            for (Bomb bomb : exploded) {
                bomb.getOwner().onBombFinished();
                bus.publish(new GameEvent.BombDetonated(bomb));
            }
        }
    }

    public BombManager(Arena arena, EventBus<GameEvent> bus) {
        this(arena, bus, new BombFactory());
    }

    public BombManager(Arena arena, EventBus<GameEvent> bus, BombFactory factory) {
        this.arena = arena;
        this.bus = bus;
        this.factory = factory;
    }

    /** Dipakai F03: ganti handler sederhana dengan ledakan sungguhan. */
    public synchronized void setDetonationHandler(DetonationHandler handler) {
        this.detonationHandler = handler;
    }

    /**
     * Sambungkan aturan bomb ke PlayerController (F01.2.5 poin 2): player tidak bisa masuk tile
     * yang berisi bomb aktif, dan tidak akan respawn di atas bomb. Player yang berdiri di atas
     * bomb yang baru dipasangnya tetap bisa pergi, karena yang dicek hanya tile tujuan.
     */
    public void registerWith(PlayerController controller) {
        controller.addMovementRule((player, target, direction) -> hasBombAt(target));
        controller.addRespawnHazard(this::hasBombAt);
    }

    // ================= F02.3.2 pilih jenis bomb =================

    /**
     * Jenis bomb untuk pemasangan berikutnya; berlaku sampai diganti atau restart.
     * Bomb yang sudah terpasang tidak berubah, karena jenisnya disimpan di objek Bomb masing-masing.
     */
    public synchronized void selectType(Player player, BombType type) throws RemoteDetonatorLockedException {
        if (type == BombType.REMOTE && !player.isRemoteUnlocked()) {
            throw new RemoteDetonatorLockedException();
        }
        player.setSelectedBombType(type);
        bus.publish(new GameEvent.BombTypeSelected(player, type));
    }

    // ================= F02.3.1 pasang bomb =================

    public synchronized Bomb place(Player player) throws GameActionException {
        Position at = player.getPosition();
        BombType type = player.getSelectedBombType();

        if (!player.isAlive()) {
            throw new InvalidBombPlacementException(at, "player sudah tidak aktif");
        }
        if (type == BombType.REMOTE && !player.isRemoteUnlocked()) {
            throw new RemoteDetonatorLockedException();
        }
        if (!player.hasFreeBombSlot()) {
            throw new BombCapacityExceededException(player.getBombCapacity());
        }
        if (!arena.getMap().isWalkable(at)) {
            throw new InvalidBombPlacementException(at, "tile tidak dapat dilalui");
        }
        Bomb bomb = factory.create(type, player, at);
        if (!bombs.add(bomb)) {
            throw new InvalidBombPlacementException(at, "sudah ada bomb aktif");
        }
        player.onBombPlaced();
        LOG.debug("{} memasang {}", player.getName(), bomb);
        bus.publish(new GameEvent.BombPlaced(player, bomb));
        return bomb;
    }

    // ================= F02.3.3 remote detonate =================

    /** Ledakkan semua Remote Bomb aktif milik player sekarang juga. */
    public synchronized void detonateRemote(Player player) throws GameActionException {
        if (!player.isRemoteUnlocked()) {
            throw new RemoteDetonatorLockedException();
        }
        List<Bomb> remotes = new ArrayList<>();
        for (Bomb bomb : bombs.toList()) {
            if (bomb.isActive() && bomb.getOwner() == player && bomb.getType() == BombType.REMOTE) {
                bomb.trigger();
                remotes.add(bomb);
            }
        }
        if (remotes.isEmpty()) {
            throw new NoActiveRemoteBombException();
        }
        detonate(remotes);
    }

    /**
     * Ledakkan bomb-bomb ini sekarang: tandai meledak (tepat sekali per bomb, F02.3 poin 8),
     * hapus dari map, lalu serahkan ke DetonationHandler. Bomb yang sudah meledak dilewati.
     * Dipakai oleh fuse, DETONATE, dan nanti oleh F03 untuk ledakan berantai (F02.3 poin 7).
     */
    public synchronized void detonate(List<Bomb> candidates) {
        List<Bomb> exploded = new ArrayList<>();
        for (Bomb bomb : candidates) {
            if (bomb.markExploded()) {
                bombs.remove(bomb);
                exploded.add(bomb);
            }
        }
        if (!exploded.isEmpty()) {
            detonationHandler.onDetonated(exploded);
        }
    }

    // ================= game loop =================

    /**
     * Majukan fuse semua bomb sebanyak delta detik; bomb yang fuse-nya habis (atau sudah
     * di-trigger) diserahkan ke DetonationHandler. Tidak dipanggil saat PAUSED.
     */
    public synchronized void update(double delta) {
        List<Bomb> due = new ArrayList<>();
        for (Bomb bomb : bombs.toList()) {
            if (!bomb.isActive()) {
                continue;
            }
            bomb.tickFuse(delta);
            if (bomb.isDue()) {
                due.add(bomb);
            }
        }
        if (!due.isEmpty()) {
            detonate(due);
        }
    }

    /** F00.4 Restart: hapus semua bomb (kapasitas player di-reset oleh Player.reset). */
    public synchronized void clear() {
        bombs.clear();
    }

    // ================= query =================

    /** Ada bomb aktif di tile p? Tidak synchronized, aman dipanggil thread enemy. */
    public boolean hasBombAt(Position p) {
        return bombs.hasAt(p);
    }

    /** @return bomb di tile p, atau null */
    public Bomb getBombAt(Position p) {
        return bombs.get(p);
    }

    /** Untuk tampilan: semua bomb aktif (salinan). */
    public List<Bomb> getActiveBombs() {
        List<Bomb> result = new ArrayList<>();
        for (Bomb bomb : bombs.toList()) {
            if (bomb.isActive()) {
                result.add(bomb);
            }
        }
        return result;
    }
}
