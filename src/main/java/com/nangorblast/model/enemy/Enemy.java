package com.nangorblast.model.enemy;

import java.util.Set;

import com.nangorblast.model.common.Damageable;
import com.nangorblast.model.common.Position;
import com.nangorblast.model.common.Positioned;
import com.nangorblast.model.common.Updatable;
import com.nangorblast.model.map.GameMap;

/**
 * F05.1: kelas dasar semua musuh (Normal Enemy dan Boss).
 *
 * Abstract class karena "musuh" saja tidak pernah dibuat; yang ada selalu Patrol, Chase, atau
 * boss tertentu. Subclass menentukan geraknya sendiri lewat {@link #update(double, EnemyContext)}
 * (polymorphism): EnemyManager cukup memanggil update tanpa peduli jenisnya.
 *
 * Concurrency: enemy hanya diubah dari dalam lock Game (game loop dan enemy loop sama-sama
 * memegang lock itu), jadi kelas ini tidak perlu synchronized sendiri.
 */
public abstract class Enemy implements Damageable, Updatable, Positioned {
    protected Position position;
    protected int health;
    protected int maxHealth;
    protected int scoreValue;
    protected boolean active;
    /** F05.1: kecepatan gerak (tile per detik). Boss yang diam memakai 0. */
    protected double speed;

    public Enemy(Position position, int health, int scoreValue) {
        this(position, health, scoreValue, 0);
    }

    public Enemy(Position position, int health, int scoreValue, double speed) {
        this.position = position;
        this.health = health;
        this.maxHealth = health;
        this.scoreValue = scoreValue;
        this.speed = speed;
        this.active = true;
    }

    @Override
    public Position getPosition() {
        return position;
    }

    public int getHealth() {
        return health;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public int getScoreValue() {
        return scoreValue;
    }

    public double getSpeed() {
        return speed;
    }

    public boolean isActive() {
        return active;
    }

    public boolean isDefeated() {
        return health <= 0;
    }

    /** Hanya boss yang punya masa rentan; musuh biasa selalu bisa dilukai. */
    public boolean isVulnerable() {
        return true;
    }

    /** Boss menimpa ini (true) supaya skor dan tampilan bisa membedakan tanpa instanceof. */
    public boolean isBoss() {
        return false;
    }

    /** Tile yang sedang diserang musuh ini (hanya boss yang punya serangan area). */
    public Set<Position> getAttackArea() {
        return Set.of();
    }

    /** Tile bertanda '!' sebelum serangan (hanya boss). */
    public Set<Position> getWarningArea() {
        return Set.of();
    }

    /** sourceId serangan area yang sedang aktif (lihat DamageSourceIds). */
    public long getAttackSourceId() {
        return 0;
    }

    /** Simbol di tampilan CLI (legenda F07.2). */
    public char getSymbol() {
        return 'E';
    }

    @Override
    public boolean takeDamage(int amount, long sourceId) {
        if (!active) return false;
        health -= amount;
        if (health <= 0) {
            health = 0;
            active = false;
        }
        return true;
    }

    /**
     * Langkah musuh dalam satu tick. Dipanggil EnemyManager dengan konteks lengkap
     * (posisi player, bomb, enemy lain).
     */
    public abstract void update(double delta, EnemyContext context);

    /**
     * Versi dari interface Updatable: hanya tahu map, tanpa player. Dipakai bila enemy
     * di-update tanpa EnemyManager (misalnya di test sederhana).
     */
    @Override
    public void update(double delta, GameMap map) {
        update(delta, EnemyManager.mapOnlyContext(map));
    }
}
