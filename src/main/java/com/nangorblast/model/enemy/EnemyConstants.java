package com.nangorblast.model.enemy;

/**
 * Angka-angka untuk F05 Enemy (tidak ada magic number di tengah kode).
 * Angka yang tidak disebut spesifikasi ditandai "disepakati tim".
 */
public final class EnemyConstants {

    private EnemyConstants() { }

    // ---------------- F05.2 Normal Enemy ----------------
    public static final int NORMAL_ENEMY_HEALTH = 1;
    public static final int NORMAL_ENEMY_SCORE = 100;
    /** Tile per detik. Spesifikasi tidak menyebut angka; disepakati tim (lebih lambat dari player). */
    public static final double NORMAL_ENEMY_SPEED = 1.25;
    /** F05.2 poin 4: jarak deteksi Chase Enemy, diukur Manhattan (|dx| + |dy|). */
    public static final int DETECTION_RANGE = 3;
    /** Batas langkah pencarian jalur (BFS) supaya musuh tidak "melihat" seluruh map. */
    public static final int MAX_PATH_SEARCH = 8;

    // ---------------- F05.3 Boss Enemy ----------------
    public static final int BOSS_HEALTH = 8;
    public static final int BOSS_SCORE = 500;
    /** F05.3.1 poin 4: tanda peringatan 1 detik sebelum serangan aktif. */
    public static final double BOSS_WARNING_SECONDS = 1.0;
    /** F05.3.1 poin 7: cooldown 5 detik setelah serangan. */
    public static final double BOSS_COOLDOWN_SECONDS = 5.0;
    /** Aturan Umum Boss poin 4: rentan selama 4 detik pertama cooldown. */
    public static final double BOSS_VULNERABLE_SECONDS = 4.0;
    /** Jeda sebelum serangan pertama, supaya player sempat bergerak. Disepakati tim. */
    public static final double BOSS_FIRST_ATTACK_DELAY = 5.0;
    /**
     * Arena pertarungan = kotak sejauh ini (Chebyshev) dari tile boss. Boss hanya menyerang
     * bila ada player di dalam arena, dan area serangan dipotong batas arena. Disepakati tim,
     * karena spesifikasi tidak mendefinisikan "arena" untuk Red Mountain.
     */
    public static final int BOSS_ARENA_RADIUS = 4;
    /** Seberapa sering boss yang menunggu memeriksa ulang apakah ada player di arena. */
    public static final double BOSS_IDLE_RECHECK_SECONDS = 0.25;
}
