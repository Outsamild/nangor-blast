package com.nangorblast.model.enemy;

import java.util.LinkedHashSet;
import java.util.Set;

import com.nangorblast.model.common.Direction;
import com.nangorblast.model.common.Position;
import com.nangorblast.model.map.GameMap;

/**
 * Fungsi bantu untuk menghitung area serangan boss. Aturan Umum Boss poin 8: serangan tidak
 * merusak block, dan serangan garis lurus berhenti ketika mengenai block.
 */
public final class BossAttacks {

    private BossAttacks() { }

    /** Tile yang bisa terkena serangan: di dalam map, tanpa block, terrain bisa dilalui. */
    public static boolean isOpen(GameMap map, Position p) {
        return map.isInside(p) && map.getBlockAt(p) == null && map.getTerrain(p).isWalkable();
    }

    /** Garis lurus sepanjang {@code length} tile dari {@code from}; berhenti di block/batas. */
    public static Set<Position> line(GameMap map, Position from, Direction dir, int length) {
        Set<Position> area = new LinkedHashSet<>();
        for (int step = 1; step <= length; step++) {
            Position p = dir.next(from, step);
            if (!isOpen(map, p)) {
                break;
            }
            area.add(p);
        }
        return area;
    }

    /** Ruas garis yang melewati {@code through}, memanjang ke dua arah sampai block/batas. */
    public static Set<Position> segmentThrough(GameMap map, Position through, Direction a, Direction b) {
        Set<Position> area = new LinkedHashSet<>();
        if (!isOpen(map, through)) {
            return area;
        }
        area.add(through);
        area.addAll(line(map, through, a, GameMap.WIDTH));
        area.addAll(line(map, through, b, GameMap.WIDTH));
        return area;
    }

    /** Arah tegak lurus (kiri dan kanan relatif terhadap arah hadap). */
    public static Direction[] sides(Direction facing) {
        if (facing == Direction.UP || facing == Direction.DOWN) {
            return new Direction[] { Direction.LEFT, Direction.RIGHT };
        }
        return new Direction[] { Direction.UP, Direction.DOWN };
    }

    /** Arah hadap dari {@code from} ke {@code to} (sumbu yang selisihnya lebih besar). */
    public static Direction facing(Position from, Position to, Direction current) {
        int dx = to.getX() - from.getX();
        int dy = to.getY() - from.getY();
        if (dx == 0 && dy == 0) {
            return current;
        }
        if (Math.abs(dx) >= Math.abs(dy)) {
            return dx > 0 ? Direction.RIGHT : Direction.LEFT;
        }
        return dy > 0 ? Direction.DOWN : Direction.UP;
    }
}
