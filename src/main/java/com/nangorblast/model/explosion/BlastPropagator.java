package com.nangorblast.model.explosion;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import com.nangorblast.model.common.Direction;
import com.nangorblast.model.common.Position;
import com.nangorblast.model.map.GameMap;

/**
 * Menghitung penyebaran ledakan (F03.2 poin 1, 2, 7-14) tanpa mengubah map, sehingga mudah dites.
 *
 * Ledakan menyebar dari pusat ke atas, bawah, kiri, dan kanan sejauh blastRange. Di setiap arah:
 * - di luar map: berhenti
 * - ada block (Indestructible, Destructible, atau Reinforced): block "terkena", ledakan berhenti,
 *   dan tile block TIDAK ikut terbakar. Hancur atau tidaknya ditentukan Block.canBeDestroyedBy
 *   milik modul Block (polymorphism), jadi kelas ini tidak perlu tahu jenis block-nya.
 * - terrain yang tidak bisa dilalui: berhenti
 * - selain itu (lantai, lava, exit, power-up, bomb, enemy, player): terbakar, lanjut
 */
public class BlastPropagator {

    public BlastResult compute(Position center, int blastRange, GameMap map) {
        Set<Position> area = new LinkedHashSet<>();
        List<Position> blocksHit = new ArrayList<>();
        area.add(center);

        for (Direction dir : Direction.values()) {
            for (int step = 1; step <= blastRange; step++) {
                Position p = dir.next(center, step);
                if (!map.isInside(p)) {
                    break;
                }
                if (map.getBlockAt(p) != null) {
                    blocksHit.add(p);
                    break;
                }
                if (!map.getTerrain(p).isWalkable()) {
                    break;
                }
                area.add(p);
            }
        }
        return new BlastResult(area, blocksHit);
    }
}
