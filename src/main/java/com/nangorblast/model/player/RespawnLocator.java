package com.nangorblast.model.player;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Predicate;

import com.nangorblast.model.common.Direction;
import com.nangorblast.model.common.Position;
import com.nangorblast.model.map.GameMap;

/**
 * F01.2.4 poin 3: bila titik spawn sedang ditempati, cari tile kosong terdekat yang bisa dilalui.
 * Memakai BFS dari titik spawn, sehingga "terdekat" dihitung lewat jalur yang benar-benar bisa
 * dilewati, bukan garis lurus menembus tembok.
 */
public class RespawnLocator {

    public Position find(Position spawn, GameMap map, Predicate<Position> isOccupied) {
        Deque<Position> queue = new ArrayDeque<>();
        Set<Position> visited = new HashSet<>();
        queue.add(spawn);
        visited.add(spawn);
        while (!queue.isEmpty()) {
            Position p = queue.poll();
            if (!isOccupied.test(p)) {
                return p;
            }
            for (Direction d : Direction.values()) {
                Position next = d.next(p);
                if (map.isWalkable(next) && visited.add(next)) {
                    queue.add(next);
                }
            }
        }
        return spawn;
    }
}
