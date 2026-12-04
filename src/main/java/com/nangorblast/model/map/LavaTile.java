package com.nangorblast.model.map;

import com.nangorblast.model.common.Position;

/** Satu Lava Tile dengan siklus DORMANT -> WARNING -> ERUPTING. */
public class LavaTile {
    private final Position position;
    private LavaState state;
    private double elapsed;          // sudah berapa detik di status sekarang
    private long eruptionCount;      // nomor erupsi (soal V7)

    public LavaTile(Position position) {
        this.position = position;
        this.state = LavaState.DORMANT;
        this.elapsed = 0;
        this.eruptionCount = 0;
    }

    public Position getPosition() {
        return position;   // tidak perlu synchronized: position final & immutable
    }

    /** Dipanggil game loop setiap tick. delta = detik sejak tick sebelumnya. */
    public synchronized void update(double delta) {
        elapsed += delta;
        while (elapsed >= state.getDuration()) {
            elapsed -= state.getDuration();          // sisa waktu dibawa (soal V6)
            state = state.next();
            if (state == LavaState.ERUPTING) {
                eruptionCount++;                     // erupsi baru dimulai
            }
        }
    }

    public synchronized LavaState getState() {
        return state;
    }

    public synchronized boolean isDangerous() {
        return state.isDangerous();
    }

    public synchronized long getEruptionCount() {
        return eruptionCount;
    }
}