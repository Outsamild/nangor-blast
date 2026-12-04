package com.nangorblast.model.explosion;

import static com.nangorblast.model.common.GameConstants.EXPLOSION_SECONDS;
import static com.nangorblast.model.common.GameConstants.TIME_EPSILON;

import java.util.HashSet;
import java.util.Set;

import com.nangorblast.model.bomb.Bomb;
import com.nangorblast.model.common.BombType;
import com.nangorblast.model.common.DamageSourceIds;
import com.nangorblast.model.common.Damageable;
import com.nangorblast.model.common.Position;
import com.nangorblast.model.player.Player;

/**
 * F03.1: satu ledakan berbentuk tanda tambah yang aktif selama 0,5 detik.
 * Hanya diubah oleh ExplosionManager (di dalam lock-nya).
 */
public class Explosion {

    /** sourceId untuk Damageable.takeDamage: satu explosion = satu aktivasi serangan. */
    private final long sourceId = DamageSourceIds.next();
    private final Bomb bomb;
    private final Set<Position> area;
    private final Set<Damageable> alreadyHit = new HashSet<>();
    private double duration = EXPLOSION_SECONDS;

    public Explosion(Bomb bomb, Set<Position> area) {
        this.bomb = bomb;
        this.area = area;
    }

    public boolean covers(Position p) {
        return area.contains(p);
    }

    /**
     * Lukai target. Tiap target hanya bisa terluka sekali oleh ledakan yang sama (F01.2.2 poin 2),
     * walaupun ia tetap berdiri di area selama 0,5 detik. Player selalu kehilangan 1 nyawa;
     * enemy/boss menerima getDamage() (Pumped = 2, lainnya = 1). Boss yang tidak rentan menolak
     * damage lewat takeDamage-nya sendiri (polymorphism).
     *
     * @return true bila target benar-benar terluka
     */
    boolean hit(Damageable target) {
        if (alreadyHit.contains(target)) {
            return false;
        }
        boolean damaged = target.takeDamage(getDamage(), sourceId);
        if (damaged) {
            alreadyHit.add(target);
        }
        return damaged;
    }

    void tick(double delta) {
        duration = Math.max(0, duration - delta);
    }

    /** F03.1 atribut active: api masih menyala. */
    public boolean isActive() {
        return duration > TIME_EPSILON;
    }

    // ================= getter (atribut F03.1) =================

    /** Pusat ledakan. */
    public Position getPosition() { return bomb.getPosition(); }
    public int getBlastRange() { return bomb.getBlastRange(); }
    public double getDuration() { return duration; }
    public Player getOwner() { return bomb.getOwner(); }
    public BombType getBombType() { return bomb.getType(); }
    public Bomb getBomb() { return bomb; }
    /** Damage ke enemy/boss: sama dengan damage bomb ke boss (Pumped = 2, lainnya = 1). */
    public int getDamage() { return bomb.getBossDamage(); }
    public Set<Position> getArea() { return area; }
    public long getSourceId() { return sourceId; }
}
