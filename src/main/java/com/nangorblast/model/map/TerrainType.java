package com.nangorblast.model.map;

public final class TerrainType {
    public static final TerrainType FLOOR = new TerrainType('.', true);
    public static final TerrainType EXIT = new TerrainType('X', true);
    public static final TerrainType LAVA = new TerrainType('H', true);

    private final char symbol;
    private final boolean walkable;

    private TerrainType(char symbol, boolean walkable) {
        this.symbol = symbol;
        this.walkable = walkable;
    }

    public char getSymbol() {
        return symbol;
    }

    public boolean isWalkable() {
        return walkable;
    }

    @Override 
    public String toString() {
        return String.valueOf(symbol);
    }
}
