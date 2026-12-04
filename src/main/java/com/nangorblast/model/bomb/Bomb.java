package com.nangorblast.model.bomb;

import static com.nangorblast.model.common.GameConstants.DEFAULT_BOSS_DAMAGE;
import static com.nangorblast.model.common.GameConstants.KICK_SPEED;
import static com.nangorblast.model.common.GameConstants.TIME_EPSILON;

import com.nangorblast.model.common.BombType;
import com.nangorblast.model.common.Direction;
import com.nangorblast.model.common.Position;
import com.nangorblast.model.common.Positioned;
import com.nangorblast.model.player.Player;

/**
 * F02.1: kelas dasar (abstract) semua jenis bomb.
 *
 * Abstract class karena "bomb" saja tidak pernah dibuat, yang ada selalu Normal, Pumped,
 * atau Remote. Subclass wajib menentukan jenis dan simbolnya (abstract method), dan boleh
 * meng-override damage ke boss. Lama fuse dan jangkauan dikirim lewat konstruktor super(...).
 *
 * Daya hancur ke block TIDAK ditentukan di sini, karena sudah diatur oleh
 * Block.canBeDestroyedBy(BombType) milik modul Block. Dengan begitu aturan
 * "Reinforced hanya hancur oleh Pumped" cukup ditulis di satu tempat.
 *
 * Bomb yang sudah dipasang tidak bisa dipindahkan, kecuali ditendang (B02 Bomb Kick):
 * posisi hanya diubah oleh BombManager saat bomb meluncur.
 *
 * State yang berubah (posisi, fuse, triggered, exploded, luncuran) diakses lewat method
 * synchronized karena dibaca thread game loop dan thread tampilan.
 */
public abstract class Bomb implements Positioned {

    private static int nextId = 1;

    private final int id;
    private final Player owner;
    private Position position;
    private final int blastRange;
    private final double fuseTime;
    private double fuseRemaining;
    private boolean triggered;
    private boolean exploded;

    // B02 Bomb Kick: arah luncuran (null bila diam) dan sisa waktu sebelum bergeser satu tile
    private Direction slideDirection;
    private double slideCooldown;

    /**
     * @param fuseTime lama fuse dalam detik; Double.POSITIVE_INFINITY untuk bomb tanpa fuse (Remote)
     */
    protected Bomb(Player owner, Position position, int blastRange, double fuseTime) {
        this.id = takeNextId();
        this.owner = owner;
        this.position = position;
        this.blastRange = blastRange;
        this.fuseTime = fuseTime;
        this.fuseRemaining = fuseTime;
    }

    private static synchronized int takeNextId() {
        return nextId++;
    }

    // ================= yang berbeda tiap jenis (polymorphism) =================

    public abstract BombType getType();

    /** Simbol di tampilan; tiap jenis harus berbeda (F02.3 poin 10). */
    public abstract char getSymbol();

    /** Damage ke boss yang sedang rentan. Normal dan Remote = 1; Pumped meng-override menjadi 2. */
    public int getBossDamage() {
        return DEFAULT_BOSS_DAMAGE;
    }

    public final boolean usesFuse() {
        return !Double.isInfinite(fuseTime);
    }

    // ================= siklus hidup =================

    /** Kurangi fuse sesuai waktu nyata yang berlalu (F02.3 poin 9). Tidak dipanggil saat pause. */
    synchronized void tickFuse(double delta) {
        if (usesFuse() && !exploded) {
            fuseRemaining = Math.max(0, fuseRemaining - delta);
        }
    }

    /**
     * Paksa meledak pada kesempatan berikutnya. Dipakai DETONATE (Remote Bomb) dan nanti oleh
     * Explosion saat bomb terkena ledakan bomb lain (F02.3 poin 7).
     */
    public synchronized void trigger() {
        triggered = true;
    }

    /** Sudah waktunya meledak: fuse habis atau sudah di-trigger. */
    public synchronized boolean isDue() {
        return !exploded && (triggered || (usesFuse() && fuseRemaining <= TIME_EPSILON));
    }

    /**
     * Tandai bomb sudah meledak.
     * @return true hanya pada panggilan pertama; menjamin satu bomb = satu ledakan (F02.3 poin 8)
     */
    public synchronized boolean markExploded() {
        if (exploded) {
            return false;
        }
        exploded = true;
        slideDirection = null; // bomb yang meledak berhenti meluncur
        return true;
    }

    /** F02.1 atribut active: bomb masih ada di map dan belum meledak. */
    public synchronized boolean isActive() {
        return !exploded;
    }

    // ================= B02 Bomb Kick =================

    synchronized void startSliding(Direction direction) {
        slideDirection = direction;
        slideCooldown = 1.0 / KICK_SPEED;
    }

    synchronized void stopSliding() {
        slideDirection = null;
    }

    /** Bomb sedang meluncur karena ditendang. */
    public synchronized boolean isSliding() {
        return slideDirection != null;
    }

    synchronized Direction getSlideDirection() {
        return slideDirection;
    }

    /**
     * Majukan waktu luncuran.
     * @return true bila sudah waktunya bergeser satu tile
     */
    synchronized boolean advanceSlide(double delta) {
        if (slideDirection == null) {
            return false;
        }
        slideCooldown -= delta;
        if (slideCooldown <= TIME_EPSILON) {
            slideCooldown += 1.0 / KICK_SPEED;
            return true;
        }
        return false;
    }

    synchronized void moveTo(Position p) {
        position = p;
    }

    // ================= getter =================

    public int getId() { return id; }
    public Player getOwner() { return owner; }
    @Override
    public synchronized Position getPosition() { return position; }
    public int getBlastRange() { return blastRange; }
    public double getFuseTime() { return fuseTime; }
    public synchronized double getFuseRemaining() { return fuseRemaining; }

    @Override
    public synchronized String toString() {
        return getType() + "Bomb#" + id + position;
    }
}
