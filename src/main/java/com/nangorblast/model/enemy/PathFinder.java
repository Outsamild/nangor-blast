package com.nangorblast.model.enemy;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import java.util.Queue;
import java.util.function.Predicate;

import com.nangorblast.model.common.Direction;
import com.nangorblast.model.common.Position;

/**
 * Pencarian jalur terpendek (Breadth-First Search) untuk musuh: dipakai Chase Enemy untuk
 * mendekati player (F05.2 poin 4) dan untuk kembali ke jalur patrol (F05.2 poin 5).
 *
 * Utility class: hanya berisi static method, tidak pernah dibuat objeknya.
 */
public final class PathFinder {

    private PathFinder() { }

    /**
     * Langkah pertama dari {@code from} menuju tile terdekat yang memenuhi {@code goal}.
     *
     * @param maxDepth jalur yang lebih panjang dari ini dianggap tidak ditemukan
     * @return tile tetangga yang harus dimasuki, atau null bila tidak ada jalur
     */
    public static Position firstStepToward(Enemy self, Position from, Predicate<Position> goal,
                                           EnemyContext context, int maxDepth) {
        Map<Position, Position> cameFrom = new HashMap<>();
        Map<Position, Integer> depth = new HashMap<>();
        Queue<Position> queue = new ArrayDeque<>();
        cameFrom.put(from, null);
        depth.put(from, 0);
        queue.add(from);

        while (!queue.isEmpty()) {
            Position current = queue.poll();
            if (!current.equals(from) && goal.test(current)) {
                return backtrackFirstStep(cameFrom, from, current);
            }
            int d = depth.get(current);
            if (d >= maxDepth) {
                continue;
            }
            for (Direction dir : Direction.values()) {
                Position next = dir.next(current);
                if (!cameFrom.containsKey(next) && context.isFreeFor(self, next)) {
                    cameFrom.put(next, current);
                    depth.put(next, d + 1);
                    queue.add(next);
                }
            }
        }
        return null;
    }

    private static Position backtrackFirstStep(Map<Position, Position> cameFrom, Position start, Position end) {
        Position step = end;
        while (!start.equals(cameFrom.get(step))) {
            step = cameFrom.get(step);
        }
        return step;
    }

    /** Jarak Manhattan |dx| + |dy|. */
    public static int manhattan(Position a, Position b) {
        return Math.abs(a.getX() - b.getX()) + Math.abs(a.getY() - b.getY());
    }
}
