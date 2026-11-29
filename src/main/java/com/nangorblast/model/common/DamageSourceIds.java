package com.nangorblast.model.common;

/**
 * Pembuat sourceId untuk {@link Damageable#takeDamage(int, long)}.
 * Satu sourceId = satu "aktivasi" serangan (satu Explosion, satu serangan boss, satu erupsi lava),
 * sehingga target tidak menerima damage berulang dari aktivasi yang sama (F01.2.2 poin 2).
 *
 * Id dari {@link #next()} selalu positif; id lava selalu negatif, jadi keduanya tidak pernah bentrok.
 */
public final class DamageSourceIds {

    private static long counter = 0;

    private DamageSourceIds() { }

    /**
     * Id baru yang unik. Static synchronized method: dua thread yang memanggil bersamaan
     * tidak akan mendapat id yang sama (mencegah thread interference pada counter++).
     */
    public static synchronized long next() {
        counter++;
        return counter;
    }

    /** Id tetap untuk erupsi ke-n dari Lava Tile di posisi p. */
    public static long lava(Position p, long eruptionCount) {
        long tile = (long) p.getY() * 1_000 + p.getX();
        return -(tile * 1_000_000_000L + eruptionCount + 1);
    }
}
