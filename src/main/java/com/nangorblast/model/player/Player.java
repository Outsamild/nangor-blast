package com.nangorblast.model.player;

import static com.nangorblast.model.common.GameConstants.BASE_SPEED;
import static com.nangorblast.model.common.GameConstants.MAX_BLAST_RANGE;
import static com.nangorblast.model.common.GameConstants.MAX_BOMB_CAPACITY;
import static com.nangorblast.model.common.GameConstants.MAX_LIVES;
import static com.nangorblast.model.common.GameConstants.MAX_SPEED_BONUS;
import static com.nangorblast.model.common.GameConstants.RESPAWN_INVULNERABLE_SECONDS;
import static com.nangorblast.model.common.GameConstants.START_BLAST_RANGE;
import static com.nangorblast.model.common.GameConstants.START_BOMB_CAPACITY;
import static com.nangorblast.model.common.GameConstants.START_LIVES;
import static com.nangorblast.model.common.GameConstants.TIME_EPSILON;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

import com.nangorblast.model.common.BombType;
import com.nangorblast.model.common.Damageable;
import com.nangorblast.model.common.Direction;
import com.nangorblast.model.common.Position;
import com.nangorblast.model.powerup.PowerUpReceiver;

/**
 * F01: data milik pemain (Deeper). Aturan gerak, respawn, dan lava ada di PlayerController,
 * sehingga kelas ini hanya menjaga atributnya sendiri (Single Responsibility).
 *
 * Mengimplementasikan dua interface kecil: Damageable (bisa terluka) dan PowerUpReceiver
 * (bisa menerima Power-Up), sesuai Interface Segregation Principle.
 *
 * Concurrency: atribut player dibaca/diubah oleh thread input, game loop, dan view. Semua
 * method publik dibuat synchronized (seperti SynchronizedCounter di materi Synchronization)
 * untuk mencegah thread interference dan memory consistency errors.
 */
public class Player implements Damageable, PowerUpReceiver {

    /** Jumlah sourceId terakhir yang diingat untuk mencegah damage berulang. */
    private static final int REMEMBERED_SOURCES = 64;

    /**
     * Static nested class: riwayat sourceId serangan yang sudah melukai player.
     * Bila sudah lebih dari REMEMBERED_SOURCES, entri tertua otomatis dibuang.
     */
    private static class RecentSources extends LinkedHashMap<Long, Boolean> {
        private static final long serialVersionUID = 1L;

        @Override
        protected boolean removeEldestEntry(Map.Entry<Long, Boolean> eldest) {
            return size() > REMEMBERED_SOURCES;
        }
    }

    private final String name;
    private final Position spawnPoint;
    private final RecentSources recentSources = new RecentSources();

    private Position position;
    private Direction direction;
    private int lives;
    private int bombCapacity;
    private int activeBombs;
    private int blastRange;
    private double speedBonus;
    private double invulnerableTimer;
    private boolean remoteUnlocked;
    private BombType selectedBombType;
    private double moveCooldown;

    /** Dipanggil setelah player benar-benar kehilangan nyawa (dipasang PlayerController). */
    private Consumer<Player> damageListener = p -> { };

    public Player(String name, Position spawnPoint) {
        this.name = name;
        this.spawnPoint = spawnPoint;
        reset();
    }

    /** F00.4 Restart: kembalikan semua atribut ke nilai awal. */
    public final synchronized void reset() {
        position = spawnPoint;
        direction = Direction.DOWN;
        lives = START_LIVES;
        bombCapacity = START_BOMB_CAPACITY;
        activeBombs = 0;
        blastRange = START_BLAST_RANGE;
        speedBonus = 0;
        invulnerableTimer = 0;
        remoteUnlocked = false;
        selectedBombType = BombType.NORMAL;
        moveCooldown = 0;
        recentSources.clear();
    }

    // ================= Damageable =================

