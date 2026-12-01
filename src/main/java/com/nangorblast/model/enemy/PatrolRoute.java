package com.nangorblast.model.enemy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.nangorblast.model.common.Direction;
import com.nangorblast.model.common.Position;
import com.nangorblast.model.map.GameMap;

/**
 * Jalur patrol Normal Enemy (F05.2 poin 1). Layout Red Mountain tidak menggambar jalur patrol,
 * jadi tim menyepakati: jalur = koridor lurus terpanjang (mendatar atau menegak) yang melewati
 * titik spawn. Musuh berjalan bolak-balik di koridor itu.
 */
public final class PatrolRoute {

    private PatrolRoute() { }

    /** @return tile-tile koridor, berurutan dari ujung ke ujung (minimal berisi spawn) */
    public static List<Position> forSpawn(GameMap map, Position spawn) {
        List<Position> horizontal = corridor(map, spawn, Direction.LEFT, Direction.RIGHT);
        List<Position> vertical = corridor(map, spawn, Direction.UP, Direction.DOWN);
        return vertical.size() > horizontal.size() ? vertical : horizontal;
    }

    private static List<Position> corridor(GameMap map, Position spawn, Direction back, Direction forward) {
        List<Position> before = new ArrayList<>();
        Position p = back.next(spawn);
        while (isOpen(map, p)) {
            before.add(p);
            p = back.next(p);
        }
        Collections.reverse(before);

        List<Position> route = new ArrayList<>(before);
        route.add(spawn);
        p = forward.next(spawn);
        while (isOpen(map, p)) {
            route.add(p);
            p = forward.next(p);
        }
        return route;
    }

    /** Tile koridor: bisa dilalui sejak awal permainan (block menutup koridor). */
    private static boolean isOpen(GameMap map, Position p) {
        return map.isInside(p) && map.isWalkable(p);
    }
}
