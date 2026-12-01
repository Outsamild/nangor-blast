package com.nangorblast.model.enemy;

import java.util.Random;
import java.util.Set;

import com.nangorblast.model.common.Direction;
import com.nangorblast.model.common.Position;
import com.nangorblast.model.map.GameMap;

/**
 * Hades - Heavy Punch (F05.3.4): 3 tile lurus di depan arah hadap, 1 detik.
 * Fase 2: dua tile tambahan di samping tile paling ujung (pola huruf T). Membuat Hades rentan.
 */
public class HeavyPunch implements AttackPattern {
    private static final int LENGTH = 3;

    @Override
    public String getName() {
        return "Heavy Punch";
    }

    @Override
    public double getDuration(int phase) {
        return 1.0;
    }

    @Override
    public boolean makesBossVulnerable() {
        return true;
    }

    @Override
    public Set<Position> computeArea(Boss boss, Position target, GameMap map, int phase, Random random) {
        Direction dir = boss.getDirection();
        Set<Position> area = BossAttacks.line(map, boss.getPosition(), dir, LENGTH);
        if (phase >= 2 && area.size() == LENGTH) {
            Position tip = dir.next(boss.getPosition(), LENGTH);
            for (Direction side : BossAttacks.sides(dir)) {
                Position p = side.next(tip);
                if (BossAttacks.isOpen(map, p)) {
                    area.add(p);
                }
            }
        }
        return area;
    }
}
