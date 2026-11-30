package com.nangorblast.model.common;

/**
 * Angka-angka dari spesifikasi (sesuai CONTRIBUTING: tidak ada magic number di tengah kode).
 * Berisi angka untuk F01 Player, F02 Bomb, F03 Explosion, dan B02 Bomb Kick.
 */
public final class GameConstants {

    private GameConstants() { }

    // ---------------- F01 Player ----------------
    public static final int START_LIVES = 3;
    public static final int MAX_LIVES = 5;
    public static final int START_BOMB_CAPACITY = 1;
    public static final int MAX_BOMB_CAPACITY = 3;
    public static final int START_BLAST_RANGE = 1;
    public static final int MAX_BLAST_RANGE = 5;
    /** Kecepatan dasar (tile per detik). Spesifikasi tidak menyebut angka; disepakati tim. */
    public static final double BASE_SPEED = 4.0;
    /** Speed Up maksimal +100% dari kecepatan awal (F06.2). */
    public static final double MAX_SPEED_BONUS = 1.0;
    public static final double RESPAWN_INVULNERABLE_SECONDS = 1.5;

    // ---------------- F02 Bomb ----------------
    public static final double NORMAL_FUSE_SECONDS = 3.0;
    public static final double PUMPED_FUSE_SECONDS = 4.5;
    public static final int PUMPED_EXTRA_RANGE = 2;
    public static final int PUMPED_MAX_RANGE = 7;
    /** Damage Normal Bomb dan Remote Bomb ke boss yang sedang rentan. */
    public static final int DEFAULT_BOSS_DAMAGE = 1;
    public static final int PUMPED_BOSS_DAMAGE = 2;

    // ---------------- F03 Explosion ----------------
    /** Lama api ledakan menyala (F03.2 poin 1). */
    public static final double EXPLOSION_SECONDS = 0.5;

    // ---------------- B02 Bomb Kick ----------------
    /** Kecepatan bomb yang ditendang (tile per detik). Spesifikasi tidak menyebut angka; disepakati tim. */
    public static final double KICK_SPEED = 8.0;

    // ---------------- F00 Game ----------------
    public static final double GAME_TIME_SECONDS = 300.0;

    /** Toleransi galat floating-point untuk timer (0.25 - 5 x 0.05 tidak persis 0). */
    public static final double TIME_EPSILON = 1e-9;
}
