package com.nangorblast.model.explosion;

import java.util.Collections;
import java.util.List;
import java.util.Set;

import com.nangorblast.model.common.Position;

/** Hasil perhitungan penyebaran ledakan: tile yang terbakar dan tile block yang terkena. */
public final class BlastResult {

    private final Set<Position> area;
    private final List<Position> blocksHit;

    public BlastResult(Set<Position> area, List<Position> blocksHit) {
        this.area = Collections.unmodifiableSet(area);
        this.blocksHit = Collections.unmodifiableList(blocksHit);
    }

    /** Tile yang terbakar (termasuk pusat ledakan). */
    public Set<Position> getArea() {
        return area;
    }

    /** Tile block yang terkena (belum tentu hancur, misalnya Indestructible). */
    public List<Position> getBlocksHit() {
        return blocksHit;
    }
}
