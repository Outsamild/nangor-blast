package com.nangorblast.model.enemy;

import java.util.LinkedHashSet;
import java.util.Random;
import java.util.Set;

import com.nangorblast.model.common.Position;
import com.nangorblast.model.map.GameMap;

/**
 * Hades - Spin Attack (F05.3.4): 8 tile di sekeliling Hades (radius 1), 1 detik.
 * Fase 2: radius 2. Membuat Hades rentan.
 */
public class SpinAttack implements AttackPattern {

    @Override
    public String getName() {
        return "Spin Attack";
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
        int radius = phase >= 2 ? 2 : 1;
        Position c = boss.getPosition();
        Set<Position> area = new LinkedHashSet<>();
        for (int dy = -radius; dy <= radius; dy++) {
            for (int dx = -radius; dx <= radius; dx++) {
                Position p = c.translate(dx, dy);
                if ((dx != 0 || dy != 0) && BossAttacks.isOpen(map, p)) {
                    area.add(p);
                }
            }
        }
        return area;
    }
}
