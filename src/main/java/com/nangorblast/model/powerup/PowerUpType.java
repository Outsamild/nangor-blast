package com.nangorblast.model.powerup;

import java.util.List;

/** Jenis Power-Up (F06.2). Tiap konstanta membawa efeknya sendiri. */
public abstract class PowerUpType {

    public static final PowerUpType BOMB_UP = new PowerUpType("Bomb Up", '+') {
        @Override
        public void applyTo(PowerUpReceiver target) {
            target.addBombCapacity(1);
        }
    };

    public static final PowerUpType FIRE_UP = new PowerUpType("Fire Up", 'f') {
        @Override
        public void applyTo(PowerUpReceiver target) {
            target.addBlastRange(1);
        }
    };

    public static final PowerUpType SPEED_UP = new PowerUpType("Speed Up", 's') {
        @Override
        public void applyTo(PowerUpReceiver target) {
            target.addSpeedBonus(0.5);
        }
    };

    public static final PowerUpType REMOTE_DETONATOR = new PowerUpType("Remote Detonator", 'r') {
        @Override
        public void applyTo(PowerUpReceiver target) {
            target.activateRemoteDetonator();
        }
    };

    // HEART: tulis sendiri seluruhnya (nama "Heart", simbol 'h', tambah 1 nyawa)
    public static final PowerUpType HEART = new PowerUpType("Heart", 'h') {
        @Override
        public void applyTo(PowerUpReceiver target) {
            target.addLife(1);
        }
    };

    /** Semua jenis, dipakai untuk memilih acak (F06.3 aturan 8). */
    private static final List<PowerUpType> ALL =
            List.of(BOMB_UP, FIRE_UP, SPEED_UP, REMOTE_DETONATOR, HEART);

    private final String name;
    private final char symbol;

    private PowerUpType(String name, char symbol) {
        this.name = name;
        this.symbol = symbol;
    }

    /** Efek Power-Up terhadap penerima. Batas maksimal dijaga oleh penerima. */
    public abstract void applyTo(PowerUpReceiver target);

    public static List<PowerUpType> values() {
        return ALL;
    }

    /** Jenis Power-Up untuk simbol map c (F07.2), misalnya 'r' -> REMOTE_DETONATOR. */
    public static PowerUpType fromSymbol(char c) {
        for (PowerUpType t : ALL) {
            if (t.getSymbol() == c) {
                return t;
            }
        }
        return null;                     
    }

    public String getName() {
        return name;
    }

    public char getSymbol() {
        return symbol;
    }

    @Override
    public String toString() {
        return name;
    }
}