    /**
     * Kehilangan satu nyawa (berapa pun amount-nya, sesuai F01.2.2 poin 1).
     * Ditolak bila sudah mati, sedang invulnerable, atau sourceId yang sama sudah pernah melukai.
     *
     * Memakai synchronized statement, bukan synchronized method: perubahan nyawa dilakukan di
     * dalam lock, sedangkan listener (respawn, event) dipanggil di LUAR lock. Respawn membaca
     * posisi player lain; kalau dipanggil sambil memegang lock player ini, dua player yang
     * terluka bersamaan (B04) bisa saling menunggu lock satu sama lain (deadlock).
     *
     * @return true bila nyawa berkurang
     */
    @Override
    public boolean takeDamage(int amount, long sourceId) {
        Consumer<Player> listener;
        synchronized (this) {
            if (amount <= 0 || !isAlive() || isInvulnerable() || recentSources.containsKey(sourceId)) {
                return false;
            }
            recentSources.put(sourceId, Boolean.TRUE);
            lives--;
            // langsung kebal, supaya serangan lain yang datang bersamaan tidak ikut mengurangi nyawa
            invulnerableTimer = RESPAWN_INVULNERABLE_SECONDS;
            listener = damageListener;
        }
        listener.accept(this);
        return true;
    }

    synchronized void setDamageListener(Consumer<Player> listener) {
        this.damageListener = listener;
    }

    // ================= PowerUpReceiver (batas maksimum dijaga di sini) =================

    @Override
    public synchronized void addBombCapacity(int amount) {
        bombCapacity = Math.min(MAX_BOMB_CAPACITY, bombCapacity + amount);
    }

    @Override
    public synchronized void addBlastRange(int amount) {
        blastRange = Math.min(MAX_BLAST_RANGE, blastRange + amount);
    }

    @Override
    public synchronized void addSpeedBonus(double amount) {
        speedBonus = Math.min(MAX_SPEED_BONUS, speedBonus + amount);
    }

    @Override
    public synchronized void activateRemoteDetonator() {
        remoteUnlocked = true;
    }

    @Override
    public synchronized void addLife(int amount) {
        lives = Math.min(MAX_LIVES, lives + amount);
    }

    // ================= bomb (F01.2.5, dipakai modul Bomb) =================

    public synchronized boolean hasFreeBombSlot() {
        return activeBombs < bombCapacity;
    }

    public synchronized void onBombPlaced() {
        activeBombs++;
    }

    /** F01.2.5 poin 3: kapasitas kembali setelah bomb selesai meledak. */
    public synchronized void onBombFinished() {
        if (activeBombs > 0) {
            activeBombs--;
        }
    }

    public synchronized void setSelectedBombType(BombType type) {
        this.selectedBombType = type;
    }

    // ================= dipakai PlayerController =================

    synchronized void respawnAt(Position p) {
        position = p;
        invulnerableTimer = RESPAWN_INVULNERABLE_SECONDS;
        moveCooldown = 0;
    }

    synchronized void tickTimers(double delta) {
        invulnerableTimer = countDown(invulnerableTimer, delta);
        moveCooldown = countDown(moveCooldown, delta);
    }

    private static double countDown(double value, double delta) {
        double next = value - delta;
        return next <= TIME_EPSILON ? 0 : next;
    }

    synchronized void moveTo(Position p, Direction d) {
        position = p;
        direction = d;
    }

    synchronized void face(Direction d) {
        direction = d;
    }

    synchronized double getMoveCooldown() {
        return moveCooldown;
    }

    synchronized void setMoveCooldown(double seconds) {
        moveCooldown = seconds;
    }

    // ================= getter =================

    public String getName() { return name; }
    public Position getSpawnPoint() { return spawnPoint; }
    public synchronized Position getPosition() { return position; }
    public synchronized Direction getDirection() { return direction; }
    public synchronized int getLives() { return lives; }
    public synchronized boolean isAlive() { return lives > 0; }
    public synchronized int getBombCapacity() { return bombCapacity; }
    public synchronized int getActiveBombs() { return activeBombs; }
    public synchronized int getBlastRange() { return blastRange; }
    public synchronized double getSpeedBonus() { return speedBonus; }
    /** Tile per detik. */
    public synchronized double getSpeed() { return BASE_SPEED * (1 + speedBonus); }
    public synchronized boolean isInvulnerable() { return invulnerableTimer > 0; }
    public synchronized boolean isRemoteUnlocked() { return remoteUnlocked; }
    public synchronized BombType getSelectedBombType() { return selectedBombType; }

    @Override
    public synchronized String toString() {
        return name + position + " lives=" + lives;
    }
}
