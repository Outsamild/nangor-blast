package com.nangorblast.model.common;

public final class BombType {
    public static final BombType NORMAL = new BombType("Normal");
    public static final BombType PUMPED = new BombType("Pumped");
    public static final BombType REMOTE = new BombType("Remote");

    private final String name;

    private BombType(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return name;
    }
}