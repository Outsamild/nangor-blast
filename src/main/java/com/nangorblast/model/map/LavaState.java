package com.nangorblast.model.map;

/** Status Lava Tile Red Mountain (F07.3.3). */
public final class LavaState {

    public static final LavaState DORMANT  = new LavaState("DORMANT", 3.0, false);
    public static final LavaState WARNING  = new LavaState("WARNING", 1.0, false);
    public static final LavaState ERUPTING = new LavaState("ERUPTING", 1.0, true);

    private final String name;
    private final double duration;
    private final boolean dangerous;

    private LavaState(String name, double duration, boolean dangerous) {
        this.name = name;
        this.duration = duration;
        this.dangerous = dangerous;
    }

    public double getDuration()  { return duration; }
    public boolean isDangerous() { return dangerous; }

    /** Status sesudah status ini habis waktunya. */
    public LavaState next() {
        if (this == DORMANT) {
            return WARNING;
        }
        if (this == WARNING) {
            return ERUPTING;
        }
        return DORMANT;   // dari ERUPTING
    }

    @Override
    public String toString() {
        return name;
    }
}