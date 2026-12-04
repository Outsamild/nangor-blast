package com.nangorblast.model.common;

/**
 * Arah gerak pada grid (kontrak no. 2). Mengikuti koordinat GameMap: x = kolom, y = baris,
 * keduanya mulai dari 0, y bertambah ke bawah.
 */
public enum Direction {
    UP(0, -1),
    DOWN(0, 1),
    LEFT(-1, 0),
    RIGHT(1, 0);

    private final int dx;
    private final int dy;

    Direction(int dx, int dy) {
        this.dx = dx;
        this.dy = dy;
    }

    public int getDx() {
        return dx;
    }

    public int getDy() {
        return dy;
    }

    /** Posisi satu langkah dari p ke arah ini. */
    public Position next(Position p) {
        return p.translate(dx, dy);
    }

    /** Posisi n langkah dari p ke arah ini. */
    public Position next(Position p, int steps) {
        return p.translate(dx * steps, dy * steps);
    }
}
