package com.nangorblast.model.enemy;

import java.util.LinkedHashSet;
import java.util.Random;
import java.util.Set;

import com.nangorblast.model.common.Direction;
import com.nangorblast.model.common.Position;
import com.nangorblast.model.map.GameMap;

/**
 * Hades - Ground Slam (F05.3.4): gelombang kejut 3 x 3 tile di depan Hades, 1,5 detik.
 * Fase 2: 3 x 4 tile (lebar 3, kedalaman 4).
 */
public class GroundSlam implements AttackPattern {
    private static final int WIDTH_HALF = 1;

    @Override
    public String getName() {
        return "Ground Slam";
    }

    @Override
    public double getDuration(int phase) {
        return 1.5;
    }

    @Override
    public boolean makesBossVulnerable() {
        return false;
    }

    @Override
    public Set<Position> computeArea(Boss boss, Position target, GameMap map, int phase, Random random) {
        int depth = phase >= 2 ? 4 : 3;
        Direction forward = boss.getDirection();
        Direction side = BossAttacks.sides(forward)[1];
        Set<Position> area = new LinkedHashSet<>();
        for (int d = 1; d <= depth; d++) {
            Position center = forward.next(boss.getPosition(), d);
            for (int s = -WIDTH_HALF; s <= WIDTH_HALF; s++) {
                Position p = side.next(center, s);
                if (BossAttacks.isOpen(map, p)) {
                    area.add(p);
                }
            }
        }
        return area;
    }
}
