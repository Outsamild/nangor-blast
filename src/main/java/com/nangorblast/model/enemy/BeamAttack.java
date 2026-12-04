package com.nangorblast.model.enemy;

import java.util.Random;
import java.util.Set;

import com.nangorblast.model.common.Direction;
import com.nangorblast.model.common.Position;
import com.nangorblast.model.map.GameMap;

/**
 * Hades - Beam Attack (F05.3.4): sinar sepanjang satu baris atau kolom yang melewati posisi
 * player saat Warning dimulai, 1 detik; berhenti di block. Fase 2: dua sinar pada dua
 * baris/kolom yang berdekatan. Selalu bisa dipakai selama player ada di arena.
 */
public class BeamAttack implements AttackPattern {

    @Override
    public String getName() {
        return "Beam Attack";
    }

    @Override
    public double getDuration(int phase) {
        return 1.0;
    }

    @Override
    public boolean makesBossVulnerable() {
        return false;
    }

    @Override
    public boolean isUsable(Boss boss, Position target, GameMap map, int phase) {
        return true;
    }

    @Override
    public Set<Position> computeArea(Boss boss, Position target, GameMap map, int phase, Random random) {
        boolean row = chooseRow(boss.getPosition(), target, random);
        Direction a = row ? Direction.LEFT : Direction.UP;
        Direction b = row ? Direction.RIGHT : Direction.DOWN;
        Set<Position> area = BossAttacks.segmentThrough(map, target, a, b);
        if (phase >= 2) {
            Direction[] sides = row ? new Direction[] { Direction.UP, Direction.DOWN }
                                    : new Direction[] { Direction.LEFT, Direction.RIGHT };
            int first = random.nextInt(2);
            for (int i = 0; i < 2; i++) {
                Position neighbour = sides[(first + i) % 2].next(target);
                Set<Position> second = BossAttacks.segmentThrough(map, neighbour, a, b);
                if (!second.isEmpty()) {
                    area.addAll(second);
                    break;
                }
            }
        }
        return area;
    }

    private static boolean chooseRow(Position boss, Position target, Random random) {
        if (boss.getY() == target.getY()) {
            return true;
        }
        if (boss.getX() == target.getX()) {
            return false;
        }
        return random.nextBoolean();
    }
}
