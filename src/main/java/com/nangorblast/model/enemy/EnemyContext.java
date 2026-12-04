package com.nangorblast.model.enemy;

import java.util.List;

import com.nangorblast.model.common.Position;
import com.nangorblast.model.map.GameMap;

/**
 * Apa yang boleh "dilihat" musuh tentang dunia permainan. Dibuat oleh EnemyManager.
 *
 * Interface kecil ini memisahkan enemy dari Player, BombManager, dan Arena: enemy tidak perlu
 * tahu kelas-kelas itu, cukup bertanya lewat method di sini (Dependency Inversion). Untuk test,
 * cukup buat implementasi palsu.
 */
public interface EnemyContext {

    GameMap getMap();

    /**
     * Apakah enemy boleh melangkah ke tile p: di dalam map, bisa dilalui, tanpa bomb aktif,
     * tanpa enemy lain, dan bukan lava yang akan/sedang erupsi. Tile player boleh dimasuki
     * (itulah "kontak" yang melukai player).
     */
    boolean isFreeFor(Enemy self, Position p);

    /** Posisi semua player yang masih hidup. */
    List<Position> getPlayerPositions();
}
