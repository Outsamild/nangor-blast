package com.nangorblast.model.enemy;

import java.util.Random;
import java.util.Set;

import com.nangorblast.model.common.Position;
import com.nangorblast.model.map.GameMap;

/**
 * Pola serangan boss (Strategy pattern, F05.3.1 atribut attackPattern).
 *
 * Boss tidak tahu detail tiap serangan: ia hanya memilih salah satu strategi lalu meminta
 * area dan durasinya. Menambah serangan baru cukup dengan kelas baru yang meng-implement
 * interface ini, tanpa mengubah Boss (Open/Closed).
 */
public interface AttackPattern {

    /** Nama serangan, untuk ditampilkan dan untuk log. */
    String getName();

    /** Lama serangan aktif (detik) pada fase tertentu. */
    double getDuration(int phase);

    /** Apakah boss menjadi rentan setelah serangan ini selesai (Aturan Umum Boss poin 4). */
    boolean makesBossVulnerable();

    /**
     * Tile yang terkena serangan. Dihitung SEKALI saat Warning dimulai (F05.3.1 poin 5),
     * lalu tidak berubah sampai serangan selesai.
     *
     * @param target posisi player yang diincar saat Warning dimulai
     */
    Set<Position> computeArea(Boss boss, Position target, GameMap map, int phase, Random random);

    /**
     * Apakah serangan ini masuk akal dipakai sekarang (F05.3.1 poin 2: "sesuai kondisi dan
     * jangkauannya"). Default: player berada di dalam area serangan.
     */
    default boolean isUsable(Boss boss, Position target, GameMap map, int phase) {
        return computeArea(boss, target, map, phase, new Random(0)).contains(target);
    }
}
